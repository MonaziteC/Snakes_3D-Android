package io.monazite.snakes;

/* loaded from: classes.dex */
final class MenuBackdrop {
    static final float HEADER_FRACTION = 0.325f;

    static int panelTint(boolean z, boolean z2) {
        if (z) {
            return -1845229807;
        }
        return z2 ? 1392510998 : -486208488;
    }

    private MenuBackdrop() {
    }

    static float headerFadeEnd(GameViewport gameViewport) {
        return gameViewport.top + (((gameViewport.height * HEADER_FRACTION) + 8.0f) * gameViewport.unit);
    }
}
