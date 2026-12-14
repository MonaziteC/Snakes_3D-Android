package io.monazite.snakes;

import java.util.function.Predicate;

/** 44088/44688 + 40d14 + 42744 source reference; narrow no-speed-keys lane. */
final class CompletionNativeQ {
 static final int BOOST=1<<2, BRAKE=1<<5, DEFAULT_SCALE=4096;
 /** CDefaults constructor 675a8, optional integer SnakeSpeed parser 67910..6792c. */
 static int configuredScale(int percent){return (int)(((long)(percent<<12)*0xa3d)>>18);}
 final int normalTarget, scale;
 int current, target, read, rounds;
 final int[] held;
 final int writeBound;
 boolean replay;
 static int targetFromDat(int base){
  if(base<0||base>255)throw new IllegalArgumentException();
  return (int)((((long)base*4096*0x6666)>>18)*0xcccc>>18);
 }
 /** current/target can be boot values or a separately certified state-6 entry snapshot. */
 CompletionNativeQ(int neutral,int scale,int current,int target,int[] held,int writeBound){
  if(scale<0||held.length!=512||writeBound<0||writeBound>511)throw new IllegalArgumentException();
  this.normalTarget=neutral;this.scale=scale;this.current=current;this.target=target;
  this.held=held.clone();this.writeBound=writeBound;
 }
 int sampledMask(int phase,int liveHeld){
  if(phase<0||phase>5)throw new IllegalArgumentException();
  if(phase==2){replay=true;read=0;} // 29c4c..29c54 before the outer body update
  if(!replay)return liveHeld;
  int index=read;
  read=(read+1)&511;
  if(read>=writeBound)read-=writeBound; // 40e88..40e98 subtracts bound once; zero leaves value unchanged
  return held[index];
 }
 /** 40d14 uses integer signed shift, compares to F32 250.880…, then f32->int floor at 250.
  * At nonnegative Q represented here, max(250,integer) gives same final integer. */
 static int approach(int q,int target){
  return q<target?q+512:q-Math.max(250,(q-4096)>>4);
 }
 void candidateSpeedFlags(int flags){
  if((flags&0x40000)!=0)target=Math.min(24576,target+2048); // 43188..431b4
  else if((flags&0x80000)!=0)target=2048;                    // 431bc..431c4
  else if(target<normalTarget)target=Math.min(normalTarget,target+512);
  else if(target>normalTarget){target-=512;if(target<4096)target=normalTarget;}
 }
 /** 267dc calls 4184c once before all four 426f8. Failed guards terminate prefix,
  * deliberately cannot create a state-6 held-speed or collision observation. */
 boolean outer(CompletionNativeBoot b,int phase,int liveHeld,int pendingRaw,
     Predicate<OriginalSignedEdgeStep.Pos> clean){
  int mask=sampledMask(phase,liveHeld);
  // Bit0/1 set original *pending* heading and are also caller proof, not inferred here.
  if((mask&~0x1c0)!=0)return false; // allow no movement/effect control, including no boost/brake
  current=approach(current,target);
  rounds++;
  for(int i=0;i<4;i++){
   int before=b.planned;
   // Operand is re-read here even if no guarded case modifies currentQ after micro 0.
   int scaled=(int)(((long)current*scale)>>12);
   if(!b.micro(scaled,pendingRaw,phase>=2,clean))return false;
   for(int j=before;j<b.planned;j++)candidateSpeedFlags(0); // clean map admits no speed flag
  }
  return true;
 }
}
