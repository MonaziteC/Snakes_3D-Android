package io.monazite.snakes;

import java.util.Arrays;

/** Original state10 life-layer pixel operators, separately from Android Canvas/GL. */
final class OriginalDeathLifePixels {
  private OriginalDeathLifePixels() {}

  /** 22620..226e8 of 223b0: RGB444 premultiplied contributions from same LUT,
   * transparent sprite pixel skips destination, not a blend with black. */
  static int blendNativeWords(int sprite, int destination, int factor) {
    if (factor < 0 || factor > 15) throw new IllegalArgumentException();
    if ((sprite & 0xff000000) == 0) return destination;
    int fg = OriginalFrameBuffer.multiply444(OriginalFrameBuffer.unpack444(sprite), factor);
    int bg = OriginalFrameBuffer.multiply444(OriginalFrameBuffer.unpack444(destination), 15-factor);
    return OriginalFrameBuffer.pack444(fg + bg);
  }

  /** 22008 plus state10/phase4 setup at 2a388:
   * local tick 0 still has the phase2 copied image; tick1 arms animation only. */
  static int spacing(int tick) {
    if (tick < 0 || tick > 15) throw new IllegalArgumentException();
    return Math.max(1, tick);
  }

  /** 22478..22538 and 227e4..22840. The Android ARGB adapter writes native
   * nearest points to a transparent layer, NOT enlarged solid pixels.
   * Input is the existing life PNG, same source sprite and pixel dimensions. */
  static void scatterArgb(int[] sprite, int[] layer, int w, int h, int tick) {
    if (sprite.length != OriginalDeathLifeLayout.SPRITE_W * OriginalDeathLifeLayout.SPRITE_H
        || w <= 0 || h <= 0 || (long)w*h != layer.length) throw new IllegalArgumentException();
    Arrays.fill(layer, 0);
    int step = spacing(tick);
    int left = w/2 - OriginalDeathLifeLayout.AX*step;
    int top = h/2 - OriginalDeathLifeLayout.AY*step;
    for (int y=0; y<OriginalDeathLifeLayout.SPRITE_H; y++) {
      int dy=top+y*step;
      if (dy<0 || dy>=h) continue;
      int line=y*OriginalDeathLifeLayout.SPRITE_W;
      for (int x=0; x<OriginalDeathLifeLayout.SPRITE_W; x++) {
        int dx=left+x*step, pixel=sprite[line+x];
        if (dx>=0 && dx<w && (pixel>>>24)!=0) layer[dy*w+dx]=pixel | 0xff000000;
      }
    }
  }
}
