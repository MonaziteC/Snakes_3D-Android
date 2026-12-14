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
    for(int i=0;g.dying()&&i<160;i++)g.advance(1.001f/Game.HZ);
    need(!g.dying()&&g.lives==lives,"one debit after ending");
  }
  public static void main(String[] args)throws Exception{
    need(OriginalDeathFlow.shrinkLength(15)==11&&OriginalDeathFlow.shrinkLength(4)==3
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
    need(self.dying()&&self.lives==1&&!self.over,"self collision plays effect on last life");
    holdUntilFinished(self,0);
    need(self.over,"result after last-life effect");

    Game clear=open("level-03");
    clear.progress=clear.target;
    clear.checkCompletion();
    need(clear.done&&!clear.dying(),"normal completion is separate");
    Game aperture=open("level-36_boss6");
    boolean flips=false;
    for(int p=0;p<2*aperture.area&&!flips;p++)if(!aperture.gap(p)&&!aperture.wall(p))
      for(int heading=0;heading<aperture.dirs;heading++){
        int to=aperture.next(p,heading),other=aperture.landing(p,to);
        if(to==other||aperture.wall(to)||aperture.wall(other))continue;
        aperture.head=aperture.body[0]=p;aperture.heading=heading;aperture.wait=false;
        aperture.length=1;aperture.goal=1;
        aperture.move();
        need(aperture.head==other&&!aperture.dying()&&aperture.lives==3,"legacy valid flip stays separate");
        flips=true;break;
      }
    need(flips,"aperture fixture");
    System.out.println("Death timing + Game paths pass (hard wall, energy, self, last life, completion, aperture).");
  }
}
