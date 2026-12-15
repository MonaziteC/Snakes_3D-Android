package io.monazite.snakes;

/* loaded from: classes.dex */
public final class OriginalProjection {

    public static final class Bounds {
        public int maxW;
        public int maxX;
        public int maxY;
        public int minW;
        public int minX;
        public int minY;
    }

    private OriginalProjection() {
    }

    public static final class Vertex {
        public final int flags;
        public final int[] v;

        Vertex(int[] iArr, int i) {
            this.v = iArr;
            this.flags = i;
        }
    }

    public static int flags(int[] iArr, Bounds bounds) {
        int i;
        int i2;
        if (iArr[0] < bounds.minX) {
            i = 2;
        } else {
            i = iArr[0] > bounds.maxX ? 1 : 0;
        }
        if (iArr[1] < bounds.minY) {
            i2 = 8;
        } else {
            i2 = iArr[1] > bounds.maxY ? 4 : 0;
        }
        return i | i2 | (iArr[3] < bounds.minW ? 16 : 0) | (iArr[3] > bounds.maxW ? 32 : 0);
    }

    public static Vertex project(int[] iArr, int[] iArr2, int[] iArr3, int[] iArr4, Bounds bounds, boolean z, boolean z2, int i) {
        if (!z) {
            int[] iArrTransform = OriginalCameraSpecial.transform(iArr2, iArr);
            int iFlags = flags(iArrTransform, bounds);
            iArrTransform[3] = i;
            return new Vertex(iArrTransform, iFlags);
        }
        int[] iArrTransform2 = z2 ? OriginalCameraSpecial.transform(iArr3, OriginalCameraSpecial.transform(iArr2, iArr)) : OriginalCameraSpecial.transform(OriginalView.compose(iArr2, iArr3), iArr);
        if (iArrTransform2[3] != 0) {
            long j = 1073741824 / iArrTransform2[3];
            iArrTransform2[0] = (int) ((iArrTransform2[0] * j) >> 18);
            iArrTransform2[1] = (int) ((iArrTransform2[1] * j) >> 18);
        }
        int i2 = iArrTransform2[0];
        long j2 = i2;
        long j3 = iArrTransform2[1];
        long j4 = iArrTransform2[2];
        iArrTransform2[0] = ((int) ((((iArr4[0] * j2) + (iArr4[1] * j3)) + (iArr4[2] * j4)) >> 12)) + iArr4[3];
        iArrTransform2[1] = ((int) ((((iArr4[4] * j2) + (iArr4[5] * j3)) + (iArr4[6] * j4)) >> 12)) + iArr4[7];
        int iFlags2 = flags(iArrTransform2, bounds);
        if ((iFlags2 & 16) != 0) {
            if ((iFlags2 & 3) != 0) {
                iFlags2 |= 3;
            }
            if ((iFlags2 & 12) != 0) {
                iFlags2 |= 12;
            }
        }
        return new Vertex(iArrTransform2, iFlags2);
    }
}
