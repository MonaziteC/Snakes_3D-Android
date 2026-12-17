package io.monazite.snakes;

/* loaded from: classes.dex */
final class SisTransitionPalette {
    private static final String VERTEX_BODY = "attribute vec2 p; %s void main(){uv=p*.5+.5;gl_Position=vec4(p,0.,1.);}";
    private static final String FRAGMENT_BODY = "precision mediump float; %s uniform sampler2D source;uniform int mode,stepId;void main(){if(mode==9){gl_FragColor=texture2D(source,vec2(uv.x,1.-uv.y));return;}vec3 c=texture2D(source,uv).rgb;vec3 n=floor(floor(c*255.+.5)*.0625);float k=float(stepId);if(mode==1||mode==2)n=min(vec3(15.),n+(mode==1?k:15.-k));else{float f=mode==3?15.-k:k;if(f<15.)n=max(vec3(0.),floor((n*f-.5)/15.));}gl_FragColor=vec4(n/15.,1.);}";
    private static final String HISTORY_BODY = "precision mediump float; %s uniform sampler2D oldColor; uniform bool decay;void main(){vec3 c=texture2D(oldColor,uv).rgb;if(decay){vec3 n=floor(floor(c*255.+.5)*.0625);c=max(vec3(0.),n-1.-step(vec3(15.),n))*(16./255.);} gl_FragColor=vec4(c,1.);}";
    // A window-sized texture needs one source texel per destination pixel.
    // FP16 UVs and the Y flip can merge adjacent rows on tall Android displays.
    private static String coordinates(boolean highPrecision) {
        return highPrecision ? "varying highp vec2 uv;" : "varying mediump vec2 uv;";
    }

    static String vertexShader(boolean highPrecision) {
        return String.format(java.util.Locale.ROOT, VERTEX_BODY, coordinates(highPrecision));
    }

    static String fragmentShader(boolean highPrecision) {
        return String.format(java.util.Locale.ROOT, FRAGMENT_BODY, coordinates(highPrecision));
    }

    static String historyFragmentShader(boolean highPrecision) {
        return String.format(java.util.Locale.ROOT, HISTORY_BODY, coordinates(highPrecision));
    }

    static final int INK = 9;
    private int mode;
    private int step;

    static boolean deathActive(Game g) {
        return g != null && g.respawn != null && (g.respawn.state == 10 || g.respawn.state == 3);
    }

    static int playClockFrame(Game game) {
        return Math.min(8, (int) (9 * (1 - game.time / game.limit)));
    }

    // Cache the HUD ink only. The camera, palette flash and history still
    // advance at every world tick even when this overlay does not change.
    static int deathInkFrame(Game game, OriginalRespawnTimeline death) {
        if (death.state == 10) {
            switch (death.phase) {
                case 0: return playClockFrame(game); // frozen live clock and pause button
                case 3: return 16 + death.tickInPhase; // life icons move
                case 4: return 32 + death.tickInPhase; // life icon scatters
                default: break;
            }
        }
        return 9; // phases 1, 2, 5 and state 3 draw only the pause button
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
