package io.monazite.snakes;
import java.nio.file.*;
import java.lang.reflect.*;
import java.util.*;
/** Host regression. Uses game assets, native movement, real section vertices and camera.
 * Bypasses Android GL initialization. No display scheduling or GPU timings are inferred.
 */
public class TurnReplay {
 static boolean verify=Boolean.getBoolean("verify");
 static long boxes, rejected;
 static void checkFloor(float[] m) {
   int[] rim=BoardGeometry.terrainRim(true);
   for(int row=-9;row<=9;row++)for(int col=-9;col<=9;col++){
     float x=2f*col+(row&1)+.375f,z=row*3547f/2048-.125f;
     boxes++;
     if(!FlatTurnFrames.outsideFloor(m,x,z))continue;
     rejected++;
     // The six actual vertices must share at least one outside plane.
     int common=15;
     for(int i=0;i<rim.length;i+=2){
       double a=x+rim[i]/4096.,b=z+rim[i+1]/4096.;
       double w=m[3]*a+m[11]*b+m[15],u=m[0]*a+m[8]*b+m[12],v=m[1]*a+m[9]*b+m[13];
       common&=(u>w?1:0)|(u< -w?2:0)|(v>w?4:0)|(v< -w?8:0);
     }
     if(common==0)throw new AssertionError("visible tile rejected");
   }
 }
 static void checkSections(Scene s,Game g)throws Exception {
   OriginalLiveOpeningBody body=g.nativeOpeningBody();
   int last=body.retained()-1;
   for(int i=2;i<=last;i+=2)section.invoke(s,g,body,SnakeMesh.RING,15,i);
   if((last&1)!=0)section.invoke(s,g,body,SnakeMesh.RING,15,last);
   section.invoke(s,g,body,SnakeMesh.TAIL,0,last);
   for(float x:s.part)if(!Float.isFinite(x))throw new AssertionError("non-finite body");
 }
 static Method section;
 static Scene scene(Game g) throws Exception {
   Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);
   Scene s=(Scene)((sun.misc.Unsafe)f.get(null)).allocateInstance(Scene.class);
   Field data=Scene.class.getDeclaredField("part");data.setAccessible(true);data.set(s,new float[45]);
   s.original=g.runtimeCamera;s.nativeFaceWorld=true;
   section=Scene.class.getDeclaredMethod("liveSection",Game.class,OriginalLiveOpeningBody.class,int[].class,int.class,int.class);
   section.setAccessible(true);return s;
 }
 static double[] project(float[] m,float[] a,int j){
   double x=a[j],y=a[j+1],z=a[j+2],w=x*m[3]+y*m[7]+z*m[11]+m[15];
   return new double[]{540*(1+(x*m[0]+y*m[4]+z*m[8]+m[12])/w),1205*(1-(x*m[1]+y*m[5]+z*m[9]+m[13])/w)};
 }
 static void run(String level,int fps,int sign,int sel,int lag)throws Exception{
   Path a=Paths.get("assets");Game g;
   try(var m=Files.newInputStream(a.resolve("maps/"+level));var l=Files.newInputStream(a.resolve("original/"+level+".lsc"))){
    g=new Game(m,l,level,id->{},new Random(9));
   }
   g.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(a.resolve("original/"+level+".dat")));
   g.enableOriginalWhitePreview(level);g.enableNativeOpeningBodyTrial();
   RuntimeCamera c=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,sel);
   Scene s=scene(g);
   for(int tick=0;tick<180&&c.opening();tick++)g.stepRound(1f/Game.HZ,sel,true);
   long period=OriginalWorldClock.PERIOD_NS,world=0,hud=0;
   float[] m=new float[16],v=new float[16],pos=new float[6];int ticks=0,turns=0,frames=0,stalled=0,hash=0;
   double[] prev=null;double lastDx=0,peak=0,jump=0,rot=0,lastRot=0;int history=0;
   for(long t=0;t<period*76;t+=1000000000L/fps){
     if(t>=world){
       if(ticks==16||ticks==43)g.turn(ticks==16?sign:-sign);
       g.stepRound(1f/Game.HZ,sel,true);ticks++;world+=48000000L;
       hash=31*hash+Objects.hash(g.head,g.heading,g.units,g.score,g.ticks,g.currentQ,g.frac);
     }
     if(g.dying()||g.over||g.done)break;
     if(lag==0||frames%lag!=1){float dt=(t-hud)*1e-9f;hud=t;g.advanceVisual(dt);c.update(g,dt,sel,true);}
     long age=t-world+48000000L;
     c.beginPlayGeometry(g,g.frac,true);c.presentCurvedFrame(g,age,false,true);
     c.matrices(RuntimeCamera.worldCanvas(1080f/2410),m,v);
     s.activeFace=g.face(g.head);
     section.invoke(s,g,g.nativeOpeningBody(),SnakeMesh.HEAD,0,0);
     c.world(g,s.part[30],RuntimeCamera.faceNormal(s.activeFace)*s.part[31],s.part[32],pos);
     c.translateCurvedBody(pos,0,6);
     double[] p=project(m,pos,0);
     checkSections(s,g);
     if(verify && c.flatTurns.active && frames%5==0)checkFloor(m);
     double yaw=Math.atan2(m[8],m[0]),dy=Math.IEEEremainder(yaw-lastRot,Math.PI*2);
     if(g.nativeOpeningBody().sameFaceTurnRenderRing()!=null)turns++;
     if(prev!=null&&ticks>=16){
       double dx=p[0]-prev[0];jump=Math.max(jump,Math.abs(dx));peak=Math.max(peak,Math.abs(dx-lastDx));lastDx=dx;
       rot=Math.max(rot,Math.abs(dy)*180/Math.PI);
       if((ticks>20&&ticks<=28)||(ticks>48&&ticks<=55)){history++;if(Math.abs(dy)<1e-6)stalled++;}
       if(Boolean.getBoolean("trace")&&ticks<=27)System.out.printf("%d %d %d %.2f %.3f %.2f%n",frames,ticks,g.heading,p[0],dx,dy*180/Math.PI);
     }
     prev=p;lastRot=yaw;frames++;
   }
   if(verify && level.equals("level-08")) {
     int expected=fps==120 ? (sign==1 ? 0x70141d2c : 0x26d9df9f) : (sign==1 ? 0x8ee8c80b : 0xf3acd9af);
     if(hash!=expected || g.turnEvents!=2 || turns==0 || history==0 || stalled>1 ||
           !Double.isFinite(jump) || jump>(sign==1? 750.0/fps : 6800.0/fps))
       throw new AssertionError("turn regression "+fps+" "+sign+" "+sel+" "+lag+" "+jump+" "+stalled+" "+Integer.toHexString(hash));
   }
   System.out.printf(Locale.ROOT,"%s fps%d d%d sel%d lag%d ticks%d moves%d ring%d jump%.2f accel%.2f yaw%.2f held%d/%d hash%x%n",level,fps,sign,sel,lag,ticks,g.turnEvents,turns,jump,peak,rot,stalled,history,hash);
 }
 public static void main(String[] args)throws Exception{
   if(verify){
     int period=3547*16;
     if(FlatTurnFrames.nearest(900-period,period)!=900 || FlatTurnFrames.nearest(period-900,period)!=-900)
       throw new AssertionError("wrapped row");
   }
   for(int fps:new int[]{120,60})for(int sign:new int[]{1,-1})for(int lag:new int[]{0,7})for(int sel:new int[]{2,3})run("level-08",fps,sign,sel,lag);
   for(String level:new String[]{"level-13","level-20","level-21"})for(int sign:new int[]{1,-1})run(level,120,sign,2,0);
   if(verify){
     if(rejected==0 || rejected>=boxes)throw new AssertionError("floor coverage");
     System.out.printf("floor clip check %d/%d rejected, all verified outside%n",rejected,boxes);
   }
 }
}
