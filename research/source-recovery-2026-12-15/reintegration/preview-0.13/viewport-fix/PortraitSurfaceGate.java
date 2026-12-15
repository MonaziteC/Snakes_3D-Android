package io.monazite.snakes;
import java.nio.file.*;
public final class PortraitSurfaceGate {
 public static void main(String[] argv)throws Exception{
  Path assets=Paths.get(argv[0]).toAbsolutePath();System.setProperty("assets",assets.toString());
  for(String level:new String[]{"level-01","level-17","level-26"}){
   Main host=SceneRecoveredBodySmoke.noAndroidWindow();
   host.screen=1;host.running=true;host.camera=0;
   Game g=SceneRecoveredFrameOracle.open(assets,level);host.game=g;
   g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
   Scene s=new Scene(host);
   s.onSurfaceCreated(null,null);
   for(int[] size:new int[][]{{480,640},{720,1600},{1080,2400},{1440,3120},{1600,720}}){
    int w=size[0],h=size[1];s.onSurfaceChanged(null,w,h);
    RuntimeCamera.CanvasFit f=s.originalCanvas;
    int[] fitted=f.pixels(w,h);
    float[] projected={1,1,0,0,1,1,0,0,1,1,0,0,1,1,0,0};
    SisPresentationMath.fitProjection(projected,w,h,w/2,h/3);
    if(!(Float.isFinite(projected[0])&&Float.isFinite(projected[1])&&projected[0]>0&&projected[1]>0)) throw new AssertionError("tutorial projection invalid");
    if(!(Float.isFinite(f.sy)&&f.sy>0)) throw new AssertionError(w+"x"+h+" collapsed: sy="+f.sy);
    if (!(Float.isFinite(f.sx)&&Float.isFinite(f.sy)&&f.sx>0&&f.sy>0&&fitted[2]>1&&fitted[3]>1))
      throw new AssertionError(w+"x"+h+" collapsed: sx="+f.sx+" sy="+f.sy+" height="+fitted[3]);
    s.onDrawFrame(null);
    int vp=SceneRecoveredFrameOracle.hash(1,s.vp,16);
    if (!(Math.abs(s.vp[1])+Math.abs(s.vp[5])+Math.abs(s.vp[9])>0f))
      throw new AssertionError("projection lost vertical extent");
    System.out.printf("%s %dx%d %.6f %.6f %d %d vp=%08x%n",level,w,h,f.sx,f.sy,fitted[2],fitted[3],vp);
   }
  }
 }
}
