package io.monazite.snakes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Random;

public final class OpeningSoftWallTest {
    private static final float DT = .046874f;
    private static final int WALL = 7766;

    private static void require(boolean ok, String why) {
        if (!ok) throw new AssertionError(why);
    }

    private static Game load(String level, Random rng, ArrayList<String> audio) throws Exception {
        try (var map=Files.newInputStream(Path.of("assets/maps",level));
             var lsc=Files.newInputStream(Path.of("assets/original",level+".lsc"))) {
            Game g = new Game(map,lsc,level,audio::add,rng);
            g.levelCamera = OriginalCamera.levelCameraByte(Files.readAllBytes(
                    Path.of("assets/original",level+".dat")));
            return g;
        }
    }

    private static void start(Game g, boolean select) {
        g.ordinaryCompletionEnabled = true;
        g.campaignScoring = !select;
        g.enableOriginalWhitePreview(g.levelName);
        if (g.supportsNativeBonusSettlement()) g.enableAuditedBonusSettlement();
        else if (OriginalLiveOpeningBody.supportsAuthoredFlatOpening(g))
            g.enableNativeOpeningBodyTrial();
        g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
    }

    // Match the HUD's one effect-clock update per displayed interval, apart
    // from the fixed simulation callback. Do not age the burst twice.
    private static void frame(Game g) {
        g.advanceEffectClock(DT);
        g.stepRound(DT,0,true);
    }

    private static void openingUntilImpact(Game g, ArrayList<String> audio, boolean hard) {
        int opposite = WALL - g.area;
        require(g.tile(WALL)==(hard?1:0), "untouched L35 wall fixture");
        g.map[opposite] = 1;
        int score=g.score, lives=g.lives, fx=g.fxIdx;
        float timer=g.time;
        for (int i=0; i<21; i++) frame(g);
        require(g.runtimeCamera.opening() && g.runtimeCamera.introTick()==21,"L35 impact must be in opening");
        require(g.lives==lives && g.score==score && g.time==timer
                && g.hitTint==0 && !audio.contains("break_wall3_2")
                && !audio.contains("solid_wall4_2"), "quiet wall changed life/score/time/tint/sound");
        require(g.tile(opposite)==0,"mirrored face wall got removed");
        if (hard) {
            require(g.tile(WALL)==1 && g.head!=WALL && g.fxIdx==fx, "hard wall was broken or entered");
        } else {
            require(g.head==WALL && !g.wall(WALL), "the L35 opening still passes through the intact wall");
            int slot=fx%g.fx.length;
            require(g.fxIdx==fx+1 && g.fx[slot]==WALL && g.fxType[slot]==Game.TURN_HOLE
                    && g.fxTime[slot]==.55f,"no single burst on the hit tile");
            frame(g);
            require(Math.abs(g.fxTime[slot]-(.55f-DT))<1e-6,"burst did not age once per display interval");
            for(int i=0;i<12;i++)frame(g);
            require(g.runtimeCamera.opening() && g.fxTime[slot]==0f,"burst should expire during the opening");
            require(g.fxIdx==fx+1,"same wall burst emitted more than once");
        }
    }

    private static void natural(boolean select, boolean hard) throws Exception {
        ArrayList<String> audio=new ArrayList<>();
        Game g=load("level-35",new Random(1),audio);
        start(g,select);
        if(hard) g.map[WALL]=2;
        openingUntilImpact(g,audio,hard);
        System.out.println("L35 "+(select?"Select":"Continue")+(hard?" hard-wall control":" soft wall passes"));
    }

    private static void quietStateParity() throws Exception {
        Game wall=load("level-35",new Random(3),new ArrayList<>());
        Game empty=load("level-35",new Random(3),new ArrayList<>());
        start(wall,false);
        start(empty,false);
        empty.map[WALL]=0;
        for(int i=0;i<133;i++) {
            frame(wall);
            frame(empty);
            require(wall.head==empty.head && wall.heading==empty.heading
                    && wall.units==empty.units && wall.currentQ==empty.currentQ
                    && wall.length==empty.length && wall.score==empty.score
                    && wall.lives==empty.lives && wall.time==empty.time
                    && wall.runtimeCamera.introTick()==empty.runtimeCamera.introTick(),
                    "quiet soft-wall burst affected opening motion, clock or snake at callback "+i);
        }
        System.out.println("L35 full opening: state identical to an empty wall cell aside from the burst");
    }

    private static void retry() throws Exception {
        ArrayList<String> audio=new ArrayList<>();
        Random rng=new Random(1);
        Game g=load("level-35",rng,audio);
        start(g,false);
        while(g.runtimeCamera.opening()) frame(g);
        require(!g.wall(WALL),"first opening didn't break the wall");
        g.die();
        boolean reloaded=false;
        for(int i=0;i<480;i++) {
            int prior=g.respawn==null?-1:g.respawn.state;
            frame(g);
            if(prior==3 && g.respawn!=null && g.respawn.state==5 && g.respawn.phase==0) {
                Game fresh=load("level-35",rng,audio);
                fresh.continueRespawnAfterLevelLoad(g);
                fresh.enableOriginalWhitePreview("level-35");
                fresh.runtimeCamera=new RuntimeCamera(fresh,fresh.levelCamera,0);
                g=fresh;
                reloaded=true;
            }
            if(reloaded && g.nativeOpeningBody()!=null && g.runtimeCamera.introTick()==0
                    && g.nativeOpeningRespawnWorld()) break;
        }
        require(reloaded && g.nativeOpeningRespawnWorld() && g.tile(WALL)==0,"restart did not restore wall");
        audio.clear();
        openingUntilImpact(g,audio,false);
        System.out.println("L35 retry opening breaks the freshly reloaded wall");
    }

    private static void bonus() throws Exception {
        ArrayList<String> audio=new ArrayList<>();
        Game g=load("bonus_01",new Random(2),audio);
        start(g,false);
        require(g.nativeBonusSettlementEnabled(),"native bonus fixture");
        // Put a soft wall ahead of this real actor, without altering the DAT in the repository.
        OriginalLiveOpeningBody b=g.nativeOpeningBody();
        int first = b.reservedCell();
        int forward=g.next(first,g.heading), opposite=(forward+g.area)%(2*g.area);
        g.map[forward]=1;
        g.map[opposite]=1;
        int fx=g.fxIdx;
        for(int i=0;i<30 && g.wall(forward);i++)frame(g);
        require(g.runtimeCamera.opening() && !g.wall(forward) && g.wall(opposite)
                && g.fxIdx==fx+1 && g.hitTint==0 && !audio.contains("break_wall3_2"),
                "bonus opening didn't silently clear the faced wall");

        while(g.runtimeCamera.opening())frame(g);
        g.done=true;
        g.completionScene=OrdinaryCompletionSequence.startBonus(g.time,g.score,0,0,g.limit);
        require(!g.settlementBreaksSoftWalls(),"colored bonus phase changed");
        g.completionScene.phase=2;
        g.completionScene.phaseTicks=1;
        require(g.settlementBreaksSoftWalls(),"bonus quiet phase not admitted");
        first=b.reservedCell();
        forward=g.next(first,g.heading);
        opposite=(forward+g.area)%(2*g.area);
        g.map[forward]=1;
        g.map[opposite]=1;
        fx=g.fxIdx;
        int score=g.score, lives=g.lives;
        audio.clear();
        for(int i=0;i<30 && g.wall(forward);i++)b.advanceSettlement(false,0);
        require(!g.wall(forward) && g.wall(opposite) && g.fxIdx==fx+1
                && lives==g.lives && score==g.score && !audio.contains("break_wall3_2"),
                "bonus settlement didn't silently clear the faced wall");
        System.out.println("Native bonus opening and quiet settlement use silent wall bursts");
    }

    public static void main(String[] args) throws Exception {
        natural(false,false);
        natural(true,false);
        natural(false,true);
        quietStateParity();
        retry();
        bonus();
    }
}
