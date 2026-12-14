package io.monazite.snakes;

final class OriginalSnakeRingStationsTest {
  static void eq(float a,float b){if(Math.abs(a-b)>1e-5f)throw new AssertionError(a+" != "+b);}
  static void slots() {
    for(int i=0;i<8;i++)if(OriginalSnakeRingStations.visibleHistoryRecord(i)!=(i==2||i==4||i==6))throw new AssertionError();
    eq(OriginalSnakeRingStations.firstDistance(0),.5f);
    eq(OriginalSnakeRingStations.firstDistance(.125f),.625f);
    eq(OriginalSnakeRingStations.firstDistance(.25f),.5f);
    eq(OriginalSnakeRingStations.firstDistance(.625f),.625f);
    eq(OriginalSnakeRingStations.firstDistance(.9f),.65f);
    // A cell border does not create a seam if the next even record is further away.
    eq(OriginalSnakeRingStations.skipGap(.625f,.125f),.5f);
    eq(OriginalSnakeRingStations.skipGap(.5f,.3f),.2f);
  }
  static void visibleStationAt(float phase,float x) {
    float first=OriginalSnakeRingStations.firstDistance(phase);
    eq(phase-first,x);
    eq(phase-first-OriginalSnakeRingStations.VISIBLE_INTERVAL,x-.5f);
  }
  public static void main(String[]args)throws Exception {
    slots();
    Game straight=OriginalFlipProjectionTest.open("level-03");
    if(straight.edgeMode()||straight.dirs!=4)throw new AssertionError();
    int old=straight.head;
    straight.wait=false;straight.length=1;straight.goal=2;straight.move();
    if(straight.head==old||straight.face(old)!=straight.face(straight.head))throw new AssertionError();
    visibleStationAt(.625f,0f);
    for(int face=0;face<=1;face++){
      Game curved=OriginalFlipProjectionTest.open("level-20");
      int from=-1,heading=0;
      for(;heading<curved.dirs;heading++){from=OriginalFlipProjectionTest.choose(curved,face,heading);if(from>=0)break;}
      if(from<0)throw new AssertionError();
      curved.wait=false;curved.head=curved.body[0]=from;curved.length=1;curved.goal=2;curved.heading=heading;
      curved.move();
      if(curved.face(curved.head)==face||RuntimeCamera.precedingFace(curved)!=face)throw new AssertionError();
      curved.frac=.625f;
      if(RuntimeCamera.bodyPitch(curved)!=((RuntimeCamera.restingPitch(face)-1280)&4095))throw new AssertionError();
      visibleStationAt(curved.frac,0f); // same logical stride through a vertical/curved section
    }
    System.out.println("SIS ordinary snake even ring submission: real level03 straight and level20 both crossings.");
  }
}
