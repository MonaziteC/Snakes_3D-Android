package io.monazite.snakes;

/** Fit the native nine-frame 22×22 sprite without bilinear blur or non-uniform scaling. */
final class OriginalClockPlacement {
  static final int SOURCE_SIZE=22;
  static float extentPx(float available){
    int integerScale=(int)Math.floor(available/SOURCE_SIZE);
    if(integerScale>=1)return SOURCE_SIZE*integerScale;
    return Math.max(1,(int)Math.floor(available));
  }
  static float snapPx(float start,float container,float extent){
    float lo=(float)Math.ceil(start),hi=(float)Math.floor(start+container-extent);
    float ideal=Math.round(start+(container-extent)*.5f);
    return lo<=hi?Math.max(lo,Math.min(hi,ideal)):ideal;
  }
  private OriginalClockPlacement(){}
}
