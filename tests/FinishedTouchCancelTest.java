package io.monazite.snakes;

import java.nio.file.Path;
import java.lang.reflect.Method;

/** Real Game queue plus input-stream boundary contract; not a delivered Android MotionEvent. */
final class FinishedTouchCancelTest {
  static void need(boolean b,String why){if(!b)throw new AssertionError(why);}
  static void finish(Game g) throws Exception{
    // Optional on the old baseline: allows running exactly the same test against b5
    // to show that its unscoped CANCEL loses a previously completed pulse.
    try{Method m=Game.class.getDeclaredMethod("finishTouchTurns");m.invoke(g);}
    catch(NoSuchMethodException baseline){}
  }
  static int select(Game g,int face,int dir,int sign){
    for(int z=2;z<g.n-2;z++)for(int x=2;x<g.n-2;x++){
      int p=g.coordinate(x,z,face), h=TouchControls.worldHeading(dir,sign,face,g.dirs);
      int q=g.edgeMode()?g.edgeProjectedNext(p,h,dir):g.next(p,h);
      if(g.onMap(q)&&g.face(q)==face&&!g.wall(p)&&!g.gap(p)&&!g.wall(q)&&!g.gap(q))return p;
    }
    throw new AssertionError("test board has no matching ordinary cell");
  }
  static void scenario(String level,int face,int sign) throws Exception{
    Game g=OriginalTurnRouteTraceTest.load(Path.of("assets"),level);
    int p=select(g,face,1,sign), h=TouchControls.worldHeading(1,sign,face,g.dirs);
    int dest=g.edgeMode()?g.edgeProjectedNext(p,h,1):g.next(p,h);
    OriginalTurnRouteTraceTest.setup(g,p,1);g.turn(sign,7);finish(g); // legitimate tap, UP already delivered
    g.turn(-sign,7); // next Android stream happens to reuse pointer ID 7
    g.cancelTouchTurns();
    need(g.queue==sign&&g.queueOwner==7&&g.second==0,"later CANCEL erased the earlier completed tap");
    g.move();
    need(g.turnEvents==1&&g.heading==h&&g.head==dest,"retained pulse did not commit expected next cell");
    // Both pointers from one canceled stream are still dropped; keyboard survives.
    g.clearTurns();g.turn(sign,7);g.turn(-sign,19);g.cancelTouchTurns();
    need(g.queue==0&&g.second==0,"uncompleted current stream was preserved");
    g.turn(sign,7);g.turn(-sign,TouchControls.keyOwner(22));g.cancelTouchTurns();
    need(g.queue==-sign&&g.queueOwner==TouchControls.keyOwner(22)&&g.second==0,"keyboard owner lost");
    // Promoted older second item carries its completed status through a world commit.
    g.clearTurns();OriginalTurnRouteTraceTest.setup(g,p,1);
    g.turn(sign,7);g.turn(-sign,19);finish(g);g.move();
    g.turn(sign,7);g.cancelTouchTurns();
    need(g.queue==-sign&&g.queueOwner==19&&g.second==0,"completed promoted item lost");
    g.clearTurns();need(g.queue==0&&g.second==0,"focus or pause reset failed");
    System.out.printf("TOUCH_CANCEL_PRESERVES_PREVIOUS_STREAM_PASS %s face=%d sign=%d%n",level,face,sign);
  }
  public static void main(String[] args)throws Exception{
    for(int sign:new int[]{1,-1}){
      scenario("level-03",1,sign);scenario("level-26",0,sign);scenario("level-26",1,sign);
    }
  }
}
