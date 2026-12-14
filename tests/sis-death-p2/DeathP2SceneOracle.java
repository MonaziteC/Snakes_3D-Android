package io.monazite.snakes;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import javax.imageio.ImageIO;

/** Independent destination/mask oracle. No app globals or GLES dependency. */
final class DeathP2SceneOracle {
  static final int W=240,H=320,SW=56,SH=17;
  // Two LUTs floor in Q12 before summing. Canvas SRC_OVER equivalence is false.
  static int component(int source, int destination, int factor) {
    return (((source>>>4)*((factor<<12)/15))>>12)
        + (((destination>>>4)*(((15-factor)<<12)/15))>>12);
  }
  static int over(int src,int dst,int factor) {
    if((src>>>24)==0)return dst;
    int out=0xff000000;
    // Reference display expansion; these RGB444 nibbles, not the low bits
    // of an arbitrary destination, are the mathematical acceptance target.
    for(int shift=0;shift<=16;shift+=8)
      out |= 17*component((src>>>shift)&255,(dst>>>shift)&255,factor)<<shift;
    return out;
  }
  static int[] compose(int[] world,int[] art,int[] centers,int factor) {
    int[] out=world.clone();
    for(int i=0;i<centers.length;i+=2) {
      int x=centers[i]-28,y=centers[i+1]-8;
      for(int py=0;py<SH;py++)for(int px=0;px<SW;px++){
        int dx=x+px,dy=y+py;
        if(dx<0||dx>=W||dy<0||dy>=H)continue;
        int at=dy*W+dx;
        out[at]=over(art[py*SW+px],out[at],factor);
      }
    }
    return out;
  }
  static int[] frame(int seed){
    int[] pixels=new int[W*H];
    // In each channel x, y and frame number alter low bits *and* high nibble.
    for(int y=0;y<H;y++)for(int x=0;x<W;x++)
      pixels[y*W+x]=0xff000000|((x*19+y*7+seed*53)&255)<<16
          |((x*5+y*17+seed*41)&255)<<8|((x*11+y*29+seed*89)&255);
    return pixels;
  }
  static int[] flip(int[] art){
    int[] out=new int[art.length];
    for(int y=0;y<SH;y++)System.arraycopy(art,(SH-1-y)*SW,out,y*SW,SW);
    return out;
  }
  static void check(boolean yes,String why){if(!yes)throw new AssertionError(why);}
  public static void main(String[] args)throws Exception{
    BufferedImage life=ImageIO.read(new File("assets/sprites/life.png"));
    check(life.getWidth()==SW&&life.getHeight()==SH,"asset extent");
    int[] art=life.getRGB(0,0,SW,SH,null,0,SW);
    final int[] centers={63,284,120,284,177,284};
    for(int tint=0;tint<16;tint++){
      int[] old=frame(0),world=frame(1),next=compose(world,art,centers,tint);
      int mask=0,skips=0,colorChecks=0;
      for(int i=0;i<centers.length;i+=2)for(int y=0;y<SH;y++)for(int x=0;x<SW;x++){
        int at=(centers[i+1]-8+y)*W+centers[i]-28+x,src=art[y*SW+x];
        if((src>>>24)==0){check(next[at]==world[at],"transparent byte changed");skips++;}
        else{
          mask++;
          if(tint==15)check(next[at]==over(src,0,15),"opaque endpoint");
          if(tint==4||tint==7)for(int sh=0;sh<=16;sh+=8)if(((next[at]>>>sh)&255)!=( ((src>>>sh)&255)*tint + ((world[at]>>>sh)&255)*(15-tint) )/15)colorChecks++;
        }
      }
      check(mask==3*482&&mask+skips==3*SW*SH,"source opaque/transparent footprint");
      check(next[0]==world[0]&&next[W*H-1]==world[W*H-1],"uncovered frame unchanged");
      if(tint==4||tint==7){
        check(colorChecks>0,"sentinel must reject a single post-blend rounding");
        // Real life.png is approximately/sometimes exactly symmetric after
        // low-factor quantization. Force a deliberately asymmetric test texture.
        int[] directed=art.clone();
        directed[0]=0xffffffff;directed[(SH-1)*SW]=0;
        int[] directedExpected=compose(world,directed,centers,tint);
        check(!Arrays.equals(directedExpected,compose(world,flip(directed),centers,tint)),"sentinel must detect flipped mask");
        check(!Arrays.equals(next,compose(world,art,new int[]{64,284,121,284,178,284},tint)),"sentinel must detect one-pixel drift");
        int[] fromOld=compose(old,art,centers,tint);
        int stale=0;
        for(int i=0;i<centers.length;i+=2)for(int y=0;y<SH;y++)for(int x=0;x<SW;x++)
          if((art[y*SW+x]>>>24)!=0){
            int at=(centers[i+1]-8+y)*W+centers[i]-28+x;
            if(next[at]!=fromOld[at])stale++;
          }
        check(stale>0,"sentinel must detect stale destination even inside opaque mask");
      }
    }
    System.out.println("P2 fixture detects stale RGB444 destination, alpha/mask flips and one-pixel drift.");
  }
}
