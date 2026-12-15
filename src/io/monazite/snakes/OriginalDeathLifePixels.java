package io.monazite.snakes;

import java.util.Arrays;

/* loaded from: classes.dex */
final class OriginalDeathLifePixels {
    private OriginalDeathLifePixels() {
    }

    static int blendNativeWords(int i, int i2, int i3) {
        if (i3 < 0 || i3 > 15) {
            throw new IllegalArgumentException();
        }
        return ((-16777216) & i) == 0 ? i2 : OriginalFrameBuffer.pack444(OriginalFrameBuffer.multiply444(OriginalFrameBuffer.unpack444(i), i3) + OriginalFrameBuffer.multiply444(OriginalFrameBuffer.unpack444(i2), 15 - i3));
    }

    static int spacing(int i) {
        if (i < 0 || i > 15) {
            throw new IllegalArgumentException();
        }
        return Math.max(1, i);
    }

    static void scatterArgb(int[] iArr, int[] iArr2, int i, int i2, int i3) {
        if (iArr.length != 952 || i <= 0 || i2 <= 0 || i * i2 != iArr2.length) {
            throw new IllegalArgumentException();
        }
        Arrays.fill(iArr2, 0);
        int iSpacing = spacing(i3);
        int i4 = (i / 2) - (iSpacing * 28);
        int i5 = (i2 / 2) - (iSpacing * 8);
        for (int i6 = 0; i6 < 17; i6++) {
            int i7 = (i6 * iSpacing) + i5;
            if (i7 >= 0 && i7 < i2) {
                int i8 = i6 * 56;
                for (int i9 = 0; i9 < 56; i9++) {
                    int i10 = (i9 * iSpacing) + i4;
                    int i11 = iArr[i8 + i9];
                    if (i10 >= 0 && i10 < i && (i11 >>> 24) != 0) {
                        iArr2[(i7 * i) + i10] = (-16777216) | i11;
                    }
                }
            }
        }
    }
}
