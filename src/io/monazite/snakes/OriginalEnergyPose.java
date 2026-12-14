package io.monazite.snakes;

/** CPickup's three-axis normal-display transform, distinct from explosion/floor. */
final class OriginalEnergyPose {
  private OriginalEnergyPose() {}
  static int angle(int liveUpdates) { return (liveUpdates & 31) << 7; }
  // 470d0/470e0/470f0 use B*A => Ry*Rx*Rz*S for a column vertex.
  static void rotate(float x,float y,float z,float scale,float c,float s,float[] out) {
    float a=c*x-s*y,b=s*x+c*y; // Z
    float e=c*b-s*z,f=s*b+c*z; // X
    out[0]=(c*a+s*f)*scale;    // Y
    out[1]=e*scale;
    out[2]=(-s*a+c*f)*scale;
  }
  /** Newly active native route creates one CPickup at each forward sweep node;
   * the source may refuse a node occupied by another object (31e98–31ea4).
   * Rule progress and collisions remain untouched by this render-only view. */
  static boolean revealed(int node,int progress,int age,int count) {
    return node>=progress && node<count && node<=age;
  }
}
