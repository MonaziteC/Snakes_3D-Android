package io.monazite.snakes;

final class OriginalDeathLifePixelsTest {
  private static void check(boolean pass) { if(!pass) throw new AssertionError(); }
  public static void main(String[] args) throws Exception {
    for(int t=0;t<16;t++) for(int s=0;s<16;s++) for(int d=0;d<16;d++) {
      int src=OriginalFrameBuffer.pack444(s*0x111)|0xff000000;
      int dst=OriginalFrameBuffer.pack444(d*0x111)|0x55000000;
      int mix=(s*(t*4096/15)>>12)+(d*((15-t)*4096/15)>>12);
      check(OriginalDeathLifePixels.blendNativeWords(src,dst,t)==OriginalFrameBuffer.pack444(mix*0x111));
      check(OriginalDeathLifePixels.blendNativeWords(src&0xffffff,dst,t)==dst);
    }
    // Distinct R/G/B inputs prove the channels are masked independently.
    int src=OriginalFrameBuffer.pack444(0xe08)|0xff000000, dst=OriginalFrameBuffer.pack444(0x194);
    int mix=OriginalFrameBuffer.multiply444(0xe08,7)+OriginalFrameBuffer.multiply444(0x194,8);
    check(OriginalDeathLifePixels.blendNativeWords(src,dst,7)==OriginalFrameBuffer.pack444(mix));
    int[] image=new int[56*17], dest=new int[240*320];
    image[8*56+28]=0xffffbb22;
    image[8*56+29]=0xff775533;
    image[0]=0xff445566;
    OriginalDeathLifePixels.scatterArgb(image,dest,240,320,1);
    check(dest[160*240+120]==image[8*56+28] && dest[160*240+121]==image[8*56+29]);
    check(dest[152*240+92]==image[0]);
    OriginalDeathLifePixels.scatterArgb(image,dest,240,320,8);
    check(dest[160*240+120]==image[8*56+28] && dest[160*240+128]==image[8*56+29]);
    check(dest[160*240+121]==0);
    check(java.util.Arrays.stream(dest).filter(v->v!=0).count()==2);
    java.awt.image.BufferedImage asset=javax.imageio.ImageIO.read(new java.io.File("assets/sprites/life.png"));
    check(asset.getWidth()==56&&asset.getHeight()==17);
    asset.getRGB(0,0,56,17,image,0,56);
    int[] ticks={1,2,8,15};
    int[][] bounds={{482,92,147,152,168},{482,64,174,144,176},{302,0,232,96,224},{144,0,225,100,220}};
    for(int i=0;i<ticks.length;i++){
      OriginalDeathLifePixels.scatterArgb(image,dest,240,320,ticks[i]);
      int n=0,minX=240,maxX=-1,minY=320,maxY=-1;
      for(int p=0;p<dest.length;p++)if(dest[p]!=0){
        n++;minX=Math.min(minX,p%240);maxX=Math.max(maxX,p%240);
        minY=Math.min(minY,p/240);maxY=Math.max(maxY,p/240);
      }
      check(java.util.Arrays.equals(bounds[i],new int[]{n,minX,maxX,minY,maxY}));
    }
    System.out.println("Native RGB444 blend + original 56×17 asset scatter fixtures passed");
  }
}
