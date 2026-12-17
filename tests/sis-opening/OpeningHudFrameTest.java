package io.monazite.snakes;

/** Reuse one frame across both stage types and verify that nothing leaks. */
public final class OpeningHudFrameTest {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }

    public static void main(String[] args) {
        OpeningHudFrame frame = new OpeningHudFrame();
        for (int limit : new int[]{1, 7, 20, 45, 60, 90, 120, 300}) {
            int previousDial = 8, previousSeconds = 0, frames = 0;
            for (int t = 0; t < 133; ++t) {
                int phase = t < 100 ? 1 : 2, tick = t % 100;
                int out = tick < 16 ? 15 - tick : -1;
                frame.update(true, 555, limit, phase, tick);
                int shade = phase == 1 ? (tick < 32 ? -1 : Math.min(15, tick-32)) : out;
                if (t < 32) {
                    check(frame.seconds == -1 && frame.dial == -1);
                } else {
                    check(frame.seconds >= previousSeconds);
                    check(frame.seconds - previousSeconds <= (limit + 31) / 32);
                    check(frame.dial <= previousDial && previousDial - frame.dial <= 1);
                    frames |= 1 << frame.dial;
                    if (t == 32) check(frame.seconds == 0 && frame.dial == 8);
                    if (t >= 64) check(frame.seconds == limit && frame.dial == 0);
                    previousDial = frame.dial;
                    previousSeconds = frame.seconds;
                }
                check(frame.titleId == 206 && frame.subtitleId == 207 && !frame.quoteName);
                check(frame.titleShade == (phase == 1 ? (tick < 16 ? -1 : Math.min(15, tick-16)) : out));
                check(!frame.showLives && !frame.showBar && frame.hintShade < 0);
                check(frame.secondsShade == shade);
                check(frame.dialShade == (phase == 1 ? shade : 15));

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
            check(frames == 0x1ff);
        }
        System.out.println("Opening HUD frame content passed for eight limits and both stage types.");
    }
}
