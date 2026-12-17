package io.monazite.snakes;

import io.monazite.snakes.OriginalSignedEdgeStep;
import io.monazite.snakes.OriginalWhiteOccupancy;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Random;

/* loaded from: classes.dex */
final class Game {
    static final float HZ = 21.333788f;
    static final int TURN_HOLE = 1;
    static final int TURN_OUTSIDE = 2;
    float angle;
    final int area;
    private boolean automaticStartPending;
    final int base;
    int[] body;
    boolean bonus;
    boolean boost;
    boolean brake;
    private boolean channelPickupSound;
    float clock;
    int[] colors;
    int completionCampaignEntryScore;
    boolean campaignScoring;
    // Only time while the playable attempt is running; not UI/settlement time.
    private long recapAttemptElapsedNs;
    int recapCompletedAttemptSeconds=-1;

    private void freezeRecapAttemptSeconds() {
        if (recapCompletedAttemptSeconds>=0) return;
        recapCompletedAttemptSeconds=nativeBonusSettlementEnabled() && bonusClockStart64>=0 ?
                Math.max(0,(bonusAbsoluteClock64(bonusWorldTicks)-bonusClockStart64)>>6) :
                campaignAttemptSeconds();
    }

    int campaignAttemptSeconds() {
        return (int)Math.min(Integer.MAX_VALUE,recapAttemptElapsedNs/1_000_000_000L);
    }

    OrdinaryCompletionSequence completionScene;
    int currentQ;
    int curvedWallFrom;
    int curvedWallTo;
    final OriginalDeathFlow death;
    final int dirs;
    boolean done;
    final boolean doubleSided;
    final ArrayList<Drop> drops;
    boolean ending;
    float enemyClock;
    float energy;
    boolean fill;
    int flash;
    float flip;
    final ArrayList<Integer> foes;
    int forcedTurnEvents;
    float frac;
    float fuel;
    int[] fx;
    int[] fxColor;
    float[] fxDuration;
    int fxIdx;
    float[] fxTime;
    int[] fxType;
    int goal;
    boolean gotNokia;
    int grow;
    int head;
    int heading;
    final int[] hintIds=new int[BriefingLayout.SLOTS];
    float hitTint;
    float invulnerable;
    int lastRelativeTurn;
    int lastTurnHeading;
    int lastTurnSuppression;
    boolean launching;
    boolean launchingGrowth;
    int length;
    int letters;
    int levelCamera;
    final String levelName;
    final int limit;
    int lives;
    byte[] map;
    int multi;
    final int n;
    int nameId;
    private boolean nativeOpeningRespawnPending;
    private boolean nativeOpeningRespawnAudited;
    private OriginalLiveOpeningBody nativeOpeningTrial;
    private L07CompletionTrial l07CompletionTrial;

    // Replay-qualified preview only. No default menu/controller admission.
    void enableL07CompletionTrial() {
        if (this.nativeOpeningTrial!=null || !"level-07".equals(this.levelName) || this.n!=32
                || this.rawMode!=2 || this.dirs!=6 || this.doubleSided || this.bonus || this.training
                || this.ending || this.runtimeCamera!=null || this.ticks!=0 || !this.wait
                || !this.ordinaryCompletionEnabled)
            throw new IllegalStateException("controlled L07 research only");
        this.l07CompletionTrial=new L07CompletionTrial();
        enableNativeOpeningBodyTrial();
    }

    boolean nativeL07PreviewEnabled(){return this.l07CompletionTrial!=null;}

    int[] l07HeldObservation(){
        return this.l07CompletionTrial==null?null:this.l07CompletionTrial.observe();
    }
    private L26HeldTrial l26HeldTrial;
    // Other stages replay turns without admitting new pickups or damage.
    private final L26HeldTrial finishTurns = new L26HeldTrial();
    private boolean auditedTimedSquareSettlement;
    private java.util.function.BooleanSupplier bonusNoticeBusy;
    private int bonusWorldTicks;
    private int bonusClockStart64=-1;
    private boolean bonusNoticeQueued,bonusNoticeVisible,bonusNoticeFading;
    private int bonusNoticeHold,bonusNoticeFade;

    boolean supportsNativeBonusSettlement() {
        return this.bonus && !this.training && !this.ending && this.levelCamera==6
                && ((this.rawMode==2 && (this.dirs==4 || this.dirs==6 && (this.n&1)==0))
                       || this.rawMode==7 && this.dirs==4 && this.doubleSided);
    }

    void enableAuditedBonusSettlement() {
        enableAuditedBonusSettlement(()->this.bonusNoticeVisible);
    }

    private void advanceAuditedBonusNotice() {
        // Original 24da0 first advances slot9 through 22008, then accepts
        // the pending actor notice. This is independent of audio playback.
        if (this.bonusNoticeVisible) {
            if (this.bonusNoticeFading) {
                if (++this.bonusNoticeFade>16) {
                    this.bonusNoticeVisible=false;
                    this.bonusNoticeFading=false;
                    this.bonusNoticeFade=0;
                }
            } else if (this.bonusNoticeHold>0 && --this.bonusNoticeHold==0) {
                this.bonusNoticeFading=true;
                this.bonusNoticeFade=0;
            }
        }
        if (this.bonusNoticeQueued) {
            this.bonusNoticeQueued=false;
            this.bonusNoticeVisible=true;
            this.bonusNoticeFading=false;
            this.bonusNoticeHold=100;
            this.bonusNoticeFade=0;
        }
    }

    boolean nativeBonusSettlementEnabled() { return this.bonusNoticeBusy!=null; }
    void enableAuditedBonusSettlement(java.util.function.BooleanSupplier noticeBusy) {
        if (!supportsNativeBonusSettlement() || this.respawn!=null
                || this.ticks!=0 || this.nativeOpeningTrial!=null || this.runtimeCamera!=null
                || this.l26HeldTrial!=null || !this.wait || (this.dirs!=4 && this.dirs!=6))
            throw new IllegalStateException("unverified bonus settlement");
        this.bonusNoticeBusy=java.util.Objects.requireNonNull(noticeBusy);
        try {
            enableNativeOpeningBodyTrial();
            this.l26HeldTrial=new L26HeldTrial();
        } catch (RuntimeException | Error failure) {
            this.bonusNoticeBusy=null;
            throw failure;
        }
    }

    private int bonusAbsoluteClock64(int callbackTick) {
        return (int)((callbackTick * OriginalWorldClock.PERIOD_NS * 64L) / 1_000_000_000L);
    }

    // Reuses the same exact actor and held-frame ledger as the other proven
    // campaign paths. Topology checks are not a blanket admission for other
    // maps; the preview router owns which authored scene has a native witness.
    void enableAuditedTimedSquareSettlement() {
        if (!this.ordinaryCompletionEnabled || this.rawMode!=2 || this.dirs!=4
                || this.bonus || this.training || this.ending || this.respawn!=null
                || this.nativeOpeningTrial!=null || this.runtimeCamera!=null
                || this.l26HeldTrial!=null || this.ticks!=0 || !this.wait)
            throw new IllegalStateException("unverified timed square settlement");
        enableNativeOpeningBodyTrial();
        this.l26HeldTrial=new L26HeldTrial();
        this.auditedTimedSquareSettlement=true;
    }

    boolean recordsLiveSettlementSpeed() {
        return this.l26HeldTrial!=null;
    }

    private int l26LiveSpeed;
    void enableL26HeldTrial() {
        if (!OriginalLiveOpeningBody.supportsAuthoredL26Opening(this) || !this.ordinaryCompletionEnabled) {
            throw new IllegalStateException("authored L26 campaign only");
        }
        if(this.l26HeldTrial!=null || this.nativeOpeningTrial!=null || this.runtimeCamera!=null || this.ticks!=0 || !this.wait)
            throw new IllegalStateException("choose L26 before the first frame");
        this.l26HeldTrial = new L26HeldTrial();
        try {
            enableNativeOpeningBodyTrial();
        } catch(RuntimeException | Error failure) {
            this.l26HeldTrial=null;
            throw failure;
        }
    }
    boolean nativeL26PreviewEnabled() {
        return recordsLiveSettlementSpeed() && !this.auditedTimedSquareSettlement && !this.bonus;
    }
    boolean nativeRecordedTimedOpening() {
        // Keep L02 active fuel cadence on the existing path; only its settlement is native-timed.
        return this.l07CompletionTrial != null
                || (this.l26HeldTrial != null && !"level-02".equals(this.levelName))
                || this.nativeOpeningTrial != null && OriginalLiveOpeningBody.supportsAuthoredL26Opening(this);
    }
    void l26CaptureSpeed(TouchControls.Action speed) {
        if (this.l26HeldTrial != null && !this.done) {
            this.l26LiveSpeed = speed == TouchControls.Action.BOOST ? 4 : speed == TouchControls.Action.SLOW ? 32 : 0;
        }
    }
    final int neutral;
    int nokia;
    int notice;
    boolean ordinaryCompletionEnabled;
    boolean over;
    int[] override;
    final int pathAward;
    float peek;
    final OriginalPickupRetirement pickupRetirements;
    // A render receipt, not a change to the settlement score or authored rule.
    private final java.util.IdentityHashMap<Rule, SettlementPickup> settlementPickups =
            new java.util.IdentityHashMap<>();

    private static final class SettlementPickup {
        final int born;
        final int touched;
        SettlementPickup(int born, int touched) {
            this.born=born;
            this.touched=touched;
        }
    }

    // 382dc–38320: only an authored, timed pickup has a shrinking intact
    // mesh. Advance its presentation TTL with world, not compositor, ticks.
    int settlementTimedPickupScaleQ12(Rule rule) {
        return settlementTimedPickupScaleQ12(rule,0);
    }

    private int settlementTimedPickupScaleQ12(Rule rule,int worldStepAhead) {
        if (!completionActive() || bonus || training || ending || !rule.on || rule.mode!='t'
                || rule.point<0 || routes[rule.point].length!=1 || style[rule.point]!=0
                || tile(routes[rule.point][0])!=15) return 4096;
        double atWin=(rule.deadline-(double)clock)*1_000_000_000.0/OriginalWorldClock.PERIOD_NS;
        int remaining=(int)Math.ceil(atWin-1e-5)-completionScene.updates-worldStepAhead;
        return Math.max(0,Math.min(8,remaining))<<9;
    }

    int settlementPickupAge(Rule rule) {
        if (!completionActive()) return -1;
        SettlementPickup receipt=this.settlementPickups.get(rule);
        return receipt==null || receipt.born!=rule.pickupBorn ? -1 : this.ticks-receipt.touched;
    }

    private boolean settleGreenPickup(Rule rule, int cell) {
        if (rule==null || this.bonus || !completionActive() || this.completionScene.phase>=2
                || this.runtimeCamera==null || this.style[rule.point]!=0
                || this.routes[rule.point].length!=1) {
            return false;
        }
        if (this.white!=null) {
            OriginalWhiteOccupancy.Item item=this.white.slots.get(cell);
            if (item==null || item.owner!=rule || item.type!=OriginalWhiteOccupancy.RULE) return false;
        }
        int type=tile(cell);
        if (type>=24 || type==8 || type==9) return false;
        // SIS 267dc runs 37fc4 (TTL decrement) before moving the head.
        // The Java cinematic update counter advances after the mover.
        if (settlementTimedPickupScaleQ12(rule,1)==0) return true;
        if (settlementPickupAge(rule)<0) {
            this.settlementPickups.put(rule,new SettlementPickup(rule.pickupBorn,this.ticks));
            this.pickupRetirements.addSettlementGreen(cell,OriginalEnergyPose.angle(pickupVisualAge(rule)));
        }
        return true;
    }

    private void settleGreenPickupAt(int cell) {
        if (!this.bonus && completionActive() && this.completionScene.phase<2) {
            settleGreenPickup(active(cell),cell);
        }
    }
    private int pickupWorldUpdates;
    final int[] pools;
    int power;
    private final int[] presentationBody;
    private int presentationBodyHead;
    private int presentationBodySize;
    int presentationHardWallTick;
    int presentationLegFrom;
    private int previousCommittedHead;
    int progress;
    int queue;
    int queueOwner;
    private boolean queueTouchFinished;
    final int rawMode;
    private final boolean[] repeatFinished;
    private final int[] repeatOwner;
    private final int[] repeatTurn;
    private final boolean[] repeatPhysicalTurn;
    private int repeats;
    OriginalRespawnTimeline respawn;
    final Random rng;
    int[][] routes;
    final ArrayList<Rule> rules;
    RuntimeCamera runtimeCamera;
    int score;
    int second;
    int secondOwner;
    private boolean secondTouchFinished;
    float shield;
    SisEffects sisFX;
    final Audio sound;
    final int spawn;
    float speed;
    final int startDir;
    int[] style;
    final int target;
    int targetQ;
    int ticks;
    final int[] tier;
    float time;
    boolean timedOut;
    float toast;
    boolean training;
    int turnEvents;
    int units;
    float visualClock;
    boolean wait;
    private OriginalWhiteOccupancy white;
    final OriginalWordHud wordHud;
    static final int TURN_NONE = 0;
    static final int[] VALUE = {5, 200, 5, 200, 5, 100, 100, 100, TURN_NONE, 5, TURN_NONE, TURN_NONE, 5};

    interface Audio {
        void play(String str);

        default void stop(String str) {
        }
    }

    static final class Rule {
        int amount;
        float deadline;
        int hits;
        int id;
        int initial;
        char mode;
        boolean on;
        int pickupBorn;
        int point;
        int progress;
        String to;

        Rule() {
        }
    }

    boolean nativeOpeningRespawnWorld() {
        return this.respawn != null && this.respawn.state == 5 && this.respawn.phase != 0 && this.death.state == 3 && this.lives > 0;
    }

    OriginalLiveOpeningBody nativeOpeningBody() {
        return this.nativeOpeningTrial;
    }

    void enableNativeOpeningBodyTrial() {
        if (this.runtimeCamera != null || this.ticks != 0 || !this.wait || this.nativeOpeningTrial != null) {
            throw new IllegalStateException("trial must be selected before the first frame");
        }
        this.nativeOpeningTrial = new OriginalLiveOpeningBody(this);
        this.launching = false;
    }

    // L15 is the witnessed ordinary mode-3 campaign. Do not make every
    // bounded chart eligible by analogy. Other opening and test routes stay put.
    boolean supportsAuditedMode3Settlement() {
        return "level-15".equals(this.levelName) && this.rawMode==3 && this.dirs==4
                && this.n==32 && this.doubleSided && this.levelCamera==6
                && this.spawn==769 && this.limit==115 && this.target==3800
                && !this.bonus && !this.training && !this.ending
                && this.ordinaryCompletionEnabled;
    }

    void enableAuditedTimedMode3Settlement() {
        if (!supportsAuditedMode3Settlement() || this.l26HeldTrial!=null || this.l07CompletionTrial!=null)
            throw new IllegalStateException("unverified timed mode-3 settlement");
        enableAuditedSquareOpeningTrial();
        this.l26HeldTrial=new L26HeldTrial();
        this.auditedTimedSquareSettlement=true;
    }

    // New three-board comparison only. Ordinary launcher and script paths do not call this.
    void enableAuditedSquareOpeningTrial() {
        if (this.runtimeCamera != null || this.ticks != 0 || !this.wait || this.respawn != null
                || this.nativeOpeningTrial != null) throw new IllegalStateException("select square trial before first frame");
        this.nativeOpeningTrial = new OriginalLiveOpeningBody(this, true);
        this.launching = false;
    }

    boolean settlementBreaksSoftWalls() {
        // SIS states 6 and 15 share 2994c. Their phase-2 transition sets
        // actor +0x1508/+0x1509 before the world update (29c44..29c5c).
        // Keep the native bonus actor's existing colored-phase impacts.
        return completionActive() && (!this.bonus
                || this.nativeBonusSettlementEnabled() && this.completionScene.phase >= 2);
    }

    void shatterSoftWall(int cell) {
        if (tile(cell) != 0) return;
        // SIS 3a7c0 clears just the hit tile (including its face) and
        // activates the wall explosion even while impact sound is disabled.
        this.map[cell] = 0;
        effect(cell, TURN_HOLE);
    }

    void breakSettlementSoftWall(int i) {
        // SIS 26bf8 disables length loss, not the 42e68 wall effect.
        if (this.completionScene.phase<2) {
            this.sound.play("break_wall3_2");
            if (this.shield <= 0.0f) {
                // The original still flinches and slows on an unshielded impact.
                this.currentQ=2048;
                this.flash=8;
                this.hitTint=8f/60;
            }
        }
        // 29c4c sets the silent impact flag before the first line-mode world tick.
        shatterSoftWall(i);
    }

    void nativeOpeningTrialWall(int i, boolean z) {
        this.sound.play(z ? "solid_wall4_2" : "break_wall3_2");
        if(this.l07CompletionTrial!=null && completionActive()) {
            // 26bf8→46528 clears body+0x1520; 42e90 bypasses length loss.
            this.currentQ=2048;
            this.flash=8;
            this.hitTint=8f/60;
        } else if (this.nativeBonusSettlementEnabled()) {
            float previousInvulnerability=this.invulnerable;
            this.invulnerable=0;
            hit(z ? 16 : TURN_OUTSIDE);
            this.invulnerable=previousInvulnerability;
            startNativeBonusWallBurst();
        } else hit(z ? 16 : TURN_OUTSIDE);
        if (z || dying()) {
            return;
        }
        shatterSoftWall(i);
    }

    private void startNativeBonusWallBurst() {
        if (this.death.state != OriginalDeathFlow.SHRINK) return;
        // The bonus actor advances the explosion directly, not the ordinary
        // per-update shrink state. Native impacts arm it on this callback.
        this.currentQ=4096;
        this.units=OriginalDeathFlow.shrinkLength(this.units);
        this.energy=this.units;
        this.death.startExplosion();
        this.death.advanceExplosion();
        this.sound.play("die2_1");
    }

    void nativeOpeningTrialExhaustedHardWall() {
        die();
        if (!dying()) return;
        this.currentQ=4096;
        if (this.nativeBonusSettlementEnabled()) startNativeBonusWallBurst();
    }

    void nativeOpeningTrialTarget(int i) {
        updateReservedSpeed(i);
        settleGreenPickupAt(i);
    }

    void nativeOpeningTrialVisit() throws NumberFormatException {
        visitReservedCell(!nativeRecordedTimedOpening());
    }

    void nativeOpeningTrialCells(int i, int i2) {
        this.head = i2;
        this.previousCommittedHead = i;
        if (face(i) != face(i2)) {
            i = -1;
        }
        this.presentationLegFrom = i;
    }

    boolean livePlayStatus() {
        return !training && !ending && !wait && !done && !over && !dying() && respawn==null;
    }

    boolean completionActive() {
        return this.completionScene != null && this.completionScene.active();
    }

    int pickupVisualAge(Rule rule) {
        return (this.pickupWorldUpdates - rule.pickupBorn) + TURN_HOLE;
    }

    int pickupVisualAge(Drop drop) {
        return (this.pickupWorldUpdates - drop.pickupBorn) + TURN_HOLE;
    }

    static class Drop {
        int pickupBorn;
        int pos;
        int ttl;
        int type;

        Drop() {
        }
    }

    boolean respawnHidesSnake() {
        return this.death.bareExplosion() && (this.respawn == null || this.respawn.state != 5 || this.respawn.phase == 0);
    }

    boolean dying() {
        return this.death.active();
    }

    Game(InputStream inputStream, InputStream inputStream2, String str, Audio audio) throws IOException {
        this(inputStream, inputStream2, str, audio, new Random());
    }

    Game(InputStream inputStream, InputStream inputStream2, String str, Audio audio, Random random) throws IOException, NumberFormatException {
        int i;
        this.rules = new ArrayList<>();
        this.foes = new ArrayList<>();
        this.tier = new int[4];
        this.pools = new int[32];
        this.levelCamera = 7;
        this.curvedWallFrom = -1;
        this.curvedWallTo = -1;
        this.presentationHardWallTick = -100;
        this.pickupRetirements = new OriginalPickupRetirement();
        this.drops = new ArrayList<>();
        this.body = new int[256];
        this.fx = new int[32];
        this.fxType = new int[32];
        this.fxColor = new int[32];
        this.fxTime = new float[32];
        this.fxDuration = new float[32];
        this.goal = 4;
        this.lives = 3;
        this.multi = TURN_HOLE;
        this.nameId = 353;
        this.queueOwner = -1;
        this.secondOwner = -1;
        this.repeatOwner = new int[TURN_OUTSIDE];
        this.repeatFinished = new boolean[this.repeatOwner.length];
        this.repeatTurn = new int[this.repeatOwner.length];
        this.repeatPhysicalTurn = new boolean[this.repeatOwner.length];
        this.death = new OriginalDeathFlow();
        this.energy = 100.0f;
        this.fuel = 100.0f;
        this.previousCommittedHead = -1;
        this.presentationLegFrom = -1;
        this.presentationBody = new int[18];
        this.wordHud = new OriginalWordHud();
        this.rng = random;
        this.sound = audio;
        this.levelName = str;
        this.bonus = str.startsWith("bonus");
        this.training = str.startsWith("intro");
        this.ending = str.equals("level-37");
        DataInputStream dataInputStream = new DataInputStream(new BufferedInputStream(inputStream));
        try {
            this.n = dataInputStream.readUnsignedShort();
            this.area = this.n * this.n;
            this.spawn = dataInputStream.readUnsignedShort();
            this.dirs = dataInputStream.readUnsignedShort() * TURN_OUTSIDE;
            this.limit = dataInputStream.readUnsignedShort();
            this.target = Math.max(TURN_HOLE, dataInputStream.readUnsignedShort());
            this.base = dataInputStream.readUnsignedShort();
            int unsignedShort = dataInputStream.readUnsignedShort();
            int i2 = this.dirs;
            if (i2 == 4) {
                if (unsignedShort == TURN_HOLE) {
                    i = TURN_HOLE;
                } else if (unsignedShort == TURN_OUTSIDE) {
                    i = 3;
                } else {
                    i = unsignedShort == 8 ? TURN_NONE : TURN_OUTSIDE;
                }
            } else if (unsignedShort == 130) {
                i = TURN_NONE;
            } else if (unsignedShort == 132) {
                i = TURN_HOLE;
            } else if (unsignedShort == 131) {
                i = TURN_OUTSIDE;
            } else if (unsignedShort == 133) {
                i = 4;
            } else {
                i = unsignedShort == 134 ? 5 : 3;
            }
            this.startDir = (i + (this.spawn / this.area == 0 ? this.dirs / TURN_OUTSIDE : TURN_NONE)) % this.dirs;
            for (int i3 = TURN_NONE; i3 < 4; i3 += TURN_HOLE) {
                this.tier[i3] = dataInputStream.readUnsignedShort();
            }
            this.pathAward = dataInputStream.readUnsignedShort();
            for (int i4 = TURN_NONE; i4 < 32; i4 += TURN_HOLE) {
                this.pools[i4] = dataInputStream.readUnsignedByte();
            }
            this.neutral = (int) (((((long) this.base * 4096L * 26214L) >> 18) * 52428L) >> 18);
            this.map = new byte[this.area * TURN_OUTSIDE];
            dataInputStream.readFully(this.map);
            int unsignedShort2 = dataInputStream.readUnsignedShort();
            this.routes = new int[unsignedShort2][];
            this.style = new int[unsignedShort2];
            this.override = new int[unsignedShort2];
            Arrays.fill(this.override, -1);
            for (int i5 = TURN_NONE; i5 < unsignedShort2; i5 += TURN_HOLE) {
                int[][] iArr = this.routes;
                int unsignedShort3 = dataInputStream.readUnsignedShort();
                int[] iArr2 = new int[unsignedShort3];
                iArr[i5] = iArr2;
                for (int i6 = TURN_NONE; i6 < unsignedShort3; i6 += TURN_HOLE) {
                    iArr2[i6] = dataInputStream.readUnsignedShort();
                }
                int iTile = tile(iArr2[TURN_NONE]);
                if (iTile == 8 || iTile == 9) {
                    this.foes.add(Integer.valueOf(iArr2[TURN_NONE]));
                }
            }
            this.colors = new int[this.area * TURN_OUTSIDE];
            for (int i7 = TURN_NONE; i7 < this.colors.length; i7 += TURN_HOLE) {
                this.colors[i7] = (dataInputStream.readUnsignedByte() << 16) | (dataInputStream.readUnsignedByte() << 8) | dataInputStream.readUnsignedByte();
            }
            this.rawMode = dataInputStream.readUnsignedByte();
            this.doubleSided = dataInputStream.readUnsignedByte() != 0;
            dataInputStream.close();
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream2, "UTF-8"));
            while (true) {
                try {
                    String line = bufferedReader.readLine();
                    if (line == null) {
                        break;
                    }
                    String strReplaceAll = line.replaceAll("\\s+", "").replaceAll(";.*", "");
                    if (strReplaceAll.startsWith("n:0x")) {
                        this.nameId = Integer.decode(strReplaceAll.substring(TURN_OUTSIDE)).intValue() & 4095;
                    }
                    // SIS 0x3c938 reads each T1..T9 independently.
                    if(training && strReplaceAll.length()>5 && strReplaceAll.startsWith(":0x",2)
                            && (strReplaceAll.charAt(0)=='T' || strReplaceAll.charAt(0)=='t')) {
                        int slot=strReplaceAll.charAt(1)-'1';
                        if(slot>=0 && slot<hintIds.length)
                            hintIds[slot]=Integer.decode(strReplaceAll.substring(3)) & 4095;
                    }
                    if (strReplaceAll.startsWith("p:") || strReplaceAll.startsWith("s:")) {
                        String[] strArrSplit = strReplaceAll.substring(TURN_OUTSIDE).split(",");
                        (strReplaceAll.charAt(TURN_NONE) == 'p' ? this.style : this.override)[Integer.parseInt(strArrSplit[TURN_NONE])] = Integer.parseInt(strArrSplit[TURN_HOLE]);
                    }
                    if (!strReplaceAll.isEmpty() && Character.isDigit(strReplaceAll.charAt(TURN_NONE))) {
                        String[] strArrSplit2 = strReplaceAll.replace(",s0", ",s,0").split(",");
                        if (strArrSplit2.length >= 6) {
                            Rule rule = new Rule();
                            rule.id = Integer.parseInt(strArrSplit2[TURN_NONE]);
                            rule.point = strArrSplit2[TURN_HOLE].equals("x") ? -1 : Integer.parseInt(strArrSplit2[TURN_HOLE]);
                            rule.initial = Integer.parseInt(strArrSplit2[TURN_OUTSIDE]);
                            rule.to = strArrSplit2[3];
                            rule.mode = strArrSplit2[4].charAt(TURN_NONE);
                            rule.amount = Integer.parseInt(strArrSplit2[5]);
                            if (rule.point >= this.routes.length) {
                                rule.point = -1;
                            }
                            this.rules.add(rule);
                        }
                    }
                } finally {
                }
            }
            bufferedReader.close();
            Iterator<Rule> it = this.rules.iterator();
            while (it.hasNext()) {
                Rule next = it.next();
                if (next.initial == TURN_HOLE) {
                    activate(next, TURN_NONE);
                }
            }
            if (this.rules.isEmpty()) {
                for (int i8 = TURN_NONE; i8 < this.routes.length; i8 += TURN_HOLE) {
                    Rule rule2 = new Rule();
                    rule2.point = i8;
                    rule2.to = "x";
                    rule2.on = true;
                    this.rules.add(rule2);
                }
            }
            this.time = this.limit;
            reset();
            refreshDrops(true);
        } finally {
        }
    }

    int idx(int i, int i2, int i3) {
        return (i3 * this.area) + ((((i2 % this.n) + this.n) % this.n) * this.n) + (((i % this.n) + this.n) % this.n);
    }

    boolean edgeMode() {
        return this.doubleSided && !this.training && (this.rawMode == 3 || this.rawMode == 7);
    }

    boolean onMap(int i) {
        return i >= 0 && i < this.area * TURN_OUTSIDE;
    }

    private int edgeSpan() {
        return this.n + TURN_OUTSIDE;
    }

    private int edgeArea() {
        return edgeSpan() * edgeSpan();
    }

    int coordinate(int i, int i2, int i3) {
        if (i >= 0 && i2 >= 0 && i < this.n && i2 < this.n) {
            return (i3 * this.area) + (i2 * this.n) + i;
        }
        if (!edgeMode() || i < -1 || i2 < -1 || i > this.n || i2 > this.n || i3 < 0 || i3 > TURN_HOLE) {
            throw new IllegalArgumentException("coordinate outside the native edge apron");
        }
        return (this.area * TURN_OUTSIDE) + (i3 * edgeArea()) + ((i2 + TURN_HOLE) * edgeSpan()) + i + TURN_HOLE;
    }

    int face(int i) {
        int iEdgeArea;
        if (onMap(i)) {
            iEdgeArea = this.area;
        } else {
            i -= this.area * TURN_OUTSIDE;
            iEdgeArea = edgeArea();
        }
        return i / iEdgeArea;
    }

    int gridX(int i) {
        return onMap(i) ? i % this.n : (((i - (this.area * TURN_OUTSIDE)) % edgeArea()) % edgeSpan()) - 1;
    }

    int gridZ(int i) {
        return onMap(i) ? (i % this.area) / this.n : (((i - (this.area * TURN_OUTSIDE)) % edgeArea()) / edgeSpan()) - 1;
    }

    int tile(int i) {
        if (onMap(i)) {
            return this.map[i] - 1;
        }
        return -1;
    }

    int edgeProjectedNext(int i, int i2, int i3) {
        boolean z = this.rawMode == 7 && this.dirs == 6 && face(i) == 0;
        int iFace = z ? TURN_HOLE : face(i);
        int[] iArr = this.dirs == 4 ? OriginalSignedEdgeStep.S_CANON : OriginalSignedEdgeStep.H_CANON;
        int iFloorMod = Math.floorMod(i2 + (iFace == 0 ? this.dirs / TURN_OUTSIDE : TURN_NONE), this.dirs);
        OriginalSignedEdgeStep.Step step = OriginalSignedEdgeStep.step(this.rawMode, this.dirs == 6, this.n, this.n, new OriginalSignedEdgeStep.Pos(gridX(i), gridZ(i), iFace), -1, iArr[Math.floorMod(i3 + (iFace == 0 ? this.dirs / TURN_OUTSIDE : TURN_NONE), this.dirs)], iArr[iFloorMod], false);
        int iFace2 = step.target().face();
        int iX = step.target().x();
        int iZ = step.target().z();
        if (z) {
            iFace2 = 1 - iFace2;
        }
        return coordinate(iX, iZ, iFace2);
    }

    float gridRowSpacing() {
        return this.dirs == 6 ? 0.8659668f : 1.0f;
    }

    float gridRowOffset(int i) {
        if (this.dirs == 6) {
            return (i & TURN_HOLE) * 0.5f;
        }
        return 0.0f;
    }

    float x(int i) {
        return gridX(i) + gridRowOffset(gridZ(i));
    }

    float z(int i) {
        return gridZ(i) * gridRowSpacing();
    }

    float delta(float f, float f2) {
        return f - (Math.round(f / f2) * f2);
    }

    float dx(int i, int i2) {
        boolean zEdgeMode = edgeMode();
        float fX = x(i) - x(i2);
        return zEdgeMode ? fX : delta(fX, this.n);
    }

    float dz(int i, int i2) {
        boolean zEdgeMode = edgeMode();
        float fZ = z(i) - z(i2);
        return zEdgeMode ? fZ : delta(fZ, this.n * gridRowSpacing());
    }

    int next(int i, int i2) {
        int iGridX = gridX(i);
        int iGridZ = gridZ(i);
        int i3 = (i2 + this.dirs) % this.dirs;
        int i4 = TURN_HOLE;
        if (i3 == 0) {
            iGridX += TURN_HOLE;
        } else if (i3 == this.dirs / TURN_OUTSIDE) {
            iGridX--;
        } else {
            if (this.dirs == 6) {
                iGridX += (iGridZ & TURN_HOLE) - ((i3 == TURN_OUTSIDE || i3 == 4) ? TURN_HOLE : TURN_NONE);
            }
            if (i3 >= this.dirs / TURN_OUTSIDE) {
                i4 = -1;
            }
            iGridZ += i4;
        }
        return idx(iGridX, iGridZ, face(i));
    }

    static final class WhiteDraw {
        final int angleQ12;
        final int cell;
        final long generation;
        final int rgb444;
        final int scaleQ12;
        final int type;

        WhiteDraw(int i, int i2, int i3, int i4, long j, int i5) {
            this.cell = i;
            this.type = i2;
            this.scaleQ12 = i3;
            this.rgb444 = i4;
            this.generation = j;
            this.angleQ12 = i5;
        }
    }

    void enableOriginalWhitePreview(String str) {
        if (this.white == null) {
            this.white = new OriginalWhiteOccupancy(this, str);
            this.white.reset();
        }
    }

    WhiteDraw[] whiteDrawSnapshot() {
        if (this.white == null) {
            return null;
        }
        return this.white.drawSnapshot();
    }

    int nativeRouteFloorColor(int i) {
        if (this.white == null) {
            return -1;
        }
        return this.white.floorColor(i);
    }

    boolean nativeWhiteSwitch(Rule rule) {
        return this.white != null && this.white.isSwitch(rule);
    }

    private void resetPresentationBody(int i) {
        this.presentationBodyHead = TURN_NONE;
        this.presentationBodySize = TURN_HOLE;
        this.presentationBody[TURN_NONE] = i;
    }

    int presentationBodyCell(int i) {
        if (i < 0 || i >= this.presentationBodySize) {
            return -1;
        }
        return this.presentationBody[((this.presentationBodyHead + this.presentationBody.length) - i) % this.presentationBody.length];
    }

    private boolean adjacentPresentationCells(int i, int i2) {
        if (!onMap(i) || !onMap(i2) || face(i) != face(i2) || gap(i) || gap(i2)) {
            return false;
        }
        int iAbs = Math.abs(gridX(i) - gridX(i2));
        int iAbs2 = Math.abs(gridZ(i) - gridZ(i2));
        if (this.dirs == 4) {
            return (this.rawMode == TURN_OUTSIDE || this.rawMode == 7) && iAbs + iAbs2 == TURN_HOLE;
        }
        if (this.rawMode != 7 || this.dirs != 6) {
            return false;
        }
        if (iAbs2 == 0) {
            if (iAbs != TURN_HOLE) {
                return false;
            }
        } else if (iAbs2 != TURN_HOLE || Math.abs(dx(i, i2)) != 0.5f) {
            return false;
        }
        return true;
    }

    private void recordPresentationBody(int i, int i2) {
        if (presentationBodyCell(TURN_NONE) != i || !adjacentPresentationCells(i, i2)) {
            resetPresentationBody(i2);
            return;
        }
        this.presentationBodyHead = (this.presentationBodyHead + TURN_HOLE) % this.presentationBody.length;
        this.presentationBody[this.presentationBodyHead] = i2;
        this.presentationBodySize = Math.min(this.presentationBodySize + TURN_HOLE, this.presentationBody.length);
    }

    int curvedPresentationLength() {
        if (this.rawMode != 7 || this.length < TURN_OUTSIDE || this.presentationBodySize < this.length || this.presentationLegFrom != this.body[TURN_HOLE] || this.head != presentationBodyCell(TURN_NONE)) {
            return TURN_NONE;
        }
        for (int i = TURN_NONE; i < this.length; i += TURN_HOLE) {
            if (this.body[i] != presentationBodyCell(i)) {
                return TURN_NONE;
            }
        }
        return this.presentationBodySize;
    }

    void reset() {
        seekerBodyHitTick=-1;
        detachedTail=null;
        recapAttemptElapsedNs=0;
        recapCompletedAttemptSeconds=-1;
        SisEffects.reset(this);
        this.wordHud.clearAnimation();
        this.pickupRetirements.reset();
        this.settlementPickups.clear();
        this.previousCommittedHead = -1;
        this.presentationLegFrom = -1;
        this.head = this.spawn;
        resetPresentationBody(this.head);
        this.length = TURN_HOLE;
        this.units = 5;
        this.launchingGrowth = true;
        this.grow = TURN_NONE;
        this.fill = false;
        this.goal = 4;
        this.currentQ = 4096;
        this.targetQ = this.neutral;
        this.ticks = TURN_NONE;
        this.presentationHardWallTick = -100;
        this.curvedWallTo = -1;
        this.curvedWallFrom = -1;
        this.body[TURN_NONE] = this.head;
        this.energy = this.units;
        this.fuel = 100.0f;
        clearTurns();
        this.lastTurnHeading = TURN_NONE;
        this.lastRelativeTurn = TURN_NONE;
        this.forcedTurnEvents = TURN_NONE;
        this.turnEvents = TURN_NONE;
        this.lastTurnSuppression = TURN_NONE;
        this.shield = 0.0f;
        this.invulnerable = 0.3f;
        this.heading = this.startDir;
        int next = this.head;
        for (int i = TURN_HOLE; i < TURN_OUTSIDE; i += TURN_HOLE) {
            next = next(next, this.heading + (this.dirs / TURN_OUTSIDE));
            if (wall(next) || gap(next)) {
                break;
            }
            int[] iArr = this.body;
            int i2 = this.length;
            this.length = i2 + TURN_HOLE;
            iArr[i2] = next;
        }
        this.angle = this.heading * stepAngle();
        this.frac = 1.0f;
        this.peek = 0.0f;
        this.flip = 0.0f;
        this.launching = true;
        this.wait = true;
        this.automaticStartPending = true;
        this.brake = false;
        this.boost = false;
        if (this.white != null) {
            this.white.reset();
        }
    }

    float stepAngle() {
        return (float) (6.283185307179586d / this.dirs);
    }

    boolean wall(int i) {
        return tile(i) == 0 || tile(i) == TURN_HOLE;
    }

    boolean solid(int i) {
        return tile(i) == TURN_HOLE;
    }

    boolean gap(int i) {
        return onMap(i) && (tile(i) == 7 || tile((i + this.area) % (this.area * TURN_OUTSIDE)) == 7);
    }

    int landing(int i, int i2) {
        return (this.training || gap(i) || !gap(i2)) ? i2 : (i2 + this.area) % (this.area * TURN_OUTSIDE);
    }

    void activate(Rule rule, int i) throws NumberFormatException {
        if (i <= 30 && rule.initial != TURN_OUTSIDE) {
            if (rule.mode == 'a') {
                int i2 = rule.hits + TURN_HOLE;
                rule.hits = i2;
                if (i2 < rule.amount) {
                    return;
                }
            }
            rule.hits = TURN_NONE;
            rule.progress = TURN_NONE;
            rule.on = true;
            rule.deadline = this.clock + rule.amount;
            this.settlementPickups.remove(rule);
            rule.pickupBorn = this.pickupWorldUpdates;
            if (this.white != null) {
                this.white.rule(rule, true);
            }
            if (rule.point >= 0 || rule.mode == 't') {
                return;
            }
            fire(rule, i + TURN_HOLE);
        }
    }

    void fire(Rule rule, int i) throws NumberFormatException {
        rule.on = false;
        rule.progress = TURN_NONE;
        if (this.white != null) {
            this.white.rule(rule, false);
        }
        if (i > 30 || rule.to.equals("x") || rule.to.isEmpty()) {
            return;
        }
        String[] strArrSplit = rule.to.replaceAll("[^0-9:]", "").split(":");
        if (strArrSplit.length == 0) {
            return;
        }
        int iNextInt = rule.to.startsWith("|") ? this.rng.nextInt(strArrSplit.length) : -1;
        for (int i2 = TURN_NONE; i2 < strArrSplit.length; i2 += TURN_HOLE) {
            if ((iNextInt < 0 || iNextInt == i2) && strArrSplit[i2].length() > 0) {
                int i3 = Integer.parseInt(strArrSplit[i2]);
                Iterator<Rule> it = this.rules.iterator();
                while (it.hasNext()) {
                    Rule next = it.next();
                    if (next.id == i3) {
                        activate(next, i + TURN_HOLE);
                    }
                }
            }
        }
    }

    Rule active(int i) {
        Iterator<Rule> it = this.rules.iterator();
        while (it.hasNext()) {
            Rule next = it.next();
            if (next.on && next.point >= 0 && this.routes[next.point][next.progress] == i) {
                return next;
            }
        }
        return null;
    }

    Rule pathAt(int i) {
        Rule ruleActive = active(i);
        if (ruleActive != null) {
            return ruleActive;
        }
        Iterator<Rule> it = this.rules.iterator();
        while (it.hasNext()) {
            Rule next = it.next();
            if (next.on && next.point >= 0 && next.progress == 0) {
                int[] iArr = this.routes[next.point];
                if (iArr.length > TURN_HOLE && iArr[iArr.length - TURN_HOLE] == i) {
                    for (int i2 = TURN_NONE; i2 < iArr.length / TURN_OUTSIDE; i2 += TURN_HOLE) {
                        int i3 = iArr[i2];
                        iArr[i2] = iArr[(iArr.length - TURN_HOLE) - i2];
                        iArr[(iArr.length - TURN_HOLE) - i2] = i3;
                    }
                    return next;
                }
            }
        }
        return null;
    }

    private Rule partialEndpoint(int i, int i2) {
        if (!onMap(i) || !onMap(i2) || face(i) != face(i2) || tile(i) != 4) {
            return null;
        }
        int iTile = tile(i2);
        if (iTile != 5 && iTile != 6) {
            return null;
        }
        Iterator<Rule> it = this.rules.iterator();
        Rule rule = null;
        int i3 = TURN_NONE;
        while (it.hasNext()) {
            Rule next = it.next();
            if (next.on && next.point >= 0) {
                int[] iArr = this.routes[next.point];
                if (iArr.length != 0) {
                    int i4 = TURN_NONE;
                    int i5 = i4;
                    int i6 = i5;
                    int i7 = i6;
                    while (i4 < iArr.length) {
                        if (iArr[i4] == i) {
                            if (i4 <= 0 || i4 >= iArr.length - TURN_HOLE) {
                                i5 = TURN_HOLE;
                            } else {
                                i5 = TURN_HOLE;
                                i7 = i5;
                            }
                        }
                        if (iArr[i4] == i2) {
                            i6 = TURN_HOLE;
                        }
                        i4 += TURN_HOLE;
                    }
                    if (i5 != 0 || i6 != 0) {
                        i3 += TURN_HOLE;
                    }
                    if (next.progress == 0 && i7 != 0 && (i2 == iArr[TURN_NONE] || i2 == iArr[iArr.length - TURN_HOLE])) {
                        rule = next;
                    }
                }
            }
        }
        if (i3 == TURN_HOLE) {
            return rule;
        }
        return null;
    }

    void turn(int i) {
        turn(i, -1);
    }

    boolean turn(int i, int i2) {
        return enqueueTurn(i, i2, false);
    }

    boolean turnFromControls(int relative, int owner) {
        // In the native owner a delayed turn belongs to the face on which it
        // is consumed, not the face on which it was entered to the queue.
        boolean physical = this.nativeOpeningTrial != null;
        return owner >= 0 ? enqueueTouchTurns(relative, owner, physical, 1)
                : enqueueTurn(relative, owner, physical);
    }

    private static final int KEYBOARD_TURN_OWNER = -2;

    boolean turnFromKeyboard(int relative, int steps) {
        // A key-down is final: share the bounded FIFO, without touch cancel/edit.
        return enqueueTouchTurns(relative, KEYBOARD_TURN_OWNER,
                this.nativeOpeningTrial != null, steps, true);
    }

    boolean largeSwipeTurn(int relative, int owner) {
        return enqueueTouchTurns(relative, owner, this.nativeOpeningTrial != null, 2);
    }

    private boolean enqueueTouchTurns(int relative, int owner, boolean physical, int count) {
        return enqueueTouchTurns(relative, owner, physical, count, false);
    }

    private boolean enqueueTouchTurns(int relative, int owner, boolean physical, int count, boolean finished) {
        if (dying()) return false;
        int free=(queue==0?1:0)+(second==0?1:0)+repeatOwner.length-repeats;
        // Bound latency and never replace an accepted turn. A square hard
        // turn needs two contiguous slots or it would degrade to a soft one.
        if (count>free) return false;
        for (int j=0;j<count;j++) {
            if (queue==0) {
                queue=relative;
                queueOwner=owner;
                queuePhysicalTurn=physical;
                queueTouchFinished=finished;
            } else if (second==0) {
                second=relative;
                secondOwner=owner;
                secondPhysicalTurn=physical;
                secondTouchFinished=finished;
            } else {
                storeRepeat(repeats++,relative,owner,physical,finished);
            }
        }
        wait=false;
        return true;
    }

    private void storeRepeat(int i,int turn,int owner,boolean physical,boolean finished) {
        repeatTurn[i]=turn;
        repeatOwner[i]=owner;
        repeatPhysicalTurn[i]=physical;
        repeatFinished[i]=finished;
    }

    private boolean queuePhysicalTurn, secondPhysicalTurn;

    int nativeQueuedTurn() {
        if (!this.queuePhysicalTurn || this.nativeOpeningTrial == null) return this.queue;
        int face = bufferedTouchTurn() ? this.nativeOpeningTrial.reservationFace()
                : this.nativeOpeningTrial.sourceFace();
        return face == 0 ? -this.queue : this.queue;
    }

    // The forced geometry still wins. An Android touch waits at the head
    // until a playable cell instead of spending a turn on an automatic flip.
    // Live keyboard commands share this policy; recorded/bonus rules stay intact.
    private boolean bufferedTouchTurn() {
        return (this.queueOwner >= 0 || this.queueOwner == KEYBOARD_TURN_OWNER)
                && !this.training && !this.bonus;
    }

    private boolean enqueueTurn(int i, int i2, boolean physical) {
        if (dying()) {
            return false;
        }
        if (this.queue == 0) {
            this.queue = i;
            this.queuePhysicalTurn = physical;
            this.queueOwner = i2;
            this.queueTouchFinished = false;
        } else if (i2 >= 0 && this.queueOwner >= 0 && this.secondOwner >= 0
                && this.queue == i && this.second == i
                && this.queuePhysicalTurn == physical && this.secondPhysicalTurn == physical) {
            if (this.repeats == this.repeatOwner.length) {
                return false;
            }
            storeRepeat(this.repeats++,i,i2,physical,false);
        } else {
            this.second = i;
            this.secondPhysicalTurn = physical;
            this.secondOwner = i2;
            this.secondTouchFinished = false;
            this.repeats = TURN_NONE;
        }
        this.wait = false;
        return true;
    }

    void clearTurns() {
        this.second = TURN_NONE;
        this.queue = TURN_NONE;
        this.queuePhysicalTurn = false;
        this.secondPhysicalTurn = false;
        this.secondOwner = -1;
        this.queueOwner = -1;
        this.secondTouchFinished = false;
        this.queueTouchFinished = false;
        this.repeats = TURN_NONE;
    }

    // Only the current contact owns an unfinished slot. A reused pointer ID
    // cannot edit a released command or an already-latched native reservation.
    void editUnfinishedTouchTurn(int owner,int relative) {
        if (owner<0) return;
        if (queue!=0 && queueOwner==owner && !queueTouchFinished) {
            if (relative==0) shiftTurns(); else queue=relative;
            return;
        }
        if (second!=0 && secondOwner==owner && !secondTouchFinished) {
            if (relative==0) takeRepeatOrClearSecond(); else second=relative;
            return;
        }
        for (int i=0;i<repeats;i++) {
            if (repeatOwner[i]!=owner || repeatFinished[i]) continue;
            if (relative!=0) repeatTurn[i]=relative;
            else {
                for (int j=i+1;j<repeats;j++)
                    storeRepeat(j-1,repeatTurn[j],repeatOwner[j],repeatPhysicalTurn[j],repeatFinished[j]);
                repeats--;
            }
            return;
        }
    }

    void finishTouchPointer(int i) {
        if (i < 0) {
            return;
        }
        if (this.queueOwner == i) {
            this.queueTouchFinished = true;
        }
        if (this.secondOwner == i) {
            this.secondTouchFinished = true;
        }
        for (int i2 = TURN_NONE; i2 < this.repeats; i2 += TURN_HOLE) {
            if (this.repeatOwner[i2] == i) {
                this.repeatFinished[i2] = true;
            }
        }
    }

    void finishTouchTurns() {
        if (this.queueOwner >= 0) {
            this.queueTouchFinished = true;
        }
        if (this.secondOwner >= 0) {
            this.secondTouchFinished = true;
        }
        for (int i = TURN_NONE; i < this.repeats; i += TURN_HOLE) {
            this.repeatFinished[i] = true;
        }
    }

    void cancelTouchTurns() {
        int i = TURN_NONE;
        for (int i2 = TURN_NONE; i2 < this.repeats; i2 += TURN_HOLE) {
            if (this.repeatFinished[i2]) {
                storeRepeat(i++,repeatTurn[i2],repeatOwner[i2],repeatPhysicalTurn[i2],true);
            }
        }
        this.repeats = i;
        if (this.secondOwner >= 0 && !this.secondTouchFinished) {
            takeRepeatOrClearSecond();
        }
        if (this.queueOwner < 0 || this.queueTouchFinished) {
            return;
        }
        shiftTurns();
    }

    private void takeRepeatOrClearSecond() {
        if (this.repeats == 0) {
            this.second = TURN_NONE;
            this.secondPhysicalTurn = false;
            this.secondOwner = -1;
            this.secondTouchFinished = false;
            return;
        }
        this.second = this.repeatTurn[TURN_NONE];
        this.secondPhysicalTurn = this.repeatPhysicalTurn[TURN_NONE];
        this.secondOwner = this.repeatOwner[TURN_NONE];
        this.secondTouchFinished = this.repeatFinished[TURN_NONE];
        int i = this.repeats - TURN_HOLE;
        this.repeats = i;
        if (i != 0) {
            storeRepeat(TURN_NONE,repeatTurn[TURN_HOLE],repeatOwner[TURN_HOLE],
                    repeatPhysicalTurn[TURN_HOLE],repeatFinished[TURN_HOLE]);
        }
    }

    private void shiftTurns() {
        this.queue = this.second;
        this.queuePhysicalTurn = this.secondPhysicalTurn;
        this.queueOwner = this.secondOwner;
        this.queueTouchFinished = this.secondTouchFinished;
        takeRepeatOrClearSecond();
    }

    void say(int i) {
        if (this.nativeBonusSettlementEnabled() && i==394) this.bonusNoticeQueued=true;
        this.notice = i;
        // Slot 4 holds for 20 world ticks and then fades over 16.
        this.toast = i==389 ? 36f/HZ : 1.25f;
    }

    void effect(int i, int i2) {
        effect(i, i2, -1);
    }

    private void effect(int i, int i2, int i3) {
        int i4 = this.fxIdx;
        this.fxIdx = i4 + TURN_HOLE;
        int length = i4 % this.fx.length;
        this.fx[length] = i;
        this.fxType[length] = i2;
        this.fxColor[length] = i3;
        float[] fArr = this.fxTime;
        this.fxDuration[length] = 0.55f;
        fArr[length] = 0.55f;
    }

    void segment() {
        if (this.fill || this.grow > 0) {
            this.units = Math.min(63, this.units + TURN_HOLE);
            if (this.units == 63) {
                this.fill = false;
            }
            if (this.grow > 0) {
                this.grow -= TURN_HOLE;
            }
        } else if (this.units < 15 && this.launchingGrowth) {
            this.units += TURN_HOLE;
        }
        if (this.units >= 15) {
            this.launchingGrowth = false;
        }
        this.energy = this.units;
        this.goal = Math.max(TURN_HOLE, (this.units + 3) / 4);
    }

    void hit(int i) {
        if (dying() || this.shield > 0.0f || this.invulnerable > 0.0f) {
            return;
        }
        this.flash = 8;
        this.hitTint = 0.13333334f;
        this.invulnerable = 0.22f;
        if (this.fill) {
            this.fill = false;
            return;
        }
        if (this.units > 4) {
            i = Math.min(i, this.units - 4);
        }
        this.units -= i;
        this.energy = this.units;
        this.currentQ = 2048;
        this.goal = Math.max(TURN_HOLE, (this.units + 3) / 4);
        this.length = Math.min(this.length, this.goal);
        if (this.units < 4) {
            say(393);
            die();
        }
    }

    void die() {
        if (this.done && !(this.nativeBonusSettlementEnabled() && this.completionActive()) || this.over || !this.death.begin()) {
            return;
        }
        stopChannelPickupAudio();
        detachedTail=null;
        clearTurns();
        if (this.nativeOpeningTrial != null) {
            this.nativeOpeningTrial.clearInput();
        }
        // Before state15 the original still consumes held controls during
        // the visible burst; the handoff, not the collision, clears UI.
        if (!this.nativeBonusSettlementEnabled() || this.done) {
            this.brake = false;
            this.boost = false;
        }
        this.peek = 0.0f;
    }

    void dieFromSelfContact() {
        if (dying()) return;
        die();
        // SIS 26884 -> 268d0: the first cut belongs to the contact tick.
        if (!bonus && death.state == OriginalDeathFlow.SHRINK) advanceDeath();
    }

    private void advanceDeath() {
        if (this.death.state == OriginalDeathFlow.SHRINK) {
            this.units = OriginalDeathFlow.shrinkLength(this.units);
            // Motion has stopped. Trim the actual mesh/rim ring without
            // advancing the head or waiting for the next movement quarter.
            if (nativeOpeningTrial != null) nativeOpeningTrial.trimRetained(units);
            this.energy = this.units;
            this.goal = Math.max(TURN_HOLE, (this.units + 3) / 4);
            this.length = Math.min(this.length, this.goal);
            if (this.units > TURN_HOLE) {
                return;
            }
            this.death.startExplosion();
            this.sound.play("die2_1");
        }
        if (this.death.advanceExplosion()) {
            this.multi = TURN_HOLE;
            int i = TURN_NONE;
            this.power = TURN_NONE;
            this.lives -= TURN_HOLE;
            if (this.runtimeCamera != null) {
                i = this.runtimeCamera.chain.camera.view.f1b4;
            }
            this.respawn = new OriginalRespawnTimeline(this.lives, i);
        }
    }

    // SIS state 3 -> 5 -> 2 reloads the attempt and clears the body score
    // (0x2952c -> 0x461a4 -> 0x3d770), not the completed-stage total.
    private int scoreOnCampaignRetry() {
        return this.campaignScoring && !this.bonus && !this.training && !this.ending
                ? this.completionCampaignEntryScore : this.score;
    }

    void continueRespawnAfterLevelLoad(Game game) {
        OriginalRespawnTimeline originalRespawnTimeline = game.respawn;
        if (originalRespawnTimeline == null || originalRespawnTimeline.state != 5 || originalRespawnTimeline.phase != 0 || game.lives <= 0 || this.rng != game.rng) {
            throw new IllegalStateException("not the native same-level reload boundary");
        }
        this.score = game.scoreOnCampaignRetry();
        this.campaignScoring = game.campaignScoring;
        this.lives = game.lives;
        // SIS state 3 clears the SNAKES word on retry, but leaves NOKIA intact.
        this.letters = 0;
        this.nokia = game.nokia;
        this.gotNokia = game.gotNokia;
        this.wordHud.nokia.collected = game.wordHud.nokia.collected;
        this.ordinaryCompletionEnabled = game.ordinaryCompletionEnabled;
        this.completionCampaignEntryScore = game.completionCampaignEntryScore;
        this.nativeOpeningRespawnPending = game.nativeOpeningTrial != null && !game.nativeL07PreviewEnabled()
                && this.levelName.equals(game.levelName);
        // Same authored level, same admitted movement/render representation.
        // The loaded Game has a new body and a fresh ring, not the old dead one.
        this.nativeOpeningRespawnAudited = this.nativeOpeningRespawnPending
                && game.nativeOpeningTrial.auditedSquareRing() != null;
        if (this.nativeOpeningRespawnPending && game.recordsLiveSettlementSpeed()) {
            this.l26HeldTrial = new L26HeldTrial();
            this.auditedTimedSquareSettlement = game.auditedTimedSquareSettlement;
        }
        this.respawn = originalRespawnTimeline;
        this.death.state = 3;
        this.death.fade = game.death.fade;
    }

    private void advanceRespawn() {
        this.respawn.dispatch();
        if (this.respawn.state == 7) {
            this.over = true;
            this.respawn = null;
            this.death.reset();
            return;
        }
        if (this.respawn.resetSnake) {
            this.score = scoreOnCampaignRetry();
            reset();
            this.time = this.limit;
            this.timedOut = false;
            if (this.nativeOpeningRespawnPending) {
                this.nativeOpeningTrial = new OriginalLiveOpeningBody(this, this.nativeOpeningRespawnAudited);
                this.launching = false;
                this.nativeOpeningRespawnPending = false;
                this.nativeOpeningRespawnAudited = false;
                return;
            }
            return;
        }
        if (this.respawn.startLevelClock) {
            this.time = this.limit;
            this.respawn = null;
            this.death.reset();
        }
    }

    void use() {
        if (dying() || this.power == 0) {
            return;
        }
        if (this.power == TURN_HOLE) {
            effect(this.head, 4);
            this.shield = 7.4998403f;
            say(385);
        } else {
            if (this.power == TURN_OUTSIDE) {
                effect(this.head, 5);
                this.previousCommittedHead = -1;
                this.presentationLegFrom = -1;
                this.head = coordinate(gridX(this.head), gridZ(this.head), 1 - face(this.head));
                effect(this.head, 5);
                this.flip = 0.45f;
                say(387);
                this.sound.play("tunnel2_2");
            } else {
                effect(this.head, 6);
                int i = TURN_NONE;
                while (true) {
                    if (i >= this.area) {
                        break;
                    }
                    int iNextInt = this.rng.nextInt(this.area) + (face(this.head) * this.area);
                    if (wall(iNextInt) || gap(iNextInt)) {
                        i += TURN_HOLE;
                    } else {
                        this.head = iNextInt;
                        break;
                    }
                }
                effect(this.head, 6);
                say(388);
                this.sound.play("hyperspace2_2");
            }
            this.length = TURN_HOLE;
            this.body[TURN_NONE] = this.head;
            resetPresentationBody(this.head);
            this.invulnerable = 1.0f;
        }
        this.power = TURN_NONE;
    }

    void reward(int i) {
        this.score += this.multi * i;
        this.progress += i;
    }

    /* JADX WARN: Removed duplicated region for block: B:48:0x009f  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    void refreshDrops(boolean initial) {
    if (training || ending) return;
    for (int type = 0; type < 8; type++) {
      int i = type * 4;
      if (pools[i + 1] == 0) continue;
      int count = 0;
      for (Drop d : drops) if (d.type == type) count++;
      int want = pools[i];
      if (!initial && count >= want && count < pools[i + 1] && rng.nextInt(100) <= pools[i + 2])
        want = count + 1;
      while (count++ < Math.min(want, pools[i + 1])) {
        int selected = -1, hits = 0;
        boolean predefined = false;
        for (int p = 0; p < map.length; p++)
          if (tile(p) == 16 + type) {
            predefined = true;
            break;
          }
        for (int p = 0; p < map.length; p++) {
          if ((predefined ? tile(p) != 16 + type : tile(p) != -1 || p / area != face(head))
              || gap(p)
              || p == head) continue;
          boolean busy = false;
          for (Drop d : drops) if (d.pos == p) busy = true;
          for (int k = 1; k < length; k++) if (body[k] == p) busy = true;
          if (!busy && rng.nextInt(++hits) == 0) selected = p;
        }
        if (selected < 0) break;
        Drop d = new Drop();
        d.type = type;
        d.pos = selected;
        d.ttl = pools[i + 3] * 20;
        d.pickupBorn = pickupWorldUpdates;
        drops.add(d);
        if(white!=null)white.added(d);
      }
    }
  }

    void pickup(int i, int i2) {
        SisEffects.award(this, i2);
        reward(i2);
        this.sound.play("pickup1_2");
        switch (i) {
            case TURN_HOLE /* 1 */:
                this.fill = true;
                say(390);
                break;
            case TURN_OUTSIDE /* 2 */:
                this.fuel = Math.min(100.0f, this.fuel + 10.0f);
                say(391);
                break;
            case 3:
                this.fuel = 100.0f;
                say(392);
                break;
            case 4:
                say(386);
                break;
            case 5:
                this.power = TURN_HOLE;
                say(385);
                break;
            case 6:
                this.power = TURN_OUTSIDE;
                say(387);
                break;
            case 7:
                this.power = 3;
                say(388);
                break;
            default:
                this.grow = TURN_HOLE;
                say(389);
                break;
        }
    }

    boolean channelPickupSoundActive() {
        return this.channelPickupSound;
    }

    private void startChannelPickupAudio() {
        if (this.channelPickupSound) {
            return;
        }
        this.channelPickupSound = true;
        this.sound.play("ppath_collect3_1");
    }

    private void stopChannelPickupAudio() {
        if (this.channelPickupSound) {
            this.channelPickupSound = false;
            this.sound.stop("ppath_collect3_1");
        }
    }

    void collect(Rule rule) throws NumberFormatException {
        int i;
        int[] iArr = this.routes[rule.point];
        int i2 = iArr[rule.progress];
        int iTile = tile(i2);
        OriginalWhiteOccupancy.Item item = this.white == null ? null : this.white.slots.get(Integer.valueOf(i2));
        if (this.white == null || this.white.permitPickup(rule, i2)) {
            if (item != null && item.type == 106496 && item.owner == rule) {
                this.pickupRetirements.addPlate(item, face(i2));
            } else if (!this.training && this.runtimeCamera != null && iArr.length == TURN_HOLE && iTile >= 24 && iTile <= 34) {
                this.pickupRetirements.addLetter(i2, iTile, OriginalEnergyPose.angle(pickupVisualAge(rule)), face(i2));
            } else if ((iArr.length == TURN_HOLE || this.white == null) && !settleGreenPickup(rule,i2)) {
                effect(i2, TURN_NONE, (iArr.length != TURN_HOLE || iTile >= 24) ? -1 : OriginalPickupBurstPalette.rgb(this.style[rule.point]));
            }
            if (iArr.length > TURN_HOLE) {
                int i3 = this.tier[Math.min(3, this.units >> 4)];
                SisEffects.awardChannel(this, rule, i3);
                reward(i3);
                int i4 = rule.progress + TURN_HOLE;
                rule.progress = i4;
                if (i4 < iArr.length) {
                    startChannelPickupAudio();
                    return;
                }
                stopChannelPickupAudio();
                SisEffects.awardChannel(this, rule, this.pathAward);
                SisEffects.leaveChannel(this);
                reward(this.pathAward);
                this.multi += TURN_HOLE;
                SisEffects.finishPath(this);
                this.sound.play("ppath_comp1_3");
            } else if (iTile >= 24 && iTile <= 29) {
                this.letters |= TURN_HOLE << (iTile - 24);
                this.wordHud.hit(iTile, this.letters);
                if (this.override[rule.point] >= 0) {
                    reward(this.override[rule.point]);
                }
                this.sound.play(this.letters != 63 ? "take_lead1_1" : "word_complete1_1");
            } else if (iTile >= 30 && iTile <= 34) {
                this.wordHud.hit(iTile, this.letters);
                if (iTile - 30 == this.nokia) {
                    i = this.nokia + TURN_HOLE;
                } else {
                    i = iTile == 30 ? TURN_HOLE : TURN_NONE;
                }
                this.nokia = i;
                this.gotNokia = true;
                if (this.override[rule.point] >= 0) {
                    reward(this.override[rule.point]);
                }
                if (this.nokia == 5) {
                    this.score += 5000;
                    this.nokia = TURN_NONE;
                    this.sound.play("word_complete1_1");
                } else {
                    this.sound.play("take_lead1_1");
                }
            } else if (iTile == 35) {
                this.lives += TURN_HOLE;
                if (this.override[rule.point] >= 0) {
                    reward(this.override[rule.point]);
                }
                this.sound.play("extra_life1_1");
            } else {
                int i5 = this.style[rule.point];
                pickup(i5, this.override[rule.point] >= 0 ? this.override[rule.point] : VALUE[i5]);
            }
            fire(rule, TURN_NONE);
            Iterator<Rule> it = this.rules.iterator();
            while (it.hasNext()) {
                Rule next = it.next();
                if (next.initial == TURN_OUTSIDE && next.point == rule.point && next.to.startsWith("~")) {
                    String[] strArrSplit = next.to.substring(TURN_HOLE).split(":");
                    int length = strArrSplit.length;
                    for (int i6 = TURN_NONE; i6 < length; i6 += TURN_HOLE) {
                        String str = strArrSplit[i6];
                        if (!str.isEmpty()) {
                            Iterator<Rule> it2 = this.rules.iterator();
                            while (it2.hasNext()) {
                                Rule next2 = it2.next();
                                if (next2.id == Integer.parseInt(str)) {
                                    next2.on = false;
                                    if (this.white != null) {
                                        this.white.rule(next2, false);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    void checkCompletion() {
        if (this.done || this.over || dying() || this.training || this.ending) {
            return;
        }
        if (this.bonus) {
            if (this.nativeBonusSettlementEnabled()) {
                checkAuditedBonusFinish(false);
                return;
            }
            if (this.time > 0.0f) {
                return;
            }
        } else if (this.progress < this.target) {
            return;
        }
        this.done = true;
        freezeRecapAttemptSeconds();
        stopChannelPickupAudio();
        this.sound.play("level_complete2_1");
        if (this.ordinaryCompletionEnabled && !this.bonus && this.runtimeCamera != null) {
            this.completionScene = OrdinaryCompletionSequence.start(this.time, this.score, this.completionCampaignEntryScore, this.runtimeCamera.chain.camera.view.f1b4, this.limit);
        } else {
            this.score += ((int) Math.ceil(this.time)) * 10;
        }
    }

    private int bonusRemainingSecondsAt(int tick) {
        return this.bonusClockStart64<0 ? this.limit :
               Math.max(0,this.limit-((this.bonusAbsoluteClock64(tick)-this.bonusClockStart64)>>6));
    }

    private void checkAuditedBonusFinish(boolean finishedBurst) {
        if (this.done || this.over || this.bonusClockStart64<0 ||
            (!finishedBurst && bonusRemainingSecondsAt(this.bonusWorldTicks-1)>0)) return;
        int initialRemaining=bonusRemainingSecondsAt(this.bonusWorldTicks);
        this.time=initialRemaining;
        this.done=true;
        freezeRecapAttemptSeconds();
        stopChannelPickupAudio();
        this.completionScene=OrdinaryCompletionSequence.startBonus(this.time,this.score,
                this.completionCampaignEntryScore,this.runtimeCamera.chain.camera.view.f1b4,this.limit);
    }

    private int seekerBodyHitTick = -1;
    private DetachedSnakeTail detachedTail;
    DetachedSnakeTail detachedSnakeTail() {
        return detachedTail!=null && detachedTail.scaleQ12(ticks)>0?detachedTail:null;
    }

    // SIS 45ca8: body contact is a separate Snake Seeker capability.
    // Keep the current head collision, food-stealing and movement routes.
    void checkSnakeSeekerBodies(OriginalLiveOpeningBody motion, OriginalLiveOpeningBody.Point headPose) {
        if (foes.isEmpty() || wait || training || ending || done || over || respawn!=null
                || dying() || invulnerable>0f || seekerBodyHitTick==ticks) return;
        int sourceFace=motion==null?RuntimeCamera.precedingFace(this):motion.sourceFace();
        for (int i=0;i<foes.size();i++) {
            int cell=foes.get(i);
            if (!onMap(cell) || cell==head || face(cell)!=sourceFace || isThief(i)) continue;
            int age=motion==null?legacySeekerBodyAge(cell):motion.seekerBodyAge(cell,headPose);
            if (age<0) continue;
            if (shield>0f) {
                encounter(i); // same +200, removal and soft impact cue
                continue;
            }
            seekerBodyHitTick=ticks;
            sound.play("break_wall3_2"); // SIS audio slot 9
            if (units<=4) {
                die();
                return;
            }
            // 44c38 preserves the head-side portion, with a four-unit floor.
            int cut=Math.max(4,age);
            detachedTail=DetachedSnakeTail.capture(this,motion,cut);
            units=cut;
            energy=units;
            goal=(units+3)/4;
            length=Math.min(length,goal);
            fill=false;
            grow=0;
            flash=8;
            hitTint=8f/60;
            if (motion!=null) motion.trimRetained(units);
            return;
        }
    }

    private int legacySeekerBodyAge(int cell) {
        if (length<2) return -1;
        int x=Math.round(x(cell)*4096f), z=Math.round(z(cell)*4096f), y=face(cell)==0?-4096:4096;
        int hx=Math.round(RuntimeCamera.headX(this)*4096f), hz=Math.round(RuntimeCamera.headZ(this)*4096f);
        if (seekerDistance(this,x-hx,0,z-hz)<454) return -1;
        int cursor=Math.max(0,Math.min(3,(int)(frac*4f)));
        // The legacy mover stores committed cell legs, not the native
        // micro-ring. Sample those legs at the same quarter-cell spacing.
        for (int age=0;age<units-1;age++) {
            int q=cursor-age, leg=-Math.floorDiv(q,4), phase=Math.floorMod(q,4);
            if (leg+1>=length) break;
            int to=body[leg], from=body[leg+1];
            int px=Math.round((x(from)+dx(to,from)*phase*.25f)*4096f);
            int pz=Math.round((z(from)+dz(to,from)*phase*.25f)*4096f);
            int py=(face(from)==0?-4096:4096)
                    + (face(to)-face(from))*2048*phase;
            if (seekerDistance(this,x-px,y-py,z-pz)<=250) return age;
        }
        return -1;
    }

    // SIS topology difference 3957c + integer Q12 squares in 45bfc.
    static long seekerDistance(Game game,int dx,int dy,int dz) {
        if (!game.edgeMode()) {
            int px=game.n<<12, pz=OriginalLiveOpeningBody.chartZPeriod(game);
            dx=Math.floorMod(dx+px/2,px)-px/2;
            dz=Math.floorMod(dz+pz/2,pz)-pz/2;
        }
        return (((long)dx*dx)>>12)+(((long)dy*dy)>>12)+(((long)dz*dz)>>12);
    }

    void encounter(int i) {
        if (this.invulnerable > 0.0f || dying() || this.over) {
            return;
        }
        if (this.shield > 0.0f) {
            effect(this.foes.get(i).intValue(), 3);
            this.foes.set(i, -1);
            reward(200);
            this.sound.play("break_wall3_2");
            return;
        }
        this.sound.play("solid_wall4_2");
        hit(TURN_HOLE);
        if (this.wait || this.over || this.units > 4) {
            return;
        }
        die();
    }

    int forcedTurnReason() {
        return (!this.training && this.doubleSided && gap(this.head)) ? TURN_HOLE : (!edgeMode() || onMap(this.head)) ? TURN_NONE : TURN_OUTSIDE;
    }

    void move() throws NumberFormatException {
        move(true);
    }

    /* JADX WARN: Removed duplicated region for block: B:48:0x00ce  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void move(boolean consumeTurn) { move(consumeTurn,false); }

    private void move(boolean consumeTurn, boolean finishing) {
        this.presentationLegFrom=-1;
        if (dying()) return;
        int sourceHeading=this.heading;
        int forced=forcedTurnReason();
        if (finishing && forced==TURN_NONE && finishTurn!=0)
            heading=TouchControls.worldHeading(heading,finishTurn,face(head),dirs);
        if (consumeTurn && this.queue!=0 && (forced==TURN_NONE || !bufferedTouchTurn())) {
            this.lastTurnSuppression=forced;
            if (forced==TURN_NONE) {
                this.heading=TouchControls.worldHeading(this.heading,this.queue,face(this.head),this.dirs);
                this.turnEvents++;
                this.lastRelativeTurn=this.queue;
                this.lastTurnHeading=this.heading;
            } else this.forcedTurnEvents++;
            shiftTurns();
        }
        boolean freeFlip=!this.training && this.doubleSided;
        int candidate=edgeMode() ? edgeProjectedNext(this.head,this.heading,sourceHeading) : next(this.head,this.heading);
        if (forced==TURN_HOLE && this.previousCommittedHead>=0
                && face(this.previousCommittedHead)==face(this.head)) {
            candidate=coordinate(gridX(this.head),gridZ(this.head),1-face(this.head));
        }
        boolean across=face(candidate)!=face(this.head), curveWall=false;
        if (finishing && tile(candidate)==0 && settlementBreaksSoftWalls()) breakSettlementSoftWall(candidate);
        else if (wall(candidate)) {
            boolean hard=solid(candidate);
            if (!finishing) this.sound.play(hard?"solid_wall4_2":"break_wall3_2");
            if (hard) {
                this.presentationHardWallTick=this.ticks;
                if (this.rawMode==7) {
                    this.curvedWallTo=-1;
                    this.curvedWallFrom=-1;
                    curveWall=true;
                }
            }
            if (!finishing) hit(hard?16:TURN_OUTSIDE);
            if (this.wait || this.over || dying()) return;
            if (!hard && !finishing) {
                shatterSoftWall(candidate);
            } else {
                if (across && !finishing) return;
                for (int turn=1; turn<=this.dirs/2; turn++) {
                    int h=this.heading+turn;
                    int first=edgeMode() ? edgeProjectedNext(this.head,h,sourceHeading) : next(this.head,h);
                    if (wall(first)) h=this.heading-turn;
                    int other=edgeMode() ? edgeProjectedNext(this.head,h,sourceHeading) : next(this.head,h);
                    if (!wall(other)) {
                        this.heading=(h+this.dirs)%this.dirs;
                        across=face(other)!=face(this.head);
                        candidate=other;
                        break;
                    }
                }
                if (wall(candidate)) return;
            }
        }
        if (!finishing && !freeFlip && landing(this.head,candidate)!=candidate) {
            effect(candidate,5);
            candidate=landing(this.head,candidate);
            effect(candidate,5);
            this.flip=0.45f;
            this.sound.play("tunnel2_2");
            say(387);
        }
        for (int i=0; !finishing && i<this.length-(this.length>=this.goal?1:0); i++) {
            if (this.body[i]==candidate) { dieFromSelfContact();return; }
        }
        if (this.length<this.goal) this.length++;
        System.arraycopy(this.body,0,this.body,1,this.length-1);
        this.previousCommittedHead=this.head;
        if (!across) this.presentationLegFrom=this.head;
        if (across) {
            this.heading=OriginalHoleStep.onDestinationFace(this.heading,face(this.head),face(candidate),this.dirs);
            this.flip=0.45f;
        }
        this.body[0]=this.head=candidate;
        recordPresentationBody(this.previousCommittedHead,this.head);
        if (curveWall && !across) {
            this.curvedWallFrom=this.previousCommittedHead;
            this.curvedWallTo=this.head;
        } else if (this.rawMode==7) {
            this.curvedWallTo=-1;
            this.curvedWallFrom=-1;
        }
        if (finishing) {
            updateReservedSpeed(this.head);
            settleGreenPickupAt(this.head);
            return;
        }
        if (this.white!=null) {
            OriginalWhiteOccupancy.Item item=this.white.touch(this.previousCommittedHead,this.head);
            if (item!=null) this.pickupRetirements.addPlate(item,face(this.head));
        }
        updateReservedSpeed(this.head);
        visitReservedAfterWhite();
    }

    private void updateReservedSpeed(int i) {
        if (tile(i) != TURN_OUTSIDE) {
            if (tile(i) != 3) {
                if (this.targetQ >= this.neutral) {
                    if (this.targetQ > this.neutral) {
                        this.targetQ -= 512;
                        if (this.targetQ < 4096) {
                            this.targetQ = this.neutral;
                            return;
                        }
                        return;
                    }
                    return;
                }
                this.targetQ = Math.min(this.neutral, this.targetQ + 512);
                return;
            }
            this.targetQ = 2048;
            return;
        }
        this.targetQ = Math.min(24576, this.targetQ + 2048);
    }

    private void visitReservedCell() { visitReservedCell(true); }

    private void visitReservedCell(boolean allowCompletion) throws NumberFormatException {
        OriginalWhiteOccupancy.Item item;
        if (this.white != null && (item = this.white.touch(this.previousCommittedHead, this.head)) != null) {
            this.pickupRetirements.addPlate(item, face(this.head));
        }
        visitReservedAfterWhite(allowCompletion);
    }

    /* JADX WARN: Removed duplicated region for block: B:50:0x00be  */
    /* JADX WARN: Removed duplicated region for block: B:51:0x00c2  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void visitReservedAfterWhite() { visitReservedAfterWhite(true); }

    private void visitReservedAfterWhite(boolean allowCompletion) {
        Rule partial=partialEndpoint(this.previousCommittedHead,this.head);
        Rule path=partial==null?pathAt(this.head):null;
        for (Rule q:this.rules) {
            if (q.on && q.progress>0 && q!=path) {
                q.progress=0;
                this.multi=1;
            }
        }
        if (path!=null && this.routes[path.point].length>1) {
            collect(path);
        } else if (partial!=null) {
            int points = this.tier[Math.min(3,this.units>>4)];
            SisEffects.awardChannel(this, partial, points);
            SisEffects.leaveChannel(this);
            reward(points);
            stopChannelPickupAudio();
        } else {
            if (path!=null) collect(path);
            boolean inChannel=false;
            if (tile(this.head)==4) {
                for (Rule q:this.rules) {
                    if (!q.on || q.point<0 || this.routes[q.point].length<=1) continue;
                    for (int cell:this.routes[q.point]) {
                        if (cell==this.head) { inChannel=true;break; }
                    }
                    if (inChannel) {
                        if (path==null) {
                            int points = this.tier[Math.min(3,this.units>>4)];
                            SisEffects.awardChannel(this, q, points);
                            reward(points);
                        }
                        break;
                    }
                }
            }
            if (inChannel) startChannelPickupAudio();
            else {
                if (path==null) SisEffects.leaveChannel(this);
                stopChannelPickupAudio();
            }
        }
        for (int i=this.drops.size()-1; i>=0; i--) {
            Drop drop=this.drops.get(i);
            if (drop.pos!=this.head) continue;
            this.drops.remove(i);
            if (this.white!=null) this.white.removed(drop);
            effect(this.head,0,OriginalPickupBurstPalette.rgb(drop.type));
            pickup(drop.type,VALUE[drop.type]);
            refreshDrops(false);
            break;
        }
        for (int i=0; i<this.foes.size(); i++) {
            if (this.foes.get(i)==this.head) { encounter(i);break; }
        }
        if (!this.done && !this.training && !this.bonus && !this.ending) {
            boolean active=false;
            for (Rule q:this.rules) {
                if (q.on && (q.point<0 ||
                        (tile(this.routes[q.point][0])!=8 && tile(this.routes[q.point][0])!=9))) active=true;
            }
            if (!active && this.progress<this.target) {
                for (Rule q:this.rules) {
                    if (q.initial==1 && q.point>=0 && tile(this.routes[q.point][0])<24) activate(q,0);
                }
            }
        }
        if (allowCompletion) checkCompletion();
    }

    void seekers() throws NumberFormatException {
        for (int i = TURN_NONE; i < this.foes.size(); i += TURN_HOLE) {
            int iIntValue = this.foes.get(i).intValue();
            int i2 = this.head;
            if (iIntValue >= 0) {
                boolean zIsThief = isThief(i);
                if (iIntValue / this.area == face(this.head) || zIsThief) {
                    float f = Float.MAX_VALUE;
                    if (zIsThief) {
                        Iterator<Rule> it = this.rules.iterator();
                        float f2 = Float.MAX_VALUE;
                        while (it.hasNext()) {
                            Rule next = it.next();
                            if (next.on && next.point >= 0 && tile(this.routes[next.point][TURN_NONE]) == 15) {
                                int i3 = this.routes[next.point][TURN_NONE];
                                float fAbs = Math.abs(dx(iIntValue, i3)) + Math.abs(dz(iIntValue, i3));
                                if (fAbs < f2) {
                                    i2 = i3;
                                    f2 = fAbs;
                                }
                            }
                        }
                    }
                    int i4 = iIntValue;
                    for (int i5 = TURN_NONE; i5 < this.dirs; i5 += TURN_HOLE) {
                        int next2 = next(iIntValue, i5);
                        if (!wall(next2) && !gap(next2) && !this.foes.contains(Integer.valueOf(next2)) && (zIsThief || (active(next2) == null && tile(next2) != TURN_OUTSIDE && tile(next2) != 3))) {
                            float fAbs2 = Math.abs(dx(next2, i2)) + Math.abs(dz(next2, i2)) + (this.rng.nextFloat() * 0.6f);
                            if (fAbs2 < f) {
                                i4 = next2;
                                f = fAbs2;
                            }
                        }
                    }
                    this.foes.set(i, Integer.valueOf(i4));
                    if (i4 == this.head) {
                        encounter(i);
                    }
                    Rule ruleActive = active(i4);
                    if (zIsThief && ruleActive != null && tile(i4) == 15) {
                        fire(ruleActive, TURN_NONE);
                    }
                }
            }
        }
    }

    boolean isThief(int i) {
        int[][] iArr = this.routes;
        int length = iArr.length;
        for (int i2 = TURN_NONE; i2 < length; i2 += TURN_HOLE) {
            int[] iArr2 = iArr[i2];
            if (tile(iArr2[TURN_NONE]) == 8 || tile(iArr2[TURN_NONE]) == 9) {
                int i3 = i - 1;
                if (i == 0) {
                    return tile(iArr2[TURN_NONE]) == 8;
                }
                i = i3;
            }
        }
        return false;
    }

    void tick(){tick(false);}

    private void tick(boolean deferSpeedExpiry) {
        boolean z = false;
        for (int size = this.drops.size() - TURN_HOLE; size >= 0; size--) {
            Drop drop = this.drops.get(size);
            if (drop.ttl > 0) {
                int i = drop.ttl - TURN_HOLE;
                drop.ttl = i;
                if (i == 0) {
                    this.drops.remove(size);
                    if (this.white != null) {
                        this.white.removed(drop);
                    }
                    z = true;
                }
            }
        }
        if (z) {
            refreshDrops(false);
        }
        if (this.boost && (this.bonus || this.fuel > 0.0f)) {
            this.currentQ = Math.min(12288, this.currentQ + 512);
            if (!this.bonus) {
                this.fuel -= 1.0f;
            }
        } else {
            if (this.brake && (this.bonus || this.fuel > 0.0f)) {
                this.targetQ = 2048;
                if (!this.bonus) {
                    this.fuel = Math.max(0.0f, this.fuel - 2.0f);
                }
            }
            this.currentQ += this.currentQ >= this.targetQ ? -Math.max(250, (this.currentQ - 4096) >> 4) : 512;
        }
        if (!deferSpeedExpiry && this.fuel == 0.0f && (this.boost || this.brake)) {
            this.sound.play("boost_expired2_2");
            this.brake = false;
            this.boost = false;
        }
        int i2 = this.ticks + TURN_HOLE;
        this.ticks = i2;
        if(detachedTail!=null && detachedTail.scaleQ12(i2)==0) detachedTail=null;
        if (nativeRecordedTimedOpening()) this.nativeOpeningTrial.advanceFuelCadence();
        else if ((i2 & 7) == 0) this.fuel = Math.min(100.0f, this.fuel + 1.0f);
    }

    boolean startAfterOpening(boolean z) {
        if (!this.automaticStartPending || !z || this.done || this.over) {
            return false;
        }
        this.automaticStartPending = false;
        if (!this.wait) {
            return false;
        }
        this.wait = false;
        if (this.nativeBonusSettlementEnabled()) this.bonusClockStart64=this.bonusAbsoluteClock64(this.bonusWorldTicks);
        return true;
    }

    // Effects have a lifetime even while movement/camera interpolation is suspended.
    void advanceEffectClock(float dt) {
        visualClock += dt;
        for (int i=0; i<fxTime.length; i++)
            if (fxTime[i]>0) fxTime[i]=Math.max(0f,fxTime[i]-dt);
    }

    void advanceVisual(float f) {
        advanceEffectClock(f);
        this.toast -= f;
        this.flip = Math.max(0.0f, this.flip - f);
        this.hitTint = Math.max(0.0f, this.hitTint - f);
        this.flash = (int) Math.ceil(this.hitTint * 60.0f);
        this.angle = VisualMotion.angle(this.angle, stepAngle() * this.heading, f, 15.0f);
    }

    SisEpilogue epilogue;

    void beginSisEpilogue() {
        if (!this.ending || !"level-37".equals(this.levelName) || this.n!=32 || this.rawMode!=2
                || this.dirs!=4 || this.spawn!=1199 || this.levelCamera!=6 || this.epilogue!=null)
            return;
        this.epilogue=new SisEpilogue();
        enableNativeOpeningBodyTrial();
        this.runtimeCamera=new RuntimeCamera(this,this.levelCamera,0);
    }

    void stepRound(float delta, int selected, boolean allowStart) {
        if (this.nativeBonusSettlementEnabled()) this.bonusWorldTicks++;
        RuntimeCamera camera=this.runtimeCamera;
        if (this.epilogue!=null) {
            if (this.epilogue.finished()) return;
            // The final map has no pickups or foes. Reuse the ordinary native body’s Q14
            // integration, not a scripted translation or a second presentation-only snake.
            this.visualClock+=delta;
            if (camera.opening()) {
                this.nativeOpeningTrial.openingWorld();
                camera.advanceWorldCamera(this,0);
                if (!camera.opening()) { this.wait=false; this.epilogue.endOpening(); }
            } else {
                tick();
                this.nativeOpeningTrial.advanceSettlement(false,0);
                this.epilogue.advancePlayedWorld();
                camera.advanceEpilogueCamera(this,this.epilogue.yaw);
            }
            return;
        }
        if (completionActive()) {
            this.pickupRetirements.worldUpdate();
            if (this.l26HeldTrial != null) stepL26Settlement(delta);
            else if (this.l07CompletionTrial != null) l07SettlementWorld(delta);
            else {
                // SIS state 6 keeps the channel sweep and its plate clock running
                // while the colored settlement world moves (267dc -> 37fc4/3880c/38d88).
                // Otherwise the last live DDF tile can stay white under the snake.
                if (this.white != null) this.white.beginWorld();
                advanceFinishMotion();
                if (this.white != null) this.white.endWorld();
            }
            boolean bonusBusy=this.nativeBonusSettlementEnabled() && this.completionScene.phase==0
                    && this.completionScene.phaseTicks!=0 && this.bonusNoticeBusy.getAsBoolean();
            boolean firstPhase=this.completionScene.phase==0;
            this.completionScene.advance(this.sound,bonusBusy);
            if (this.nativeBonusSettlementEnabled() && firstPhase) {
                advanceAuditedBonusNotice();
                if (this.completionScene.phase!=0)
                    this.completionScene.freezeBonusClock(bonusRemainingSecondsAt(this.bonusWorldTicks));
            }
            if (!this.completionScene.active()) this.score=this.completionScene.totalScore;
            if (camera!=null) camera.advanceWorldCamera(this,selected);
            return;
        }
        boolean opening=camera!=null && camera.opening();
        if (this.respawn!=null) {
            OriginalRespawnTimeline round=this.respawn;
            if (opening && round.state==5 && round.phase!=0) {
                this.pickupRetirements.worldUpdate();
                openingPickupTick();
                if (this.nativeOpeningTrial!=null) this.nativeOpeningTrial.openingWorld();
                advanceOpeningCamera(camera,selected);
                advanceRespawn();
                if (this.respawn==null && !this.over && !camera.opening() && allowStart) startAfterOpening(true);
                return;
            }
            boolean deathView=round.state==10;
            worldTick(delta);
            if (deathView && camera!=null) camera.advanceDeathCamera(this,selected,round.yawOffset);
            if (this.respawn!=null && this.respawn.resetSnake) this.runtimeCamera=new RuntimeCamera(this,this.levelCamera,selected);
            else if (opening) {
                openingPickupTick();
                advanceOpeningCamera(camera,selected);
            }
            if (this.respawn==null && !this.over && camera!=null && !camera.opening() && allowStart) startAfterOpening(true);
        } else if (opening) {
            openingPickupTick();
            if (this.nativeOpeningTrial!=null) this.nativeOpeningTrial.openingWorld();
            advanceOpeningCamera(camera,selected);
            if (!camera.opening() && allowStart) startAfterOpening(true);
        } else {
            boolean wasDying=dying();
            boolean firstPlayed=camera!=null && camera.awaitingFirstPlayableWorld()
                    && !this.wait && !this.done && !this.over && !wasDying;
            worldTick(delta);
            if (this.nativeBonusSettlementEnabled()) advanceAuditedBonusNotice();
            if (firstPlayed) camera.completeFirstPlayableWorld(this,selected);
            if (camera!=null && !wasDying && dying()
                    && this.nativeOpeningTrial!=null && this.nativeOpeningTrial.onFrozenHardWallPose()) {
                // 26ad8 increments the death orientation on the same callback.
                camera.advanceDeathCamera(this,selected,(camera.chain.camera.view.f1b4+17)&4095);
            }
        }
    }

    // Keep the last live actor, reservation and trail. Only the world clock
    // moves this actor. The HUD clock and the camera cannot advance it twice.
    private void advanceFinishMotion() {
        int down=finishTurns.before(completionScene.phase);
        int turn=(down & 2)!=0 ? -1 : down & 1;
        tick();
        wordHud.advance();
        if (nativeOpeningTrial!=null) {
            int pulse=nativeOpeningTrial.sourceFace()==0 ? -turn : turn;
            nativeOpeningTrial.advanceSettlement(false,pulse);
            return;
        }
        // Legacy bounded boards retain their own fractional leg and edge rules.
        if (turn!=0) finishTurn=turn;
        for (int i=0;i<4;i++) {
            int old=(int)(frac*4);
            frac+=(currentQ>>2)/16384f;
            if ((int)(frac*4)>old) segment();
            if (frac>=1f) {
                frac-=1f;
                move(false,true);
                finishTurn=0;
            }
        }
    }

    private int finishTurn;

    private void stepL26Settlement(float delta) {
        int phase = this.completionScene.phase;
        if (phase == 2 && this.completionScene.phaseTicks == 0) this.completionScene.refreshSettlementEarned(this.score);
        if (phase == 0) this.time = Math.max(0.0f, this.time - delta);
        int newly = this.l26HeldTrial.before(phase);
        int pulse = (newly & 2) != 0 ? -1 : (newly & 1) != 0 ? 1 : 0;
        if (this.nativeOpeningTrial.sourceFace() == 0) pulse = -pulse;
        this.pickupWorldUpdates++;
        if (this.white != null) this.white.beginWorld();
        boolean controlBoost = this.boost, controlBrake = this.brake;
        try {
            this.boost = (this.l26HeldTrial.held & 4) != 0;
            this.brake = (this.l26HeldTrial.held & 32) != 0;
            tick();
        } finally {
            this.boost = controlBoost;
            this.brake = controlBrake;
        }
        if (this.nativeBonusSettlementEnabled() && this.dying()) {
            this.nativeOpeningTrial.advanceDefeatedBonusScalar(pulse);
            if (this.death.state==OriginalDeathFlow.EXPLODING) this.death.advanceExplosion();
        } else {
            this.nativeOpeningTrial.advanceSettlement(phase < 2, pulse);
        }
        this.wordHud.advance();
        if (this.white != null) this.white.endWorld();
    }

    private void l07SettlementWorld(float delta) {
        int phase=this.completionScene.phase;
        if(phase==2&&this.completionScene.phaseTicks==0)
            this.completionScene.refreshSettlementEarned(this.score);
        if(phase==0) this.time=Math.max(0f,this.time-delta);
        int pulse=this.l07CompletionTrial.before(phase,this.nativeOpeningTrial.sourceFace());
        this.pickupWorldUpdates++;
        if(this.white!=null)this.white.beginWorld();
        boolean savedBoost=this.boost,savedBrake=this.brake;
        try {
            this.l07CompletionTrial.expireEmpty(this.fuel,this.sound);
            this.boost=this.l07CompletionTrial.boost();
            this.brake=this.l07CompletionTrial.brake();
            tick(true);
        } finally {
            this.boost=savedBoost;
            this.brake=savedBrake;
        }
        this.nativeOpeningTrial.advanceSettlement(phase<2,pulse);
        this.wordHud.advance();
        if(this.white!=null)this.white.endWorld();
    }

    private void advanceOpeningCamera(RuntimeCamera runtimeCamera, int i) {
        runtimeCamera.advanceWorldCamera(this, i);
        if (runtimeCamera.opening() || !this.wait || this.bonus || this.training || this.ending) {
            return;
        }
        runtimeCamera.holdOpeningForFirstPlayableWorld();
    }

    private void openingPickupTick() {
        this.pickupWorldUpdates += TURN_HOLE;
        if (this.white != null) {
            this.white.beginWorld();
            this.white.endWorld();
        }
    }

    void worldTick(float f) throws NumberFormatException {
        if (this.respawn != null) {
            this.pickupRetirements.worldUpdate();
            advanceRespawn();
            return;
        }
        if (dying() && !this.nativeBonusSettlementEnabled()) {
            this.pickupRetirements.worldUpdate();
            advanceDeath();
            return;
        }
        if (this.done || this.over || this.wait) {
            return;
        }
        this.pickupRetirements.worldUpdate();
        this.pickupWorldUpdates += TURN_HOLE;
        if (this.white != null) {
            this.white.beginWorld();
        }
        activeWorldTick(f);
        this.wordHud.advance();
        if (this.white != null) {
            this.white.endWorld();
        }
    }

    private void activeWorldTick(float f) throws NumberFormatException {
        recapAttemptElapsedNs+=Math.max(0L,Math.round((double)f*1_000_000_000.0));
        this.clock += f;
        if (this.launching) {
            this.launching = false;
            Rule ruleActive = active(this.head);
            if (ruleActive != null && tile(this.head) == 15) {
                collect(ruleActive);
            }
        }
        Iterator<Rule> it = this.rules.iterator();
        while (it.hasNext()) {
            Rule next = it.next();
            if (next.on && next.mode == 't' && this.clock >= next.deadline) {
                fire(next, TURN_NONE);
            }
        }
        float f2 = this.time;
        this.time = Math.max(0.0f, this.time - f);
        boolean z = true;
        if (f2 > 0.0f && this.time <= 0.0f && !this.bonus) {
            this.timedOut = true;
            say(394);
            die();
            return;
        }
        this.shield = Math.max(0f, this.shield - f);
        this.invulnerable -= f;
        this.enemyClock += f;
        if (this.enemyClock > 0.93748003f) {
            this.enemyClock = 0.0f;
            seekers();
        }
        if (this.wait || this.over || dying()) {
            if (this.nativeBonusSettlementEnabled() && dying()) {
                this.l26HeldTrial.active(this.l26LiveSpeed);
                tick();
                this.nativeOpeningTrial.advanceDefeatedBonusScalar(0);
                boolean completed=this.death.state==OriginalDeathFlow.EXPLODING && this.death.advanceExplosion();
                checkAuditedBonusFinish(completed);
            }
            return;
        }
        int l07RawSpeed=this.l07CompletionTrial==null ? 0 : (this.boost?4:0)|(this.brake?32:0);
        tick();
        this.speed = (((this.currentQ >> TURN_OUTSIDE) * 4) * HZ) / 16384.0f;
        if (this.nativeOpeningTrial != null) {
            int playedPulse = 0;
            if (this.queue != 0 && !this.nativeOpeningTrial.inputPending()
                    && (!bufferedTouchTurn() || this.nativeOpeningTrial.reservationCanSteer())) {
                playedPulse = nativeQueuedTurn();
                this.nativeOpeningTrial.latch(playedPulse);
                shiftTurns();
            }
            if (this.l26HeldTrial != null) {
                int handed = this.nativeOpeningTrial.sourceFace() == 1 ? playedPulse : -playedPulse;
                this.l26HeldTrial.active(this.l26LiveSpeed | (handed > 0 ? 1 : handed < 0 ? 2 : 0));
            } else if(this.l07CompletionTrial!=null) {
                this.l07CompletionTrial.captureSpeed(l07RawSpeed);
                this.l07CompletionTrial.record(playedPulse,this.nativeOpeningTrial.sourceFace());
            } else if (ordinaryCompletionEnabled) {
                int turn=nativeOpeningTrial.sourceFace()==0 ? -playedPulse : playedPulse;
                finishTurns.active(turn<0 ? 2 : turn>0 ? 1 : 0);
            }
            this.nativeOpeningTrial.playWorld();
            if (this.nativeBonusSettlementEnabled()) checkAuditedBonusFinish(false);
            else checkCompletion();
            return;
        }
        int beforeTurns=turnEvents;
        if (this.frac >= 1.0f) {
            this.frac -= 1.0f;
            move(true);
            z = false;
        }
        for (int i = TURN_NONE; i < 4 && !this.wait && !this.over && !this.done && !dying(); i += TURN_HOLE) {
            int oldSegment = (int) (this.frac * 4.0f);
            this.frac += (this.currentQ >> TURN_OUTSIDE) / 16384.0f;
            int i2 = (int) (this.frac * 4.0f);
            for (int i3 = oldSegment; i3 < i2 && !this.wait && !this.over && !this.done && !dying(); i3 += TURN_HOLE) {
                segment();
                if (i3 == 3) {
                    this.frac -= 1.0f;
                    move(z);
                    z = false;
                }
            }
            checkSnakeSeekerBodies(null,null);
        }
        if (ordinaryCompletionEnabled)
            finishTurns.active(beforeTurns==turnEvents ? 0 : lastRelativeTurn<0 ? 2 : 1);
        checkCompletion();
    }
}
