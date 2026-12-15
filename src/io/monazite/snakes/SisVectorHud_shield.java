package io.monazite.snakes;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Picture;

/* loaded from: classes.dex */
final class SisVectorHud_shield {
    SisVectorHud_shield() {
    }

    static Picture frame(int i) {
        switch (i) {
            case 0:
                return f0();
            case 1:
                return f1();
            case 2:
                return f2();
            case 3:
                return f3();
            case 4:
                return f4();
            case 5:
                return f5();
            case 6:
                return f6();
            case 7:
                return f7();
            case 8:
                return f8();
            case 9:
                return f9();
            case 10:
                return f10();
            case 11:
                return f11();
            default:
                throw new IllegalArgumentException("frame " + i);
        }
    }

    private static Picture f0() {
        Picture picture = new Picture();
        Canvas canvasBeginRecording = picture.beginRecording(18, 18);
        Paint paint = new Paint(1);
        canvasBeginRecording.save();
        Path path = new Path();
        path.addRect(0.0f, 0.0f, 18.0f, 18.0f, Path.Direction.CW);
        canvasBeginRecording.clipPath(path);
        Path path2 = new Path();
        path2.addOval(4.36f, 1.39f, 13.64f, 10.67f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 4.36f, 1.39f, 13.64f, 10.67f));
        canvasBeginRecording.drawPath(path2, paint);
        Path path3 = new Path();
        path3.addOval(7.9139f, 4.315f, 19.4739f, 15.875f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 7.9139f, 4.315f, 19.4739f, 15.875f));
        canvasBeginRecording.drawPath(path3, paint);
        Path path4 = new Path();
        path4.addOval(-1.4739f, 4.315f, 10.0861f, 15.875f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, -1.4739f, 4.315f, 10.0861f, 15.875f));
        canvasBeginRecording.drawPath(path4, paint);
        canvasBeginRecording.restore();
        picture.endRecording();
        return picture;
    }

    private static Picture f1() {
        Picture picture = new Picture();
        Canvas canvasBeginRecording = picture.beginRecording(18, 18);
        Paint paint = new Paint(1);
        canvasBeginRecording.save();
        Path path = new Path();
        path.addRect(0.0f, 0.0f, 18.0f, 18.0f, Path.Direction.CW);
        canvasBeginRecording.clipPath(path);
        Path path2 = new Path();
        path2.addOval(6.1679f, 1.5076f, 15.5395f, 10.8792f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 6.1679f, 1.5076f, 15.5395f, 10.8792f));
        canvasBeginRecording.drawPath(path2, paint);
        Path path3 = new Path();
        path3.addOval(-1.8697f, 3.6786f, 9.1943f, 14.7426f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, -1.8697f, 3.6786f, 9.1943f, 14.7426f));
        canvasBeginRecording.drawPath(path3, paint);
        Path path4 = new Path();
        path4.addOval(6.5017f, 4.8338f, 18.4661f, 16.7982f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 6.5017f, 4.8338f, 18.4661f, 16.7982f));
        canvasBeginRecording.drawPath(path4, paint);
        canvasBeginRecording.restore();
        picture.endRecording();
        return picture;
    }

    private static Picture f2() {
        Picture picture = new Picture();
        Canvas canvasBeginRecording = picture.beginRecording(18, 18);
        Paint paint = new Paint(1);
        canvasBeginRecording.save();
        Path path = new Path();
        path.addRect(0.0f, 0.0f, 18.0f, 18.0f, Path.Direction.CW);
        canvasBeginRecording.clipPath(path);
        Path path2 = new Path();
        path2.addOval(7.6661f, 1.8462f, 17.3017f, 11.4818f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 7.6661f, 1.8462f, 17.3017f, 11.4818f));
        canvasBeginRecording.drawPath(path2, paint);
        Path path3 = new Path();
        path3.addOval(-1.6057f, 3.0014f, 8.9303f, 13.5374f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, -1.6057f, 3.0014f, 8.9303f, 13.5374f));
        canvasBeginRecording.drawPath(path3, paint);
        Path path4 = new Path();
        path4.addOval(4.7395f, 5.1724f, 16.9679f, 17.4008f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 4.7395f, 5.1724f, 16.9679f, 17.4008f));
        canvasBeginRecording.drawPath(path4, paint);
        canvasBeginRecording.restore();
        picture.endRecording();
        return picture;
    }

    private static Picture f3() {
        Picture picture = new Picture();
        Canvas canvasBeginRecording = picture.beginRecording(18, 18);
        Paint paint = new Paint(1);
        canvasBeginRecording.save();
        Path path = new Path();
        path.addRect(0.0f, 0.0f, 18.0f, 18.0f, Path.Direction.CW);
        canvasBeginRecording.clipPath(path);
        Path path2 = new Path();
        path2.addOval(-0.7139f, 2.365f, 9.3261f, 12.405f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, -0.7139f, 2.365f, 9.3261f, 12.405f));
        canvasBeginRecording.drawPath(path2, paint);
        Path path3 = new Path();
        path3.addOval(8.6739f, 2.365f, 18.7139f, 12.405f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 8.6739f, 2.365f, 18.7139f, 12.405f));
        canvasBeginRecording.drawPath(path3, paint);
        Path path4 = new Path();
        path4.addOval(2.84f, 5.29f, 15.16f, 17.61f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 2.84f, 5.29f, 15.16f, 17.61f));
        canvasBeginRecording.drawPath(path4, paint);
        canvasBeginRecording.restore();
        picture.endRecording();
        return picture;
    }

    private static Picture f4() {
        Picture picture = new Picture();
        Canvas canvasBeginRecording = picture.beginRecording(18, 18);
        Paint paint = new Paint(1);
        canvasBeginRecording.save();
        Path path = new Path();
        path.addRect(0.0f, 0.0f, 18.0f, 18.0f, Path.Direction.CW);
        canvasBeginRecording.clipPath(path);
        Path path2 = new Path();
        path2.addOval(0.6983f, 1.8462f, 10.3339f, 11.4818f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 0.6983f, 1.8462f, 10.3339f, 11.4818f));
        canvasBeginRecording.drawPath(path2, paint);
        Path path3 = new Path();
        path3.addOval(9.0697f, 3.0014f, 19.6057f, 13.5374f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 9.0697f, 3.0014f, 19.6057f, 13.5374f));
        canvasBeginRecording.drawPath(path3, paint);
        Path path4 = new Path();
        path4.addOval(1.0321f, 5.1724f, 13.2605f, 17.4008f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 1.0321f, 5.1724f, 13.2605f, 17.4008f));
        canvasBeginRecording.drawPath(path4, paint);
        canvasBeginRecording.restore();
        picture.endRecording();
        return picture;
    }

    private static Picture f5() {
        Picture picture = new Picture();
        Canvas canvasBeginRecording = picture.beginRecording(18, 18);
        Paint paint = new Paint(1);
        canvasBeginRecording.save();
        Path path = new Path();
        path.addRect(0.0f, 0.0f, 18.0f, 18.0f, Path.Direction.CW);
        canvasBeginRecording.clipPath(path);
        Path path2 = new Path();
        path2.addOval(2.4605f, 1.5076f, 11.8321f, 10.8792f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 2.4605f, 1.5076f, 11.8321f, 10.8792f));
        canvasBeginRecording.drawPath(path2, paint);
        Path path3 = new Path();
        path3.addOval(8.8057f, 3.6786f, 19.8697f, 14.7426f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 8.8057f, 3.6786f, 19.8697f, 14.7426f));
        canvasBeginRecording.drawPath(path3, paint);
        Path path4 = new Path();
        path4.addOval(-0.4661f, 4.8338f, 11.4983f, 16.7982f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, -0.4661f, 4.8338f, 11.4983f, 16.7982f));
        canvasBeginRecording.drawPath(path4, paint);
        canvasBeginRecording.restore();
        picture.endRecording();
        return picture;
    }

    private static Picture f6() {
        Picture picture = new Picture();
        Canvas canvasBeginRecording = picture.beginRecording(18, 18);
        Paint paint = new Paint(1);
        canvasBeginRecording.save();
        Path path = new Path();
        path.addRect(0.0f, 0.0f, 18.0f, 18.0f, Path.Direction.CW);
        canvasBeginRecording.clipPath(path);
        Path path2 = new Path();
        path2.addOval(4.36f, 1.39f, 13.64f, 10.67f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 4.36f, 1.39f, 13.64f, 10.67f));
        canvasBeginRecording.drawPath(path2, paint);
        Path path3 = new Path();
        path3.addOval(7.9139f, 4.315f, 19.4739f, 15.875f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 7.9139f, 4.315f, 19.4739f, 15.875f));
        canvasBeginRecording.drawPath(path3, paint);
        Path path4 = new Path();
        path4.addOval(-1.4739f, 4.315f, 10.0861f, 15.875f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, -1.4739f, 4.315f, 10.0861f, 15.875f));
        canvasBeginRecording.drawPath(path4, paint);
        canvasBeginRecording.restore();
        picture.endRecording();
        return picture;
    }

    private static Picture f7() {
        Picture picture = new Picture();
        Canvas canvasBeginRecording = picture.beginRecording(18, 18);
        Paint paint = new Paint(1);
        canvasBeginRecording.save();
        Path path = new Path();
        path.addRect(0.0f, 0.0f, 18.0f, 18.0f, Path.Direction.CW);
        canvasBeginRecording.clipPath(path);
        Path path2 = new Path();
        path2.addOval(6.1679f, 1.5076f, 15.5395f, 10.8792f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 6.1679f, 1.5076f, 15.5395f, 10.8792f));
        canvasBeginRecording.drawPath(path2, paint);
        Path path3 = new Path();
        path3.addOval(-1.8697f, 3.6786f, 9.1943f, 14.7426f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, -1.8697f, 3.6786f, 9.1943f, 14.7426f));
        canvasBeginRecording.drawPath(path3, paint);
        Path path4 = new Path();
        path4.addOval(6.5017f, 4.8338f, 18.4661f, 16.7982f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 6.5017f, 4.8338f, 18.4661f, 16.7982f));
        canvasBeginRecording.drawPath(path4, paint);
        canvasBeginRecording.restore();
        picture.endRecording();
        return picture;
    }

    private static Picture f8() {
        Picture picture = new Picture();
        Canvas canvasBeginRecording = picture.beginRecording(18, 18);
        Paint paint = new Paint(1);
        canvasBeginRecording.save();
        Path path = new Path();
        path.addRect(0.0f, 0.0f, 18.0f, 18.0f, Path.Direction.CW);
        canvasBeginRecording.clipPath(path);
        Path path2 = new Path();
        path2.addOval(7.6661f, 1.8462f, 17.3017f, 11.4818f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 7.6661f, 1.8462f, 17.3017f, 11.4818f));
        canvasBeginRecording.drawPath(path2, paint);
        Path path3 = new Path();
        path3.addOval(-1.6057f, 3.0014f, 8.9303f, 13.5374f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, -1.6057f, 3.0014f, 8.9303f, 13.5374f));
        canvasBeginRecording.drawPath(path3, paint);
        Path path4 = new Path();
        path4.addOval(4.7395f, 5.1724f, 16.9679f, 17.4008f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 4.7395f, 5.1724f, 16.9679f, 17.4008f));
        canvasBeginRecording.drawPath(path4, paint);
        canvasBeginRecording.restore();
        picture.endRecording();
        return picture;
    }

    private static Picture f9() {
        Picture picture = new Picture();
        Canvas canvasBeginRecording = picture.beginRecording(18, 18);
        Paint paint = new Paint(1);
        canvasBeginRecording.save();
        Path path = new Path();
        path.addRect(0.0f, 0.0f, 18.0f, 18.0f, Path.Direction.CW);
        canvasBeginRecording.clipPath(path);
        Path path2 = new Path();
        path2.addOval(8.6739f, 2.365f, 18.7139f, 12.405f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 8.6739f, 2.365f, 18.7139f, 12.405f));
        canvasBeginRecording.drawPath(path2, paint);
        Path path3 = new Path();
        path3.addOval(-0.7139f, 2.365f, 9.3261f, 12.405f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, -0.7139f, 2.365f, 9.3261f, 12.405f));
        canvasBeginRecording.drawPath(path3, paint);
        Path path4 = new Path();
        path4.addOval(2.84f, 5.29f, 15.16f, 17.61f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 2.84f, 5.29f, 15.16f, 17.61f));
        canvasBeginRecording.drawPath(path4, paint);
        canvasBeginRecording.restore();
        picture.endRecording();
        return picture;
    }

    private static Picture f10() {
        Picture picture = new Picture();
        Canvas canvasBeginRecording = picture.beginRecording(18, 18);
        Paint paint = new Paint(1);
        canvasBeginRecording.save();
        Path path = new Path();
        path.addRect(0.0f, 0.0f, 18.0f, 18.0f, Path.Direction.CW);
        canvasBeginRecording.clipPath(path);
        Path path2 = new Path();
        path2.addOval(0.6983f, 1.8462f, 10.3339f, 11.4818f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 0.6983f, 1.8462f, 10.3339f, 11.4818f));
        canvasBeginRecording.drawPath(path2, paint);
        Path path3 = new Path();
        path3.addOval(9.0697f, 3.0014f, 19.6057f, 13.5374f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 9.0697f, 3.0014f, 19.6057f, 13.5374f));
        canvasBeginRecording.drawPath(path3, paint);
        Path path4 = new Path();
        path4.addOval(1.0321f, 5.1724f, 13.2605f, 17.4008f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 1.0321f, 5.1724f, 13.2605f, 17.4008f));
        canvasBeginRecording.drawPath(path4, paint);
        canvasBeginRecording.restore();
        picture.endRecording();
        return picture;
    }

    private static Picture f11() {
        Picture picture = new Picture();
        Canvas canvasBeginRecording = picture.beginRecording(18, 18);
        Paint paint = new Paint(1);
        canvasBeginRecording.save();
        Path path = new Path();
        path.addRect(0.0f, 0.0f, 18.0f, 18.0f, Path.Direction.CW);
        canvasBeginRecording.clipPath(path);
        Path path2 = new Path();
        path2.addOval(2.4605f, 1.5076f, 11.8321f, 10.8792f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 2.4605f, 1.5076f, 11.8321f, 10.8792f));
        canvasBeginRecording.drawPath(path2, paint);
        Path path3 = new Path();
        path3.addOval(8.8057f, 3.6786f, 19.8697f, 14.7426f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, 8.8057f, 3.6786f, 19.8697f, 14.7426f));
        canvasBeginRecording.drawPath(path3, paint);
        Path path4 = new Path();
        path4.addOval(-0.4661f, 4.8338f, 11.4983f, 16.7982f, Path.Direction.CW);
        paint.setShader(null);
        paint.setColor(-16777216);
        paint.setAlpha(255);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(SisVectorPaint.gradient(true, 0.0f, 0.0f, 1.0f, 0.0f, new int[]{-1, -2817, -84487426, -639847699, 1857655744, 9791394}, new float[]{0.0f, 0.19f, 0.37f, 0.53f, 0.76f, 1.0f}, -0.4661f, 4.8338f, 11.4983f, 16.7982f));
        canvasBeginRecording.drawPath(path4, paint);
        canvasBeginRecording.restore();
        picture.endRecording();
        return picture;
    }
}
