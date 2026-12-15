package io.monazite.snakes;

/** Original final-map state 8 -> 2 -> 9. Does not own progression or saves. */
final class SisEpilogue {
    private static final int[] FIRST_ID = {231,233,236,238};
    private static final int[][] DELTA_Y = {{-20,0},{-30,-10,10},{-20,0},{-20,0}};
    static final int OPENING=-2, WORLD=-1;
    int phase=OPENING, phaseTick, yaw;
    private int worldCallbacks;
    private boolean done;

    void endOpening() { phase=WORLD; }
    void advancePlayedWorld() {
        if (done || phase==OPENING) return;
        if (phase==WORLD) {
            // State 2: elapsed integer seconds must be >15 (0x269d8).
            if (++worldCallbacks * 46874L >= 16_000_000L) phase=0;
            return;
        }
        yaw=(yaw+(phase==0 ? 8 : 16))&4095;
        if (++phaseTick == (phase==20 ? 96 : 16)) {
            if (phase==20) done=true;
            else { ++phase; phaseTick=0; }
        }
    }
    boolean finished() { return done; }
    int group() { return phase<5 || done ? -1 : (phase-5)/4; }
    int lineCount() { return group()<0 ? 0 : DELTA_Y[group()].length; }
    int lineId(int n) { return FIRST_ID[group()]+n; }
    int lineY(int n) { return 80+DELTA_Y[group()][n]; }
    int ink() {
        if (group()<0) return 0;
        if (phase==5 || phase==9 || phase==13 || phase==17) return phaseTick;
        if (phase==8 || phase==12 || phase==16) return 15-phaseTick;
        return 15;
    }
    // State 8: 0x2e268/0x2e1a4, independent from the ordinary opening status HUD.
    static int openingInk(int phase, int tick) {
        if (phase==1 && tick>=16) return tick>=32 ? 15 : tick&15;
        if (phase==2 && tick<16) return 15-tick;
        return 0;
    }
}
