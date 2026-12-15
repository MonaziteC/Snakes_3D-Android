package io.monazite.snakes;

/* loaded from: classes.dex */
final class OriginalEnergyPose {
    static final int ORDINARY_TINT = 65280;

    private OriginalEnergyPose() {
    }

    static int scaleQ12(int i) {
        return Math.min(8, Math.max(0, i)) << 9;
    }

    static int angle(int i) {
        return (i & 31) << 7;
    }

    static int previewPhase(float f) {
        if (f <= 0.0f || Float.isInfinite(f)) {
            return 0;
        }
        return (int) (((f * 21.333788454153687d) % 32.0d) * 128.0d);
    }

    static int displayAngle(int i, int i2) {
        return (angle(i) + Math.max(0, i2)) & 4095;
    }

    static float previewLift(int i) {
        if (i < 0) {
            return 0.0f;
        }
        return 0.04f * (1.0f - ((float) Math.cos(i * 0.0015339807878856412d)));
    }

    static void rotate(float f, float f2, float f3, float f4, float f5, float f6, float[] fArr) {
        float f7 = (f5 * f) - (f6 * f2);
        float f8 = (f * f6) + (f2 * f5);
        float f9 = (f5 * f8) - (f6 * f3);
        float f10 = (f8 * f6) + (f3 * f5);
        fArr[0] = ((f5 * f7) + (f6 * f10)) * f4;
        fArr[1] = f9 * f4;
        fArr[2] = (((-f6) * f7) + (f5 * f10)) * f4;
    }
}
