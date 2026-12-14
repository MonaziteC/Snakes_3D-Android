package io.monazite.snakes;

import java.io.*;
import java.nio.file.*;
import java.util.Random;

final class OriginalWhiteActivationTest {
  static Game game(String level)throws Exception {
    Path assets=Paths.get(System.getProperty("snakes.assets","assets"));
    try(InputStream a=Files.newInputStream(assets.resolve("maps/"+level));
        InputStream b=Files.newInputStream(assets.resolve("original/"+level+".lsc"))){
      Game g=new Game(a,b,level,s->{},new Random(4));
      g.enableOriginalWhitePreview(level);
      g.wait=false;g.launching=false;g.units=5;g.length=g.goal=1;
      g.drops.clear();g.foes.clear();
      return g;
    }
  }
  static OriginalWhiteOccupancy enabled(Game g)throws Exception {
    java.lang.reflect.Field field=Game.class.getDeclaredField("white");field.setAccessible(true);
    OriginalWhiteOccupancy value=(OriginalWhiteOccupancy)field.get(g);value.reset();return value;
  }
  static void check(boolean b){if(!b)throw new AssertionError();}
  static Game.Rule rule(Game g,int id){for(Game.Rule r:g.rules)if(r.id==id)return r;throw new AssertionError(id);}
  static void place(Game g,int x,int face,int z){g.head=g.idx(x,z,face);g.body[0]=g.head;}
  static void quietWorld(Game g) {
    g.frac=0;g.currentQ=g.targetQ=2048;
    g.worldTick(.046874f);
  }
  static void bonus()throws Exception {
    Game g=game("bonus_01");Game.Rule r=rule(g,100);
    OriginalWhiteOccupancy a=enabled(g);
    java.util.Arrays.fill(g.pools,0);g.pools[0]=g.pools[1]=g.pools[3]=1;
    g.refreshDrops(true);
    check(g.drops.size()==1);
    Game.Drop drop=g.drops.get(0);
    check(a.slots.get(drop.pos).owner==drop);
    java.util.Arrays.fill(g.pools,0);drop.ttl=1;g.tick();
    check(g.drops.isEmpty()&&!a.slots.containsKey(drop.pos));
    for(int i=0;i<4;i++)quietWorld(g);
    int observed=g.idx(23,4,1);
    OriginalWhiteOccupancy.Item old=a.slots.get(observed);
    check(old.q12==1024&&a.slots.get(g.idx(25,4,1)).q12==2048);
    place(g,23,1,3);g.heading=1;g.move();
    check(!a.slots.containsValue(old));
    Game vanilla=game("bonus_01");
    java.lang.reflect.Field field=Game.class.getDeclaredField("white");field.setAccessible(true);field.set(vanilla,null);
    place(vanilla,23,1,3);vanilla.heading=1;vanilla.move();
    check(vanilla.progress==g.progress&&vanilla.score==g.score);
    quietWorld(g);
    OriginalWhiteOccupancy.Item newborn=a.slots.get(observed);
    check(newborn!=old&&newborn.q12==512&&newborn.generation>old.generation);
    check(!a.release(old));
    g.fire(r,0);
    check(a.slots.get(observed).timer==8&&rule(g,108).on);
    g.activate(r,0);
    quietWorld(g);
    check(a.slots.get(observed)==newborn&&newborn.timer==7);
    g.reset();g.wait=false;g.launching=false;quietWorld(g);
    check(!a.release(newborn));
    check(a.slots.get(g.idx(25,4,1)).generation>newborn.generation);
  }
  static void l10()throws Exception {
    Game g=game("level-10");OriginalWhiteOccupancy a=enabled(g);
    Game.Rule route=rule(g,104),single=rule(g,306);
    int cell=g.idx(24,7,1);
    check(g.routes[single.point][0]==cell);
    // Forced overlap verifies no replacement at the real authored join.
    g.activate(single,0);
    OriginalWhiteOccupancy.Item ordinary=a.slots.get(cell);
    check(ordinary.owner==single);
    g.activate(route,0);
    for(int i=0;i<g.routes[route.point].length;i++)quietWorld(g);
    check(a.slots.get(cell)==ordinary);
    g.fire(route,0);check(ordinary.timer==-1&&a.slots.get(cell)==ordinary);
    g.fire(single,0);
    check(!a.slots.containsKey(cell)&&!a.release(ordinary));
    g.activate(route,0);
    for(int i=0;i<g.routes[route.point].length;i++)quietWorld(g);
    OriginalWhiteOccupancy.Item oldPlate=a.slots.get(cell);
    check(oldPlate!=null&&oldPlate.owner==route&&oldPlate.type==OriginalWhiteOccupancy.PATH);
    g.activate(single,0);
    check(a.slots.get(cell).owner==single&&!a.release(oldPlate));

  }
  static void l25()throws Exception{
    Game g=game("level-25");Game.Rule white=rule(g,304),preceding=rule(g,109);
    OriginalWhiteOccupancy a=enabled(g);
    int cell=g.idx(31,23,0);
    check(g.routes[white.point][0]==cell&&!a.slots.containsKey(cell));
    g.fire(preceding,0);
    OriginalWhiteOccupancy.Item trigger=a.slots.get(cell);
    check(trigger!=null&&trigger.q12==512&&trigger.type==0x1a000);
    place(g,30,0,23);g.heading=0;g.move();
    check(!a.slots.containsValue(trigger));
    check(rule(g,110).on&&rule(g,305).on&&!white.on);
  }
  static void bonusWhole(int start,int step)throws Exception {
    Game g=game("bonus_01");OriginalWhiteOccupancy a=enabled(g);
    for(int i=0;i<4;i++)quietWorld(g);
    place(g,start,1,4);g.heading=step>0?0:2;
    for(int i=0;i<4;i++){
      int cell=g.idx(start+(i+1)*step,4,1);
      OriginalWhiteOccupancy.Item old=a.slots.get(cell);
      check(old!=null&&old.type==0x19000);
      g.move();
      check(g.head==cell&&!a.slots.containsValue(old)&&!a.slots.containsKey(cell));
      check(java.util.Arrays.stream(g.whiteDrawSnapshot()).noneMatch(it->it.generation==old.generation));
    }
    check(g.progress==25&&!rule(g,100).on&&rule(g,108).on);
  }
  static void l11Duplicate()throws Exception {
    Game g=game("level-11");
    Game.Rule first=null,second=null;
    for(Game.Rule r:g.rules)if(r.id==323) {
      if(first==null)first=r;else second=r;
    }
    check(first!=null&&second!=null&&first!=second&&first.point==second.point);
    OriginalWhiteOccupancy a=enabled(g);g.activate(first,0);g.activate(second,0);
    int cell=g.routes[first.point][0];
    OriginalWhiteOccupancy.Item initial=a.slots.get(cell);
    check(initial.owner==first&&a.permitPickup(second,cell)); // nonwhite not gated by mirror.
    g.fire(second,0);check(a.slots.get(cell)==initial);
    g.fire(first,0);check(!a.slots.containsKey(cell));
  }
  static void l25Blocked()throws Exception{
    Game g=game("level-25");Game.Rule white=rule(g,304),preceding=rule(g,109);
    int cell=g.idx(31,23,0);
    // Force an existing ordinary occupant on the real authored switch cell
    // to test the gate; this concurrence isn't asserted to occur in stock L25.
    Game.Drop drop=new Game.Drop();drop.pos=cell;drop.type=0;
    g.drops.add(drop);java.util.Arrays.fill(g.pools,0);
    OriginalWhiteOccupancy a=enabled(g);
    g.fire(preceding,0);
    check(white.on&&a.slots.get(cell).owner==drop);
    place(g,30,0,23);g.heading=0;g.move();
    check(white.on&&!rule(g,110).on&&!rule(g,305).on&&g.drops.isEmpty());
    check(!a.slots.containsKey(cell)&&g.progress==5); // only normal drop
    g.activate(white,0);
    place(g,30,0,23);g.heading=0;g.move();
    check(!white.on&&rule(g,110).on&&rule(g,305).on&&g.progress==10);
  }
  public static void main(String[] args)throws Exception{
    bonus();bonusWhole(26,-1);bonusWhole(21,1);l10();l11Duplicate();l25();l25Blocked();
    System.out.println("SIS_WHITE_FORMAL_INTERACTION_B01_L10_L11_L25_PASS");
  }
}

