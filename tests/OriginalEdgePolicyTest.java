package io.monazite.snakes;
import java.nio.file.*;
final class OriginalEdgePolicyTest {
 static void eq(int a,int b){ if(a!=b)throw new AssertionError(a+" != "+b); }
 static void yes(boolean b){ if(!b)throw new AssertionError(); }
 static void test(String level,int mode,int side,int x,int fromZ,int throughZ) throws Exception {
  Path root=Path.of(System.getProperty("snakes.assets","assets"));
  Game g;
  try(var map=Files.newInputStream(root.resolve("maps").resolve(level));
      var lsc=Files.newInputStream(root.resolve("original").resolve(level+".lsc"))){
   g=new Game(map,lsc,level,s->{});
  }
  eq(g.rawMode,mode); yes(g.doubleSided);
  int from=g.idx(x,fromZ,side), hole=g.idx(x,throughZ,side);
  yes(!g.gap(from) && g.gap(hole)); yes(g.gap((hole+g.area)%(2*g.area)));
  eq(OriginalHoleStep.chooseStep(from,from,hole,g.area,false),hole);
  eq(g.landing(from,hole),(hole+g.area)%(2*g.area)); // old direct landing rule, now unused here
  g.head=from; g.body[0]=from; g.length=1; g.heading=3; g.wait=false;
  g.move(); eq(g.head,hole);
  g.move(); eq(g.head,(hole+g.area)%(2*g.area));
  eq(g.heading,1);
  // An immediate return can hit existing tail; with tail removed, it exits the aperture.
  g.length=1; g.body[0]=g.head;
  g.move(); eq(g.head,g.idx(x,throughZ+1,1-side));
  int vertical=OriginalHoleStep.chooseStep(hole,from,g.idx(x,throughZ-1,side),g.area,true);
  eq(vertical,(hole+g.area)%(2*g.area));
  int next=g.idx(x,throughZ+1,1-side);
  eq(OriginalHoleStep.chooseStep(vertical,hole,next,g.area,true),next);
 }
 public static void main(String[] args) throws Exception {
   test("level-27",2,0,7,3,2);
   test("level-17",7,1,0,22,21);
   yes(OriginalEdgePolicy.wrapsBothAxes(2));
   yes(!OriginalEdgePolicy.crossesOuterEdge(2,-8192,-8192,64,64));
   yes(OriginalEdgePolicy.outsideCurrent(7,-4096,-4096,64,64));
   yes(!OriginalEdgePolicy.crossesOuterEdge(7,-4096,64*4096,64,64));
   yes(OriginalEdgePolicy.crossesOuterEdge(7,-8192,64*4096,64,64));
   yes(OriginalEdgePolicy.crossesOuterEdge(7,-4096,64*4096+1,64,64));
   System.out.println("ASTRA2_APERTURE_EDGE_REAL_MAP_PASS");
 }
}
