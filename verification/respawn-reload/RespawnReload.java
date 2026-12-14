package io.monazite.snakes;
import java.util.*;
final class RespawnReload {
  static Main m;
  static void check(boolean v,String m){if(!v)throw new AssertionError(m);}
  static Game start(String name)throws Exception{
    m=new Main();
    int i=Arrays.asList(m.order).indexOf(name);
    m.begin(i,false,true);
    for(int k=0;k<133;k++)m.dispatch();
    check(!m.game.wait,"level entered");
    return m.game;
  }
  static Game.Rule rule(Game g,int id) {
    for(Game.Rule r:g.rules)if(r.id==id)return r;
    throw new AssertionError("No rule "+id);
  }
  static int neighborApproach(Game g,int cell){
    for(int d=0;d<g.dirs;d++){
      int p=g.next(cell,d+g.dirs/2);
      if(g.next(p,d)==cell&&!g.wall(p)&&!g.gap(p)){
        g.head=g.body[0]=p;
        g.heading=d;g.wait=false;g.frac=1;
        g.launching=false;g.length=1;
        return d;
      }
    }
    return -1;
  }
  static int contactTile(Game g,int tile) {
    for(int p=0;p<g.map.length;p++)
      if(g.tile(p)==tile && neighborApproach(g,p)>=0)return p;
    throw new AssertionError("No reachable fixture tile "+tile);
  }
  static Game die(Game g,boolean last){
    g.lives=last?1:2;
    int cell=contactTile(g,1);
    g.units=4;g.invulnerable=0;g.shield=0;g.fill=false;
    g.move();
    check(g.dying(),"real hard wall death "+cell);
    while(g.respawn==null) m.dispatch();
    check(g.lives==(last?0:1),"life debited once");
    for(int k=0;k<96;k++)m.dispatch();
    check(m.game==g,"no premature reload during state10");
    if(last){
      check(g.over&&g.respawn==null&&m.reloadLoads==1,"terminal keeps previous attempt");
      return g;
    }
    check(g.respawn.state==3,"entered pre-intro");
    for(int k=0;k<3;k++){m.dispatch();check(m.game==g,"state3 holds old map "+k);}
    m.dispatch();
    Game next=m.game;
    check(next!=g&&m.reloadLoads==2,"fresh Game/dispatch exactly once at state3 fourth tick");
    check(next.respawn.state==5&&next.respawn.phase==0&&next.rng==g.rng,"handoff state and RNG");
    check(next.lives==1&&next.score==g.score&&next.letters==g.letters&&next.nokia==g.nokia,"campaign carries");
    return next;
  }
  public static void main(String[] a)throws Exception{
    Game g=start("level-01");
    byte[] base=g.map.clone();
    int wall=contactTile(g,0);
    g.units=6;g.invulnerable=0;g.move();
    check(g.map[wall]==0&&base[wall]!=0,"real L01 soft wall broken");
    Game.Rule r=rule(g,300);
    int cell=g.routes[r.point][0];
    check(r.on&&neighborApproach(g,cell)>=0,"L01 active energy reachable");
    g.move(); check(g.progress>0&&rule(g,301).on&&!r.on,"real L01 energy activated successor");
    g.letters=5;g.nokia=2;g.wordHud.nokia.collected=11;
    m.dispatch();check(g.time<g.limit,"old attempt clock ran");
    Game fresh=die(g,false);
    check(Arrays.equals(base,fresh.map)&&fresh.map[wall]!=0,"authored wall restored");
    check(fresh.progress==0&&fresh.time==fresh.limit&&rule(fresh,300).on&&!rule(fresh,301).on,
      "clean stage points/time and authored rule activation");
    check(fresh.wordHud.nokia.collected==11,"visual Nokia mask");
    check(fresh.fxIdx==0,"no stale wall/energy effect");
    for(int k=0;k<134;k++){m.dispatch();check(m.game==fresh&&m.reloadLoads==2,"single reload through opening");}
    check(!fresh.wait&&!fresh.dying(),"resumed through normal opening");
    System.out.println("L01 wall="+wall+" score="+fresh.score+" progress=0 limit="+fresh.limit+" real energy="+cell);
    g=start("bonus_01");Game.Rule route=rule(g,100);int[] path=g.routes[route.point].clone();
    g.body[0]=g.head=g.idx(26,4,1);g.heading=2;g.length=1;g.launching=false;
    g.move(); g.move();
    check(route.progress==2&&g.progress>0,"real B01 partial route");
    int oldScore=g.score;
    // Bonus layout need not have a reachable hard wall. Trigger the same death entry.
    g.lives=2;g.die();for(int k=0;k<160&&m.game==g;k++)m.dispatch();
    fresh=m.game;
    check(fresh!=g&&fresh.score==oldScore&&fresh.progress==0&&rule(fresh,100).on
      &&rule(fresh,100).progress==0&&Arrays.equals(path,fresh.routes[route.point]),"true B01 path is authored again");
    System.out.println("B01 partial route reloaded and its score retained");
    g=start("level-01");
    int last=contactTile(g,0);g.units=6;g.invulnerable=0;g.move();
    check(g.map[last]==0,"last-life wall visibly changed before death");
    die(g,true);check(g.map[last]==0,"gameover must not reset board");
    System.out.println("RESPAWN_ACTUAL_MAIN_RELOAD_PASS");
  }
}
