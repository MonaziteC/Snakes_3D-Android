package io.monazite.snakes;

/* loaded from: classes.dex */
final class TerrainChart {
    static boolean paintsTerrainLayer(int i, boolean z) {
        return i == 0 || !z;
    }

    static int visibleFace(int i, int i2, int i3) {
        int i4 = i == 0 ? -4096 : 4096;
        return i4 + OriginalCameraTarget.mul((i2 != 0 ? 4096 : -4096) - i4, i3) < 0 ? 0 : 1;
    }

    static int visibleFace(Game game) {
        int iFace = game.face(game.head);
        if (!game.doubleSided || game.wait || game.length < 2) {
            return iFace;
        }
        return visibleFace(game.face(game.body[1]), iFace, Math.max(0, Math.min(4096, Math.round(game.frac * 4096.0f))));
    }

    static int indexDelta(int i, int i2, int i3, boolean z) {
        int i4 = i - i2;
        if (z) {
            int i5 = (i3 - 1) / 2;
            if (i4 < (-(i3 / 2))) {
                i4 += i3;
            }
            return i4 > i5 ? i4 - i3 : i4;
        }
        return i4;
    }

    static float relativeX(Game game, int i, int i2, boolean z) {
        return (indexDelta(game.gridX(i), game.gridX(i2), game.n, z) + game.gridRowOffset(game.gridZ(i))) - game.gridRowOffset(game.gridZ(i2));
    }

    static float relativeZ(Game game, int i, int i2, boolean z) {
        return indexDelta(game.gridZ(i), game.gridZ(i2), game.n, z) * game.gridRowSpacing();
    }

    private TerrainChart() {
    }
}
