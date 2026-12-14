package io.monazite.snakes;
import java.nio.file.*;
import java.io.*;
import java.util.Random;
final class SpeedBoundaryAudit {
 static final float DT=.046874f;
 static Game open(String n)throws Exception{
  Path p=Path.of("assets");
  Game g=new Game(Files.newInputStream(p.resolve("maps/"+n)),Files.newInputStream(p.resolve("original/"+n+".lsc")),n,id->{},new Random(0));
  g.wait=false;g.launching=false;g.launchingGrowth=false;g.currentQ=g.targetQ=24576;g.frac=.95f;g.units=20;g.goal=5;
  return g;
 }
 static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
 static void setup(Game g,int p,int h){g.head=g.body[0]=p;g.length=1;g.heading=h;}
 static boolean clear(Game g,int p){return !g.wall(p)&&!g.gap(p);}
 static void highTurns(boolean fixed)throws Exception{
  Game g=open("level-03");
  for(int p=g.area;p<2*g.area;p++) if(clear(g,p))for(int h=0;h<g.dirs;h++){
    int a=g.next(p,h+1),b=g.next(a,h),straight=g.next(a,h+1);
    if(!clear(g,a)||!clear(g,b)||!clear(g,straight)||b==straight)continue;
    setup(g,p,h);
    g.turn(1,11);g.turn(-1,12);
    g.worldTick(DT);
    if(fixed)need(!g.dying()&&g.head==straight&&g.turnEvents==1&&g.queue==-1&&g.queueOwner==12,
        "should consume one input but commit two cells: head="+g.head+" count="+g.turnEvents);
    else need(!g.dying()&&g.head==b&&g.turnEvents==2&&g.queue==0,
        "baseline two-turn reproducibility head="+g.head+" count="+g.turnEvents);
    System.out.printf("DOUBLE_CONSUMPTION_REPRO: start=%d h=%d first=%d Android second=%d one-native-sample path=%d frac=%.7f Q=%d%n",p,h,a,b,straight,g.frac,g.currentQ);
    return;
  }
  throw new AssertionError("no free grid path");
 }
 static void apertureAndEdge()throws Exception{
  Game g=open("level-27");setup(g,g.idx(7,3,0),3);
  g.worldTick(DT);
  need(g.head==g.idx(7,2,1)&&g.face(g.body[1])==0&&!g.dying()&&g.lives==3,"high speed internal hole");
  near(g.time,g.limit-DT,"aperture clock");
  g=open("level-17");setup(g,g.idx(0,1,1),g.dirs/2);
  g.worldTick(DT);
  need(g.gridX(g.head)==-1&&g.face(g.head)==0&&g.face(g.body[1])==1&&!g.dying(),"high speed outer edge");
  near(g.time,g.limit-DT,"edge clock");
 }
 static void hardAndDeath()throws Exception{
  Game g=open("level-03");
  setup(g,g.idx(2,4,1),0);
  g.units=40;g.goal=10;g.invulnerable=0;
  float before=g.frac;int old=g.currentQ;int q=old-((old-4096)>>4);
  g.worldTick(DT);
  need(g.currentQ==2048&&g.units==24&&!g.dying()&&g.lives==3,"hard wall damage");
  near(g.frac,before+(q>>2)/16384f-1+3*(2048>>2)/16384f,"reread slowed Q in same tick");
  g=open("level-03");setup(g,g.idx(2,4,1),0);g.units=4;g.goal=1;g.invulnerable=0;g.lives=1;
  int here=g.head;g.worldTick(DT);
  need(g.dying()&&g.head==here&&g.lives==1,"stop microsteps on lethal hard-wall contact");
  int t=0;for(;g.respawn==null&&t<80;t++)g.worldTick(DT);
  need(g.respawn!=null&&g.lives==0&&!g.over,"one debit at death phase boundary");
  for(t=0;t<95;t++){g.worldTick(DT);need(!g.over&&g.lives==0&&g.head==here,"state10 hold");}
  g.worldTick(DT);need(g.over&&g.respawn==null&&g.lives==0,"last life transitions only once");
 }
 static void near(float a,float b,String k){need(Math.abs(a-b)<.00005f,k+" "+a+" vs "+b);}
 public static void main(String[] args)throws Exception{
  highTurns(args.length!=0&&"fixed".equals(args[0]));apertureAndEdge();hardAndDeath();
  System.out.println("SPEED_WALL_EDGE_APERTURE_AND_LAST_LIFE_PASS");
 }
}
