package io.monazite.snakes;

import static io.monazite.snakes.OrdinaryCompletionSequence.ConfirmWindow.*;

final class SettlementConfirmTest {
    private static void expect(OrdinaryCompletionSequence seq, int phase, int tick) {
        if (seq.phase != phase || seq.phaseTicks != tick || !seq.active())
            throw new AssertionError("expected active " + phase + "/" + tick + " got "
                    + seq.phase + "/" + seq.phaseTicks);
    }

    private static void confirm(OrdinaryCompletionSequence seq) {
        OrdinaryCompletionSequence.ConfirmWindow window = seq.confirmWindow();
        if (window == NO_REPEAT) return;
        do {
            seq.advance();
        } while (seq.active() && seq.confirmWindow() == window);
    }

    private static void check(boolean bonus, int seconds) {
        OrdinaryCompletionSequence seq = bonus
                ? OrdinaryCompletionSequence.startBonus(seconds, 175, 100, 0, 180)
                : OrdinaryCompletionSequence.start(seconds, 175, 100, 0, 180);
        confirm(seq);
        expect(seq, 0, 0);
        while (seq.phase == 0) seq.advance();
        confirm(seq);
        expect(seq, 1, 0);
        while (seq.phase == 1) seq.advance();
        confirm(seq);
        expect(seq, 3, 9);
        if (!seq.stageVisible() || seq.stageDisplay() != 75 || seq.headerShade() != 15)
            throw new AssertionError("stage score lost");
        confirm(seq);
        if (seconds != 0) {
            expect(seq, 5, 0);
            confirm(seq);
        }
        expect(seq, 5, 41);
        if (seq.totalDisplay() != 175 + seconds * 10 || seq.totalShade() != 15)
            throw new AssertionError("final score lost");
        confirm(seq);
        if (seq.active() || seq.state != OrdinaryCompletionSequence.NEXT
                || seq.totalScore != 175 + seconds * 10) throw new AssertionError("bad exit");
    }

    public static void main(String[] args) {
        for (boolean bonus : new boolean[]{false, true}) {
            check(bonus, 0);
            check(bonus, 20);
        }
        System.out.println("SETTLEMENT_CONFIRM ordinary/bonus x expired/remaining PASS");
    }
}
