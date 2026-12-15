package io.monazite.snakes;

/* loaded from: classes.dex */
final class OriginalOpeningOverlay {
    static final int HINT1 = 208;
    static final int HINT2 = 209;
    static final int SECONDS = 210;
    static final int TITLE = 205;
    static final int X_TITLE = 120;
    static final int Y_HINT1 = 108;
    static final int Y_HINT2 = 130;
    static final int Y_NAME = 85;
    static final int Y_SECONDS = 186;
    static final int Y_TITLE = 66;

    OriginalOpeningOverlay() {
    }

    static int titleShade(int i, int i2) {
        return (i != 1 || i2 < 16) ? outroShade(i, i2) : Math.min(15, i2 - 16);
    }

    static int hintShade(int i, int i2) {
        return (i != 1 || i2 < 32) ? outroShade(i, i2) : Math.min(15, i2 - 32);
    }

    // 0x2dc08..0x2dfec, positions from the table at payload offset 0x76148.
    static int lifeShade(int phase, int tick, int icon) {
        if(phase!=1) return outroShade(phase,tick);
        int age=tick-64-8*icon;
        return age<0 ? -1 : Math.min(15,2*age);
    }

    static int lifeNumber(int phase,int tick,int lives) {
        if(lives<=3 || lifeShade(phase,tick,1)<0) return -1;
        return phase==1 && tick<80 ? lives*(tick-72)/8 : lives;
    }

    static boolean hasBar(Game game) {
        return !game.bonus;
    }

    static int secondsShade(int i, int i2) {
        return (i != 1 || i2 < 48) ? outroShade(i, i2) : Math.min(15, i2 - 48);
    }

    private static int outroShade(int i, int i2) {
        if (i != 2 || i2 < 0 || i2 >= 16) {
            return -1;
        }
        return 15 - i2;
    }

    static boolean clockVisible(int i, int i2) {
        return (i == 1 && i2 >= 48) || i == 2;
    }

    static boolean evolverVisible(int i, int i2) {
        return (i == 1 && i2 >= 32) || i == 2;
    }

    static boolean evolverFull(int i, int i2) {
        return (i == 1 && i2 >= 64) || i == 2;
    }

    static float displayEvolverFill(int i, int i2) {
        if (!evolverVisible(i, i2)) {
            return 0.0f;
        }
        if (i == 2) {
            return 1.0f;
        }
        return Math.min(1.0f, (i2 - 32) / 32.0f);
    }

    static int openingSeconds(int i, int i2, int i3) {
        if (!clockVisible(i, i2)) {
            return -1;
        }
        if (i != 1 || i2 >= 80) {
            return i3;
        }
        return 0;
    }

    static int displaySeconds(int i, int i2, int i3) {
        int iOpeningSeconds = openingSeconds(i, i2, i3);
        if (iOpeningSeconds < 0 || i != 1 || i2 >= 80) {
            return iOpeningSeconds;
        }
        return (int) ((i3 * (i2 - 48)) / 32);
    }

    static int clockFrame(int i, int i2, int i3) {
        int i4 = i3 >>> 3;
        if (i4 == 0) {
            return 0;
        }
        return Math.max(0, Math.min(8, 8 - (openingSeconds(i, i2, i3) / i4)));
    }

    static int displayClockFrame(int i, int i2) {
        if (!clockVisible(i, i2)) {
            return -1;
        }
        if (i != 1 || i2 >= 80) {
            return 0;
        }
        return 8 - ((i2 - 48) >>> 2);
    }

    static int clockX(int i, int i2) {
        return ((slide(i, i2) * (-76)) >> 4) + 79;
    }

    static int clockY(int i, int i2) {
        return ((slide(i, i2) * 124) >> 4) + 170;
    }

    static int barX() {
        return 74;
    }

    static int barY(int i, int i2) {
        return ((slide(i, i2) * (-111)) >> 4) + 128;
    }

    private static int slide(int i, int i2) {
        if (i == 2) {
            return Math.max(0, Math.min(16, i2 - 16));
        }
        return 0;
    }
}
