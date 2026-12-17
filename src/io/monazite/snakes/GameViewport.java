package io.monazite.snakes;

/* loaded from: classes.dex */
final class GameViewport {
    static final int PAUSE_HEIGHT = 41;
    static final int PAUSE_WIDTH = 42;
    final float height;
    final int left;
    final int pixelHeight;
    final int pixelWidth;
    final int top;
    final float unit;
    final float width;
    final float density;
    final boolean wideLayout;
    final PlayHudLayout playHud;

    private GameViewport(int i, int i2, int i3, int i4, int i5, int i6, float density) {
        this.pixelWidth = i;
        this.pixelHeight = i2;
        this.left = i3;
        this.top = i4;
        float f = (i - i3) - i5;
        float f2 = (i2 - i4) - i6;
        this.unit = Math.min(f / 360.0f, f2 / 610.0f);
        this.width = f / this.unit;
        this.height = f2 / this.unit;
        this.density = density>0f ? density : this.unit;
        // Match layout to the drawable safe area, not a marketed device type.
        this.wideLayout = f >= .61f*f2;
        this.playHud = new PlayHudLayout(this);
    }

    static GameViewport create(int i, int i2, int i3, int i4, int i5, int i6) {
        return create(i,i2,i3,i4,i5,i6,0f);
    }

    static GameViewport create(int i, int i2, int i3, int i4, int i5, int i6,float density) {
        if (i <= 0 || i2 <= 0 || i3 < 0 || i4 < 0 || i5 < 0 || i6 < 0 || i3 + i5 >= i || i4 + i6 >= i2) {
            return null;
        }
        return new GameViewport(i, i2, i3, i4, i5, i6, density);
    }

    float dp(float value) { return value * density / unit; }
    float menuScale(float scale) { return wideLayout ? Math.min(scale,dp(2.4f)) : scale; }
    float inkScaleLimit() { return wideLayout ? dp(2.15f) : Float.POSITIVE_INFINITY; }

    static boolean canRotateLargeWindow(int wDp,int hDp) {
        int longest=Math.max(wDp,hDp), shortest=Math.min(wDp,hDp);
        return shortest>=600 || (shortest>=480 && shortest>=.60f*longest);
    }

    float x(float f) {
        return (f - this.left) / this.unit;
    }

    float y(float f) {
        return (f - this.top) / this.unit;
    }

    static float pauseLeft(float f) {
        return f - 51.0f;
    }

    static float pauseTop(float f) {
        return f - 98.0f;
    }
}
