package io.monazite.snakes;
import java.io.*;
import java.nio.file.*;
import java.util.Random;

final class OriginalGreenPickupClockTest {
  static void yes(boolean b){if(!b)throw new AssertionError();}
  static Game game(String name)throws Exception{
    Path p=Paths.get(System.getProperty("snakes.assets","assets"));
    try(InputStream a=Files.newInputStream(p.resolve("maps").resolve(name));
        InputStream b=Files.newInputStream(p.resolve("original").resolve(name+".lsc"))) {
      return new Game(a,b,name,s->{},new Random(17));
    }
  }
  static Game.Rule rule(Game g,int id){for(Game.Rule r:g.rules)if(r.id==id)return r;throw new AssertionError(id);}
  public static void main(String[] args)throws Exception{
    Game boss=game("level-36_boss6");
    Game.Rule r=rule(boss,300);
    yes(r.on&&r.point==41&&boss.style[41]==0);
    yes(boss.routes[41].length==1&&boss.routes[41][0]==boss.idx(59,58,1));
    yes(boss.tile(boss.routes[41][0])==15&&boss.foes.size()==3);
    boss.runtimeCamera=new RuntimeCamera(boss,boss.levelCamera,0);
    int head=boss.head,score=boss.score;float clock=boss.time;
    yes(OriginalEnergyPose.angle(boss.pickupVisualAge(r))==128);
    yes(OriginalEnergyPose.scaleQ12(boss.pickupVisualAge(r))==512);
    yes(OriginalEnergyPose.ORDINARY_TINT==0x00ff00);
    for(int age=0;age<=10;age++)yes(OriginalEnergyPose.scaleQ12(age)==512*Math.min(age,8));
    for(int i=0;i<7;i++)boss.stepRound(.046874f,0,true);
    yes(boss.pickupVisualAge(r)==8&&OriginalEnergyPose.angle(boss.pickupVisualAge(r))==1024);
    yes(OriginalEnergyPose.scaleQ12(boss.pickupVisualAge(r))==4096);
    yes(boss.head==head&&boss.score==score&&boss.time==clock);
    boss.advanceVisual(1f);
    yes(boss.pickupVisualAge(r)==8);
    for(int i=7;i<133;i++)boss.stepRound(.046874f,0,true);
    yes(boss.pickupVisualAge(r)==134&&boss.time==clock&&!boss.runtimeCamera.opening());
    boss.stepRound(.046874f,0,true);yes(boss.pickupVisualAge(r)==135);
    boss.wait=true;boss.stepRound(.046874f,0,true);yes(boss.pickupVisualAge(r)==135);
    boss.reset();yes(boss.pickupVisualAge(r)==135); // Existing object not tied to snake-reset ticks.

    Game normal=game("level-03");normal.wait=false;normal.launching=false;
    normal.worldTick(.046874f);normal.worldTick(.046874f);
    Game.Rule green=rule(normal,307);normal.activate(green,0);
    yes(normal.style[green.point]==0&&normal.pickupVisualAge(green)==1);
    normal.worldTick(.046874f);yes(normal.pickupVisualAge(green)==2);
    yes(OriginalEnergyPose.scaleQ12(normal.pickupVisualAge(green))==1024);
    normal.activate(green,0);yes(normal.pickupVisualAge(green)==1);
    System.out.println("SIS_GREEN_PICKUP_CLOCK_L36_OPENING_L03_PLAY_PASS");
  }
}
