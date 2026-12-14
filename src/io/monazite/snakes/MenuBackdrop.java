package io.monazite.snakes;

/** Main-menu shade placement in physical pixels. Never used for input layout. */
final class MenuBackdrop {
  static int panelTint(boolean menu,boolean mapPreview) {
    return menu ? 0x92040711 : mapPreview ? 0x53000816 : 0xe3050c18;
  }
  static final float HEADER_FRACTION=.325f;
  private MenuBackdrop(){}
  static float headerFadeEnd(GameViewport viewport) {
    return viewport.top+(viewport.height*HEADER_FRACTION+8)*viewport.unit;
  }
}
