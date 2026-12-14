package io.monazite.snakes;
import java.nio.file.*;import java.util.*;
final class DeathCameraCadenceTest {
 static final float DT=.046874f;
 static void need(boolean t,String why){if(!t)throw new AssertionError(why);}
 static int[][] walls={{4,16},{2,4}};
 static Game fatal(String level,int lives,int yaw)throws Exception{
  var g=OriginalTurnRouteTraceTest.load(Path.of("assets"),level);
  g.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(Path.of("assets/original",level+".dat")));
  int[] xy=walls[level.equals("level-01")?0:1];int p=g.coordinate(xy[0],xy[1],1);
  need(!g.gap(p)&&!g.wall(p)&&g.solid(g.next(p,0)),"authored hard wall");
  OriginalTurnRouteTraceTest.setup(g,p,0);g.lives=lives;g.units=4;g.fill=false;g.launchingGrowth=false;g.shield=0;g.invulnerable=0;g.frac=.875f;g.currentQ=g.targetQ=4096;
  g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
  for(int i=0;i<133;i++)g.runtimeCamera.advanceWorldCamera(g,0);
  need(!g.runtimeCamera.opening(),"fixture intro ended");
  g.runtimeCamera.chain.camera.view.f1b4=yaw;
  g.stepRound(DT,0,true);
  need(g.dying()&&g.head==p&&g.lives==lives,"authored wall must kill without early debit "+level+" units="+g.units+" head="+g.head+" p="+p+" Q="+g.currentQ+" frac="+g.frac);
  for(int i=1;i<=42;i++){
   g.stepRound(DT,0,true);
   if(i<42)need(g.respawn==null&&g.lives==lives,"premature life debit");
  }
  need(g.respawn!=null&&g.respawn.state==10&&g.lives==lives-1&&g.respawn.yawOffset==yaw,"state10 after exact explosion handshake");
  return g;
 }
 static void scenario(String level,int lives,int yaw)throws Exception{
   Game slow=fatal(level,lives,yaw),fast=fatal(level,lives,yaw);
   RuntimeCamera c=slow.runtimeCamera,d=fast.runtimeCamera;
   int[] old=null;int distinct=0;
   float frozen=slow.time;
   for(int i=1;i<=96;i++){
    int[] matrixBefore=d.chain.final48.clone();
    for(int j=0;j<5;j++)d.update(fast,.075f,0,true); // extra HUD frames, not world.
    need(Arrays.equals(matrixBefore,d.chain.final48),"HUD independently changed state10 camera before dispatch "+i);
    slow.stepRound(DT,0,true);fast.stepRound(DT,0,true);
    int want=(yaw+17*i)&4095;
    need(c.chain.camera.view.f1b4==want&&d.chain.camera.view.f1b4==want,"fixed camera lagging world dispatch expected yaw "+want+" on "+i);
    need(Arrays.equals(c.chain.final48,d.chain.final48),"camera render frequency affected state10 matrix "+i);
    if(old==null||!Arrays.equals(old,c.chain.final48))distinct++;
    old=c.chain.final48.clone();
    need(slow.time==frozen&&fast.time==frozen&&fast.lives==lives-1,"world timer/lives changed during death");
    if(i==40){
     OriginalWorldClock clock=new OriginalWorldClock(()->0L);long gen=clock.resume(); clock.pause();
     need(!clock.dispatch(gen,()->slow.stepRound(DT,0,true))&&c.chain.camera.view.f1b4==want,"pause advanced death world");
    }
   }
   need(distinct>=95,"yaw changed but matrix did not visibly update on most callbacks");
   if(lives==1){
    need(slow.over&&slow.respawn==null&&slow.runtimeCamera==c&&c.chain.camera.view.f1b4==((yaw+17*96)&4095),"last life dropped final dispatch");
   }else{
    need(slow.respawn.state==3,"missed four-callback preintro stage");
    for(int i=0;i<4;i++)slow.stepRound(DT,0,true);
    need(slow.respawn.state==5&&slow.runtimeCamera==c,"premature camera spawn");
    slow.stepRound(DT,0,true);
    RuntimeCamera spawn=slow.runtimeCamera;
    need(spawn!=c&&spawn.opening()&&spawn.introTick()==0&&slow.wait&&slow.time==slow.limit&&slow.head==slow.spawn,"state5 init deadline");
    float limit=slow.limit;
    for(int i=1;i<=133;i++){
     slow.stepRound(DT,0,true);
     need(slow.time==limit&&spawn.introTick()==i,"countdown ran during opening");
     need(slow.wait==(i<133),"auto-start gate wrong");
    }
    slow.stepRound(DT,0,true);
    need(slow.time<limit&&!slow.wait&&slow.respawn==null,"normal clock must first decrement after auto start");
   }
   System.out.printf("%s lives=%d death camera matrices=%d/96; auto-respawn=%s%n",level,lives,distinct,lives>1);
 }
 public static void main(String[] a)throws Exception{
  scenario("level-01",3,0);scenario("level-03",3,4090);scenario("level-03",1,4090);
  System.out.println("NATIVE_DEATH_CAMERA_CADENCE_AND_RESPAWN_PASS");
 }
}