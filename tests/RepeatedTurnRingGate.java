package io.monazite.snakes;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.Random;

/**
 * Stand-alone engine regression, no Android UI, no EGL, no generated demo.
 * Golden: original ARM .text SHA b9c9898ca0e4bbb8f5f9b513d5a59e8f304acb1f97d42848c4d5a5ea0a34fb02,
 * level-16, callbacks 0..252. Tap via 44ecc (right=1/left=0) on t=138,142,...246,
 * release one callback later, advance 267dc; original transition 29500 at t133.
 * Digest: big-endian 32-bit fields. Only Euler angles use modulo 4096, never
 * angular velocities: different laps describe the same frame, different spins do not.
 * b+8c + ((b+e4 * residual) >> 12) = head Euler, b+17c points to 88-byte slots;
 * cursor b+4 modulo 64; read in newest-to-oldest order incl hidden odd stations.
 */
public final class RepeatedTurnRingGate {
    private final MessageDigest digest;

    private RepeatedTurnRingGate() throws Exception {
        digest = MessageDigest.getInstance("SHA-256");
    }

    private void add(int... words) {
        for (int w : words) {
            digest.update((byte) (w >>> 24));
            digest.update((byte) (w >>> 16));
            digest.update((byte) (w >>> 8));
            digest.update((byte) w);
        }
    }

    private void angles(OriginalLiveOpeningBody.Point p) {
        add(p.x & 4095, p.y & 4095, p.z & 4095);
    }

    private void point(OriginalLiveOpeningBody.Point p) {
        add(p.x, p.y, p.z);
    }

    private void cell(Game g, int cell) {
        add(g.gridX(cell)*4096, g.face(cell)*8192-4096, g.gridZ(cell)*4096);
    }

    private void check(Path assets, int sign, String golden) throws Exception {
        Game g;
        try (InputStream map = Files.newInputStream(assets.resolve("maps/level-16"));
             InputStream script = Files.newInputStream(assets.resolve("original/level-16.lsc"))) {
            g = new Game(map, script, "level-16", sound -> {}, new Random(0));
        }
        g.enableAuditedSquareOpeningTrial();
        g.runtimeCamera = new RuntimeCamera(g, 6, 0);
        OriginalLiveOpeningBody b = g.nativeOpeningBody();
        int count = 0, turns = 0, heading = b.headingRaw();
        for (int t = 0; t <= 252; t++) {
            if (t > 0) {
                if (t >= 138 && t <= 246 && (t-138)%4 == 0) {
                    if (!g.turnFromControls(sign, 1)) throw new AssertionError("tap rejected " + t);
                    g.finishTouchTurns();
                }
                g.stepRound(1f/Game.HZ, 0, true);
            }
            if (b != g.nativeOpeningBody() || g.wait != (t < 133))
                throw new AssertionError("unexpected actor or clock at " + t);
            if (heading != b.headingRaw()) {
                heading = b.headingRaw();
                ++turns;
            }
            OriginalMode3RenderRing ring = b.auditedSquareRing();
            angles(ring.rawHeadAngles(b.quarterResidualQ12()));
            add(16, t, g.wait ? 5 : 2, g.currentQ, b.progressQ14(), b.quarterResidualQ12(),
                    b.ringCursor(), b.retained());
            point(b.pose());
            cell(g, b.committedCell());
            cell(g, b.reservedCell());
            add(b.headingRaw(), b.pendingRaw());
            for (int back = 0; back < b.retained(); back++) {
                OriginalMode3RenderRing.Record r = ring.record(back);
                add(t, back);
                point(r.pos);
                point(r.delta);
                angles(r.angle);
                point(r.angleDelta);
                ++count;
            }
        }
        StringBuilder hex = new StringBuilder();
        for (byte b0 : digest.digest()) hex.append(String.format("%02x", b0 & 255));
        System.out.println("turn=" + sign + " turns=" + turns + " slots=" + count + " sha256=" + hex);
        if (count != 3736 || turns != 28 || !golden.contentEquals(hex))
            throw new AssertionError("expected original ARM " + golden);
    }

    public static void main(String[] args) throws Exception {
        Path assets = Paths.get(args.length == 0 ? "assets" : args[0]);
        new RepeatedTurnRingGate().check(assets, -1, "68528619a58e06255750032cd6fe1f14d468e5f1f8587ecd21124a5554d6d480");
        new RepeatedTurnRingGate().check(assets,  1, "dab9db8a062a556e4767ce753d113343909895986e64a0106a3f895486bdf85a");
    }
}

