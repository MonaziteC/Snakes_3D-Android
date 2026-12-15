package io.monazite.snakes;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/* loaded from: classes.dex */
final class OriginalOpeningMotion {
    private int quarters;
    private int remainder;

    OriginalOpeningMotion(int i) {
        if (i < 0 || i >= 4096) {
            throw new IllegalArgumentException("quarter remainder");
        }
        this.remainder = i;
    }

    int remainderQ12() {
        return this.remainder;
    }

    int quarters() {
        return this.quarters;
    }

    void world(IntSupplier intSupplier, IntSupplier intSupplier2, IntConsumer intConsumer) {
        for (int i = 0; i < 4; i++) {
            int asInt = intSupplier.getAsInt();
            int asInt2 = intSupplier2.getAsInt();
            if (asInt < 0 || asInt2 < 0) {
                throw new IllegalArgumentException("negative live motion");
            }
            long j = (asInt * asInt2) >> 14;
            if (j > 2147479552) {
                throw new IllegalArgumentException("live motion overflow");
            }
            this.remainder += (int) j;
            while (this.remainder >= 4096) {
                this.remainder -= 4096;
                int i2 = this.quarters + 1;
                this.quarters = i2;
                intConsumer.accept(i2);
            }
        }
    }
}
