package io.monazite.snakes;

/* loaded from: classes.dex */
final class PathLight {
    PathLight() {
    }

    static int rgb444(int i) {
        return (((i >> 8) & 15) * 1114112) + (((i >> 4) & 15) * 4352) + ((i & 15) * 17);
    }

    static int cursor(int i, int i2) {
        if (i <= 1) {
            return 0;
        }
        int i3 = (i - 1) * 2;
        int iFloorMod = Math.floorMod(i2, i3);
        return iFloorMod < i ? iFloorMod : i3 - iFloorMod;
    }

    static int trail444(int i) {
        int i2 = ((7 - i) * 15) / 8;
        return Math.min(15, i2 + 8) | (i2 << 8) | (i2 << 4);
    }

    static int color(int i, int i2, int i3) {
        for (int i4 = 0; i4 < 8; i4++) {
            if (cursor(i, i3 - i4) == i2) {
                return rgb444(trail444(i4));
            }
        }
        return rgb444(8);
    }
}
