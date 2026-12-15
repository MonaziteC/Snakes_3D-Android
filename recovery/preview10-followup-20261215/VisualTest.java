package io.monazite.snakes;

import java.nio.file.*;
import java.util.Random;

/** Headless checks of world timers, HUD layout and pre-submit geometry. */
public class VisualTest {
    static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }

    static void palette() {
        SisTransitionPalette p = new SisTransitionPalette();
        for (int i=0; i<19; ++i) {
            p.sample(null,null,i);
            check(i<16 ? p.mode()==4 && p.step()==i : p.mode()==0);
        }
        for (boolean bonus : new boolean[]{false,true}) {
            for (int seconds : new int[]{0,40}) {
                OrdinaryCompletionSequence c = bonus
                    ? OrdinaryCompletionSequence.startBonus(seconds,500,0,0,70)
                    : OrdinaryCompletionSequence.start(seconds,500,0,0,70);
                int up=0, down=0, end=0;
                while (c.active()) {
                    check(c.updates<300);
                    if (bonus && c.phase==1 && c.phaseTicks==0) c.freezeBonusClock(seconds);
                    p.sample(c,null,0);
                    int mode=p.mode(), step=p.step();
                    for (int repeat=0; repeat<10; ++repeat) {
                        p.sample(c,null,0);
                        check(mode==p.mode() && step==p.step());
                    }
                    check(step>=0 && step<=15);
                    if (mode==1) check(step==up++ && !c.fieldFilter());
                    if (mode==2) {
                        check(step==0 || c.fieldFilter());
                        down++;
                    }
                    if (mode==3) check(step==end++ && c.fieldFilter());
                    if (c.phase==4 && c.transferQ()>=16)
                        check(c.clockX()==OpeningTextSlots.CLOCK_LEFT && c.clockY()==OpeningTextSlots.BONUS_TOP);
                    c.advance(null,bonus && c.updates<21);
                }
                check(up==16 && down==16 && end==16 && p.step()==15);
            }
        }
        for (int lives=0; lives<=1; ++lives) {
            OriginalRespawnTimeline d=new OriginalRespawnTimeline(lives,0);
            for (int i=0; i<96; ++i) {
                p.sample(null,d,0);
                check(p.mode()==(i<16 ? 1 : i<32 ? 2 : i>=80 ? 3 : 0));
                if (p.mode()!=0) check(p.step()==i%16);
                d.dispatch();
            }
            if (lives==1) {
                p.sample(null,d,0);
                check(p.mode()==3 && p.step()==15);
            } else check(d.state==7);
        }
    }

    static void map(String name) throws Exception {
        Path assets=Paths.get("assets");
        Game g;
        try (var m=Files.newInputStream(assets.resolve("maps/"+name));
             var l=Files.newInputStream(assets.resolve("original/"+name+".lsc"))) {
            g=new Game(m,l,name,id->{},new Random(9));
        }
        g.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(assets.resolve("original/"+name+".dat")));
        g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
        g.completionScene=OrdinaryCompletionSequence.start(35,500,0,0,70);
        g.effect(g.head,0);
        g.effect(g.head,1);
        g.advanceEffectClock(.2f);
        check(g.fxTime[0]>0 && g.fxTime[0]<.55f && g.fxTime[0]==g.fxTime[1]);
        for (int i=0; i<24; ++i) g.advanceEffectClock(1f/60);
        check(g.fxTime[0]==0 && g.fxTime[1]==0 && g.completionScene.phase==0);
        g.length=7;
        int[] cells={0,0,1,2,3,4,5};
        System.arraycopy(cells,0,g.body,0,cells.length);
        SisEffects.mark(g);
        int[] shades={15,10,8,6,4,0};
        for (int i=0; i<shades.length; ++i) check(SisEffects.rim(g,i)==shades[i]);
        check(SisEffects.occupied(g,5));
        g.length=1;
        g.body[0]=6;
        SisEffects.mark(g);
        check(SisEffects.rim(g,0)==0 && SisEffects.rim(g,6)==15);
        Scene scene=CampaignFrames.scene(g);
        var vp=Scene.class.getDeclaredField("vp");
        vp.setAccessible(true);
        vp.set(scene,new float[16]);
        scene.data=new float[2048];
        scene.lines=new float[2048];
        boolean hex=g.dirs==6;
        scene.original.beginCell(0,0);
        scene.occupiedRim(0,0,hex,10);
        check(scene.lineCount==g.dirs*12 && scene.lines[3]==10f/15f);
        scene.terrainWire=true;
        scene.lineCount=0;
        scene.ordinaryTerrainFloor(0,0,0xff0000,hex);
        check(scene.count==0 && scene.lineCount==g.dirs*12);
        for (boolean solid : new boolean[]{false,true}) {
            scene.count=0;
            scene.terrainWall(0,0,0xba008d,hex,solid);
            check(scene.count>0 && scene.terrainWire && scene.lineCount==g.dirs*12);
            check(scene.data[3]!=scene.data[4]);
        }
        scene.original.endCell();
    }

    public static void main(String[] args) throws Exception {
        check(Scene.seekerColor("snake_seeker")==0x00dd77 && Scene.seekerColor("seeker")==0xff0000);
        check(OpeningTextSlots.CLOCK_LEFT+OpeningTextSlots.DIGITS_LEFT+45==240);
        check(OpeningTextSlots.DIGIT_OFFSET*2+OpeningTextSlots.DIGITS_HEIGHT==OpeningTextSlots.CLOCK_SIZE);
        for (float height : new float[]{320,490,536}) {
            OpeningHudPlacement p=new OpeningHudPlacement(240,height);
            check(Math.abs(p.clockX(1,64)+p.scale*34-120)<.001f);
        }
        palette();
        map("level-01");
        map("level-20");
        System.out.println("Visual checks passed: effects, rims, walls, seekers, clock, intro, completion and death");
    }
}
