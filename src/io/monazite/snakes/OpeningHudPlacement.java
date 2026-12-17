package io.monazite.snakes;

import io.monazite.snakes.RuntimeCamera;

/* loaded from: classes.dex */
final class OpeningHudPlacement {
    final float barX;
    final float height;
    final float originalLeft;
    final float originalTop;
    final PlayStatusPlacement playStatus;
    final float playBarY;
    final float playClockX;
    final float playClockY;
    final float playScoreTop;
    final float scale;
    final float width;

    OpeningHudPlacement(float width, float height) {
        this(width, height, new PlayStatusPlacement(width, height));
    }

    OpeningHudPlacement(float f, float f2, PlayStatusPlacement status) {
        this(f,f2,status,Float.POSITIVE_INFINITY);
    }

    OpeningHudPlacement(float f, float f2, PlayStatusPlacement status,float maxScale) {
        this.playStatus = status;
        this.width = f;
        this.height = f2;
        RuntimeCamera.CanvasFit canvasFit = RuntimeCamera.canvasFit(f / f2);
        float originalScale=(canvasFit.sx*f)/240f;
        this.scale=Math.min(originalScale,maxScale);
        if(scale<originalScale) {
            this.originalLeft=(f-240f*scale)*.5f;
            this.originalTop=(f2-320f*scale)*.5f;
        } else {
            this.originalLeft=(1.0f-canvasFit.sx)*f*.5f;
            this.originalTop=((1.0f-canvasFit.sy)-canvasFit.shiftY)*f2*.5f;
        }
        this.barX = this.originalLeft + (this.scale * 74.0f);
        this.playScoreTop = (this.scale * 21.0f) + 8.0f;
        this.playBarY = this.playScoreTop + 17f * scale;
        this.playClockX = status.clockLeft;
        this.playClockY = status.clockTop;
    }

    float barWidth() {
        return this.scale * 93.0f;
    }

    float barHeight() {
        return this.scale * 4.0f;
    }

    float clockSize() {
        return this.scale * 22.0f;
    }

    float clockSize(int i, int i2) {
        return interpolate(clockSize(), playStatus.clockSize, i, i2);
    }

    float barY(int i, int i2) {
        return interpolate(this.originalTop + (this.scale * 128.0f), this.playBarY, i, i2);
    }

    float clockX(int i, int i2) {
        return interpolate(this.originalLeft + (this.scale * OpeningTextSlots.CLOCK_LEFT), this.playClockX, i, i2);
    }

    float clockY(int i, int i2) {
        return interpolate(this.originalTop + (this.scale * OpeningTextSlots.CLOCK_TOP), this.playClockY, i, i2);
    }

    // At the start of settlement keep the clock in the real bottom-left
    // status column. Only the bonus transfer moves it into the authored frame.
    float settlementClockX(int transfer) {
        return settle(playClockX,originalLeft+scale*OpeningTextSlots.CLOCK_LEFT,transfer);
    }

    float settlementClockY(int transfer) {
        return settle(playClockY,originalTop+scale*OpeningTextSlots.BONUS_TOP,transfer);
    }

    float settlementClockSize(int transfer) {
        return settle(playStatus.clockSize,clockSize(),transfer);
    }

    private static float settle(float start,float target,int transfer) {
        if (transfer<=0) return start;
        if (transfer>=16) return target;
        return start+(target-start)*transfer/16f;
    }

    private static float interpolate(float f, float f2, int i, int i2) {
        if (i != 2 || i2 <= 16) {
            return f;
        }
        return i2 >= 32 ? f2 : f + ((f2 - f) * ((i2 - 16) / 16.0f));
    }
}
