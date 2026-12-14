package io.monazite.snakes;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.zip.CRC32;

/** Headless CPU reference, not Android framebuffer capture or native glyph parity. */
final class OpeningFramebufferRasterTest {
  static final int W=240,H=320,N=W*H;
  static int[] layer(BufferedImage im){
    int[] a=im.getRGB(0,0,W,H,null,0,W);
    for(int i=0;i<N;i++){
      int p=a[i]; a[i]=(p>>>24)==0?-1:((p>>>12)&0xf00)|((p>>>8)&0xf0)|((p>>>4)&15);
    }
    return a;
  }
  static int[] world(int frame){
    BufferedImage im=new BufferedImage(W,H,BufferedImage.TYPE_INT_ARGB);
    Graphics2D g=im.createGraphics();
    g.setColor(new Color(0x88aaee));
    g.fillRect(frame==0?83:113,55,43,30); // world behind real rendered title
    g.drawLine(10,250,230,250);
    g.dispose(); return layer(im);
  }
  static void centered(Graphics2D g,String str,int x,int y){
    g.drawString(str,x-g.getFontMetrics().stringWidth(str)/2,y);
  }
  static int[] overlay(Game game){
    OriginalIntro i=game.runtimeCamera.chain.intro;
    int p=i.phase(), t=i.counter();
    BufferedImage im=new BufferedImage(W,H,BufferedImage.TYPE_INT_ARGB);
    Graphics2D g=im.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
    g.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));
    int s=OriginalOpeningOverlay.titleShade(p,t);
    if(s>=0){
      g.setColor(new Color(s*0x111111));
      centered(g,"LEVEL 03",OriginalOpeningOverlay.X_TITLE,OriginalOpeningOverlay.Y_TITLE);
    }
    if(OriginalOpeningOverlay.clockVisible(p,t)){
      g.setColor(Color.WHITE);
      g.drawString(Integer.toString(OriginalOpeningOverlay.openingSeconds(p,t,game.limit)),
          OriginalOpeningOverlay.clockX(p,t), OriginalOpeningOverlay.clockY(p,t));
    }
    g.dispose();return layer(im);
  }
  static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
  static void advance(Game game,int tick){
    while(game.runtimeCamera.introTick()<tick)game.stepRound(.046874f,0,true);
  }
  static long crc(int[] words){
    CRC32 c=new CRC32();
    for(int v:words){c.update(v>>>24);c.update(v>>>16);c.update(v>>>8);c.update(v);}
    return c.getValue();
  }
  static int rgb(int v){return OriginalFrameBuffer.unpack444(v);}
  static int m(int c,int f){return OriginalFrameBuffer.multiply444(c,f);}
  public static void main(String[] args)throws Exception{
    Game game=OriginalOpeningOverlayTest.level("level-03");
    advance(game,80);
    int tick=game.runtimeCamera.introTick(), n=0;
    int[] w=world(0),txt=overlay(game),f=new int[N];
    int overlap=-1, clock=-1;
    for(int a=0;a<N;a++)if(txt[a]>=0){
      n++;
      if(w[a]>=0)overlap=a;
      if(a/W>=155)clock=a;
    }
    check(n>100&&overlap>=0&&clock>=0,"rendered title overlaps world, and clock has glyph pixels");
    OpeningFramebufferStages c=new OpeningFramebufferStages();
    long c7=0,c8=0;
    for(int factor=0;factor<=15;factor++){
      c.submit(f,game.runtimeCamera.introFramebufferMode(),w,txt);
      check(game.runtimeCamera.introTick()==tick,"world tick changed during repeated render");
      check(rgb(f[overlap])==m(txt[overlap],factor),"post must affect current title, not just world");
      check(rgb(f[clock])==m(txt[clock],factor),"post must affect current clock");
      check(rgb(f[250*W+11])==m(w[250*W+11],factor),"post must affect world");
      if(factor==7)c7=crc(f);
      if(factor==8)c8=crc(f);
    }
    check(c7!=c8&&c.commits()==16,"duplicate tick must commit and update palette");
    advance(game,115);
    w=world(0);txt=overlay(game);
    // Palette fade is spent, so isolate mode-2 residue from a bright previous clock glyph.
    c.submit(f,game.runtimeCamera.introFramebufferMode(),w,txt);
    int[] prev=Arrays.copyOf(f,N);
    advance(game,132);
    w=world(1);txt=overlay(game);
    int faded=-1;
    for(int a=155*W;a<180*W;a++)if(rgb(prev[a])==0xfff&&w[a]<0&&txt[a]<0){faded=a;break;}
    check(faded>=0,"moving clock exposes old glyph at final overlay slide");
    c.submit(f,game.runtimeCamera.introFramebufferMode(),w,txt);
    check(rgb(f[faded])==0xddd,"old uncovered clock pixel retained on full-frame history");
    c.submit(f,game.runtimeCamera.introFramebufferMode(),w,txt);
    check(game.runtimeCamera.introTick()==132&&rgb(f[faded])==0xccc,"duplicate tick decays old clock again");
    System.out.printf("SIS_OPENING_RASTER_REFERENCE_PASS titleclock=%d overlap=(%d,%d) CRC7=%08x CRC8=%08x old=(%d,%d) fff->ddd->ccc%n",n,overlap%W,overlap/W,c7,c8,faded%W,faded/W);
  }
}
