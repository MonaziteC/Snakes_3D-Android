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

  /** Head and usual body polyline use signed key bias, not width/lift
   * (3f0fc/3f114, 3f7c0/3f7d8 and 08e2c..08e38).
   * Caller must supply the original renderer-selected face match, not merely logical side. */
  static int lineBias(boolean head,boolean sameRenderFace) {
    int amount=head?1024:3072;
    return sameRenderFace?-amount:amount;
  }
  static int lineDepthKey(int endpoint0Depth,int endpoint1Depth,int bias) {
    return Math.min(endpoint0Depth,endpoint1Depth)-bias;
  }
}
