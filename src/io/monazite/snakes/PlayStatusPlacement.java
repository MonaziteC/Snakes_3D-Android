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
    final float clockSize;
    final float columnWidth;
    final float statusCenter;
    final float timerCenter;
    final float scale;

    PlayStatusPlacement(float f, float f2) {
        this(f,f2,Float.POSITIVE_INFINITY);
    }
    PlayStatusPlacement(float f, float f2,float columnLimit) {
        this(f,f2,Math.min(f/3f,columnLimit),0f,1f,0f);
    }

    static PlayStatusPlacement wide(float w,float centerY,float inset,float scale,float bars) {
        return new PlayStatusPlacement(w,centerY,2f*inset,inset,scale,bars);
    }

    private PlayStatusPlacement(float w,float y,float column,float inset,float scale,float bars) {
        boolean wide=inset>0f;
        this.columnWidth=column;
        this.timerCenter=column*.5f;
        this.statusCenter=w-timerCenter;
        this.centerY=wide ? y : y-26f;
        this.clockSize=ROW_HEIGHT*scale;
        this.clockLeft=timerCenter-(wide ? clockSize*.5f : 44f);
        this.clockTop=centerY-clockSize*.5f;
        this.barScale=wide ? bars*scale : Math.min(2f,(column-16f)/46f);
        this.boostLeft=statusCenter-barScale*23f;
        this.boostTop=centerY-barScale*7f;
        this.scale=scale;
    }

    float healthLeft() {
        return this.boostLeft + (this.barScale * 3.0f);
    }

    float healthTop() {
        return this.boostTop + (this.barScale * TIME_GAP);
    }
}
