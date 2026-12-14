package io.monazite.snakes;
final class SceneSubmitHistoryTest {
 static void eq(int a,int b){if(a!=b)throw new AssertionError(a+" != "+b);}
 public static void main(String[] args){
  // Compare the snapshot policy against the exact pre-split order on all opening ticks.
  for(boolean same:new boolean[]{false,true})for(boolean opening:new boolean[]{false,true})
    for(int next=-1;next<=133;next++)for(int old=-1;old<=133;old++){
      int expected=same?old:-1;
      if(!opening||next<expected)expected=-1;
      eq(Scene.historyForFrame(same,opening,next,old),expected);
    }
  eq(Scene.historyForFrame(true,true,100,100),100); // repeated/paused tick does not decay
  eq(Scene.historyForFrame(false,true,100,100),-1); // new level/spawn even if tick equal
  eq(Scene.historyForFrame(true,false,133,132),-1); // no residue after opening
  eq(Scene.historyForFrame(true,true,100,-1),-1); // after surface reset/resize
  System.out.println("Scene per-frame history snapshot policy passed.");
 }
}