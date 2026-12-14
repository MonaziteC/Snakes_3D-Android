package io.monazite.snakes;
import java.io.ByteArrayInputStream;
import java.nio.file.*;
import java.util.Random;

/** Native-input routing plus real Game commit; not a claim of Android MotionEvent replay. */
final class OriginalTurnRouteTraceTest {
 static byte[] get(Path a,String name) throws Exception{return Files.readAllBytes(a.resolve(name));}
 static Game load(Path a,String name)throws Exception{
  return new Game(new ByteArrayInputStream(get(a,"maps/"+name)),new ByteArrayInputStream(get(a,"original/"+name+".lsc")),name,id->{},new Random(8));
 }
 static void check(boolean v){if(!v)throw new AssertionError();}
 static void setup(Game g,int p,int d){g.wait=false;g.head=g.body[0]=p;g.length=1;g.goal=1;g.heading=d;g.angle=d*g.stepAngle();}
 static int route(Game g,float x,float y,int owner,TouchControls keys){
  TouchControls.Action a=TouchControls.gesture(x,y,400,740,632,g.dirs,g.wait);
  if(a==null)return 0;
  if(TouchControls.heldAction(a)){keys.press(owner,a);return 0;}
  a=keys.snapshotTurn(a,g.dirs,false);
  int d=switch(a){case LEFT->1;case RIGHT->-1;case HARD_LEFT->2;case HARD_RIGHT->-2;default->0;};
  if(d!=0)g.turn(d,owner);
  return d;
 }
 static void trace(String what,Game g){System.out.printf("%s q=%d/%d q2=%d/%d applied=%d heading=%d appliedHeading=%d forced=%d reason=%d%n",
    what,g.queue,g.queueOwner,g.second,g.secondOwner,g.turnEvents,g.heading,g.lastTurnHeading,g.forcedTurnEvents,g.lastTurnSuppression);}
 public static void main(String[] args)throws Exception{
  Path a=Path.of(args.length==0?"assets":args[0]);if(!Files.isDirectory(a.resolve("maps")))a=a.resolve("assets");
  Game g=load(a,"level-03"); TouchControls keys=new TouchControls();int p=-1;
  for(int z=1;z<g.n-1&&p<0;z++)for(int x=1;x<g.n-1&&p<0;x++){
   int q=g.coordinate(x,z,1),l=g.next(q,2);
   if(!g.wall(q)&&!g.wall(l)&&!g.wall(g.next(l,1)))p=q;
  }
  check(p>=0);setup(g,p,1);
  check(route(g,60,300,11,keys)==1);
  check(route(g,340,300,23,keys)==-1);trace("rapid L→R queued",g);check(g.queueOwner==11&&g.secondOwner==23);
  g.move();trace("first commit",g);check(g.heading==2&&g.queueOwner==23&&g.turnEvents==1);
  g.move();trace("second commit",g);check(g.heading==1&&g.queue==0&&g.turnEvents==2);

  setup(g,p,1);
  check(route(g,60,300,11,keys)==1&&route(g,340,300,23,keys)==-1&&route(g,60,300,29,keys)==1);
  trace("rapid L→R→L replaces pending tail",g);check(g.queueOwner==11&&g.secondOwner==29&&g.second==1);
  g.clearTurns();keys.clear();
  check(route(g,365,560,11,keys)==0&&keys.speed()==TouchControls.Action.BOOST);
  check(route(g,60,300,23,keys)==1&&g.queueOwner==23);keys.release(11);check(g.queueOwner==23);

  GameViewport vp=GameViewport.create(1080,2400,12,59,22,90);
  check(TouchControls.gesture(vp.x(11),vp.y(600),vp.width,vp.height,vp.height-108,4,false)==null);
  check(TouchControls.gesture(vp.x(12),vp.y(58),vp.width,vp.height,vp.height-108,4,false)==null);
  check(TouchControls.gesture(vp.x(12),vp.y(600),vp.width,vp.height,vp.height-108,4,false)==TouchControls.Action.LEFT);
  check(TouchControls.gesture(vp.width*.91f,vp.height-109,vp.width,vp.height,vp.height-108,4,false)==TouchControls.Action.BOOST);
  check(TouchControls.gesture(vp.width*.85f,vp.height-108,vp.width,vp.height,vp.height-108,4,false)==null);
  System.out.println("safe inset excluded, bottom field changes from speed to bar");

  Game hole=load(a,"level-27");int from=-1,dir=-1;
  for(int d=0;d<hole.dirs&&from<0;d++)for(int z=0;z<hole.n&&from<0;z++)for(int x=0;x<hole.n&&from<0;x++){
   int q=hole.coordinate(x,z,1),r=hole.next(q,d);
   if(!hole.gap(q)&&!hole.wall(q)&&hole.gap(r)){from=q;dir=d;}
  }
  check(from>=0);setup(hole,from,dir);
  hole.move();check(hole.gap(hole.head)&&hole.face(hole.head)==1);
  hole.turn(1,11);trace("hole turn queued",hole);
  hole.move();trace("hole attempt consumed but base heading restored",hole);
  check(hole.face(hole.head)==0&&hole.heading==Math.floorMod(dir+hole.dirs/2,hole.dirs)&&hole.turnEvents==0&&hole.forcedTurnEvents==1&&hole.lastTurnSuppression==Game.TURN_HOLE&&hole.queue==0);
  Game edge=load(a,"level-20");int e=-1,ed=-1;
  for(int d=0;d<edge.dirs&&e<0;d++)for(int z=-1;z<=edge.n&&e<0;z++)for(int x=-1;x<=edge.n&&e<0;x++){
    int q=edge.coordinate(x,z,1);
    if(edge.onMap(q))continue;
    int t=edge.edgeProjectedNext(q,d,d);
    if(edge.face(t)!=edge.face(q)&&!edge.wall(t)){e=q;ed=d;}
  }
  check(e>=0);setup(edge,e,ed);
  edge.turn(-1,23);edge.move();trace("outside turn consumed by forced boundary step",edge);
  check(edge.turnEvents==0&&edge.forcedTurnEvents==1&&edge.lastTurnSuppression==Game.TURN_OUTSIDE&&edge.queue==0);

 }
}