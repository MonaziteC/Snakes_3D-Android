package io.monazite.snakes;

import java.nio.file.*;
import java.io.*;

final class CombinedRoundTripTest {
  static void need(boolean x,String phase){if(!x)throw new AssertionError(phase);}
  static void step(Game g,OriginalWorldClock clock,long[] now,float dt){
    now[0]=clock.deadline();
    need(clock.dispatch(clock.generation(),()->g.stepRound(dt,0,true)),"one live scheduled dispatch");
  }
  public static void main(String[] args)throws Exception{
    Path p=Path.of("assets");
    Game g=new Game(Files.newInputStream(p.resolve("maps/level-27")),Files.newInputStream(p.resolve("original/level-27.lsc")),"level-27",id->{});
    int mode=OriginalCamera.levelCameraByte(Files.readAllBytes(p.resolve("original/level-27.dat")));
    RuntimeCamera c=g.runtimeCamera=new RuntimeCamera(g,mode,0);
    float dt=1.001f/Game.HZ;
    for(int i=0;i<132;i++){g.stepRound(dt,0,true);need(g.wait,"start before intro end");}
    g.stepRound(dt,0,true);
    need(!c.opening()&&!g.wait,"auto starts after actual frame 133");
    long[] now={0};
    OriginalWorldClock clock=new OriginalWorldClock(()->now[0]);
    long t=clock.resume();
    g.advanceVisual(2f);
    need(g.ticks==0&&!clock.dispatch(t,()->g.stepRound(dt,0,true)),"render does not run world");
    now[0]=clock.deadline();
    need(clock.dispatch(t,()->g.stepRound(dt,0,true))&&g.ticks==1,"one world callback");
    boolean wall=false;
    for(int p0=g.area;p0<2*g.area&&!wall;p0++)if(!g.wall(p0)&&!g.gap(p0))
      for(int h=0;h<g.dirs;h++)if(g.solid(g.next(p0,h))){
        g.head=g.body[0]=p0;g.length=1;g.heading=h;g.invulnerable=0;g.units=15;
        g.move();wall=true;
        need(g.units==4&&!g.dying()&&g.lives==3,"hard wall nonfatal");
        break;
      }
    need(wall,"wall from real level");
    g.head=g.body[0]=g.idx(7,3,0);g.length=1;g.heading=3;g.units=15;
    g.move();need(g.head==g.idx(7,2,0)&&!g.dying(),"first step enters aperture");
    g.move();need(g.head==g.idx(7,2,1)&&!g.dying(),"second step crosses exactly once");
    g.units=4;g.invulnerable=0;
    int here=g.head;
    g.hit(2);need(g.dying()&&g.head==here&&g.lives==3,"death starts at its actual position");
    for(int n=0;n<40;n++)g.advanceVisual(.01f);
    need(g.death.counter==0&&g.lives==3,"render does not age death");
    int used=0;
    for(;g.respawn==null&&used<80;used++)step(g,clock,now,dt);
    need(used>=42&&g.respawn!=null&&g.lives==2,"one debit after CExplosion");
    // 0x2a46c phase boundaries and 0x2970c/0x29544 initialization/completion.
    for(int i=1;i<=95;i++){
      step(g,clock,now,dt);
      need(g.respawn.state==10&&g.respawn.phase==i/16&&g.respawn.tickInPhase==i%16,"state10 tick "+i);
      need(g.head==here&&g.runtimeCamera==c,"no early reset");
      if(i==1||i==17||i==81)need(g.respawn.paletteMode==(i==1?1:i==17?2:3),"palette phase marker");
    }
    step(g,clock,now,dt);
    need(g.respawn.state==3&&g.head==here,"state10 finishes at 96");
    for(int i=1;i<=4;i++){step(g,clock,now,dt);need(g.respawn.state==(i==4?5:3),"restart state3 delay");}
    step(g,clock,now,dt);
    need(g.respawn.resetSnake&&g.head==g.spawn&&g.wait,"state5 initialize at 101");
    need(g.runtimeCamera!=c&&g.runtimeCamera.opening()&&g.runtimeCamera.introTick()==0,"new original opening");
    need(g.time==g.limit,"reload native level clock");
    for(int i=1;i<=132;i++){
      step(g,clock,now,dt);
      need(g.runtimeCamera.introTick()==i&&g.wait&&g.ticks==0&&g.time==g.limit,"respawn opening "+i);
    }
    step(g,clock,now,dt);
    need(g.respawn==null&&!g.dying()&&!g.wait&&!g.runtimeCamera.opening()&&g.ticks==0&&g.time==g.limit,
        "234: automatic start only after restored clock/intro");
    step(g,clock,now,dt);
    need(g.ticks==1&&g.time<g.limit,"235: active PLAY receives first world callback");

    g.lives=1;g.die();
    for(int i=0;g.respawn==null&&i<90;i++)step(g,clock,now,dt);
    need(g.respawn!=null&&g.lives==0&&!g.over,"last life shows state10");
    c=g.runtimeCamera;
    for(int i=0;i<95;i++){step(g,clock,now,dt);need(!g.over&&g.runtimeCamera==c,"last life never restarts");}
    step(g,clock,now,dt);
    need(g.over&&g.lives==0&&g.respawn==null&&g.runtimeCamera==c,"last life state7, no respawn");
    System.out.println("COMBINED_ROUND_TRIP_PASS: intro, timer, wall, live aperture, fixed-rate death and respawn gate");
  }
}
