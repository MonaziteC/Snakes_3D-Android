package io.monazite.snakes;
import java.nio.file.*;
import java.util.*;
import java.lang.reflect.*;
public class FinishTest {
    static void check(boolean ok,String message) {if(!ok)throw new AssertionError(message);}
    static Game load(String level,boolean practice)throws Exception{
        Path p=Paths.get("assets");
        Game g;
        try(var m=Files.newInputStream(p.resolve("maps/"+level));var l=Files.newInputStream(p.resolve("original/"+level+".lsc"))){
            g=new Game(m,l,level,id->{},new Random(9));
        }
        String[] order=Files.readAllLines(p.resolve("order")).toArray(new String[0]);
        int index=Arrays.asList(order).indexOf(level);
        g.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(p.resolve("original/"+level+".dat")));
        g.ordinaryCompletionEnabled=OrdinaryCompletionSequence.hasFollowingStage(order,index);
        g.enableOriginalWhitePreview(level);
        Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);
        Main host=(Main)((sun.misc.Unsafe)f.get(null)).allocateInstance(Main.class);
        host.index=index;host.order=order;host.practice=practice;
        Method method=Main.class.getDeclaredMethod("configureCampaignOpening",Game.class,String.class);
        method.setAccessible(true);method.invoke(host,g,level);
        RuntimeCamera c=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
        for(int i=0;i<260&&c.opening();i++)g.stepRound(1f/Game.HZ,0,true);
        for(int i=0;i<4;i++) g.stepRound(1f/Game.HZ,0,true);
        return g;
    }
    static void test(String level,boolean practice)throws Exception {
        Game g=load(level,practice);
        g.progress=g.target; g.checkCompletion();g.clearTurns();
        check(g.completionActive(),level+" no sequence");
        int[] moving=new int[6];int[] camera=new int[6];
        int t=0, cells=0, lives=g.lives;
        while(g.completionActive()&&t++<300) {
            int head=g.head; float frac=g.frac;
            int phase=g.completionScene.phase;
            int yaw=g.runtimeCamera.chain.camera.view.f1b4;
            g.stepRound(1f/Game.HZ,0,true);
            if(head!=g.head||frac!=g.frac)moving[phase]++;
            if(head!=g.head)cells++;
            if(yaw!=g.runtimeCamera.chain.camera.view.f1b4)camera[phase]++;
        }
        check(Arrays.equals(moving,new int[]{48,16,16,40,41,88}),level+" frozen "+Arrays.toString(moving));
        check(Arrays.equals(moving,camera) && cells>5,level+" stationary actor");
        check(g.completionScene.state==OrdinaryCompletionSequence.NEXT && t==249,level+" settlement");
        check(!g.dying() && g.lives==lives && g.score==g.completionScene.totalScore,level+" result");
    }

    static void loops()throws Exception {
        final List<String> events=new ArrayList<>();
        PlayLoops audio=new PlayLoops(new PlayLoops.Output(){
            int id;
            public int start(String key){events.add(key);return ++id;}
            public void stop(int stream){events.add("-"+stream);}
        });
        Game g=load("level-02",false);
        g.time=4.01f;
        g.power=1;
        g.use();
        for(int i=0;i<20;i++) audio.sync(g,true);
        check(events.equals(Arrays.asList("invincible1_2")),"shield replayed");
        g.time=4f;
        audio.sync(g,true);
        audio.sync(g,true);
        g.shield=0;
        audio.sync(g,true);
        audio.stop();
        audio.stop();
        check(events.equals(Arrays.asList("invincible1_2","time_low1_2","-1","-2")),"expiry or pause");
        audio.sync(g,true);
        audio.sync(g,false);
        audio.sync(g,true);
        g.done=true;
        audio.sync(g,true);
        check(events.subList(4,8).equals(Arrays.asList("time_low1_2","-3","time_low1_2","-4")),"resume or completion");
        g.done=false;
        g.shield=1;
        audio.sync(g,true);
        audio.sync(load("level-03",false),true);
        check(events.size()==12 && events.get(10).equals("-5") && events.get(11).equals("-6"),"level switch");
    }

    public static void main(String[] args)throws Exception{
        loops();
        check(!Scene.pickupShadow(5) && Scene.pickupShadow(6),"shield floor");
        int levels=0,bonus=0;
        for(String level:Files.readAllLines(Paths.get("assets/order"))) {
            if(level.startsWith("bonus_")){
                Game g=load(level,false);
                check(g.bonus && g.livePlayStatus() && g.nativeBonusSettlementEnabled(),level+" bonus HUD");
                bonus++;
            } else if(level.startsWith("level-") && !level.equals("level-37")){
                test(level,false);test(level,true);
                levels++;
            }
        }
        check(levels==36 && bonus==6,"map count");
        System.out.println("FinishTest passed: 72 complete sequences, six bonus HUDs, shield floor and loop lifetime");
    }
}
