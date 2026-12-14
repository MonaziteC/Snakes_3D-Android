package io.monazite.snakes;

/** Coordinates in the existing inset-safe Android HUD and only used by active PLAY. */
final class PlayScorePlacement {
  static final float DIGIT_W=17, MULTI_W=38;
  static final float GROUP_W=7*DIGIT_W+8+MULTI_W;
  final float digitsX,top,multiX,multiY;
  PlayScorePlacement(float width,float barBottom){
    digitsX=(width-GROUP_W)*.5f;
    top=barBottom+8;
    multiX=digitsX+7*DIGIT_W+8+MULTI_W*.5f;
    multiY=top+8;
  }
}
