package io.monazite.snakes;
/** Actual Game histories and body spans; independent of GL rasterization. */
final class OriginalSnakeRingRealMapTest {
  static void check(boolean b){if(!b)throw new AssertionError();}
  static void near(float a,float b){if(Math.abs(a-b)>1e-4f)throw new AssertionError(a+" != "+b);}
  static void checkSegment(float full,float phase) {
    float first=OriginalSnakeRingStations.firstDistance(phase);
    near(OriginalSnakeRingStations.RECORD_PHASE*full,full*.25f);
    near(OriginalSnakeRingStations.VISIBLE_INTERVAL*full,full*.5f);
    near(first*full,.625f*full);
    near(OriginalSnakeRingStations.skipGap(first,phase)*full,full*.5f);
    check(!OriginalSnakeRingStations.visibleHistoryRecord(1));
    check(OriginalSnakeRingStations.visibleHistoryRecord(2));
    check(!OriginalSnakeRingStations.visibleHistoryRecord(3));
    check(OriginalSnakeRingStations.visibleHistoryRecord(4));
  }
  static void place(Game g,int x,int z,int h) {
    g.head=g.idx(x,z,1);g.body[0]=g.head;g.length=1;
    g.heading=h;g.wait=false;g.frac=1;g.units=40;g.launching=false;
  }
  public static void main(String[] argv)throws Exception{
    Game square=ScreenTurnTest.level("level-03");
    place(square,9,0,1);
    square.move();check(square.head==square.idx(9,1,1));square.frac=.625f;
    float dx=square.dx(square.body[0],square.body[1]),dz=square.dz(square.body[0],square.body[1]);
    checkSegment((float)Math.hypot(dx,dz),square.frac);

    Game hex=ScreenTurnTest.level("level-20");
    place(hex,5,7,1);int at=hex.head;
    hex.turn(1);hex.move();check(hex.head!=at&&hex.heading==2&&hex.face(hex.head)==1);
    hex.frac=.625f;
    dx=hex.dx(hex.body[0],hex.body[1]);dz=hex.dz(hex.body[0],hex.body[1]);
    check(Math.abs(dx)>0&&Math.abs(dz)>0);checkSegment((float)Math.hypot(dx,dz),hex.frac);

    Game flip=ScreenTurnTest.level("level-20");
    place(flip,0,7,3);flip.move();int above=flip.head;
    flip.turn(1);flip.move();check(flip.face(above)==1&&flip.face(flip.head)==0);
    check(flip.gridX(flip.head)==-1&&flip.gridX(above)==-1);
    check(flip.gridZ(flip.head)==flip.gridZ(above));
    flip.frac=.625f;
    float partial=Math.abs(RuntimeCamera.localHeadY(flip)
       -(.5f+BoardGeometry.surface(flip.face(above),flip.face(flip.head))));
    near(partial,.625f);checkSegment(partial/flip.frac,flip.frac);
    System.out.println("SIS_ACTUAL_RING_L03_L20_PASS");
  }
}
