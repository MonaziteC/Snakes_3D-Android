package io.monazite.snakes;

/* loaded from: classes.dex */
final class OriginalPickupBurstPalette {
    // SIS CPickup type 0x13000 (Boost Up) retains 0xF52 for its explosion.
    private static final int[] RGB444 = {240, 4040, 0xF52, 3922, 3225, 2972, 841, 3728};

    private OriginalPickupBurstPalette() {
    }

    static int rgb(int i) {
        if (i < 0 || i >= RGB444.length || i == 1 || i == 3) {
            return -1;
        }
        int i2 = RGB444[i];
        return ((i2 & 15) << 4) | ((i2 >> 8) << 20) | (((i2 >> 4) & 15) << 12);
    }
}
