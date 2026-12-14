package io.monazite.snakes;
import java.nio.file.*;
import java.util.Random;
final class SisLevel03MovementTest {
 static final float PERIOD=.046874f;
 static final int[] Q={3846,3596,3346,3096,3608,3358,3108,3620};
 static final int[] SUM={3844,7440,10784,13880,17488,20844,23952,27572};
 static int d;
 static void eq(int a,int b) { if(a!=b)throw new AssertionError(a+" != "+b); }
 static void yes(boolean b) { if(!b)throw new AssertionError(); }
 static void near(float a,float b) { if(Math.abs(a-b)>0.00003f)throw new AssertionError(a+" != "+b); }
 static Game make() throws Exception {
  Path p=Path.of(System.getProperty("snakes.assets","assets"));
  try(var a=Files.newInputStream(p.resolve("maps").resolve("level-03"));
      var b=Files.newInputStream(p.resolve("original").resolve("level-03.lsc"))){
   Game g=new Game(a,b,"level-03",s->{},new Random(0));g.wait=false;
   eq(g.base,40);eq(g.neutral,3276);eq(g.limit,70);
   eq(g.head,g.idx(9,0,1));eq(g.heading,1);eq(g.currentQ,4096);
   return g;
  }
 }
 public static void main(String[] a) throws Exception {
   boolean old=a.length>0;
   d=old?65536:16384;
   Game g=make();
   near(g.frac,1f);  // legacy Android speculative target; separate from denominator correction
   g.worldTick(PERIOD);
   eq(g.head,g.idx(9,1,1));eq(g.currentQ,Q[0]);near(g.frac,SUM[0]/(float)d);
   near(g.time,70-PERIOD);
   System.out.printf("first shipping callback Q=%d, progress=%.9f, time=%.6f%n",g.currentQ,g.frac,g.time);
   Game calibrated=make();
   // Represent the original initial RAW committed spawn, not old Android's speculative head.
   calibrated.frac=0;
   for(int i=0;i<Q.length;i++){
     calibrated.worldTick(PERIOD);
     eq(calibrated.currentQ,Q[i]);
     int full=SUM[i]/d;
     eq(calibrated.head,calibrated.idx(9,full,1));
     near(calibrated.frac,(SUM[i]%d)/(float)d);
     near(calibrated.time,70-(i+1)*PERIOD);
     System.out.printf("round %d: Q=%d x=%d z=%d phase=%.9f time=%.6f%n",i+1,
       calibrated.currentQ,calibrated.gridX(calibrated.head),calibrated.gridZ(calibrated.head),calibrated.frac,calibrated.time);
   }
   // Real level-03 wall beside x2,z4. Move commits during the first microstep,
   // which forces the three remaining calls to reread hit-slowed Q2048.
   Game hit=make();hit.head=hit.idx(2,4,1);hit.body[0]=hit.head;hit.length=1;
   hit.heading=0;hit.frac=1-0.01f;hit.units=40;hit.invulnerable=0;hit.launching=false;
   yes(hit.solid(hit.idx(3,4,1)));
   hit.worldTick(PERIOD);
   eq(hit.currentQ,2048);eq(hit.units,24);yes(!hit.dying());
   yes(hit.head!=hit.idx(3,4,1));
   float expected=(1-0.01f)+(Q[0]>>2)/(float)d-1f+3*(old?(Q[0]>>2):(2048>>2))/(float)d;
   near(hit.frac,expected);near(hit.time,70-PERIOD);
   if(!old) {
     // One invocation can cross two quarter thresholds at high speed.
     Game fast=make();fast.launching=false;fast.fill=true;fast.frac=.235f;
     fast.currentQ=24576;fast.targetQ=24576;
     fast.worldTick(PERIOD);
     eq(fast.units,5+(int)((.235f+4*5824/16384f)*4));
   }
   System.out.println(old?"F736_LEVEL03_BASELINE_PASS":"SIS_LEVEL03_MOVEMENT_FIXTURE_PASS");
 }
}
