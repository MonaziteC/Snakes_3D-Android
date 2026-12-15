package io.monazite.snakes;

/* loaded from: classes.dex */
final class OriginalSoftWall {
    private static final int[][] SQUARE = {new int[]{1285, 1028, 1028, 1285}, new int[]{2056, 1542, 1542, 2056}};
    private static final int[][] HEX = {new int[]{1285, 1028, 1028, 1028, 1285, 1285}, new int[]{2056, 1799, 1542, 1542, 1799, 2056}};

    private OriginalSoftWall() {
    }

    static int rgb(boolean z, int i, int i2) {
        int i3 = (z ? HEX : SQUARE)[i][i2];
        return ((i3 & 15) * 17) | (((i3 >> 8) * 17) << 16) | ((((i3 >> 4) & 15) * 17) << 8);
    }
}
