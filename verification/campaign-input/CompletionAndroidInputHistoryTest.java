package io.monazite.snakes;
final class CompletionAndroidInputHistoryTest{
 static void eq(long a,long b){if(a!=b)throw new AssertionError(a+" != "+b);}
 static void yes(boolean x){if(!x)throw new AssertionError();}
 static void touch(Main m,int k,int idx,int t,int[] id,int... pair){
   int[] sign=new int[id.length],band=new int[id.length];
   for(int i=0;i<id.length;i++){sign[i]=pair[2*i];band[i]=pair[2*i+1];}
   WindowSerialTest.event(m,k,idx,t,id,sign,band);
 }
 static Main host(String l,int f)throws Exception{
   return WindowSerialTest.host(l,f,1,918,2048,new int[]{0,71,0,113});
 }
 static void sample(Game g){g.stepRound(.046874f,0,true);}
 static void singleAndOverlap(String l,int f)throws Exception{
   Main m=host(l,f);Game g=m.game;int[] p=WindowSerialTest.entry(g,f,1);
   // Real extracted Activity/HUD, left DOWN lives across one world call.
   touch(m,0,0,0,new int[]{4},1,0);
   sample(g);CompletionAndroidInputHistory.Sample s=g.completionInput.slot(0);
   eq(s.levels,1);eq(s.touchPulseCount,0);eq(g.turnEvents,1);eq(g.head,p[2]);
   touch(m,5,1,70,new int[]{4,7},1,0,-1,0);
   sample(g);s=g.completionInput.slot(1);eq(s.levels,3);eq(s.touchPulseCount,0);
   touch(m,6,0,130,new int[]{4,7},1,0,-1,0);
   sample(g);s=g.completionInput.slot(2);eq(s.levels,2);
   touch(m,1,0,190,new int[]{7},-1,0);
   sample(g);s=g.completionInput.slot(3);eq(s.levels,0);eq(s.touchPulseCount,0);
   // Upper-side short tap is delivered only at UP; must be impulse, not stuck owner.
   m=host(l,f);g=m.game;p=WindowSerialTest.entry(g,f,1);
   touch(m,0,0,0,new int[]{0},1,1);touch(m,1,0,16,new int[]{0},1,1);
   sample(g);s=g.completionInput.slot(0);eq(s.levels,0);eq(s.touchPulseBits,1);eq(s.touchPulseCount,1);
   yes(!s.collapsed()&&s.adapted());eq(g.turnEvents,1);eq(g.head,p[2]);
   sample(g);s=g.completionInput.slot(1);eq(s.combined,0);
   // Quick independent touches then reuse same id and cancel; earlier ones still survive.
   m=host(l,f);g=m.game;
   touch(m,0,0,0,new int[]{0},1,0);touch(m,1,0,7,new int[]{0},1,0);
   touch(m,0,0,11,new int[]{0},1,0);touch(m,1,0,18,new int[]{0},1,0);
   touch(m,0,0,22,new int[]{0},-1,0);touch(m,3,0,29,new int[]{0},-1,0);
   sample(g);s=g.completionInput.slot(0);eq(s.touchPulseBits,1);eq(s.touchPulseCount,2);yes(s.collapsed());
 }
 static void historyAndSnapshot()throws Exception{
   CompletionAndroidInputHistory a=new CompletionAndroidInputHistory();
   a.press(-8,TouchControls.Action.LEFT);
   a.release(-8);a.step();eq(a.slot(0).combined,0); // no fabricated hardware pulse
   for(int i=1;i<512;i++)a.step();
   a.press(5,TouchControls.Action.HARD_RIGHT);a.step();eq(a.slot(0).index,512);
   eq(a.slot(0).levels,18);eq(a.slot(511).index,511);
   Game g=host("level-20",1).game; g.ordinaryCompletionEnabled=true;
   g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
   for(int i=0;i<133;i++)g.stepRound(.046874f,0,true);
   g.completionInput.press(1,TouchControls.Action.LEFT);sample(g);
   g.progress=g.target;g.checkCompletion();
   CompletionAndroidInputHistory.Snapshot s=g.completionInput.frozen();
   yes(s!=null);eq(s.head,g.head);eq(s.heading,g.heading);eq(s.nativeOwnOccupancy(g.head),-1);
   eq(s.nativeOwnOccupancy(g.coordinate(-1,0,0)),0);
   int[] before=g.body.clone();int[] read=s.orderedCells();read[0]=-17;
   eq(s.orderedCells()[0],g.head);yes(java.util.Arrays.equals(before,g.body));
   long n=g.completionInput.sampleCount();sample(g);eq(g.completionInput.sampleCount(),n);
   eq(a.slot(0).levels,18);a.clearHeld();a.step();eq(a.slot(1).combined,0);
 }
 static void tutorialAndRespawn()throws Exception {
   Game t=OriginalTurnRouteTraceTest.load(java.nio.file.Path.of("assets"),"intro5");
   t.wait=false;for(int i=0;i<4;i++)sample(t);eq(t.completionInput.sampleCount(),0);
   Game g=host("level-03",1).game;g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
   for(int i=0;i<133;i++)sample(g);
   g.completionInput.press(4,TouchControls.Action.LEFT);sample(g);
   yes(g.completionInput.sampleCount()>0);g.lives=2;g.die();
   RuntimeCamera old=g.runtimeCamera;
   for(int i=0;i<320&&g.runtimeCamera==old;i++)sample(g);
   yes(g.runtimeCamera!=old&&g.lives==1);
   eq(g.completionInput.sampleCount(),0);yes(g.completionInput.slot(0)==null);
   for(int i=0;i<133;i++)sample(g);eq(g.completionInput.sampleCount(),0);
   sample(g);eq(g.completionInput.slot(0).combined,0);
 }
 public static void main(String...x)throws Exception{
   for(String n:new String[]{"level-03","level-20","level-21"})for(int f=0;f<2;f++)singleAndOverlap(n,f);
   historyAndSnapshot();tutorialAndRespawn();
   System.out.println("SIS_COMPLETION_PORT_OBSERVER_TOUCH_HISTORY_WRAP_RESPAWN_PASS");
 }
}
