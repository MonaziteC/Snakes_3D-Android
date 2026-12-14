package io.monazite.snakes;

/** The selection card can show the authored board when the entry side is an
 * otherwise empty launch surface. Never used for simulation or PLAY. */
final class SelectionMapFace {
  private SelectionMapFace(){}
  static int choose(Game g,int entryFace) {
    if(!g.doubleSided)return entryFace;
    // Check the per-face raw tiles, not Game.gap(), which unions both faces.
    // A lone raw-16/ti15 pickup is not an authored terrain feature.
    int marks=0;
    for(int p=entryFace*g.area;p<(entryFace+1)*g.area;p++) {
      int t=g.tile(p);
      if(t==-1)continue;
      if(t!=15||++marks>1)return entryFace;
    }
    boolean foundRoute=false;
    for(int[] route:g.routes) if(route.length>1) for(int p:route) {
      if(g.face(p)==entryFace)return entryFace;
      if(g.tile(p)>=0&&!g.gap(p))foundRoute=true;
    }
    if(!foundRoute)return entryFace;
    final int other=1-entryFace;
    for(int p=other*g.area;p<(other+1)*g.area;p++){
      int t=g.tile(p);
      if(t>=0&&t!=15&&t!=7)return other;
    }
    return entryFace;
  }
}
