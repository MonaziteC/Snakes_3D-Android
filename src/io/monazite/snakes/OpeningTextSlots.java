package io.monazite.snakes;

/** Android adaptation in native reference coordinates, before safe-uniform scaling.
 * Reserve ink rectangles, not nominal text baselines. Does not change SIS phase timing. */
final class OpeningTextSlots {
  static final int TITLE=0, NAME=1, HINT1=2, HINT2=3, SECONDS=4;
  static final int DIGITS_TOP=170,DIGITS_HEIGHT=14;
  // Keep four rows ABOVE native y128..132 evolver. The clock at y170..192
  // and the digits at y170..184 share the seconds row's horizontal region.
  private static final int[] TOP={49,67,89,106,197}, BOTTOM={63,83,102,121,211};
  static float nominal(int slot){return slot<=NAME?11:10;}
  static float fit(int slot,float w,float h,float advance){
    return Math.min(1f,Math.min(218f/Math.max(1f,Math.max(w,advance)),
        (BOTTOM[slot]-TOP[slot]-2f)/Math.max(1f,h)));
  }
  static float baseline(int slot,float glyphTop,float glyphBottom){
    return (TOP[slot]+BOTTOM[slot]-glyphTop-glyphBottom)*.5f;
  }
  static float x(float glyphLeft,float glyphRight){return 120f-(glyphLeft+glyphRight)*.5f;}
  static int top(int slot){return TOP[slot];}
  static int bottom(int slot){return BOTTOM[slot];}
  private OpeningTextSlots(){}
}
