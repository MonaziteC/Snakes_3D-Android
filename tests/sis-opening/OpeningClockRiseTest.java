package io.monazite.snakes;

final class OpeningClockRiseTest {
  static final float DT=.046874f;
  static void need(boolean b,String why){if(!b)throw new AssertionError(why);}
  static void stages(Game g){
    int previous=-1;
    final int limit=g.limit;
    for(int tick=0;tick<133;tick++){
      int phase=tick<100?1:2,k=tick<100?tick:tick-100;
      need(g.wait&&g.runtimeCamera.introTick()==tick,"opening phase changed");
      need(Math.abs(g.time-limit)<.0001f,"visual ramp consumed live time");
      int v=OriginalOpeningOverlay.displaySeconds(phase,k,limit);
      int expected=tick<48?-1:tick<80?limit*(tick-48)/32:limit;
      need(v==expected&&v>=previous,"bad rising value at "+tick);
      if(tick==48)need(v==0&&OriginalOpeningOverlay.clockFrame(phase,k,limit)==8,"000 start");
      if(tick==64)need(v==limit/2&&OriginalOpeningOverlay.openingSeconds(phase,k,limit)==0
        &&OriginalOpeningOverlay.clockFrame(phase,k,limit)==8,"midpoint should only change digits");
      if(tick==80)need(v==limit&&OriginalOpeningOverlay.clockFrame(phase,k,limit)==0,"full endpoint");
      previous=v;
      g.stepRound(DT,0,true);
    }
    need(!g.wait&&!g.runtimeCamera.opening()&&Math.abs(g.time-limit)<.0001f,"manual start or time regression");
    g.stepRound(DT,0,true);
    need(g.time<limit,"first active callback did not start game countdown");
  }
  public static void main(String[] args)throws Exception{
    stages(OriginalOpeningOverlayTest.level("level-01"));
    Game l3=OriginalOpeningOverlayTest.level("level-03");stages(l3);
    stages(OriginalOpeningOverlayTest.level("level-36_boss6"));
    l3.lives=2;l3.die();
    RuntimeCamera prior=l3.runtimeCamera;
    for(int k=0;k<300&&prior==l3.runtimeCamera;k++)l3.stepRound(DT,0,true);
    need(prior!=l3.runtimeCamera&&l3.lives==1,"respawn absent");
    stages(l3);
    System.out.println("OPENING_CLOCK_000_TO_LIMIT_PLAY_AND_RESPAWN_PASS");
  }
}
