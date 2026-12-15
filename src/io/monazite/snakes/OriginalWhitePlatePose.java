package io.monazite.snakes;

/* loaded from: classes.dex */
final class OriginalWhitePlatePose {
    static final float HEIGHT = 0.5f;

    private OriginalWhitePlatePose() {
    }

    static float localY(float f, int i) {
        return (RuntimeCamera.faceNormal(i) * f) + HEIGHT;
    }

    static float modelScale(int i) {
        return i / 8192.0f;
    }

    static int rgb24(int i) {
        return ((i & 15) * 17) | ((((i >> 8) & 15) * 17) << 16) | ((((i >> 4) & 15) * 17) << 8);
    }

    static int pathTint(int i) {
        int iMax = ((7 - Math.max(0, Math.min(7, i))) * 15) >> 3;
        return Math.min(15, iMax + 8) | (iMax << 8) | (iMax << 4);
    }
}
