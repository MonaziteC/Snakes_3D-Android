package io.monazite.snakes;
final class OriginalSnakeMaterialTest {
  static void eq(int a,int b){if(a!=b)throw new AssertionError(a+" != "+b);}
  public static void main(String[] args) {
    int[] dir=new int[3], n=new int[3];
    OriginalSnakeMaterial.playerLightQ12(dir);
    eq(dir[0],1519);eq(dir[1],-3040);eq(dir[2],2279);
    OriginalSnakeMaterial.normalQ12(new int[]{0,0,0},new int[]{4096,0,0},new int[]{0,4096,0},1,n);
    eq(n[2],4096);
    OriginalSnakeMaterial.normalQ12(new int[]{0,0,0},new int[]{4096,0,0},new int[]{0,4096,0},2,n);
    eq(n[2],-4096);
    eq(OriginalSnakeMaterial.factor(-4096,4096),8);
    eq(OriginalSnakeMaterial.factor(0,4096),12);
    eq(OriginalSnakeMaterial.factor(4096,4096),15);
    eq(OriginalSnakeMaterial.shade444(0xf00,0,4096),0xb00); // LUT separate truncation makes 15*12 yield 11
    eq(OriginalSnakeMaterial.shade444(0xf00,4096,4096),0xf00);
    eq(OriginalSnakeMaterial.lineBias(true,true),-1024);
    eq(OriginalSnakeMaterial.lineBias(true,false),1024);
    eq(OriginalSnakeMaterial.lineBias(false,true),-3072);
    eq(OriginalSnakeMaterial.lineBias(false,false),3072);
    eq(OriginalSnakeMaterial.lineDepthKey(0x11000,0x10000,1024),0xfc00);
    eq(OriginalSnakeMaterial.lineDepthKey(0x11000,0x10000,-1024),0x10400);
    System.out.println("Native snake RGB444 light direction, signed shading and line ordering keys passed.");
  }
}
