package io.monazite.snakes;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Picture;
import android.graphics.RectF;

/* loaded from: classes.dex */
final class SisVectorHud {
    private static final String[] KEYS = {"mainlogo", "mastlogo", "life", "health_normal", "boost", "clock", "evolver_bar-empty", "evolver_bar-full", "shield", "tunnel", "tele", "bigfatnumbers"};
    private static final int[] COUNTS = {1, 1, 1, 65, 52, 9, 1, 1, 12, 12, 12, 10};
    private static final Picture[][] CACHE = new Picture[KEYS.length][];

    SisVectorHud() {
    }

    static void drawPicture(Canvas canvas, Picture picture, RectF rectF, Paint paint) {
        if (paint.getColorFilter() == null) {
            canvas.drawPicture(picture, rectF);
            return;
        }
        int iSaveLayer = canvas.saveLayer(rectF, paint);
        try {
            canvas.drawPicture(picture, rectF);
        } finally {
            canvas.restoreToCount(iSaveLayer);
        }
    }

    static Picture frame(String str, int i, int i2) {
        int i3 = 0;
        while (i3 < KEYS.length && !KEYS[i3].equals(str)) {
            i3++;
        }
        if (i3 == KEYS.length || i2 != COUNTS[i3] || i < 0 || i >= i2) {
            return null;
        }
        if (CACHE[i3] == null) {
            CACHE[i3] = new Picture[i2];
        }
        Picture pictureFrame = CACHE[i3][i];
        if (pictureFrame == null) {
            switch (i3) {
                case 0:
                    pictureFrame = SisVectorHud_mainlogo.frame(i);
                    break;
                case 1:
                    pictureFrame = SisVectorHud_mastlogo.frame(i);
                    break;
                case 2:
                    pictureFrame = SisVectorHud_life.frame(i);
                    break;
                case 3:
                    pictureFrame = SisVectorHud_health_normal.frame(i);
                    break;
                case 4:
                    pictureFrame = SisVectorHud_boost.frame(i);
                    break;
                case 5:
                    pictureFrame = SisVectorHud_clock.frame(i);
                    break;
                case 6:
                    pictureFrame = SisVectorHud_evolver_bar_empty.frame(i);
                    break;
                case 7:
                    pictureFrame = SisVectorHud_evolver_bar_full.frame(i);
                    break;
                case 8:
                    pictureFrame = SisVectorHud_shield.frame(i);
                    break;
                case 9:
                    pictureFrame = SisVectorHud_tunnel.frame(i);
                    break;
                case 10:
                    pictureFrame = SisVectorHud_tele.frame(i);
                    break;
                case 11:
                    pictureFrame = SisVectorHud_bigfatnumbers.frame(i);
                    break;
                default:
                    throw new AssertionError();
            }
            CACHE[i3][i] = pictureFrame;
        }
        return pictureFrame;
    }
}
