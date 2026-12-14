package io.monazite.snakes;

import java.io.*;
import java.nio.file.*;
import java.util.*;

final class TerrainChartTest {
  static Game level(String name)throws IOException {
    Path p=Paths.get("assets");
    try(InputStream m=Files.newInputStream(p.resolve("maps").resolve(name));
        InputStream l=Files.newInputStream(p.resolve("original").resolve(name+".lsc"))){
      return new Game(m,l,name,id->{},new Random(1));
    }
  }
  static void check(String name)throws Exception {
    Game g=level(name);
    boolean periodic=g.rawMode==2;
    int center=g.head,hx=center%g.n,hz=center%g.area/g.n,side=center/g.area;
    Set<Integer> cells=new HashSet<>();
    Set<Long> footprint=new HashSet<>();
    int seenHoles=0;
    // Full chart verifies all extreme periodic representatives, including
    // the actual smaller PLAY subset at the same origin.
    for(int layer=0;layer<2;layer++){
      if(!TerrainChart.paintsTerrainLayer(layer,true))continue;
      int x0=periodic?-(g.n/2):-hx,z0=periodic?-(g.n/2):-hz;
      for(int dz=z0;dz<z0+g.n;dz++)for(int dx=x0;dx<x0+g.n;dx++){
        int pos=g.idx(hx+dx,hz+dz,side);
        assert cells.add(pos) : name+" duplicate selected cell";
        float x=TerrainChart.relativeX(g,pos,center,periodic),z=TerrainChart.relativeZ(g,pos,center,periodic);
        assert x==dx+g.gridRowOffset(hz+dz)-g.gridRowOffset(hz) : name+" periodic hex phase";
        assert z==dz*g.gridRowSpacing() : name+" bad z";
        if(g.gap(pos)){seenHoles++;continue;}
        long key=(((long)Float.floatToRawIntBits(x==0?0:x))<<32)
                 | (Float.floatToRawIntBits(z==0?0:z)&0xffffffffL);
        assert footprint.add(key) : name+" duplicate terrain footprint";
      }
    }
    assert cells.size()==g.area&&footprint.size()+seenHoles==g.area;
    for(int d=0;d<g.dirs;d++){
      int p=g.next(center,d);
      assert cells.contains(p);
      if(periodic){
        float x=TerrainChart.relativeX(g,p,center,true),z=TerrainChart.relativeZ(g,p,center,true);
        assert Math.abs(Math.hypot(x,z)-1)<.001 : name+" seam neighbor "+d;
      }
    }
    if(name.equals("level-27"))assert seenHoles==2471&&g.doubleSided;
    if(g.doubleSided){
      g.wait=false;g.length=Math.max(g.length,2);
      for(int from=0;from<2;from++){
        int to=1-from;
        g.body[1]=g.idx(hx,hz,from);g.head=g.idx(hx,hz,to);
        g.frac=.25f;assert TerrainChart.visibleFace(g)==from;
        g.frac=.5f;assert TerrainChart.visibleFace(g)==1;
        g.frac=.75f;assert TerrainChart.visibleFace(g)==to;
      }
    }
  }
  public static void main(String[] args)throws Exception{
    for(String name:new String[]{"level-16","level-17","level-20","level-27","level-35","level-36_boss6"})check(name);
    System.out.println("Terrain chart: six actual maps, one active footprint/cell and correct periodic hex centers.");
  }
}
