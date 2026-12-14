package io.monazite.snakes;

import java.nio.file.*;
import java.io.*;
import java.util.Random;

final class ScreenTurnTest {
  static Game level(String name)throws IOException {
    Path p=Paths.get("assets");
    Game g=new Game(Files.newInputStream(p.resolve("maps").resolve(name)),
        Files.newInputStream(p.resolve("original").resolve(name+".lsc")),name,id->{},new Random(1));
    g.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(p.resolve("original").resolve(name+".dat")));
    return g;
  }
  static double[] px(Game g,RuntimeCamera c,float[] m,int target,int from) {
    float[] xyz=new float[3];
    c.world(g,g.dx(target,from),0,g.dz(target,from),xyz);
    double x=0,y=0,w=0;
    for(int j=0;j<4;j++){float p=j==3?1:xyz[j];x+=m[j*4]*p;y+=m[j*4+1]*p;w+=m[j*4+3]*p;}
    if(w<=.5)throw new AssertionError("fixture is behind camera");
    return new double[]{x/w,-y/w};
  }
  static double cross(double[] start,double[] fwd,double[] actual) {
    return (fwd[0]-start[0])*(actual[1]-start[1])-(fwd[1]-start[1])*(actual[0]-start[0]);
  }
  static void actualMove(String name,int mode,int d)throws Exception {
    Game g=level(name);
    RuntimeCamera c=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,mode);
    for(int i=0;i<205;i++)c.update(g,1.001f/Game.HZ,mode);
    c.beginGeometry(g);
    float[] m=new float[16];c.matrices(918f/2048,m,new float[16]);
    int from=g.head;
    double[] origin=px(g,c,m,from,from),fwd=px(g,c,m,g.next(from,g.heading),from);
    g.turn(d,11);g.move();
    double sign=cross(origin,fwd,px(g,c,m,g.head,from));
    if(sign*d>=-.001||g.turnEvents!=1)
      throw new AssertionError(name+" mode="+mode+" old="+from+" new="+g.head+" request="+d+" cross="+sign);
  }
  public static void main(String[] args)throws Exception {
    for(String name:new String[]{"level-03","level-28","level-07","level-20"})for(int mode=1;mode<=4;mode++){
      actualMove(name,mode,1);actualMove(name,mode,-1);
      if(name.equals("level-07")||name.equals("level-20")){
        actualMove(name,mode,2);actualMove(name,mode,-2);
      }
    }
    System.out.println("Screen-turn facing fixtures: 48 actual next cells across four cameras and both faces.");
  }
}
