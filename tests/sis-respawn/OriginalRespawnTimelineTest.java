package io.monazite.snakes;
final class OriginalRespawnTimelineTest {
 static void eq(int a,int b){if(a!=b)throw new AssertionError(a+" != "+b);}
 static void yes(boolean b){if(!b)throw new AssertionError();}
 static void death(OriginalRespawnTimeline t) {
   for(int i=1;i<=95;i++){t.dispatch();eq(t.state,10);eq(t.phase,i/16);eq(t.tickInPhase,i%16);eq(t.yawOffset,(4090+17*i)&4095);}
   t.dispatch();eq(t.yawOffset,(4090+17*96)&4095);eq(t.tickInPhase,0);
 }
 public static void main(String[] a){
   OriginalRespawnTimeline dead=new OriginalRespawnTimeline(0,4090);
   death(dead);eq(dead.state,7);
   for(int i=0;i<150;i++){dead.dispatch();eq(dead.state,7);yes(!dead.resetSnake && !dead.startLevelClock);}
   OriginalRespawnTimeline live=new OriginalRespawnTimeline(1,4090);
   death(live);eq(live.state,3);
   for(int i=1;i<=4;i++){live.dispatch();eq(live.state,i==4?5:3);yes(!live.resetSnake);}
   live.dispatch();yes(live.resetSnake&&live.initializeLevelClock&&!live.startLevelClock);eq(live.yawOffset,1536);
   for(int i=1;i<=100;i++){live.dispatch();eq(live.state,5);yes(live.hideFrameMarker==(i==80));yes(!live.resetSnake&&!live.startLevelClock);eq(live.yawOffset,(1536+20*i)&4095);}
   for(int i=1;i<=32;i++){live.dispatch();eq(live.state,5);yes(!live.startLevelClock);}
   eq(live.yawOffset,4080);
   live.dispatch();eq(live.state,2);eq(live.yawOffset,0);yes(live.startLevelClock);
   live.dispatch();yes(!live.resetSnake&&!live.startLevelClock);
   System.out.println("ASTRA2_SIS_RESPAWN_STATE_TRACE_PASS");
 }
}
