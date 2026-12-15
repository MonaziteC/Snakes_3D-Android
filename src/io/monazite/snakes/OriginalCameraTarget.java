package io.monazite.snakes;

import io.monazite.snakes.OriginalCamera;
import io.monazite.snakes.OriginalCameraSpecial;
import io.monazite.snakes.OriginalView;
import java.util.Arrays;

/* loaded from: classes.dex */
public final class OriginalCameraTarget {
    private OriginalCameraTarget() {
    }

    static int mul(int i, int i2) {
        return (int) ((i * i2) >> 12);
    }

    static int wrapOnce(int i, int i2, int i3) {
        if (i < (-i3)) {
            i += i2;
        }
        return i > i3 ? i - i2 : i;
    }

    public static final class Terrain {
        public int bend;
        public int centerX;
        public int centerZ;
        public int[] columns;
        public boolean deforming;
        public int header;
        public int height;
        public int mode;
        public int originX;
        public int originZ;
        public int width;

        public int zTranslation(int i) {
            int iMul = this.height << 12;
            if (this.header == 3) {
                iMul = OriginalCameraTarget.mul(iMul, 3547);
            }
            if (this.mode == 2 || this.mode == 8) {
                return OriginalCameraTarget.wrapOnce(i - (this.originZ + 2048), iMul, iMul >> 1) << 1;
            }
            return (this.mode != 9 || this.originZ == (this.centerZ << 12)) ? (i - (this.centerZ << 12)) << 1 : OriginalCameraTarget.wrapOnce(i - this.originZ, iMul, iMul >> 1) << 1;
        }

        public int[] localMatrix(int i) {
            int i2 = i >> 12;
            if (this.mode != 2 && this.mode != 1 && this.mode != 9 && i == (i2 << 12)) {
                return column(i2);
            }
            if (this.mode == 4 || this.mode == 6 || this.mode == 7 || this.mode == 8) {
                int[] iArrColumn = column(i2);
                int[] iArrColumn2 = column(i2 + 1);
                int i3 = i - (i2 << 12);
                for (int i4 = 0; i4 < 16; i4++) {
                    iArrColumn[i4] = iArrColumn[i4] + OriginalCameraTarget.mul(iArrColumn2[i4] - iArrColumn[i4], i3);
                }
                return iArrColumn;
            }
            int iWrapOnce = i - (this.centerX << 12);
            if (this.mode == 2 || (this.mode == 9 && this.originX != (this.centerX << 12))) {
                iWrapOnce = OriginalCameraTarget.wrapOnce(i - this.originX, this.width << 12, (this.width / 2) << 12);
            }
            return OriginalView.translation(iWrapOnce << 1, 0, 0);
        }

        void sampleColumn(int i, int[] iArr) {
            int iMax = Math.max(-1, Math.min(this.width, i >> 12));
            int iMax2 = Math.max(0, Math.min(4096, i - (iMax << 12)));
            int i2 = (iMax + 1) * 16;
            int i3 = i2 + 16;
            for (int i4 = 0; i4 < 16; i4++) {
                int i5 = i2 + i4;
                iArr[i4] = this.columns[i5] + OriginalCameraTarget.mul(this.columns[i3 + i4] - this.columns[i5], iMax2);
            }
        }

        private int[] column(int i) {
            int i2;
            int i3 = (i + 1) * 16;
            if (this.columns == null || i3 < 0 || (i2 = i3 + 16) > this.columns.length) {
                throw new IllegalArgumentException("missing original column matrix " + i);
            }
            return Arrays.copyOfRange(this.columns, i3, i2);
        }

        public int tilt(int i) {
            int i2 = i - (this.centerX << 12);
            if (this.mode == 7) {
                return OriginalCameraTarget.mul(-((-1024) / this.width), i2);
            }
            if (this.mode == 4) {
                return OriginalCameraTarget.mul(-((this.deforming ? this.bend : 4096) / this.width), i2);
            }
            if (this.mode == 6) {
                return OriginalCameraTarget.mul(159, OriginalIntro.trig(i2 >> 3, true));
            }
            return 0;
        }
    }

    public static final class Body {
        public int weight;
        public int yawOffset;
        public final int[] position = new int[3];
        public final int[] positionDelta = new int[3];
        public final int[] angles = new int[3];
        public final int[] angleDelta = new int[3];

        public int[] interpolatedPosition() {
            return OriginalCameraTarget.interpolate(this.position, this.positionDelta, this.weight);
        }

        public int[] interpolatedAngles() {
            return OriginalCameraTarget.interpolate(this.angles, this.angleDelta, this.weight);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int[] interpolate(int[] iArr, int[] iArr2, int i) {
        int[] iArr3 = new int[3];
        for (int i2 = 0; i2 < 3; i2++) {
            iArr3[i2] = iArr[i2] + mul(iArr2[i2], i);
        }
        return iArr3;
    }

    public static int[] position(Body body, Terrain terrain) {
        int[] iArrInterpolatedPosition = body.interpolatedPosition();
        int[] iArrInterpolatedAngles = body.interpolatedAngles();
        int[] iArrCompose = OriginalView.compose(OriginalView.rx(-iArrInterpolatedAngles[0]), OriginalView.ry(-(iArrInterpolatedAngles[1] + body.yawOffset)));
        iArrCompose[3] = 0;
        iArrCompose[7] = iArrInterpolatedPosition[1];
        iArrCompose[11] = terrain.zTranslation(iArrInterpolatedPosition[2]);
        int[] iArrCompose2 = OriginalView.compose(iArrCompose, terrain.localMatrix(iArrInterpolatedPosition[0]));
        return new int[]{iArrCompose2[3], iArrCompose2[7], iArrCompose2[11], iArrCompose2[15]};
    }

    public static int[] angles(Body body, Terrain terrain) {
        int[] iArrInterpolatedAngles = body.interpolatedAngles();
        return new int[]{iArrInterpolatedAngles[0], iArrInterpolatedAngles[1] + body.yawOffset, -terrain.tilt(body.interpolatedPosition()[0])};
    }

    public static void reset(OriginalCamera.State state, boolean z, int i) {
        state.mode = OriginalCamera.selectMode(state.mode, z, i);
        OriginalView.Fields fields = state.view;
        fields.f1b8 = 0;
        fields.f1b4 = 0;
        fields.f1b0 = 0;
        fields.f1a8 = 0;
        fields.f1a4 = 0;
        fields.f1a0 = 0;
        fields.f198 = 0;
        fields.f194 = 0;
        fields.f190 = 0;
    }

    public static int cycleMode(int i) {
        switch (i) {
            case 0:
                return 6;
            case 6:
                return 7;
            case 7:
                return 10;
            case 10:
                return 0;
            default:
                return i;
        }
    }

    public static int[] initialize(OriginalCamera.State state) {
        OriginalView.Fields fields = state.view;
        state.g18c = 16793;
        fields.f178 = 16793;
        state.g100 = (int) (((1073741824 / state.g18c) * 4096) >> 18);
        OriginalView.Fields fields2 = state.view;
        fields2.f1b8 = 0;
        fields2.f1b4 = 0;
        fields2.f1b0 = 0;
        fields2.f1a8 = 0;
        fields2.f1a4 = 0;
        fields2.f1a0 = 0;
        fields2.f198 = 0;
        fields2.f194 = 0;
        fields2.f190 = 0;
        int[] iArrIdentity = OriginalView.identity();
        iArrIdentity[5] = -4096;
        iArrIdentity[10] = 0;
        iArrIdentity[14] = state.g100;
        return iArrIdentity;
    }

    public static int[] completeView(OriginalCamera.State state, boolean z, int i, boolean z2, int i2, int i3, Body body, Terrain terrain, int[] iArr) {
        return completeView(state, z, i, z2, i2, i3, body, terrain, iArr, new OriginalCameraSpecial.Inputs());
    }

    public static int[] completeView(OriginalCamera.State state, boolean z, int i, boolean z2, int i2, int i3, Body body, Terrain terrain, int[] iArr, OriginalCameraSpecial.Inputs inputs) {
        if (iArr.length != 16) {
            throw new IllegalArgumentException("C8");
        }
        int[] iArrPosition = position(body, terrain);
        int[] iArrAngles = angles(body, terrain);
        OriginalCamera.front(state, z, i, z2, i2, i3, Arrays.copyOf(iArrPosition, 3), iArrAngles);
        if (z2 && (state.mode == 0 || state.mode == 6 || state.mode == 7)) {
            iArr[5] = -4096;
            iArr[10] = 0;
        }
        if (z2 && (state.mode == 0 || state.mode == 6 || state.mode == 7 || state.mode == 10)) {
            iArr[14] = state.g100;
        }
        OriginalView.Fields fields = state.view;
        OriginalCameraSpecial.apply(state.dispatch, fields, iArrPosition, iArrAngles, terrain, inputs);
        return OriginalView.final48(fields, iArr);
    }
}
