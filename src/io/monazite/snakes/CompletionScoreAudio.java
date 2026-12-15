package io.monazite.snakes;

/* loaded from: classes.dex */
final class CompletionScoreAudio {
    private Object owner;
    private boolean paused;
    private int stream;

    interface Streams {
        void pause(int i);

        void resume(int i);

        void stop(int i);
    }

    CompletionScoreAudio() {
    }

    boolean ready(Object obj) {
        return obj != null && this.stream == 0;
    }

    void accepted(Object obj, int i) {
        if (i <= 0 || !ready(obj)) {
            return;
        }
        this.owner = obj;
        this.stream = i;
        this.paused = false;
    }

    void sync(Object obj, boolean z, Streams streams) {
        if (this.stream == 0) {
            return;
        }
        if (this.owner != obj) {
            clear(streams);
            return;
        }
        if (z == (!this.paused)) {
            return;
        }
        int i = this.stream;
        if (z) {
            streams.resume(i);
        } else {
            streams.pause(i);
        }
        this.paused = !z;
    }

    void clear(Streams streams) {
        if (this.stream == 0) {
            return;
        }
        int i = this.stream;
        this.stream = 0;
        this.owner = null;
        this.paused = false;
        streams.stop(i);
    }
}
