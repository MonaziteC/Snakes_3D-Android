package io.monazite.snakes;

/* loaded from: classes.dex */
final class OriginalRespawnTimeline {
    boolean hideFrameMarker;
    boolean initializeLevelClock;
    final int livesAfterDebit;
    int paletteMode;
    boolean resetSnake;
    boolean startLevelClock;
    int yawOffset;
    int state = 10;
    int phase = 0;
    int tickInPhase = 0;

    OriginalRespawnTimeline(int i, int i2) {
        if (i < 0) {
            throw new IllegalArgumentException();
        }
        this.livesAfterDebit = i;
        this.yawOffset = i2 & 4095;
    }

    void dispatch() {
        this.hideFrameMarker = false;
        this.startLevelClock = false;
        this.initializeLevelClock = false;
        this.resetSnake = false;
        if (this.state == 10) {
            if (this.tickInPhase == 0) {
                if (this.phase == 0) {
                    this.paletteMode = 1;
                } else if (this.phase == 1) {
                    this.paletteMode = 2;
                } else if (this.phase == 5) {
                    this.paletteMode = 3;
                }
            }
            this.yawOffset = (this.yawOffset + 17) & 4095;
            int i = this.tickInPhase + 1;
            this.tickInPhase = i;
            if (i == 16) {
                this.tickInPhase = 0;
                int i2 = this.phase + 1;
                this.phase = i2;
                if (i2 == 6) {
                    this.state = this.livesAfterDebit == 0 ? 7 : 3;
                    this.phase = 0;
                    return;
                }
                return;
            }
            return;
        }
        if (this.state == 3) {
            int i3 = this.tickInPhase + 1;
            this.tickInPhase = i3;
            if (i3 == 4) {
                this.state = 5;
                this.tickInPhase = 0;
                return;
            }
            return;
        }
        if (this.state == 5) {
            if (this.phase == 0) {
                this.initializeLevelClock = true;
                this.resetSnake = true;
                this.yawOffset = 1536;
                this.phase = 1;
                return;
            }
            if (this.phase == 1) {
                this.yawOffset = (this.yawOffset + 20) & 4095;
                int i4 = this.tickInPhase + 1;
                this.tickInPhase = i4;
                if (i4 == 80) {
                    this.hideFrameMarker = true;
                }
                if (this.tickInPhase == 100) {
                    this.phase = 2;
                    this.tickInPhase = 0;
                    return;
                }
                return;
            }
            this.yawOffset = (this.yawOffset + 17) & 4095;
            int i5 = this.tickInPhase + 1;
            this.tickInPhase = i5;
            if (i5 == 33) {
                this.state = 2;
                this.yawOffset = 0;
                this.tickInPhase = 0;
                this.phase = 0;
                this.startLevelClock = true;
            }
        }
    }
}
