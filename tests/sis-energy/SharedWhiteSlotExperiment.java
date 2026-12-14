package io.monazite.snakes;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.HashMap;
import java.util.Map;

/** Test-only mirror. A Scene may eventually read it, but never creates owners. */
final class SharedWhiteSlotExperiment {
  static final int DROP=-1, RULE=-2, PATH=0x19000, SWITCH=0x1a000;
  static final class Item {
    final Object owner;
    final int type, cell;
    int q12, timer=-1;
    Item(Object owner,int type,int cell,int q12) {
      this.owner=owner;this.type=type;this.cell=cell;this.q12=q12;
    }
  }
  static final class Route {
    final int[] authored;
    boolean active;
    int next,dir=1;
    Route(int[] input){authored=input.clone();}
  }
  final Game game;
  final Map<Integer,Item> slots=new HashMap<>();
  final Map<Integer,Integer> flags=new HashMap<>();
  final ArrayList<Item> removed=new ArrayList<>();
  final IdentityHashMap<Game.Rule,Route> paths=new IdentityHashMap<>();

  SharedWhiteSlotExperiment(Game game) {
    this.game=game;
    for(Game.Rule r:game.rules)if(r.point>=0&&game.routes[r.point].length>1)
      paths.put(r,new Route(game.routes[r.point]));
  }
  Item claim(int cell,Object knownOwner,int type,int scale) {
    if(!game.onMap(cell)||slots.containsKey(cell))return null;
    Item item=new Item(knownOwner,type,cell,scale);
    slots.put(cell,item);return item;
  }
  // A stale death/cleanup event must not evict an object that has respawned
  // at the same Cell ID after the native sweep visits it again.
  boolean release(Item item,boolean showDeath) {
    if(item==null||slots.get(item.cell)!=item)return false;
    slots.remove(item.cell);
    if(showDeath)removed.add(item);
    return true;
  }
  void ageExisting() {
    for(Item item:new ArrayList<>(slots.values())) {
      if(item.timer==0)release(item,false);
      else if(item.timer>0){item.q12=--item.timer*512;}
      else if(item.type==PATH||item.type==SWITCH)item.q12=Math.min(4096,item.q12+512);
    }
  }
  Item observeCommittedHead(int before) {
    if(game.head==before)return null;
    Item touch=slots.get(game.head);
    if(touch!=null&&(touch.type==PATH||touch.type==SWITCH)) {
      release(touch,true);return touch;
    }
    return null;
  }
  // Explicit reset is needed even on a still-active rule; a bool finished-on
  // edge cannot recover native 31da8 after activating an already-active rule.
  void activateSweep(Game.Rule rule){
    Route path=paths.get(rule);
    if(path!=null){path.active=true;path.next=0;path.dir=1;}
  }
  void runSweep(Game.Rule rule){
    Route r=paths.get(rule);
    if(r==null||!rule.on||!r.active)return;
    int p=r.authored[r.next];
    flags.put(p,r.next==0||r.next==r.authored.length-1?0x100000:0x200000);
    claim(p,rule,PATH,512);
    r.next+=r.dir;
    if(r.next==r.authored.length){r.next=r.authored.length-2;r.dir=-1;}
    else if(r.next<0){r.next=1;r.dir=1;}
  }
  void deactivateSweep(Game.Rule rule) {
    Route r=paths.get(rule);
    if(r==null||!r.active)return;
    r.active=false;
    for(int p:r.authored){
      flags.remove(p);
      Item slot=slots.get(p);
      if(slot!=null)slot.timer=8; // Native flag cleanup sets state by slot, not object class.
    }
  }
  Item observeDrop(Game.Drop drop){return claim(drop.pos,drop,DROP,4096);}
  Item observeRule(Game.Rule rule,boolean verifiedWhiteSwitch) {
    if(!rule.on||rule.point<0||game.routes[rule.point].length!=1)return null;
    return claim(game.routes[rule.point][0],rule,verifiedWhiteSwitch?SWITCH:RULE,
      verifiedWhiteSwitch?512:4096);
  }
}
