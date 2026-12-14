package io.monazite.snakes;
import java.util.function.Predicate;

/** Source-only SIS 440e0..44610 / 427cc..43184 reference. No motion or Game state writes. */
final class CompletionNativeBoot {
 static final int BODY=0, Q=4096;
 static final class NativeMapSeed {
  final int span,mode,opcode; final boolean hex; final OriginalSignedEdgeStep.Pos spawn;
  NativeMapSeed(int span,int mode,boolean hex,OriginalSignedEdgeStep.Pos spawn,int opcode){
   this.span=span;this.mode=mode;this.hex=hex;this.spawn=spawn;
   // 44168..44194: normalize input opcode for CLevel's grid type (not +752 wrap mode).
   this.opcode=hex ? ((opcode&128)==0?129:opcode) : ((opcode&128)!=0?4:opcode);
  }
 }
 final NativeMapSeed seed; final CompletionOccupancyEvents occ;
 OriginalSignedEdgeStep.Pos live, target; final OriginalSignedEdgeStep.Pos bootFirst;
 int accumulator, quarters, length=5, writes=5, planned, closedCells;
 boolean launchGrow=true, blocked;
 static CompletionOccupancyEvents.Record record(OriginalSignedEdgeStep.Pos p,int flags){
  // Raw logical Y is face*4096; 35b80 puts signed physical Y in a separate field.
  return new CompletionOccupancyEvents.Record(p.x*Q,p.face*Q,p.z*Q,flags);
 }
 CompletionNativeBoot(NativeMapSeed seed){
  this.seed=seed;
  if(!OriginalSignedEdgeStep.inBoard(seed.spawn,seed.span,seed.span))throw new IllegalArgumentException();
  occ=new CompletionOccupancyEvents(seed.span,true);
  CompletionOccupancyEvents.Record empty=new CompletionOccupancyEvents.Record(0,0,0,0);
  for(int i=0;i<64;i++)occ.seedRecord(BODY,i,empty);
  // 44248 and 444d0 are direct 391ec calls, not 38e80 wrap calls.
  // For narrow fixture reconstruct raw same-face interior targets only.
  live=seed.spawn;bootFirst=interiorBoot(live);
  target=interiorBoot(bootFirst);
  for(int i=1;i<=5;i++)occ.seedRecord(BODY,i,record(live,(i==1||i==5)?0x800:0));
  occ.seedCursor(BODY,5);
 }
 private OriginalSignedEdgeStep.Pos interiorBoot(OriginalSignedEdgeStep.Pos from){
  OriginalSignedEdgeStep.Step s=step(from,seed.opcode);
  if(s.kind!=OriginalSignedEdgeStep.Kind.HORIZONTAL ||
     !OriginalSignedEdgeStep.inBoard(s.target,seed.span,seed.span))
   throw new IllegalArgumentException("boot window reaches perimeter");
  return s.target;
 }
 private OriginalSignedEdgeStep.Step step(OriginalSignedEdgeStep.Pos from,int nextRaw){
  return OriginalSignedEdgeStep.step(seed.mode,seed.hex,seed.span,seed.span,from,
    from.face,nextRaw,nextRaw,false);
 }
 /** q is the *already* externally certified scaled +288 value.
  * Predicate certifies source/destination has no changes to normal ground, flag +188,
  * or launch growth. A caller may not pass unproven data or switch opcodes mid-window. */
 boolean micro(int q,int pendingRaw,boolean outline,Predicate<OriginalSignedEdgeStep.Pos> clean){
  if(blocked)return false;
  if(q<0||q>24576||!clean.test(live)||!clean.test(target)){blocked=true;return false;}
  accumulator+=q>>2;
  while(accumulator-quarters*Q>=Q){
   // Known straight-line no-cut/no-detach/no-flip source record: +188 flags=0.
   boolean end=quarters==3;
   occ.quarter(BODY,length,record(live,0),record(target,0),end);
   writes++;
   // 42a50..42a68 release at +3320=16 without writing length 16.
   if(launchGrow){if(length+1>=16)launchGrow=false;else length++;}
   if(!end){quarters++;continue;}
   quarters=0;accumulator-=4*Q;live=target;closedCells++;
   OriginalSignedEdgeStep.Step next=step(live,pendingRaw);
   if(next.kind!=OriginalSignedEdgeStep.Kind.HORIZONTAL&&next.kind!=OriginalSignedEdgeStep.Kind.PERIODIC ||
     !OriginalSignedEdgeStep.inBoard(next.target,seed.span,seed.span) || !clean.test(next.target)){
    target=null;blocked=true;return false;
   }
   // Native RNG is consumed on any planner entry, but not needed for these no-hard paths:
   // r11 has not locked, so first legal candidate ignores own-occupant bit and is final.
   target=next.target;planned++;
   occ.anchors(BODY,record(live,0),record(target,0),outline);
  }
  return true;
 }
}
