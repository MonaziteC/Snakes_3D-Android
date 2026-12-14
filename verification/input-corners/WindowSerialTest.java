package io.monazite.snakes;
import java.nio.file.*;import java.util.*;
final class WindowSerialTest{
 static final int D=0,U=1,PD=5,PU=6;
 static void req(boolean v,String w){if(!v)throw new AssertionError(w);}
 static int next(Game g,int p,int h,int old){return g.edgeMode()?g.edgeProjectedNext(p,h,old):g.next(p,h);}
 static boolean road(Game g,int p,int f){return g.onMap(p)&&g.face(p)==f&&!g.gap(p)&&!g.wall(p);}
 static int[] entry(Game g,int f,int sign){
  for(int z=3;z<g.n-3;z++)for(int x=3;x<g.n-3;x++)for(int h=0;h<g.dirs;h++){
   int p=g.coordinate(x,z,f),l=TouchControls.worldHeading(h,sign,f,g.dirs),a=next(g,p,l,h),b=next(g,a,h,l);
   if(road(g,p,f)&&road(g,a,f)&&road(g,b,f)&&p!=b)return new int[]{p,l,a,b,h};
  }throw new AssertionError("no authored S turn");
 }
 static Main host(String level,int f,int sign,int w,int h,int[] sides)throws Exception{
  Main m=new Main();m.game=OriginalTurnRouteTraceTest.load(Path.of("assets"),level);
  m.hud.viewport=GameViewport.create(w,h,sides[0],sides[1],sides[2],sides[3]);m.hud.W=m.hud.viewport.width;m.hud.H=m.hud.viewport.height;
  float l=GameViewport.pauseLeft(m.hud.W),t=GameViewport.pauseTop(m.hud.H);
  m.hud.bounds.add(new RectF(l,t,l+GameViewport.PAUSE_WIDTH,t+GameViewport.PAUSE_HEIGHT));
  m.hud.actions.add(()->{});m.hud.playBindings.add(TouchControls.Action.PAUSE);
  int[] path=entry(m.game,f,sign);
  OriginalTurnRouteTraceTest.setup(m.game,path[0],path[4]);
  m.game.frac=.875f;m.game.currentQ=m.game.targetQ=4096;m.game.launching=false;m.game.fill=false;
  return m;
 }
 static void event(Main m,int kind,int idx,long time,int[] ids,int[] signs,int[] bands){
  float[] x=new float[ids.length],y=new float[ids.length];
  for(int i=0;i<ids.length;i++){var v=m.hud.viewport;x[i]=m.hud.originX+v.left+v.width*v.unit*(signs[i]>0?.16f:.84f)-12;y[i]=m.hud.originY+v.top+(v.height-108)*v.unit*(bands[i]==0?.46f:bands[i]==1?.1f:.88f)-18;}
  MotionEvent e=new MotionEvent(kind,idx,time,ids,x,y);e.windowX=12;e.windowY=18;
  req(m.dispatchTouchEvent(e),"no consumed event");
 }
 static int[][] geometry={{918,2048,0,71,0,113},{1080,2340,11,72,13,115},{1600,1200,17,22,53,55}};
 static void trace(Main m,int mod){Game g=m.game;if(g.turnEvents>0) req(g.turnEvents<=2&&g.forcedTurnEvents==0,"turn consumed or terrain swallowed");}
 static void serial(String l,int f,int sign,int[] shape,int firstB,int secondB,int gap,int phase)throws Exception{
  Main m=host(l,f,sign,shape[0],shape[1],Arrays.copyOfRange(shape,2,6));Game g=m.game;int[] p=entry(g,f,sign);
  int[] time={0,16,16+gap,32+gap}, kinds={D,U,D,U}, signs={sign,sign,-sign,-sign},bands={firstB,firstB,secondB,secondB};
  int due=phase+1,firstApplied=-1,secondApplied=-1;
  if(firstB!=0 && due<16)g.frac=.60f; // Side turn must finish before its intended cell boundary.
  for(int i=0;i<4;i++){
   while(due<=time[i]){
    int before=g.turnEvents;g.stepRound(.046874f,0,false);
    if(g.turnEvents!=before){if(g.turnEvents==1){req(g.head==p[2]&&g.heading==p[1],"first cell");firstApplied=due;}else {req(g.turnEvents==2&&g.head==p[3]&&g.heading==p[4],"second cell");secondApplied=due;}}
    due+=47;
   }
   event(m,kinds[i],0,time[i],new int[]{0},new int[]{signs[i]},new int[]{bands[i]});
   req(m.playTouchStream==(i%2==0),"window owner was not reset between taps");
  }
  for(int j=0;j<12&&g.turnEvents<2;j++){
    int before=g.turnEvents;g.stepRound(.046874f,0,false);
    if(g.turnEvents!=before){if(g.turnEvents==1){req(g.head==p[2]&&g.heading==p[1],"first cell tail");firstApplied=due;}else {req(g.turnEvents==2&&g.head==p[3]&&g.heading==p[4],"second cell tail");secondApplied=due;}}
    due+=47;
  }
  req(firstApplied>=0&&secondApplied>firstApplied&&g.forcedTurnEvents==0,"second input missing");
  req(m.trace.size()==6,"DOWN/UP receipts: "+m.trace);
  if(l.equals("level-20")&&f==1&&sign==1&&gap==1&&phase==46&&shape==geometry[0]&&firstB==2&&secondB==0)
   System.out.println("EXACT_SIS_CELL_ORDER from="+p[0]+" first="+p[2]+" second="+p[3]+" receipts="+m.trace+" consumed="+firstApplied+","+secondApplied+"ms");
 }
 static void secondLate(int band,int sign)throws Exception{
  Main m=host("level-20",1,sign,918,2048,new int[]{0,71,0,113});Game g=m.game;
  int start=-1,d=0,a=-1,b=-1,c=-1;
  outer:for(int z=6;z<g.n-6;z++)for(int x=6;x<g.n-6;x++)for(int h=0;h<g.dirs;h++){
   int p=g.coordinate(x,z,1),left=TouchControls.worldHeading(h,sign,1,g.dirs);
   a=next(g,p,left,h);b=next(g,a,h,left);c=next(g,a,left,left);int late=next(g,c,h,left);
   if(road(g,p,1)&&road(g,a,1)&&road(g,b,1)&&road(g,c,1)&&road(g,late,1)&&late!=p){
    d=h;start=p;break outer;
   }
  }
  req(start>=0,"choke route");OriginalTurnRouteTraceTest.setup(g,start,d);
  g.frac=.875f;g.currentQ=g.targetQ=10000;
  event(m,D,0,0,new int[]{0},new int[]{sign},new int[]{0});
  g.stepRound(.046874f,0,false);req(g.head==a&&g.turnEvents==1,"first high speed");
  event(m,U,0,16,new int[]{0},new int[]{sign},new int[]{0});
  event(m,D,0,43,new int[]{0},new int[]{-sign},new int[]{band});
  g.stepRound(.046874f,0,false);
  int atBoundary=g.head, count=g.turnEvents;
  req(atBoundary==b&&count==2,"world boundary result");
  event(m,U,0,59,new int[]{0},new int[]{-1},new int[]{band});
  System.out.println("HIGH_SPEED_SECOND_WORLDBOUNDARY first="+sign+" band="+band+" intended="+b+" boundary="+atBoundary+" eventual="+g.head+" receipts="+m.trace);
 }
 static void overlap(int sign)throws Exception{
  Main m=host("level-20",1,sign,918,2048,new int[]{0,71,0,113});Game g=m.game;
  event(m,D,0,0,new int[]{0},new int[]{sign},new int[]{1});
  event(m,PD,1,10,new int[]{0,7},new int[]{sign,-sign},new int[]{1,0});
  req(g.queue==-sign&&g.second==0,"middle not immediate");
  event(m,PU,0,16,new int[]{0,7},new int[]{sign,-sign},new int[]{1,0});
  event(m,U,0,25,new int[]{7},new int[]{-sign},new int[]{0});
  req(g.queue==-sign&&g.second==sign,"overlap did not reproduce reversal");
  System.out.println("OVERLAP_REVERSED only because side commits at UP: "+m.trace+" FIFO "+g.queue+","+g.second);
 }
 static void corner(Main m,int kind,long time,int sign,float fx){
  var v=m.hud.viewport;
  MotionEvent e=new MotionEvent(kind,0,time,new int[]{0},new float[]{m.hud.originX+v.left+v.width*v.unit*fx},new float[]{m.hud.originY+v.top+(v.height-108)*v.unit*.88f});
  req(m.dispatchTouchEvent(e),"corner event route");
 }
 static void holdCases(int[] shape,int sign)throws Exception{
  Main m=host("level-20",1,sign,shape[0],shape[1],Arrays.copyOfRange(shape,2,6));Game g=m.game;g.fuel=100;
  float fx=sign==1?.08f:.92f, other=sign==1?.23f:.77f;
  corner(m,D,0,sign,fx);req(m.hud.pending.size()==1&&!g.boost&&!g.brake&&g.queue==0,"corner DOWN");
  corner(m,U,90,sign,fx);m.hud.pending.remove(0).run();
  req(!g.boost&&!g.brake&&g.queue==0,"short corner must not turn or act");
  corner(m,D,100,sign,fx);corner(m,2,155,sign,other);
  var armed=m.hud.playTouches.get(0);req(armed!=null&&armed.action==(sign==1?TouchControls.Action.SLOW:TouchControls.Action.BOOST),"origin locks action");
  req(!g.boost&&!g.brake&&g.queue==0,"speed before 160ms");
  m.hud.pending.remove(0).run(); // same callback Main schedules at 160ms
  req((sign==1?g.brake:g.boost)&&g.queue==0&&!m.controls.hard(),"hold missing or also turned");
  corner(m,U,300,sign,other);req(!g.boost&&!g.brake&&g.queue==0,"held speed did not release");
  corner(m,D,500,sign,other);req(g.queue==sign,"inner lower did not turn on DOWN");
  corner(m,2,521,sign,fx);corner(m,U,558,sign,fx);
  req(g.queue==sign&&g.second==0&&m.hud.pending.isEmpty()&&!g.boost&&!g.brake,"steering dragged to corner changed category");
  g.clearTurns();corner(m,D,600,sign,fx);corner(m,3,641,sign,fx);m.hud.pending.remove(0).run();
  req(g.queue==0&&!g.boost&&!g.brake,"canceled corner committed");
 }
 public static void main(String[]args)throws Exception{
  int count=0;
  for(String level:new String[]{"level-03","level-20","level-26"})for(int f:new int[]{0,1})for(int s:new int[]{1,-1})
   for(int[] g:geometry)for(int a:new int[]{0,1,2})for(int b:new int[]{0,1,2})for(int gap:new int[]{1,5,15,45,47,100})for(int phase:new int[]{0,23,46}){
    serial(level,f,s,g,a,b,gap,phase);count++;
   }
  overlap(1);overlap(-1);for(int sign:new int[]{1,-1}){secondLate(0,sign);secondLate(2,sign);}
  for(int[] shape:geometry)for(int sign:new int[]{1,-1})holdCases(shape,sign); System.out.println("SPEED_CORNER_HOLD_AND_DRAG_PASS all three layouts mirrored");System.out.println("ACTIVITY_HUD_METHODS_SERIAL_PASS "+count);
 }
}