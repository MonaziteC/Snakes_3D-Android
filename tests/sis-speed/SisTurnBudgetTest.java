package io.monazite.snakes;
import java.nio.file.*;
import java.util.Random;

/** Actual Game fixtures for once-per-outer-round input. No APK or simulator required. */
final class SisTurnBudgetTest {
  static void eq(int a,int b){if(a!=b)throw new AssertionError(a+" != "+b);}
  static void yes(boolean b){if(!b)throw new AssertionError();}
  static Game setup(String level,int face,int x,int z,int heading) throws Exception {
    Path p=Path.of(System.getProperty("snakes.assets","assets"));
    try(var board=Files.newInputStream(p.resolve("maps").resolve(level));
        var script=Files.newInputStream(p.resolve("original").resolve(level+".lsc"))) {
      Game g=new Game(board,script,level,s->{},new Random(1));
      g.head=g.idx(x,z,face);g.body[0]=g.head;g.length=1;g.heading=heading;
      g.currentQ=g.targetQ=24576;g.frac=.95f;g.wait=false;g.launching=false;
      return g;
    }
  }
  static void tick(Game g){g.worldTick(.046874f);}
  public static void main(String[] args) throws Exception {
    Game open=setup("level-03",1,1,0,0);
    open.turn(1,101);open.turn(-1,102);
    tick(open);
    eq(open.turnEvents,1);eq(open.head,open.idx(1,2,1));eq(open.heading,1);
    eq(open.queue,-1);eq(open.queueOwner,102);
    tick(open);
    eq(open.turnEvents,2);eq(open.head,open.idx(2,2,1));eq(open.heading,0);
    eq(open.queue,0);

    Game wall=setup("level-03",1,2,4,3);
    wall.shield=2;  // isolate heading and queue; no damage-induced drop to a single cell.
    yes(wall.solid(wall.idx(3,4,1)));
    wall.turn(1,201);wall.turn(1,202);
    tick(wall);
    eq(wall.head,wall.idx(2,6,1));eq(wall.heading,1);
    eq(wall.turnEvents,1);eq(wall.queueOwner,202);
    tick(wall);
    eq(wall.head,wall.idx(1,6,1));eq(wall.heading,2);eq(wall.turnEvents,2);

    Game aperture=setup("level-27",0,7,3,0);
    aperture.turn(1,301);aperture.turn(-1,302);
    tick(aperture);
    eq(aperture.head,aperture.idx(7,2,1));
    eq(aperture.body[1],aperture.idx(7,2,0));eq(aperture.heading,1);
    eq(aperture.turnEvents,1);eq(aperture.queueOwner,302);

    Game outer=setup("level-17",1,0,1,1);
    outer.turn(1,401);outer.turn(-1,402);
    tick(outer);
    eq(outer.gridX(outer.head),-1);eq(outer.gridZ(outer.head),1);
    eq(outer.face(outer.head),0);eq(outer.face(outer.body[1]),1);
    eq(outer.gridX(outer.body[1]),-1);eq(outer.heading,0);
    eq(outer.turnEvents,1);eq(outer.queueOwner,402);
    System.out.println("SIS_TURN_BUDGET_FIXTURE_PASS");
  }
}
