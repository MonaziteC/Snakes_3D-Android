package io.monazite.snakes;

/* loaded from: classes.dex */
final class VisualMotion {
    VisualMotion() {
    }

    static float clamp(float f) {
        return Math.max(0.0f, Math.min(1.0f, f));
    }

    static float ease(float f) {
        float fClamp = clamp(f);
        return fClamp * fClamp * (3.0f - (fClamp * 2.0f));
    }

    static float mix(float f, float f2, float f3) {
        return f + ((f2 - f) * f3);
    }

    static float approach(float f, float f2, float f3, float f4) {
        return mix(f, f2, 1.0f - ((float) Math.exp((-Math.max(0.0f, f3)) * f4)));
    }

    static float angle(float f, float f2, float f3, float f4) {
        double d = f2 - f;
        return f + (((float) Math.atan2(Math.sin(d), Math.cos(d))) * (1.0f - ((float) Math.exp((-Math.max(0.0f, f3)) * f4))));
    }

    static float frame(float f, int i, boolean z) {
        float fClamp;
        if (i <= 1) {
            return 0.0f;
        }
        if (z) {
            fClamp = f - ((float) Math.floor(f));
        } else {
            fClamp = clamp(f);
            i--;
        }
        return fClamp * i;
    }

    static int nextFrame(int i, int i2, boolean z) {
        int i3 = i + 1;
        return z ? i3 % i2 : Math.min(i3, i2 - 1);
    }

    static float flipAngle(float f) {
        return ease(f / 0.45f) * 3.1415927f;
    }

    static float noticeAlpha(float f) {
        return ease((1.25f - f) / 0.12f) * ease(f / 0.25f);
    }
}
