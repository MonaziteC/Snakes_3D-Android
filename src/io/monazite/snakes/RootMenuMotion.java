package io.monazite.snakes;

/** Root CButton ingress/egress: four native steps plus the terminal flag clear. */
final class RootMenuMotion {
    private RootMenuMotion() {}
    static final double TICK=OriginalWorldClock.PERIOD_NS*1e-9;
    static final double DURATION=5*TICK;
    static float amount(double age){
        return (float)Math.max(0,Math.min(1,age/(4*TICK)));
    }
    static float top(float rest,float viewportHeight,boolean out,double age){
        float from=out?rest:viewportHeight*.5f;
        float to=out?viewportHeight*(104f/320f):rest;
        return from+(to-from)*amount(age);
    }
    static float stretch(boolean out,double age){
        float f=amount(age);
        // Original first visible sliver and exit minimum are four pixels
        // of a reference 20-pixel button. Preserve a usable raster stroke.
        return Math.max(.2f,out?1-f:f);
    }
}
