package io.monazite.snakes;
import java.util.Arrays;
import java.util.BitSet;

/** Source-derived state-6 phase2/3+ movement reference. Intentionally not called by runtime.
 * Caller must provide the native pending heading, RNG choice and frozen occupancy
 * if an obstruction makes them observable. The supplied Game is read only.
 */
final class CompletionShadowReference {
 interface NativeInputs {
  /** +16 (pending) at the cell boundary, represented in Game heading units. */
  int pendingDirection(int callback,int cell,int committed);
  /** One divmod10 side per cell decision, -1 means unavailable. */
  int retryBit(int cell,int committed);
  /** Full native occupancy: 0/1 or -1 if unknown, never inferred from Android body. */
  int frozenOwnOccupancy(int cell);
 }
 enum Status { RUNNING, UNSUPPORTED, NATIVE_DYING, FINISHED }
 final Game map;
 final int[] body;
 final BitSet clearedSoft=new BitSet();
 int head, heading, previous, accumulator, callbacks, moved;
 Status status=Status.RUNNING;
 CompletionShadowReference(Game frozen,int head,int heading,int previous,int phaseQ12,int[] body){
  map=frozen;this.head=head;this.heading=heading;this.previous=previous;
  accumulator=phaseQ12;this.body=body.clone();
  if(body.length<1||body[0]!=head||phaseQ12<0||phaseQ12>=16384)throw new IllegalArgumentException();
 }
 private int next(int direction){
  return map.edgeMode()?map.edgeProjectedNext(head,direction,heading):map.next(head,direction);
 }
 static int rejectTurn(int dirs,int direction,int sideBit){
  return Math.floorMod(direction+(sideBit==1?1:-1)*(dirs==6?2:1),dirs);
 }
 private boolean commit(NativeInputs inputs) {
  int selected=inputs.pendingDirection(callbacks,head,heading);
  if(selected<0||selected>=map.dirs){status=Status.UNSUPPORTED;return false;}
  boolean aperture=map.gap(head),outside=!map.onMap(head);
  if(aperture||outside)selected=heading; // 42c20..42cc0 and signed board helper
  boolean vertical=aperture&&previous>=0&&map.face(previous)==map.face(head);
  int sideBit=inputs.retryBit(head,heading); // 42ccc: one PRNG draw per decision, even if straight succeeds.
  boolean hardSeen=false;
  // r9 0 through 5 are probed. At r9==6, native 430ec..43128
  // marks the body dying even if the sixth update generated another heading.
  for(int ri=0;ri<6;ri++){
   int candidate=vertical?map.coordinate(map.gridX(head),map.gridZ(head),1-map.face(head)):next(selected);
   vertical=false;
   boolean hard=map.solid(candidate);
   if(hard)hardSeen=true;
   // 42e14..68 traverses a soft wall and changes the terrain even after +5384.
   // Local overlay records only the witnessed removal, not the original wall
   // destruction effect/resource lifecycle. Original Game/map never changed.
   if(!hard&&map.wall(candidate)&&!clearedSoft.get(candidate)){
    if(!map.onMap(candidate)){status=Status.UNSUPPORTED;return false;}
    clearedSoft.set(candidate);
   }
   int own=hardSeen?inputs.frozenOwnOccupancy(candidate):0;
   if(!hard&&own<0){status=Status.UNSUPPORTED;return false;}
   if(!hard&&own==0){
    previous=head;
    heading=OriginalHoleStep.onDestinationFace(selected,map.face(head),map.face(candidate),map.dirs);
    System.arraycopy(body,0,body,1,body.length-1);body[0]=head=candidate;moved++;
    return true;
   }
   if(ri==5)break;
   if(ri==0){
    if(sideBit!=0&&sideBit!=1){status=Status.UNSUPPORTED;return false;}
   }
   selected=rejectTurn(map.dirs,ri<=1?heading:selected,sideBit);
   if(ri<=1)sideBit^=1;
  }
  status=Status.NATIVE_DYING;
  return false;
 }
 /** Four native 426f8 cadence pieces, with Q already supplied by the verified input/speed state.
  * Phase0/1 normal damage and the native input replay producer are outside this reference. */
 void advance(int phase,int[] effectiveQ,NativeInputs inputs) {
  if(status!=Status.RUNNING)return;
  if(phase<2||phase>5||effectiveQ.length!=4){status=Status.UNSUPPORTED;return;}
  callbacks++;
  for(int v:effectiveQ){
   if(v<0){status=Status.UNSUPPORTED;return;}
   accumulator+=v>>2;
   while(accumulator>=16384){
    if(!commit(inputs)){
     // True native dying stops motion; suppress consumption of an unknown boundary.
     accumulator=16383;return;
    }
    accumulator-=16384;
   }
  }
 }
 int visibleTile(int cell){return cell>=0&&clearedSoft.get(cell)?-1:map.tile(cell);}
 boolean isolatedFrom(int[] scoreVector){
  return Arrays.equals(scoreVector,new int[]{map.score,map.lives,map.letters,map.nokia,map.head,map.units});
 }
}
