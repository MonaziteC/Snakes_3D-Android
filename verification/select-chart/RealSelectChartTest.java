package io.monazite.snakes;
import java.nio.file.*;
import java.io.*;
import java.util.Random;

final class RealSelectChartTest {
  static void yes(boolean b){if(!b)throw new AssertionError();}
  static Game load(String n)throws Exception {
    try(InputStream a=Files.newInputStream(Paths.get("assets/maps",n));
        InputStream b=Files.newInputStream(Paths.get("assets/original",n+".lsc"))) {
      return new Game(a,b,n,s->{},new Random(1));
    }
  }
  static float[] point(Game g,RuntimeCamera view,int x,int z,int face) {
    int origin=g.idx(g.n/2,g.n/2,face),p=g.idx(x,z,face);
    float ox=g.x(origin),oz=g.z(origin);
    view.beginGeometryAt(ox,oz);
    float rx=TerrainChart.relativeX(g,p,origin,false);
    float rz=TerrainChart.relativeZ(g,p,origin,false);
    view.beginCell(rx,rz);
    float[] w=new float[3];view.world(g,rx,BoardGeometry.y(0,face,face),rz,w);
    view.endCell();return w;
  }
  // Orthographic centering/scaling is positive, so this exact projected
  // prefit displacement determines the screen orientation without Android Matrix.
  static double[] screen(float[] w,int sign) {
    final double ex=36,ey=194,ez=67,h=Math.hypot(ex,ez),l=Math.hypot(h,ey);
    double x=w[0],y=w[1],z=sign*w[2];
    return new double[]{(ez*x-ex*z)/h,(ex*ey*x-h*h*y+ez*ey*z)/(h*l)};
  }
  static double deltaY(float[] p,float[] q,int sign){
    return screen(q,sign)[1]-screen(p,sign)[1];
  }
  static void fixture(String name,int mode,int spawnFace,int ax,int az,int anchorFace)throws Exception {
    Game g=load(name);byte[] dat=Files.readAllBytes(Paths.get("assets/original",name+".dat"));
    yes(g.rawMode==mode&&g.face(g.spawn)==spawnFace);
    int n=(dat[3]&255)|((dat[4]&255)<<8);
    yes(n==g.routes.length);
    int opposite=0;
    for(int i=0;i<n;i++){
      int p=g.routes[i][0];
      yes(g.gridX(p)==(dat[5+3*i]&255)&&g.face(p)==(dat[6+3*i]&255)&&g.gridZ(p)==(dat[7+3*i]&255));
      for(int q:g.routes[i])if(g.face(q)!=spawnFace)opposite++;
    }
    yes(g.routes[0][0]==g.idx(ax,az,anchorFace));
    RuntimeCamera chart=new RuntimeCamera(g,0,0,true);
    int bz=az+2; // same x and same hex parity; isolates the increasing DAT row
    float[] a0=point(g,chart,ax,az,0),b0=point(g,chart,ax,bz,0);
    float[] a1=point(g,chart,ax,az,1),b1=point(g,chart,ax,bz,1);
    yes(java.util.Arrays.equals(a0,a1)&&java.util.Arrays.equals(b0,b1));
    double old0=deltaY(a0,b0,-1),old1=deltaY(a1,b1,1);
    double new0=deltaY(a0,b0,1),new1=deltaY(a1,b1,1);
    yes(old0<0&&old1>0&&new0==new1&&new1==old1);
    System.out.printf("%s mode=%d spawnFace=%d raw anchors=%d/%d p0=(%d,%d,%d) row dY %.3f / %.3f → %.3f / %.3f opposite-route-cells=%d%n",
      name,mode,spawnFace,n,n,ax,az,anchorFace,old0,old1,new0,new1,opposite);
  }
  public static void main(String[] args)throws Exception {
    fixture("level-03",2,1,3,2,1);
    fixture("level-26",7,0,18,4,0);
    fixture("level-35",2,1,22,5,1);
    fixture("level-36_boss6",2,1,31,0,1);
    fixture("bonus_06",2,0,39,7,1);
    System.out.println("SELECT_CHART_REAL_03_26_35_36_B06_PASS");
  }
}
