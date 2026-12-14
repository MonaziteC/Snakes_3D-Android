package io.monazite.snakes;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;

final class OriginalFloorSurfaceTest {
  static long edge(int ax,int az,int bx,int bz,int u,int v) {
    return (long)(bx-ax)*(v-az)-(long)(bz-az)*(u-ax);
  }
  static int[] material(OriginalFloorSurface.Mesh m,int u,int v) {
    int[] hits=new int[2], a=m.xz;
    for(int i=0;i<a.length;i+=6){
      long x=edge(a[i],a[i+1],a[i+2],a[i+3],u,v),
          y=edge(a[i+2],a[i+3],a[i+4],a[i+5],u,v),
          z=edge(a[i+4],a[i+5],a[i],a[i+1],u,v);
      if((x>=0&&y>=0&&z>=0)||(x<=0&&y<=0&&z<=0))hits[i<m.brightFrom?0:1]++;
    }
    return hits;
  }
  static Game load(String name)throws Exception {
    try(InputStream map=Files.newInputStream(Paths.get("assets/maps",name));
        InputStream script=Files.newInputStream(Paths.get("assets/original",name+".lsc"))){
      return new Game(map,script,name,id->{});
    }
  }
  static void checkIndexedEmission(boolean hex){
    OriginalFloorSurface.Mesh m=OriginalFloorSurface.ordinary(hex);
    int n=hex?6:4;
    assert m.uniqueXZ.length==4*n;
    assert m.vertexId.length==(hex?48:30);
    for(int i=0;i<m.vertexId.length;i++){
      int v=m.vertexId[i]*2;
      assert m.xz[2*i]==m.uniqueXZ[v]&&m.xz[2*i+1]==m.uniqueXZ[v+1];
    }
  }
  static void checkProjectedBytes(Game g,boolean hex) {
    RuntimeCamera camera=new RuntimeCamera(g,g.levelCamera,0,true);
    camera.beginGeometryAt(g.x(g.head),g.z(g.head));
    float x=.375f,z=-.125f;
    camera.beginCell(x,z);
    OriginalFloorSurface.Mesh m=OriginalFloorSurface.ordinary(hex);
    float[] unique=new float[m.uniqueXZ.length*3/2],p=new float[3];
    for(int i=0;i<m.uniqueXZ.length;i+=2) {
      camera.world(g,x+BoardGeometry.halfWorld(m.uniqueXZ[i]),0,z+BoardGeometry.halfWorld(m.uniqueXZ[i+1]),p);
      System.arraycopy(p,0,unique,(i/2)*3,3);
    }
    for(int i=0;i<m.xz.length;i+=2){
      camera.world(g,x+BoardGeometry.halfWorld(m.xz[i]),0,z+BoardGeometry.halfWorld(m.xz[i+1]),p);
      for(int k=0;k<3;k++)assert Float.floatToRawIntBits(p[k])==Float.floatToRawIntBits(unique[m.vertexId[i/2]*3+k]);
    }
    camera.endCell();
  }
  public static void main(String[] args)throws Exception {
    checkIndexedEmission(false);checkIndexedEmission(true);
    Game show=load("level-03");
    assert show.dirs==4&&show.rawMode==2;
    checkProjectedBytes(show,false);
    Game curve=load("level-20");
    assert curve.rawMode==7&&curve.dirs==6;
    checkProjectedBytes(curve,true);
    int[][] colors={{0x00bb22,0x005511},{0x009944,0x004422}};
    OriginalFloorSurface.Mesh tile=OriginalFloorSurface.ordinary(false);
    for(int row=0;row<2;row++)for(int x=7;x<12;x++){
      int cell=show.idx(x,row,1);
      assert show.tile(cell)==-1&&OriginalFloorSurface.paintsTerrain(show,cell);
      assert show.colors[cell]==colors[row][0];
      assert OriginalFloorSurface.darkRgb(show.colors[cell])==colors[row][1];
      int[] center=material(tile,134,425),rim=material(tile,3601,491);
      assert center[0]==0&&center[1]==1&&rim[0]==1&&rim[1]==0;
      int[] right=material(tile,4095,121),left=material(tile,-4095,121);
      assert right[0]==1&&right[1]==0&&left[0]==1&&left[1]==0;
    }
    int[] hexCenter=material(OriginalFloorSurface.ordinary(true),134,425);
    int[] hexBand=material(OriginalFloorSurface.ordinary(true),3850,121);
    assert hexCenter[0]==0&&hexCenter[1]==1&&hexBand[0]==1&&hexBand[1]==0;
    assert OriginalFloorSurface.ordinaryTile(15);
    assert !OriginalFloorSurface.ordinaryTile(0)&&!OriginalFloorSurface.ordinaryTile(4);
    Game boss=load("level-36_boss6");
    assert boss.tile(boss.idx(0,0,0))==-1&&boss.tile(boss.idx(0,0,1))==7;
    assert !OriginalFloorSurface.paintsTerrain(boss,boss.idx(0,0,0));
    assert !OriginalFloorSurface.paintsTerrain(boss,boss.idx(0,0,1));
    System.out.println("Original floor: level03 real adjoining cells, inset/dark ring, paired hole.");
  }
}
