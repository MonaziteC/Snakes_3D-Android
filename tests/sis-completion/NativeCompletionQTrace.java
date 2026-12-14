package io.monazite.snakes;
import java.nio.file.*;
import java.util.*;
public final class NativeCompletionQTrace {
 static void eq(int a,int b){if(a!=b)throw new AssertionError(a+" != "+b);}
 static void yes(boolean a){if(!a)throw new AssertionError();}
 static int datBase(String name)throws Exception{
  byte[] a=Files.readAllBytes(Paths.get("assets/original/level-"+name+".dat"));
  int gridBit=40+24*NativeBootTrace.bits(a,24,16);
  return NativeBootTrace.bits(a,gridBit+1+8+16+32+32+256+32+8,8);
 }
 static void prefix(String name,int idx,int expected,int[] first)throws Exception{
  Game g=NativeBootTrace.game(name);
  int base=datBase(name),normal=CompletionNativeQ.targetFromDat(base);
  eq(normal,expected);eq(g.neutral,normal);
  CompletionNativeBoot.NativeMapSeed s=NativeBootTrace.datSeed(name,idx,g);
  CompletionNativeBoot b=new CompletionNativeBoot(s);
  CompletionNativeQ q=new CompletionNativeQ(normal,CompletionNativeQ.DEFAULT_SCALE,4096,normal,new int[512],5);
  int accepted=0,whileLimit=32;
  while(accepted<whileLimit){
   int progress=accepted;
   boolean kept=q.outer(b,0,0,s.opcode,c->NativeBootTrace.plain(g,c));
   if(!kept)break;
   if(progress<first.length)eq(q.current,first[progress]);
   accepted++;
  }
  System.out.printf("%s DAT=%d normal=%d neutralQ-prefix=%d complete consecutive outer; records=%d commits=%d plans=%d lastQ=%d blocked=%s%n",
      name,base,normal,accepted,b.writes-5,b.closedCells,b.planned,q.current,b.blocked);
  // Source parity sanity over an explicit, unblocked early geometrical fixture.
  CompletionNativeBoot body=new CompletionNativeBoot(s);
  CompletionNativeQ trace=new CompletionNativeQ(normal,CompletionNativeQ.DEFAULT_SCALE,4096,normal,new int[512],5);
  for(int i=0;i<first.length;i++){
   yes(trace.outer(body,0,0,s.opcode,c->true));eq(trace.current,first[i]);
  }
 }
 static void phasesAndWrap()throws Exception{
  Game g=NativeBootTrace.game("21");
  CompletionNativeBoot b=NativeBootTrace.boot(g,130,NativeBootTrace.p(28,15,1));
  int[] keys=new int[512];keys[0]=0x40;keys[1]=0x80;keys[2]=0x100;
  CompletionNativeQ r=new CompletionNativeQ(4095,CompletionNativeQ.DEFAULT_SCALE,4096,4095,keys,3);
  eq(r.sampledMask(1,13),13);eq(r.sampledMask(2,13),0x40);eq(r.sampledMask(2,13),0x40);
  eq(r.sampledMask(3,13),0x80);eq(r.sampledMask(4,13),0x100);eq(r.sampledMask(5,13),0x40);
  // Q flows through stage6 handoff, no reset at visuals. Use explicit all-neutral key words.
  CompletionNativeQ q=new CompletionNativeQ(4095,CompletionNativeQ.DEFAULT_SCALE,4096,4095,new int[512],3);
  int[] phase={0,0,1,2,2,3,4,5};int i=0;
  for(int p:phase){yes(q.outer(b,p,0,130,c->true));if(++i==3)eq(q.read,0);}
  yes(b.closedCells>=1);
  eq(q.rounds,8);
  CompletionNativeQ brick=new CompletionNativeQ(4095,CompletionNativeQ.DEFAULT_SCALE,4096,4095,new int[512],3);
  brick.candidateSpeedFlags(0x40000);eq(brick.target,6143);brick.candidateSpeedFlags(0x80000);eq(brick.target,2048);
  brick.candidateSpeedFlags(0);eq(brick.target,2560);
  int[] boost=new int[512];boost[0]=CompletionNativeQ.BOOST;
  CompletionNativeQ explicitBoost=new CompletionNativeQ(4095,CompletionNativeQ.DEFAULT_SCALE,4096,4095,boost,3);
  yes(!explicitBoost.outer(b,2,0,130,c->true));eq(explicitBoost.rounds,0);
 }
 public static void main(String[] a)throws Exception{
  eq(CompletionNativeQ.DEFAULT_SCALE,4096);eq(CompletionNativeQ.configuredScale(100),4095);
  prefix("03",0,3276,new int[]{3846,3596,3346,3096,3608,3358});
  prefix("20",1,4095,new int[]{3846,4358,4108,3858,4370,4120});
  prefix("21",2,4095,new int[]{3846,4358,4108,3858,4370,4120});
  phasesAndWrap();System.out.println("SIS_DAT_Q40_50_STATE6_1X4_REPLAY_PREFIX_PASS");
 }
}
