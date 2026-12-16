package io.monazite.snakes;

/** Reuse one frame across both stage types and verify that nothing leaks. */
public final class OpeningHudFrameTest {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }

    public static void main(String[] args) {
        OpeningHudFrame frame = new OpeningHudFrame();
        for (int limit : new int[]{20, 45, 60, 90, 120, 300}) {
            for (int t = 0; t < 133; ++t) {
                int phase = t < 100 ? 1 : 2, tick = t % 100;
                int out = tick < 16 ? 15 - tick : -1;
                frame.update(true, 555, limit, phase, tick);
                int shade = phase == 1 ? (tick < 32 ? -1 : Math.min(15, tick-32)) : out;
                boolean ramp = phase == 1 && tick < 64;
                int signed = ramp ? limit * (tick-48) >> 5 : limit;
                check(frame.titleId == 206 && frame.subtitleId == 207 && !frame.quoteName);
                check(frame.titleShade == (phase == 1 ? (tick < 16 ? -1 : Math.min(15, tick-16)) : out));
                check(!frame.showLives && !frame.showBar && frame.hintShade < 0);
                check(frame.secondsShade == shade && frame.seconds == Math.abs(signed));
                check(frame.dialShade == (phase == 1 ? shade : 15));
                check(frame.dial == (ramp ? Math.max(0,Math.min(8,8-signed/(limit>>3))) : 0));

                frame.update(false, 555, limit, phase, tick);
                check(frame.titleId == OriginalOpeningOverlay.TITLE && frame.subtitleId == 555 && frame.quoteName);
                check(frame.titleShade == OriginalOpeningOverlay.titleShade(phase,tick));
                check(frame.hintShade == OriginalOpeningOverlay.hintShade(phase,tick));
                check(frame.showLives && frame.showBar == OriginalOpeningOverlay.evolverVisible(phase,tick));
                check(frame.secondsShade == OriginalOpeningOverlay.secondsShade(phase,tick));
                check(frame.seconds == OriginalOpeningOverlay.displaySeconds(phase,tick,limit));
                check((frame.dialShade >= 0) == OriginalOpeningOverlay.clockVisible(phase,tick));
                check(frame.dial == OriginalOpeningOverlay.displayClockFrame(phase,tick));
            }
        }
        System.out.println("Opening HUD frame content passed for six limits and both stage types.");
    }
}
