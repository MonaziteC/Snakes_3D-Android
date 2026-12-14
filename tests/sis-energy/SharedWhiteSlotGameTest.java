package io.monazite.snakes;

import java.io.*;
import java.nio.file.*;
import java.util.Random;

final class SharedWhiteSlotGameTest {
  static Game game(String level)throws Exception {
    Path assets=Paths.get(System.getProperty("snakes.assets","assets"));
    try(InputStream a=Files.newInputStream(assets.resolve("maps/"+level));
        InputStream b=Files.newInputStream(assets.resolve("original/"+level+".lsc"))){
      Game g=new Game(a,b,level,s->{},new Random(4));
      g.wait=false;g.launching=false;g.units=5;g.length=g.goal=1;
      g.drops.clear();g.foes.clear();
      return g;
    }
  }
  static void check(boolean b){if(!b)throw new AssertionError();}
  static Game.Rule rule(Game g,int id){for(Game.Rule r:g.rules)if(r.id==id)return r;throw new AssertionError(id);}
  static void place(Game g,int x,int face,int z){g.head=g.idx(x,z,face);g.body[0]=g.head;}
  static void bonus()throws Exception {
    Game g=game("bonus_01");Game.Rule r=rule(g,100);
    SharedWhiteSlotExperiment a=new SharedWhiteSlotExperiment(g);
    a.activateSweep(r);
    Game.Drop drop=new Game.Drop();drop.pos=g.idx(24,4,1);
    g.drops.add(drop);
    SharedWhiteSlotExperiment.Item blocker=a.observeDrop(drop);
    check(blocker!=null);
    for(int i=0;i<4;i++){a.ageExisting();a.runSweep(r);}
    check(a.slots.get(drop.pos)==blocker);
    SharedWhiteSlotExperiment.Item old=a.slots.get(g.idx(23,4,1));
    check(old.q12==1024&&a.slots.get(g.idx(25,4,1)).q12==2048);
    place(g,23,1,3);g.heading=1;int from=g.head;g.move();
    int pointsAfterActualGame=g.progress;
    check(a.observeCommittedHead(from)==old);
    a.runSweep(r);
    SharedWhiteSlotExperiment.Item newborn=a.slots.get(old.cell);
    check(newborn!=old&&newborn.q12==512&&a.removed.contains(old));
    check(!a.release(old,false)&&a.slots.get(old.cell)==newborn);
    a.deactivateSweep(r);
    for(int i=0;i<8;i++)a.ageExisting();
    check(a.slots.get(drop.pos)==blocker&&blocker.q12==0&&g.drops.contains(drop));
    a.ageExisting();check(!a.slots.containsKey(drop.pos)&&g.drops.contains(drop));
    check(g.progress==pointsAfterActualGame);
  }
  static void l10()throws Exception {
    // Authored cells; intentionally force concurrent claims to stress the native
    // single-owner gate, not to claim normal L10 reaches concurrent activation.
    Game g=game("level-10");SharedWhiteSlotExperiment a=new SharedWhiteSlotExperiment(g);
    Game.Rule route=rule(g,104),single=rule(g,306);
    int cell=g.idx(24,7,1);
    check(g.routes[single.point][0]==cell);
    g.activate(single,0);
    SharedWhiteSlotExperiment.Item ordinary=a.observeRule(single,false);
    g.activate(route,0);a.activateSweep(route);
    for(int i=0;i<g.routes[route.point].length;i++)a.runSweep(route);
    check(a.flags.containsKey(cell)&&a.slots.get(cell)==ordinary);
    check(a.claim(g.idx(24,7,0),single,SharedWhiteSlotExperiment.RULE,4096)!=null);
    check(a.release(ordinary,false)&&!a.release(ordinary,false));
  }
  static void l25()throws Exception{
    Game g=game("level-25");SharedWhiteSlotExperiment a=new SharedWhiteSlotExperiment(g);
    Game.Rule white=rule(g,304),preceding=rule(g,109);
    check(g.routes[white.point][0]==g.idx(31,23,0));
    check(a.observeRule(white,true)==null);
    g.fire(preceding,0);
    SharedWhiteSlotExperiment.Item trigger=a.observeRule(white,true);
    check(trigger!=null&&trigger.q12==512&&trigger.type==0x1a000);
    place(g,30,0,23);g.heading=0;int from=g.head;g.move();
    check(a.observeCommittedHead(from)==trigger);
    check(rule(g,110).on&&rule(g,305).on&&!white.on);
  }
  public static void main(String[] args)throws Exception{
    bonus();l10();l25();
    System.out.println("SIS_SHARED_SLOT_GAME_B01_L10_L25_EXPERIMENT_PASS");
  }
}
