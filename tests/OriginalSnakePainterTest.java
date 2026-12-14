package io.monazite.snakes;

final class OriginalSnakePainterTest {
  static void eq(int a,int b){if(a!=b)throw new AssertionError(a+" != "+b);}
  static int[] point(int i,int pitch) {
    int p=i*3;int[] a=new int[3];
    OriginalSnakeMaterial.flatHeadVertexQ12(SnakeMesh.HEAD[p],SnakeMesh.HEAD[p+1],SnakeMesh.HEAD[p+2],0,pitch,a);
    return a;
  }
  static int mode2Intensity(int face,boolean visibleAdapter) {
    int pitch=face==1?0:2048;int[][] p={point(0,pitch),point(1,pitch),point(5,pitch)};
    if(visibleAdapter)for(int[] v:p){if(face==1)v[0]*=-1;v[1]*=-1;}
    int[] n=new int[3],l=new int[3];
    OriginalSnakeMaterial.normalQ12(p[0],p[1],p[2],2,n);
    OriginalSnakeMaterial.playerLightQ12(l);
    return OriginalSnakeMaterial.factor(OriginalSnakeMaterial.dotQ12(n[0],n[1],n[2],l[0],l[1],l[2]),4096);
  }
  static void painter(int activeTerrainFace,int headFace,boolean lineFirst,int expectedLine,int expectedTri){
    int pitch=headFace==1?0:2048;
    boolean opposed=OriginalSnakeMaterial.oppositeSorterClass(activeTerrainFace,OriginalSnakeMaterial.ringFaceClass(pitch));
    // Real edge HEAD_EDGE(2,7) is bordered by real triangle HEAD_F(6,2,7).
    // Integer depth fixture: axis-aligned yaw0 view translated by +2 Q12 units.
    int z2=8192+point(2,pitch)[2],z6=8192+point(6,pitch)[2],z7=8192+point(7,pitch)[2];
    int line=OriginalSnakeMaterial.lineDepthKey(z2,z7,OriginalSnakeMaterial.lineBias(true,opposed));
    int tri=OriginalSnakeMaterial.triangleDepthKey(z6,z2,z7,OriginalSnakeMaterial.faceBias(true,opposed));
    eq(line,expectedLine);eq(tri,expectedTri);
    if(OriginalSnakeMaterial.strictlyPaintedBefore(line,tri)!=lineFirst)throw new AssertionError();
  }
  public static void main(String[] args) {
    int[] light=new int[3];
    OriginalSnakeMaterial.playerLightQ12(light);
    eq(light[0],1519);eq(light[1],-3040);eq(light[2],2279);
    eq(OriginalSnakeMaterial.shade444(0xf00,0,4096),0xb00);
    eq(mode2Intensity(1,false),9);eq(mode2Intensity(0,false),14);
    eq(mode2Intensity(1,true),15);eq(mode2Intensity(0,true),15);
    painter(1,1,false,7168,8182);
    painter(1,0,true,6400,5386);
    painter(0,0,false,4352,5366);
    painter(0,1,true,9216,8202);
    if(OriginalSnakeMaterial.strictlyPaintedBefore(1,1))throw new AssertionError("ties are not ordered by key");
    System.out.println("SIS head geometry RGB444 and native white-edge painter ordering verified.");
  }
}
