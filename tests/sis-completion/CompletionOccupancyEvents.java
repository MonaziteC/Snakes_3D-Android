package io.monazite.snakes;

import java.util.Arrays;
import java.util.BitSet;

/** 3a0e4 effects of an authoritative native event stream. No Game.body knowledge.
 * Per-cell occupant bits, non-reference-counted. Unknown events are transferred
 * monotonically unless an explicit SET/CLEAR establishes the value.
 */
final class CompletionOccupancyEvents {
 static final int UNKNOWN=-1,EMPTY=0,OCCUPIED=1,TAIL_MARK=0x800;
 static final class Record {
  final int x,y,z,flags; final boolean coordinate,flagsKnown;
  Record(int x,int y,int z,int flags){this(x,y,z,flags,true,true);}
  Record(int x,int y,int z,int flags,boolean coord,boolean flag){
   this.x=x;this.y=y;this.z=z;this.flags=flags;coordinate=coord;flagsKnown=flag;
  }
  Record mark(int bit){return new Record(x,y,z,flags|bit,coordinate,flagsKnown);}
 }
 final int n,area;
 private final BitSet[] known=new BitSet[4], set=new BitSet[4];
 final Record[][] ring=new Record[4][64];
 final int[] cursor=new int[4];
 CompletionOccupancyEvents(int size,boolean fromNativeMapClear){
  if(size<=0||size>1024)throw new IllegalArgumentException();
  n=size;area=n*n;
  for(int b=0;b<4;b++){
   known[b]=new BitSet(area*2);set[b]=new BitSet(area*2);
   if(fromNativeMapClear)known[b].set(0,area*2);
  }
 }
 /** 3a0e4 signed Q12 grid, not the physical body/ring render coordinates. */
 int index(Record p){
  if(p==null||!p.coordinate)return UNKNOWN;
  if(p.x<0||p.z<0||p.x>=n*4096||p.z>=n*4096)return -2; // no CLevel writes outside
  if(p.y < -4096 || p.y>=8192)return UNKNOWN; // only proven plane encoding range
  int s=p.y>=4096?1:0;
  return s*area+(p.z>>12)*n+(p.x>>12);
 }
 int occupant(int body,int cell){
  if(cell<0)return UNKNOWN;
  if(cell>=2*area){
   // Game.coordinate() marks a signed apron only on mode3/7; accept legal
   // perimeter IDs, not arbitrary indices or alternate encodings of interior cells.
   int span=n+2,i=cell-2*area;
   if(i>=2*span*span)return UNKNOWN;
   int x=i%span,z=(i/span)%span;
   return x==0||z==0||x==span-1||z==span-1?EMPTY:UNKNOWN;
  }
  if(!known[body].get(cell))return UNKNOWN;
  return set[body].get(cell)?OCCUPIED:EMPTY;
 }
 int certainInboard(int body){return known[body].cardinality();}
 void seedRecord(int body,int slot,Record r){ring[body][slot&63]=r;}
 void seedCursor(int body,int recent){cursor[body]=recent&63;}
 private void write(int body,Record r,boolean put){
  int p=index(r);
  if(p==-2)return;
  if(p==UNKNOWN){mayWrite(body,null,put);return;}
  known[body].set(p);set[body].set(p,put);
 }
 /** A missed operation does not invalidate the same-valued known cells. */
 private void mayWrite(int body,Record coordinate,boolean put){
  int p=index(coordinate);
  if(p==-2)return;
  if(p>=0){
   if(known[body].get(p)&&set[body].get(p)!=put)known[body].clear(p);
   return;
  }
  if(put)known[body].and(set[body]);
  else known[body].andNot(set[body]);
 }
 /** 43168 + 4317c, suppressed with +5384 active (the read side remains). */
 void anchors(int body,Record current,Record next,boolean completionOutline){
  if(!completionOutline){write(body,current,true);write(body,next,true);}
 }
 /** Other source-proved CLEAR sites, e.g. mass removal with a bound record stream. */
 void clear(int body,Record p){write(body,p,false);}
 void missingClear(int body){mayWrite(body,null,false);}
 void missingSet(int body){mayWrite(body,null,true);}
 /** 429bc..42a1c uses L before per-quarter growth accounting. */
 void tail(int body,int length){
  if(length<1||length>64)throw new IllegalArgumentException();
  int h=cursor[body];
  Record marker=ring[body][(h-length)&63],target=ring[body][(h-length+1)&63];
  if(marker==null||!marker.flagsKnown){
   if(marker==null||(marker.flags&TAIL_MARK)==0)mayWrite(body,target,false);
   else write(body,target,false); // a positively known marked bit despite missing other bits
  } else if((marker.flags&TAIL_MARK)!=0)write(body,target,false);
 }
 /** 426a4..426e0 and 42ed0..42f28 share this inclusive removed-range loop.
  * capSize is the number chosen/clipped by the surrounding native damage path. */
 void cutInclusive(int body,int lengthBefore,int capSize){
  if(lengthBefore<1||lengthBefore>64||capSize<0||capSize>64)throw new IllegalArgumentException();
  int h=cursor[body];
  for(int i=0;i<=capSize;i++)write(body,ring[body][(h-lengthBefore+i+1)&63],false);
 }
 /** 44cec..44d70 copies the detached records, skipping a raw triple equal to
  * the pending target. Same projected cell with different raw triple is NOT skipped. */
 void clearDetached(int body,int keepLength,int detachedCount,Record pendingTarget){
  if(keepLength<1||keepLength>64||detachedCount<0||detachedCount>64)throw new IllegalArgumentException();
  int h=cursor[body];
  for(int i=0;i<detachedCount;i++){
   Record r=ring[body][(h-keepLength-i)&63];
   if(r==null||!r.coordinate||pendingTarget==null||!pendingTarget.coordinate)mayWrite(body,r,false);
   else if(r.x!=pendingTarget.x||r.y!=pendingTarget.y||r.z!=pendingTarget.z)write(body,r,false);
  }
 }
 /** 42b00 normal quarter copy; 42ba4 replaces that same record if it is the fourth.
  * Caller supplies complete native logical record words or explicit UNKNOWN. */
 void quarter(int body,int length,Record current,Record fourthSnap,boolean fourth){
  tail(body,length);
  int h=cursor[body]=(cursor[body]+1)&63;
  ring[body][h]=fourth ? fourthSnap==null?null:fourthSnap.mark(0x8800) :
      current==null?null:current.mark(0x8000);
 }
}
