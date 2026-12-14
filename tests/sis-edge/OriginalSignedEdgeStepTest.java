package io.monazite.snakes;
import java.nio.file.*;
import static io.monazite.snakes.OriginalSignedEdgeStep.*;
final class OriginalSignedEdgeStepTest {
 static void eq(Object a,Object b){if(!a.equals(b))throw new AssertionError(a+" != "+b);}
 static void yes(boolean b){if(!b)throw new AssertionError();}
 static Game map(String n) throws Exception{
  Path p=Path.of(System.getProperty("snakes.assets","assets"));
  try(var a=Files.newInputStream(p.resolve("maps").resolve(n));
      var b=Files.newInputStream(p.resolve("original").resolve(n+".lsc"))){return new Game(a,b,n,s->{});}
 }
 static void finite(String level,int mode,int z,boolean hex) throws Exception {
  Game g=map(level);
  eq(g.rawMode,mode);eq(g.dirs,hex?6:4);
  Pos start=new Pos(0,z,1);
  int packed=g.idx(0,z,1);
  yes(!g.gap(packed) && !g.wall(packed));
  int raw=hex?129:4, attempted=hex?131:1;
  Step margin=step(mode,hex,g.n,g.n,start,1,raw,raw,false);
  eq(margin,new Step(new Pos(-1,z,1),raw,Kind.HORIZONTAL));
  // Android auxiliary idx maps the same move to x=n-1, cannot represent the original apron.
  eq(g.next(packed,g.dirs/2),g.idx(g.n-1,z,1));
  Step flip=step(mode,hex,g.n,g.n,margin.target(),1,raw,attempted,false);
  eq(flip,new Step(new Pos(-1,z,0),raw,Kind.OUTER));
  eq(step(mode,hex,g.n,g.n,flip.target(),1,raw,attempted,false),
    new Step(new Pos(0,z,0),raw,Kind.HORIZONTAL));
  // Actual committed player path, history, camera sample point, and Scene terrain clip.
  g.head=packed;g.body[0]=packed;g.length=1;g.wait=false;g.heading=g.dirs/2;g.frac=1;
  g.move();
  eq(g.gridX(g.head),-1);eq(g.gridZ(g.head),z);eq(g.face(g.head),1);
  eq(g.body[1],packed);yes(!g.onMap(g.head));eq(g.tile(g.head),-1);yes(!g.gap(g.head));
  yes(!Scene.edgeMapCellExists(g,-1,z));yes(Scene.edgeMapCellExists(g,0,z));
  float qx=-1+g.gridRowOffset(z);
  eq(RuntimeCamera.headX(g),qx);eq(RuntimeCamera.headZ(g),z*g.gridRowSpacing());
  int above=g.head, heading=g.heading;
  g.turn(1);
  g.move();
  eq(g.face(g.head),0);eq(g.gridX(g.head),-1);eq(g.gridZ(g.head),z);
  eq(g.heading,(heading+g.dirs/2)%g.dirs);
  eq(g.body[1],above);eq(RuntimeCamera.headX(g),qx);
  g.move();
  eq(g.head,g.idx(0,z,0));eq(g.face(g.body[1]),0);eq(g.gridX(g.body[1]),-1);
  yes(!Scene.edgeMapCellExists(g,g.n,z));

 }
 public static void main(String[] a) throws Exception{
  finite("level-15",3,1,false);finite("level-17",7,1,false);finite("level-20",7,7,true);
  Game g=map("level-27");eq(g.rawMode,2);
  eq(step(2,false,g.n,g.n,new Pos(0,47,1),1,4,4,false),
   new Step(new Pos(63,47,1),4,Kind.PERIODIC));
  int w=6,d=12;
  eq(step(7,false,w,d,new Pos(w,d,1),1,1,4,false),
   new Step(new Pos(w,d,0),1,Kind.OUTER));
  eq(step(7,true,w,d,new Pos(0,0,1),1,133,133,false),
   new Step(new Pos(-1,-1,1),133,Kind.HORIZONTAL));
  eq(step(7,true,w,d,new Pos(-1,-1,1),1,133,132,false),
   new Step(new Pos(-1,-1,0),133,Kind.OUTER));
  g.head=g.idx(7,3,0);g.body[0]=g.head;g.length=1;g.heading=3;g.wait=false;
  g.move();eq(g.head,g.idx(7,2,0));g.move();eq(g.head,g.idx(7,2,1));
  g.move();eq(g.head,g.idx(7,3,1));
  eq(step(2,false,64,64,new Pos(7,2,0),0,1,8,true),
   new Step(new Pos(7,2,1),1,Kind.APERTURE));
  System.out.println("ASTRA2_SIS_SIGNED_EDGE_REAL_MAP_PASS");
 }
}
