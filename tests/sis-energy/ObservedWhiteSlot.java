package io.monazite.snakes;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.HashMap;
import java.util.Map;

/** Test-only mirror. A Scene may eventually read it, but never creates owners. */
final class ObservedWhiteSlot implements Game.PickupObserver {
  static final int DROP=-1, RULE=-2, PATH=0x19000, SWITCH=0x1a000;
  static final class Item {
    final Object owner;
    final int type, cell;
    final long generation;
    int q12, timer=-1;
    Item(Object owner,int type,int cell,int q12,long generation) {
      this.owner=owner;this.type=type;this.cell=cell;this.q12=q12;this.generation=generation;
    }
  }
  static final class Route {
    final int[] authored;
    boolean active;
    int next,dir=1;
    Route(int[] input){authored=input.clone();}
  }
  final Game game;
  final java.util.function.Predicate<Game.Rule> verifiedWhite;
  int additions, removals;
  int blockedShared, repeatSelf, expiry, generationsCleared, resets, reactivations, routeStops, stopForeign, missingRouteTouch, missedDropRemove, liveTouch;
  int frame;
  String name;
  void detail(String text){if("level-11".equals(name)||"bonus_02".equals(name)||"level-10".equals(name)||"level-25".equals(name))System.out.println("SLOT_DETAIL "+name+" tick="+frame+" "+text);}
  String desc(Item it){return it==null?"none": it.type+"#"+it.generation+"/"+(it.owner instanceof Game.Rule?"r"+((Game.Rule)it.owner).id:"drop");}
  Item lastTouched;
  long generation;
  final Map<Integer,Item> slots=new HashMap<>();
  final Map<Integer,Integer> flags=new HashMap<>();
  final ArrayList<Item> removed=new ArrayList<>();
  final IdentityHashMap<Game.Rule,Route> paths=new IdentityHashMap<>();

  ObservedWhiteSlot(Game game) {
    this(game,r->false);
  }
  ObservedWhiteSlot(Game game,java.util.function.Predicate<Game.Rule> verifiedWhite) {
    this.game=game;this.verifiedWhite=verifiedWhite;
    for(Game.Rule r:game.rules)if(r.point>=0&&game.routes[r.point].length>1)
      paths.put(r,new Route(game.routes[r.point]));
  }
  Item claim(int cell,Object knownOwner,int type,int scale) {
    if(!game.onMap(cell))return null;
    Item current=slots.get(cell);
    if(current!=null) {
      if(current.owner==knownOwner&&current.type==type)repeatSelf++;
      else {
        blockedShared++;
        detail("blocked cell="+cell+" incumbent="+desc(current)+" requested="+type+" owner="+(knownOwner instanceof Game.Rule?((Game.Rule)knownOwner).id:"drop"));
      }
      return null;
    }
    Item item=new Item(knownOwner,type,cell,scale,++generation);
    slots.put(cell,item);return item;
  }
  // A stale death/cleanup event must not evict an object that has respawned
  // at the same Cell ID after the native sweep visits it again.
  boolean release(Item item,boolean showDeath) {
    if(item==null||slots.get(item.cell)!=item||slots.get(item.cell).generation!=item.generation)return false;
    slots.remove(item.cell);
    if(showDeath)removed.add(item);
    return true;
  }
  void ageExisting() {
    for(Item item:new ArrayList<>(slots.values())) {
      if(item.timer==0){expiry++;detail("expiry cell="+item.cell+" "+desc(item));release(item,false);}
      else if(item.timer>0){item.q12=--item.timer*512;}
      else if(item.type==PATH||item.type==SWITCH)item.q12=Math.min(4096,item.q12+512);
    }
  }
  Item observeCommittedHead(int before) {
    if(game.head==before)return null;
    Item touch=slots.get(game.head);
    if(touch!=null&&(touch.type==PATH||touch.type==SWITCH)) {
      liveTouch++; detail("touch cell="+game.head+" "+desc(touch)); release(touch,true);return touch;
    }
    if(flags.containsKey(game.head)&&touch==null){missingRouteTouch++; detail("touch_without_object cell="+game.head);}
    return null;
  }
  // Explicit reset is needed even on a still-active rule; a bool finished-on
  // edge cannot recover native 31da8 after activating an already-active rule.
  void activateSweep(Game.Rule rule){
    Route path=paths.get(rule);
    if(path!=null){if(path.active){reactivations++;detail("reactivation rule="+rule.id);}path.active=true;path.next=0;path.dir=1;}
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
    r.active=false;routeStops++;
    for(int p:r.authored){
      flags.remove(p);
      Item slot=slots.get(p);
      if(slot!=null){if(slot.owner!=rule){stopForeign++;detail("stop_foreign cell="+p+" stopped="+rule.id+" occupant="+desc(slot));}slot.timer=8;} // Native flag cleanup sets state by slot, not object class.
    }
  }
  public void reset() {
    resets++;generationsCleared+=slots.size();slots.clear();flags.clear();removed.clear();lastTouched=null;
    for(Route r:paths.values())r.active=false;
    for(Game.Drop d:game.drops)added(d);
    for(Game.Rule q:game.rules)if(q.on)rule(q,true);
  }
  public void rule(Game.Rule q,boolean on) {
    if(on) {
      if(paths.containsKey(q))activateSweep(q);
      else observeRule(q,verifiedWhite.test(q));
    } else if(paths.containsKey(q))deactivateSweep(q);
    else for(Item it:new ArrayList<>(slots.values()))if(it.owner==q)release(it,false);
  }
  public void added(Game.Drop drop){ additions++;observeDrop(drop); }
  public void removed(Game.Drop drop){
    removals++;
    Item slot=slots.get(drop.pos);
    if(slot!=null&&slot.owner==drop)release(slot,false);else {missedDropRemove++;detail("drop_remove_missing cell="+drop.pos+" "+desc(slot));}
  }
  public void touch(int from,int to){ if(game.head==to)lastTouched=observeCommittedHead(from); }
  public void beginWorld(){frame++;ageExisting();}
  public void endWorld(){for(Game.Rule r:game.rules)runSweep(r);}

  Item observeDrop(Game.Drop drop){return claim(drop.pos,drop,DROP,4096);}
  Item observeRule(Game.Rule rule,boolean verifiedWhiteSwitch) {
    if(!rule.on||rule.point<0||game.routes[rule.point].length!=1)return null;
    return claim(game.routes[rule.point][0],rule,verifiedWhiteSwitch?SWITCH:RULE,
      verifiedWhiteSwitch?512:4096);
  }
}
