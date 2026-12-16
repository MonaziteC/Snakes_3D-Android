package io.monazite.snakes;

import java.nio.file.*;
import java.io.*;
import java.util.Random;

final class OriginalDeathFlowTest {
  static Game open(String level)throws Exception{
    Path assets=Paths.get("assets");
    return new Game(Files.newInputStream(assets.resolve("maps").resolve(level)),
        Files.newInputStream(assets.resolve("original").resolve(level+".lsc")),level,id->{},new Random(1));
  }
  static void need(boolean yes,String context){if(!yes)throw new AssertionError(context);}
  static void holdUntilFinished(Game g,int lives){
    for(int i=0;g.dying()&&i<400;i++)g.worldTick(1f/Game.HZ);
    need(!g.dying()&&g.lives==lives,"one debit after ending");
  }
  // Real quarter-ring movement and self-contact; grant growth so a tight
  // loop bites the body instead of running over the retiring end station.
  static void bite(String level,boolean shield,int... expected)throws Exception{
    Game g=open(level);
    g.levelCamera=6;
    g.ordinaryCompletionEnabled=true;
    if (OriginalLiveOpeningBody.supportsAuditedSquareOpening(g)) g.enableAuditedSquareOpeningTrial();
    else g.enableNativeOpeningBodyTrial();
    g.runtimeCamera=new RuntimeCamera(g,6,0);
    for(int i=0;i<133;i++)g.stepRound(1f/Game.HZ,0,true);
    g.grow=50;
    g.shield=shield?18f:0f;
    OriginalLiveOpeningBody body=g.nativeOpeningBody();
    for(int t=0;t<60;t++){
      if(t>=4 && t%4==0){g.turnFromControls(1,1);g.finishTouchTurns();}
      int before=g.units;
      g.stepRound(1f/Game.HZ,0,true);
      if(g.dying() || g.units<before)break;
    }
    int cursor=body.ringCursor();
    for(int i=0;i<expected.length;i++){
      if(i>0)g.stepRound(1f/Game.HZ,0,true);
      int n=expected[i];
      need(g.units==n && body.retained()==n,level+" world and rendered trail at "+i);
      need(g.lives==3 && body.ringCursor()==cursor,"no early debit or head movement");
      if(shield){
        need(!g.dying() && g.shield>0,"shielded bite only cuts the tail");
        return;
      }
      need(g.death.state==(n==1?OriginalDeathFlow.EXPLODING:OriginalDeathFlow.SHRINK)
          && g.respawnHidesSnake()==(n==1),"mesh visible until burst");
    }
    need(g.death.counter==1,"first explosion update on the final cut");
    holdUntilFinished(g,2);
  }
  public static void main(String[] args)throws Exception{
    bite("level-09",false,38,34,30,26,22,18,14,10,6,4,3,2,1);
    bite("level-16",false,30,26,22,18,14,10,6,4,3,2,1);
    bite("level-09",true,23);
    bite("level-16",true,15);
    Game bonus=open("bonus_01");
    bonus.levelCamera=6;
    bonus.enableAuditedBonusSettlement();
    bonus.units=4;bonus.fill=false;bonus.shield=0;
    bonus.nativeOpeningTrialWall(bonus.head,true);
    need(bonus.death.state==OriginalDeathFlow.EXPLODING && bonus.death.counter==1,"immediate bonus burst");
    need(OriginalDeathFlow.shrinkLength(15)==11&&OriginalDeathFlow.shrinkLength(4)==3
        &&OriginalDeathFlow.shrinkLength(5)==4 && OriginalDeathFlow.shrinkLength(7)==4
        &&OriginalDeathFlow.shrinkLength(1)==1,"shrink");
    OriginalDeathFlow f=new OriginalDeathFlow();
    need(f.begin()&&!f.begin(),"only one sequence");
    f.startExplosion();
    for(int i=1;i<=41;i++){
      need(!f.advanceExplosion(),"debit before explosion finishes: "+i);
      if(i==32)need(f.fade==4096,"hold fade through count32");
      if(i==40)need(f.fade==0&&!f.finished,"count40 fade reaches zero but not finished");
    }
    need(f.finished&&f.advanceExplosion()&&!f.advanceExplosion(),"finish observed once on following outer update");

    Game wall=open("level-03");
    boolean hit=false;
    for(int p=wall.area;p<2*wall.area&&!hit;p++)if(!wall.wall(p)&&!wall.gap(p))
      for(int heading=0;heading<wall.dirs;heading++)if(wall.solid(wall.next(p,heading))){
        wall.head=wall.body[0]=p;wall.length=1;wall.heading=heading;
        wall.wait=false;wall.invulnerable=0;wall.units=15;wall.move();hit=true;
        need(wall.units==4&&wall.lives==3&&!wall.dying(),"first hard wall hit is not death");
        break;
      }
    need(hit,"hard wall fixture");

    Game zero=open("level-03");
    zero.wait=false;zero.units=4;zero.invulnerable=0;
    int location=zero.head;
    zero.hit(2);
    need(zero.dying()&&zero.lives==3&&zero.head==location,"energy zero starts at old position");
    zero.die();zero.turn(1,11);zero.move();
    need(zero.head==location&&zero.queue==0,"repeat/input during death");
    zero.progress=zero.target;
    zero.checkCompletion();
    need(!zero.done,"next level must not preempt death");
    holdUntilFinished(zero,2);
    need(zero.wait&&!zero.over&&zero.head==zero.spawn,"return to existing respawn gate");

    Game self=open("level-03");
    self.lives=1;self.wait=false;self.length=3;self.goal=4;self.units=12;
    self.body[1]=self.next(self.head,self.heading);
    self.move();
    need(self.dying()&&self.units==8&&self.lives==1&&!self.over,"legacy bite shrinks on contact");
    holdUntilFinished(self,0);
    need(self.over,"result after last-life effect");

    Game clear=open("level-03");
    clear.progress=clear.target;
    clear.checkCompletion();
    need(clear.done&&!clear.dying(),"normal completion is separate");
    System.out.println("Death timing + Game paths pass (hard wall, energy, self, last life, completion).");
  }
}
