package io.monazite.snakes;

/** SIS page 1019 fixed layout, fitted without stretching in the safe viewport.
 * Native ARM 0x5c89c–0x5cf60; tables at code offsets 0x77384/0x773a4. */
final class SisLeaderboardLayout {
    private static final int[] LARGE_Y = {0, 29, 60, 91, 122, 153, 186, 20};
    private static final int[] SMALL_Y = {14, 31, 60, 89, 118, 147, 174, 16};
    private static final int[] LEVEL = {0x484,0x585,0x686,0x787,0x888};
    private static final int[] TIME = {0x44e,0x55e,0x66e,0x77e,0x88e};
    final float scale, left, originY;
    private final int[] rows;

    SisLeaderboardLayout(float width,float height,int safePixels) {
        rows = safePixels < 208 ? SMALL_Y : LARGE_Y;
        scale = Math.min(width / (rows == SMALL_Y ? 176 : 240), height / (rows == SMALL_Y ? 208 : 320));
        left = width * .5f - 88 * scale;
        originY = height * .5f - 104 * scale;
    }

    float x(float originalX) { return left + originalX * scale; }
    float y(float originalY) { return originY + originalY * scale; }
    float titleY() { return y(rows[0]); }
    float rowY(int row) { return y(rows[row + 1]); }
    float backY() { return y(rows[6]); }
    float backHeight() { return rows[7] * scale; }

    static int rgb(int v) {
        return 0xff000000 | (((v>>8)&15)*17<<16) | (((v>>4)&15)*17<<8) | ((v&15)*17);
    }
    static int rankColor(int row) { return rgb(0xc11 + 0x11 * row); }
    static int scoreColor(int row) { return rgb(0xc00 + 0x11 * row); }
    static int levelColor(int row) { return rgb(LEVEL[row]); }
    static int timeColor(int row) { return rgb(TIME[row]); }
}
