package io.monazite.snakes;
import java.nio.file.*;import java.util.*;
final class CurveWallAB {
 static final long P=OriginalWorldClock.PERIOD_NS;
 static void yes(boolean t,String w){if(!t)throw new AssertionError(w);}
 static double hypot(double[] a,double[] b){return Math.hypot(a[0]-b[0],a[1]-b[1]);}
 static Game start(int face,List<String> cues)throws Exception{
  Game g=WallHeadGeometryTraceTest.game(Path.of("assets"),"level-26",cues);
  int from=g.coordinate(39,6,face), prior=g.coordinate(39,5,face),wall=g.coordinate(39,7,face);
  yes(g.edgeProjectedNext(from,1,1)==wall&&g.solid(wall)==(face==1),"authored data");
  g.wait=false;g.launching=false;g.fill=false;g.head=g.body[0]=from;g.body[1]=prior;
  g.length=2;g.goal=7;g.heading=1;g.angle=g.stepAngle();g.units=24;g.energy=24;
  g.shield=0;g.invulnerable=0;g.currentQ=4096;g.frac=.875f;
  RuntimeCamera c=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
  for(int i=0;i<134;i++)c.advanceWorldCamera(g,0);
  return g;
 }
 static double[] pixel(Game g,float f,int tile,int mode)throws Exception{
  RuntimeCamera c=g.runtimeCamera;
  if(mode==2)c.beginCurvedWallGeometry(g,f);else c.beginGeometry(g,f);
  double[] head=WallHeadGeometryTraceTest.headGeometry(g,c,f);
  float[] p=new float[3],vp=new float[16];
  float x=g.x(tile)-RuntimeCamera.headX(g,f),z=g.z(tile)-RuntimeCamera.headZ(g,f);
  c.beginCell(x,z);c.world(g,x,0,z,p);c.endCell();c.matrices(.75f,vp,new float[16]);
  double[] t=WallHeadGeometryTraceTest.projected(vp,p,0);
  return new double[]{head[0],head[1],t[0],t[1]};
 }
 static boolean realFlip()throws Exception{
  Game g=start(1,new ArrayList<>());
  for(int z=-1;z<=g.n;z++)for(int x=-1;x<=g.n;x++)for(int dir=0;dir<g.dirs;dir++){
   int p=g.coordinate(x,z,1);if(g.onMap(p))continue;
   int b=g.edgeProjectedNext(p,dir,dir);
   if(g.face(b)==1||g.wall(b))continue;
   g.head=g.body[0]=p;g.length=1;g.goal=7;g.heading=dir;
   g.move();yes(g.face(g.head)==0&&g.flip>0&&!OriginalSegmentPresentation.curveEligible(g),"actual edge flip excludes repair");
   return true;
  }
  return false;
 }
 static List<Integer> secondPlan(Game g){
  record N(int p,int h,List<Integer> rel){}
  var todo=new ArrayDeque<N>();var seen=new HashSet<Long>();
  todo.add(new N(g.head,g.heading,List.of()));
  while(!todo.isEmpty()){
   N at=todo.remove();long key=((long)at.p()<<4)+at.h();
   if(!seen.add(key)||at.rel().size()>20)continue;
   for(int turn:new int[]{0,1,-1}){
    int d=turn==0?at.h():TouchControls.worldHeading(at.h(),turn,g.face(at.p()),g.dirs);
    int p=g.edgeProjectedNext(at.p(),d,at.h());
    if(!g.onMap(p)||g.gap(p)||g.face(p)!=g.face(at.p()))continue;
    var plan=new ArrayList<>(at.rel());plan.add(turn);
    if(g.solid(p)&&at.p()!=g.curvedWallFrom&&at.rel().size()>2){
      int left=g.edgeProjectedNext(at.p(),d+1,at.h()),right=g.edgeProjectedNext(at.p(),d-1,at.h());
      if(!g.wall(left)||!g.wall(right))return plan;
    }
    if(!g.wall(p))todo.add(new N(p,d,plan));
   }
  }
  throw new AssertionError("no safe second authored wall");
 }
 public static void main(String[]args)throws Exception{
  var cues=new ArrayList<String>();Game g=start(1,cues);Game back=start(0,new ArrayList<>());
  int source=g.head;
  g.stepRound(WallHeadGeometryTraceTest.ROUND,0,false);
  back.stepRound(WallHeadGeometryTraceTest.ROUND,0,false);
  yes(g.head==g.coordinate(38,6,1)&&g.currentQ==2048&&cues.contains("solid_wall4_2"),"actual hard hit");
  yes(!OriginalSegmentPresentation.curveEligible(back),"opposite face not the authored wall");
  yes(!OriginalSegmentPresentation.eligible(g)&&OriginalSegmentPresentation.curveEligible(g),"no flat guard expansion");
  RuntimeCamera cam=g.runtimeCamera;
  OriginalSegmentPresentation sampler=new OriginalSegmentPresentation(true);
  int[] saved=cam.chain.final48.clone(); // camera deliberately one callback behind.
  double[] stale=pixel(g,g.frac,source,0),fresh=pixel(g,g.frac,source,2);
  cam.advanceWorldCamera(g,0); saved=cam.chain.final48.clone();
  int h=g.head,headDir=g.heading,tick=g.ticks,q=g.currentQ,energy=g.units;
  float f0=g.frac;
  double[] original=pixel(g,f0,source,0),last=null,coupledFirst=null,geometryOnly=null;
  yes(hypot(original,pixel(g,f0,source,2))<.015,"zero offset parity");
  for(int i=0;i<=5;i++){
    float f=sampler.sample(g,P*i/5);
    double[] legacy=pixel(g,f,source,1),paired=pixel(g,f,source,2);
    if(i==0)coupledFirst=paired;
    if(i>0)yes(paired[2]>last[2]+.30,"tile must move smoothly");
    yes(hypot(coupledFirst,paired)<.07,"coupled head anchor");
    last=paired;geometryOnly=legacy;
  }
  yes(hypot(original,geometryOnly)>2.5&&Math.abs(original[2]-geometryOnly[2])<.01,"flat-only visibly shears");
  float paused=sampler.sample(g,-1);double[] pp=pixel(g,paused,source,2);
  yes(sampler.sample(g,-1)==paused&&hypot(pp,last)<1e-5,"pause freezes same pose");
  yes(Arrays.equals(saved,cam.chain.final48)&&g.head==h&&g.heading==headDir&&g.ticks==tick&&g.frac==f0&&g.currentQ==q&&g.units==energy,"presentation mutated engine");
  double sweep=last[2]-original[2];
  g.stepRound(WallHeadGeometryTraceTest.ROUND,0,false);
  yes(sampler.sample(g,0)>=paused,"next actual dispatch must not rewind");
  var a=pixel(g,g.frac,source,2);yes(a[2]>=last[2]-.01,"same camera follows world");
  // Main must never retain a curve matrix when the true renderer changes route.
  yes(realFlip(),"authored aperture/edge flip");
  var second=secondPlan(g); int beforeHit=Collections.frequency(cues,"solid_wall4_2");
  int secondFrom=-1;
  for(int i=0;i<second.size();i++){
    g.units=24;g.invulnerable=1; // preserve moving fixture; first wall above proves damage.
    int turn=second.get(i);if(turn!=0)g.turn(turn);
    secondFrom=g.head;g.move();
    if(i==0)yes(!OriginalSegmentPresentation.curveEligible(g),"next ordinary committed leg is not stamped");
  }
  yes(Collections.frequency(cues,"solid_wall4_2")==beforeHit+1,"second actual authored hard wall");
  yes(g.curvedWallFrom==secondFrom&&g.curvedWallTo==g.head&&g.curvedWallFrom!=source,"second wall owns its own leg");
  System.out.printf("L26_REPEAT_WALL_PASS moves=%d origin=(%d,%d) destination=(%d,%d)%n",second.size(),g.gridX(secondFrom),g.gridZ(secondFrom),g.gridX(g.head),g.gridZ(g.head));
  System.out.printf("L26_CURVE_ACTUAL_WALL_AB_PASS legacyHeadDrift=%.5f coupledHeadDrift=%.5f tileSweep=%.5f staleWorldHeadDelta=%.5f%n",hypot(original,geometryOnly),hypot(coupledFirst,last),sweep,hypot(stale,fresh));
 }
}