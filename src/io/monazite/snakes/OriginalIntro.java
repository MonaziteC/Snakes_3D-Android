package io.monazite.snakes;

/* loaded from: classes.dex */
public final class OriginalIntro {
    private int phase = 1;
    private int counter = 0;
    private int offset = 1536;
    private int total = 0;
    private int framebufferWrite = -1;
    private int lastCameraOffset = 0;

    public int lastCameraOffset() {
        return this.lastCameraOffset;
    }

    public int phase() {
        return this.phase;
    }

    public int counter() {
        return this.counter;
    }

    public int offset() {
        return this.offset;
    }

    public int totalUpdates() {
        return this.total;
    }

    public boolean active() {
        return this.phase != 0;
    }

    public boolean levelFlag() {
        return active();
    }

    public int framebufferModeWrite() {
        return this.framebufferWrite;
    }

    public boolean clearEngineC09c() {
        return this.total == 80;
    }

    public void advanceOneUpdate() {
        this.framebufferWrite = -1;
        if (active()) {
            this.total++;
            this.offset = (this.offset + (this.phase == 1 ? 20 : 17)) & 4095;
            this.lastCameraOffset = this.offset;
            this.counter++;
            if (this.phase != 1 || this.counter < 100) {
                if (this.phase != 2 || this.counter != 33) {
                    return;
                }
                this.phase = 0;
                this.counter = 0;
                this.offset = 0;
                this.framebufferWrite = 1;
                return;
            }
            this.phase = 2;
            this.counter = 0;
            this.framebufferWrite = 2;
        }
    }

    static int quarter(int i, int[] iArr) {
        int i2 = 128;
        for (int i3 = 128; i3 != 0; i3 >>= 1) {
            int i4 = i2 * 4;
            if (i4 == i) {
                return iArr[i2];
            }
            i2 += i4 < i ? i3 : -i3;
        }
        int i5 = i2 * 4;
        int i6 = i5 < i ? 1 : -1;
        int i7 = (i2 + i6) & 255;
        return iArr[i2] + ((((iArr[i7] - iArr[i2]) * (i - i5)) * i6) / ((i7 - i2) * 4));
    }

    static int trig(int i, boolean z) {
        int i2 = i & 4095;
        int i3 = i2 >> 10;
        int i4 = 1;
        if (i3 != 0) {
            if (i3 == 1) {
                i2 = 2048 - i2;
            } else {
                i2 = i3 == 2 ? i2 - 2048 : 4096 - i2;
            }
        }
        if (!z ? i3 >= 2 : !(i3 != 1 && i3 != 2)) {
            i4 = -1;
        }
        return i4 * quarter(i2, z ? IntroTrigTable.COS : IntroTrigTable.SIN);
    }

    public int[] rotationYQ12(int i) {
        int i2 = (i + this.offset) & 4095;
        int iTrig = trig(i2, false);
        int iTrig2 = trig(i2, true);
        return new int[]{iTrig2, 0, iTrig, 0, 0, 4096, 0, 0, -iTrig, 0, iTrig2, 0, 0, 0, 0, 4096};
    }
}
