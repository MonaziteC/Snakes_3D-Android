package io.monazite.snakes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

final class OriginalOpeningOverlayTest {
  static final float DT=.046874f;
  static void eq(int v,int expect) {
    if(v!=expect)throw new AssertionError(v+" != "+expect);
  }
  static void check(boolean b) { if(!b)throw new AssertionError(); }
  static Game level(String id) throws Exception {
    Path p=Path.of("assets");
    Game g;
    try(var m=Files.newInputStream(p.resolve("maps").resolve(id));
        var s=Files.newInputStream(p.resolve("original").resolve(id+".lsc"))){
      g=new Game(m,s,id,token->{},new Random(0));
    }
    g.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(p.resolve("original").resolve(id+".dat")));
    g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
    return g;
  }
  static void overlay(Game g,int labelId,int seconds) {
    eq(g.nameId,labelId);eq(g.limit,seconds);
    OriginalIntro a=g.runtimeCamera.chain.intro;
    for(int t=0;t<133;t++){
      eq(a.totalUpdates(),t);
      int phase=t<100?1:2, k=t<100?t:t-100;
      eq(a.phase(),phase);eq(a.counter(),k);
      eq(OriginalOpeningOverlay.titleShade(phase,k),t<16||t>=116?-1:t<100?Math.min(15,t-16):115-t);
      eq(OriginalOpeningOverlay.hintShade(phase,k),t<32||t>=116?-1:t<100?Math.min(15,t-32):115-t);
      eq(OriginalOpeningOverlay.secondsShade(phase,k),t<48||t>=116?-1:t<100?Math.min(15,t-48):115-t);
      check(OriginalOpeningOverlay.evolverVisible(phase,k)==(t>=32));
      check(OriginalOpeningOverlay.evolverFull(phase,k)==(t>=64));
      eq(OriginalOpeningOverlay.openingSeconds(phase,k,seconds),t<48?-1:t<80?0:seconds);
      if(t==48)eq(OriginalOpeningOverlay.clockFrame(phase,k,seconds),8);
      if(t==80)eq(OriginalOpeningOverlay.clockFrame(phase,k,seconds),0);
      if(t==116){eq(OriginalOpeningOverlay.barY(phase,k),128);eq(OriginalOpeningOverlay.clockX(phase,k),79);}
      if(t==132){eq(OriginalOpeningOverlay.barY(phase,k),17);eq(OriginalOpeningOverlay.clockX(phase,k),3);eq(OriginalOpeningOverlay.clockY(phase,k),294);}
      check(g.wait);g.stepRound(DT,0,true);
    }
    check(!a.active()&&!g.wait);
    check(Math.abs(g.time-seconds)<.0001f);
    eq(OriginalOpeningOverlay.titleShade(a.phase(),a.counter()),-1);
  }
  public static void main(String[] args) throws Exception {
    Game one=level("level-01"),three=level("level-03");
    overlay(one,0x15b,60); overlay(three,0x15d,70);
    RuntimeCamera prior=three.runtimeCamera;
    three.lives=2;
    three.die();
    for(int t=0;t<300&&three.runtimeCamera==prior;t++)three.stepRound(DT,0,true);
    eq(three.lives,1);
    check(three.runtimeCamera!=prior);
    overlay(three,0x15d,70);
    System.out.println("SIS_OPENING_OVERLAY_PASS: level 1/3 original limit, native phases, re-entry without touch");
  }
}
