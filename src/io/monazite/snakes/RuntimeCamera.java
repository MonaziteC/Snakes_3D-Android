package io.monazite.snakes;

import io.monazite.snakes.OriginalCameraTarget;
import io.monazite.snakes.OriginalTerrainMatrices;
import io.monazite.snakes.OriginalView;
import java.util.Iterator;

/* loaded from: classes.dex */
final class RuntimeCamera {
    float accumulator;
    final OriginalCameraTarget.Body body;
    final int[] cellMatrix;
    float cellX;
    float cellZ;
    int cellZTranslation;
    final OriginalIntroCamera chain;
    private int[] curvedView;
    private boolean firstPlayableHud;
    float geometryX;
    float geometryZ;
    final int level;
    boolean matrixForCell;
    private boolean openingViewHeld;
    private int renderHeading;
    private int renderYaw;
    private boolean renderYawActive;
    int selection;
    final OriginalCameraTarget.Terrain terrain;
    private float visualRawYaw;
    static final int[] MODES = {0, 6, 7, 10};
    private static final int[] SNAKE_YAW_S = {-1024, 0, 1024, 2048};
    private static final int[] SNAKE_YAW_H = {-1024, -341, 341, 1024, 1707, -1707};

    RuntimeCamera(Game game, int i, int i2) {
        this(game, i, i2, false);
    }

    RuntimeCamera(Game game, int i, int i2, boolean z) {
        this.chain = new OriginalIntroCamera();
        this.terrain = new OriginalCameraTarget.Terrain();
        this.body = new OriginalCameraTarget.Body();
        this.cellMatrix = new int[16];
        this.level = OriginalCamera.selectMode(7, true, i);
        this.selection = i2;
        this.terrain.mode = game.rawMode;
        OriginalCameraTarget.Terrain terrain = this.terrain;
        OriginalCameraTarget.Terrain terrain2 = this.terrain;
        int i3 = game.n;
        terrain2.height = i3;
        terrain.width = i3;
        OriginalCameraTarget.Terrain terrain3 = this.terrain;
        OriginalCameraTarget.Terrain terrain4 = this.terrain;
        int i4 = game.n / 2;
        terrain4.centerZ = i4;
        terrain3.centerX = i4;
        this.terrain.header = game.dirs == 6 ? 3 : 0;
        OriginalTerrainMatrices.State state = new OriginalTerrainMatrices.State();
        state.mode = game.rawMode;
        state.width = game.n;
        state.centerX = this.terrain.centerX;
        state.bend = game.rawMode == 7 ? 1024 : 0;
        state.remaining = 1;
        OriginalTerrainMatrices.update(state);
        this.terrain.columns = state.columns;
        this.terrain.bend = state.bend;
        if (!z) {
            this.visualRawYaw = rawYawRadians(game);
            sample(game);
            this.chain.begin(mode(i2), 240, 320, this.body, this.terrain);
        }
        beginGeometry(game);
    }

    int mode(int i) {
        return i <= 0 ? this.level : MODES[(i - 1) % 4];
    }

    static int shortLeg(Game game) {
        if (game.length != 1 || game.units != 4 || ((game.rawMode != 7 && game.rawMode != 2) || game.bonus || game.training || game.ending || game.wait || game.launching || game.dying() || game.done || game.over || game.respawn != null || game.flip > 0.0f || game.runtimeCamera == null || game.runtimeCamera.opening())) {
            return -1;
        }
        int i = game.presentationLegFrom;
        int i2 = game.head;
        if (!game.onMap(i) || !game.onMap(i2) || game.face(i) != game.face(i2) || game.gap(i) || game.gap(i2)) {
            return -1;
        }
        int i3 = game.runtimeCamera.chain.camera.mode;
        if (i3 != 6 && i3 != 7 && (game.rawMode != 2 || (i3 != 0 && i3 != 10))) {
            return -1;
        }
        int i4 = 0;
        if (game.rawMode == 2) {
            while (i4 < game.dirs) {
                if (game.next(i, i4) == i2) {
                    return i;
                }
                i4++;
            }
            return -1;
        }
        if (game.runtimeCamera.chain.camera.view.f1b4 != 0 || game.peek != 0.0f || game.time <= 0.19f || game.frac < 0.0f || game.frac >= 1.0f || Math.abs(game.gridX(i) - game.gridX(i2)) > 1 || Math.abs(game.gridZ(i) - game.gridZ(i2)) > 1) {
            return -1;
        }
        Iterator<Integer> it = game.foes.iterator();
        while (it.hasNext()) {
            if (it.next().intValue() >= 0) {
                return -1;
            }
        }
        while (i4 < game.dirs) {
            if (game.next(i, i4) == i2) {
                return i;
            }
            i4++;
        }
        return -1;
    }

    static int geometryPrevious(Game game) {
        if (game.wait) {
            return game.head;
        }
        if (game.length >= 2) {
            return game.body[1];
        }
        int iShortLeg = shortLeg(game);
        return iShortLeg >= 0 ? iShortLeg : game.head;
    }

    static float headX(Game game) {
        return headX(game, game.frac);
    }

    static float headX(Game game, float f) {
        if (game.nativeOpeningBody() != null) {
            return game.nativeOpeningBody().pose().x() / 4096.0f;
        }
        int iGeometryPrevious = geometryPrevious(game);
        float fDx = game.dx(iGeometryPrevious, game.head);
        if (game.rawMode != 2 && Math.abs(game.x(iGeometryPrevious) - game.x(game.head)) > game.n / 2.0f) {
            fDx = 0.0f;
        }
        return game.x(game.head) + (fDx * (1.0f - f));
    }

    static float headZ(Game game) {
        return headZ(game, game.frac);
    }

    static float headZ(Game game, float f) {
        if (game.nativeOpeningBody() != null) {
            return game.nativeOpeningBody().pose().z() / 4096.0f;
        }
        int iGeometryPrevious = geometryPrevious(game);
        float fDz = game.dz(iGeometryPrevious, game.head);
        if (game.rawMode != 2 && Math.abs(game.z(iGeometryPrevious) - game.z(game.head)) > game.n * 0.4f) {
            fDz = 0.0f;
        }
        return game.z(game.head) + (fDz * (1.0f - f));
    }

    static int face(Game game) {
        return game.face(game.head);
    }

    static int precedingFace(Game game) {
        OriginalLiveOpeningBody originalLiveOpeningBodyNativeOpeningBody = game.nativeOpeningBody();
        return originalLiveOpeningBodyNativeOpeningBody != null ? originalLiveOpeningBodyNativeOpeningBody.sourceFace() : (game.wait || game.length < 2) ? face(game) : game.face(game.body[1]);
    }

    static int faceNormal(int i) {
        return i == 0 ? -1 : 1;
    }

    static int restingY(int i) {
        return faceNormal(i) * 4096;
    }

    static float localHeadY(Game game) {
        return (faceNormal(face(game)) * bodyY(game)) / 8192.0f;
    }

    static int restingPitch(int i) {
        return i == 0 ? 2048 : 0;
    }

    static int faceStepQ12(Game game) {
        return Math.max(0, Math.min(4096, Math.round(game.frac * 4096.0f)));
    }

    static int bodyY(Game game) {
        OriginalLiveOpeningBody originalLiveOpeningBodyNativeOpeningBody = game.nativeOpeningBody();
        if (originalLiveOpeningBodyNativeOpeningBody != null) {
            return originalLiveOpeningBodyNativeOpeningBody.pose().y();
        }
        int iRestingY = restingY(face(game));
        int iRestingY2 = restingY(precedingFace(game));
        return iRestingY2 + OriginalCameraTarget.mul(iRestingY - iRestingY2, faceStepQ12(game));
    }

    static int bodyPitch(Game game) {
        OriginalLiveOpeningBody actor=game.nativeOpeningBody();
        if (actor!=null) {
            SignedApronRenderRing ring=actor.apronRenderRing();
            if (ring!=null) {
                // Original 44b44 returns the same signed base+residual
                // pitch as the mesh. Do not finish the entire half turn in
                // the first leg; the authored exit leg turns the other half.
                OriginalLiveOpeningBody.Point angle=ring.headAngles(actor.progressQ14());
                if (angle!=null) return angle.x;
            }
        }
        int iFace = face(game);
        int iPrecedingFace = precedingFace(game);
        return iFace == iPrecedingFace ? restingPitch(iFace) : (restingPitch(iPrecedingFace) - (faceStepQ12(game) >> 1)) & 4095;
    }

    static int rawYawQ12(Game game) {
        int[] iArr = game.dirs == 6 ? SNAKE_YAW_H : SNAKE_YAW_S;
        return iArr[Math.floorMod(game.heading + (face(game) == 0 ? iArr.length / 2 : 0), iArr.length)];
    }

    static float rawYawRadians(Game game) {
        return (rawYawQ12(game) * 3.1415927f) / 2048.0f;
    }


    void sample(Game game) {
        float fHeadX = headX(game);
        float fHeadZ = headZ(game);
        int iRound = Math.round(fHeadX * 4096.0f);
        int iRound2 = Math.round(fHeadZ * 4096.0f);
        this.terrain.originX = iRound;
        this.terrain.originZ = iRound2 - 2048;
        this.body.position[0] = iRound;
        this.body.position[1] = bodyY(game);
        this.body.position[2] = iRound2;
        this.body.angles[0] = bodyPitch(game);
        this.body.angles[1] = Math.round(((this.visualRawYaw + game.peek) * 2048.0f) / 3.1415927f);
        this.body.angles[2] = 0;
    }

    boolean opening() {
        return this.chain.intro.active();
    }

    int introTick() {
        return this.chain.intro.totalUpdates();
    }

    int introFramebufferMode() {
        return this.chain.framebufferMode;
    }

    boolean introTerrainFlag() {
        return this.chain.intro.levelFlag();
    }

    void update(Game game, float f, int i) {
        update(game, f, i, false);
    }

    void update(Game game, float f, int i, boolean z) {
        this.renderYawActive = false;
        if ((game.respawn == null || game.respawn.state != 10) && !this.openingViewHeld) {
            if (this.firstPlayableHud) {
                this.firstPlayableHud = false;
                f = 0.0f;
            }
            flatTurns.hudAdvanced();
            this.accumulator += Math.max(0.0f, f) * 21.333788f;
            while (this.accumulator >= 1.0f) {
                this.accumulator -= 1.0f;
                OriginalView.Fields view=this.chain.camera.view;
                int oldMode=this.chain.camera.mode;
                hudAnglesBefore[3]=view.f17c;
                hudAnglesBefore[4]=view.f180;
                hudAnglesBefore[5]=view.f184;
                advanceWorldCamera(game, i);
                hudAnglesAfter[3]=view.f17c;
                hudAnglesAfter[4]=view.f180;
                hudAnglesAfter[5]=view.f184;
                hudAngleMode=oldMode==this.chain.camera.mode ? oldMode : -1;
                hudAngleHeading=game.heading;
            }
            int iMode = mode(i);
            if (z && canPresentYaw(game, iMode)) {
                float fAngle = VisualMotion.angle(this.visualRawYaw, rawYawRadians(game), 0.046874f, 15.0f);
                int i2 = this.chain.camera.view.f180;
                this.renderYaw = Math.round(OriginalView.angleDelta(i2, OriginalCamera.stepAngle(i2, Math.round((fAngle * 2048.0f) / 3.1415927f))) * this.accumulator) + i2;
                this.renderYawActive = this.renderYaw != i2;
                this.renderHeading = game.heading;
            }
        }
    }

    private boolean canPresentYaw(Game game, int i) {
        return (i == 6 || i == 7) && this.chain.camera.mode == i && this.terrain.mode == 2 && !opening() && !game.wait && !game.dying() && !game.done && !game.over && game.respawn == null && game.flip <= 0.0f && precedingFace(game) == face(game) && this.chain.camera.view.f1b4 == 0 && game.peek == 0.0f && OriginalSegmentPresentation.eligible(game);
    }

    void holdOpeningForFirstPlayableWorld() {
        this.openingViewHeld = true;
    }

    boolean awaitingFirstPlayableWorld() {
        return this.openingViewHeld;
    }

    void completeFirstPlayableWorld(Game game, int i) {
        this.openingViewHeld = false;
        this.accumulator = 0.0f;
        this.firstPlayableHud = true;
        // Some openings end halfway through a portal. The last opening
        // sample is still available here, before sample(game) replaces it.
        if(terrain.mode==2 && game.nativeOpeningBody()!=null && selection==i) {
            flatDisplayOwner=game.nativeOpeningBody();
            flatDisplayTick=game.ticks-1;
            flatDisplayMode=mode(i);
            flatToX=body.position[0];flatToY=body.position[1];flatToZ=body.position[2];
            flatPitchTo=body.angles[0]-(flatDisplayMode==10?327:flatDisplayMode==0?1024:0);
        }
        advanceWorldCamera(game, i);
    }

    void advanceWorldCamera(Game game, int i) {
        advanceWorldCamera(game, i, -1);
    }

    void advanceEpilogueCamera(Game game, int yawQ12) {
        advanceWorldCamera(game,0,yawQ12);
    }

    void advanceDeathCamera(Game game, int i, int i2) {
        advanceWorldCamera(game, i, i2);
    }

    private void advanceWorldCamera(Game game, int i, int i2) {
        this.renderYawActive = false;
        cameraYawFrom=chain.camera.view.f180;
        cameraYawMode=opening()||selection!=i ? -1 : chain.camera.mode;
        this.visualRawYaw = VisualMotion.angle(this.visualRawYaw, rawYawRadians(game), 0.046874f, 15.0f);
        sample(game);
        int iMode = mode(i);
        if (opening()) {
            this.chain.advance(iMode, true, 240, 320, this.body, this.terrain);
        } else {
            if (this.selection != i) {
                OriginalCameraTarget.reset(this.chain.camera, true, iMode);
            }
            if (i2 >= 0) {
                this.chain.camera.view.f1b4 = i2;
            } else if (game.respawn != null && game.respawn.state != 5) {
                this.chain.camera.view.f1b4 = game.respawn.yawOffset;
            } else if (game.completionScene != null) {
                this.chain.camera.view.f1b4 = game.completionScene.yawQ12;
            }
            this.chain.final48 = OriginalCameraTarget.completeView(this.chain.camera, true, iMode, true, 240, 320, this.body, this.terrain, this.chain.matrixC8);
        }
        this.selection = i;
    }

    void beginGeometry(Game game) {
        beginGeometry(game, game.frac);
    }

    void beginGeometry(Game game, float f) {
        beginGeometry(game, f, true);
    }

    void beginGeometry(Game game, float f, boolean z) {
        if (this.renderYawActive && (!z || game.heading != this.renderHeading || !canPresentYaw(game, this.chain.camera.mode))) {
            this.renderYawActive = false;
        }
        beginGeometryAt(headX(game, f), headZ(game, f));
    }

    void beginGeometryAt(float f, float f2) {
        this.curvedView = null;
        this.sampledCurvedHead = false;
        this.geometryX = f;
        this.geometryZ = f2;
        endCell();
    }

    void beginCurvedWallGeometry(Game game, float f) {
        beginGeometry(game, f, false);
        if (OriginalSegmentPresentation.curveEligible(game)) {
            anchorCurvedView(game);
        }
    }

    void beginPlayGeometry(Game game, float f, boolean z) {
        beginGeometry(game, f, z);
        if (this.terrain.mode == 7 && !opening()) {
            if ((game.nativeOpeningBody() == null || !awaitingFirstPlayableWorld()) && !game.wait && !game.training && !game.launching && !game.ending && !game.dying() && !game.done && !game.over && game.respawn == null && game.flip == 0.0f && precedingFace(game) == face(game)) {
                anchorCurvedView(game);
            }
        }
    }

    private static final long CURVED_FRAME_NS=OriginalWorldClock.PERIOD_NS;
    private final int[] curvedFrom=new int[6], curvedTo=new int[6];
    private int curvedFrameTick=Integer.MIN_VALUE,curveFrameHeading,curveFrameMode;
    private boolean curvedFrameEase,curvedSteadyRoll,curvedStraightAngles;
    private final int[] hudAnglesBefore=new int[6],hudAnglesAfter=new int[6];
    private int hudAngleMode=-1;
    private int hudAngleHeading;
    private OriginalLiveOpeningBody curvedPoseOwner;
    private OriginalLiveOpeningBody.Point previousCurvedPose;
    private float bodyOffsetX,bodyOffsetY,bodyOffsetZ;
    private float fadeFromX,fadeToX,fadeFromZ,fadeToZ;
    private boolean fadeEaseX,fadeEaseHex,fadeHexStraight,fadeEaseSquareZ;
    float curvedFadeOffsetX,curvedFadeOffsetZ;
    final SectionFrames sections=new SectionFrames();
    private int pitchSettle;
    private int lastHexCrossingTick=Integer.MIN_VALUE/2;
    private int lastHexFace=-1;
    private int pitchTarget(Game game,int mode,int previous,int nativePitch,boolean crossing,boolean continuous) {
        if(!continuous || mode==0) { pitchSettle=0; return nativePitch; }
        int target=bodyPitch(game)-(mode==10?327:0);
        if(crossing)pitchSettle=6;
        if(pitchSettle==0)return nativePitch;
        int next=OriginalCamera.stepAngle(previous,target);
        if(crossing)return next;
        int correction=OriginalView.angleDelta(next,nativePitch)/pitchSettle;
        pitchSettle--;
        return next+correction;
    }

    private static boolean gameplayView(int mode) {
        return mode==6 || mode==7 || mode==0 || mode==10;
    }

    private OriginalLiveOpeningBody flatDisplayOwner;
    private int flatDisplayTick=Integer.MIN_VALUE,flatDisplayMode;
    private int flatFromX,flatFromY,flatFromZ,flatToX,flatToY,flatToZ;
    private int flatPitchFrom,flatPitchTo;
    private float flatViewShiftX,flatViewShiftZ;
    private boolean flatDisplayEase;
    final FlatTurnFrames flatTurns=new FlatTurnFrames();
    private int cameraYawFrom, cameraYawMode=-1;

    // Flat native rounds build ground in a chart relative to the committed
    // head, which otherwise changes only once per world callback. Shift the
    // submitted view to a shared visual anchor and compensate the snake with
    // the inverse shift. The new heading, geometry, input, and world remain live.
    private void presentNativeFlat(Game game,long ageNs,boolean anotherOwner,int mode) {
        OriginalLiveOpeningBody owner=game.nativeOpeningBody();
        if (owner==null || anotherOwner || owner.auditedSquareRing()!=null ||
                (game.dirs!=4&&game.dirs!=6) || game.edgeMode() ||
                ageNs<0 || opening() || !gameplayView(mode) || game.wait || game.launching ||
                game.training||game.ending||game.dying()||game.done||game.over||
                game.respawn!=null || game.peek!=0f || owner.onFrozenHardWallPose() ||
                this.chain.camera.view.f1b4!=0||game.ticks-game.presentationHardWallTick<=2) {
            sections.reset();
            flatDisplayOwner=null;
            flatDisplayEase=false;
            return;
        }
        OriginalLiveOpeningBody.Point p=owner.pose();
        int t=game.ticks;
        if(owner!=flatDisplayOwner || mode!=flatDisplayMode || t!=flatDisplayTick) {
            int dx=FlatTurnFrames.nearest(p.x-flatToX,game.n<<12);
            int dz=FlatTurnFrames.nearest(p.z-flatToZ,OriginalLiveOpeningBody.chartZPeriod(game));
            flatDisplayEase=owner==flatDisplayOwner && mode==flatDisplayMode &&
                    t==flatDisplayTick+1 && Math.abs(p.y-flatToY)<=8192 &&
                    Math.abs(dx)+Math.abs(dz)<=6144;
            flatFromX=p.x-dx;flatFromY=flatToY;flatFromZ=p.z-dz;
            flatPitchFrom=flatPitchTo;
            flatPitchTo=pitchTarget(game,mode,flatPitchFrom,chain.camera.view.f17c,
                    owner.sourceFace()!=owner.reservedFace(),flatDisplayEase);
            flatToX=p.x;flatToY=p.y;flatToZ=p.z;
            flatDisplayOwner=owner;flatDisplayTick=t;flatDisplayMode=mode;
        }
        long age=Math.min(ageNs,CURVED_FRAME_NS);
        flatTurns.begin(owner,t,flatDisplayEase,age,accumulator);
        sections.begin(owner,t,age,flatDisplayEase);
        if(!flatDisplayEase)return;
        OriginalView.Fields f=chain.camera.view;
        int delta=cameraYawMode==mode?OriginalView.angleDelta(cameraYawFrom,f.f180):0;
        float phase=flatTurns.yawPhase();
        int y=flatFromY+(int)((flatToY-flatFromY)*age/CURVED_FRAME_NS);
        int pitch=flatPitchFrom+(int)(OriginalView.angleDelta(flatPitchFrom,flatPitchTo)*age/CURVED_FRAME_NS);
        if(y!=-f.f16c || flatFromY!=flatToY || pitch!=f.f17c) {
            int yaw=delta==0?f.f180:cameraYawFrom+Math.round(delta*phase);
            curvedView=OriginalView.view108(f,pitch,yaw,f.f184,f.f168,-y,f.f170);
        } else if(delta!=0 && Math.abs(delta)<2048)
            curvedView=OriginalView.flatYaw(f,cameraYawFrom,phase);
        renderYawActive=false;
        bodyOffsetY=(y-flatToY)/4096f;
        flatViewShiftX=(float)((flatToX-flatFromX)*(CURVED_FRAME_NS-age)/CURVED_FRAME_NS)/2048f;
        flatViewShiftZ=(float)((flatToZ-flatFromZ)*(CURVED_FRAME_NS-age)/CURVED_FRAME_NS)/2048f;
        bodyOffsetX=-flatViewShiftX;bodyOffsetZ=-flatViewShiftZ;
    }

    // One pair of committed camera anchors per world tick, including the
    // transition between faces. A separately sampled actor owns its own view.
    void presentCurvedFrame(Game game, long ageNs, boolean anotherPresentationOwner,
            boolean ordinaryRoute) {
        OriginalView.Fields f=this.chain.camera.view;
        int mode=this.chain.camera.mode;
        bodyOffsetX=bodyOffsetY=bodyOffsetZ=0f;
        curvedFadeOffsetX=curvedFadeOffsetZ=0f;

        flatTurns.active=false;
        flatViewShiftX=flatViewShiftZ=0f;
        if (this.terrain.mode==2) {
            presentNativeFlat(game,ageNs,anotherPresentationOwner||!ordinaryRoute,mode);
            return;
        }
        OriginalLiveOpeningBody owner=game.nativeOpeningBody();
        SignedApronRenderRing apron=owner==null?null:owner.apronRenderRing();
        boolean crossing=precedingFace(game)!=face(game) || (apron!=null && apron.active());
        if (game.dirs==6 && owner!=null) {
            int sourceFace=owner.sourceFace();
            if (crossing || lastHexFace!=-1 && lastHexFace!=sourceFace)
                lastHexCrossingTick=game.ticks;
            lastHexFace=sourceFace;
        }
        if(!anotherPresentationOwner && ordinaryRoute && !opening() && !game.wait &&
                !game.launching && !game.ending && !game.dying() && !game.done && !game.over &&
                game.respawn==null && !game.training && !awaitingFirstPlayableWorld()) {
            if(terrain.mode==7 && !sampledCurvedHead)anchorCurvedView(game);
            if(terrain.mode==3 && owner==null) {
                sampledCurvedHead=true;
                curvedAnchorX=-((Math.round(geometryX*4096f)-(terrain.centerX<<12))<<1);
                curvedAnchorY=-bodyY(game);
                curvedAnchorZ=-terrain.zTranslation(Math.round(geometryZ*4096f));
            }
        }
        if (!sampledCurvedHead || anotherPresentationOwner || ageNs<0 || !gameplayView(mode)
                || game.wait||game.launching||game.training||game.ending
                || game.dying()||game.done||game.over||game.respawn!=null
                || game.peek!=0f||f.f1b4!=0 || (owner!=null && owner.onFrozenHardWallPose())
                || game.ticks-game.presentationHardWallTick<=2) {
            sections.reset();
            curvedFrameTick=Integer.MIN_VALUE;
            curvedPoseOwner=null;
            fadeHexStraight=false;
            previousCurvedPose=null;
            curvedFrameEase=false;
            return;
        }
        int tick=game.ticks,heading=game.heading;
        if (tick!=curvedFrameTick || heading!=curveFrameHeading
                || mode!=curveFrameMode) {
            OriginalLiveOpeningBody.Point pose=owner==null ? null : owner.pose();
            int limit=8192;
            // The old guard assumes at most one square per tick. Speed
            // terrain can legitimately exceed it. Widen only for a proven
            // inside, same-face straight segment with a continuous Q12 pose.
            int step=game.currentQ >> 2;
            if(step>4096 && ordinaryRoute && terrain.mode==7 && game.dirs==4
                    && !crossing && owner!=null && owner==curvedPoseOwner
                    && previousCurvedPose!=null && heading==curveFrameHeading
                    && !owner.inputPending() && owner.headingRaw()==owner.pendingRaw()
                    && game.onMap(owner.committedCell()) && game.onMap(owner.reservedCell())
                    && !game.gap(owner.committedCell()) && !game.gap(owner.reservedCell())
                    && owner.sourceFace()==owner.reservedFace()
                    && pose.y==previousCurvedPose.y
                    && (pose.x==previousCurvedPose.x || pose.z==previousCurvedPose.z)
                    && Math.abs(pose.x-previousCurvedPose.x)+Math.abs(pose.z-previousCurvedPose.z)<=step+2) {
                // Terrain-column sampling can slightly stretch the view-space
                // chord. Allow a 1/16 margin after verifying the native leg.
                limit=Math.min(12288,step*2+(step>>3)+4);
            }
            curvedFrameEase=curvedFrameTick!=Integer.MIN_VALUE && tick==curvedFrameTick+1
                    && mode==curveFrameMode
                    && Math.abs(curvedAnchorX-curvedTo[0])<=limit
                    && Math.abs(curvedAnchorY-curvedTo[1])<=limit
                    && Math.abs(curvedAnchorZ-curvedTo[2])<=limit;
            boolean bentAxis=pose!=null && previousCurvedPose!=null && owner==curvedPoseOwner
                    && pose.x!=previousCurvedPose.x && pose.y==previousCurvedPose.y
                    && pose.z==previousCurvedPose.z;
            // Use the same interpolated chart origin for the terrain fade.
            fadeFromX=fadeToX;
            fadeToX=geometryX;
            fadeFromZ=fadeToZ;
            fadeToZ=geometryZ;
            fadeEaseX=curvedFrameEase && !crossing && terrain.mode==7 && game.dirs==4
                    && bentAxis && heading==curveFrameHeading
                    && !owner.inputPending() && owner.headingRaw()==owner.pendingRaw()
                    && Math.abs(fadeToX-fadeFromX)<=1.5f;
            boolean verifiedHexLeg=game.dirs==6 && previousCurvedPose!=null
                    && owner!=null && owner==curvedPoseOwner
                    && owner.continuousRenderedLeg(previousCurvedPose,step);
            boolean boundedFade=curvedFrameEase && !crossing && terrain.mode==7
                    && ordinaryRoute && owner!=null && owner==curvedPoseOwner
                    && previousCurvedPose!=null && pose.y==previousCurvedPose.y
                    && owner.sourceFace()==owner.reservedFace()
                    && game.onMap(owner.committedCell()) && game.onMap(owner.reservedCell());
            boolean steadyFade=boundedFade && heading==curveFrameHeading
                    && !owner.inputPending() && owner.headingRaw()==owner.pendingRaw();
            boolean hexStraight=steadyFade && verifiedHexLeg
                    && Math.abs(fadeToX-fadeFromX)+Math.abs(fadeToZ-fadeFromZ)<=1.5f;
            float fadeDx=fadeToX-fadeFromX, fadeDz=fadeToZ-fadeFromZ;
            float fadeSpan=(step+4)/4096f;
            // One handoff from steady travel into a known same-face turn.
            // Do not keep bridging through continued changes or crossing.
            boolean hexHandoff=game.dirs==6 && fadeHexStraight && boundedFade
                    && fadeDx*fadeDx+fadeDz*fadeDz<=fadeSpan*fadeSpan;
            fadeHexStraight=hexStraight;
            fadeEaseHex=hexStraight || hexHandoff;
            fadeEaseSquareZ=game.dirs==4 && steadyFade && pose.x==previousCurvedPose.x
                    && pose.z!=previousCurvedPose.z && Math.abs(fadeDz)<=1.5f
                    && Math.abs(pose.z-previousCurvedPose.z)<=step+2;

            curvedPoseOwner=owner;
            previousCurvedPose=pose;
            System.arraycopy(curvedTo,0,curvedFrom,0,6);
            curvedTo[0]=curvedAnchorX;curvedTo[1]=curvedAnchorY;curvedTo[2]=curvedAnchorZ;
            curvedTo[3]=f.f17c;curvedTo[4]=f.f180;curvedTo[5]=f.f184;
            curvedTo[3]=pitchTarget(game,mode,curvedFrom[3],f.f17c,crossing,curvedFrameEase);
            // Only the slowly changing terrain tilt of an already straight,
            // same-face native leg participates. Keep turn and signed-apron
            // phase/admission unmodified.
            boolean straight=!crossing && ordinaryRoute && terrain.mode==7 && curvedFrameEase
                    && owner!=null && !owner.inputPending() && heading==curveFrameHeading;
            curvedStraightAngles=straight && (game.dirs==4 ? bentAxis : verifiedHexLeg) &&
                    owner.headingRaw()==owner.pendingRaw() && owner.sourceFace()==owner.reservedFace()
                    && game.onMap(owner.committedCell()) && game.onMap(owner.reservedCell());
            curvedSteadyRoll=straight && curvedFrom[3]==curvedTo[3] && curvedFrom[4]==curvedTo[4];
            if(curvedSteadyRoll || curvedStraightAngles) {
                SignedTurnRenderRing ring=owner.sameFaceTurnRenderRing();
                if(ring!=null && ring.headAngles(owner.progressQ14())!=null) {
                    curvedSteadyRoll=false;
                    curvedStraightAngles=false;
                }
            }
            curvedSteadyRoll&=Math.abs(OriginalView.angleDelta(curvedFrom[5],curvedTo[5]))<=24;
            curvedFrameTick=tick;curveFrameHeading=heading;curveFrameMode=mode;
        }
        long age=Math.min(ageNs,CURVED_FRAME_NS);
        sections.begin(owner,tick,age,curvedFrameEase);
        if (!curvedFrameEase) return;
        if (fadeEaseX || fadeEaseHex)
            curvedFadeOffsetX=(fadeToX-fadeFromX)*(CURVED_FRAME_NS-age)/CURVED_FRAME_NS;
        if (fadeEaseHex || fadeEaseSquareZ)
            curvedFadeOffsetZ=(fadeToZ-fadeFromZ)*(CURVED_FRAME_NS-age)/CURVED_FRAME_NS;
        int x=curveLerp(0,age,false),y=curveLerp(1,age,false),z=curveLerp(2,age,false);
        // Do not switch angle clocks while the native camera and rendered
        // pitch are still settling after a signed hex apron. Leave the
        // original route intact until both the hold and convergence pass.
        boolean hexSettled=game.dirs!=6 ||
                (game.ticks-lastHexCrossingTick>30 &&
                 Math.abs(OriginalView.angleDelta(hudAnglesBefore[3],hudAnglesAfter[3]))<=24 &&
                 Math.abs(OriginalView.angleDelta(hudAnglesBefore[4],hudAnglesAfter[4]))<=48 &&
                 Math.abs(OriginalView.angleDelta(hudAnglesAfter[3],curvedTo[3]))<=24);
        if(curvedStraightAngles && hexSettled && hudAngleMode==mode && hudAngleHeading==heading
                && Math.abs(OriginalView.angleDelta(hudAnglesBefore[3],hudAnglesAfter[3]))<=256
                && Math.abs(OriginalView.angleDelta(hudAnglesBefore[4],hudAnglesAfter[4]))<=384
                && Math.abs(OriginalView.angleDelta(hudAnglesBefore[5],hudAnglesAfter[5]))<=256) {
            curvedView=OriginalView.straightTerrainView(f,hudAnglesBefore,hudAnglesAfter,
                    (long)(CURVED_FRAME_NS*accumulator),CURVED_FRAME_NS,x,y,z);
        }
        else if(curvedSteadyRoll)
            curvedView=OriginalView.steadyTerrainRoll(f,curvedFrom,curvedTo,age,CURVED_FRAME_NS,x,y,z);
        else curvedView=OriginalView.view108(f,curveLerp(3,age,true),curveLerp(4,age,true),
                curveLerp(5,age,true),x,y,z);
        // The camera anchor is the negative of the committed head in world
        // XYZ. Present the fresh snake shape at the same sample, without
        // delaying a new orientation, changing collision, or moving the map.
        bodyOffsetX=(curvedAnchorX-x)/4096f;
        bodyOffsetY=(curvedAnchorY-y)/4096f;
        bodyOffsetZ=(curvedAnchorZ-z)/4096f;
    }

    void translateCurvedBody(float[] v,int from,int end) {
        if (bodyOffsetX==0f && bodyOffsetY==0f && bodyOffsetZ==0f) return;
        for (int j=from;j<end;j+=6) {
            v[j]+=bodyOffsetX;v[j+1]+=bodyOffsetY;v[j+2]+=bodyOffsetZ;
        }
    }

    private int curveLerp(int i,long age,boolean angle) {
        int a=curvedFrom[i], b=curvedTo[i];
        int d=angle?OriginalView.angleDelta(a,b):b-a;
        return a+(int)(d*age/CURVED_FRAME_NS);
    }

    private boolean sampledCurvedHead;
    private int curvedAnchorX,curvedAnchorY,curvedAnchorZ;
    private OriginalLiveOpeningBody displayAngleOwner;
    private final int[] displayAngleFrom=new int[3],displayAngleTo=new int[3],displayAngles=new int[3];
    private int displayAngleMode,displayAngleSelection;
    private long displayAngleStart,displayAngleStamp;
    private double displayIdealRoll;
    private static final long DISPLAY_EASE_NS=OriginalWorldClock.PERIOD_NS;

    private void sampleDisplayAngles(OriginalLiveOpeningBody.DisplaySample frame,OriginalView.Fields f) {
        long stamp=frame.stamp;
        int a=f.f17c,b=f.f180,c=f.f184;
        if(displayAngleOwner!=frame.owner || displayAngleMode!=this.chain.camera.mode ||
                displayAngleSelection!=this.selection || stamp<displayAngleStamp) {
            displayAngleOwner=frame.owner;
            displayAngleMode=this.chain.camera.mode;
            displayAngleSelection=this.selection;
            displayAngleStart=stamp;
            displayAngleFrom[0]=displayAngleTo[0]=a;
            displayAngleFrom[1]=displayAngleTo[1]=b;
            displayAngleFrom[2]=displayAngleTo[2]=c;
        }
        long age=Math.min(DISPLAY_EASE_NS,Math.max(0L,stamp-displayAngleStart));
        displayIdealRoll=displayAngleFrom[2]+(double)OriginalView.angleDelta(displayAngleFrom[2],displayAngleTo[2])*age/DISPLAY_EASE_NS;
        for(int i=0;i<3;i++)displayAngles[i]=displayAngleFrom[i]+
                (int)(OriginalView.angleDelta(displayAngleFrom[i],displayAngleTo[i])*age/DISPLAY_EASE_NS);
        if(a!=displayAngleTo[0] || b!=displayAngleTo[1] || c!=displayAngleTo[2]) {
            // Camera targets still come from the native clock. A change in
            // the HUD's latest target does not teleport a display frame.
            System.arraycopy(displayAngles,0,displayAngleFrom,0,3);
            displayAngleTo[0]=a; displayAngleTo[1]=b; displayAngleTo[2]=c;
            displayAngleStart=stamp;
        }
        displayAngleStamp=stamp;
    }
    private final int[] displayColumn = new int[16];

    // Reconcile the HUD's previous camera world sample with the very same
    // display pose used by the snake. Only this frame's matrix translation
    // changes; no camera accumulator/yaw, terrain origin or simulation state.
    void alignDisplayBody(OriginalLiveOpeningBody.DisplaySample frame, float[] vp, float[] modelView) {
        OriginalLiveOpeningBody.Point p=frame.pose;
        OriginalLiveOpeningBody.Point committed=frame.owner.pose();
        int ax=sampledCurvedHead?committed.x:this.body.position[0];
        int ay=sampledCurvedHead?committed.y:this.body.position[1];
        int az=sampledCurvedHead?committed.z:this.body.position[2];
        if (p.x==ax && p.y==ay && p.z==az) return;
        // A periodic/bounded chart reset is not a camera target displacement.
        if (Math.abs(ax-p.x)>8192 || Math.abs(az-p.z)>8192) return;
        int dx=(ax-p.x)<<1, dy=ay-p.y;
        if (this.terrain.mode==7) {
            this.terrain.sampleColumn(ax,this.displayColumn);
            int x=columnOrigin(this.displayColumn,0,ay,0);
            int y=columnOrigin(this.displayColumn,4,ay,0);
            this.terrain.sampleColumn(p.x,this.displayColumn);
            dx=x-columnOrigin(this.displayColumn,0,p.y,0);
            dy=y-columnOrigin(this.displayColumn,4,p.y,0);
        }
        int dz=this.terrain.zTranslation(az)-this.terrain.zTranslation(p.z);
        translateFrame(vp,dx/4096f,dy/4096f,dz/4096f);
        translateFrame(modelView,dx/4096f,dy/4096f,dz/4096f);
    }

    private static void translateFrame(float[] m,float x,float y,float z) {
        for(int i=0;i<4;i++)m[12+i]+=m[i]*x+m[4+i]*y+m[8+i]*z;
    }

    private void anchorCurvedView(Game game) {
        this.sampledCurvedHead = true;
        int iRound = Math.round(this.geometryX * 4096.0f);
        int iRound2 = Math.round(this.geometryZ * 4096.0f);
        this.terrain.sampleColumn(iRound, this.cellMatrix);
        int[] iArr = this.cellMatrix;
        int iBodyY = bodyY(game);
        int iZTranslation = this.terrain.zTranslation(iRound2);
        int i = -columnOrigin(iArr, 0, iBodyY, iZTranslation);
        int i2 = -columnOrigin(iArr, 4, iBodyY, iZTranslation);
        int i3 = -columnOrigin(iArr, 8, iBodyY, iZTranslation);
        this.curvedAnchorX=i;this.curvedAnchorY=i2;this.curvedAnchorZ=i3;
    }

    private static int columnOrigin(int[] iArr, int i, int i2, int i3) {
        return iArr[i + 3] + ((int) (((iArr[i + 1] * i2) + (iArr[i + 2] * i3)) >> 12));
    }

    void beginCell(float f, float f2) {
        if (this.terrain.mode != 7) {
            return;
        }
        this.cellX = f;
        this.cellZ = f2;
        this.cellZTranslation = this.terrain.zTranslation(Math.round((this.geometryZ + f2) * 4096.0f));
        this.terrain.sampleColumn(Math.round((this.geometryX + f) * 4096.0f), this.cellMatrix);
        this.matrixForCell = true;
    }

    void endCell() {
        this.matrixForCell = false;
    }

    void world(Game game, float f, float f2, float f3, float[] fArr) {
        int iMul;
        if (this.matrixForCell) {
            int iRound = Math.round((f - this.cellX) * 8192.0f);
            int iRound2 = Math.round(f2 * 8192.0f);
            fArr[0] = ((this.cellMatrix[3] + OriginalCameraTarget.mul(this.cellMatrix[0], iRound)) + OriginalCameraTarget.mul(this.cellMatrix[1], iRound2)) / 4096.0f;
            fArr[1] = ((this.cellMatrix[7] + OriginalCameraTarget.mul(this.cellMatrix[4], iRound)) + OriginalCameraTarget.mul(this.cellMatrix[5], iRound2)) / 4096.0f;
            fArr[2] = (this.cellZTranslation + Math.round((f3 - this.cellZ) * 8192.0f)) / 4096.0f;
            return;
        }
        if (this.terrain.mode == 2) {
            fArr[0] = f * 2.0f;
            fArr[1] = f2 * 2.0f;
            fArr[2] = 2.0f * f3;
            return;
        }
        int iRound3 = Math.round((this.geometryX + f) * 4096.0f);
        int iRound4 = Math.round((this.geometryZ + f3) * 4096.0f);
        int iRound5 = Math.round(8192.0f * f2);
        if (this.terrain.mode == 7) {
            int iMax = Math.max(-1, Math.min(this.terrain.width, iRound3 >> 12));
            int iMax2 = Math.max(0, Math.min(4096, iRound3 - (iMax << 12)));
            int i = (iMax + 1) * 16;
            int i2 = i + 16;
            int[] iArr = this.terrain.columns;
            int iLerp = lerp(iArr[i + 1], iArr[i2 + 1], iMax2);
            int iLerp2 = lerp(iArr[i + 3], iArr[i2 + 3], iMax2);
            int iLerp3 = lerp(iArr[i + 5], iArr[i2 + 5], iMax2);
            int iLerp4 = lerp(iArr[i + 7], iArr[i2 + 7], iMax2);
            iMul = iLerp2 + OriginalCameraTarget.mul(iLerp, iRound5);
            iRound5 = iLerp4 + OriginalCameraTarget.mul(iLerp3, iRound5);
        } else {
            iMul = (iRound3 - (this.terrain.centerX << 12)) << 1;
        }
        fArr[0] = iMul / 4096.0f;
        fArr[1] = iRound5 / 4096.0f;
        fArr[2] = this.terrain.zTranslation(iRound4) / 4096.0f;
    }

    private final float[] tileCenter=new float[3];
    boolean offscreenFloor(Game game,float[] m,float x,float z) {
        if(terrain.mode==2)return flatTurns.active && FlatTurnFrames.outsideFloor(m,2*x,2*z);
        if(!sampledCurvedHead || (terrain.mode==7 && (!matrixForCell || cellX!=x || cellZ!=z)))
            return false;
        // The curved column is rigid for this tile. Enclose both square
        // and hex rims with padding for the fixed-point products.
        world(game,x,0,z,tileCenter);
        float cx=tileCenter[0],cy=tileCenter[1],cz=tileCenter[2];
        float dx=matrixForCell ? Math.abs(cellMatrix[0])/4096f : 1f;
        float dy=matrixForCell ? Math.abs(cellMatrix[4])/4096f : 0f;
        float maxW=m[3]*cx+m[7]*cy+m[11]*cz+m[15]+floorExtent(m,3,dx,dy);
        return Math.abs(m[0]*cx+m[4]*cy+m[8]*cz+m[12])>maxW+floorExtent(m,0,dx,dy)
            || Math.abs(m[1]*cx+m[5]*cy+m[9]*cz+m[13])>maxW+floorExtent(m,1,dx,dy);
    }
    private static float floorExtent(float[] m,int row,float dx,float dy) {
        return Math.abs(m[row])*(dx+.002f)+Math.abs(m[row+4])*(dy+.002f)
                +Math.abs(m[row+8])*1.16f+.001f;
    }

    static int lerp(int i, int i2, int i3) {
        return i + OriginalCameraTarget.mul(i2 - i, i3);
    }

    static final class CanvasFit {
        final float shiftY;
        final float sx;
        final float sy;

        CanvasFit(float f) {
            this(f, true);
        }

        CanvasFit(float f, boolean z) {
            this.sx = Math.min(1.0f, 0.75f / f);
            this.sy = Math.min(1.0f, f / 0.75f);
            this.shiftY = z ? (1.0f - this.sy) * 0.8f : 0.0f;
        }

        int[] pixels(int i, int i2) {
            float f = i;
            int iMax = Math.max(0, (int) Math.floor((1.0f - this.sx) * f * 0.5f));
            float f2 = i2;
            int iMax2 = Math.max(0, (int) Math.floor(((this.shiftY + 1.0f) - this.sy) * f2 * 0.5f));
            return new int[]{iMax, iMax2, Math.min(i, (int) Math.ceil(((this.sx + 1.0f) * f) * 0.5f)) - iMax, Math.min(i2, (int) Math.ceil((((this.shiftY + 1.0f) + this.sy) * f2) * 0.5f)) - iMax2};
        }
    }

    static CanvasFit canvasFit(float f) {
        return new CanvasFit(f);
    }

    static CanvasFit worldCanvas(float f) {
        return new CanvasFit(f, false);
    }

    void matrices(float f, float[] fArr, float[] fArr2) {
        matrices(canvasFit(f), fArr, fArr2);
    }

    void matrices(CanvasFit canvasFit, float[] fArr, float[] fArr2) {
        matrices(canvasFit,fArr,fArr2,null);
    }

    void matrices(CanvasFit canvasFit, float[] fArr, float[] fArr2,
            OriginalLiveOpeningBody.DisplaySample display) {
        char c;
        float f;
        int[] iArr = this.chain.camera.projection88;
        OriginalView.Fields fields=this.chain.camera.view;
        // Only build a committed curve view if a display view was not already built.
        if (this.curvedView==null && this.sampledCurvedHead && (curvedAnchorX!=fields.f168
                ||curvedAnchorY!=fields.f16c||curvedAnchorZ!=fields.f170))
            this.curvedView=OriginalView.view108(fields,fields.f180,curvedAnchorX,curvedAnchorY,curvedAnchorZ);
        boolean synthesized=this.curvedView!=null||this.renderYawActive;
        int[] v=null;
        if(display!=null&&display.owner!=null){
            sampleDisplayAngles(display,fields);
            int pitch=displayAngles[0],yaw=displayAngles[1],roll=displayAngles[2];
            if(sampledCurvedHead && display.owner.auditedDisplayBentLeg() &&
                    gameplayView(chain.camera.mode) && fields.f1b4==0 &&
                    displayAngleFrom[0]==displayAngleTo[0] && displayAngleFrom[1]==displayAngleTo[1] &&
                    pitch==fields.f17c && yaw==fields.f180 &&
                    Math.abs(OriginalView.angleDelta(displayAngleFrom[2],displayAngleTo[2]))<=48){
                v=OriginalView.idealDisplayView(fields,pitch,yaw,displayIdealRoll,
                        curvedAnchorX,curvedAnchorY,curvedAnchorZ);
                synthesized=true;
            } else if(pitch!=fields.f17c||yaw!=fields.f180||roll!=fields.f184){
                int x=sampledCurvedHead?curvedAnchorX:fields.f168;
                int y=sampledCurvedHead?curvedAnchorY:fields.f16c;
                int z=sampledCurvedHead?curvedAnchorZ:fields.f170;
                v=OriginalView.view108(fields,pitch,yaw,roll,x,y,z);
                synthesized=true;
            }
        }else displayAngleOwner=null;
        if(v==null)v=this.curvedView!=null?this.curvedView:this.renderYawActive?
                OriginalView.view108(fields,this.renderYaw):OriginalView.view108(fields);
        int[] iArrCompose = synthesized ? OriginalView.compose(v, this.chain.matrixC8) : this.chain.final48;
        float f2 = canvasFit.sx;
        float f3 = canvasFit.sy;
        float f4 = canvasFit.shiftY;
        float f5 = 4096.0f;
        float f6 = iArr[0] / 4096.0f;
        float f7 = iArr[5] / 4096.0f;
        float f8 = iArr[3] / 4096.0f;
        float f9 = iArr[7] / 4096.0f;
        int i = 0;
        while (i < 4) {
            int i2 = iArrCompose[i + 8];
            float f10 = iArrCompose[i + 12] / f5;
            int i3 = i * 4;
            fArr[i3] = ((((f6 * 2.0f) / 240.0f) * (iArrCompose[i] / f5)) + ((((f8 * 2.0f) / 240.0f) - 1.0f) * f10)) * f2;
            fArr[i3 + 1] = ((((((-2.0f) * f7) / 320.0f) * (iArrCompose[i + 4] / f5)) + ((1.0f - ((2.0f * f9) / 320.0f)) * f10)) * f3) + (f4 * f10);
            int i4 = i3 + 2;
            if (this.chain.camera.mode == 0) {
                f = (v[i + 8] / f5) / 96.0f;
                c = 3;
            } else {
                c = 3;
                f = (0.98f * f10) - (i == 3 ? 0.25f : 0.0f);
            }
            fArr[i4] = f;
            fArr[i3 + 3] = f10;
            int i5 = 0;
            while (i5 < 4) {
                fArr2[i3 + i5] = ((i5 == 2 ? -1 : 1) * v[(i5 * 4) + i]) / 8192.0f;
                i5++;
            }
            i++;
            f5 = 4096.0f;
        }
        fArr2[15] = 1.0f;
        if(flatViewShiftX!=0f || flatViewShiftZ!=0f){
            translateFrame(fArr,flatViewShiftX,0,flatViewShiftZ);
            translateFrame(fArr2,flatViewShiftX,0,flatViewShiftZ);
        }
    }
}
