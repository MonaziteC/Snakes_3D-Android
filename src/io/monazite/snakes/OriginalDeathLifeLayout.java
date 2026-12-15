package io.monazite.snakes;

/* loaded from: classes.dex */
final class OriginalDeathLifeLayout {
    static final int AX = 28;
    static final int AY = 8;
    private static final int[][] COL = {new int[0], new int[]{88}, new int[]{44, 132}, new int[]{31, 88, 145}};
    static final int SPRITE_H = 17;
    static final int SPRITE_W = 56;

    private static int tween(int i, int i2, int i3) {
        return i + (((i2 - i) * i3) >> 4);
    }

    static int centers(int i, int i2, int i3, int i4, int i5, int[] iArr) {
        if (i2 < 0 || i2 > 15 || i3 < 0 || iArr.length < 6) {
            throw new IllegalArgumentException();
        }
        int i6 = 0;
        if (i == 4) {
            iArr[0] = i4 / 2;
            iArr[1] = i5 / 2;
            return 1;
        }
        if (i != 2 && i != 3) {
            return 0;
        }
        if (i3 >= 3) {
            return -1;
        }
        int i7 = i3 + 1;
        int i8 = i4 / 2;
        int i9 = i8 - 88;
        int i10 = i5 - 36;
        while (i6 < i7) {
            int i11 = COL[i7][i6] + i9;
            if (i == 3) {
                int i12 = i7 - 1;
                int i13 = i6 * 2;
                iArr[i13] = tween(i11, i6 == i12 ? i8 : COL[i12][i6] + i9, i2);
                iArr[i13 + 1] = i6 == i12 ? tween(i10, i5 / 2, i2) : i10;
            } else {
                int i14 = i6 * 2;
                iArr[i14] = i11;
                iArr[i14 + 1] = i10;
            }
            i6++;
        }
        return i7;
    }

    private OriginalDeathLifeLayout() {
    }
}
