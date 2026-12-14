package io.monazite.snakes;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.HashMap;
import java.util.Map;

/** Test-only mirror. A Scene may eventually read it, but never creates owners. */
final class SharedWhiteSlotExperiment implements Game.PickupObserver {
  static final int DROP=-1, RULE=-2, PATH=0x19000, SWITCH=0x1a000;
  static final class Item {
    final Object owner;
    final int type, cell;
    final long generation;
    int q12, timer=-1, rgb444;
    Item(Object owner,int type,int cell,int q12,long generation) {
      this.owner=owner;this.type=type;this.cell=cell;this.q12=q12;this.generation=generation;this.rgb444=type==SWITCH?0x0f0:0x00f;
    }
  }
  static final class Route {
    final int[] authored;
    boolean active;
    int next,dir=1,historyAt=-1;
    final int[] history=new int[8];
    Route(int[] input){authored=input.clone();clearHistory();}
    void clearHistory(){java.util.Arrays.fill(history,-1);historyAt=-1;}
  }
  final Game game;
  final java.util.function.Predicate<Game.Rule> verifiedWhite;
  int additions, removals;
  Item lastTouched;
  long generation;
  final Map<Integer,Item> slots=new HashMap<>();
  final Map<Integer,Integer> flags=new HashMap<>();
  final ArrayList<Item> removed=new ArrayList<>();
  final IdentityHashMap<Game.Rule,Route> paths=new IdentityHashMap<>();

  SharedWhiteSlotExperiment(Game game) {
    this(game,r->false);
  }
  SharedWhiteSlotExperiment(Game game,java.util.function.Predicate<Game.Rule> verifiedWhite) {
    this.game=game;this.verifiedWhite=verifiedWhite;
    for(Game.Rule r:game.rules)if(r.point>=0&&game.routes[r.point].length>1)
      paths.put(r,new Route(game.routes[r.point]));
  }
  Item claim(int cell,Object knownOwner,int type,int scale) {
    if(!game.onMap(cell)||slots.containsKey(cell))return null;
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
      if(item.timer==0)release(item,false);
      else if(item.timer>0){item.q12=--item.timer*512;}
      else if(item.type==PATH||item.type==SWITCH)item.q12=Math.min(4096,item.q12+512);
    }
  }
  Item observeCommittedHead(int before) {
    if(game.head==before)return null;
    Item touch=slots.get(game.head);
    if(touch!=null&&touch.type==PATH) {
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
    if(r.historyAt<0){r.historyAt=0;r.history[0]=p;}
    r.historyAt=(r.historyAt+1)&7;
    r.history[r.historyAt]=p;
    for(int i=0;i<8;i++){
      int from=r.history[(r.historyAt-i)&7];
      if(from<0||!flags.containsKey(from))continue;
      Item it=slots.get(from);
      if(it!=null&&it.type==PATH)it.rgb444=OriginalWhitePlatePose.pathTint(i);
    }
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
  public void reset() {
    slots.clear();flags.clear();removed.clear();lastTouched=null;additions=removals=0;
    for(Route r:paths.values()){r.active=false;r.clearHistory();}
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
    if(slot!=null&&slot.owner==drop)release(slot,false);
  }
  public void touch(int from,int to){ if(game.head==to)lastTouched=observeCommittedHead(from); }
  // Only positively identified native switches are gated. A route plate is a
  // zero-value entity consumed on position commit; the route's scored ground
  // flags continue through Game.collect even if no plate occupies that cell.
  public boolean permitPickup(Game.Rule rule,int cell) {
    if(!verifiedWhite.test(rule))return true;
    Item live=slots.get(cell);
    if(live==null || live.owner!=rule || live.type!=SWITCH)return false;
    lastTouched=live;
    return release(live,true);
  }
  // Render-side clients can read a snapshot, not create/consume. This is only
  // an experimental export; the production Scene does not use it.
  public boolean nativeWhiteSwitch(Game.Rule q){return verifiedWhite.test(q);}
  public Game.WhiteDraw[] whiteDrawSnapshot(){
    ArrayList<Game.WhiteDraw> out=new ArrayList<>();
    for(Item it:slots.values())if((it.type==PATH||it.type==SWITCH)&&it.q12>0)
      out.add(new Game.WhiteDraw(it.cell,it.type,it.q12,it.rgb444,it.generation));
    return out.toArray(new Game.WhiteDraw[0]);
  }
  static final class DrawState {
    final int cell,type,scaleQ12;
    final long generation;
    DrawState(Item i){cell=i.cell;type=i.type;scaleQ12=i.q12;generation=i.generation;}
  }
  java.util.List<DrawState> visibleItems() {
    ArrayList<DrawState> out=new ArrayList<>();
    for(Item it:slots.values())if(it.type==PATH||it.type==SWITCH)out.add(new DrawState(it));
    return java.util.Collections.unmodifiableList(out);
  }
  public void beginWorld(){ageExisting();}
  public void endWorld(){for(Game.Rule r:game.rules)runSweep(r);}

  Item observeDrop(Game.Drop drop){return claim(drop.pos,drop,DROP,4096);}
  Item observeRule(Game.Rule rule,boolean verifiedWhiteSwitch) {
    if(!rule.on||rule.point<0||game.routes[rule.point].length!=1)return null;
    return claim(game.routes[rule.point][0],rule,verifiedWhiteSwitch?SWITCH:RULE,
      verifiedWhiteSwitch?512:4096);
  }
}
