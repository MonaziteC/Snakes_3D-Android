package io.monazite.snakes;
import java.util.Arrays;

/** State-6 source reference only. No Android gestures relabeled as native inputs. */
final class OriginalCompletionInputHistoryTest {
 static final class Ring {
  final int[] history=new int[512];
  int write, read, held, consumed;
  void reset(boolean clearHistory){
   if(clearHistory){Arrays.fill(history,0);write=read=0;}
  }
  void record(int levels){
   history[write]=levels&0x1ff;write=(write+1)&511;
  }
  int play(boolean state6Phase2) {
   if(state6Phase2)read=0;
   int next=history[read],changed=held^next;
   held=next;consumed &= ~changed;
   read=(read+1)&511;
   if(read>=write)read-=write;
   return held;
  }
  int takeEdges(){int newKeys=held&~consumed;consumed|=newKeys;return newKeys;}
 }
 static void eq(int a,int b){if(a!=b)throw new AssertionError(a+" != "+b);}
 public static void main(String[] x){
  Ring r=new Ring();
  eq(r.read,0);eq(r.write,0);eq(r.history[0],0);
  for(int i=0;i<512;i++)r.record(i==0?1:0);
  eq(r.write,0);eq(r.history[0],1);
  r.record(2);r.record(4);r.record(0);
  eq(r.write,3);eq(r.history[0],2);
  eq(r.play(true),2);eq(r.takeEdges(),2);eq(r.read,1);
  for(int i=1;i<16;i++){eq(r.play(true),2);eq(r.takeEdges(),0);eq(r.read,1);}
  eq(r.play(false),4);eq(r.takeEdges(),4);eq(r.read,2);
  eq(r.play(false),0);eq(r.takeEdges(),0);eq(r.read,0);
  eq(r.play(false),2);eq(r.takeEdges(),2);
  r.reset(false);eq(r.write,3);eq(r.history[0],2);
  r.reset(true);eq(r.write,0);eq(r.read,0);eq(r.history[0],0);
  System.out.println("SIS_STATE6_INPUT_LEVEL_RING_PHASE2_ZERO_PHASE3_CONTINUE_PASS");
 }
}
