package io.monazite.snakes;
import java.nio.file.*;
import java.util.*;

final class CommittedSegmentPresentationTest {
 static final long P=OriginalWorldClock.PERIOD_NS;
 static void yes(boolean b,String why){if(!b)throw new AssertionError(why);}
 static void testWall(Path p,String n,boolean unique)throws Exception {
  var cues=new ArrayList<String>();Game g=WallHeadGeometryTraceTest.game(p,n,cues);
  int[] c=WallHeadGeometryTraceTest.cases(g,unique);yes(c!=null,n+" original map wall");
  g.wait=false;g.head=g.body[0]=c[0];g.heading=c[1];g.body[1]=c[2];
  g.fill=false;g.invulnerable=0;g.shield=0;g.launching=false;g.length=2;g.goal=7;
  g.units=24;g.energy=24;g.targetQ=g.neutral;g.currentQ=4096;g.frac=.875f;g.angle=g.heading*g.stepAngle();
  RuntimeCamera cam=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
  for(int k=0;k<134;k++)cam.advanceWorldCamera(g,0);
  OriginalSegmentPresentation pose=new OriginalSegmentPresentation();
  g.stepRound(WallHeadGeometryTraceTest.ROUND,0,false);yes(g.currentQ==2048&&g.units==8,"native hit unchanged");
  yes(OriginalSegmentPresentation.eligible(g),"actual corridor eligible");
  double oldX=Double.NaN,oldY=Double.NaN;
  double firstDX=0,firstDY=0;float highest=g.frac;
  for(int i=0;i<9;i++){
   int oldHead=g.head,previous=g.body[1],speed=g.currentQ;
   int u=g.units,h=g.heading;
   float authoritative=g.frac;
   int landmark=g.coordinate(g.gridX(g.head),g.gridZ(g.head)+2,g.face(g.head));
   float last=g.frac;
   for(int sub=0;sub<=4;sub++){
    float q=pose.sample(g,P*sub/4);
    yes(q>=last&&q<1f&&q>=g.frac,"bounded monotone fraction");
    last=q;
    float x=RuntimeCamera.headX(g,q),z=RuntimeCamera.headZ(g,q);
    cam.beginGeometry(g,q);
    yes(Float.floatToIntBits(cam.geometryX)==Float.floatToIntBits(x)
        &&Float.floatToIntBits(cam.geometryZ)==Float.floatToIntBits(z),"same geometry origin");
    // Fixed real tile and actual renderer's matrices; hold yaw during these
    // substeps to isolate translation; yaw phase was tested separately.
    double[] floor=WallHeadGeometryTraceTest.glPixel(cam,g,g.x(landmark)-x,0,g.z(landmark)-z);
    double[] mesh=WallHeadGeometryTraceTest.headGeometry(g,cam,q);
    yes(Double.isFinite(mesh[4])&&Double.isFinite(mesh[5]),"real first-ring vertex");
    if(i==0&&sub!=0){
      double dx=floor[0]-oldX,dy=floor[1]-oldY;
      yes(Math.hypot(dx,dy)>.001,"fixed tile slides each subframe");
      if(sub==1){firstDX=dx;firstDY=dy;}
      yes(dx*firstDX+dy*firstDY>0,"no reversal on fixed tile");
    }
    oldX=floor[0];oldY=floor[1];
   }
   yes(g.head==oldHead&&g.body[1]==previous&&g.currentQ==speed&&g.units==u&&g.heading==h&&g.frac==authoritative,"render changed Game");
   highest=pose.sample(g,4*P);yes(highest==pose.sample(g,-1),"paused frame must freeze");
   yes(highest==pose.sample(g,0),"resume before first dispatch shouldn't jump");
   g.stepRound(WallHeadGeometryTraceTest.ROUND,0,false);
   if(g.head==oldHead)yes(g.frac>=highest,"new authoritative update stepped behind forecast");
   else {
    yes(g.body[1]==oldHead,"next commit connected to old target");
    yes(highest<1,"no lookahead passed the target cell center");
   }
  }
  System.out.printf(Locale.ROOT,"%s exact model + true wall: first subframe tile drift %.4f, %.4f px; head/game state unchanged%n",n,firstDX,firstDY);
  Game older=g;
  older.power=2;g.use();
  yes(g.flip>0&&pose.sample(g,P)==g.frac,"tunnel suppresses old segment");
 }
 static void trueControls(Path p)throws Exception{
  Game g=WallHeadGeometryTraceTest.game(p,"level-03",new ArrayList<>());
  int[] pick=WallHeadGeometryTraceTest.cases(g,false);
  g.wait=false;g.head=g.body[0]=pick[0];g.heading=1;g.body[1]=g.next(g.head,3);
  g.length=2;g.goal=2;g.units=24;g.frac=.125f;g.launching=false;g.targetQ=2048;
  g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
  for(int k=0;k<134;k++)g.runtimeCamera.advanceWorldCamera(g,0);
  yes(OriginalSegmentPresentation.eligible(g),"ordinary speed control route");
  for(boolean boost:new boolean[]{false,true}){
   g.frac=.125f;g.currentQ=boost?14000:4200;g.boost=boost;g.brake=!boost;g.fuel=100;
   OriginalSegmentPresentation p1=new OriginalSegmentPresentation();
   float prior=p1.sample(g,P);
   int head=g.head;g.stepRound(WallHeadGeometryTraceTest.ROUND,0,false);
   yes(g.head==head&&g.frac>=prior,"real "+(boost?"boost clip":"brake")+" dropped behind presentation");
   yes(boost?g.currentQ==12288:g.currentQ==3950,"actual speed law");
  }
  g.foes.add(g.head);
  yes(!OriginalSegmentPresentation.eligible(g),"live seeker disables speculative pose");
  g.foes.clear();
  g.power=2;g.use();yes(g.flip>0&&!OriginalSegmentPresentation.eligible(g),"actual teleport/face shift barrier");
  Game curve=WallHeadGeometryTraceTest.game(p,"level-20",new ArrayList<>());
  curve.runtimeCamera=new RuntimeCamera(curve,curve.levelCamera,0);
  yes(!OriginalSegmentPresentation.eligible(curve),"mode7 stays disabled");
  System.out.println("Boost clipped 14000→12288, brake 4200→3950, enemies/flip/mode7 blocked");
 }
 static void speedAndSecondWall(Path p)throws Exception {
  Game slow=WallHeadGeometryTraceTest.game(p,"level-32",new ArrayList<>());
  slow.wait=false;slow.launching=false;slow.fill=false;int chosen=-1,h=-1;
  outer:for(int i=0;i<slow.area*2;i++)for(int d=0;d<slow.dirs;d++){
   if(!slow.wall(i)&&!slow.gap(i)&&slow.tile(slow.next(i,d))==3){chosen=i;h=d;break outer;}
  }
  if(chosen>=0){
   slow.head=slow.body[0]=chosen;slow.goal=3;slow.length=1;slow.heading=h;
   slow.move();yes(slow.tile(slow.head)==3&&slow.targetQ==2048,"real Slow plate keeps target 2048");
   System.out.println("Level32 real slow plate rawMode="+slow.rawMode+" target="+slow.targetQ);
  }
  var cues=new ArrayList<String>();Game g=WallHeadGeometryTraceTest.game(p,"level-03",cues);
  g.wait=false;g.launching=false;g.fill=false;g.length=2;g.goal=7;g.units=40;g.shield=0;g.invulnerable=0;
  g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
  for(int i=0;i<134;i++)g.runtimeCamera.advanceWorldCamera(g,0);
  boolean ran=false;
  outer:for(int i=0;i<2*g.area;i++)for(int d=0;d<g.dirs;d++){
   int w=g.next(i,d),side=(d+1)%g.dirs,j=g.next(i,side);
   if(g.wall(i)||g.gap(i)||!g.solid(w)||g.wall(j)||g.gap(j))continue;
   for(int t:new int[]{0,1,-1}){
    int nextDir=TouchControls.worldHeading(side,t,g.face(j),g.dirs);
    if(!g.solid(g.next(j,nextDir)))continue;
    int back=g.next(i,(d+g.dirs/2)%g.dirs);
    if(g.wall(back)||g.gap(back))continue;
    g.head=g.body[0]=i;g.body[1]=back;g.heading=d;g.frac=0;g.move();
    yes(g.head==j&&g.currentQ==2048,"first hard wall");
    g.frac=.875f; OriginalSegmentPresentation pose=new OriginalSegmentPresentation();
    yes(OriginalSegmentPresentation.eligible(g),"second wall actual current leg");
    float max=pose.sample(g,P*2);
    yes(max>=g.frac&&max<1,"second-turn position stays on selected leg");
    if(t!=0)g.turn(t,1);g.move();
    yes(cues.stream().filter("solid_wall4_2"::equals).count()==2,"second hard wall");
    yes(g.head==j||g.body[1]==j,"second collision cannot precommit next presentation leg");
    ran=true;break outer;
   }
  }
  yes(ran,"actual second hard wall fixture not found");
 }
 static void qFloor(){
   for(int q=0;q<=24576;q++)for(int target:new int[]{2048,2457,3276,4096,24576}){
    int lo=OriginalSegmentPresentation.nextQFloor(q);
    int normal=q>=target?q-Math.max(250,(q-4096)>>4):q+512;
    int boost=Math.min(12288,q+512);
    yes(lo<=Math.max(0,normal)&&lo<=boost,"invalid Q floor");
   }
 }
 public static void main(String[] args)throws Exception{
  Path p=Path.of(args.length==0?"assets":args[0]);if(!Files.isDirectory(p.resolve("maps")))p=p.resolve("assets");
  qFloor();testWall(p,"level-01",true);testWall(p,"level-03",false);trueControls(p);speedAndSecondWall(p);
 }
}