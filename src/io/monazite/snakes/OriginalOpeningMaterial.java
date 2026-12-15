package io.monazite.snakes;

/* loaded from: classes.dex */
final class OriginalOpeningMaterial {
    private static final int RED_BRIGHT = 0xff0000;
    private static final int RED_DARK = 0xbb0000;

    private OriginalOpeningMaterial() {
    }

    static boolean active(Game game) {
        return (game.training || game.ending || game.runtimeCamera == null || !game.runtimeCamera.opening()) ? false : true;
    }

    static boolean completionOutline(Game game) {
        return !game.training && !game.ending && game.completionScene!=null && game.completionScene.fieldFilter();
    }

    static boolean snakeOutline(Game game) {
        return active(game) || completionOutline(game);
    }

    static boolean terrainOutline(Game game, boolean z) {
        return z || completionOutline(game);
    }

    static int faceColor(boolean z, boolean z2) {
        if (z) {
            return 0;
        }
        return z2 ? 3665919 : RED_BRIGHT;
    }

    // SIS body renderer 3f268-3f2b0: even stations 2,4,6,... select
    // dark, bright, dark,...; head, final connecting sleeve and tip stay bright.
    // Preserve the existing opening/completion outline and shield material.
    static int bodyBandColor(int bright, int ordinal) {
        return bright == RED_BRIGHT && (ordinal & 1) == 0 ? RED_DARK : bright;
    }

    static int edgeColor(boolean z) {
        return z ? 8947848 : 16777215;
    }
}
