package io.monazite.snakes;

/** Snake history records follow native four physical quarter steps per grid step
 * (427e8..42844; 3f278..3f2e4 and 3f87c). Existing host positions are interpolated,
 * but stops are anchored at each prior quarter rather than measured from the moving head. */
final class OriginalSnakeRingStations {
  private OriginalSnakeRingStations() {}
  static float interval(float span,float headFraction,boolean first,boolean known) {
    if(!known)return .25f;
    return first&&headFraction>1e-5f?span/(4f*headFraction):span/4f;
  }
  static float firstDistance(float interval,float headFraction,boolean first,boolean known) {
    if(!first||!known)return interval;
    float q=headFraction*4f;
    float r=q-(float)Math.floor(q);
    return r<1e-5f||1f-r<1e-5f?interval:interval*r;
  }
}
