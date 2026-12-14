package io.monazite.snakes;
final class OriginalFloorSurface {
  static final int REGULAR_PANEL_Q12=2662, TRANSIENT_PANEL_Q12=2867;
  static final class Mesh {
    final int[] xz,uniqueXZ,vertexId;
    final int brightFrom;
    Mesh(boolean hex) {
      int[] rim=BoardGeometry.terrainRim(hex),in=new int[rim.length];
      for(int i=0;i<rim.length;i++)in[i]=OriginalCameraTarget.mul(rim[i],REGULAR_PANEL_Q12);
      // Native draws two coplanar polygons and biases the dark full footprint.
      // Their opaque nonoverlapping ring/cap tessellation avoids GLES depth fights.
      int n=rim.length/2;
      brightFrom=n*12;
      xz=new int[brightFrom+(n-2)*6];
      int p=0;
      for(int i=0;i<rim.length;i+=2){
        int j=(i+2)%rim.length;
        p=put(p,rim,i,rim,j,in,j);
        p=put(p,rim,i,in,j,in,i);
      }
      for(int i=2;i+2<rim.length;i+=2)p=put(p,in,0,in,i,in,i+2);
      uniqueXZ=new int[2*rim.length];
      System.arraycopy(rim,0,uniqueXZ,0,rim.length);
      System.arraycopy(in,0,uniqueXZ,rim.length,in.length);
      vertexId=new int[xz.length/2];
      for(int i=0;i<xz.length;i+=2) {
        int j=0;
        while(j<uniqueXZ.length&&(uniqueXZ[j]!=xz[i]||uniqueXZ[j+1]!=xz[i+1]))j+=2;
        if(j==uniqueXZ.length)throw new AssertionError("terrain mesh index");
        vertexId[i/2]=j/2;
      }
    }
    private int put(int p,int[] a,int ia,int[] b,int ib,int[] c,int ic){
      xz[p++]=a[ia];xz[p++]=a[ia+1];xz[p++]=b[ib];xz[p++]=b[ib+1];
      xz[p++]=c[ic];xz[p++]=c[ic+1];return p;
    }
  }
  private static final Mesh SQUARE=new Mesh(false),HEX=new Mesh(true);
  static Mesh ordinary(boolean hex){return hex?HEX:SQUARE;}
  static boolean paintsTerrain(Game game,int cell){return !game.gap(cell);}
  static boolean ordinaryTile(int type){
    // Walls, speed panels, and route types are separate native dispatches.
    return type<0 || type>=7;
  }
  static int darkRgb(int rgb) {
    int r=((rgb>>>20)&15)>>1,g=((rgb>>>12)&15)>>1,b=((rgb>>>4)&15)>>1;
    return ((r*17)<<16)|((g*17)<<8)|(b*17);
  }
  private OriginalFloorSurface(){}
}
