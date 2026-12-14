package io.monazite.snakes;
import java.io.*;
import java.nio.file.*;
import java.util.Random;

final class RibTrace {
  static void check(boolean b){if(!b)throw new AssertionError();}
  static Game real(String level)throws Exception{
    try(InputStream a=Files.newInputStream(Paths.get("assets/maps",level));
        InputStream b=Files.newInputStream(Paths.get("assets/original",level+".lsc"))){
      return new Game(a,b,level,x->{},new Random(1));
    }
  }
  static void place(Game g,int x,int z,int h) {
    g.head=g.idx(x,z,1);g.body[0]=g.head;g.length=1;
    g.heading=h;g.wait=false;g.frac=1;g.units=40;g.launching=false;
  }
  static void stations(Game g) {
    g.frac=.625f;
    check(OriginalSnakeRingStations.firstDistance(g.frac)==.625f);
    check(OriginalSnakeRingStations.VISIBLE_INTERVAL==.5f);
    check(!OriginalSnakeRingStations.visibleHistoryRecord(1)&&OriginalSnakeRingStations.visibleHistoryRecord(2));
    if(g.rawMode!=7)return;
    RuntimeCamera cam=new RuntimeCamera(g,g.levelCamera,0);
    cam.beginGeometry(g);
    float[] a=new float[3],b=new float[3],again=new float[3];
    cam.beginCell(.2f,.3f);
    int i=(OriginalSnakeRib.TRANSVERSE[0]-5)*3,j=(OriginalSnakeRib.TRANSVERSE[1]-5)*3;
    cam.world(g,.2f+SnakeMesh.RING[i]/32768f,.5f-SnakeMesh.RING[i+1]/32768f,.3f,a);
    cam.world(g,.2f+SnakeMesh.RING[j]/32768f,.5f-SnakeMesh.RING[j+1]/32768f,.3f,b);
    cam.world(g,.2f+SnakeMesh.RING[i]/32768f,.5f-SnakeMesh.RING[i+1]/32768f,.3f,again);
    cam.endCell();
    check(java.util.Arrays.equals(a,again)&&!java.util.Arrays.equals(a,b));
  }
  public static void main(String[]v)throws Exception {
    check(java.util.Arrays.equals(OriginalSnakeRib.TRANSVERSE,new int[]{7,8,8,9}));
    check(java.util.Arrays.equals(OriginalSnakeRib.LONGITUDINAL,new int[]{2,7,4,9}));
    Game straight=real("level-26");
    boolean found=false;
    for(int z=2;z<straight.n-2&&!found;z++)for(int x=2;x<straight.n-8&&!found;x++){
      boolean candidate=true;
      for(int h=0;h<7;h++){int p=straight.idx(x+h,z,1);if(straight.wall(p)||straight.gap(p))candidate=false;}
      if(!candidate)continue;
      place(straight,x,z,0);straight.goal=8;
      for(int h=1;h<7;h++){
        straight.move();check(straight.head==straight.idx(x+h,z,1));
      }
      check(straight.length>=6);
      stations(straight);found=true;
      System.out.println("L26 long straight: "+x+","+z+"→"+(x+6)+","+z);
    }
    check(found);
    Game bend=real("level-20");
    place(bend,5,7,1);int at=bend.head;
    bend.turn(1);bend.move();check(bend.head!=at&&bend.heading==2&&bend.face(bend.head)==1);
    check(Math.abs(bend.dx(bend.body[0],bend.body[1]))>0&&Math.abs(bend.dz(bend.body[0],bend.body[1]))>0);
    stations(bend);
    Game flip=real("level-20");
    place(flip,0,7,3);flip.move();int above=flip.head;
    flip.turn(1);flip.move();check(flip.face(above)==1&&flip.face(flip.head)==0);
    check(flip.gridX(flip.head)==-1&&flip.gridX(above)==-1);
    stations(flip);
    System.out.println("SIS_RIB_STATIONS_L26_L20_PASS");
  }
}
