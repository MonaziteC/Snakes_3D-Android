package io.monazite.snakes;

/** Ordinary S60 state-6 presentation clock. Game scoring is external. */
final class OrdinaryCompletionSequence {
  static final int NEXT=12;
  final boolean showTimeBonus;
  final int timeBonus, scoreBeforeTimeBonus, totalScore;
  int state=6, phase, phaseTicks, updates, yawQ12;
  OrdinaryCompletionSequence(float remaining,int total,int startYaw) {
    timeBonus=(int)Math.ceil(Math.max(0,remaining))*10;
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
