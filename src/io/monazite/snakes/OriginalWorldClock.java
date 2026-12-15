package io.monazite.snakes;

import java.util.function.LongSupplier;

/* loaded from: classes.dex */
final class OriginalWorldClock {
    static final long PERIOD_NS = 46874000;
    private long deadline;
    private long generation;
    private final LongSupplier now;
    private boolean running;

    OriginalWorldClock(LongSupplier longSupplier) {
        this.now = longSupplier;
    }

    long resume() {
        if (!this.running) {
            this.running = true;
            this.deadline = this.now.getAsLong() + PERIOD_NS;
            this.generation++;
        }
        return this.generation;
    }

    void pause() {
        this.running = false;
        this.generation++;
    }

    long deadline() {
        return this.deadline;
    }

    long generation() {
        return this.generation;
    }

    boolean dispatch(long j, Runnable runnable) {
        if (!this.running || j != this.generation) {
            return false;
        }
        long asLong = this.now.getAsLong();
        if (asLong - this.deadline < 0) {
            return false;
        }
        this.deadline = asLong + PERIOD_NS;
        this.generation++;
        runnable.run();
        return true;
    }

    static long microsPerWorldQ12(int i, int i2) {
        return (((i * i2) >> 12) >> 2) * 4;
    }
}
