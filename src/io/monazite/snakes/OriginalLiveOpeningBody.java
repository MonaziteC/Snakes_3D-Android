package io.monazite.snakes;

import io.monazite.snakes.OriginalHardWallRetry;
import java.util.Objects;
import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;

/* loaded from: classes.dex */
final class OriginalLiveOpeningBody {
    private int confirmed;
    private Point delta;
    private final int[] dirs;
    private final Game game;
    private final OriginalMode3RenderRing auditedSquareRing;
    private int headIndex;
    private int input;
    private int lastConfirmed;
    private int oldSize;
    private boolean playable;
    private Point pose;
    private int progress;
    private int quarter;
    private int raw;
    private int reservation;
    private Point start;
    private int targetRaw;
    // Native wall-free birth seed leaves its first reservation in the
    // original lift of a periodic flat chart (not the wrapped cell).
    private Point firstFlatReservationChart;
    private SignedApronRenderRing apronRing;
    private SignedTurnRenderRing sameFaceTurnRing;
    SignedTurnRenderRing sameFaceTurnRenderRing() {
        return sameFaceTurnRing!=null && playable && (apronRing==null || !apronRing.active()) && !game.wait && !game.training && !game.launching
                && !game.bonus && !game.ending && !game.dying() && !game.done && !game.over
                && game.respawn==null && game.hitTint<=0f && game.ticks-game.presentationHardWallTick>2
                ? sameFaceTurnRing : null;
    }

    SignedApronRenderRing apronRenderRing() {
        return playable && !game.done && !game.dying() && !game.over && !game.ending
                && game.respawn==null ? apronRing : null;
    }

    private final Station[] trail = new Station[64];
    private final int[] oldCommitted = new int[16];
    private int retained = 5;
    private int frozenWallResidual = -1;

    static final class Point {
        final int x;
        final int y;
        final int z;

        Point(int i, int i2, int i3) {
            this.x = i;
            this.y = i2;
            this.z = i3;
        }

        int x() {
            return this.x;
        }

        int y() {
            return this.y;
        }

        int z() {
            return this.z;
        }

        Point add(Point point) {
            return new Point(this.x + point.x, this.y + point.y, this.z + point.z);
        }

        Point scale(int i) {
            return new Point(mul(this.x, i), mul(this.y, i), mul(this.z, i));
        }

        private static int mul(int i, int i2) {
            return (int) (((long) i * (long) i2) >> 12);
        }

        Point times(int i) {
            return new Point(this.x * i, this.y * i, this.z * i);
        }
    }

    static final class Station {
        final int cell;
        final int fromFace;
        final int headingRaw;
        final Point point;
        final Point quarterDelta;
        final int slice;
        final int toFace;

        Station(int i, Point point, Point point2, int i2, int i3, int i4, int i5) {
            this.cell = i;
            this.point = point;
            this.quarterDelta = point2;
            this.headingRaw = i2;
            this.slice = i3;
            this.fromFace = i4;
            this.toFace = i5;
        }
    }

    OriginalLiveOpeningBody(Game game) {
        this(game, false);
    }

    static boolean supportsAuditedSquareOpening(Game game) {
        return game.dirs == 4 && game.doubleSided
                && !game.bonus && !game.training && !game.ending
                && (game.respawn == null || game.nativeOpeningRespawnWorld())
                && (game.rawMode == 3 && ("level-15".equals(game.levelName) || "level-16".equals(game.levelName))
                    || game.rawMode == 7 && game.n == 64 && "level-17".equals(game.levelName));
    }

    static boolean supportsAuthoredL26Opening(Game game) {
        return "level-26".equals(game.levelName) && game.rawMode == 7 && game.dirs == 4
                && game.n == 64 && game.doubleSided && game.levelCamera == 6
                && !game.bonus && !game.training && !game.ending;
    }

    OriginalLiveOpeningBody(Game game, boolean auditedSquareRequested) {
        this.game = game;
        boolean auditedSquare = auditedSquareRequested && supportsAuditedSquareOpening(game);
        if (auditedSquareRequested && !auditedSquare) throw new IllegalStateException("unverified square opening");
        boolean authoredEpilogue = game.epilogue != null && "level-37".equals(game.levelName)
                && game.rawMode == 2 && game.n == 32 && game.dirs == 4 && game.spawn==1199;
        if ((!game.bonus || game.nativeBonusSettlementEnabled()) && !game.training && (!game.ending || authoredEpilogue) && ((game.respawn == null || game.nativeOpeningRespawnWorld()) && (auditedSquare || (game.rawMode == 2 && (game.dirs == 4 || game.dirs == 6 && (game.nativeL07PreviewEnabled() || supportsAuthoredFlatOpening(game) || game.nativeBonusSettlementEnabled()))) || (game.rawMode == 7 && game.doubleSided && (game.dirs == 6 || (game.dirs == 4 && (game.nativeBonusSettlementEnabled() || supportsAuthoredL26Opening(game)))))))) {
            this.dirs = game.dirs == 4 ? OriginalSignedEdgeStep.S_CANON : OriginalSignedEdgeStep.H_CANON;
            int i = game.spawn;
            this.lastConfirmed = i;
            this.confirmed = i;
            int iFromWorld = fromWorld(game.startDir, game.face(this.confirmed));
            this.targetRaw = iFromWorld;
            this.raw = iFromWorld;
            int next = next(this.confirmed, this.raw);
            this.reservation = next(next, this.raw);
            Point pointChart = chart(next);
            Point pointChart2 = chart(this.confirmed);
            Point pointStepBetween = stepBetween(this.confirmed, next);
            boolean flatChart = game.rawMode == 2;
            if (flatChart) {
                pointChart = pointChart2.add(pointStepBetween.times(4));
            }
            int iFace = this.game.face(this.confirmed);
            int i2 = 0;
            while (i2 < 4) {
                int i3 = i2;
                this.trail[i3] = new Station(this.confirmed, pointChart2.add(pointStepBetween.times(i2)), pointStepBetween, this.raw, i2, iFace, iFace);
                i2 = i3 + 1;
            }
            this.delta = stepBetween(next, this.reservation);
            if (flatChart) {
                // Native 44078 grows the unwrapped drawing ends by full offsets
                // before shifting each quarter. Do not carry the rounded
                // four-quarter error into the first exact reservation.
                this.firstFlatReservationChart = pointChart2
                        .add(chartDelta(this.confirmed, next, 0))
                        .add(chartDelta(next, this.reservation, 0));
            }
            this.trail[4] = new Station(this.confirmed, pointChart, this.delta, this.raw, 0, this.game.face(next), this.game.face(this.reservation));
            this.headIndex = 4;
            this.auditedSquareRing = auditedSquare ? new OriginalMode3RenderRing(this.trail, this.raw) : null;
            this.pose = pointChart;
            this.start = pointChart;
            this.oldCommitted[0] = this.confirmed;
            this.oldSize = 1;
            publish();
            return;
        }
        throw new IllegalStateException("native trial admitted only on ordinary square / mode-7 hex");
    }

    static boolean supportsAuthoredFlatOpening(Game stage) {
        // Camera 6 is the witnessed ordinary intro dispatcher. Six-way
        // periodic hex needs even width to preserve odd-row phase at wrap.
        return !stage.bonus && !stage.training && !stage.ending
                && stage.rawMode == 2 && stage.levelCamera == 6
                && (stage.dirs == 4 || (stage.dirs == 6 && (stage.n & 1) == 0));
    }

    OriginalMode3RenderRing auditedSquareRing() { return this.auditedSquareRing; }

    // Presentation can look at the already-authorized movement, never run
    // a second world update. No visits, scores, input latching or counters.
    static final class DisplaySample {
        private static final long TICK_NS = OriginalWorldClock.PERIOD_NS;
        final OriginalMode3RenderRing scratch = new OriginalMode3RenderRing();
        OriginalLiveOpeningBody owner;
        OriginalMode3RenderRing ring;
        Point pose;
        int residual;
        long stamp;
    }

    void sampleDisplay(DisplaySample out, long elapsedNs) {
        Game g=this.game;
        if (elapsedNs<0 || this.auditedSquareRing==null || !this.playable ||
                g.runtimeCamera==null || g.runtimeCamera.opening() ||
                g.runtimeCamera.awaitingFirstPlayableWorld() || g.wait || g.training ||
                g.launching || g.ending || g.dying() || g.done || g.over ||
                g.respawn!=null || g.time<=1f/Game.HZ) return;
        out.owner=this; out.ring=this.auditedSquareRing; out.pose=this.pose;
        out.residual=quarterResidualQ12();
        out.stamp=(long)g.ticks*DisplaySample.TICK_NS+Math.min(elapsedNs,DisplaySample.TICK_NS);
        // Signed off-board reservations are still real, already decided
        // edge/underside segments (their station chart uses an exterior
        // cell). Interpolate that segment; do not extrapolate an unknown
        // wrap/contact/landing past its terminal station.
        if (elapsedNs==0 || Math.abs(this.delta.x)+Math.abs(this.delta.y)+Math.abs(this.delta.z)>2048)
            return;

        int q=g.currentQ;
        boolean fueled=g.bonus||g.fuel>0f;
        if (g.boost&&fueled) q=Math.min(12288,q+512);
        else {
            int target=g.brake&&fueled?2048:g.targetQ;
            q+=q>=target?-Math.max(250,(q-4096)>>4):512;
        }
        int advance=(q>>2)*4;
        // This evaluator can consume at most one future reservation.
        if(advance<=0 || advance>=16384) return;
        advance=(int)(advance*Math.min(elapsedNs,DisplaySample.TICK_NS)/DisplaySample.TICK_NS);
        if(advance==0)return;

        int phase=this.progress+advance, qr=this.quarter;
        Point nextStart=this.start, nextDelta=this.delta;
        int nextRaw=this.targetRaw;
        int nextCell=-1;
        if(phase>=16384) {
            // Follow only the same deterministic part of commit() at an
            // ordinary open landing. The outside chart forces raw forward,
            // while the inside chart accepts a pending native-domain turn.
            boolean inside=g.onMap(this.reservation);
            if(!inside) nextRaw=this.raw;
            else if(g.queue!=0&&!inputPending()) nextRaw=rotated(this.raw,g.nativeQueuedTurn());
            if((inside&&!g.gap(this.reservation))||(!inside&&g.edgeMode())) {
                int landing=next(this.reservation,nextRaw);
                int distance=Math.abs(g.gridX(landing)-g.gridX(this.reservation))+
                        Math.abs(g.gridZ(landing)-g.gridZ(this.reservation));
                boolean sameFace=g.face(landing)==g.face(this.reservation);
                // Outside the signed square apron there is no terrain/
                // collectible/RNG interaction. Its face turn is a single
                // native, coincident-coordinate edge leg.
                boolean apron=g.edgeMode() && !g.onMap(landing) &&
                        ((sameFace && distance==1) || (!inside && !sameFace && distance==0));
                if(apron || (sameFace && distance==1 && plainDisplayLanding(landing)))
                    nextCell=landing;
            }
            // Never predict a wall retry, pickup, gap or periodic chart wrap.
            if(nextCell<0) phase=16383;
        }
        if(phase==this.progress)return;
        OriginalMode3RenderRing visual=out.scratch;
        visual.copyFrom(this.auditedSquareRing);
        while(phase>=(qr+1)*4096) {
            qr++;
            visual.quarter(nextStart.add(nextDelta.times(qr)));
            if(qr==4) {
                phase-=16384; qr=0;
                nextStart=chart(this.reservation);
                nextDelta=stepBetween(this.reservation,nextCell);
                visual.reserve(nextStart,nextDelta,nextRaw,g.face(nextCell));
            }
        }
        out.residual=phase&4095;
        visual.residual(out.residual);
        out.pose=nextStart.add(nextDelta.times(qr)).add(nextDelta.scale(out.residual));
        out.ring=visual;
    }


    private boolean plainDisplayLanding(int cell) {
        Game g=this.game;
        if(!g.onMap(cell)||g.gap(cell)||g.wall(cell)||g.tile(cell)==4||g.tile(cell)==15||
                g.active(cell)!=null||g.foes.contains(cell)) return false;
        for(int i=0;i<g.drops.size();i++)if(g.drops.get(i).pos==cell)return false;
        return true;
    }

    int committedCell() {
        return this.confirmed;
    }

    int reservedCell() {
        return this.reservation;
    }

    int progressQ14() {
        return this.progress;
    }

    // Same reserved leg only; for a read-only renderer sample.
    Point turnPresentationPoint(int progressQ14) {
        int q=progressQ14>>12;
        return start.add(delta.times(q)).add(delta.scale(progressQ14&4095));
    }

    boolean continuousRenderedLeg(Point previous,int advanceQ12) {
        int x=pose.x-previous.x,z=pose.z-previous.z;
        if(pose.y!=previous.y || (x==0 && z==0) || delta.y!=0) return false;
        int span=advanceQ12+4;
        return (long)x*x+(long)z*z<=(long)span*span
                && (long)x*delta.x+(long)z*delta.z>0
                && Math.abs((long)x*delta.z-(long)z*delta.x)<=4096;
    }

    boolean auditedDisplayBentLeg() {
        if (auditedSquareRing==null || game.rawMode!=7 || delta.x==0 || delta.y!=0 || delta.z!=0 ||
                inputPending() || raw!=targetRaw || game.queue!=0 || onFrozenHardWallPose() ||
                game.ticks-game.presentationHardWallTick<=2 || game.hitTint>0f ||
                !game.onMap(confirmed) || !game.onMap(reservation) || sourceFace()!=reservedFace()) return false;
        Station prior=station(1);
        return prior!=null && prior.headingRaw==raw
                && prior.fromFace==sourceFace() && prior.toFace==sourceFace();
    }


    int headingRaw() {
        return this.raw;
    }

    int pendingRaw() {
        return this.targetRaw;
    }

    int ringCursor() {
        return this.headIndex;
    }

    int retained() {
        return this.retained;
    }

    boolean onFrozenHardWallPose() {
        return this.frozenWallResidual >= 0;
    }

    int quarterResidualQ12() {
        return onFrozenHardWallPose() ? this.frozenWallResidual : this.progress & 4095;
    }

    int presentationHeading(Station station) {
        return world(station.headingRaw, station.toFace);
    }

    int sourceFace() {
        return this.game.face(this.confirmed);
    }

    int reservedFace() {
        return this.game.face(this.reservation);
    }

    Point pose() {
        return this.pose;
    }

    int[] poseQ12() {
        return new int[]{this.pose.x, this.pose.y, this.pose.z};
    }

    Station station(int i) {
        if (i < 0 || i >= this.retained) {
            throw new IndexOutOfBoundsException(i);
        }
        return this.trail[(this.headIndex - i) & 63];
    }

    private Point chart(int i) {
        int iGridZ = this.game.gridZ(i);
        return new Point((this.game.gridX(i) << 12) + (this.game.dirs == 6 ? (iGridZ & 1) * 2048 : 0), this.game.face(i) == 0 ? -4096 : 4096, iGridZ * (this.game.dirs == 6 ? 3547 : 4096));
    }

    static int chartZPeriod(Game game) {
        return game.n * (game.dirs == 6 ? 3547 : 4096);
    }

    private Point stepBetween(int i, int i2) {
        return chartDelta(i, i2, 2);
    }

    private Point chartDelta(int i, int i2, int shift) {
        Point pointChart = chart(i);
        Point pointChart2 = chart(i2);
        int i3 = pointChart2.x - pointChart.x;
        int i4 = pointChart2.z - pointChart.z;
        if (!this.game.edgeMode()) {
            int i5 = this.game.n << 12;
            int i6 = i5 / 2;
            if (i3 > i6) {
                i3 -= i5;
            } else if (i3 < (-i5) / 2) {
                i3 += i5;
            }
            // A wrapped hex row is 3547 Q12, not one square chart unit.
            int zPeriod = chartZPeriod(this.game);
            if (i4 > zPeriod / 2) {
                i4 -= zPeriod;
            } else if (i4 < (-zPeriod) / 2) {
                i4 += zPeriod;
            }
        }
        return new Point(i3 >> shift, (pointChart2.y - pointChart.y) >> shift, i4 >> shift);
    }

    private int dirIndex(int i) {
        for (int i2 = 0; i2 < this.dirs.length; i2++) {
            if (this.dirs[i2] == i) {
                return i2;
            }
        }
        throw new IllegalStateException("invalid heading");
    }

    private int fromWorld(int i, int i2) {
        return this.dirs[Math.floorMod(i + (i2 == 0 ? this.dirs.length / 2 : 0), this.dirs.length)];
    }

    private int world(int i, int i2) {
        return Math.floorMod(dirIndex(i) + (i2 == 0 ? this.dirs.length / 2 : 0), this.dirs.length);
    }

    private int rotated(int i, int i2) {
        return this.dirs[Math.floorMod(dirIndex(i) + i2, this.dirs.length)];
    }

    private int next(int i, int i2) {
        int iWorld = world(i2, this.game.face(i));
        return this.game.edgeMode() ? this.game.edgeProjectedNext(i, iWorld, iWorld) : this.game.next(i, iWorld);
    }

    boolean reservationCanSteer() {
        return !this.game.gap(this.reservation) && this.game.onMap(this.reservation);
    }

    int reservationFace() {
        return this.game.face(this.reservation);
    }

    void latch(int i) {
        if (i == 0 || this.input != 0) {
            throw new IllegalStateException("latch once per reservation");
        }
        this.input = i;
        this.targetRaw = rotated(this.raw, i);
    }

    boolean inputPending() {
        return this.input != 0;
    }

    void clearInput() {
        this.input = 0;
        this.targetRaw = this.raw;
    }

    private int fuelCadence;
    void advanceFuelCadence() {
        this.fuelCadence = (this.fuelCadence + 1) & 7;
        if (this.fuelCadence == 0 && this.game.fuel < 100.0f) this.game.fuel++;
    }

    void openingWorld() {
        if (this.playable) {
            throw new IllegalStateException("opening twice");
        }
        this.game.currentQ += this.game.currentQ >= this.game.targetQ ? -Math.max(250, (this.game.currentQ - 4096) >> 4) : 512;
        if (this.game.nativeRecordedTimedOpening()) advanceFuelCadence();
        advance(false);
    }

    void playWorld() {
        this.playable = true;
        advance(true);
    }

    private boolean motionAllowed(boolean z) {
        return !this.game.dying() || (!z && this.game.nativeOpeningRespawnWorld());
    }

    void advanceSettlement(boolean collect, int pulse) {
        if (pulse != 0) {
            this.input = pulse;
            this.targetRaw = rotated(this.raw, pulse);
        }
        advance(collect, true);
    }

    private void advance(boolean z) { advance(z, false); }

    void advanceDefeatedBonusScalar(int pulse) {
        if (!this.game.nativeBonusSettlementEnabled() || !this.game.dying())
            throw new IllegalStateException("defeated bonus body only");
        if (pulse!=0) this.targetRaw=rotated(this.raw,pulse);
        this.progress += (this.game.currentQ>>2)*4;
    }

    void advanceRecordedL06Settlement(int pulse) {
        if (pulse != 0) {
            int nextRaw=rotated(this.raw,pulse);
            if (nextRaw!=this.targetRaw) this.input=0;
            this.targetRaw=nextRaw;
        }
        advance(false, true, true);
    }

    private void advance(boolean z, boolean settlement) throws NumberFormatException {
        advance(z,settlement,false);
    }

    private void advance(boolean z, boolean settlement, boolean recordedL06) throws NumberFormatException {
        for (int i = 0; i < 4 && motionAllowed(z) && (!this.game.done || settlement) && !this.game.over; i++) {
            final int prevProgress = this.progress;
            final int prevQuarter = this.quarter;
            this.progress += this.game.currentQ >> 2;
            while (this.progress >= (this.quarter + 1) * 4096) {
                this.quarter++;
                if (this.auditedSquareRing != null) this.auditedSquareRing.quarter(this.start.add(this.delta.times(this.quarter)));
                if (!recordedL06) this.game.segment();
                this.retained = Math.max(1, Math.min(63, this.game.units));
                if (this.quarter == 4) {
                    this.progress -= 16384;
                    this.quarter = 0;
                    final Point prevStart = this.start, prevDelta = this.delta;
                    if (commit(z,recordedL06,!z && !settlement)) {
                        // 42f60/43a60 stop publishing the fatal microstep.
                        // Reservation/phase have advanced; the last visible
                        // point and display fraction are on the former leg.
                        this.frozenWallResidual = prevProgress - (prevQuarter << 12);
                        this.pose = prevStart.add(prevDelta.times(prevQuarter))
                                .add(prevDelta.scale(this.frozenWallResidual));
                    }
                    if (this.game.nativeBonusSettlementEnabled()) {
                        this.retained=Math.max(1,Math.min(63,this.game.units));
                        if (this.game.dying()) {
                            this.progress += (3-i)*(this.game.currentQ>>2);
                            this.headIndex=(this.headIndex+1)&63;
                            this.trail[this.headIndex]=new Station(this.confirmed,this.start,this.delta,this.raw,
                                    this.quarter,this.game.face(this.confirmed),this.game.face(this.reservation));
                            publish();
                            return;
                        }
                    }
                    if (this.auditedSquareRing != null) {
                        this.auditedSquareRing.reserve(this.start, this.delta, this.raw, this.game.face(this.reservation));
                    }
                    // A flat periodic six-direction wall can shorten the
                    // displayed snake on this commit, before another quarter.
                    // Only copy a decrease here; leave growth and curved
                    // settlement cadence on their previously audited paths.
                    boolean flatHexShortened = this.game.rawMode == 2 &&
                            this.game.dirs == 6 && this.game.units < this.retained;
                    if (this.auditedSquareRing != null || (this.game.rawMode == 2 && this.game.dirs == 4) || flatHexShortened) {
                        this.retained = Math.max(1, Math.min(63, this.game.units));
                    }
                }
                this.headIndex = (this.headIndex + 1) & 63;
                if (z && !settlement && this.game.dirs==6 && this.game.edgeMode()
                        && this.game.rawMode==7 && !this.game.dying() && !this.game.done && !this.game.over) {
                    if (this.quarter==0) {
                        if (this.apronRing==null && SignedApronRenderRing.incoming(this.game,
                                this.confirmed,this.reservation,this.delta,this.raw,this.trail,this.headIndex))
                            this.apronRing=new SignedApronRenderRing(this.game.n);
                        if (this.apronRing!=null)
                            this.apronRing.reserve(this.game,this.confirmed,this.reservation,this.start,
                                    this.delta,this.raw,this.trail,this.headIndex);
                    } else if (this.apronRing!=null) this.apronRing.quarter(this.headIndex,this.quarter);
                    if (this.apronRing!=null && this.apronRing.empty()) this.apronRing=null;
                } else this.apronRing=null;
                advanceSameFaceTurn(z,settlement);
                this.trail[this.headIndex] = new Station(this.confirmed, this.start.add(this.delta.times(this.quarter)), this.delta, this.raw, this.quarter, this.game.face(this.confirmed), this.game.face(this.reservation));
                if (!motionAllowed(z)) {
                    break;
                }
            }
            if (this.auditedSquareRing != null) this.auditedSquareRing.residual(quarterResidualQ12());
            if (this.apronRing!=null && !this.game.dying() && !this.game.done && !this.game.over)
                this.apronRing.micro(this.headIndex,this.quarter,this.progress & 4095);
            SignedTurnRenderRing turn=sameFaceTurnRenderRing();
            if (turn!=null) turn.micro(this.headIndex,this.quarter,this.progress & 4095);
            if (z && !settlement && !this.game.bonus && !this.game.done && !this.game.dying()
                    && checkSelfContact()) break;
            if (z && !settlement && !this.game.foes.isEmpty()) {
                this.game.checkSnakeSeekerBodies(this,turnPresentationPoint(this.progress));
                if (this.game.dying()) break;
            }
        }
        if (!onFrozenHardWallPose())
            this.pose = this.start.add(this.delta.times(this.quarter))
                    .add(this.delta.scale(this.progress - (this.quarter * 4096)));
        publish();
    }

    // SIS 26884->454e8 checks the retained quarter ring after each world
    // microstep. The reserved cell (including face) narrows the candidates,
    // but only a 3D contact at the head's leading midpoint is a bite.
    private boolean checkSelfContact() {
        if (!this.game.onMap(this.reservation)) return false;
        int count = Math.min(this.retained, this.game.units);
        Point current = null;
        int x = 0, y = 0, z = 0;
        for (int age = 0; age < count - 1; ++age) {
            Station station = this.trail[(this.headIndex - age) & 63];
            if (station == null || station.cell != this.reservation) continue;
            if (current == null) {
                current = turnPresentationPoint(this.progress);
                Point latest = this.trail[this.headIndex].point;
                x = current.x + (contactAxis(latest.x - current.x, this.game.n << 12) >> 1);
                y = current.y + ((latest.y - current.y) >> 1);
                z = current.z + (contactAxis(latest.z - current.z, chartZPeriod(this.game)) >> 1);
            }
            int dx = contactAxis(station.point.x - x, this.game.n << 12);
            int dy = station.point.y - y;
            int dz = contactAxis(station.point.z - z, chartZPeriod(this.game));
            // 45b8c is float 250.88, truncated to 250; each square is Q12.
            long squared = (((long)dx * dx) >> 12) + (((long)dy * dy) >> 12)
                    + (((long)dz * dz) >> 12);
            if (squared >= 250) continue;
            if (this.game.shield > 0f) {
                // SIS 45a84->44c38 cuts behind contact instead of killing.
                int keep = Math.max(4, age);
                if (keep < this.game.units) {
                    this.game.units = this.retained = keep;
                    this.game.energy = keep;
                    this.game.goal = (keep + 3) / 4;
                    this.game.fill = false;
                    this.game.sound.play("break_wall3_2");
                    this.game.sound.play("break_wall3_2"); // 45a84 and nested 44c60
                }
                return false;
            }
            this.game.currentQ = 4096;
            this.game.dieFromSelfContact();
            return true;
        }
        return false;
    }

    int seekerBodyAge(int cell,Point lead) {
        Point hunter=chart(cell);
        // The separate head path takes priority over the quarter-ring scan.
        if (Game.seekerDistance(game,hunter.x-lead.x,hunter.y-lead.y,hunter.z-lead.z)<454) return -1;
        int count=Math.min(retained,game.units);
        for (int age=0;age<count-1;age++) {
            Station station=station(age);
            if (station==null) continue;
            Point point=station.point;
            if (Game.seekerDistance(game,hunter.x-point.x,hunter.y-point.y,hunter.z-point.z)<=250)
                return age;
        }
        return -1;
    }

    Station savedStation(int age) {
        return age<0 || age>=trail.length-1?null:trail[(headIndex-age)&63];
    }

    void trimRetained(int units) {
        retained=Math.min(retained,units);
        // Presentation-only tail interpolation must not keep discarded stations.
        apronRing=null;
        sameFaceTurnRing=null;
    }

    private int contactAxis(int distance, int period) {
        if (!this.game.edgeMode()) {
            if (distance < -period / 2) return distance + period;
            if (distance > period / 2) return distance - period;
        }
        return distance;
    }

    private void advanceSameFaceTurn(boolean playing,boolean settlement) {
        if (sameFaceTurnRing==null) {
            // Common straight legs, flat charts and non-native presentations
            // never run the geometric tests or allocate an overlay.
            if (quarter!=0 || !SignedTurnRenderRing.ownsChart(game)) return;
            Station before=trail[(headIndex-1)&63];
            if(before==null || before.headingRaw==raw) return;
        }
        if (playing && !settlement && SignedTurnRenderRing.ownsChart(this.game)
                && (this.apronRing==null || !this.apronRing.active()) && !this.game.wait && !this.game.training
                && !this.game.launching && !this.game.bonus && !this.game.ending
                && !this.game.dying() && !this.game.done && !this.game.over && this.game.respawn==null
                && this.game.hitTint<=0f && this.game.ticks-this.game.presentationHardWallTick>2
                && SignedTurnRenderRing.retain(this.game,this.confirmed,this.reservation,this.delta)) {
            if (this.quarter==0) {
                boolean cleanSeed=this.apronRing==null;
                if (!cleanSeed) {
                    cleanSeed=true;
                    for(int back=1;back<=4;back++)
                        cleanSeed&=this.apronRing.slot(this.headIndex,back)==null;
                }
                if (this.sameFaceTurnRing==null && cleanSeed && SignedTurnRenderRing.ready(this.game,this.confirmed,
                        this.reservation,this.delta,this.raw,this.trail,this.headIndex))
                    this.sameFaceTurnRing=new SignedTurnRenderRing();
                if (this.sameFaceTurnRing!=null)
                    this.sameFaceTurnRing.reserve(this.game,this.confirmed,this.reservation,
                            this.start,this.delta,this.raw,this.trail,this.headIndex,cleanSeed);
            } else if (this.sameFaceTurnRing!=null) this.sameFaceTurnRing.quarter(this.headIndex,this.quarter);
            if (this.sameFaceTurnRing!=null && this.sameFaceTurnRing.empty()) this.sameFaceTurnRing=null;
        } else this.sameFaceTurnRing=null;
    }

    private boolean commit(boolean z,boolean recordedL06,boolean opening) throws NumberFormatException {
        boolean lethalHardWall = false;
        boolean blockedHardWall = false;
        int i;
        this.lastConfirmed = this.confirmed;
        this.confirmed = this.reservation;
        int iFace = this.game.face(this.confirmed);
        boolean zGap = this.game.gap(this.confirmed);
        boolean z2 = !this.game.onMap(this.confirmed);
        int i2 = (zGap || z2) ? this.raw : this.targetRaw;
        if (this.input != 0) {
            Game game = this.game;
            if (zGap) {
                i = 1;
            } else {
                i = z2 ? 2 : 0;
            }
            game.lastTurnSuppression = i;
            if (zGap || z2) {
                this.game.forcedTurnEvents++;
            } else {
                this.game.turnEvents++;
                this.game.lastRelativeTurn = this.input;
                this.game.lastTurnHeading = world(i2, iFace);
            }
        }
        int iCoordinate = (zGap && this.game.face(this.lastConfirmed) == iFace) ? this.game.coordinate(this.game.gridX(this.confirmed), this.game.gridZ(this.confirmed), 1 - iFace) : next(this.confirmed, i2);
        if (this.game.wall(iCoordinate)) {
            boolean zSolid = this.game.solid(iCoordinate);
            if (!zSolid && opening && !this.game.ending) {
                // SIS state 5/14's quiet opening still uses the usual native
                // wall effect, without the gameplay impact/collection path.
                this.game.shatterSoftWall(iCoordinate);
            } else if (!zSolid && this.game.settlementBreaksSoftWalls()) {
                // Post-win collision is independent of pickup/score collection.
                this.game.breakSettlementSoftWall(iCoordinate);
            } else if (z) {
                final boolean alreadyDying = this.game.dying();
                this.game.nativeOpeningTrialWall(iCoordinate, zSolid);
                lethalHardWall = !this.game.nativeBonusSettlementEnabled()
                        && zSolid && !alreadyDying && this.game.dying();
                if (lethalHardWall) this.game.currentQ = 4096; // 42f78; nonfatal speed unchanged
            }
            if (zSolid && motionAllowed(z)) {
                int[] iArr = this.dirs;
                int i3 = this.raw;
                boolean z3 = this.game.rng.nextInt(10) < 5;
                IntUnaryOperator intUnaryOperator = new IntUnaryOperator() { // from class: io.monazite.snakes.OriginalLiveOpeningBody$$ExternalSyntheticLambda0
                    @Override // java.util.function.IntUnaryOperator
                    public final int applyAsInt(int i4) {
                        return OriginalLiveOpeningBody.this.m7lambda$commit$0$iomonazitesnakesOriginalLiveOpeningBody(i4);
                    }
                };
                final Game game2 = this.game;
                Objects.requireNonNull(game2);
                OriginalHardWallRetry.Result resultResolve = OriginalHardWallRetry.resolve(iArr, i3, i2, iCoordinate, z3, intUnaryOperator, new IntPredicate() { // from class: io.monazite.snakes.OriginalLiveOpeningBody$$ExternalSyntheticLambda1
                    @Override // java.util.function.IntPredicate
                    public final boolean test(int i4) {
                        return game2.solid(i4);
                    }
                });
                if (resultResolve.exhausted) {
                    // SIS 430e0..43128 arms ordinary death after six blocked retries.
                    // Keep the port's last valid cell and fatal-wall presentation pose,
                    // rather than publishing a blocked reservation as a playable tile.
                    blockedHardWall = true;
                    i2 = this.raw;
                    iCoordinate = this.confirmed;
                    if (z && !this.game.done) {
                        this.game.nativeOpeningTrialExhaustedHardWall();
                        lethalHardWall = this.game.dying() && !this.game.nativeBonusSettlementEnabled();
                    }
                } else {
                    i2 = resultResolve.raw;
                    iCoordinate = resultResolve.cell;
                }
            }
        }
        this.targetRaw = i2;
        this.raw = i2;
        this.input = 0;
        this.reservation = iCoordinate;
        this.start = this.firstFlatReservationChart==null
                ? chart(this.confirmed) : this.firstFlatReservationChart;
        this.firstFlatReservationChart = null;
        this.delta = stepBetween(this.confirmed, this.reservation);
        System.arraycopy(this.oldCommitted, 0, this.oldCommitted, 1, Math.min(this.oldSize, this.oldCommitted.length - 1));
        this.oldSize = Math.min(this.oldSize + 1, this.oldCommitted.length);
        this.oldCommitted[0] = this.confirmed;
        publish();
        if (!blockedHardWall) {
            if (!recordedL06) this.game.nativeOpeningTrialTarget(this.reservation);
            if (z && !this.game.dying()) this.game.nativeOpeningTrialVisit();
        }
        return lethalHardWall;
    }

    /* renamed from: lambda$commit$0$io-monazite-snakes-OriginalLiveOpeningBody, reason: not valid java name */
    /* synthetic */ int m7lambda$commit$0$iomonazitesnakesOriginalLiveOpeningBody(int i) {
        return next(this.confirmed, i);
    }

    private void publish() {
        this.game.heading = world(this.raw, this.game.face(this.reservation));
        this.game.nativeOpeningTrialCells(this.confirmed, this.reservation);
        this.game.frac = this.progress / 16384.0f;
        this.game.length = Math.min(this.game.goal, this.oldSize + 1);
        this.game.body[0] = this.reservation;
        for (int i = 1; i < this.game.length; i++) {
            this.game.body[i] = this.oldCommitted[i - 1];
        }
    }
}
