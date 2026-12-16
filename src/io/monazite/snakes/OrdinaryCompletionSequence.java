package io.monazite.snakes;

import io.monazite.snakes.Game;

/* loaded from: classes.dex */
final class OrdinaryCompletionSequence {
    static final int NEXT = 12;
    private static final int BONUS = 15;
    static final String SCORE_CUE = "score1_2";
    int clockSeconds;
    int phase;
    int phaseTicks;
    final int priorCampaignScore;
    final int remainingSeconds;
    int scoreBeforeTimeBonus;
    private boolean scoreCue;
    private boolean bonusSettlement;
    boolean showTimeBonus;
    final int stageLimit;
    int stageTotal;
    int state;
    final int timeBonus;
    int totalScore;
    int updates;
    int yawQ12;

    OrdinaryCompletionSequence(float f, int i, int i2) {
        this(f, i, i2, Math.max(8, (int) Math.ceil(f)));
    }

    OrdinaryCompletionSequence(float f, int i, int i2, int i3) {
        this(f, i - (seconds(f) * 10), 0, i2, i3);
    }

    static OrdinaryCompletionSequence start(float f, int i, int i2, int i3, int i4) {
        if (i < i2) {
            throw new IllegalArgumentException("score history");
        }
        return new OrdinaryCompletionSequence(f, i, i2, i3, i4);
    }

    static OrdinaryCompletionSequence startBonus(float time,int score,int previous,int yaw,int stageLimit) {
        OrdinaryCompletionSequence result=start(time,score,previous,yaw,stageLimit);
        result.bonusSettlement=true;
        result.state=BONUS;
        return result;
    }

    boolean bonusSettlement() { return this.bonusSettlement; }

    void freezeBonusClock(int seconds) {
        if (!this.bonusSettlement || this.phase!=1 || this.phaseTicks!=0) throw new IllegalStateException("bonus phase-0 boundary");
        this.clockSeconds=Math.max(0,seconds);
        this.showTimeBonus=this.clockSeconds!=0;
    }

    private OrdinaryCompletionSequence(float f, int i, int i2, int i3, int i4) {
        this.state = 6;
        this.stageLimit = i4;
        this.remainingSeconds = seconds(f);
        this.clockSeconds = (int) Math.max(0L, i4 - ((Math.max(0L, (long) Math.floor((i4 - f) * 64.0d)) + 143) >>> 6));
        this.timeBonus = this.remainingSeconds * 10;
        this.showTimeBonus = this.clockSeconds != 0;
        this.priorCampaignScore = i2;
        this.scoreBeforeTimeBonus = i - i2;
        this.stageTotal = this.scoreBeforeTimeBonus + this.timeBonus;
        this.totalScore = i2 + this.stageTotal;
        this.yawQ12 = i3 & 4095;
    }

    void refreshSettlementEarned(int cumulativeScore) {
        this.scoreBeforeTimeBonus = cumulativeScore - this.priorCampaignScore;
        this.stageTotal = this.scoreBeforeTimeBonus + this.timeBonus;
        this.totalScore = this.priorCampaignScore + this.stageTotal;
    }

    private static int seconds(float f) {
        return (int) Math.ceil(Math.max(0.0f, f));
    }

    static boolean hasFollowingStage(String[] strArr, int i) {
        do {
            i++;
            if (i >= strArr.length) {
                return false;
            }
        } while (!strArr[i].startsWith("level-"));
        // The last boss still settles before the optional bonus and ending.
        return true;
    }

    boolean active() {
        return this.state != NEXT;
    }

    enum ConfirmWindow {
        NO_REPEAT, STAGE_SCORE, TIME_BONUS, TOTAL_SCORE, EXIT
    }

    // SIS state 6/15 consumes a confirm by repeating world callbacks until a
    // checkpoint clears the repeat latch, not by finishing the whole scene.
    ConfirmWindow confirmWindow() {
        if (this.phase < 2) return ConfirmWindow.NO_REPEAT;
        // Native counter 17 at 0x29cdc = 9 callbacks (doubled until 16).
        if (this.phase == 2 || this.phase == 3 && this.phaseTicks < 9)
            return ConfirmWindow.STAGE_SCORE;
        // Phase 4 clears the latch as phase 5 starts (0x29de8).
        if (this.phase < 5 && this.showTimeBonus) return ConfirmWindow.TIME_BONUS;
        // 0x29e74 clears at original counter 48, then increments it to 49.
        return this.phaseTicks < 41 ? ConfirmWindow.TOTAL_SCORE : ConfirmWindow.EXIT;
    }

    boolean scoreCueActive() {
        return this.scoreCue;
    }

    boolean fieldFilter() {
        return this.bonusSettlement ? this.state==BONUS && (this.phase>2 || this.phase==2 && this.phaseTicks>0)
                : this.state == 6 && this.updates >= 65;
    }

    int transferQ() {
        return this.phaseTicks < 8 ? this.phaseTicks * 2 : this.phaseTicks + 8;
    }

    int clockX() {
        return ((Math.min(16, transferQ()) * (OpeningTextSlots.CLOCK_LEFT - 3)) >> 4) + 3;
    }

    int clockY() {
        return ((Math.min(16, transferQ()) * (OpeningTextSlots.BONUS_TOP - 294)) >> 4) + 294;
    }

    int clockFrame() {
        int iTransferQ = transferQ();
        int i = this.stageLimit >>> 3;
        if (iTransferQ < 16 || i == 0) {
            return Math.max(0, Math.min(8, 8 - (i == 0 ? 0 : this.clockSeconds / i)));
        }
        if (iTransferQ >= 32) {
            return 8;
        }
        return Math.max(0, Math.min(8, 8 - ((this.clockSeconds - displaySeconds()) / i)));
    }

    int displaySeconds() {
        int iTransferQ = transferQ();
        if (iTransferQ < 16) {
            return 0;
        }
        if (iTransferQ < 32) {
            return portion(this.clockSeconds, iTransferQ - 16);
        }
        if (iTransferQ >= 48) {
            return 0;
        }
        return portion(this.clockSeconds, 48 - iTransferQ);
    }

    int displayScore() {
        int iTransferQ = transferQ();
        return this.scoreBeforeTimeBonus + (iTransferQ < 32 ? 0 : iTransferQ < 48 ? portion(this.timeBonus, iTransferQ - 32) : this.timeBonus);
    }

    private static int portion(int i, int i2) {
        return (int) ((i * i2) >> 4);
    }

    int stageX() {
        if (this.phase != 3 || transferQ() >= 16) {
            return 59;
        }
        return ((transferQ() * (-13)) >> 4) + 72;
    }

    int stageY() {
        int iTransferQ = transferQ();
        if (this.phase == 3) {
            if (iTransferQ < 16) {
                return ((iTransferQ * 134) >> 4) - 1;
            }
            return 133;
        }
        if (this.phase == 4) {
            return 133;
        }
        if (iTransferQ < 16) {
            return 123 + (((15 - iTransferQ) * 10) >> 4);
        }
        return 123;
    }

    int stageDisplay() {
        if (this.phase == 3) {
            return this.scoreBeforeTimeBonus;
        }
        if (this.phase == 4) {
            return displayScore();
        }
        int iTransferQ = transferQ();
        if (iTransferQ < 16) {
            return this.stageTotal;
        }
        if (iTransferQ < 32) {
            return portion(this.stageTotal, 32 - iTransferQ);
        }
        return 0;
    }

    boolean stageVisible() {
        return this.phase >= 3 && (this.phase != 5 || transferQ() < 47);
    }

    int headerShade() {
        return Math.min(15, transferQ());
    }

    int totalShade() {
        return headerShade();
    }

    float stageDigitWidth() {
        if (this.phase != 3 || transferQ() >= 16) {
            return 20.0f;
        }
        return (((transferQ() * 128) + 6144) * 20.0f) / 8192.0f;
    }

    int preTransferClockFrame() {
        int i = this.stageLimit >>> 3;
        return Math.max(0, Math.min(8, 8 - (i == 0 ? 0 : this.clockSeconds / i)));
    }

    int stageShade() {
        int iTransferQ = transferQ();
        if (this.phase != 5 || iTransferQ < 32) {
            return 15;
        }
        return 15 - (iTransferQ & 15);
    }

    int totalDisplay() {
        int iTransferQ = transferQ();
        return this.priorCampaignScore + (iTransferQ < 16 ? 0 : iTransferQ < 32 ? portion(this.stageTotal, iTransferQ - 16) : this.stageTotal);
    }

    int totalDigits() {
        return totalDisplay() < 1000000 ? 6 : 7;
    }

    int totalX() {
        return totalDigits() == 7 ? 31 : 43;
    }

    void advance() {
        advance(null);
    }

    void advance(Game.Audio audio) { advance(audio,false); }

    void advance(Game.Audio audio,boolean bonusNoticeBusy) {
        if (active()) {
            int i = 1;
            if (this.phase == 4 || this.phase == 5) {
                int iTransferQ = transferQ();
                if (iTransferQ == 16 && !this.scoreCue) {
                    this.scoreCue = true;
                    if (audio != null) {
                        audio.play(SCORE_CUE);
                    }
                } else {
                    if (iTransferQ >= (this.phase == 4 ? 48 : 32) && this.scoreCue) {
                        this.scoreCue = false;
                        if (audio != null) {
                            audio.stop(SCORE_CUE);
                        }
                    }
                }
            }
            this.yawQ12 = (this.yawQ12 + (this.phase == 0 ? 8 : (this.phase == 3 || this.phase == 4) ? 24 : 16)) & 4095;
            this.updates++;
            this.phaseTicks++;
            if (this.phase==0 && this.bonusSettlement
                    ? (this.phaseTicks<2 || bonusNoticeBusy)
                    : this.phaseTicks < (this.phase != 0 ? this.phase <= 2 ? 16 : this.phase == 3 ? 40 : this.phase == 4 ? 41 : 88 : 48)) {
                return;
            }
            this.phaseTicks = 0;
            if (this.phase != 5) {
                int i2 = this.phase;
                if (this.phase == 3 && !this.showTimeBonus) {
                    i = 2;
                }
                this.phase = i2 + i;
                return;
            }
            this.state = NEXT;
        }
    }
}
