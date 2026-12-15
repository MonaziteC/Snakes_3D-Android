package io.monazite.snakes;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Picture;

/* loaded from: classes.dex */
final class SisVectorHud_life {
    SisVectorHud_life() {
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
        Canvas canvasBeginRecording = picture.beginRecording(56, 17);
        Paint paint = new Paint(1);
        canvasBeginRecording.save();
        Path path = new Path();
        path.addRect(0.0f, 0.0f, 56.0f, 17.0f, Path.Direction.CW);
        canvasBeginRecording.clipPath(path);
        Path path2 = new Path();
        path2.moveTo(0.6f, 8.5f);
        path2.lineTo(15.0f, 4.6f);
        path2.lineTo(36.8f, 4.6f);
        path2.lineTo(40.5f, 0.55f);
        path2.lineTo(42.0f, 0.55f);
        path2.lineTo(55.4f, 8.0f);
        path2.lineTo(55.4f, 9.0f);
        path2.lineTo(42.0f, 16.45f);
        path2.lineTo(40.5f, 16.45f);
        path2.lineTo(36.8f, 12.4f);
        path2.lineTo(15.0f, 12.4f);
        path2.close();
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(-10066330);
        canvasBeginRecording.drawPath(path2, paint);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.0f);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.BUTT);
        paint.setColor(-1);
        canvasBeginRecording.drawPath(path2, paint);
        Path path3 = new Path();
        path3.moveTo(4.7f, 8.5f);
        path3.lineTo(15.4f, 6.1f);
        path3.lineTo(37.4f, 6.1f);
        path3.lineTo(41.1f, 2.0f);
        path3.lineTo(41.8f, 2.0f);
        path3.lineTo(53.9f, 8.5f);
        path3.lineTo(41.8f, 15.0f);
        path3.lineTo(41.1f, 15.0f);
        path3.lineTo(37.4f, 10.9f);
        path3.lineTo(15.4f, 10.9f);
        path3.close();
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(-16777216);
        canvasBeginRecording.drawPath(path3, paint);
        Path path4 = new Path();
        path4.moveTo(21.5f, 5.0f);
        path4.lineTo(21.5f, 12.0f);
        path4.moveTo(31.5f, 5.0f);
        path4.lineTo(31.5f, 12.0f);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3.0f);
        paint.setStrokeJoin(Paint.Join.MITER);
        paint.setStrokeCap(Paint.Cap.BUTT);
        paint.setColor(-10066330);
        canvasBeginRecording.drawPath(path4, paint);
        Path path5 = new Path();
        path5.moveTo(21.5f, 5.0f);
        path5.lineTo(21.5f, 12.0f);
        path5.moveTo(31.5f, 5.0f);
        path5.lineTo(31.5f, 12.0f);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.0f);
        paint.setStrokeJoin(Paint.Join.MITER);
        paint.setStrokeCap(Paint.Cap.BUTT);
        paint.setColor(-1);
        canvasBeginRecording.drawPath(path5, paint);
        canvasBeginRecording.restore();
        picture.endRecording();
        return picture;
    }
}
