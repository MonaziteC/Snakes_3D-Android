package io.monazite.snakes;

import android.graphics.Canvas;
import android.graphics.Paint;

/** Paint UI glyphs in device pixels while retaining the authored logical layout. */
final class PixelText {
    private PixelText() {}

    // The canvas already contains the UI scale. Cancel just that scale for glyph
    // rasterization, retaining the original translation and clip. No bitmap cache
    // or extra resampling pass is introduced.
    static void draw(Canvas canvas, Paint paint, String text, float x, float baselinePx,
                     float scale, float originYPx) {
        if (text.isEmpty()) return;
        int save = canvas.save();
        try {
            canvas.scale(1f / scale, 1f / scale);
            canvas.drawText(text, x * scale, Math.round(originYPx + baselinePx) - originYPx, paint);
        } finally {
            canvas.restoreToCount(save);
        }
    }
}
