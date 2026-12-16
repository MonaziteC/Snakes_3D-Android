package io.monazite.snakes;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Random;

public final class GameRetryScoreTest {
    private static final int ENTRY_SCORE = 1200;
    private static final int ATTEMPT_POINTS = 275;
    private static final float STEP = 1f / Game.HZ;

    static Game load(String name, Random rng) throws Exception {
        try (InputStream map = Files.newInputStream(Paths.get("assets/maps", name));
             InputStream script = Files.newInputStream(Paths.get("assets/original", name + ".lsc"))) {
            return new Game(map, script, name, s -> {}, rng);
        }
    }

    static void assertState(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
    }

    static void tickUntil(Game g, java.util.function.BooleanSupplier test, String label) {
        for (int k=0; k<250 && !test.getAsBoolean(); k++) g.worldTick(STEP);
        assertState(test.getAsBoolean(), label);
    }

    static Game attempt(String level, boolean campaign, int lives) throws Exception {
        Game g = load(level, new Random(88));
        g.campaignScoring = campaign;
        g.completionCampaignEntryScore = ENTRY_SCORE;
        g.score = ENTRY_SCORE + ATTEMPT_POINTS;
        g.lives = lives;
        g.wait = false;
        g.die();
        tickUntil(g, () -> g.respawn != null, "death must debit");
        assertState(g.lives == lives - 1, "exactly one debit");
        assertState(g.score == ENTRY_SCORE + ATTEMPT_POINTS, "death animation retains old score");
        return g;
    }

    static Game retry(String level, boolean campaign, boolean reload, int expected) throws Exception {
        Game failed = attempt(level, campaign, 2);
        tickUntil(failed, () -> failed.respawn.state == 5, "same-stage retry admission");
        assertState(failed.respawn.phase == 0 && !failed.over, "valid retry boundary");
        Game current = reload ? load(level, failed.rng) : failed;
        if (reload) {
            current.continueRespawnAfterLevelLoad(failed);
            assertState(current.score == expected, "same-level loaded score");
            assertState(current.campaignScoring == campaign, "campaign mode survives replacement");
        }
        current.worldTick(STEP);
        assertState(current.respawn.phase == 1, "retry opening initialized");
        assertState(current.score == expected, "initialized score");
        tickUntil(current, () -> current.respawn == null, "retry opening finishes");
        assertState(current.score == expected && current.completionCampaignEntryScore == ENTRY_SCORE,
                "score in playable retry");
        assertState(current.lives == 1 && !current.over, "retry survives");
        return current;
    }

    public static void main(String[] args) throws Exception {
        for (boolean reload : new boolean[]{false, true}) {
            retry("level-01", true, reload, ENTRY_SCORE);
            retry("level-20", true, reload, ENTRY_SCORE);
            retry("level-01", false, reload, ENTRY_SCORE + ATTEMPT_POINTS);
            retry("bonus_01", true, reload, ENTRY_SCORE + ATTEMPT_POINTS);
        }
        Game finalAttempt = attempt("level-01", true, 1);
        tickUntil(finalAttempt, () -> finalAttempt.over, "game over");
        assertState(finalAttempt.lives == 0 && finalAttempt.respawn == null, "no retry");
        assertState(finalAttempt.score == ENTRY_SCORE + ATTEMPT_POINTS, "score submitted to leaderboard");
        Game afterRetry = retry("level-01", true, true, ENTRY_SCORE);
        afterRetry.wait = false;
        afterRetry.score += 80;
        afterRetry.die();
        tickUntil(afterRetry, () -> afterRetry.over, "second death ends retry");
        assertState(afterRetry.score == ENTRY_SCORE + 80 && afterRetry.lives == 0,
                "leaderboard keeps only the last attempt, not the earlier 275 points");
        System.out.println("CAMPAIGN_ENGINE_SCORE_PASS 9 retries / 2 game overs");
    }
}
