package io.monazite.snakes;

/** Ordinary SIS body renderer: history records are quarter steps, but polygons
 * walk subtractions #2,#4,... from ring head (3f260..3f26c). 3ff10 also has a
 * stride-one loop, on a DIFFERENT buffer at body+1624 under the +1620 gate. */
final class OriginalSnakeRingStations {
  private OriginalSnakeRingStations() {}
  static final float RECORD_PHASE=.25f;
  static final float VISIBLE_INTERVAL=.5f;
  static final float EPS=1e-5f;

  /** Interpolated head is after the latest stored quarter: its first historical
   * visible section is two records back, plus the remaining interpolation. */
  static float firstDistance(float phase) {
    phase=Math.max(0f,Math.min(1f,phase));
    float r=phase-((int)(phase*4f))*RECORD_PHASE;
    return VISIBLE_INTERVAL+r;
  }
  static float skipGap(float next,float phases) {
    next-=phases;
    while(next<=EPS) next+=VISIBLE_INTERVAL;
    return next;
  }
  static boolean visibleHistoryRecord(int offset) {return offset>=2&&(offset&1)==0;}
}
