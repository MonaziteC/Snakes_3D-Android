package io.monazite.snakes;

import java.io.FileInputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Random;
import sun.misc.Unsafe;

/** Runs a real-map world tape and the actual outline dispatch up to GL submission. */
public final class SettlementWallBurstTest {
    private static void set(Object owner, String name, Object value) throws Exception {
        Field f = owner.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(owner, value);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static int outline(Scene scene, Game g, int face) throws Exception {
        scene.count = 0;
        scene.drawFace = face;
        scene.terrainWire = true;
        scene.renderedGame = g;
        scene.original = g.runtimeCamera;
        scene.activeFace = g.face(g.head);
        Class<?> regs = Class.forName(Scene.class.getName() + "$SceneDexRegs");
        var ctor = regs.getDeclaredConstructor(int.class);
        ctor.setAccessible(true);
        Object state = ctor.newInstance(80);
        Field ns = regs.getDeclaredField("n"), os = regs.getDeclaredField("o");
        ns.setAccessible(true);
        os.setAccessible(true);
        ((long[]) ns.get(state))[8] = g.head;
        ((long[]) ns.get(state))[39] = g.face(g.head);
        ((Object[]) os.get(state))[0] = g;
        Method draw = Scene.class.getDeclaredMethod("sceneDexrender_8", regs, int.class);
        draw.setAccessible(true);
        int next = (Integer) draw.invoke(scene, state, 4364);
        require(next == 6880 && !scene.terrainWire, "outline dispatch no longer resumes normal face loop");
        return scene.count;
    }

    private static Game win(String level, boolean select, ArrayList<String> audio) throws Exception {
        for (int attempt = 0; attempt < 64; attempt++) {
            try (var map = new FileInputStream("assets/maps/" + level);
                 var script = new FileInputStream("assets/original/" + level + ".lsc")) {
                Game g = new Game(map, script, level, audio::add, new Random(1));
                g.ordinaryCompletionEnabled = true;
                g.campaignScoring = !select;
                g.enableOriginalWhitePreview(level);
                if (g.supportsAuditedMode3Settlement()) g.enableAuditedTimedMode3Settlement();
                g.runtimeCamera = new RuntimeCamera(g, g.levelCamera, 0);
                int moves = 0;
                int policy = attempt < 32 ? attempt : attempt + 32;
                while (!g.over && !g.done && moves++ < 5000) {
                    if (g.dying() || g.runtimeCamera.opening()) {
                        for (int i = 0; i < 400 && !g.over &&
                                (g.dying() || g.runtimeCamera.opening()); i++) g.stepRound(.046874f, 0, true);
                        if (g.over) break;
                        require(!g.dying() && !g.runtimeCamera.opening(), "opening or retry stalled");
                    }
                    if (g.power == 1) g.use();
                    g.boost = (policy & 32) == 0 && (g.boost || g.fuel >= 12);
                    int d = DriveOrdinaryCompletion.turn(g, policy);
                    if (d == 0) g.wait = false;
                    else g.turn(d);
                    int before = g.head;
                    for (int i = 0; i < 220 && before == g.head && !g.done && !g.over && !g.wait; i++)
                        g.stepRound(.046874f, 0, true);
                }
                if (g.completionActive()) return g;
            }
        }
        throw new AssertionError("natural completion failed for " + level);
    }

    public static void main(String[] args) throws Exception {
        Field f = Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        Scene scene = (Scene)((Unsafe)f.get(null)).allocateInstance(Scene.class);
        set(scene, "tri", new float[9]);
        set(scene, "projected", new float[3]);
        Scene.Mesh mesh = new Scene.Mesh(ByteBuffer.wrap(Files.readAllBytes(
                Paths.get("assets/original/wall_explosion.bix"))));
        var models = new HashMap<String, Scene.Mesh>();
        models.put("wall_explosion", mesh);
        // A second drawable proves that unrelated active effects remain suppressed.
        models.put("pickup_explosion", mesh);
        set(scene, "models", models);
        scene.data = new float[16384];
        int tested = 0;
        for (String level : new String[]{"level-13","level-21","level-28"}) {
            for (boolean select : new boolean[]{false,true}) {
                ArrayList<String> audio = new ArrayList<>();
                Game g = win(level, select, audio);
                boolean seen = false;
                for (int tick = 0; tick < 250 && g.completionActive(); tick++) {
                    g.advanceEffectClock(.046874f);
                    int first = g.fxIdx;
                    boolean lineMode = g.completionScene.fieldFilter();
                    int units = g.units, lives = g.lives;
                    audio.clear();
                    g.stepRound(.046874f, 0, true);
                    if (!lineMode || !g.completionScene.fieldFilter()) continue;
                    for (int event = first; event < g.fxIdx; event++) {
                        int slot = event % g.fx.length;
                        if (g.fxType[slot] != Game.TURN_HOLE) continue;
                        int cell = g.fx[slot], face = g.face(cell);
                        require(!g.wall(cell), "soft wall not cleared");
                        require(g.lives == lives && g.units == units, "settlement impact caused damage");
                        require(!audio.contains("break_wall3_2"), "silent impact flag ignored");
                        // Isolate this actual impact to check the outline render gate.
                        float timestamp = g.fxTime[slot];
                        Arrays.fill(g.fxTime, 0f);
                        g.fxTime[slot] = timestamp;
                        g.effect(cell, Game.TURN_NONE);
                        int count = outline(scene, g, face);
                        require(count == mesh.face.length * 6, "wall model not submitted exactly once: " + count);
                        float[] start = Arrays.copyOf(scene.data, count);
                        require(outline(scene, g, 1 - face) == 0, "effect leaked to another face");
                        g.advanceEffectClock(.15f);
                        require(outline(scene, g, face) == count, "wall model vanished before end");
                        require(!Arrays.equals(start, Arrays.copyOf(scene.data,count)), "wall animation did not advance");
                        g.advanceEffectClock(.55f);
                        require(outline(scene, g, face) == 0, "expired wall effect still rendered");
                        System.out.printf("%s %s phase=%d tick=%d face=%d cell=%d vertices=%d%n",
                                level,select?"select":"continue",g.completionScene.phase,tick,face,cell,count/6);
                        seen = true;
                        tested++;
                        break;
                    }
                    if (seen) break;
                }
                require(seen, "no natural line-mode wall hit for " + level + " select=" + select);
            }
        }
        require(tested==6,"incomplete route coverage");
    }
}
