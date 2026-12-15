package io.monazite.snakes;

/* loaded from: classes.dex */
final class OriginalFloorSurface {
    static final int REGULAR_PANEL_Q12 = 2662;
    static final int TRANSIENT_PANEL_Q12 = 2867;
    private static final Mesh SQUARE = new Mesh(false);
    private static final Mesh HEX = new Mesh(true);

    static final class Mesh {
        final int brightFrom;
        final int[] xz;

        Mesh(boolean z) {
            int[] iArrTerrainRim = BoardGeometry.terrainRim(z);
            int[] iArr = new int[iArrTerrainRim.length];
            for (int i = 0; i < iArrTerrainRim.length; i++) {
                iArr[i] = OriginalCameraTarget.mul(iArrTerrainRim[i], OriginalFloorSurface.REGULAR_PANEL_Q12);
            }
            int length = iArrTerrainRim.length / 2;
            this.brightFrom = length * 12;
            this.xz = new int[this.brightFrom + ((length - 2) * 6)];
            int iPut = 0;
            int i2 = 0;
            while (i2 < iArrTerrainRim.length) {
                int i3 = i2 + 2;
                int length2 = i3 % iArrTerrainRim.length;
                int i4 = i2;
                iPut = put(put(iPut, iArrTerrainRim, i4, iArrTerrainRim, length2, iArr, length2), iArrTerrainRim, i4, iArr, length2, iArr, i2);
                i2 = i3;
            }
            int iPut2 = iPut;
            int i5 = 2;
            while (true) {
                int i6 = i5 + 2;
                if (i6 >= iArrTerrainRim.length) {
                    return;
                }
                iPut2 = put(iPut2, iArr, 0, iArr, i5, iArr, i6);
                i5 = i6;
            }
        }

        private int put(int i, int[] iArr, int i2, int[] iArr2, int i3, int[] iArr3, int i4) {
            int i5 = i + 1;
            this.xz[i] = iArr[i2];
            int i6 = i5 + 1;
            this.xz[i5] = iArr[i2 + 1];
            int i7 = i6 + 1;
            this.xz[i6] = iArr2[i3];
            int i8 = i7 + 1;
            this.xz[i7] = iArr2[i3 + 1];
            int i9 = i8 + 1;
            this.xz[i8] = iArr3[i4];
            int i10 = i9 + 1;
            this.xz[i9] = iArr3[i4 + 1];
            return i10;
        }
    }

    static Mesh ordinary(boolean z) {
        return z ? HEX : SQUARE;
    }

    static boolean paintsTerrain(Game game, int i) {
        return !game.gap(i);
    }

    static boolean authoredRouteTile(int i) {
        return i >= 4 && i <= 6;
    }

    static boolean ordinaryTile(int i) {
        return i < 0 || i >= 7;
    }

    static int darkRgb(int i) {
        int i2 = ((i >>> 20) & 15) >> 1;
        int i3 = ((i >>> 12) & 15) >> 1;
        return ((((i >>> 4) & 15) >> 1) * 17) | ((i2 * 17) << 16) | ((i3 * 17) << 8);
    }

    private OriginalFloorSurface() {
    }
}
