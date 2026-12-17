package io.monazite.snakes;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Random;

final class BoostPickupBurstTest {
    // Expand the SIS material 0xF52 the same way as all existing standard bursts.
    private static final int BOOST_BURST = 0xF05020;

    private static void check(boolean condition, String detail) {
        if (!condition) throw new AssertionError(detail);
    }

    private static Game load(String level) throws Exception {
        try (InputStream map = Files.newInputStream(Paths.get("assets/maps", level));
             InputStream script = Files.newInputStream(Paths.get("assets/original", level + ".lsc"))) {
            Game game = new Game(map, script, level, sound -> {}, new Random(17));
            game.foes.clear();
            game.wait = false;
            game.launching = false;
            game.enableOriginalWhitePreview(level);
            return game;
        }
    }

    private static void approach(Game game, int cell) {
        for (int from = 0; from < game.area * 2; from++) {
            if (game.face(from) != game.face(cell) || game.gap(from) || game.wall(from))
                continue;
            for (int dir = 0; dir < game.dirs; dir++) {
                int next = game.edgeMode()
                        ? game.edgeProjectedNext(from, dir, dir) : game.next(from, dir);
                if (next != cell) continue;
                game.head = game.body[0] = from;
                game.length = game.goal = 1;
                game.heading = dir;
                return;
            }
        }
        throw new AssertionError("Fixture has no legal approach to " + cell);
    }

    private static void moveAndCheckBurst(Game game, int target, int expected, String fixture) {
        approach(game, target);
        int before = game.fxIdx;
        game.move();
        check(game.head == target, fixture + " failed to enter the pickup cell");
        check(game.fxIdx == before + 1, fixture + " must emit exactly one effect");
        int slot = before % game.fx.length;
        check(game.fx[slot] == target && game.fxType[slot] == 0 && game.fxTime[slot] > 0,
                fixture + " emitted the wrong effect");
        check(game.fxColor[slot] == expected, fixture + " got RGB 0x"
                + Integer.toHexString(game.fxColor[slot]) + ", expected 0x"
                + Integer.toHexString(expected));
    }

    private static void authored(int ruleId, int type, int expected) throws Exception {
        Game game = load("level-11");
        Game.Rule pickup = game.rules.stream().filter(rule -> rule.id == ruleId).findFirst().get();
        check(game.style[pickup.point] == type && game.routes[pickup.point].length == 1,
                "L11 R" + ruleId + " is not the expected authored pickup");
        game.activate(pickup, 0);
        game.fuel = 40;
        moveAndCheckBurst(game, game.routes[pickup.point][0], expected, "L11 R" + ruleId);
        if (type == 2) check(game.fuel == 50 && game.notice == 391, "Authored fuel/notice changed");
    }

    private static void pooled() throws Exception {
        Game game = load("level-17");
        Game.Drop pickup = game.drops.stream().filter(drop -> drop.type == 2).findFirst().get();
        check(game.active(pickup.pos) == null, "L17 pooled Boost Up overlaps an active route");
        // Inspect the burst from the original object without replacement noise after pickup.
        Arrays.fill(game.pools, 0);
        game.fuel = 95;
        moveAndCheckBurst(game, pickup.pos, BOOST_BURST, "L17 seeded pool");
        check(!game.drops.contains(pickup) && game.fuel == 100 && game.notice == 391,
                "Pooled fuel cap, removal, or notice changed");
    }

    public static void main(String[] args) throws Exception {
        authored(303, 2, BOOST_BURST);
        pooled();
        authored(300, 0, 0x00F000);
        int[] unchanged = {0x00F000, -1, BOOST_BURST, -1, 0xC09090, 0xB090C0, 0x304090, 0xE09000};
        for (int i = 0; i < unchanged.length; ++i)
            check(OriginalPickupBurstPalette.rgb(i) == unchanged[i], "palette index " + i);
        check(OriginalPickupBurstPalette.rgb(-1) == -1
                && OriginalPickupBurstPalette.rgb(8) == -1, "out-of-range fallback");
        System.out.println("SIS_BOOST_BURST_AUTHORED_L11_POOLED_L17_GREEN_CONTROL_PASS");
    }
}
