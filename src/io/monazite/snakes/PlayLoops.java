package io.monazite.snakes;

/** The two state-owned SIS sounds. A zero SoundPool handle means retry at next sync. */
final class PlayLoops {
    interface Output {
        int start(String key);
        void stop(int stream);
    }

    private final Output output;
    private Game owner;
    private int shield, warning;

    PlayLoops(Output output) { this.output=output; }

    private int update(int stream, boolean wanted, String key) {
        if (wanted) return stream!=0 ? stream : output.start(key);
        if (stream!=0) output.stop(stream);
        return 0;
    }

    void sync(Game game, boolean enabled) {
        if (game!=owner) stop();
        owner=game;
        boolean active=enabled && game!=null && game.livePlayStatus();
        // SIS 0x418dc checks sound 2 before requesting it. 0x414e0 stops it on expiry.
        shield=update(shield, active && game.shield>0f, "invincible1_2");
        // 0x2692c / 0x26b08 subtract elapsed whole seconds before comparing with 5.
        warning=update(warning, active && game.time>0f && game.time<=4f, "time_low1_2");
    }

    void stop() {
        if (shield!=0) output.stop(shield);
        if (warning!=0) output.stop(warning);
        shield=warning=0;
        owner=null;
    }
}
