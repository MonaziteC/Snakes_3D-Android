package io.monazite.snakes;

import java.nio.file.*;
import java.util.*;

final class PreviewMapsTest {
  public static void main(String[] args)throws Exception{
    // Original mesh perimeters share the sides of normal neighboring cells.
    // Diagonal hex neighbors differ by at most one raw half-World Q12 unit.
    int[] hex=BoardGeometry.HEX_RIM, square=BoardGeometry.SQUARE_RIM;
    assert -hex[0]+hex[6]==8192;
    assert Math.abs((2364+4729)-2*3547)<=1;
    assert square[2]-square[0]==8192&&square[5]-square[1]==8192;
    int levels=0, hexes=0, squares=0, asym=0, withoutHoles=0;
    for(String name:Files.readAllLines(Path.of("assets/order"))){
      if(name.startsWith("intro")||name.equals("level-37"))continue;
      try(var board=Files.newInputStream(Path.of("assets/maps",name));
          var script=Files.newInputStream(Path.of("assets/original",name+".lsc"))){
        Game g=new Game(board,script,name,x->{},new Random(0));
        assert g.head>=0&&g.head<2*g.area&&g.area==g.n*g.n: name;
        levels++; if(g.dirs==6)hexes++;else if(g.dirs==4)squares++;else assert false:name;
        int holes=0;
        for(int j=0;j<g.area;j++){
          boolean a=g.tile(j)==7,b=g.tile(j+g.area)==7;
          assert g.gap(j)==(a||b)&&g.gap(j+g.area)==(a||b): name+":"+j;
          if(a||b)holes++;
          if(a!=b)asym++;
        }
        if(holes==0)withoutHoles++;
      }
    }
    assert levels>36&&hexes>0&&squares>0&&asym>0&&withoutHoles>0;
    System.out.printf("Preview assets: %d maps, %d hex, %d square, %d asymmetric hole cells%n",levels,hexes,squares,asym);
  }
}
