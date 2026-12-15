package io.monazite.snakes;
import java.util.*;
import java.io.*;
import java.nio.file.*;
final class BackfaceWitness {
 static Game load(Path assets)throws Exception {
  String name="level-26"; Game g;
  try(InputStream m=Files.newInputStream(assets.resolve("maps").resolve(name));InputStream s=Files.newInputStream(assets.resolve("original").resolve(name+".lsc"))) {
   g=new Game(m,s,name,id->{},new Random(0){public int nextInt(int n){return 0;}});
  }
  g.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(assets.resolve("original/level-26.dat")));return g;
 }
 static String row(Game g){OriginalLiveOpeningBody o=g.nativeOpeningBody();return o.sourceFace()+":"+o.committedCell()+":"+o.reservedCell()+":"+o.headingRaw()+":"+o.pendingRaw()+":"+o.progressQ14()+":"+Arrays.toString(o.poseQ12())+":"+g.score;}
 public static void main(String... a)throws Exception {
  Path as=Paths.get(a[0]); List<String> exp=new ArrayList<>();
  L26SettlementDemo.seek(load(as),(t,g)->exp.add(row(g)));
  if(exp.size()!=1562)throw new AssertionError("reference "+exp.size());
  final boolean[] neg={false};
  try{ ShippedTouchReplay.seek(load(as),(t,g)->{
   String now=row(g);
   if(!exp.get(t).equals(now)){
    if(!exp.get(t).startsWith("0:") || !now.startsWith("0:"))throw new AssertionError("first divergence not face0");
    neg[0]=true; System.out.println("SHIPPED_FIRST_BACKFACE_DIFF tick="+t+" expected="+exp.get(t)+" actual="+now);throw new Reproduced();
   }
  });}catch(Reproduced expected){}
  if(!neg[0])throw new AssertionError("backface negative not reproduced");
  CorrectedTouchReplay.seek(load(as),(t,g)->{if(!exp.get(t).equals(row(g)))throw new AssertionError("patched divergence at "+t);});
  System.out.println("REFERENCE_INPUTS_PASS patched 1562 natural motion records, including front, back and crossings");
 }
 static final class Reproduced extends RuntimeException {}
}
