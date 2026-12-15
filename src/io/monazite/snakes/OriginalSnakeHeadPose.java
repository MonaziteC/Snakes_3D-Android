package io.monazite.snakes;

/* loaded from: classes.dex */
final class OriginalSnakeHeadPose {
    private OriginalSnakeHeadPose() {
    }

    static float tilt(int i, int i2, int i3) {
        if (i == i2) {
            return 0.0f;
        }
        return (Math.max(0, Math.min(4096, i3)) - 4096) * 7.669904E-4f;
    }

    static float localBodyTilt(boolean z) {
        return z ? -3.1415927f : 0.0f;
    }
}
