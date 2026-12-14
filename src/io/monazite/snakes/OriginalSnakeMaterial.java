package io.monazite.snakes;

/** Pure Q12/RGB444 reference for the original CSnakeBody primitive submission.
 * Caller supplies projection-before-view world points and native material/face class.
 * No assumption that numerical depth keys are GLES depth coordinates. */
final class OriginalSnakeMaterial {
  private OriginalSnakeMaterial() {}

  static final int PLAYER_BASE_444=0xf00; // 446cc..446e0, player slot zero
  static final int EDGE_444=0xfff;         // 3f618 default at 3e9dc
  static final int SPECIAL_EDGE_444=0x888; // 3f61c override at 3ea08
  static final int HEAD_LINE=289;
  static final int FACE=49;

  private static int mul(int a, int b) { return (int)(((long)a*b)>>12); }
  static int dotQ12(int x,int y,int z,int a,int b,int c) {
    return mul(x,a)+mul(y,b)+mul(z,c);
  }
  static void normalizeQ12(int x,int y,int z,int[] out) {
    final int sq=dotQ12(x,y,z,x,y,z);
    final int length=OriginalCameraSpecial.sqrtQ12(sq);
    if(length==0) {out[0]=x;out[1]=y;out[2]=z;return;}
    final int r=1073741824/length;
    out[0]=(int)(((long)x*r)>>18);
    out[1]=(int)(((long)y*r)>>18);
    out[2]=(int)(((long)z*r)>>18);
  }
  static void playerLightQ12(int[] out) { normalizeQ12(2048,-4096,3072,out); }

  /** Primitive49 computes a signed normal, with vertex order keyed by gfx+508.
   * 097d4..09850 uses (B-A) x (C-A) for value1 and reversed for value2.
   * Each Q12 product truncates separately as in 6e204. */
  static void normalQ12(int[] a,int[] b,int[] c,int faceWinding,int[] out) {
    if(faceWinding!=1&&faceWinding!=2) throw new IllegalArgumentException();
    int[] v=faceWinding==1?b:c,w=faceWinding==1?c:b;
    int vx=v[0]-a[0],vy=v[1]-a[1],vz=v[2]-a[2];
    int wx=w[0]-a[0],wy=w[1]-a[1],wz=w[2]-a[2];
    normalizeQ12(mul(vy,wz)-mul(vz,wy),mul(vz,wx)-mul(vx,wz),mul(vx,wy)-mul(vy,wx),out);
  }

  /** 09870..0993c. The raw shader gate and palette construction stay with caller. */
  static int factor(int signedDot,int intensityQ12) {
    int light=mul(2048,intensityQ12);
    int bias=2048+mul(signedDot,light);
    int factor=mul(4096+bias,2048)>>8;
    return Math.min(15,Math.max(0,factor));
  }
  static int shade444(int base444,int signedDot,int intensityQ12) {
    return OriginalFrameBuffer.multiply444(base444,factor(signedDot,intensityQ12));
  }

  /** With CLevel mode2 the column and z placement only translate. This is the
   * lighting geometry for the ordinary HEAD, not the Android visible mesh.
   * 3ee20..3ee30 scale by a quarter; 3ef24..3ef6c compose native Y(-yaw)*X(-pitch).
   * No center translation is necessary for a triangle normal. */
  static void flatHeadVertexQ12(int x,int y,int z,int rawYaw,int rawPitch,int[] out) {
    int[] rot=OriginalView.compose(OriginalView.rx(-rawPitch),OriginalView.ry(-rawYaw));
    x>>=2;y>>=2;z>>=2;
    for(int i=0;i<3;i++) {
      int row=i*4;
      out[i]=(int)(((long)rot[row]*x+(long)rot[row+1]*y+(long)rot[row+2]*z)>>12);
    }
  }

  /** Original body draw-role classification, not simply a z-test:
   * 3edf8 gives 1-activeFace; 3ee04 gives head face or
   * 3f2e8..3f30c gives ordinary historical ring class (pitch0/pitch2048/other). */
  static int ringFaceClass(int pitchQ12) {
    return (pitchQ12&4095)==0?1:(pitchQ12&4095)==2048?0:2;
  }
  static boolean oppositeSorterClass(int activeTerrainFace,int ringFaceClass) {
    return activeTerrainFace==0?ringFaceClass==1:ringFaceClass==0;
  }
  static int faceBias(boolean head,boolean oppositeSorterClass) {
    int amount=head?10:1536;
    return oppositeSorterClass?-amount:amount;
  }
  static int lineBias(boolean head,boolean oppositeSorterClass) {
    int amount=head?1024:3072;
    return oppositeSorterClass?-amount:amount;
  }
  /** 67a8 sorts signed keys descending; equal commands can swap. */
  static boolean strictlyPaintedBefore(int a,int b){return a>b;}
  static int triangleDepthKey(int za,int zb,int zc,int bias) {
    return Math.min(za,Math.min(zb,zc))-bias;
  }
  static int lineDepthKey(int endpoint0Depth,int endpoint1Depth,int bias) {
    return Math.min(endpoint0Depth,endpoint1Depth)-bias;
  }
}
