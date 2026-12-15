package io.monazite.snakes;

/** Layout of the scripted training pages. Coordinates are in the safe HUD area. */
final class BriefingLayout {
    static final int SLOTS=9;
    static final float FIRST=5f, PITCH=15f, FONT=10f;
    static float scale(float w,float h) {
        return Math.min(w/240f,h/320f);
    }
    static float textTop(float w,float h) {
        float unit=scale(w,h);
        return FIRST*unit+Math.min(.045f*h,(h-320*unit)*.12f);
    }
    static float mapTop(float w,float h) {
        return Math.max(.32f*h,textTop(w,h)+(SLOTS*PITCH+4f)*scale(w,h));
    }
    static float mapBottom(float h) {return h*.92f;}

    private BriefingLayout(){}
}
