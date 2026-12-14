package io.monazite.snakes;

final class OriginalDeathLifePixelsTest {
  private static void check(boolean pass) { if(!pass) throw new AssertionError(); }
  public static void main(String[] args) {
    for(int t=0;t<16;t++) for(int s=0;s<16;s++) for(int d=0;d<16;d++) {
      int src=OriginalFrameBuffer.pack444(s*0x111)|0xff000000;
      int dst=OriginalFrameBuffer.pack444(d*0x111)|0x55000000;
      int mix=(s*(t*4096/15)>>12)+(d*((15-t)*4096/15)>>12);
      check(OriginalDeathLifePixels.blendNativeWords(src,dst,t)==OriginalFrameBuffer.pack444(mix*0x111));
      check(OriginalDeathLifePixels.blendNativeWords(src&0xffffff,dst,t)==dst);
    }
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
    System.out.println("Native RGB444 life blend and spaced-pixel fixtures passed");
  }
}
