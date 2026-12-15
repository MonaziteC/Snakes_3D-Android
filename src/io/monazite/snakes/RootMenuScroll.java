package io.monazite.snakes;

/** SIS root backdrop: whole-screen A/B tiles crossing at a fixed-time cadence. */
final class RootMenuScroll {
    private RootMenuScroll() {}

    static double travel(double elapsed,float width,float height) {
        // Scale SIS's two-pixel step in canonical pixel units. Running this
        // on elapsed logical time avoids doubling speed on 120-Hz panels.
        double scale=Math.min(width/240.0,height/320.0);
        return elapsed*(1e9/OriginalWorldClock.PERIOD_NS)*(2.0*scale);
    }

    static long wraps(double travel,float span) {
        // SIS changes phase only past -span, not on the boundary frame.
        return travel<=0?0:Math.max(0L,(long)Math.ceil(travel/span)-1L);
    }

    static float offset(double travel,float span) {
        return (float)(wraps(travel,span)*(double)span-travel);
    }

    static boolean staggered(double travel,float height,int panel) {
        return ((wraps(travel,height)+panel)&1L)==0L;
    }
}
