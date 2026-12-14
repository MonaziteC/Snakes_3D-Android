package io.monazite.snakes;
import java.util.Arrays;
final class CompletionOccupancyEventsTest {
 static void eq(int actual,int want){if(actual!=want)throw new AssertionError(actual+" != "+want);}
 static void yes(boolean b){if(!b)throw new AssertionError();}
 static CompletionOccupancyEvents.Record raw(Game g,int c,int bits){
  return new CompletionOccupancyEvents.Record(g.gridX(c)*4096,g.face(c)==0?-4096:4096,g.gridZ(c)*4096,bits);
 }
 static CompletionOccupancyEvents.Record unsure(Game g,int c){
  CompletionOccupancyEvents.Record r=raw(g,c,0);
  return new CompletionOccupancyEvents.Record(r.x,r.y,r.z,0,true,false);
 }
 static void tail(CompletionOccupancyEvents q,Game g,int cell){
  q.seedCursor(0,63);q.seedRecord(0,59,raw(g,cell,0x800));q.seedRecord(0,60,raw(g,cell,0));
  q.quarter(0,4,raw(g,cell,0x400),null,false);
  eq(q.cursor[0],0);eq(q.ring[0][0].flags,0x8400);
 }
 static void exactCollapse(Game g,int a,int b){
  CompletionOccupancyEvents q=new CompletionOccupancyEvents(g.n,true);
  eq(q.certainInboard(0),2*g.area);
  q.anchors(0,raw(g,a,0),raw(g,b,0),false);q.anchors(0,raw(g,b,0),raw(g,b,0),false);
  q.anchors(2,raw(g,b,0),raw(g,b,0),false);
  q.anchors(0,raw(g,a,0),raw(g,b,0),true); // no SET, existing bit retained
  eq(q.occupant(0,b),1);eq(q.occupant(2,b),1);
  tail(q,g,b);eq(q.occupant(0,b),0);eq(q.occupant(2,b),1); // no refcount; other owner still set
  q.anchors(0,raw(g,b,0),raw(g,b,0),true);eq(q.occupant(0,b),0);
  q.quarter(0,4,raw(g,a,0x400),raw(g,b,0x100),true);
  eq(q.ring[0][1].flags,0x8900);eq(q.index(q.ring[0][1]),b);
  // Unknown marker but known target may clear a known ON bit; don't guess.
  q.seedCursor(0,63);q.seedRecord(0,59,unsure(g,b));q.seedRecord(0,60,raw(g,a,0));q.tail(0,4);
  eq(q.occupant(0,a),-1);eq(q.occupant(0,b),0);eq(q.certainInboard(0),2*g.area-1);
  q.missingSet(0); // known-zero cells could all be touched by a no-coordinate SET
  eq(q.certainInboard(0),0);
  q.anchors(0,raw(g,a,0),raw(g,b,0),false);
  q.seedCursor(0,63);q.seedRecord(0,60,raw(g,a,0));q.seedRecord(0,61,raw(g,b,0));
  q.cutInclusive(0,4,1);eq(q.occupant(0,a),0);eq(q.occupant(0,b),0);
  CompletionOccupancyEvents.Record pending=raw(g,a,0);
  q.anchors(0,pending,raw(g,b,0),false);q.seedRecord(0,59,pending);q.seedRecord(0,58,raw(g,b,0));
  q.clearDetached(0,4,2,pending);eq(q.occupant(0,a),1);eq(q.occupant(0,b),0);
  q.seedRecord(0,59,new CompletionOccupancyEvents.Record(pending.x+1,pending.y,pending.z,0));
  q.clearDetached(0,4,1,pending);eq(q.occupant(0,a),0);
 }
 static int attempt(Game g,CompletionOccupancyEvents q,int from,int dir,int b){
  CompletionShadowReference s=new CompletionShadowReference(g,from,dir,from,12288,new int[]{from});
  CompletionShadowReference.NativeInputs i=new CompletionShadowReference.NativeInputs(){
   public int pendingDirection(int cb,int cell,int committed){return committed;}
   public int retryBit(int cell,int committed){return b;}
   public int frozenOwnOccupancy(int cell){return q.occupant(0,cell);}
  };
  s.advance(2,new int[]{4096,4096,4096,4096},i);
  return s.status==CompletionShadowReference.Status.RUNNING?s.head:-1;
 }
 static void hard(String n,int from,int dir,int sideA,int sideB)throws Exception{
  Game g=CompletionMotionEnvelopeTest.load(n);byte[] m=g.map.clone();int h=g.head;
  CompletionOccupancyEvents q=new CompletionOccupancyEvents(g.n,false);
  eq(q.certainInboard(0),0);
  eq(attempt(g,q,from,dir,0),-1);eq(attempt(g,q,from,dir,1),-1);
  tail(q,g,sideA);eq(q.certainInboard(0),1);
  int a=attempt(g,q,from,dir,0),b=attempt(g,q,from,dir,1);
  yes((a==sideA&&b==-1)||(b==sideA&&a==-1));
  tail(q,g,sideB);eq(q.certainInboard(0),2);
  a=attempt(g,q,from,dir,0);b=attempt(g,q,from,dir,1);
  yes((a==sideA&&b==sideB)||(b==sideA&&a==sideB));
  exactCollapse(g,from,sideA);
  eq(g.head,h);yes(Arrays.equals(m,g.map));
  System.out.printf("%s late snapshot after two exact tail clears: known cells 2/%d; selectable RNG branches 0→1→2 (head %d, safe %d/%d)%n",n,2*g.area,from,sideA,sideB);
 }
 static void edge()throws Exception{
  Game g=CompletionMotionEnvelopeTest.load("level-20");
  CompletionOccupancyEvents late=new CompletionOccupancyEvents(g.n,false);
  eq(late.occupant(0,2050),0);eq(late.occupant(0,3206),0);
  late.clear(0,raw(g,2050,0));eq(late.certainInboard(0),0);
  int c=259,d=292;
  tail(late,g,c);tail(late,g,d);eq(late.certainInboard(0),2);
  eq(late.occupant(0,259+g.area),-1);
  // Soft-wall graphics replace only terrain bits. Occupancy stays independent.
  CompletionOccupancyEvents all=new CompletionOccupancyEvents(g.n,true);
  all.anchors(3,raw(g,d,0),raw(g,d,0),false);eq(all.occupant(3,d),1);
  eq(attempt(g,all,259,1,0),292);eq(all.occupant(3,d),1);
  System.out.printf("level-20 late snapshot: 2/%d inboard resolved; both witnessed apron cells known zero independently%n",2*g.area);
 }
 public static void main(String[] args)throws Exception{
  hard("level-03",322,0,338,306);
  // Find an authored hard wall with both exact native retry directions clear of other walls.
  Game t=CompletionMotionEnvelopeTest.load("level-21");
  boolean found=false;
  outer:for(int z=1;z<t.n-1;z++)for(int x=1;x<t.n-1;x++)for(int d=0;d<t.dirs;d++){
    int p=t.idx(x,z,1),w=(t.edgeMode()?t.edgeProjectedNext(p,d,d):t.next(p,d));
    int da=CompletionShadowReference.rejectTurn(t.dirs,d,1),db=CompletionShadowReference.rejectTurn(t.dirs,d,0);
    int a=t.edgeMode()?t.edgeProjectedNext(p,da,d):t.next(p,da),b=t.edgeMode()?t.edgeProjectedNext(p,db,d):t.next(p,db);
    if(t.wall(p)||t.gap(p)||!t.solid(w)||!t.onMap(a)||!t.onMap(b)||t.wall(a)||t.wall(b)
       ||t.face(a)!=1||t.face(b)!=1||t.gap(a)||t.gap(b))continue;
    hard("level-21",p,d,a,b);found=true;break outer;
  }
  yes(found);
  edge();
  System.out.println("SIS_COMPLETION_OCC_EVENT_TRACE_UNKNOWN_TO_EMPTY_REAL_MAP_PASS");
 }
}
