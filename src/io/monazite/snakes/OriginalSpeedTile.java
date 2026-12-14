package io.monazite.snakes;

/** CLevel's DAT2/3 ground-only speed material (S60 SIS 36804/3742c). */
final class OriginalSpeedTile {
  private OriginalSpeedTile() {}
  // CLevel initializes the source at 4096 and alternates down/up by 512.
  // Phase is driven here by the Android world tick, never by render frames.
  static int pulse(int worldTick) {
    int step=worldTick&7;
    return 4096-512*Math.min(step,8-step);
  }
  static int scale(int pulseQ12) { return (pulseQ12+2048)>>1; }
  static int color(int tile,int pulseQ12) {
    int rgb8=((15*pulseQ12)>>12)*17;
    return tile==2 ? rgb8<<8 : rgb8<<16;
  }
  static float local(int q12,int scaleQ12) {
    return BoardGeometry.halfWorld((q12*scaleQ12)>>12);
  }
}
