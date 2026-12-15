package io.monazite.snakes;

import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLDisplay;

/* loaded from: classes.dex */
final class OriginalSnakeRibConfig {
    private OriginalSnakeRibConfig() {
    }

    static EGLConfig choose(EGL10 egl10, EGLDisplay eGLDisplay) {
        int[] iArr = {8, 0};
        for (int i = 0; i < 2; i++) {
            int[] iArr2 = {12324, 8, 12323, 8, 12322, 8, 12321, 8, 12325, 16, 12326, iArr[i], 12339, 4, 12352, 4, 12344};
            int[] iArr3 = new int[1];
            int[] iArr4 = new int[1];
            if (egl10.eglChooseConfig(eGLDisplay, iArr2, null, 0, iArr3) && iArr3[0] != 0) {
                int i2 = iArr3[0];
                EGLConfig[] eGLConfigArr = new EGLConfig[i2];
                if (egl10.eglChooseConfig(eGLDisplay, iArr2, eGLConfigArr, i2, iArr3)) {
                    for (int i3 = 0; i3 < iArr3[0]; i3++) {
                        EGLConfig eGLConfig = eGLConfigArr[i3];
                        if (exact(egl10, eGLDisplay, eGLConfig, iArr4, 12324, 8) && exact(egl10, eGLDisplay, eGLConfig, iArr4, 12323, 8) && exact(egl10, eGLDisplay, eGLConfig, iArr4, 12322, 8) && exact(egl10, eGLDisplay, eGLConfig, iArr4, 12321, 8)) {
                            return eGLConfig;
                        }
                    }
                } else {
                    continue;
                }
            }
        }
        throw new IllegalArgumentException("No RGBA8 depth GLES2 config");
    }

    private static boolean exact(EGL10 egl10, EGLDisplay eGLDisplay, EGLConfig eGLConfig, int[] iArr, int i, int i2) {
        return egl10.eglGetConfigAttrib(eGLDisplay, eGLConfig, i, iArr) && iArr[0] == i2;
    }
}
