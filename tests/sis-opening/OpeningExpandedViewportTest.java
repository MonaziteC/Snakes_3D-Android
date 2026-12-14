package io.monazite.snakes;
import java.util.Arrays;

/** Demonstrates full-window target semantics; uses a projected procedural plane,
 * not a capture or assertion that real geometry covers every visible edge. */
final class OpeningExpandedViewportTest {
  static void require(boolean b,String msg){if(!b)throw new AssertionError(msg);}
  static int rgb(int v){return OriginalFrameBuffer.unpack444(v);}
  static int m(int c,int f){return OriginalFrameBuffer.multiply444(c,f);}
  static void view(int w,int h,int l,int t,int r,int b) throws Exception {
    RuntimeCamera.CanvasFit full=RuntimeCamera.worldCanvas(w/(float)h);
    float scale=full.sx*w/240f;
    require(Math.abs(scale-full.sy*h/320f)<.0005f&&full.shiftY==0,"nonuniform world scale");
    GameViewport safe=GameViewport.create(w,h,l,t,r,b);
    Game game=OriginalOpeningOverlayTest.level("level-03");
    OpeningFramebufferRasterTest.advance(game,80);
    int[] sourceGlyph=OpeningFramebufferRasterTest.overlay(game);
    int[] world=new int[w*h],text=new int[w*h],dst=new int[w*h];
    Arrays.fill(text,-1);
    int leftOrTop=-1,rightOrBottom=-1,title=-1,clock=-1;
    int direction=w/(float)h<.75f?0:1;
    for(int y=0,k=0;y<h;y++)for(int x=0;x<w;x++,k++){
      int refX=(int)Math.floor(120+(x+.5f-w*.5f)/scale);
      int refY=(int)Math.floor(160+(y+.5f-h*.5f)/scale);
      world[k]=((refX^refY)&8)==0?0x8bc:0xca8;
      if(refX>=0&&refX<240&&refY>=0&&refY<320){
        text[k]=sourceGlyph[refY*240+refX];
        if(text[k]>=0&&title<0&&refY<155)title=k;
        if(text[k]>=0&&clock<0&&refY>=155)clock=k;
      }
      if(direction==0&&x==w/2){
        if(y==0&&refY<0)leftOrTop=k;
        if(y==h-1&&refY>=320)rightOrBottom=k;
      }
      if(direction==1&&y==h/2){
        if(x==0&&refX<0)leftOrTop=k;
        if(x==w-1&&refX>=240)rightOrBottom=k;
      }
    }
    require(leftOrTop>=0&&rightOrBottom>=0&&title>=0&&clock>=0,"extension and text not exercised");
    final int a=leftOrTop,z=rightOrBottom;
    OpeningFramebufferStages comp=new OpeningFramebufferStages();
    int[] coords={title,clock};
    for(int factor=0;factor<=15;factor++){
      comp.submit(dst,1,world,text);
      require(rgb(dst[a])==m(world[a],factor)&&rgb(dst[z])==m(world[z],factor),"world edge cropped/post bypassed");
      for(int p:coords)require(rgb(dst[p])==m(text[p],factor),"overlay bypassed post");
    }
    for(int p:new int[]{a,z,title,clock}){
      int rgb=rgb(dst[p]);
      world[p]=-1;text[p]=-1; // point exposed in next submission
      require(rgb!=0,"unfaded sample missing");
    }
    int oldA=rgb(dst[a]),oldZ=rgb(dst[z]);
    comp.submit(dst,2,world,text);
    require(rgb(dst[a])==m(oldA,14)&&rgb(dst[z])==m(oldZ,14),"off-rectangle history has no residue");
    comp.submit(dst,2,world,text);
    require(rgb(dst[a])==m(m(oldA,14),14)&&rgb(dst[z])==m(m(oldZ,14),14),"duplicate submission ignores edge history");
    // Active Android screen-coordinates are not computed from the history buffer.
    GameViewportTest.view(w,h,l,t,r,b);
    OpeningHudPlacementTest.main(new String[0]);
    float pauseX=GameViewport.pauseLeft(safe.width)+GameViewport.PAUSE_WIDTH*.5f;
    float pauseY=GameViewport.pauseTop(safe.height)+GameViewport.PAUSE_HEIGHT*.5f;
    float px=safe.left+pauseX*safe.unit,py=safe.top+pauseY*safe.unit;
    require(Math.abs(safe.x(px)-pauseX)<.001f&&Math.abs(safe.y(py)-pauseY)<.001f,"pause mapping changed");
    System.out.printf("SIS_OPENING_EXTENDED_VIEW_PASS %dx%d s=%.6f edgeRGB=%03x/%03x pause=(%.1f,%.1f)%n",
        w,h,scale,rgb(dst[a]),rgb(dst[z]),px,py);
  }
  public static void main(String[] args)throws Exception{
    view(918,2048,0,45,0,38);
    view(2048,918,44,15,30,21);
  }
}
