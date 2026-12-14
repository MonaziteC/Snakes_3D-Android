package io.monazite.snakes;
final class OriginalSnakeHeadPoseTest {
  static void check(boolean ok){if(!ok)throw new AssertionError();}
  public static void main(String[] args) {
    for(int target=0;target<=1;target++){
      int f=1-target;
      float a=OriginalSnakeHeadPose.tilt(f,target,0);
      float b=OriginalSnakeHeadPose.tilt(f,target,2048);
      float c=OriginalSnakeHeadPose.tilt(f,target,4096);
      float forward=28672/32768f;
      check(Math.abs(Math.cos(a)+1)<1e-5);
      check(Math.abs(Math.cos(c)-1)<1e-5);
      check(-forward*Math.sin(b)>.874f);
      check(OriginalSnakeHeadPose.localBodyTilt(true)==a);
      check(OriginalSnakeHeadPose.localBodyTilt(false)==c);
      check(OriginalSnakeHeadPose.tilt(target,target,1400)==0f);
    }
    System.out.println("Native head pitch: forward, vertical and forward with destination-face basis on both crossings.");
  }
}
