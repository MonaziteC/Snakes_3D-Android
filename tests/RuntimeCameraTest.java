package io.monazite.snakes;
import java.nio.file.*;
import java.io.*;
class RuntimeCameraTest {
 public static void main(String[] args)throws Exception{
  int tested=0;
  for(String name:Files.readAllLines(Paths.get("assets/order"))){
   name=name.trim();if(name.isEmpty())continue;
   try(InputStream m=Files.newInputStream(Paths.get("assets/maps",name));InputStream l=Files.newInputStream(Paths.get("assets/original",name+".lsc"))){
    Game g=new Game(m,l,name,id->{});
    int level=OriginalCamera.levelCameraByte(Files.readAllBytes(Paths.get("assets/original",name+".dat")));
    RuntimeCamera c=new RuntimeCamera(g,level,0);
    float[] vp=new float[16],view=new float[16],pos=new float[3];
    assert c.opening()&&c.fill()==0;
    for(int i=0;i<133;i++){c.update(g,1.001f/Game.HZ,0);c.matrices(.6f,vp,view);c.world(g,0,0,0,pos);for(float v:vp)assert Float.isFinite(v);}
    assert !c.opening()&&c.fill()==1;
    c.beginGeometry(g);
    if(g.rawMode==2){
      // A tile edge straddling the former modulo seam must remain one edge.
      float[] a=new float[3],b=new float[3];float half=g.n/2f;
      c.world(g,half-.405f,0,half-.405f,a);
      c.world(g,half+.405f,0,half+.405f,b);
      assert Math.abs(b[0]-a[0]-1.62f)<.001f : name+" X seam";
      assert Math.abs(b[2]-a[2]-1.62f)<.001f : name+" Z seam";
    }
    for(int i=1;i<=4;i++){c.update(g,1.001f/Game.HZ,i);assert c.chain.camera.mode==RuntimeCamera.MODES[i-1];c.matrices(.6f,vp,view);for(float v:vp)assert Float.isFinite(v);
      // Compare GL homogeneous X/Y against actual recovered Q12 screen projection.
      c.world(g,0,0,0,pos);checkProjection(c,pos);c.world(g,.4f,.2f,.4f,pos);checkProjection(c,pos);
    }
    checkShortMotion(g,c,name);
    checkFrameSync(g,c,name);
    tested++;
   }
  }
  assert tested>0;System.out.println("Runtime camera: "+tested+" maps, opening, seam continuity and GL projection cross-check.");
 }
 // Isolate movement from scripted objectives, pickups and enemies.
 static void checkShortMotion(Game g,RuntimeCamera c,String name){
   if(g.n<5)return;
   java.util.Arrays.fill(g.map,(byte)0);
   g.rules.clear();g.drops.clear();g.foes.clear();
   g.training=true;g.bonus=false;g.ending=false;g.wait=false;g.done=false;g.over=false;
   g.queue=g.second=0;g.heading=0;g.units=16;g.goal=4;g.length=2;
   g.head=g.previousHead=g.idx(1,g.n/2,0);
   g.body[0]=g.head;g.body[1]=g.idx(0,g.n/2,0);
   g.frac=0;
   int start=g.head;
   g.move();
   assert g.previousHead==start && g.head==g.next(start,0):name+" move history";
   g.frac=.25f;
   float x=RuntimeCamera.headX(g),z=RuntimeCamera.headZ(g);
   assert Math.abs(x-(g.x(start)+.25f))<.001f:name+" normal interpolation";
   g.shield=0;g.invulnerable=0;g.fill=false;
   g.hit(16);
   assert g.units==4 && g.length==1:name+" minimum length";
   assert Math.abs(RuntimeCamera.headX(g)-x)<.001f && Math.abs(RuntimeCamera.headZ(g)-z)<.001f:name+" shrink changed position";
   assert Math.abs(g.motionOffsetX()+.75f)<.001f:name+" map offset lost";
   g.frac=1;
   float end=RuntimeCamera.headX(g);
   g.frac=0;
   g.move();
   assert g.length==1:name+" minimum length move";
   assert Math.abs(RuntimeCamera.headX(g)-end)<.001f:name+" discontinuity at grid step";
   for(int i=0;i<=4;i++){
     g.frac=i*.25f;
     float expected=end+g.frac;
     assert Math.abs(RuntimeCamera.headX(g)-expected)<.001f:name+" short snake interpolation";
     c.sample(g);c.beginGeometry(g);
     assert Math.abs(c.body.position[0]/4096f-expected)<.001f:name+" camera target";
     assert Math.abs(c.geometryX-expected)<.001f:name+" geometry origin";
   }
   g.power=2;g.use();
   assert g.previousHead==g.head && g.motionOffsetX()==0 && g.motionOffsetZ()==0:name+" teleport history";
   g.reset();
   assert g.previousHead==g.head && g.motionOffsetX()==0 && g.motionOffsetZ()==0:name+" reset history";
 }
 // Verify the renderer consumes live geometry position between original camera ticks.
 static void checkFrameSync(Game g,RuntimeCamera c,String name){
   if(g.n<6)return;
   g.wait=false;g.over=false;g.done=false;
   g.head=g.idx(3,g.n/2,0);g.previousHead=g.idx(2,g.n/2,0);
   g.body[0]=g.head;g.angle=0;g.peek=0;g.frac=0;
   float[] vp=new float[16],view=new float[16],world=new float[3];
   // Use original chase modes for a straight segment with fixed sampled rotation.
   for(int mode:new int[]{2,3,4}){
     g.frac=0;
     c.update(g,1.001f/Game.HZ,mode);
     int[] logic=c.chain.final48.clone();
     float[] ref=null;
     for(int i=0;i<=16;i++){
       g.frac=i/16f;
       c.beginGeometry(g);
       c.renderMatrices(g,.75f,vp,view);
       c.world(g,0,0,0,world);
       float[] clip=project(vp,world);
       if(ref==null)ref=clip;
       else {
         assert Math.abs(clip[0]-ref[0])<.01f:name+" frame head X "+mode;
         assert Math.abs(clip[1]-ref[1])<.01f:name+" frame head Y "+mode;
         assert Math.abs(clip[3]-ref[3])<.01f:name+" frame head W "+mode;
       }
       assert java.util.Arrays.equals(logic,c.chain.final48):name+" render mutated logic camera";
     }
   }
   assert RuntimeCamera.frameAngle(4090,6,.5f)==4096:"shortest angular interpolation";
   assert RuntimeCamera.frameAngle(0,100,.25f)==25;
   assert RuntimeCamera.frameAngle(100,0,.25f)==75;
 }
 static float[] project(float[] m,float[] p){
   float[] q=new float[4];
   for(int i=0;i<4;i++)q[i]=m[i]*p[0]+m[4+i]*p[1]+m[8+i]*p[2]+m[12+i];
   return q;
 }
 static void checkProjection(RuntimeCamera c,float[] pos){
   float[] m=new float[16],view=new float[16];
   c.matrices(.75f,m,view);
   int[] q={Math.round(pos[0]*4096),Math.round(pos[1]*4096),Math.round(pos[2]*4096),4096};
   OriginalProjection.Bounds bounds=new OriginalProjection.Bounds();
   bounds.minX=bounds.minY=bounds.minW=Integer.MIN_VALUE;bounds.maxX=bounds.maxY=bounds.maxW=Integer.MAX_VALUE;
   OriginalProjection.Vertex ref=OriginalProjection.project(q,OriginalView.identity(),c.chain.final48,c.chain.camera.projection88,bounds,true,true,c.chain.camera.e258);
   float x=m[0]*pos[0]+m[4]*pos[1]+m[8]*pos[2]+m[12],y=m[1]*pos[0]+m[5]*pos[1]+m[9]*pos[2]+m[13],w=m[3]*pos[0]+m[7]*pos[1]+m[11]*pos[2]+m[15];
   if(w>.5f && Math.abs(x/w)<2 && Math.abs(y/w)<2){
     float px=(x/w+1)*120,py=(1-y/w)*160;
     assert Math.abs(px-ref.v[0]/4096f)<2 : "GL x mismatch "+px+" "+ref.v[0]/4096f;
     assert Math.abs(py-ref.v[1]/4096f)<2 : "GL y mismatch "+py+" "+ref.v[1]/4096f;
   }
 }
}
