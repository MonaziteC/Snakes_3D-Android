package io.monazite.snakes;

import io.monazite.snakes.OriginalView;

/* loaded from: classes.dex */
public final class OriginalCamera {

    public static final class State {
        public int dispatch;
        public int e254;
        public int e258;
        public int g100;
        public int g18c;
        public int g29c;
        public int g94;
        public int ga4;
        public int gdc;
        public int gf0;
        public int mode;
        public final OriginalView.Fields view = new OriginalView.Fields();
        public int[] projection88 = new int[16];
    }

    private OriginalCamera() {
    }

    public static int selectMode(int i, boolean z, int i2) {
        if (!z) {
            return i;
        }
        if (i2 == 0 || i2 == 6 || i2 == 7 || i2 == 10) {
            return i2;
        }
        return 7;
    }

    public static int scale(int i, int i2, int i3, boolean z) {
        int i4 = 115;
        if (i2 == 240 && i3 == 320) {
            if (!z) {
                i4 = 100;
            }
        } else if (i2 == 320 && i3 == 240) {
            if (!z) {
                i4 = 85;
            }
        } else if (i2 == 208 && i3 == 176) {
            i4 = z ? 105 : 95;
        } else {
            i4 = 0;
        }
        return i4 == 0 ? i : (int) ((Integer.toUnsignedLong(i * i4) * 1374389535) >>> 37);
    }

    public static int stepAngle(int i, int i2) {
        return i + ((int) ((OriginalView.angleDelta(i, i2) * 1433) >> 12));
    }

    public static void front(State state, boolean z, int i, boolean z2, int i2, int i3, int[] iArr, int[] iArr2) {
        if (iArr.length != 3 || iArr2.length != 3) {
            throw new IllegalArgumentException();
        }
        OriginalView.Fields fields = state.view;
        state.mode = selectMode(state.mode, z, i);
        if (state.mode == 0 && z2) {
            state.g29c = 1;
            state.dispatch = 1;
            fields.f17c = iArr2[0] - 1024;
            fields.f180 = iArr2[1];
            fields.f184 = iArr2[2];
            state.e258 = 40000;
            fields.f178 = scale(29, i2, i3, false) << 12;
            state.e254 = scale(4096, i2, i3, false) << 12;
            state.g18c = state.e254;
            reciprocal(state);
            state.gf0 = 0;
            state.gdc = -4096;
            projection(state, i2);
            state.ga4 = (((i3 >> 1) + (i3 >> 3)) + (i3 >> 4)) << 12;
            state.projection88[7] = state.ga4;
            return;
        }
        if (state.mode == 10 && z2) {
            state.e254 = 12032;
            state.g18c = state.e254;
            reciprocal(state);
            fields.f178 = 12084;
            state.e258 = 180224;
            projection(state, i2);
            state.ga4 = 611456;
            state.projection88[7] = state.ga4;
            fields.f190 = 0;
            fields.f1a8 = 0;
            fields.f1a4 = 0;
            fields.f1a0 = 0;
            fields.f1b0 = 0;
            state.dispatch = 2;
            return;
        }
        if (state.mode == 6 || state.mode == 7) {
            boolean z3 = state.mode == 6;
            if (z2) {
                fields.f178 = scale(z3 ? 28953 : 17000, i2, i3, false);
                state.g18c = scale(z3 ? 8320 : 12160, i2, i3, false);
                reciprocal(state);
                state.gf0 = 0;
                state.gdc = -4096;
                state.e258 = scale(z3 ? 180402 : 169522, i2, i3, true);
                projection(state, i2);
                state.ga4 = z3 ? ((i3 >> 1) + 20) << 12 : 558976;
                state.projection88[7] = state.ga4;
                fields.f1b0 = z3 ? -696 : -600;
                fields.f1a0 = 0;
                fields.f1a4 = z3 ? 512 : 640;
                fields.f1a8 = z3 ? -13696 : -2048;
                fields.f190 = 0;
                state.dispatch = 0;
            }
            fields.f168 = -iArr[0];
            fields.f16c = -iArr[1];
            fields.f170 = -iArr[2];
            if (z3 || z2) {
                fields.f17c = stepAngle(fields.f17c, iArr2[0]);
                fields.f180 = stepAngle(fields.f180, iArr2[1]);
                fields.f184 = stepAngle(fields.f184, iArr2[2]);
            }
        }
    }

    private static void reciprocal(State state) {
        state.g100 = (int) (((1073741824 / state.g18c) * 4096) >> 18);
    }

    private static void projection(State state, int i) {
        state.projection88 = OriginalView.identity();
        int[] iArr = state.projection88;
        int[] iArr2 = state.projection88;
        int[] iArr3 = state.projection88;
        int i2 = state.e258;
        iArr3[10] = i2;
        iArr2[5] = i2;
        iArr[0] = i2;
        state.g94 = (i >> 1) << 12;
        state.projection88[3] = state.g94;
    }

    public static int levelCameraByte(byte[] bArr) {
        if (bArr.length < 5) {
            throw new IllegalArgumentException("short DAT");
        }
        int i = (((bArr[3] & 255) | ((bArr[4] & 255) << 8)) * 3) + 5 + 47;
        int i2 = i + 1;
        if (i2 >= bArr.length) {
            throw new IllegalArgumentException("short header");
        }
        return ((bArr[i2] & 1) << 7) | ((bArr[i] & 255) >>> 1);
    }
}
