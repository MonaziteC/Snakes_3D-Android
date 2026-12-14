package io.monazite.snakes;
import java.nio.file.*;
import java.io.*;
import java.util.*;

final class Bonus01WhiteRouteComparison {
  static void check(boolean v){if(!v)throw new AssertionError();}
  static Game start(int x,int face,int z)throws Exception{
    Path assets=Paths.get(System.getProperty("snakes.assets","assets"));
    try(InputStream a=Files.newInputStream(assets.resolve("maps/bonus_01"));
        InputStream b=Files.newInputStream(assets.resolve("original/bonus_01.lsc"))){
      Game g=new Game(a,b,"bonus_01",s->{},new Random(17));
      g.head=g.idx(x,z,face);g.body[0]=g.head;g.length=g.goal=1;g.units=5;
      g.wait=false;g.launching=false;g.drops.clear();g.foes.clear();
      return g;
    }
  }
  static Game.Rule rule(Game g,int id){for(Game.Rule r:g.rules)if(r.id==id)return r;throw new AssertionError(id);}
  static void move(Game g,int heading,int x,int face,int z){
    g.heading=heading;g.move();check(g.head==g.idx(x,z,face));
  }
  static void sweep(Game g,int x,int step) {
    for(int i=0;i<4;i++)move(g,step<0?2:0,x+i*step,1,4);
    check(!rule(g,100).on&&rule(g,108).on&&rule(g,101).on);
    check(g.progress==25);
  }
  public static void main(String[] args)throws Exception{
    Game fw=start(26,1,4);
    // A later activation can be seen explicitly in this isolated script-hook fixture.
    rule(fw,108).on=false;
    sweep(fw,25,-1);
    sweep(start(21,1,4),22,1);
    Game mid=start(24,1,3);
    move(mid,1,24,1,4);check(mid.progress==5&&rule(mid,100).progress==0);
    move(mid,0,25,1,4);check(mid.progress==10&&rule(mid,100).progress==1);
    // Native middle→endpoint is a discard, not a fresh endpoint-origin arm.
    move(mid,2,24,1,4);move(mid,2,23,1,4);move(mid,2,22,1,4);
    check(mid.progress==30&&!rule(mid,100).on);
    Game wrongFace=start(26,0,4);move(wrongFace,2,25,0,4);
    check(wrongFace.progress==0&&rule(wrongFace,100).progress==0);
    System.out.println("BONUS01_7BB_GAME_DIVERGENCE_CONFIRMED");
  }
}
