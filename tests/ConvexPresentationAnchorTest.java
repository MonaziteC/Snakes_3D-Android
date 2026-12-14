package io.monazite.snakes;

import java.nio.file.*;
import java.util.*;

final class ConvexPresentationAnchorTest {
 record Screen(double px,double py) {}
 static void yes(boolean p,String why){if(!p)throw new AssertionError(why);}
 static double diff(Screen a,Screen b){return Math.hypot(a.px-b.px,a.py-b.py);}
 static Screen pixel(float[] vp,float[] p){double[] xy=WallHeadGeometryTraceTest.projected(vp,p,0);return new Screen(xy[0],xy[1]);}
 static Screen rigid(RuntimeCamera c,Game g,float[] vp,float x,float y,float z){
  float[] p=new float[3];c.beginCell(x,z);c.world(g,x,y,z,p);c.endCell();return pixel(vp,p);
 }
 static int[] matrices(RuntimeCamera c,Game g,float frac,int beforeRoll,boolean samePhase,boolean roll){
  final int[] saved=c.chain.final48;
  if(!samePhase)return saved.clone();
  var f=new OriginalView.Fields();
  var old=c.chain.camera.view;
  f.f168=old.f168;f.f16c=old.f16c;f.f170=old.f170;
  f.f178=old.f178;f.f17c=old.f17c;f.f180=old.f180;f.f184=old.f184;
  f.f190=old.f190;f.f194=old.f194;f.f198=old.f198;
  f.f1a0=old.f1a0;f.f1a4=old.f1a4;f.f1a8=old.f1a8;f.f1b0=old.f1b0;
  f.f1b4=old.f1b4;f.f1b8=old.f1b8;f.f1c0=old.f1c0;
  {
   var body=new OriginalCameraTarget.Body();
   System.arraycopy(c.body.position,0,body.position,0,3);
   System.arraycopy(c.body.angles,0,body.angles,0,3);
   body.yawOffset=c.body.yawOffset;
   body.position[0]=Math.round(RuntimeCamera.headX(g,frac)*4096);
   body.position[2]=Math.round(RuntimeCamera.headZ(g,frac)*4096);
   var w=OriginalCameraTarget.position(body,c.terrain);
   f.f168=-w[0];f.f16c=-w[1];f.f170=-w[2];
   if(roll)f.f184=OriginalCamera.stepAngle(beforeRoll,OriginalCameraTarget.angles(body,c.terrain)[2]);
  }
  return OriginalView.final48(f,c.chain.matrixC8);
 }
 static float[] projection(RuntimeCamera c,int[] alt){
   int[] base=c.chain.final48;
   c.chain.final48=alt;
   float[] m=new float[16],view=new float[16];c.matrices(.75f,m,view);
   c.chain.final48=base;
   return m;
 }
 static Game scene(Path p,int face,int x,int z,int d,boolean previousCorner)throws Exception{
  Game g=WallHeadGeometryTraceTest.game(p,"level-20",new ArrayList<>());
  int start=g.coordinate(x,z,face),end=g.edgeProjectedNext(start,d,d);
  if(g.wall(start)||g.gap(start)||!g.onMap(end)||g.face(end)!=face||g.wall(end)||g.gap(end))return null;
  g.wait=false;g.fill=false;g.launching=false;g.head=g.body[0]=start;g.length=1;g.goal=2;g.heading=d;g.angle=d*g.stepAngle();
  if(previousCorner){
    int prev=g.next(start,(d+2)%g.dirs);
    if(g.wall(prev)||g.gap(prev))return null;
    g.length=2;g.goal=3;g.body[1]=prev;g.units=16;g.energy=16;
  }
  g.move();yes(g.head==end,"actual L20 commit");
  return g;
 }
 static void edges(Path assets)throws Exception{
  int cases=0;
  for(int face:new int[]{0,1})for(int heading=0;heading<6;heading++){
   Game g=WallHeadGeometryTraceTest.game(assets,"level-20",new ArrayList<>());
   int start=-1;
   outer:for(int z=-1;z<=g.n;z++)for(int x=-1;x<=g.n;x++){
    int i=g.coordinate(x,z,face);
    if(g.onMap(i))continue;
    int flip=g.edgeProjectedNext(i,heading,heading);
    if(g.face(flip)==face)continue;
    int d=OriginalHoleStep.onDestinationFace(heading,face,1-face,g.dirs);
    int exit=g.edgeProjectedNext(flip,d,d);
    if(g.face(exit)==g.face(flip)&&g.onMap(exit)&&!g.wall(exit)&&!g.gap(exit)){start=i;break outer;}
   }
   if(start<0)continue;
   g.wait=false;g.launching=false;g.fill=false;g.length=1;g.goal=2;g.head=g.body[0]=start;g.heading=heading;g.frac=.75f;
   g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
   for(int k=0;k<134;k++)g.runtimeCamera.advanceWorldCamera(g,0);
   OriginalSegmentPresentation displayed=new OriginalSegmentPresentation();
   yes(displayed.sample(g,OriginalWorldClock.PERIOD_NS)==g.frac,"off-map approach must not present");
   g.move();yes(g.face(g.head)!=face&&g.flip>0,"true boundary crossed");
   yes(displayed.sample(g,OriginalWorldClock.PERIOD_NS)==g.frac,"edge flip must not present");
   g.move();yes(g.onMap(g.head)&&g.face(g.head)!=face,"true landed");
   yes(displayed.sample(g,OriginalWorldClock.PERIOD_NS)==g.frac,"flip not cleared by geometric landing");
   cases++;
  }
  yes(cases==12,"all both-face edge branches");
  System.out.println("L20 projected edge: 12 actual exits/flips/landings remain disabled.");
 }
 static void test(Path p)throws Exception{
  int tested=0,cornerCount=0,columnCrossings=0;double flatOff=0,repairTrans=0,repairRoll=0,maxTerrain=0,maxFrag=0;
  for(boolean corner:new boolean[]{false,true})for(int face=0;face<2;face++)
   for(int x:new int[]{4,16,28})for(int z:new int[]{24,25})for(int d:new int[]{0,1,4}){
    Game g=scene(p,face,x,z,d,corner);
    if(g==null)continue;
    g.frac=.30f;
    RuntimeCamera c=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
    for(int k=0;k<134;k++)c.advanceWorldCamera(g,0);
    int beforeRoll=c.chain.camera.view.f184;
    c.advanceWorldCamera(g,0);
    int[] baseline=c.chain.final48.clone();
    int camera=c.chain.camera.mode;
    yes(camera==6||camera==7,"fixture L20 camera is expected tracking");
    yes(Arrays.equals(baseline,matrices(c,g,g.frac,beforeRoll,true,true)),"original endpoint matrix not exact");
    yes(!OriginalSegmentPresentation.eligible(g),"Mode7 must remain disabled");
    c.beginGeometry(g,g.frac);
    Screen anchor=rigid(c,g,projection(c,baseline),0,RuntimeCamera.bodyY(g)/8192f,0);
    int tile=g.coordinate(x,z+1,face);
    if((int)Math.floor(RuntimeCamera.headX(g,.15f))!=(int)Math.floor(RuntimeCamera.headX(g,.85f)))columnCrossings++;Screen prev=null;double dx0=0,dy0=0;
    for(int k=0;k<=4;k++){
      float phase=.15f+.175f*k;
      c.beginGeometry(g,phase);
      float altitude=RuntimeCamera.bodyY(g)/8192f;
      Screen geometryOnly=rigid(c,g,projection(c,baseline),0,altitude,0);
      int[] pos=matrices(c,g,phase,beforeRoll,true,false);
      int[] posRoll=matrices(c,g,phase,beforeRoll,true,true);
      float[] vp=projection(c,posRoll);
      Screen translated=rigid(c,g,projection(c,pos),0,altitude,0),oriented=rigid(c,g,vp,0,altitude,0);
      flatOff=Math.max(flatOff,diff(anchor,geometryOnly));repairTrans=Math.max(repairTrans,diff(anchor,translated));repairRoll=Math.max(repairRoll,diff(anchor,oriented));
      float lx=g.x(tile)-RuntimeCamera.headX(g,phase),lz=g.z(tile)-RuntimeCamera.headZ(g,phase);
      Screen marker=rigid(c,g,vp,lx,0,lz);
      if(k==1){dx0=marker.px-prev.px;dy0=marker.py-prev.py;yes(Math.hypot(dx0,dy0)>.01,"terrain frozen");}
      if(k>=2){
        double dx=marker.px-prev.px,dy=marker.py-prev.py;
        yes(dx*dx0+dy*dy0>0,"screen marker changed direction");
        maxTerrain=Math.max(maxTerrain,Math.hypot(dx,dy));
      }
      prev=marker;
      // Actual first connected ring from production Scene seed, rigid separate columns.
      double[] mesh;
      c.chain.final48=posRoll;
      try{mesh=WallHeadGeometryTraceTest.headGeometry(g,c,phase);}
      finally{c.chain.final48=baseline.clone();}
      for(double v:mesh)yes(Double.isFinite(v),"invalid actual submitted ring");
      maxFrag=Math.max(maxFrag,Math.abs(mesh[4]-mesh[2]));
      yes(Arrays.equals(baseline,c.chain.final48),"reference mutated");
    }
    tested++;if(corner)cornerCount++;
   }
  yes(tested>=60&&cornerCount>=24&&columnCrossings>0&&flatOff>8&&repairTrans<.1&&repairRoll<.1,"stable near anchor");
  System.out.printf(Locale.ROOT,"L20 CPU: %d moves (%d corners, %d x-column crossings), geometry-only drift %.3fpx, reanchor %.3fpx, with original roll %.3fpx, largest real-tile sample %.3fpx, largest ring extent %.3fpx%n",tested,cornerCount,columnCrossings,flatOff,repairTrans,repairRoll,maxTerrain,maxFrag);
 }
 public static void main(String[] args)throws Exception{
  Path p=Path.of(args.length==0?"assets":args[0]);if(!Files.isDirectory(p.resolve("maps")))p=p.resolve("assets");
  test(p);edges(p);
 }
}