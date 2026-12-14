package io.monazite.snakes;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

final class OrdinaryCompletionSceneTest {
  static void yes(boolean b){if(!b)throw new AssertionError();}
  static Game stage(String name)throws Exception{
    Game g=OriginalCompletionClockTest.game(name);
    String[] levels=Files.readAllLines(Paths.get("assets/order")).toArray(new String[0]);
    g.ordinaryCompletionEnabled=OrdinaryCompletionSequence.hasFollowingOrdinary(levels,Arrays.asList(levels).indexOf(name));
    g.enableOriginalWhitePreview(name);
    g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
    for(int i=0;i<133;i++)g.stepRound(.046874f,0,true);
    yes(!g.runtimeCamera.opening());
    return g;
  }
  static String whiteSignature(Game g){
    java.util.List<String> s=new java.util.ArrayList<>();
    for(Game.WhiteDraw slot:g.whiteDrawSnapshot())
      s.add(slot.cell+":"+slot.type+":"+slot.scaleQ12+":"+slot.rgb444+":"+slot.generation);
    java.util.Collections.sort(s);
    return s.toString();
  }
  static void finish(Game g,float left,int expected){
    g.progress=g.target;g.time=left;int old=g.score;
    g.checkCompletion();g.checkCompletion();yes(g.done&&g.completionActive());
    int award=(int)Math.ceil(left)*10;yes(g.score==old+award);
    int y=g.completionScene.yawQ12,p=g.head;
    String slots=whiteSignature(g);
    g.stepRound(.046874f,0,true);
    yes(g.completionScene.yawQ12==((y+8)&4095));
    yes(g.runtimeCamera.chain.camera.view.f1b4==g.completionScene.yawQ12);
    AtomicLong now=new AtomicLong();
    OriginalWorldClock scheduler=new OriginalWorldClock(now::get);scheduler.resume();
    long ticket=scheduler.generation();scheduler.pause();
    now.addAndGet(5*OriginalWorldClock.PERIOD_NS);
    yes(!scheduler.dispatch(ticket,()->g.stepRound(.046874f,0,true)));
    yes(g.completionScene.updates==1);
    scheduler.resume();now.addAndGet(OriginalWorldClock.PERIOD_NS);
    yes(scheduler.dispatch(scheduler.generation(),()->g.stepRound(.046874f,0,true)));
    yes(g.completionScene.updates==2);
    while(g.completionActive())g.stepRound(.046874f,0,true);
    yes(g.completionScene.updates==expected&&g.completionScene.state==12);
    yes(g.time==left&&g.score==old+award&&g.head==p&&g.done);
    yes(slots.equals(whiteSignature(g)));
  }
  public static void main(String[] args)throws Exception {
    finish(stage("level-03"),19.75f,249);
    finish(stage("level-03"),0,208);
    Game withSlots=stage("level-10");
    for(Game.Rule r:withSlots.rules)if(r.id==104)withSlots.activate(r,0);
    for(int i=0;i<3;i++)withSlots.stepRound(.046874f,0,true);
    yes(!whiteSignature(withSlots).equals("[]")); // known L10 live route, unlike L03
    finish(withSlots,15,249);
    Game b=stage("bonus_01");b.time=0;b.checkCompletion();yes(b.done&&!b.completionActive());
    Game last=stage("level-36_boss6");last.progress=last.target;last.checkCompletion();
    yes(last.done&&!last.completionActive());
    System.out.println("ORDINARY_COMPLETION_L03_CLOCK_PAUSE_FINAL_GATES_PASS");
  }
}
