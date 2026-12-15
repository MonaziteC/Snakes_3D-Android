package io.monazite.snakes;

/* loaded from: classes.dex */
final class ChannelPickupAudio {
    static final String FINISH = "ppath_comp1_3";
    static final String KEY = "ppath_collect3_1";
    private int stream;

    ChannelPickupAudio() {
    }

    boolean ready() {
        return this.stream == 0;
    }

    void accepted(int i) {
        if (!ready() || i == 0) {
            return;
        }
        this.stream = i;
    }

    int clear() {
        int i = this.stream;
        this.stream = 0;
        return i;
    }
}
