package io.monazite.snakes;

/** Native body pitch uses one Q12 half turn on a vertical transition
 * (41ef0..41f30, 427e8..42844). The scene's local outward Y is measured
 * from the destination face, so both crossings share a -pi to 0 pitch arc. */
final class OriginalSnakeHeadPose {
  private OriginalSnakeHeadPose() {}
  static float tilt(int sourceFace,int targetFace,int faceStepQ12) {
    if(sourceFace==targetFace)return 0f;
    int step=Math.max(0,Math.min(4096,faceStepQ12));
    return (step-4096)*(float)(Math.PI/4096.0);
  }
  static float localBodyTilt(boolean oppositeFace) {
    return oppositeFace?-(float)Math.PI:0f;
  }
}
