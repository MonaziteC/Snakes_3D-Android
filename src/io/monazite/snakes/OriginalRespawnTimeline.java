package io.monazite.snakes;
/** Isolated ARM-derived state10 -> state3 -> state5 -> play model. Does not drive rendering. */
final class OriginalRespawnTimeline {
 int state=10, phase=0, tickInPhase=0, yawOffset, paletteMode;
 final int livesAfterDebit;
 boolean resetSnake, initializeLevelClock, startLevelClock, hideFrameMarker;
 OriginalRespawnTimeline(int livesAfterDebit,int yawOffset) {
   if(livesAfterDebit<0) throw new IllegalArgumentException();
   this.livesAfterDebit=livesAfterDebit;
   this.yawOffset=yawOffset&4095;
 }
 void dispatch() {
   resetSnake=initializeLevelClock=startLevelClock=hideFrameMarker=false;
   if(state==10) {
     if(tickInPhase==0){if(phase==0)paletteMode=1;else if(phase==1)paletteMode=2;else if(phase==5)paletteMode=3;}
     yawOffset=(yawOffset+17)&4095;
     if(++tickInPhase==16){
       tickInPhase=0;
       if(++phase==6){state=livesAfterDebit==0?7:3;phase=0;}
     }
   } else if(state==3) {
     if(++tickInPhase==4){state=5;tickInPhase=0;}
   } else if(state==5) {
     if(phase==0){
       resetSnake=initializeLevelClock=true;
       yawOffset=1536;phase=1;
     } else if(phase==1) {
       yawOffset=(yawOffset+20)&4095;
       if(++tickInPhase==80)hideFrameMarker=true;
       if(tickInPhase==100){phase=2;tickInPhase=0;}
     } else {
       yawOffset=(yawOffset+17)&4095;
       if(++tickInPhase==33){state=2;phase=tickInPhase=yawOffset=0;startLevelClock=true;}
     }
   }
 }
}
