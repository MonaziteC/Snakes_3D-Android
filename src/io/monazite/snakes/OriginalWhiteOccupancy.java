package io.monazite.snakes;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.HashMap;
import java.util.Map;

/** Ownership and draw lifecycle for verified native channel and switch types. */
final class OriginalWhiteOccupancy {
  static final int DROP=-1, RULE=-2, PATH=0x19000, SWITCH=0x1a000;
  static final class Item {
    final Object owner;
    final int type, cell;
    final long generation;
    int q12, timer=-1, rgb444, angleQ12;
    Item(Object owner,int type,int cell,int q12,long generation) {
      this.owner=owner;this.type=type;this.cell=cell;this.q12=q12;this.generation=generation;
      this.rgb444=type==SWITCH?0x0f0:0x00f;
      // Native spawn performs one immediate +128 tick. On recycled native
      // pool slots the prior phase is unresolved; the port starts its new
      // generation in the fresh-slot phase.
      this.angleQ12=plate()?128:0;
    }
    boolean plate(){return type==PATH||type==SWITCH;}
  }
  static final class Route {
    final int[] authored;
    boolean active,clearGroundOnInactiveTick;
    int next,dir=1,historyAt=-1;
    final int[] history=new int[8];
    Route(int[] input){authored=input.clone();clearHistory();}
    void clearHistory(){java.util.Arrays.fill(history,-1);historyAt=-1;}
  }
  final Game game;
  private final String level;
  long generation;
  // CLevel+48 dynamic floor RGB444, independent of CPickup object life.
  final int[] floor444;
  final Map<Integer,Item> slots=new HashMap<>();
  final IdentityHashMap<Game.Rule,Route> paths=new IdentityHashMap<>();

  OriginalWhiteOccupancy(Game game,String level) {
    this.game=game;this.level=level;
    floor444=new int[game.colors.length];
    java.util.Arrays.fill(floor444,-1);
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
  boolean release(Item item) {
    if(item==null||slots.get(item.cell)!=item||slots.get(item.cell).generation!=item.generation)return false;
    slots.remove(item.cell);
    return true;
  }
  void ageExisting() {
    for(Item item:new ArrayList<>(slots.values())) {
      if(item.timer==0){release(item);continue;}
      if(item.plate())item.angleQ12=(item.angleQ12+128)&4095;
      if(item.timer>0){item.q12=--item.timer*512;}
      else if(item.plate())item.q12=Math.min(4096,item.q12+512);
    }
  }
  private void retirePlateAt(int cell) {
    Item old=slots.get(cell);
    if(old!=null&&(old.type==PATH||old.type==SWITCH))release(old);
  }
  // Explicit reset is needed even on a still-active rule; a bool finished-on
  // edge cannot recover native 31da8 after activating an already-active rule.
  void activateSweep(Game.Rule rule){
    Route path=paths.get(rule);
    if(path!=null){path.active=true;path.clearGroundOnInactiveTick=true;path.next=0;path.dir=1;}
  }
  void runSweep(Game.Rule rule){
    Route r=paths.get(rule);
    if(r==null)return;
    if(!rule.on||!r.active){
      if(r.clearGroundOnInactiveTick){
        // Native 0x3203c–0x32094 restores the entire path from the base
        // table and clears ground flags; its fading 3D slots are separate.
        for(int cell:r.authored)floor444[cell]=-1;
        r.clearGroundOnInactiveTick=false;
      }
      return;
    }
    int p=r.authored[r.next];
    // 0x320a0–0x320f4 marks only the actual sweep cell, not the full route.
    floor444[p]=0x008;
    claim(p,rule,PATH,512);
    if(r.historyAt<0){r.historyAt=0;r.history[0]=p;}
    r.historyAt=(r.historyAt+1)&7;
    r.history[r.historyAt]=p;
    // 0x321c8→0x323ec traverses from age7 down to zero. At a repeated
    // endpoint or short-loop cell the most recent paint must win.
    for(int i=7;i>=0;i--){
      int from=r.history[(r.historyAt-i)&7];
      if(from>=0&&floor444[from]>=0)floor444[from]=OriginalWhitePlatePose.pathTint(i);
    }
    for(int i=7;i>=0;i--){
      int from=r.history[(r.historyAt-i)&7];
      if(from<0)continue;
      Item it=slots.get(from);
      if(it!=null&&it.type==PATH&&it.owner==rule)it.rgb444=SisEffects.plate(i);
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
      Item slot=slots.get(p);
      if(slot!=null&&slot.owner==rule&&slot.type==PATH)slot.timer=8;
    }
  }
  void reset() {
    slots.clear();
    java.util.Arrays.fill(floor444,-1);
    for(Route r:paths.values()){r.active=false;r.clearGroundOnInactiveTick=false;r.clearHistory();}
    for(Game.Drop d:game.drops)added(d);
    for(Game.Rule q:game.rules)if(q.on)rule(q,true);
  }
  void rule(Game.Rule q,boolean on) {
    if(on) {
      if(paths.containsKey(q))activateSweep(q);
      else observeRule(q,isSwitch(q));
    } else if(paths.containsKey(q))deactivateSweep(q);
    else for(Item it:new ArrayList<>(slots.values()))if(it.owner==q)release(it);
  }
  void added(Game.Drop drop){observeDrop(drop); }
  void removed(Game.Drop drop){
    Item slot=slots.get(drop.pos);
    if(slot!=null&&slot.owner==drop)release(slot);
  }
  Item touch(int from,int to){
    Item live=slots.get(to);
    return from!=to&&live!=null&&live.type==PATH&&release(live)?live:null;
  }
  // Only positively identified native switches are gated. A route plate is a
  // zero-value entity consumed on position commit; the route's scored ground
  // flags continue through Game.collect even if no plate occupies that cell.
  boolean permitPickup(Game.Rule rule,int cell) {
    if(!isSwitch(rule))return true;
    Item live=slots.get(cell);
    if(live==null || live.owner!=rule || live.type!=SWITCH)return false;
    return release(live);
  }
  int floorColor(int cell){return floor444[cell]<0?-1:PathLight.rgb444(floor444[cell]);}
  // Render-side clients only read the immutable object snapshot.
  boolean isSwitch(Game.Rule r) {
    return level.equals("level-25")&&r.id==304&&r.point==22&&
      game.routes[22].length==1&&game.routes[22][0]==game.idx(31,23,0);
  }
  Game.WhiteDraw[] drawSnapshot(){
    ArrayList<Game.WhiteDraw> out=new ArrayList<>();
    for(Item it:slots.values())if((it.type==PATH||it.type==SWITCH)&&it.q12>0)
      out.add(new Game.WhiteDraw(it.cell,it.type,it.q12,it.rgb444,it.generation,it.angleQ12));
    return out.toArray(new Game.WhiteDraw[0]);
  }
  void beginWorld(){ageExisting();}
  void endWorld(){for(Game.Rule r:game.rules)runSweep(r);}

  // A pre-existing Android rule/drop remains authoritative. Do not let
  // preview plates cover, expire or replace it, even if it arrived later.
  Item observeDrop(Game.Drop drop){retirePlateAt(drop.pos);return claim(drop.pos,drop,DROP,4096);}
  Item observeRule(Game.Rule rule,boolean verifiedWhiteSwitch) {
    if(!rule.on||rule.point<0||game.routes[rule.point].length!=1)return null;
    final int cell=game.routes[rule.point][0];
    if(!verifiedWhiteSwitch)retirePlateAt(cell);
    return claim(cell,rule,verifiedWhiteSwitch?SWITCH:RULE,
      verifiedWhiteSwitch?512:4096);
  }
}

