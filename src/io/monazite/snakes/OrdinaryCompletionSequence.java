package io.monazite.snakes;

/** Ordinary S60 state-6 presentation clock. Game scoring is external. */
final class OrdinaryCompletionSequence {
  static final int NEXT=12;
  final boolean showTimeBonus;
  final int stageLimit, remainingSeconds;
  final int timeBonus, scoreBeforeTimeBonus, totalScore;
  int state=6, phase, phaseTicks, updates, yawQ12;
  OrdinaryCompletionSequence(float remaining,int total,int startYaw) {
    this(remaining,total,startYaw,Math.max(8,(int)Math.ceil(remaining)));
  }
  OrdinaryCompletionSequence(float remaining,int total,int startYaw,int limit) {
    stageLimit=limit;
    remainingSeconds=(int)Math.ceil(Math.max(0,remaining));
    timeBonus=remainingSeconds*10;
    showTimeBonus=remaining>0;
    totalScore=total;
    scoreBeforeTimeBonus=total-timeBonus;
    yawQ12=startYaw&4095;
  }
  static boolean hasFollowingOrdinary(String[] order,int current) {
    for(int i=current+1;i<order.length;i++)
      if(order[i].startsWith("level-"))return !order[i].equals("level-37");
    return false;
  }
  boolean active(){return state!=NEXT;}
  // Phase 2 is entered by callback 64; its flags are first *written* by 65.
  boolean fieldFilter(){return state==6 && updates>=65;}
  static boolean plainOutline(int type,boolean occupied){return type<0&&!occupied;}
  int transferQ(){return phaseTicks<8?2*phaseTicks:phaseTicks+8;}
  // 22c20/22c38 applied at original 240x320; 2eb20-2eb84 is signed lerp.
  int clockX(){return 3+((76*Math.min(16,transferQ()))>>4);}
  int clockY(){return 294+((-108*Math.min(16,transferQ()))>>4);}
  int clockFrame(){
    int t=transferQ(), unit=stageLimit>>>3;
    if(t<16 || unit==0)return Math.max(0,Math.min(8,8-(unit==0?0:remainingSeconds/unit)));
    if(t>=32)return 8;
    int used=(remainingSeconds*(t-16))>>>4;
    return Math.max(0,Math.min(8,8-(remainingSeconds-used)/unit));
  }
  int displaySeconds(){
    int t=transferQ();
    return t<16?0:t<32?(remainingSeconds*(t-16))>>>4:
      t<48?(remainingSeconds*(48-t))>>>4:0;
  }
  int displayScore(){
    int t=transferQ();
    return scoreBeforeTimeBonus+(t<32?0:t<48?((timeBonus*(t-32))>>4):timeBonus);
  }
  void advance() {
    if(!active())return;
    yawQ12=(yawQ12+(phase==0?8:phase==3||phase==4?24:16))&4095;
    updates++;phaseTicks++;
    int duration=phase==0?48:phase<=2?16:phase==3?40:phase==4?41:88;
    if(phaseTicks<duration)return;
    phaseTicks=0;
    if(phase==5)state=NEXT;
    else phase+=(phase==3&&!showTimeBonus)?2:1;
  }
}
