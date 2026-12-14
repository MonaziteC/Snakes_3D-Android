package io.monazite.snakes;
import java.util.Arrays;

/** Replays Activity/HUD source methods with serial Android pointer events and actual authored map cells. */
final class RepeatedSideTest {
 static int[] route(Game g,int face,int sign){
  for(int z=2;z<g.n-2;z++)for(int x=2;x<g.n-2;x++)for(int h=0;h<g.dirs;h++){
   int p=g.coordinate(x,z,face),heading=h;int[] a=new int[10];a[0]=p;a[1]=h;
   boolean ok=safe(g,p,face);
   for(int i=0;i<4&&ok;i++){
    int nh=TouchControls.worldHeading(heading,sign,face,g.dirs);
    p=WindowSerialTest.next(g,p,nh,heading);heading=nh;
    a[2+i*2]=p;a[3+i*2]=heading;ok=safe(g,p,face);
   }
   if(ok)return a;
  }
  throw new AssertionError("no safe repeated turn route");
 }
 static boolean safe(Game g,int p,int face){
  return WindowSerialTest.road(g,p,face)&&g.tile(p)==-1;
 }
 static void ensure(boolean x,String msg){if(!x)throw new AssertionError(msg);}
 static String hdr(String l,int f,int sign,int phase,int q,int band,int n){return l+" face="+f+" sign="+sign+" phase="+phase+" q="+q+" band="+band+" n="+n;}
 static void world(Game g,int[] a,int want,String why){
  int before=g.turnEvents;
  g.stepRound(.046874f,0,false);
  if(g.turnEvents!=before){
   int k=g.turnEvents-1;
   ensure(g.turnEvents==before+1&&k<want&&g.head==a[2+k*2]&&g.heading==a[3+k*2],
      "not legal route/round "+why+" step="+k+" got="+g.head+":"+g.heading);
  }
 }
 static void drain(Main m,int[] a,int want,String why){
  Game g=m.game;
  int loops=0;
  while(g.queue!=0&&++loops<70){
   world(g,a,want,why);
  }
  ensure(g.forcedTurnEvents==0&&g.queue==0&&g.turnEvents==want,why+" applied="+g.turnEvents+" expected="+want);
 }
 static void taps(String l,int f,int sign,int[] shape,int band,int gap,int q,int frac,int n,boolean old)throws Exception{
  Main m=WindowSerialTest.host(l,f,sign,shape[0],shape[1],Arrays.copyOfRange(shape,2,6));Game g=m.game;
  int[] a=route(g,f,sign);OriginalTurnRouteTraceTest.setup(g,a[0],a[1]);
  g.frac=frac/4096f;g.currentQ=g.targetQ=q; g.fuel=100;g.foes.clear();g.drops.clear();Arrays.fill(g.pools,0);
  String why=hdr(l,f,sign,frac,q,band,n);
  for(int i=0;i<n;i++){
   int down=(7+gap)*i;
   WindowSerialTest.event(m,0,0,down,new int[]{0},new int[]{sign},new int[]{band});
   ensure(m.playTouchStream,"stream not started");
   WindowSerialTest.event(m,1,0,down+7,new int[]{0},new int[]{sign},new int[]{band});
   ensure(!m.playTouchStream,"same pointer ID was not released");
  }
  ensure(m.trace.size()==n*3&&g.queue==sign&&g.second==sign,why+" receipts="+m.trace);
  drain(m,a,old?2:Math.min(n,4),why);
  if(l.equals("level-20")&&f==1&&sign==1&&band==0&&gap==1&&q==10000&&frac==3500&&n==4&&shape==WindowSerialTest.geometry[0]){
   System.out.println("REAL SAME-SIDE"+(old?"_D9_LOSS":"_FIX_PASS")+" captured="+n+" applied="+g.turnEvents+" path="+Arrays.toString(a)+" trace="+m.trace);
  }
 }
 static Main fresh(String l,int f,int sign)throws Exception{
  int[] shape=WindowSerialTest.geometry[0];
  Main m=WindowSerialTest.host(l,f,sign,shape[0],shape[1],Arrays.copyOfRange(shape,2,6));
  Game g=m.game;int[] a=route(g,f,sign);OriginalTurnRouteTraceTest.setup(g,a[0],a[1]);g.frac=.87f;
  g.currentQ=g.targetQ=10000;g.foes.clear();g.drops.clear();Arrays.fill(g.pools,0);
  return m;
 }
 static void e(Main m,int kind,int t,int sign,int band){
  WindowSerialTest.event(m,kind,0,t,new int[]{0},new int[]{sign},new int[]{band});
 }
 static void interleave(String l,int f,int sign,int band,int due)throws Exception{
  Main m=fresh(l,f,sign);Game g=m.game;int[] a=route(g,f,sign);
  for(int i=0;i<8;i++){
   int time=(i/2)*11+(i%2)*7;
   while(due<=time){world(g,a,4,"interleaved");due+=47;}
   e(m,i%2,time,sign,band);
  }
  drain(m,a,4,"interleaved next real cells");
 }
 static void cancelAndPriority(String l,int f,int sign)throws Exception{
  Main m=fresh(l,f,sign);Game g=m.game;int[] a=route(g,f,sign);
  for(int i=0;i<3;i++){e(m,0,9*i,sign,0);e(m,1,9*i+7,sign,0);}
  e(m,0,27,sign,0);e(m,3,35,sign,0); // CANCEL newest unfinished, same reused ID
  drain(m,a,3,"CANCEL must preserve three earlier completed taps");
  m=fresh(l,f,sign);g=m.game;
  int[] s=WindowSerialTest.entry(g,f,sign);OriginalTurnRouteTraceTest.setup(g,s[0],s[4]);
  for(int i=0;i<4;i++){e(m,0,9*i,sign,0);e(m,1,9*i+7,sign,0);}
  int key=TouchControls.keyOwner(22);
  g.turn(-sign,key);
  ensure(g.secondOwner==key&&g.second==-sign,"physical correction retained its tail priority");
  g.cancelTouchTurns(); // finished touchscreen first, physical second, no repeats
  int[] keyboard={s[0],s[4],s[2],s[1],s[3],s[4],0,0,0,0};
  drain(m,keyboard,2,"keyboard keeps old latest-tail priority");
  m=fresh(l,f,sign);g=m.game;
  for(int i=0;i<4;i++){e(m,0,9*i,sign,0);e(m,1,9*i+7,sign,0);}
  g.clearTurns();
  e(m,0,45,sign,0);e(m,1,52,sign,0);
  drain(m,a,1,"focus/pause reset drops the whole burst");
 }
 public static void main(String[]args)throws Exception {
  boolean old=args.length>0&&args[0].equals("old");
  int n=0;
  for(String l:new String[]{"level-03","level-20","level-26"})for(int f:new int[]{0,1})for(int sign:new int[]{1,-1})
   for(int[] shape:WindowSerialTest.geometry)for(int band:new int[]{0,1,2})for(int gap:new int[]{1,7})
    for(int q:new int[]{2048,4096,10000})for(int phase:new int[]{0,1700,3500})for(int taps:new int[]{3,4,6}){
     taps(l,f,sign,shape,band,gap,q,phase,taps,old);n++;
    }
  System.out.println("SAME_SIDE_FOUR_PULSE_REAL_MAP_CASES "+n+" old="+old);
  if(!old){
   int mixed=0,ownership=0;
   for(String level:new String[]{"level-03","level-20","level-26"})for(int face:new int[]{0,1})for(int sign:new int[]{1,-1}){
    for(int band:new int[]{0,1,2})for(int phase:new int[]{10,25,46}){
     interleave(level,face,sign,band,phase);mixed++;
    }
    cancelAndPriority(level,face,sign);ownership++;
   }
   System.out.println("SAME_SIDE_INTERLEAVED_CLOCK_PASS "+mixed+" release/cancel/keyboard/reset "+ownership);
  }
 }
}
