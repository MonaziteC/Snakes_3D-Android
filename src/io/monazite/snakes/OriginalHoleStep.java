package io.monazite.snakes;

/* loaded from: classes.dex */
final class OriginalHoleStep {
    private OriginalHoleStep() {
    }

    static int chooseStep(int i, int i2, int i3, int i4, boolean z) {
        return chooseStep(i, i2, i3, i4, z, false);
    }

    static int chooseStep(int i, int i2, int i3, int i4, boolean z, boolean z2) {
        int i5;
        int i6;
        if (i4 <= 0 || i4 > 1073741823 || i < 0 || i >= (i5 = i4 * 2) || i2 < 0 || i2 >= i5 || i3 < 0 || i3 >= i5 || i3 / i4 != (i6 = i / i4)) {
            throw new IllegalArgumentException("expected valid grid positions and an in-plane candidate");
        }
        if (z2 || (z && i2 / i4 == i6)) {
            return i < i4 ? i + i4 : i - i4;
        }
        return i3;
    }

    static int onDestinationFace(int i, int i2, int i3, int i4) {
        if ((i4 == 4 || i4 == 6) && i >= 0 && i < i4 && i2 >= 0 && i2 <= 1 && i3 >= 0 && i3 <= 1) {
            return (i + (i2 == i3 ? 0 : i4 / 2)) % i4;
        }
        throw new IllegalArgumentException("expected square or hex heading and valid faces");
    }
}
