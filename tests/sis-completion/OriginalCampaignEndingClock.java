package io.monazite.snakes;
/** Original successful campaign ending state 9 and its handoff, not Android Continue. */
final class OriginalCampaignEndingClock {
  static boolean enters(int authoredIndex,int finalIndex,int elapsedWholeSeconds) {
    // 269d8..26a1c precedes tests for death and the energy threshold.
    return authoredIndex>=finalIndex && elapsedWholeSeconds>15;
  }
  int state=9, phase, tick, yaw, paletteMode, frameMode;
  boolean terrainFilter, snakeFilter, succeeded;
  OriginalCampaignEndingClock(int yaw,int paletteMode,int frameMode) {
    this.yaw=yaw&4095; this.paletteMode=paletteMode;this.frameMode=frameMode;
  }
  void update() {
    if(state!=9)return;
    yaw=(yaw+(phase==0?8:16))&4095; // 29f88/2a088/2a17c/2a1c4
    if(phase==1&&tick==0)paletteMode=1; // 2a0f0
    if(phase==2){
      terrainFilter=snakeFilter=true; // 2a128...2a14c, written for each phase2 callback
      if(tick==0){frameMode=1;paletteMode=2;} // 2a15c...2a178
    }
    if(phase==20&&tick==80)paletteMode=3; // 2a1f4...2a210
    if(++tick<(phase==20?96:16))return;
    tick=0;
    if(phase<20){phase++;return;}
    // 2a228..2a290: success and automatic state-7 / phase-3 handoff.
    succeeded=true;state=7;phase=3;paletteMode=4;
  }
  static void eq(int x,int y){if(x!=y)throw new AssertionError(x+" != "+y);}
  static void yes(boolean x){if(!x)throw new AssertionError();}
  public static void main(String[] args){
    yes(!enters(41,42,16));yes(!enters(42,42,15));yes(enters(42,42,16));
    OriginalCampaignEndingClock c = new OriginalCampaignEndingClock(4090,0,2);
    for(int i=1;i<=416;i++){
      c.update();
      eq(c.yaw,(4090+8*Math.min(i,16)+16*Math.max(i-16,0))&4095);
      eq(c.paletteMode,i<=16?0:i<=32?1:i<=400?2:i<=415?3:4);
      yes(c.succeeded==(i==416));
      yes(c.terrainFilter==(i>=33)&&c.snakeFilter==(i>=33));
      eq(c.frameMode,i<33?2:1);
      if(i<416){eq(c.state,9);eq(c.phase,Math.min(i/16,20));eq(c.tick,i-16*c.phase);}
    }
    eq(c.state,7);eq(c.phase,3);eq(c.tick,0);
    c.update();eq(c.state,7);eq(c.tick,0);
    System.out.println("SIS_CAMPAIGN_END_416_CALLBACKS_TO_STATE7_P3_PASS");
  }
}
