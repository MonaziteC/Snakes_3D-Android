package io.monazite.snakes;
/** Surface projection derived from CLevel mode-7 matrix builder (decoded ARM 0x34f84).
 * Q12 radius and angle step are recovered; continuous interpolation between original
 * column transforms is an Android rendering adaptation, not the original rasterizer.
 */
final class BoardGeometry {
  static final float SEPARATION = 1f;
  // Local X/Z vertices recovered at CLevel 0x33904..0x33e14; world units are Q12.
  static final int[] SQUARE_RIM = {-4096,-4096, 4096,-4096, 4096,4096, -4096,4096};
  static final int[] HEX_RIM = {-4096,-2364, -4096,2364, 0,4729, 4096,2364, 4096,-2364, 0,-4729};
  static final int WALL_TOP_Q12 = 8192;
  // Original wall matrix [1,1] is ±2048 Q12, not a Y translation.
  static final int WALL_HEIGHT_SCALE_Q12 = 2048;
  static float wallHeight() { return halfWorld(OriginalCameraTarget.mul(WALL_TOP_Q12,WALL_HEIGHT_SCALE_Q12)); }
  static int[] terrainRim(boolean hex) { return hex ? HEX_RIM : SQUARE_RIM; }
  static float halfWorld(int q12) { return q12 / 8192f; }
  static float surface(int side,int active) { return side==active?0f:-SEPARATION; }
  static float normal(int side,int active) { return side==active?1f:-1f; }
  static float y(float height,int side,int active) { return surface(side,active)+normal(side,active)*height; }
  static int radiusQ12(int n,int angle) {
    if (angle==0) return 0;
    int divisor=(angle*25739)>>12;
    return (int)(((long)(1073741824/divisor)*(n<<13))>>18);
  }
  static final class Curve {
    final float radius, step;
    Curve(int mode,int n,int side,int bend) {
      int angle=-Math.min(1024,Math.max(0,bend));
      if(mode!=7||angle==0){radius=step=0;return;}
      int sign=side==1?1:-1;
      // Opposite face coordinates expressed in the tangent frame of the active surface.
      radius=sign*(-radiusQ12(n,angle)/8192f)+SEPARATION/2;
      step=sign*(-angle/n)*(float)(2*Math.PI/4096);
    }
    boolean curved(){return step!=0;}
    void project(float x,float y,float z,float[] out) {
      if(!curved()){out[0]=x;out[1]=y;out[2]=z;return;}
      double a=x*step, s=Math.sin(a), c=Math.cos(a);
      out[0]=(float)((radius+y)*s);
      out[1]=(float)((radius+y)*(c-1)+y);
      out[2]=z;
    }
  }
}
