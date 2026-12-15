package io.monazite.snakes;
import java.nio.file.*;
import java.lang.reflect.*;
import java.util.*;
/** Host regression for both directions of a level 20 exterior face crossing.
 * Bypasses Android GL initialization. No display scheduling or GPU timings are inferred.
 */
public class FlipReplay {
 static Method section;
 static Scene scene(Game g) throws Exception {
   Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);
   Scene s=(Scene)((sun.misc.Unsafe)f.get(null)).allocateInstance(Scene.class);
   Field data=Scene.class.getDeclaredField("part");data.setAccessible(true);data.set(s,new float[45]);
   for(String name:new String[]{"snakePartWorld","snakePartBasis","projected"}){
      Field a=Scene.class.getDeclaredField(name);a.setAccessible(true);a.set(s,new float[60]);
   }
   for(String name:new String[]{"rigidSnakeColumns","nativeTerrainPass"}){
      Field a=Scene.class.getDeclaredField(name);a.setAccessible(true);a.setBoolean(s,true);
   }
   s.renderedGame=g;
   s.original=g.runtimeCamera;s.nativeFaceWorld=true;
   section=Scene.class.getDeclaredMethod("liveSection",Game.class,OriginalLiveOpeningBody.class,int[].class,int.class,int.class);
   section.setAccessible(true);return s;
 }
 static double[] project(float[] m,float[] a,int j){
   double x=a[j],y=a[j+1],z=a[j+2],w=x*m[3]+y*m[7]+z*m[11]+m[15];
   return new double[]{540*(1+(x*m[0]+y*m[4]+z*m[8]+m[12])/w),1205*(1-(x*m[1]+y*m[5]+z*m[9]+m[13])/w)};
 }
 static void run(String level,int fps,int sel,int lag)throws Exception{
   Path assets=Paths.get("assets");Game g;
   try(var m=Files.newInputStream(assets.resolve("maps/"+level));var l=Files.newInputStream(assets.resolve("original/"+level+".lsc"))){
    g=new Game(m,l,level,id->{},new Random(9));
   }
   g.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(assets.resolve("original/"+level+".dat")));
   g.enableOriginalWhitePreview(level);g.enableNativeOpeningBodyTrial();
   RuntimeCamera c=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,sel);
   Scene s=scene(g);
   for(int tick=0;tick<180&&c.opening();tick++)g.stepRound(1f/Game.HZ,sel,true);

   long world=0,hud=0;
   float[] m=new float[16],v=new float[16],pos=new float[6];int ticks=0,frames=0,held=0,samples=0,hash=0,flips=0;
   double[] prev=null; double maxA=0,maxD=0;double a0=0,b0=0,c0=0;boolean crossing=false;
   for(long t=0;t<48000000L*225;t+=1000000000L/fps){
     if(t>=world){
       g.stepRound(1f/Game.HZ,sel,true);ticks++;world+=48000000L;
       hash=31*hash+Objects.hash(g.head,g.heading,g.units,g.score,g.ticks,g.currentQ,g.frac);
     }
     if(g.dying()||g.over||g.done)break;
     if(lag==0||frames%lag!=1){float dt=(t-hud)*1e-9f;hud=t;g.advanceVisual(dt);c.update(g,dt,sel,true);}
     long age=t-world+48000000L;
     c.beginPlayGeometry(g,g.frac,true);c.presentCurvedFrame(g,age,false,true);
     c.matrices(RuntimeCamera.worldCanvas(1080f/2410),m,v);
     s.activeFace=g.face(g.head);s.drawFace=s.activeFace;
     OriginalLiveOpeningBody body=g.nativeOpeningBody();
     section.invoke(s,g,body,SnakeMesh.HEAD,0,0);
     System.arraycopy(s.snakePartWorld,30,pos,0,3);
     c.translateCurvedBody(pos,0,6);
     double[] p=project(m,pos,0);
     int last=body.retained()-1;
     for(int j=2;j<=last;j+=2)section.invoke(s,g,body,SnakeMesh.RING,15,j);
     if((last&1)!=0)section.invoke(s,g,body,SnakeMesh.RING,15,last);
     section.invoke(s,g,body,SnakeMesh.TAIL,0,last);
     boolean now=body.apronRenderRing()!=null && body.apronRenderRing().active();
     if(now&&!crossing)flips++;
     crossing=now;
     double a=v[2],b=v[6],d=v[10],len=Math.sqrt(a*a+b*b+d*d);
     a/=len;b/=len;d/=len;
     double angle=2*Math.asin(Math.min(1,.5*Math.sqrt((a-a0)*(a-a0)+(b-b0)*(b-b0)+(d-c0)*(d-c0))))*180/Math.PI;
     if(prev!=null && now){
       samples++; if(angle<.001)held++;
       maxA=Math.max(maxA,angle);maxD=Math.max(maxD,Math.hypot(p[0]-prev[0],p[1]-prev[1]));
     }
     if(Boolean.getBoolean("trace")&&age<1000000000L/fps&&ticks>70&&ticks<95)
       System.out.printf("%d face%d-%d flip%.2f ring%b pitch%d target%d y%d angle%.2f x%.2f y%.2f%n",ticks,body.sourceFace(),body.reservedFace(),g.flip,now,c.chain.camera.view.f17c,c.body.angles[0],body.pose().y,angle,p[0],p[1]);
     a0=a;b0=b;c0=d;prev=p;frames++;
   }
   if(Boolean.getBoolean("verify") && (hash!=0x699ed73c || flips!=2 || samples==0 || held>1 ||
       !Double.isFinite(maxD+maxA) || maxA>950.0/fps || maxD>1650.0/fps))
     throw new AssertionError("exterior crossing "+fps+" Hz camera "+sel+" lag "+lag);
   System.out.printf(Locale.ROOT,"%dHz camera%d lag%d flips%d held%d/%d peak%.2f snout%.2f state%x%n",fps,sel,lag,flips,held,samples,maxA,maxD,hash);
 }
 public static void main(String[] args)throws Exception{
    for(int fps:new int[]{120,60})for(int sel:new int[]{2,3})for(int lag:new int[]{0,7})run("level-20",fps,sel,lag);
 }
}
