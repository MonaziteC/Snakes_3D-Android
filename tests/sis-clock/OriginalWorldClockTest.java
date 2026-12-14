package io.monazite.snakes;
final class OriginalWorldClockTest {
    static final long P = 46_874_000L;
    static void eq(long a, long b) { if (a != b) throw new AssertionError(a+" != "+b); }
    static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    static void delayed(long ms) {
        long[] now = {0}, ticks = {0};
        OriginalWorldClock c = new OriginalWorldClock(() -> now[0]);
        long id = c.resume();
        now[0] = ms * 1_000_000;
        check(c.dispatch(id, () -> { ++ticks[0]; eq(c.deadline(), now[0] + P); }));
        check(!c.dispatch(id, () -> ++ticks[0]));
        check(!c.dispatch(c.generation(), () -> ++ticks[0]));
        eq(ticks[0],1);
        now[0] += P;
        check(c.dispatch(c.generation(), () -> ++ticks[0]));
        eq(ticks[0],2);
    }
    static void pause() {
        long[] now = {0}, ticks = {0};
        OriginalWorldClock c = new OriginalWorldClock(() -> now[0]);
        long old = c.resume();
        c.pause();
        now[0] = 1_500_000_000L;
        check(!c.dispatch(old, () -> ++ticks[0]));
        long fresh = c.resume();
        eq(c.deadline(),now[0]+P);
        check(!c.dispatch(fresh, () -> ++ticks[0]));
        eq(ticks[0],0);
        now[0] += P;
        check(!c.dispatch(old, () -> ++ticks[0]));
        check(c.dispatch(fresh, () -> ++ticks[0]));
        eq(ticks[0],1);
    }
    static long movement(boolean splitFrames) {
        long[] now = {0}, distance = {0};
        OriginalWorldClock c = new OriginalWorldClock(() -> now[0]);
        long id = c.resume();
        Runnable tick = () -> distance[0] += OriginalWorldClock.microsPerWorldQ12(4608,4096);
        if (splitFrames) {
            now[0]=P/2;
            check(!c.dispatch(id,tick));
            eq(distance[0],0);
        }
        now[0]=P;
        check(c.dispatch(id,tick));
        return distance[0];
    }
    public static void main(String[] args) {
        delayed(100); delayed(150); delayed(300); pause();
        eq(OriginalWorldClock.microsPerWorldQ12(4096,4096),4096);
        eq(OriginalWorldClock.microsPerWorldQ12(4608,4096),4608);
        eq(OriginalWorldClock.microsPerWorldQ12(6553,4096),6552);
        eq(movement(false),4608); eq(movement(true),4608);
        System.out.println("ASTRA2_ORIGINAL_WORLD_CLOCK_PASS");
    }
}
