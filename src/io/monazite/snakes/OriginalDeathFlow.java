package io.monazite.snakes;

/** S60 death handshake: body shrink -> CExplosion -> engine consumes +3181. */
final class OriginalDeathFlow {
  static final int IDLE=0, SHRINK=1, EXPLODING=2, ENGINE_DEATH=3;
  int state=IDLE, counter, fade;
  boolean finished;

  boolean begin() {
    if(state!=IDLE)return false;
    state=SHRINK;counter=0;finished=false;fade=4096;return true;
  }
  void reset() { state=IDLE; }
  boolean active(){return state!=IDLE;}
  boolean bareExplosion(){return state==EXPLODING||state==ENGINE_DEATH;}

  // 0x43f68 requests four units, but 0x4268c clamps that cut at four.
  // Only subsequent world ticks remove the last units one at a time.
  static int shrinkLength(int n) { return n>4 ? Math.max(4,n-4) : Math.max(1,n-1); }

  void startExplosion() {
    if(state!=SHRINK)throw new IllegalStateException("death phase");
    state=EXPLODING;counter=0;fade=4096;finished=false;
  }

  // 0x44044 polls the last update's flag, then 0x1df54 advances CExplosion.
  // Fade drop starts only after count 32. Count 41 first observes zero.
  boolean advanceExplosion() {
    if(state!=EXPLODING)return false;
    if(finished){state=ENGINE_DEATH;return true;}
    if(++counter>32){
      finished=fade<=0;
      fade-=512;
    }
    return false;
  }

  float flashStrength(){return Math.max(0,fade)/4096f;}
  float meshPhase(){return Math.min(counter,32)/32f;}
}
