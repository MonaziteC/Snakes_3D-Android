package io.monazite.snakes;
import java.util.function.LongSupplier;
/** Research model of SIS CGameTimer, ARM fa8..fd4; no render or countdown coupling. */
final class OriginalWorldClock {
    static final long PERIOD_NS = 46_874_000L;
    private final LongSupplier now;
    private boolean running;
    private long deadline;
    // Identity of the scheduled one-shot; stale callbacks cannot affect a resumed clock.
    private long generation;
    OriginalWorldClock(LongSupplier now) { this.now = now; }
    long resume() {
        if (!running) {
            running = true;
            deadline = now.getAsLong() + PERIOD_NS;
            ++generation;
        }
        return generation;
    }
    void pause() {
        running = false;
        ++generation;
    }
    long deadline() { return deadline; }
    long generation() { return generation; }
    boolean dispatch(long ticket, Runnable worldTick) {
        if (!running || ticket != generation) return false;
        long t = now.getAsLong();
        if (t - deadline < 0) return false;
        deadline = t + PERIOD_NS; // SIS re-arms before world dispatch.
        ++generation;
        worldTick.run();
        return true;
    }
    // ARM 4274c..4276c; for nonnegative velocity and normal SIS factor 4096.
    static long microsPerWorldQ12(int currentQ12, int paceFactorQ12) {
        return 4L * ((((long) currentQ12 * paceFactorQ12) >> 12) >> 2);
    }
}
