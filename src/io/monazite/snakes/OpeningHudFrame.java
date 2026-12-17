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

        // Both intro counters use one monotone 32-update sweep; the bonus HUD
        // starts it earlier. Derive seconds and sprite frame from the same age
        // rather than using a signed countdown and abruptly forcing frame 0.
        int start = bonus ? 32 : 48;
        secondsShade = OriginalOpeningOverlay.secondsShade(phase, phase == 1 ? tick + 48 - start : tick);
        int age = phase == 1 ? Math.max(0, Math.min(32, tick - start)) : 32;
        seconds = phase != 2 && (phase != 1 || tick < start) ? -1 : (int) ((long) limit * age / 32);
        dial = seconds < 0 ? -1 : 8 - age / 4;
        // The numbers disappear before the dial moves to the live status row.
        dialShade = phase == 2 ? 15 : secondsShade;
    }
}
