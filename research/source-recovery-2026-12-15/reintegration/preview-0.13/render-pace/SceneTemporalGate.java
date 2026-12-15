package io.monazite.snakes;
import java.nio.file.*;import java.io.*;import java.lang.reflect.*;import java.util.*;
public final class SceneTemporalGate {
 static final class Host extends Main { private long ns; @Override long presentationElapsed(Game g){return ns;} }
 static Host host()throws Exception{ Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);return (Host)((sun.misc.Unsafe)f.get(null)).allocateInstance(Host.class); }
 static int hash(float[] a,int off,int count){int h=1;for(int i=off;i<count;i++){if(!Float.isFinite(a[i]))throw new AssertionError("not finite");h=31*h+Float.floatToRawIntBits(a[i]);}return h;}
 static Game open(Path a,String name)throws Exception{
  try(InputStream m=Files.newInputStream(a.resolve("maps").resolve(name));InputStream l=Files.newInputStream(a.resolve("original").resolve(name+".lsc"))){
   Game g=new Game(m,l,name,id->{},new Random(0){@Override public int nextInt(int n){return 0;}});
   g.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(a.resolve("original").resolve(name+".dat")));return g;
  }
 }
 static void line(java.io.PrintWriter p, Scene s,Game g, int l,int t,int sub){
   int n=s.worldBeforeSnake*6;
   if(n<0 || n>s.count) throw new AssertionError("worldBeforeSnake "+n+" vs "+s.count);
   int bh=hash(s.data,n,s.count);
   p.printf("%02d %03d %d %d %d %d %d %d %08x %08x %08x %d %d %d %d %d %d\n",
    l,t,sub,g.head,g.tile(g.head),g.length,g.runtimeCamera.chain.camera.mode,Float.floatToRawIntBits(g.frac),
    bh,hash(s.ribData,0,s.ribCount),hash(s.vp,0,16),s.ribCount,s.count-n,g.runtimeCamera.introTick(),
    g.runtimeCamera.body.position[0],g.runtimeCamera.body.position[1],g.runtimeCamera.body.position[2]);
 }
 public static void main(String[] args)throws Exception{
   Path a=Paths.get(args[0]).toAbsolutePath();System.setProperty("assets",a.toString());
   boolean perf=args.length>1;
   PrintWriter out=new PrintWriter(new BufferedWriter(new OutputStreamWriter(System.out)));
   for(int l:new int[]{1,3,15,16,17,20,24,26}){
    if(perf&&l!=3&&l!=20&&l!=24&&l!=26)continue;
    String name=l==24?"level-24_boss4":String.format("level-%02d",l);
    Host h=host();Game g=open(a,name);h.screen=1;h.running=true;h.camera=0;h.game=g;
    if(l==1||l==3||l==20)g.enableNativeOpeningBodyTrial();
    g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
    Scene s=new Scene(h);s.onSurfaceCreated(null,null);s.onSurfaceChanged(null,1080,2400);
    int t=0;
    for(;t<700;t++){
     if(g.dying()||g.respawn!=null||g.over)break; // ownership reload separately.
     if(t>0){
       if(t>=134&&(t%49==0||t==134)){g.turn((t/49)%2==0?1:-1,1);g.finishTouchTurns();}
       g.stepRound(1f/Game.HZ,0,true);
     }
     int frames=t>=134?3:1;
     for(int sub=0;sub<frames;sub++){
       h.ns=15625000L*sub;
       if(t>=134)g.runtimeCamera.update(g,1f/64,0,false);
       if(!perf || t==134) {
        s.onDrawFrame(null);
        if(!perf) line(out,s,g,l,t,sub);
       }
     }
     if(perf&&t==134)break;
    }
    if(perf){
      h.ns=-1L;
      for(int i=0;i<540;i++){s.onDrawFrame(null);}
      long[] times=new long[9];
      for(int rep=0;rep<times.length;rep++){
        long start=System.nanoTime();
        for(int i=0;i<160;i++)s.onDrawFrame(null);
        times[rep]=(System.nanoTime()-start)/160;
      }
      Arrays.sort(times);
      out.printf("PERF level=%d tick=%d vertices=%d ribs=%d ns_median=%d min=%d max=%d\n",l,t,s.count/6,s.ribCount/6,times[4],times[0],times[8]);out.flush();
    }
   }
   out.flush();
 }
}
