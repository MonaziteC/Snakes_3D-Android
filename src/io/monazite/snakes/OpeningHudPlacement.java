package io.monazite.snakes;

/** Placement within the safe uniformly scaled Android HUD (dimensions are logical pixels).
 * The first anchor matches the normal SIS projection; the second extrapolates to
 * the actual safe screen edges, so the HUD need not remain a 4:3 letterbox. */
final class OpeningHudPlacement {
  final float width,height,scale,originalLeft,originalTop;
  final float barX,playBarY,playClockX,playClockY;
  OpeningHudPlacement(float w,float h){
    width=w;height=h;
    RuntimeCamera.CanvasFit fit=RuntimeCamera.canvasFit(w/h);
    scale=fit.sx*w/240f;
    originalLeft=(1-fit.sx)*w*.5f;
    originalTop=(1-fit.sy-fit.shiftY)*h*.5f;
    barX=originalLeft+74*scale;
    playBarY=17*scale;
    playClockX=3*scale;
    playClockY=h-26*scale;
  }
  float barWidth(){return 93*scale;}
  float barHeight(){return 4*scale;}
  float clockSize(){return 22*scale;}
  float barY(int phase,int tick){return interpolate(originalTop+128*scale,playBarY,phase,tick);}
  float clockX(int phase,int tick){return interpolate(originalLeft+79*scale,playClockX,phase,tick);}
  float clockY(int phase,int tick){return interpolate(originalTop+170*scale,playClockY,phase,tick);}
  private static float interpolate(float original,float active,int phase,int tick){
    if(phase!=2||tick<=16)return original;
    if(tick>=32)return active;
    return original+(active-original)*((tick-16)/16f);
  }
}
