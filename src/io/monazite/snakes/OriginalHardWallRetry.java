package io.monazite.snakes;

import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;

/* loaded from: classes.dex */
final class OriginalHardWallRetry {

    static final class Result {
        final int attempts;
        final int cell;
        final boolean exhausted;
        final int raw;

        Result(int i, int i2, int i3, boolean z) {
            this.raw = i;
            this.cell = i2;
            this.attempts = i3;
            this.exhausted = z;
        }
    }

    private OriginalHardWallRetry() {
    }

    static int index(int[] iArr, int i) {
        for (int i2 = 0; i2 < iArr.length; i2++) {
            if (iArr[i2] == i) {
                return i2;
            }
        }
        throw new IllegalArgumentException("invalid raw heading");
    }

    static Result resolve(int[] iArr, int i, int i2, int i3, boolean z, IntUnaryOperator intUnaryOperator, IntPredicate intPredicate) {
        if (iArr.length != 4 && iArr.length != 6) {
            throw new IllegalArgumentException("invalid grid");
        }
        int i4 = iArr.length == 4 ? 1 : 2;
        if (!z) {
            i4 = -i4;
        }
        int i5 = 0;
        while (intPredicate.test(i3)) {
            if (i5 < 2) {
                i2 = i;
            }
            i2 = iArr[Math.floorMod(index(iArr, i2) + i4, iArr.length)];
            if (i5 < 2) {
                i4 = -i4;
            }
            i5++;
            if (i5 == 6) {
                return new Result(i2, i3, i5, true);
            }
            i3 = intUnaryOperator.applyAsInt(i2);
        }
        return new Result(i2, i3, i5, false);
    }
}
