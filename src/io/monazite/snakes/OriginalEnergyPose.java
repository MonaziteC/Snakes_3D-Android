package io.monazite.snakes;

/** CPickup's three-axis normal-display transform, distinct from explosion/floor. */
final class OriginalEnergyPose {
  private OriginalEnergyPose() {}
  // CLevel spawns with one immediate CPickup update (0x31fc0).
  static int scaleQ12(int liveUpdates) { return Math.min(8,Math.max(0,liveUpdates)) << 9; }
  static final int ORDINARY_TINT=0x00ff00; // 0x47af4: native RGB444 0x0f0.
  static int angle(int liveUpdates) { return (liveUpdates & 31) << 7; }
  // 470d0/470e0/470f0 use B*A => Ry*Rx*Rz*S for a column vertex.
  static void rotate(float x,float y,float z,float scale,float c,float s,float[] out) {
    float a=c*x-s*y,b=s*x+c*y; // Z
    float e=c*b-s*z,f=s*b+c*z; // X
    out[0]=(c*a+s*f)*scale;    // Y
    out[1]=e*scale;
    out[2]=(-s*a+c*f)*scale;
  }
}
