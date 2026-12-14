package io.monazite.snakes;
import java.lang.reflect.Method;
import java.nio.file.Path;

final class RapidSecondTurnTest {
 static void need(boolean v,String w){if(!v)throw new AssertionError(w);}
 static int nxt(Game g,int p,int d,int old){return g.edgeMode()?g.edgeProjectedNext(p,d,old):g.next(p,d);}
 static boolean road(Game g,int p,int face){return g.onMap(p)&&g.face(p)==face&&!g.gap(p)&&!g.wall(p);}
 static int[] path(Game g,int face,int first){
  for(int z=3;z<g.n-3;z++)for(int x=3;x<g.n-3;x++)for(int h=0;h<g.dirs;h++){
   int p=g.coordinate(x,z,face),firstHeading=TouchControls.worldHeading(h,first,face,g.dirs);
   int a=nxt(g,p,firstHeading,h), b=nxt(g,a,h,firstHeading);
   if(road(g,p,face)&&road(g,a,face)&&road(g,b,face)&&p!=b)return new int[]{p,a,b,h,firstHeading};
  }
  throw new AssertionError("no two-turn S route");
 }
 static void pointerUp(Game g,int id)throws Exception{
  try{Method m=Game.class.getDeclaredMethod("finishTouchPointer",int.class);m.invoke(g,id);}
  catch(NoSuchMethodException baseline){}
 }
 static void pulse(Game g,int sign,boolean side,int owner,long held){
  float x=sign==1?60:340, y=side?540:300;
  TouchControls.Action hit=TouchControls.gesture(x,y,400,740,632,g.dirs,false);
  if(side){need(TouchControls.shortSideRelease(held,false,false,true),"short release");hit=TouchControls.sideTap(hit);}
  need(hit==(sign==1?TouchControls.Action.LEFT:TouchControls.Action.RIGHT),"route mismatch");
  g.turn(sign,owner);
 }
 static void tickUntil(Game g,int n,int x)throws Exception{
  for(int i=0;i<16&&g.turnEvents<n;i++)g.stepRound(.046874f,0,false);
  need(g.turnEvents==n&&g.head==x,"actual intended turn/cell index="+n+" got="+g.head+" expected="+x+" heading="+g.heading);
 }
 static void situation(String level,int face,int first,long pause,boolean side,int scenario)throws Exception{
  Game g=OriginalTurnRouteTraceTest.load(Path.of("assets"),level);
  int[] nodes=path(g,face,first);OriginalTurnRouteTraceTest.setup(g,nodes[0],nodes[3]);
  g.frac=scenario==0?.20f:.875f;g.launching=false;g.fill=false;g.currentQ=g.targetQ=4096;
  pulse(g,first,false,7,0);
  if(scenario==0)g.finishTouchTurns(); // two ordinary completed streams with reused id
  if(pause>=47&&scenario!=0)tickUntil(g,1,nodes[1]); // straddles real callback
  pulse(g,-first,side,scenario==0?7:23,side?Math.min(100,pause+9):0);
  if(scenario==0)g.finishTouchTurns();
  else if(scenario==1)pointerUp(g,23); // real non-final pointer up boundary
  if(g.turnEvents==0)tickUntil(g,1,nodes[1]);
  need(g.heading==nodes[4],"first heading mismatch");
  if(scenario!=0)g.cancelTouchTurns();
  if(scenario==2){need(g.queue==0&&g.second==0,"unfinished second touch survived cancel");return;}
  need(g.queue==-first&&g.forcedTurnEvents==0,"CANCEL erased completed second pulse: "+level+" face="+face+" elapsed="+pause+" releasedOwner=23");
  tickUntil(g,2,nodes[2]);need(g.heading==nodes[3]&&g.queue==0,"second did not return world heading");
 }
 public static void main(String[] args)throws Exception{
  int n=0;
  for(String level:new String[]{"level-03","level-20","level-26"})
   for(int face:new int[]{0,1})for(int sign:new int[]{1,-1})
    for(long ms:new long[]{1,10,30,47,100})for(boolean side:new boolean[]{false,true})
     for(int scenario=0;scenario<3;scenario++){
      situation(level,face,sign,ms,side,scenario);n++;
     }
  System.out.println("RAPID_TWO_TURN_REAL_ROUTE_PASS cases="+n+" (host event boundaries; not Android injection)");
 }
}