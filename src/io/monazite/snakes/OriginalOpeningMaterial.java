package io.monazite.snakes;

/** Partial normal-state-5 port: colors only, not the original mesh/rasterizer. */
final class OriginalOpeningMaterial {
  private OriginalOpeningMaterial() {}
  static boolean active(Game g) {
    return !g.bonus && !g.training && !g.ending && g.runtimeCamera!=null && g.runtimeCamera.opening();
  }
  static int faceColor(boolean opening,boolean shield) {
    return opening?0:(shield?0x37efff:0xff130d);
  }
  static int edgeColor(boolean opening) {
    return opening ? 0x888888 : 0xffffff;
  }
}
