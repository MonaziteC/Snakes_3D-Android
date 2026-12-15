package io.monazite.snakes;

/* loaded from: classes.dex */
final class MultiplierReadout {
    static final int PREFIX = 10;

    static String value(int i) {
        return Integer.toString(Math.max(0, i));
    }

    static float sourceWidth(int i) {
        return (i * 15.0f) + 10.0f;
    }

    static float scale(int i, float f) {
        return Math.min(1.0f, f / sourceWidth(i));
    }

    private MultiplierReadout() {
    }
}
