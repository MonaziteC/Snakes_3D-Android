package io.monazite.snakes;

/* loaded from: classes.dex */
final class OriginalSpeedTile {
    private OriginalSpeedTile() {
    }

    static int pulse(int i) {
        int i2 = i & 7;
        return 4096 - (Math.min(i2, 8 - i2) * 512);
    }

    static int scale(int i) {
        return (i + 2048) >> 1;
    }

    static int color(int i, int i2) {
        int i3 = ((i2 * 15) >> 12) * 17;
        return i == 2 ? i3 << 8 : i3 << 16;
    }

    static float local(int i, int i2) {
        return BoardGeometry.halfWorld((i * i2) >> 12);
    }
}
