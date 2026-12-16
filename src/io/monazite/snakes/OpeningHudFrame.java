package io.monazite.snakes;

/** Opening content only. All stages share the same HUD slots and drawing code. */
final class OpeningHudFrame {
    private static final int BONUS_TITLE = 206, BONUS_SUBTITLE = 207;
    int titleId, subtitleId, titleShade, hintShade;
    int seconds, secondsShade, dial, dialShade;
    boolean quoteName, showLives, showBar;

    void update(boolean bonus, int nameId, int limit, int phase, int tick) {
        titleId = bonus ? BONUS_TITLE : OriginalOpeningOverlay.TITLE;
        subtitleId = bonus ? BONUS_SUBTITLE : nameId;
        quoteName = !bonus;
        titleShade = OriginalOpeningOverlay.titleShade(phase, tick);
        hintShade = bonus ? -1 : OriginalOpeningOverlay.hintShade(phase, tick);
        showLives = !bonus;
        showBar = !bonus && OriginalOpeningOverlay.evolverVisible(phase, tick);

        // Bonus timing begins at tick 32, not tick 48. Keep its signed ramp,
        // but never attach a different position to any tick or dial frame.
        if (bonus) {
            secondsShade = phase == 1 && tick >= 32 ? Math.min(15, tick - 32)
                    : phase == 2 && tick < 16 ? 15 - tick : -1;
            int signed = phase == 1 && tick < 64 ? limit * (tick - 48) >> 5 : limit;
            seconds = Math.abs(signed);
            dial = phase == 1 && tick < 64
                    ? Math.max(0, Math.min(8, 8 - signed / Math.max(1, limit >> 3))) : 0;
        } else {
            secondsShade = OriginalOpeningOverlay.secondsShade(phase, tick);
            seconds = OriginalOpeningOverlay.displaySeconds(phase, tick, limit);
            dial = OriginalOpeningOverlay.displayClockFrame(phase, tick);
        }
        // The numbers disappear before the dial moves to the live status row.
        dialShade = phase == 2 ? 15 : secondsShade;
    }
}
