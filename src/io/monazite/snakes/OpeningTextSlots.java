package io.monazite.snakes;

/* loaded from: classes.dex */
final class OpeningTextSlots {
    static final int DIGITS_HEIGHT = 14;
    // 240-wide S60 canvas. Preserve the 23-unit clock-to-digits pitch.
    static final int CLOCK_SIZE = 22;
    static final int CLOCK_LEFT = (240 - (23 + 3 * 15)) / 2;
    static final int DIGITS_LEFT = CLOCK_LEFT + 23;
    static final int CLOCK_TOP = 170;
    static final int BONUS_TOP = 186;
    static final int DIGIT_OFFSET = (CLOCK_SIZE - DIGITS_HEIGHT) / 2;
    static final int DIGITS_TOP = CLOCK_TOP + DIGIT_OFFSET;
    static final int HINT1 = 2;
    static final int HINT2 = 3;
    static final int NAME = 1;
    static final int SECONDS = 4;
    static final int TITLE = 0;
    private static final int[] TOP = {49, 67, 89, 106, 197};
    private static final int[] BOTTOM = {63, 83, 102, 121, 211};

    static float nominal(int i) {
        return i <= NAME ? 11.0f : 10.0f;
    }

    static float fit(int i, float f, float f2, float f3) {
        return Math.min(1.0f, Math.min(218.0f / Math.max(1.0f, Math.max(f, f3)), ((BOTTOM[i] - TOP[i]) - 2.0f) / Math.max(1.0f, f2)));
    }

    static float baseline(int i, float f, float f2) {
        return (((TOP[i] + BOTTOM[i]) - f) - f2) * 0.5f;
    }

    static float x(float f, float f2) {
        return 120.0f - ((f + f2) * 0.5f);
    }

    static int top(int i) {
        return TOP[i];
    }

    static int bottom(int i) {
        return BOTTOM[i];
    }

    private OpeningTextSlots() {
    }
}
