package io.monazite.snakes;

import io.monazite.snakes.OriginalCameraTarget;
import io.monazite.snakes.OriginalView;

/* loaded from: classes.dex */
public final class OriginalCameraSpecial {

    public static final class Inputs {
        public int[] levelTarget;
        public int[] objectPosition;
        public int objectType;
        public int[] tailAngles;
        public int[] tailPosition;
    }

    public static final class LevelRecord {
        public boolean active;
        public boolean flag52;
        public boolean flag53;
        public int type;
        public int[] position = new int[4];
        public int[] alternate = new int[4];
    }

    private OriginalCameraSpecial() {
    }

    static int mul(int i, int i2) {
        return (int) ((i * i2) >> 12);
    }

    static int[] transform(int[] iArr, int[] iArr2) {
        int[] iArr3 = new int[4];
        for (int i = 0; i < 4; i++) {
            long j = 0;
            for (int i2 = 0; i2 < 4; i2++) {
                j += iArr[(i * 4) + i2] * iArr2[i2];
            }
            iArr3[i] = (int) (j >> 12);
        }
        return iArr3;
    }

    public static int[] objectWorld(int[] iArr, OriginalCameraTarget.Terrain terrain) {
        if (iArr == null || iArr.length < 3) {
            throw new IllegalArgumentException("object position");
        }
        int[] iArrLocalMatrix = terrain.localMatrix(iArr[0]);
        iArrLocalMatrix[11] = terrain.zTranslation(iArr[2]);
        return transform(iArrLocalMatrix, new int[]{0, 0, 0, 4096});
    }

    public static int objectYaw(int i) {
        switch (i) {
            case 2:
                return 2048;
            case 4:
            case 129:
                return 1024;
            case 8:
            case 130:
                return -1024;
            case 131:
                return 341;
            case 132:
                return -341;
            case 133:
                return 1706;
            case 134:
                return -1706;
            default:
                return 0;
        }
    }

    public static int[] levelTarget(LevelRecord[] levelRecordArr, int i, boolean z) {
        if (levelRecordArr.length != 512 || i < 0) {
            throw new IllegalArgumentException("level records");
        }
        int i2 = 0;
        for (int i3 = 0; i3 < 2; i3++) {
            for (LevelRecord levelRecord : levelRecordArr) {
                if (levelRecord != null && levelRecord.active && !levelRecord.flag52 && !levelRecord.flag53 && (i3 != 0 || levelRecord.type == 77824)) {
                    int i4 = i2 + 1;
                    if (i2 == i) {
                        return (int[]) (z ? levelRecord.alternate : levelRecord.position).clone();
                    }
                    i2 = i4;
                }
            }
        }
        return new int[]{0, 0, 0, 4096};
    }

    public static int tailRing(int i, int i2) {
        return ((i - i2) + 1) & 63;
    }

    public static int[] tailWorld(int[] iArr, int[] iArr2, OriginalCameraTarget.Terrain terrain) {
        if (iArr == null || iArr.length < 3 || iArr2 == null || iArr2.length < 2) {
            throw new IllegalArgumentException("tail ring");
        }
        int[] iArrCompose = OriginalView.compose(OriginalView.rx(-iArr2[0]), OriginalView.ry(-iArr2[1]));
        iArrCompose[3] = 0;
        iArrCompose[7] = iArr[1];
        iArrCompose[11] = terrain.zTranslation(iArr[2]);
        return transform(OriginalView.compose(iArrCompose, terrain.localMatrix(iArr[0])), new int[]{0, 0, 0, 4096});
    }

    public static int sqrtQ12(int i) {
        if (i == 0) {
            return 0;
        }
        if (i < 0) {
            throw new IllegalArgumentException("negative squared distance");
        }
        int iNumberOfLeadingZeros = 20 - Integer.numberOfLeadingZeros(i);
        int i2 = iNumberOfLeadingZeros > 0 ? i >> (iNumberOfLeadingZeros >> 1) : i << ((-iNumberOfLeadingZeros) >> 1);
        for (int i3 = 0; i3 < 2; i3++) {
            i2 = (i2 + ((int) ((i * (1073741824 / i2)) >> 18))) >> 1;
        }
        return i2;
    }

    public static int acosRatio(int i, int i2) {
        int i3;
        if (i2 == 0 || (i3 = (int) ((i * (1073741824 / i2)) >> 18)) > 4096) {
            return 0;
        }
        if (i3 < -4096) {
            return 2048;
        }
        int iAbs = Math.abs(i3);
        int[] iArr = IntroTrigTable.COS;
        int i4 = 128;
        for (int i5 = 128; i5 != 0; i5 >>= 1) {
            int i6 = iArr[i4];
            if (i6 == iAbs) {
                return i3 < 0 ? 2048 - (i4 * 4) : i4 * 4;
            }
            i4 += i6 <= iAbs ? -i5 : i5;
        }
        int i7 = iArr[i4] < iAbs ? -1 : 1;
        int i8 = (i4 + i7) & 255;
        int i9 = (i4 * 4) + (((((i8 - i4) * 4) * i7) * ((iAbs - iArr[i4]) * i7)) / ((iArr[i8] - iArr[i4]) * i7));
        return i3 < 0 ? 2048 - i9 : i9;
    }

    static int targetYaw(int[] iArr, int[] iArr2) {
        int i = iArr[0] - iArr2[0];
        int i2 = iArr[2] - iArr2[2];
        int iSqrtQ12 = sqrtQ12(mul(i, i) + mul(i2, i2));
        int iAcosRatio = iArr[1] > 0 ? -acosRatio(-i2, iSqrtQ12) : acosRatio(i2, iSqrtQ12);
        return i > 0 ? -iAcosRatio : iAcosRatio;
    }

    static void place(OriginalView.Fields fields, int[] iArr) {
        fields.f168 = -iArr[0];
        fields.f16c = -iArr[1];
        fields.f170 = -iArr[2];
    }

    static void track(OriginalView.Fields fields, int[] iArr, boolean z) {
        fields.f17c = OriginalCamera.stepAngle(fields.f17c, iArr[0] - 327);
        fields.f180 += mul(OriginalView.angleDelta(fields.f180 - (z ? 327 : 0), iArr[1]), 1433);
        fields.f184 = OriginalCamera.stepAngle(fields.f184, iArr[2]);
    }

    public static void apply(int i, OriginalView.Fields fields, int[] iArr, int[] iArr2, OriginalCameraTarget.Terrain terrain, Inputs inputs) {
        switch (i) {
            case 0:
                return;
            case 1:
            case 6:
                place(fields, iArr);
                return;
            case 2:
                place(fields, iArr);
                track(fields, iArr2, false);
                return;
            case 3:
            case 5:
                int[] iArrTailWorld = i == 3 ? inputs.levelTarget : tailWorld(inputs.tailPosition, inputs.tailAngles, terrain);
                if (iArrTailWorld == null || iArrTailWorld.length < 3) {
                    throw new IllegalArgumentException("missing level target");
                }
                fields.f180 = OriginalCamera.stepAngle(fields.f180, targetYaw(iArr, iArrTailWorld));
                fields.f17c = iArr2[0] - 327;
                if (i == 5) {
                    fields.f184 -= 2;
                    if (fields.f178 < 32768) {
                        fields.f178 += 2048;
                    }
                }
                place(fields, iArr);
                return;
            case 4:
                place(fields, iArr);
                track(fields, iArr2, true);
                return;
            case 7:
                place(fields, objectWorld(inputs.objectPosition, terrain));
                track(fields, new int[]{0, objectYaw(inputs.objectType), 0}, false);
                return;
            case 8:
                place(fields, objectWorld(inputs.objectPosition, terrain));
                return;
            default:
                return;
        }
    }
}
