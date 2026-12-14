package io.monazite.snakes;

/** Test-only transcription of S60 state6/state15 completion clock. */
final class OriginalCompletionClock {
  static final int ORDINARY=6, BONUS=15, NEXT=12;
  final boolean bonus, skipTimePhase;
  final int timeAward;
  int state,phase,phaseTicks,updates,yawQ12,paletteMode;
  OriginalCompletionClock(boolean bonus,int startingYaw,int limit,int elapsedSeconds,
                          boolean nativeClockExpiredFlag) {
    this.bonus=bonus;state=bonus?BONUS:ORDINARY; yawQ12=startingYaw&4095;
    int remaining=Math.max(0,limit-elapsedSeconds);
    skipTimePhase=remaining==0||nativeClockExpiredFlag;
    timeAward=10*remaining;
  }
  void advance(boolean bonusWidgetStillVisible) {
    if(state==NEXT)return;
    int p=phase;
    yawQ12=(yawQ12+(p==0?8:p==3||p==4?24:16))&4095;
    if(p==1&&phaseTicks==0)paletteMode=1;
    if(p==2&&phaseTicks==0)paletteMode=2;
    if(p==5&&phaseTicks==72)paletteMode=3;
    updates++;phaseTicks++;
    boolean next=false;
    switch(p){
      case 0:
        // Phase 0 first prepares the HUD. Ordinary mode then drives widget 10
        // 30 ticks before its 17+dispatch close. Bonus watches real widget 9.
        next=bonus?phaseTicks>=2&&!bonusWidgetStillVisible:phaseTicks>=48;
        break;
      case 1: case 2: next=phaseTicks>=16;break;
      case 3: next=phaseTicks>=40;break;
      case 4: next=phaseTicks>=41;break;
      case 5: next=phaseTicks>=88;break;
      default: throw new AssertionError(p);
    }
    if(next){
      if(p==5)state=NEXT;
      else phase=p+((p==3&&skipTimePhase)?2:1);
      phaseTicks=0;
    }
  }
}
