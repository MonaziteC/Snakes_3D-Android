package io.monazite.snakes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

/** Keep the real L33 wall dead end from raising a Java exception. */
public final class HardWallExhaustionTest {
    private static final float DT = .046874f;

    private static void verify(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static Game level(String name, Random rng) throws Exception {
        try (var map = Files.newInputStream(Path.of("assets/maps", name));
             var lsc = Files.newInputStream(Path.of("assets/original", name + ".lsc"))) {
            Game g = new Game(map, lsc, name, sound -> {}, rng);
            g.levelCamera = OriginalCamera.levelCameraByte(Files.readAllBytes(
                    Path.of("assets/original", name + ".dat")));
            return g;
        }
    }

    private static void configure(Game g, boolean select) {
        g.ordinaryCompletionEnabled = true;
        g.campaignScoring = !select;
        g.enableOriginalWhitePreview(g.levelName);
        if (g.supportsNativeBonusSettlement()) g.enableAuditedBonusSettlement();
        else if (OriginalLiveOpeningBody.supportsAuthoredFlatOpening(g))
            g.enableNativeOpeningBodyTrial();
        g.runtimeCamera = new RuntimeCamera(g, g.levelCamera, 0);
    }

    private static void step(Game g) {
        g.advanceVisual(DT);
        g.stepRound(DT, 0, true);
    }

    private static void naturalTape(boolean select) throws Exception {
        Random rng = new Random(7);
        Game g = level("level-33", rng);
        configure(g, select);
        verify(g.levelCamera == 6 && g.nativeOpeningBody() != null, "misconfigured Main.open fixture");
        rng.setSeed(268);
        for (int i=0; i<194; i++) {
            if (i==172) verify(g.turnFromControls(-1,7), "turn wasn't queued");
            step(g);
        }
        int score = g.score, lives = g.lives;
        int cell = g.head;
        verify(g.gridX(cell) == 22 && g.gridZ(cell) == 56 && g.face(cell) == 1
                && !g.dying(), "route no longer reaches L33 at the L33 dead end");
        step(g); // Preview44 throws inside this exact callback.
        verify(g.dying() && g.nativeOpeningBody().onFrozenHardWallPose()
                && g.currentQ == 4096, "hard-wall death was not armed");
        verify(g.head == cell && !g.solid(g.head) && g.lives == lives && g.score == score,
                "wall traversal, duplicate scoring or early life debit");
        boolean reload = false;
        for (int i=0; i<440; i++) {
            int previous = g.respawn == null ? -1 : g.respawn.state;
            step(g);
            if (previous==3 && g.respawn!=null && g.respawn.state==5 && g.respawn.phase==0) {
                verify(g.lives == lives-1, "wall cost wasn't exactly one life");
                Game fresh = level("level-33",rng);
                fresh.continueRespawnAfterLevelLoad(g);
                fresh.enableOriginalWhitePreview("level-33");
                fresh.runtimeCamera=new RuntimeCamera(fresh,fresh.levelCamera,0);
                g = fresh;
                reload = true;
            }
            if (reload && !g.wait && !g.dying() && g.respawn==null) break;
        }
        verify(reload && !g.wait && !g.dying() && g.respawn==null && g.lives==lives-1,
                "same-level reload didn't reach playable state");
        System.out.println("L33 " + (select ? "Select" : "Continue")
                + " (22,56 face1): safe wall death, single life debit, playable retry");
    }

    private static void blockAdjacent(Game g, int cell) {
        for (int i=0; i<g.dirs; i++) g.map[g.next(cell,i)] = 2; // hard wall
        g.map[cell]=0; // Preserve the legal cell itself.
    }

    private static void nonLive(boolean settling) throws Exception {
        Game g = level("level-33", new Random(1));
        configure(g, false);
        if (settling) {
            while (g.wait) step(g);
            g.progress = g.target;
            g.checkCompletion();
            verify(g.completionActive(), "settlement didn't start");
        }
        int cell = g.nativeOpeningBody().reservedCell(), score = g.score, lives = g.lives;
        blockAdjacent(g, cell);
        for (int i=0; i<7; i++) {
            if (settling) g.nativeOpeningBody().advanceSettlement(false,0);
            else g.nativeOpeningBody().openingWorld();
        }
        verify(g.head == cell && !g.solid(g.head) && !g.dying()
                && g.lives == lives && g.score == score, "non-live exhausted retry changed gameplay");
        System.out.println("Synthetic closed " + (settling?"settlement":"opening")
                + " stays on legal cell without damage or score changes");
    }

    private static void liveClosed(String name) throws Exception {
        Game g = level(name,new Random(31));
        configure(g,false);
        verify(g.nativeOpeningBody()!=null,"native live path not available");
        for (int i=0; i<300 && g.wait; i++) step(g);
        verify(!g.wait,"opening stalled");
        int cell=g.nativeOpeningBody().reservedCell(), lives=g.lives;
        blockAdjacent(g,cell);
        g.shield=10; // Suppress ordinary impact damage; force the no-exit path.
        for (int i=0; i<20 && !g.dying(); i++) step(g);
        verify(g.dying() && !g.solid(g.head) && g.head==cell && g.lives==lives,
                name+" closed live path did not arm a safe death");
        if (g.bonus) {
            verify(g.death.state==OriginalDeathFlow.EXPLODING && g.death.counter>=1,
                    "native bonus must arm the burst immediately");
            for (int i=0; i<64 && !g.completionActive(); i++) step(g);
            verify(g.completionActive(),"native bonus burst did not reach settlement");
        } else {
            verify(g.nativeOpeningBody().onFrozenHardWallPose(),
                    "square fatal wall did not freeze its display pose");
        }
        System.out.println(name + " closed live path handles exhaustion without entering the wall");
    }

    public static void main(String[] args) throws Exception {
        naturalTape(false);
        naturalTape(true);
        nonLive(false);
        nonLive(true);
        liveClosed("level-01");
        liveClosed("bonus_01");
    }
}
