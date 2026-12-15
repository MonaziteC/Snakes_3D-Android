package io.monazite.snakes;

/* loaded from: classes.dex */
final class PlayStatusPlacement {
    static final float CAMERA_X = 9.0f;
    static final float ROW_HEIGHT = 28.0f;
    static final float TEXT_W = 56.0f;
    static final float TIME_GAP = 4.0f;
    final float barScale;
    final float boostLeft;
    final float boostTop;
    final float centerY;
    final float clockLeft;
    final float clockTop;
    final float columnWidth;
    final float statusCenter;
    final float timerCenter;

    PlayStatusPlacement(float f, float f2) {
        this.columnWidth = f / 3.0f;
        this.timerCenter = this.columnWidth * 0.5f;
        this.statusCenter = f - this.timerCenter;
        this.centerY = f2 - 26.0f;
        this.clockLeft = this.timerCenter - 44.0f;
        this.clockTop = this.centerY - 14.0f;
        this.barScale = Math.min(2.0f, (this.columnWidth - 16.0f) / 46.0f);
        this.boostLeft = this.statusCenter - (this.barScale * 23.0f);
        this.boostTop = this.centerY - (this.barScale * 7.0f);
    }

    float healthLeft() {
        return this.boostLeft + (this.barScale * 3.0f);
    }

    float healthTop() {
        return this.boostTop + (this.barScale * TIME_GAP);
    }
}
