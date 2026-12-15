package io.monazite.snakes;

/** SIS state 14 HUD, separate from the ordinary state 5 opening. */
final class BonusOpeningOverlay {
    static int titleShade(int phase, int tick) {
        if (phase==1 && tick>=16) return Math.min(15, tick-16);
        return phase==2 && tick<16 ? 15-tick : -1;
    }

    static int timeShade(int phase, int tick) {
        if (phase==1 && tick>=32) return Math.min(15, tick-32);
        return phase==2 && tick<16 ? 15-tick : -1;
    }

    static boolean clockVisible(int phase, int tick) {
        return phase==1 && tick>=32 || phase==2;
    }

    static int clockShade(int phase, int tick) {
        return phase==1 ? timeShade(phase,tick) : 15;
    }

    // 2cf20/2cf30: signed fixed-point value, d480: absolute value for the glyphs.
    static int seconds(int phase, int tick, int limit) {
        return phase==1 && tick<64 ? Math.abs(limit*(tick-48)>>5) : limit;
    }

    static int clockFrame(int phase,int tick,int limit) {
        if (phase!=1 || tick>=64) return 0;
        int signedSeconds=limit*(tick-48)>>5;
        return Math.max(0, Math.min(8,8-signedSeconds/Math.max(1,limit>>3)));
    }

    // 22c20/22c38 on the original 240x320 chart. Native phase 2's text uses raw coordinates.
    static int titleTop(int phase) { return phase==1 ? 84 : 28; }
    static int digitsLeft(int phase) { return phase==1 ? 102 : 70; }
    static int digitsTop(int phase, int tick) {
        return phase==1 ? (tick<48 ? 170 : 146) : 114;
    }
    static int secondsTop(int phase) { return phase==1 ? 162 : 130; }

    private BonusOpeningOverlay() {}
}
