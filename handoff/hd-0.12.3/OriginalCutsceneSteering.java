package io.monazite.snakes;

/** Narrow transcription of the direction retry block 0x42fb0..0x43060.
 * Native direction enums, not the Android heading indices. Not a complete
 * simulation of the original body update, and not wired into runtime. */
final class OriginalCutsceneSteering {
    static final int RETRY_MASK = 0x20200;
    static final int MAX_ATTEMPTS = 6;
    static boolean retryGate(int tileFlags, int faceBitIndex, boolean priorContact) {
        // 42f8c..42fac. faceBitIndex is native body+c5c, not a Java map tile ID.
        if (faceBitIndex < 0 || faceBitIndex > 1) throw new IllegalArgumentException("face bit index");
        return (priorContact && (tileFlags & (1 << (24 + faceBitIndex))) != 0)
                || (tileFlags & RETRY_MASK) == RETRY_MASK;
    }
    static int turn(int dir, int side) {
        if (side != 0 && side != 1) throw new IllegalArgumentException("side");
        switch (dir) {
            case 1: return side == 0 ? 8 : 4;
            case 2: return side == 0 ? 4 : 8;
            case 4: return side == 0 ? 1 : 2;
            case 8: return side == 0 ? 2 : 1;
            case 0x81: return side == 0 ? 0x84 : 0x86;
            case 0x82: return side == 0 ? 0x85 : 0x83;
            case 0x83: return side == 0 ? 0x82 : 0x85;
            case 0x84: return side == 0 ? 0x86 : 0x81;
            case 0x85: return side == 0 ? 0x83 : 0x82;
            case 0x86: return side == 0 ? 0x81 : 0x84;
            default: throw new IllegalArgumentException("unrecovered direction");
        }
    }
    static final class Retry {
        final int current;
        int requested, side, attempts;
        Retry(int current, int requested, int side) {
            this.current=current; this.requested=requested; this.side=side;
        }
        boolean exhausted(){return attempts>=MAX_ATTEMPTS;}
        int next(){
            if(exhausted())throw new IllegalStateException("retry exhausted");
            requested=turn(attempts<=1?current:requested,side);
            if(attempts<=1)side^=1;
            attempts++;
            return requested;
        }
    }
}
