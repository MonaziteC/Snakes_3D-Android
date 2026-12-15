package io.monazite.snakes;

import java.nio.file.*;
import java.util.Arrays;

public class ResultsTest {
    static void check(boolean ok,String message) {
        if(!ok) throw new AssertionError(message);
    }

    static void hud() {
        for(float aspect:new float[]{.46f,.75f,1.6f}) {
            OpeningHudPlacement hud=new OpeningHudPlacement(360,360/aspect);
            for(int value:new int[]{0,213,999999,1000000,10000000}) {
                PlayScorePlacement score=new PlayScorePlacement(hud,value);
                check(score.count==Math.max(6,Integer.toString(value).length()),"score length");
                check(score.digitsX==hud.barX && Math.abs(score.count*score.digitWidth-hud.barWidth())<.001f,"alignment");
                check(score.multiX>hud.barX+hud.barWidth() && score.multiX+40*score.multiScale<360,"multiplier");
                check(score.top+score.digitWidth*.94f<hud.playBarY,"score height");
            }
        }
        for(int i=0;i<3;i++) {
            int t=64+8*i;
            check(OriginalOpeningOverlay.lifeShade(1,t-1,i)<0 && OriginalOpeningOverlay.lifeShade(1,t+8,i)==15,"life timing");
            check(OriginalOpeningOverlay.lifeShade(2,16,i)<0,"life outro");
        }
        check(OriginalOpeningOverlay.lifeNumber(1,90,3)<0,"three separate icons");
        check(OriginalOpeningOverlay.lifeNumber(1,76,16)==8 && OriginalOpeningOverlay.lifeNumber(1,80,16)==16,"count-up");
    }

    static void longBody(Game g)throws Exception {
        Scene s=CampaignFrames.scene(g);
        var horizon=Scene.class.getDeclaredField("useHorizon");
        horizon.setAccessible(true); horizon.setBoolean(s,true);
        for(int dz=-4;dz<=4;dz++) {
            check(s.localTile(g,0,dz) && !s.localTile(g,0,dz+g.n) && !s.localTile(g,dz-g.n,0),"repeat");
        }
        g.units=63;g.energy=63;g.goal=16;
        for(int i=0;i<60;i++)g.stepRound(1f/Game.HZ,0,true);
        g.progress=g.target;g.checkCompletion();g.clearTurns();
        int longest=0;
        var x=Scene.class.getDeclaredField("sectionX");
        var z=Scene.class.getDeclaredField("sectionZ");
        x.setAccessible(true);z.setAccessible(true);
        for(int t=0;t<249;t++) {
            g.stepRound(1f/Game.HZ,0,true);
            OriginalLiveOpeningBody b=g.nativeOpeningBody();
            int px=0,pz=0;
            for(int k=0;k<b.retained();k+=2) {
                CampaignFrames.section.invoke(s,g,b,k==0?SnakeMesh.HEAD:SnakeMesh.RING,0,k);
                int nx=x.getInt(s),nz=z.getInt(s);
                check(Math.max(Math.abs(nx-px),Math.abs(nz-pz))<8192,g.levelName+" seam "+t);
                longest=Math.max(longest,Math.max(Math.abs(nx),Math.abs(nz)));
                px=nx;pz=nz;
            }
        }
        check(longest>g.n*2048,g.levelName+" did not exercise half board");
    }

    static void motion(Game g) {
        g.progress=g.target;g.checkCompletion();g.clearTurns();
        RuntimeCamera c=g.runtimeCamera;
        SettlementFrames samples=new SettlementFrames();
        RuntimeCamera.CanvasFit fit=RuntimeCamera.worldCanvas(.46f);
        float[] vp=new float[16],view=new float[16];
        int moving=0;
        for(int t=0;t<240;t++) {
            g.stepRound(1f/Game.HZ,0,true);
            c.beginPlayGeometry(g,g.frac,true);
            c.matrices(fit,vp,view);
            float[] raw=vp.clone();
            samples.begin(g,c,OriginalWorldClock.PERIOD_NS/2,vp,view);
            if(!Arrays.equals(vp,raw))moving++;
            float[] mid=vp.clone();
            c.matrices(fit,vp,view);
            samples.begin(g,c,OriginalWorldClock.PERIOD_NS/2,vp,view);
            check(Arrays.equals(mid,vp),"repeated sample drift");
            c.matrices(fit,vp,view);
            samples.begin(g,c,OriginalWorldClock.PERIOD_NS,vp,view);
            check(Arrays.equals(raw,vp),"changed endpoint");
        }
        check(moving>220,g.levelName+" stopped "+moving);
    }

    public static void main(String[] args)throws Exception {
        hud();
        int bonus=0;
        for(String level:Files.readAllLines(Paths.get("assets/order"))) {
            if(level.startsWith("bonus")) {
                check(!OriginalOpeningOverlay.hasBar(FinishTest.load(level,false)),level);
                bonus++;
            }
        }
        check(bonus==6,"bonus count");
        for(String name:new String[]{"level-01","level-02","level-03","level-04"}) longBody(FinishTest.load(name,false));
        for(String name:new String[]{"level-01","level-07","level-15","level-20","level-26"})motion(FinishTest.load(name,false));
        Game g=FinishTest.load("level-01",false);
        g.pickup(0,5);
        check(OriginalOpeningOverlay.hasBar(g) && g.notice==389 && Math.round(g.toast*Game.HZ)==36,"pickup");
        System.out.println("ResultsTest passed: long bodies, repeated terrain, camera samples, score, lives, notices and six bonus HUDs");
    }
}
