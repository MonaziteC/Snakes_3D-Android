package io.monazite.snakes;

import java.io.*;
import java.nio.file.*;

final class OriginalSpeedTileTest {
  private static void yes(boolean b){if(!b)throw new AssertionError();}
  private static void board(String level,int expectedDirs,int[] accelerate,int[] decelerate)throws Exception {
    Path p=Paths.get(System.getProperty("snakes.assets","assets"),"maps",level);
    try(DataInputStream in=new DataInputStream(Files.newInputStream(p))){
      int n=in.readUnsignedShort();in.readUnsignedShort();
      int dirs=2*in.readUnsignedShort();
      yes(dirs==expectedDirs);
      in.skipBytes(50);byte[] cells=new byte[2*n*n];in.readFully(cells);
      yes(cells[(accelerate[1]*n+accelerate[2])*n+accelerate[0]]==3);
      yes(cells[(decelerate[1]*n+decelerate[2])*n+decelerate[0]]==4);
      int[] rim=BoardGeometry.terrainRim(dirs==6);
      yes(rim.length/2==dirs);
      int s=OriginalSpeedTile.scale(OriginalSpeedTile.pulse(4));
      float max=0;
      for(int i=0;i<rim.length;i+=2)max=Math.max(max,Math.abs(OriginalSpeedTile.local(rim[i],s)));
      yes(max==.25f);
    }
  }
  public static void main(String[] args)throws Exception {
    board("level-20",6,new int[]{25,0,2},new int[]{25,0,1});
    board("level-13",4,new int[]{0,1,1},new int[]{12,1,1});
    int[] expected={4096,3584,3072,2560,2048,2560,3072,3584,4096};
    for(int i=0;i<expected.length;i++)yes(OriginalSpeedTile.pulse(i)==expected[i]);
    yes(OriginalSpeedTile.scale(expected[0])==3072);
    yes(OriginalSpeedTile.color(2,4096)==0x00ff00&&OriginalSpeedTile.color(3,4096)==0xff0000);
    yes(OriginalSpeedTile.color(2,2048)==0x007700&&OriginalSpeedTile.color(3,2048)==0x770000);
    System.out.println("SIS_SPEED_MATERIAL_L20_HEX_L13_SQUARE_PASS");
  }
}
