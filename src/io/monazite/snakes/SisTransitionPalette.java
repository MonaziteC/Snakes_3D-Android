package io.monazite.snakes;

/* loaded from: classes.dex */
final class SisTransitionPalette {
    static final String FRAGMENT = "precision mediump float; varying mediump vec2 uv; uniform sampler2D source;uniform int mode,stepId;void main(){if(mode==9){gl_FragColor=texture2D(source,vec2(uv.x,1.-uv.y));return;}vec3 c=texture2D(source,uv).rgb;vec3 n=floor(floor(c*255.+.5)*.0625);float k=float(stepId);if(mode==1||mode==2)n=min(vec3(15.),n+(mode==1?k:15.-k));else{float f=mode==3?15.-k:k;if(f<15.)n=max(vec3(0.),floor((n*f-.5)/15.));}gl_FragColor=vec4(n/15.,1.);}";
    static final int INK = 9;
    private int mode;
    private int step;

    static boolean deathActive(Game g) {
        return g != null && g.respawn != null && (g.respawn.state == 10 || g.respawn.state == 3);
    }

    void reset() { mode = step = 0; }
    int mode() { return mode; }
    int step() { return step; }

    // One sample per world update, independent of repeats, missing frames and refresh rate.
    void sample(OrdinaryCompletionSequence finish, OriginalRespawnTimeline death, int introTick) {
        reset();
        if (finish != null) {
            int phase = finish.phase, t = finish.phaseTicks;
            if (phase == 1 || phase == 2) {
                mode = phase;
                // The field material flips after the first update of phase 2.
                step = phase == 2 && t == 1 ? 0 : t;
            } else if (phase == 5 && t >= 72) {
                mode = 3;
                step = t - 72;
            }
        } else if (death != null && death.state == 3) {
            mode = 3;
            step = 15;
        } else if (death != null && death.state == 10) {
            mode = death.phase == 0 ? 1 : death.phase == 1 ? 2 : death.phase == 5 ? 3 : 0;
            if (mode != 0) step = death.tickInPhase;
        } else if (introTick >= 0 && introTick < 16) {
            mode = 4;
            step = introTick;
        }
    }
}
