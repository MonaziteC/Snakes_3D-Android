package io.monazite.snakes;
import java.nio.file.Path;
import javax.imageio.ImageIO;
final class OriginalClockPlacementTest {
  static void check(boolean ok){if(!ok)throw new AssertionError();}
  static void view(int w,int h,int l,int t,int r,int b){
    GameViewport v=GameViewport.create(w,h,l,t,r,b);
    OpeningHudPlacement p=new OpeningHudPlacement(v.width,v.height);
    float size=p.clockSize()*v.unit, fitted=OriginalClockPlacement.extentPx(size);
    check(fitted>=1&&fitted<=size&&fitted==(int)fitted);
    if(size>=22)check(fitted%22==0);
    for(int frame=0;frame<133;frame++){
      int phase=frame<100?1:2,k=frame<100?frame:frame-100;
      float rawX=v.left+p.clockX(phase,k)*v.unit,rawY=v.top+p.clockY(phase,k)*v.unit;
      float x=OriginalClockPlacement.snapPx(rawX,size,fitted),y=OriginalClockPlacement.snapPx(rawY,size,fitted);
      check(x==(int)x&&y==(int)y);
      check(x>=l&&y>=t&&x+fitted<=w-r&&y+fitted<=h-b);
      if(frame<116) {
        check(x+fitted<=v.left+(p.originalLeft+102*p.scale)*v.unit);
        check(y+fitted<=v.top+(p.originalTop+197*p.scale)*v.unit);
      }
    }
  }
  public static void main(String[] args)throws Exception{
    var bits=ImageIO.read(Path.of("assets/sprites/clock.png").toFile());
    check(bits.getWidth()==22&&bits.getHeight()==9*22);
    java.util.Set<Integer> frames=new java.util.HashSet<>();
    for(int f=0;f<9;f++)frames.add(java.util.Arrays.hashCode(bits.getRGB(0,f*22,22,22,null,0,22)));
    check(frames.size()==9);
    view(918,2048,0,45,0,38);view(360,640,0,24,0,26);
    view(1600,2560,12,0,32,40);view(2048,918,44,15,30,21);
    System.out.println("NATIVE_CLOCK_NINE_FRAMES_NEAREST_SAFE_PASS");
  }
}
