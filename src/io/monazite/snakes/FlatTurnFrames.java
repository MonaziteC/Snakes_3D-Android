package io.monazite.snakes;

/** Flat chart clipping and HUD phase tracking. */
final class FlatTurnFrames {
    private OriginalLiveOpeningBody owner;
    private int tick;
    private float phase, yawPhase;
    private int hudSerial, sampledHud;
    void hudAdvanced() { hudSerial++; }
    float yawPhase() { return yawPhase; }
    boolean active;

    static int nearest(int delta,int period) {
        return delta>period/2 ? delta-period : delta < -period/2 ? delta+period : delta;
    }
    // Mode 2 projects the floor in the y=0 plane at twice chart scale.
    // Reject only if the whole bounding box is beyond one clip plane.
    // HEX_RIM has max |x|=4096/4096 and |z|=4729/4096 in world units.
    static boolean outsideFloor(float[] m,float x,float z) {
        float w=m[3]*x+m[11]*z+m[15];
        float maxW=w+1.01f*Math.abs(m[3])+1.16f*Math.abs(m[11])+.001f;
        return Math.abs(m[0]*x+m[8]*z+m[12])>maxW+1.01f*Math.abs(m[0])+1.16f*Math.abs(m[8])
            || Math.abs(m[1]*x+m[9]*z+m[13])>maxW+1.01f*Math.abs(m[1])+1.16f*Math.abs(m[9]);
    }
    void begin(OriginalLiveOpeningBody actor,int step,boolean adjacent,long elapsed,float accumulator) {
        float next=elapsed/(float)OriginalWorldClock.PERIOD_NS;
        // A GL frame can arrive without a new HUD sample. Advance only
        // within the last committed pair, never past its endpoint.
        if(owner==actor && adjacent && sampledHud==hudSerial && step-tick>=0 && step-tick<=1)
            yawPhase=Math.min(1f,yawPhase+Math.max(0f,(step-tick)+next-phase));
        else yawPhase=accumulator;
        sampledHud=hudSerial;
        owner=actor;tick=step;phase=next;
        active=true;
    }
}
