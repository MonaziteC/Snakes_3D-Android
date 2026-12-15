package io.monazite.snakes;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Picture;

/* loaded from: classes.dex */
final class SisVectorHud_evolver_bar_empty {
    SisVectorHud_evolver_bar_empty() {
    }

    static Picture frame(int i) {
        switch (i) {
            case 0:
                return f0();
            default:
                throw new IllegalArgumentException("frame " + i);
        }
    }

    private static Picture f0() {
        Picture picture = new Picture();
        Canvas canvasBeginRecording = picture.beginRecording(93, 4);
        Paint paint = new Paint(1);
        canvasBeginRecording.save();
        Path path = new Path();
        path.addRect(0.0f, 0.0f, 93.0f, 4.0f, Path.Direction.CW);
        canvasBeginRecording.clipPath(path);
        Path path2 = new Path();
        path2.moveTo(1.0f, 0.0f);
        path2.lineTo(92.0f, 0.0f);
        path2.lineTo(92.0f, 1.0f);
        path2.lineTo(93.0f, 1.0f);
        path2.lineTo(93.0f, 3.0f);
        path2.lineTo(92.0f, 3.0f);
        path2.lineTo(92.0f, 4.0f);
        path2.lineTo(1.0f, 4.0f);
        path2.lineTo(1.0f, 3.0f);
        path2.lineTo(0.0f, 3.0f);
        path2.lineTo(0.0f, 1.0f);
        path2.lineTo(1.0f, 1.0f);
        path2.close();
        Path path3 = new Path();
        path3.moveTo(1.0f, 0.5f);
        path3.lineTo(92.0f, 0.5f);
        path3.moveTo(1.0f, 3.5f);
        path3.lineTo(92.0f, 3.5f);
        path3.moveTo(0.5f, 1.0f);
        path3.lineTo(0.5f, 3.0f);
        path3.moveTo(92.5f, 1.0f);
        path3.lineTo(92.5f, 3.0f);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.0f);
        paint.setStrokeJoin(Paint.Join.MITER);
        paint.setStrokeCap(Paint.Cap.BUTT);
        paint.setColor(-16768376);
        canvasBeginRecording.drawPath(path3, paint);
        canvasBeginRecording.restore();
        picture.endRecording();
        return picture;
    }
}
