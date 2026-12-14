package io.monazite.snakes;

/** Normal state-5 opening presentation; independent from world and input scheduling. */
final class OriginalOpeningOverlay {
  static final int TITLE=0x0cd, HINT1=0x0d0, HINT2=0x0d1, SECONDS=0x0d2;
  static final int X_TITLE=120, Y_TITLE=66, Y_NAME=85, Y_HINT1=108, Y_HINT2=130, Y_SECONDS=186;
  static int titleShade(int phase,int tick) {
    return phase==1 && tick>=16 ? Math.min(15,tick-16) : outroShade(phase,tick);
  }
  static int hintShade(int phase,int tick) {
    return phase==1 && tick>=32 ? Math.min(15,tick-32) : outroShade(phase,tick);
  }
  static int secondsShade(int phase,int tick) {
    return phase==1 && tick>=48 ? Math.min(15,tick-48) : outroShade(phase,tick);
  }
  private static int outroShade(int phase,int tick) {
    return phase==2 && tick>=0 && tick<16 ? 15-tick : -1;
  }
  static boolean clockVisible(int phase,int tick) {
    return phase==1 && tick>=48 || phase==2;
  }
  static boolean evolverVisible(int phase,int tick) {
    return phase==1 && tick>=32 || phase==2;
  }
  static boolean evolverFull(int phase,int tick) {
    return phase==1 && tick>=64 || phase==2;
  }
  static int openingSeconds(int phase,int tick,int levelLimit) {
    return !clockVisible(phase,tick) ? -1 : phase==1 && tick<80 ? 0 : levelLimit;
  }
  /** Android-only number animation: native 2d9c4–2d9f4 gates the same interval
   * but displays 0 until tick 80. Leave native dial and Game.time untouched. */
  static int displaySeconds(int phase,int tick,int levelLimit) {
    int original=openingSeconds(phase,tick,levelLimit);
    if(original<0||phase!=1||tick>=80)return original;
    return (int)((long)levelLimit*(tick-48)/32);
  }
  static int clockFrame(int phase,int tick,int levelLimit) {
    int eighth=levelLimit>>>3;
    if(eighth==0)return 0;
    return Math.max(0,Math.min(8,8-openingSeconds(phase,tick,levelLimit)/eighth));
  }
  /** Android display-only sweep synchronized to the 000->limit numeric ramp.
   * The recovered SIS clockFrame itself switches directly from 8 to 0 at tick 80. */
  static int displayClockFrame(int phase,int tick) {
    if(!clockVisible(phase,tick))return -1;
    if(phase!=1||tick>=80)return 0;
    return 8-((tick-48)>>>2);
  }
  static int clockX(int phase,int tick) { return 79+((3-79)*slide(phase,tick)>>4); }
  static int clockY(int phase,int tick) { return 170+((294-170)*slide(phase,tick)>>4); }
  static int barX() { return 74; }
  static int barY(int phase,int tick) { return 128+((17-128)*slide(phase,tick)>>4); }
  private static int slide(int phase,int tick) {
    return phase==2 ? Math.max(0,Math.min(16,tick-16)) : 0;
  }
}
