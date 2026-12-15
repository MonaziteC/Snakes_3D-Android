package io.monazite.snakes;

/* loaded from: classes.dex */
final class SelectionMapFace {
    private SelectionMapFace() {
    }

    static int choose(Game game, int i) {
        if (!game.doubleSided) {
            return i;
        }
        int i2 = 0;
        for (int i3 = game.area * i; i3 < (i + 1) * game.area; i3++) {
            int iTile = game.tile(i3);
            if (iTile != -1 && (iTile != 15 || (i2 = i2 + 1) > 1)) {
                return i;
            }
        }
        boolean z = false;
        for (int[] iArr : game.routes) {
            if (iArr.length > 1) {
                for (int i4 : iArr) {
                    if (game.face(i4) == i) {
                        return i;
                    }
                    if (game.tile(i4) >= 0 && !game.gap(i4)) {
                        z = true;
                    }
                }
            }
        }
        if (!z) {
            return i;
        }
        int i5 = 1 - i;
        for (int i6 = game.area * i5; i6 < (i5 + 1) * game.area; i6++) {
            int iTile2 = game.tile(i6);
            if (iTile2 >= 0 && iTile2 != 15 && iTile2 != 7) {
                return i5;
            }
        }
        return i;
    }
}
