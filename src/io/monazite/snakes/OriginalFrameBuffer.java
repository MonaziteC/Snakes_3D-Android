package io.monazite.snakes;

import java.util.Arrays;

/* loaded from: classes.dex */
public final class OriginalFrameBuffer {
    private OriginalFrameBuffer() {
    }

    public static int multiply444(int i, int i2) {
        if (i2 < 0 || i2 > 15) {
            throw new IllegalArgumentException();
        }
        int i3 = (i2 << 12) / 15;
        return (((i & 15) * i3) >> 12) | (((((i >>> 8) & 15) * i3) >> 12) << 8) | (((((i >>> 4) & 15) * i3) >> 12) << 4);
    }

    public static int add444(int i, int i2) {
        if (i2 < 0 || i2 > 15) {
            throw new IllegalArgumentException();
        }
        return Math.min(15, (i & 15) + i2) | (Math.min(15, ((i >>> 8) & 15) + i2) << 8) | (Math.min(15, ((i >>> 4) & 15) + i2) << 4);
    }

    public static int unpack444(int i) {
        return ((i >>> 4) & 15) | ((i >>> 12) & 3840) | ((i >>> 8) & 240);
    }

    public static int pack444(int i) {
        return ((i & 15) << 4) | ((i & 3840) << 12) | ((i & 240) << 8);
    }

    public static void beforeDraw(int[] iArr, int i, int i2, boolean z) {
        int i3;
        if (i < 0 || (i & 3) != 0 || (i3 = i / 4) > iArr.length) {
            throw new IllegalArgumentException();
        }
        switch (i2) {
            case 0:
                return;
            case 1:
                if (!z) {
                    i3 &= -8;
                }
                Arrays.fill(iArr, 0, i3, z ? -1 : 0);
                return;
            case 2:
            case 3:
                break;
            default:
                throw new IllegalArgumentException("unrecovered framebuffer mode");
        }
        for (int i4 = 0; i4 < i3; i4++) {
            int iUnpack444 = unpack444(iArr[i4]);
            iArr[i4] = pack444(i2 == 2 ? multiply444(iUnpack444, 14) : add444(iUnpack444, 1));
        }
    }
}
