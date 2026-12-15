package io.monazite.snakes;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import java.io.IOException;

/* loaded from: classes.dex */
final class SisEffectsRender {
    private final Paint multiplierInk = new Paint(1);
    private final Path multiplierOutline = new Path();

    SisEffectsRender() {
    }

    void drawMultiplier(Game game, Canvas canvas, float f, float f2) {
        int iMultiplierFrame = SisEffects.multiplierFrame(game);
        if (iMultiplierFrame < 0) {
            return;
        }
        float fMin = Math.min(f / 240.0f, f2 / 320.0f);
        float fScaleQ12 = (OriginalMultiplierBurst.scaleQ12(iMultiplierFrame) * fMin) / 4096.0f;
        String str = "x" + game.sisFX.multiple;
        float length = (f * 0.5f) - (((str.length() - 1) * 5) * fScaleQ12);
        float f3 = 0.5f * f2;
        this.multiplierOutline.rewind();
        for (int i = 0; i < str.length(); i++) {
            for (String str2 : OriginalMultiplierBurst.contours(str.charAt(i)).split("/")) {
                for (int i2 = 0; i2 < str2.length(); i2 += 2) {
                    float fCharAt = ((str2.charAt(i2) - 'E') * fScaleQ12) + length;
                    float fCharAt2 = ((str2.charAt(i2 + 1) - 'E') * fScaleQ12) + f3;
                    Path path = this.multiplierOutline;
                    if (i2 == 0) {
                        path.moveTo(fCharAt, fCharAt2);
                    } else {
                        path.lineTo(fCharAt, fCharAt2);
                    }
                }
                this.multiplierOutline.close();
            }
            length += 10.0f * fScaleQ12;
        }
        int iShade444 = OriginalMultiplierBurst.shade444(iMultiplierFrame) * 17;
        this.multiplierInk.setColor(Color.rgb(iShade444, iShade444, iShade444));
        this.multiplierInk.setStyle(Paint.Style.STROKE);
        this.multiplierInk.setStrokeWidth(fMin);
        canvas.drawPath(this.multiplierOutline, this.multiplierInk);
    }

    void overlay(Game game, Canvas canvas, OriginalHudVectors originalHudVectors, float f, float f2, float f3, float scoreBaseline) {
        SisEffects sisEffects = game.sisFX;
        if (sisEffects == null || game.over) {
            return;
        }
        if (game.multi < 1) {
            return;
        }
        int i = game.ticks;
        float fMin = Math.min(f / 240.0f, f2 / 320.0f);
        float f4 = 5.0f * fMin;
        float f5 = f3 + 8.0f;
        SisEffects.ScoreDisplay points = sisEffects.displayedPoints(i);
        if (points.visible(i)) {
            float fMax = f4 + (Math.max(0, 3 - count(points.subtotal)) * 5 * fMin);
            float f6 = fMin * 10.0f;
            // Align the static subtotal's actual digit ink, without moving the flying points.
            float subtotalTop=Float.isNaN(scoreBaseline) ? f5 : scoreBaseline-OriginalHudVectors.digitInkBaseline(f6,f6);
            number(canvas, originalHudVectors, points.subtotal, fMax, subtotalTop, f6, 15);
            for (int i2 = 0; i2 < 16; i2++) {
                int i3 = i - points.born[i2];
                int i4 = points.amounts[i2];
                if (i4 > 0 && i3 >= 0 && i3 < 8) {
                    float f7 = (8 - i3) / 8.0f;
                    number(canvas, originalHudVectors, i4, fMax + ((((f * 0.5f) - (60.0f * fMin)) - fMax) * f7), f5 + ((((0.5f * f2) - (20.0f * fMin)) - f5) * f7), f6 * ((f7 * 1.5f) + 1.0f), Math.min(15, i3 + 8));
                }
            }
        }
        drawMultiplier(game, canvas, f, f2);
    }

    private static int count(int i) {
        int i2 = 1;
        while (i >= 10) {
            i2++;
            i /= 10;
        }
        return i2;
    }

    private static void number(Canvas canvas, OriginalHudVectors originalHudVectors, int i, float f, float f2, float f3, int i2) {
        int i3 = i;
        for (int iCount = count(i) - 1; iCount >= 0; iCount--) {
            originalHudVectors.digit(canvas, i3 % 10, f + (iCount * f3), f2, f3, f3, -1, i2);
            i3 /= 10;
        }
    }
}
