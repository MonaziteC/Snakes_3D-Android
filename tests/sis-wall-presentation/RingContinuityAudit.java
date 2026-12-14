package io.monazite.snakes;
import java.util.*;
/** Controlled Q12 boundary check. Uses the real Scene vertex buffers and
 * 240x320 projection; does not claim to exercise Android's GL rasterizer. */
public class RingContinuityAudit {

 static Game path(int level,int turn,int sel) throws Exception {
  String name=String.format(Locale.ROOT,"level-%02d",level);
  Game g=OriginalFlipProjectionTest.open(name);
  for(int z=1;z<g.n-2;z++)for(int x=1;x<g.n-9;x++){
   int p0=g.idx(x,z,1),p=p0;
   for(int i=0;i<=8;i++){
    if(!g.onMap(p)||g.wall(p)||g.gap(p)||g.face(p)!=1)break;
    if(i<8){p=g.next(p,i==7?turn:0);continue;}

    g.head=g.body[0]=p0;g.heading=0;g.angle=0;g.goal=4;g.length=1;
    g.units=16;g.energy=16;g.grow=0;g.currentQ=4096;g.targetQ=4096;g.frac=0;
    g.wait=false;g.launching=false;g.launchingGrowth=false;g.fill=false;
    for(int k=0;k<8;k++){if(k==7&&turn!=0)g.turn(turn);g.move();}
    g.angle=g.heading*g.stepAngle(); if(g.head!=p||g.length!=4||g.dying()||g.done||g.over)throw new AssertionError();
    RuntimeCamera c=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,sel);
    for (int k=0;k<134;k++)c.advanceWorldCamera(g,sel);
    return g;
   }
  }
  return null;
 }
 static double[] proj(float[] vp,float[] p,int i) {
   return WallHeadGeometryTraceTest.projected(vp,p,i);
 }
 static Scene draw(Game g, RuntimeCamera cam, float fraction)throws Exception {
   Scene s=WallHeadGeometryTraceTest.renderer(g,cam);
   s.ribStencil=true; s.ribData=new float[768];
   cam.beginGeometry(g,fraction);
   int p=RuntimeCamera.geometryPrevious(g);
   s.snake(g,g.dx(p,g.head)*(1-fraction),g.dz(p,g.head)*(1-fraction),fraction);
   return s;
 }
 // Temporarily select the previous same-face rendering branch. This must not
 // touch the official move/heading/camera state or change mesh/line membership.
 static Scene guarded(Game g,RuntimeCamera cam,float frac)throws Exception {
   if(g.ending||cam.opening())throw new AssertionError("fixture not in play");
   g.ending=true;
   try{return draw(g,cam,frac);}finally{g.ending=false;}
 }
 static void same(float[] a,float[] b,int start,int end,String why){
   for(int i=start;i<end;i++)if(Float.floatToIntBits(a[i])!=Float.floatToIntBits(b[i]))
     throw new AssertionError(why+" at "+i);
 }
 static void checkEnvelope(Game g,Scene a,Scene b){
   if(a.count!=b.count||a.ribCount!=b.ribCount)throw new AssertionError("changed mesh size");
   same(a.data,b.data,0,6*(SnakeMesh.HEAD_F.length+3*SnakeMesh.HEAD_EDGE.length),"head");
   int tail=6*(SnakeMesh.TAIL_F.length+3*Scene.TAIL_EDGE.length);
   same(a.data,b.data,a.count-tail,a.count,"tail");
   // The old curved last rib was phase-locked to the cell. Check its
   // position against the walked path below instead of preserving that jump.
   if(g.curvedPresentationLength()==0)same(a.ribData,b.ribData,a.ribCount-24,a.ribCount,"last rib");
 }
 static void crossing(String name,int side,int sel)throws Exception{
   Game g=OriginalFlipProjectionTest.open(name);int from=-1,d=0;
   for(;d<g.dirs;d++){from=OriginalFlipProjectionTest.choose(g,side,d);if(from>=0)break;}
   if(from<0)throw new AssertionError("no crossing");
   g.wait=false;g.head=g.body[0]=from;g.length=1;g.goal=2;g.heading=d;g.angle=d*g.stepAngle();
   if(!g.edgeMode())g.move();
   g.move();
   if(RuntimeCamera.precedingFace(g)==g.face(g.head))throw new AssertionError("need crossing");
   // Isolate the topological guard, not the separate visual flip timer.
   g.flip=0;g.frac=.625f;
   RuntimeCamera c=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,sel);
   for(int i=0;i<134;i++)c.advanceWorldCamera(g,sel);
   Scene a=draw(g,c,g.frac), b=guarded(g,c,g.frac);
   if(a.count!=b.count||a.ribCount!=b.ribCount)throw new AssertionError("crossing count");
   same(a.data,b.data,0,a.count,"crossing body");same(a.ribData,b.ribData,0,a.ribCount,"crossing ribs");
 }
 static double[] one(Game g,float fraction,int sel)throws Exception {
   RuntimeCamera cam=g.runtimeCamera;g.frac=fraction;
   cam.advanceWorldCamera(g,sel);
   Scene s=draw(g,cam,fraction);
   checkEnvelope(g,s,guarded(g,cam,fraction));
   float[] vp=new float[16],mv=new float[16];cam.matrices(RuntimeCamera.worldCanvas(.75f),vp,mv);
   int nose=0;for(int j=0;j<SnakeMesh.HEAD_F.length;j++)if(SnakeMesh.HEAD_F[j]==10){nose=j*6;break;}
   if(s.ribCount!=7*24)throw new AssertionError("expected 7 visible ribs: "+s.ribCount);
   double[] a=new double[2+4*6];
   double[] n=proj(vp,s.data,nose);a[0]=n[0];a[1]=n[1];
   int q=2;
   // First 4 ribs are fully on known ordinary legs in these 4-cell traces.
   for(int r=0;r<4;r++)for(int vertex:new int[]{0,6,18}){
     double[] pair=proj(vp,s.ribData,24*r+vertex);
     a[q++]=pair[0]; a[q++]=pair[1];
   }
   return a;
 }
 // Check every ridge against a separate log of actual head positions.
 static void onPath(Game g,Scene s,int[] cells){
   RuntimeCamera c=g.runtimeCamera;
   float[] expected=new float[3];
   for(int r=0;r<7;r++){
     float offset=1-g.frac+(r+1)*.5f;
     int i=(int)offset;
     float t=offset-i;
     int a=cells[i],b=cells[i+1];
     float x=g.x(a)+t*g.dx(b,a)-c.geometryX;
     float z=g.z(a)+t*g.dz(b,a)-c.geometryZ;
     c.beginCell(x,z);
     c.world(g,x,RuntimeCamera.faceNormal(g.face(g.head))*(.5f-2048/32768f),z,expected);
     c.endCell();
     for(int j=0;j<3;j++)
       if(!(Math.abs(s.ribData[24*r+6+j]-expected[j])<.002f))
         throw new AssertionError("rib "+r+" off route at "+g.frac);
   }
 }
 static boolean inView(double[] p){
   return p[0]>=0&&p[0]<240&&p[1]>=0&&p[1]<320;
 }
 // Track both edges, the ridge and the tip across each Q12 boundary.
 static void curvedJump(Scene a,Scene b,float[] vp,double[] worst){
   if(a.ribCount!=7*24||b.ribCount!=a.ribCount)throw new AssertionError("rib count changed "+a.ribCount+" "+b.ribCount);
   int tip=a.count-6*(SnakeMesh.TAIL_F.length+3*Scene.TAIL_EDGE.length)+12;
   for(int k=0;k<=a.ribCount;k+=6){
     boolean tail=k==a.ribCount;
     float[] p=tail?a.data:a.ribData,q=tail?b.data:b.ribData;
     int j=tail?tip:k;
     double x=p[j]-q[j],y=p[j+1]-q[j+1],z=p[j+2]-q[j+2];
     worst[0]=Math.max(worst[0],Math.sqrt(x*x+y*y+z*z));
     // Same camera for both samples: isolate the body from camera tracking.
     double[] u=proj(vp,p,j),v=proj(vp,q,j);
     if(inView(u)||inView(v))worst[1]=Math.max(worst[1],Math.hypot(u[0]-v[0],u[1]-v[1]));
   }
 }
 static void curvedPath(int level,int units,int sel,double[] worst)throws Exception {
   Game g=path(level,0,sel);
   RuntimeCamera c=g.runtimeCamera;
   g.energy=g.units=units;
   int[] cells=new int[6];
   for(int i=0;i<cells.length;i++)cells[i]=g.idx(g.gridX(g.head)-i,g.gridZ(g.head),1);
   float[] vp=new float[16],mv=new float[16];
   for(int step=0;step<6;step++){
     for(int k=1;k<=4;k++){
       float f=k*.25f;
       g.frac=f-1f/16384;
       onPath(g,draw(g,c,g.frac),cells);
       g.frac=f-1f/4096;
       c.advanceWorldCamera(g,sel);
       c.matrices(RuntimeCamera.worldCanvas(.75f),vp,mv);
       Scene before=draw(g,c,g.frac);
       onPath(g,before,cells);
       if(k==4){
         if(level==20)g.turn((step&1)==0?1:-1);
         g.move();
         System.arraycopy(cells,0,cells,1,cells.length-1);
         cells[0]=g.head;
         if(g.dying()||g.units!=units||g.heading!=(level==20?1-step%2:0))
           throw new AssertionError("unexpected route");
         f=0;
       }
       g.frac=f;
       Scene after=draw(g,c,f);
       onPath(g,after,cells);
       curvedJump(before,after,vp,worst);
     }
   }
 }
 // For both row parities, a world heading must select the same adjacent
 // tile on either face. At the apron keep the committed direction and flip.
 static void hexNeighbors()throws Exception{
   Game g=OriginalFlipProjectionTest.open("level-20");
   for(int face=0;face<2;face++)for(int row:new int[]{6,7}){
     int p=g.idx(5,row,face);
     for(int d=0;d<6;d++)
       if(g.edgeProjectedNext(p,d,0)!=g.next(p,d))throw new AssertionError("hex heading "+d+" at "+p);
     int apron=g.coordinate(-1,row,face);
     if(g.edgeProjectedNext(apron,0,3)!=g.coordinate(-1,row,1-face))
       throw new AssertionError("hex edge flip");
   }
 }
 // Enter from the actual underside spawn and accelerate through live ticks.
 static void boostedSpawn(int level)throws Exception{
   String name="level-"+level;
   Game g=OriginalFlipProjectionTest.open(name);
   g.enableOriginalWhitePreview(name);
   RuntimeCamera c=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,1);
   for(int k=0;k<133;k++)g.stepRound(1f/Game.HZ,1,true);
   int[] cells=new int[6];
   cells[0]=g.head;
   int moves=0,checked=0;
   for(int tick=0;tick<32;tick++){
     g.boost=true;
     if(level==20&&(tick==12||tick==16))g.turn(tick==12?-1:1);
     g.stepRound(1f/Game.HZ,1,true);
     g.advanceVisual(1f/Game.HZ);
     if(g.head!=cells[0]){
       System.arraycopy(cells,0,cells,1,cells.length-1);
       cells[0]=g.head;
       moves++;
     }
     if(moves<5)continue;
     Scene s=draw(g,c,g.frac);
     if(g.units!=15||g.face(g.head)!=0||s.ribCount!=7*24)
       throw new AssertionError(name+" unexpected boost path at tick "+tick);
     onPath(g,s,cells);
     if(g.currentQ>=12288)checked++;
   }
   if(checked<8||(level==20&&g.turnEvents!=2))throw new AssertionError(name+" insufficient coverage");
 }
 static void curvedPaths()throws Exception{
   boolean fail=false;
   for(int lv:new int[]{26,20})for(int units:new int[]{16,15}){
     double[] worst=new double[2];
     for(int sel=1;sel<=4;sel++)curvedPath(lv,units,sel,worst);
     System.out.printf(Locale.ROOT,"L%d units=%d max vertex delta %.6f world, %.4f px%n",lv,units,worst[0],worst[1]);
     if(!(worst[0]<.01&&worst[1]<.75))fail=true;
   }
   if(fail)throw new AssertionError("curved body jump");
 }
 public static void main(String[] args)throws Exception {
   curvedPaths();
   hexNeighbors();
   boostedSpawn(26);boostedSpawn(20);
   int cases=0,fail=0;
   for(String name:new String[]{"level-17","level-20","level-27"})
     for(int side=0;side<=1;side++)for(int sel=1;sel<=4;sel++)crossing(name,side,sel);
   System.out.println("crossing guard: 24 paths");
   double worst=0,head=0;
   for(int lv:new int[]{3,20,27})for(int corner:new int[]{0,1,-1})for(int sel=1;sel<=4;sel++){
     Game g=path(lv,corner,sel);if(g==null)throw new AssertionError("no test path");
     for(float f:new float[]{.25f,.5f,.75f}){
       double[] a=one(g,f-1f/4096f,sel), b=one(g,f,sel);
       double max=0;int idx=-1;
       for(int i=2;i<a.length;i+=2){
         double d=Math.hypot(a[i]-b[i],a[i+1]-b[i+1]); if(!Double.isFinite(d))throw new AssertionError();
         if(d>max){max=d;idx=(i-2)/2;}
       }
       double n=Math.hypot(a[0]-b[0],a[1]-b[1]);
       double center=Math.hypot(a[4]-b[4],a[5]-b[5]);
       worst=Math.max(worst,max);head=Math.max(head,n);cases++;
       if(max>0.75)fail++;
       if(max>0.75||sel==3&&f==.75f)
         System.out.printf(Locale.ROOT,"L%d mode=%d turn=%s f=%.2f nose %.4f first %.4f worst %.4f vertex %d%n",
            lv,g.runtimeCamera.chain.camera.mode,corner,f,n,center,max,idx);
     }
   }
   System.out.printf(Locale.ROOT,"cases=%d over=.75px: %d; max=%.5fpx noseMax=%.5fpx%n",cases,fail,worst,head);
   if(fail!=0)throw new AssertionError("ring jump");
 }
}
