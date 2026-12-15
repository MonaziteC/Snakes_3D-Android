package io.monazite.snakes;

import java.util.Arrays;

/* loaded from: classes.dex */
final class SisEffects {
    private int[] marks;
    private byte[] rims;
    // E32 407c0..40a20, five RGB444 entries at payload 767f4.
    private static final byte[] RIM = {15, 10, 8, 6, 4};
    int multiple;
    private int stamp;
    private final ScoreDisplay ordinaryPoints = new ScoreDisplay();
    private final ScoreDisplay channelPoints = new ScoreDisplay();
    private Game.Rule currentChannel;
    int pulse = -100;

    static final class ScoreDisplay {
        int cursor, subtotal, lastCell = -100;
        final int[] amounts = new int[16];
        final int[] born = new int[16];

        void begin() {
            cursor = subtotal = 0;
            lastCell = -100;
            Arrays.fill(amounts, 0);
        }

        void add(Game game, int points) {
            if (points <= 0) return;
            int slot = cursor++ & 15;
            amounts[slot] = points * game.multi;
            born[slot] = lastCell = game.ticks;
            subtotal += amounts[slot];
        }

        boolean visible(int now) {
            return now >= lastCell && now - lastCell < 32 && subtotal > 0;
        }
    }

    SisEffects() {
    }

    static void reset(Game game) {
        game.sisFX = null;
    }

    static void award(Game game, int points) {
        if (points <= 0) return;
        if (game.sisFX == null) game.sisFX = new SisEffects();
        ScoreDisplay ordinary = game.sisFX.ordinaryPoints;
        if (game.ticks - ordinary.lastCell > 32 || ordinary.lastCell > game.ticks) {
            ordinary.subtotal = 0;
        }
        ordinary.add(game, points);
    }

    // SIS maintains a separate channel ledger and resets it only on fresh entry.
    // Closing a channel does not erase its fading readout.
    static void awardChannel(Game game, Game.Rule channel, int points) {
        if (game.sisFX == null) game.sisFX = new SisEffects();
        SisEffects fx = game.sisFX;
        if (fx.currentChannel != channel) {
            fx.channelPoints.begin();
            fx.currentChannel = channel;
        }
        fx.channelPoints.add(game, points);
    }

    static void leaveChannel(Game game) {
        if (game.sisFX != null) game.sisFX.currentChannel = null;
    }

    ScoreDisplay displayedPoints(int now) {
        return channelPoints.visible(now) ? channelPoints : ordinaryPoints;
    }

    static void finishPath(Game game) {
        if (game.sisFX == null) {
            game.sisFX = new SisEffects();
        }
        SisEffects sisEffects = game.sisFX;
        sisEffects.multiple = game.multi;
        sisEffects.pulse = game.ticks;
    }

    static int multiplierFrame(Game game) {
        SisEffects sisEffects = game.sisFX;
        if (sisEffects == null || sisEffects.pulse < 0 || sisEffects.multiple < 2 || game.multi != sisEffects.multiple || game.over || game.dying() || game.respawn != null) {
            return -1;
        }
        int i = (game.ticks + (game.completionActive() ? game.completionScene.updates : 0)) - sisEffects.pulse;
        if (i < 0 || i >= 16) {
            return -1;
        }
        return i;
    }

    static void mark(Game game) {
        if (game.sisFX == null) {
            game.sisFX = new SisEffects();
        }
        SisEffects sisEffects = game.sisFX;
        if (sisEffects.marks == null || sisEffects.marks.length != game.colors.length) {
            sisEffects.marks = new int[game.colors.length];
            sisEffects.rims = new byte[game.colors.length];
        }
        int i = sisEffects.stamp + 1;
        sisEffects.stamp = i;
        if (i == 0) {
            Arrays.fill(sisEffects.marks, 0);
            sisEffects.stamp = 1;
        }
        if (game.runtimeCamera == null || game.over) {
            return;
        }
        // The reservation comes first. On the native path several consecutive
        // quarter stations can have the same cell and consume only one shade.
        OriginalLiveOpeningBody body = game.nativeOpeningBody();
        int rank = 0;
        if (body != null) {
            rank = sisEffects.markCell(body.reservedCell(), rank);
            for (int back=0; back<body.retained() && rank<RIM.length; ++back) {
                OriginalLiveOpeningBody.Station station=body.station(back);
                if (station == null) break;
                rank = sisEffects.markCell(station.cell, rank);
            }
        }
        for (int k=0; k<game.length; ++k)
            rank = sisEffects.markCell(game.body[k], rank);
    }

    private int markCell(int cell, int rank) {
        if (cell < 0 || cell >= marks.length || marks[cell] == stamp) return rank;
        marks[cell] = stamp;
        rims[cell] = rank < RIM.length ? RIM[rank] : 0;
        return rank + 1;
    }

    static int rim(Game g, int cell) {
        return occupied(g, cell) ? g.sisFX.rims[cell] : 0;
    }

    private static int boost(int i, boolean z) {
        int i2 = i & 15;
        return Math.min(15, i2 + (z ? i2 : i2 >> 1)) * 17;
    }

    static boolean occupied(Game game, int cell) {
        SisEffects fx = game.sisFX;
        return fx != null && fx.marks != null && cell >= 0 && cell < fx.marks.length
                && fx.marks[cell] == fx.stamp && fx.stamp != 0;
    }

    static int tint(Game game, int i, int i2, int i3) {
        if (!occupied(game, i)) {
            return i2;
        }
        boolean z = i3 >= 0;
        int iTile = game.tile(i);
        return (z || iTile < 0 || iTile >= 4) ? (boost(i2 >>> 20, z) << 16) | (boost(i2 >>> 12, z) << 8) | boost(i2 >>> 4, z) : i2;
    }

    static int plate(int i) {
        return OriginalWhitePlatePose.pathTint(7 - i);
    }

    static int light(Game game) {
        if (SisTransitionPalette.deathActive(game) && game.respawn.state == 10) {
            OriginalRespawnTimeline r = game.respawn;
            return r.phase == 0 ? r.tickInPhase : r.phase == 1 ? 15 - r.tickInPhase : 0;
        }
        if (game == null || game.completionScene == null) {
            return 0;
        }
        OrdinaryCompletionSequence ordinaryCompletionSequence = game.completionScene;
        int iMax = Math.max(0, Math.min(15, ordinaryCompletionSequence.phaseTicks));
        if (ordinaryCompletionSequence.phase == 1) {
            return iMax;
        }
        if (ordinaryCompletionSequence.phase == 2) {
            return 15 - iMax;
        }
        return 0;
    }
}
