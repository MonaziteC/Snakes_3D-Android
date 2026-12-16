package io.monazite.snakes;

import io.monazite.snakes.OriginalWhiteOccupancy;
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes.dex */
final class OriginalPickupRetirement {
    static final int FRAMES = 10;
    static final int MAX_UPDATES = 17;
    static final int NOKIA = 1073741824;
    static final int WORD = 536870912;
    final ArrayList<Burst> active = new ArrayList<>();
    private long worldTicket;
    private long settlementGeneration=Long.MAX_VALUE;

    OriginalPickupRetirement() {
    }

    static final class Burst {
        final int cell;
        int frame;
        final int pitch;
        final long plateGeneration;
        final int rgb444;
        final int type;
        int updates;
        final int yaw;
        int presented = -1;
        long drawTicket = Long.MIN_VALUE;

        Burst(int i, int i2, int i3, int i4, long j, int i5) {
            this.cell = i;
            this.type = i2;
            this.plateGeneration = j;
            this.yaw = i3 & 4095;
            this.pitch = (i2 == OriginalPickupRetirement.WORD || i2 == OriginalPickupRetirement.NOKIA) ? i4 == 0 ? 1024 : 3072 : this.yaw;
            this.rgb444 = i5;
        }
    }

    void addPlate(OriginalWhiteOccupancy.Item item, int i) {
        if (item == null || !item.plate()) {
            return;
        }
        Iterator<Burst> it = this.active.iterator();
        while (it.hasNext()) {
            if (it.next().plateGeneration == item.generation) {
                return;
            }
        }
        this.active.add(new Burst(item.cell, item.type, item.angleQ12, i, item.generation, item.rgb444));
    }

    void addSettlementGreen(int cell, int yaw) {
        // 0x11000 -> original 10-frame pickup_explosion BIX, color 0x0f0.
        // Use the draw ticket to avoid advancing on repeated GPU submissions.
        this.active.add(new Burst(cell,0x11000,yaw,0,settlementGeneration--,0x0f0));
    }

    void addLetter(int i, int i2, int i3, int i4) {
        if (i2 < 24 || i2 > 34) {
            return;
        }
        boolean z = i2 <= 29;
        this.active.add(new Burst(i, z ? WORD : NOKIA, i3, i4, -1L, z ? 2296 : 3215));
    }

    int visibleFrame(Burst burst, boolean z) {
        if (burst.plateGeneration < 0) {
            return burst.frame;
        }
        if (!z || burst.drawTicket == this.worldTicket) {
            return burst.presented;
        }
        if (burst.frame < FRAMES) {
            return burst.frame;
        }
        return -1;
    }

    void worldUpdate() {
        this.worldTicket++;
        for (int size = this.active.size() - 1; size >= 0; size--) {
            Burst burst = this.active.get(size);
            int i = burst.updates + 1;
            burst.updates = i;
            if (i >= MAX_UPDATES || this.active.get(size).frame >= FRAMES) {
                this.active.remove(size);
            }
        }
    }

    void submitted(Burst burst) {
        if (burst.plateGeneration < 0) {
            int i = burst.frame + 1;
            burst.frame = i;
            if (i == FRAMES) {
                this.active.remove(burst);
                return;
            }
            return;
        }
        if (burst.drawTicket != this.worldTicket && burst.frame < FRAMES) {
            burst.drawTicket = this.worldTicket;
            int i2 = burst.frame;
            burst.frame = i2 + 1;
            burst.presented = i2;
        }
    }

    void reset() {
        this.active.clear();
        this.settlementGeneration=Long.MAX_VALUE;
    }

    static boolean letterTriangleVisible(float[] fArr, float[] fArr2) {
        double dClip = clip(fArr, fArr2, 0, 3);
        double dClip2 = clip(fArr, fArr2, 3, 3);
        double dClip3 = clip(fArr, fArr2, 6, 3);
        if (dClip <= 0.0d || dClip2 <= 0.0d || dClip3 <= 0.0d) {
            return true;
        }
        double dClip4 = clip(fArr, fArr2, 0, 0) / dClip;
        double dClip5 = clip(fArr, fArr2, 0, 1) / dClip;
        return (((clip(fArr, fArr2, 3, 0) / dClip2) - dClip4) * ((clip(fArr, fArr2, 6, 1) / dClip3) - dClip5)) - (((clip(fArr, fArr2, 3, 1) / dClip2) - dClip5) * ((clip(fArr, fArr2, 6, 0) / dClip3) - dClip4)) > 0.0d;
    }

    private static double clip(float[] fArr, float[] fArr2, int i, int i2) {
        return (fArr[i2] * fArr2[i]) + (fArr[i2 + 4] * fArr2[i + 1]) + (fArr[i2 + 8] * fArr2[i + 2]) + fArr[i2 + 12];
    }

    static void rotate(float f, float f2, float f3, Burst burst, float[] fArr) {
        float fTrig = OriginalIntro.trig(burst.yaw, true) / 4096.0f;
        float fTrig2 = OriginalIntro.trig(burst.yaw, false) / 4096.0f;
        float fTrig3 = OriginalIntro.trig(burst.pitch, true) / 4096.0f;
        float fTrig4 = OriginalIntro.trig(burst.pitch, false) / 4096.0f;
        float f4 = (fTrig * f) - (fTrig2 * f2);
        float f5 = (f * fTrig2) + (f2 * fTrig);
        float f6 = (fTrig3 * f5) - (fTrig4 * f3);
        float f7 = (fTrig4 * f5) + (fTrig3 * f3);
        fArr[0] = (fTrig * f4) + (fTrig2 * f7);
        fArr[1] = f6;
        fArr[2] = ((-fTrig2) * f4) + (fTrig * f7);
    }
}
