package io.monazite.snakes;

import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.RadialGradient;
import android.graphics.Shader;

/* loaded from: classes.dex */
final class SisVectorPaint {
    SisVectorPaint() {
    }

    static Shader gradient(boolean z, float f, float f2, float f3, float f4, int[] iArr, float[] fArr, float f5, float f6, float f7, float f8) {
        Shader radialGradient = z ? new RadialGradient(0.5f, 0.5f, 0.5f, iArr, fArr, Shader.TileMode.CLAMP) : new LinearGradient(f, f2, f3, f4, iArr, fArr, Shader.TileMode.CLAMP);
        Matrix matrix = new Matrix();
        matrix.setScale(f7 - f5, f8 - f6);
        matrix.postTranslate(f5, f6);
        radialGradient.setLocalMatrix(matrix);
        return radialGradient;
    }
}
