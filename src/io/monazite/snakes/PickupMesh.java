package io.monazite.snakes;

/* loaded from: classes.dex */
final class PickupMesh {
    static final int[] VERTICES = {0, 0, -4096, -1024, -1024, -1024, 1024, -1024, -1024, 1024, 1024, -1024, -1024, 1024, -1024, -4096, 0, 0, -1024, -1024, 1024, -1024, 1024, 1024, 0, 0, 4096, 1024, -1024, 1024, 1024, 1024, 1024, 4096, 0, 0, 0, 4096, 0, 0, -4096, 0};
    static final int[] FACES = {2, 1, 0, 3, 2, 0, 4, 3, 0, 1, 4, 0, 1, 6, 5, 4, 1, 5, 7, 4, 5, 6, 7, 5, 6, 9, 8, 7, 6, 8, 10, 7, 8, 9, 10, 8, 9, 2, 11, 10, 9, 11, 3, 10, 11, 2, 3, 11, 4, 7, 12, 3, 4, 12, 10, 3, 12, 7, 10, 12, 6, 1, 13, 9, 6, 13, 2, 9, 13, 1, 2, 13};

    PickupMesh() {
    }

    static boolean isGiant(int i) {
        return i == 1 || i == 3;
    }

    static int giantVertexColor(int i) {
        return (i & 1) == 0 ? 16777215 : 255;
    }

    static float giantBirth(int i) {
        return Math.min(8, Math.max(0, i)) / 8.0f;
    }
}
