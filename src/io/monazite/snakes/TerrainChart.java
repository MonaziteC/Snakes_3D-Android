package io.monazite.snakes;

/** One cell chart for terrain and positioned objects. Offsets use cell indices
 * before applying hex parity, so an object can't choose the opposite copy of a
 * terrain cell when the half-period falls between two staggered rows. */
final class TerrainChart {
  static boolean paintsTerrainLayer(int layer,boolean originalGeometry) {
    // CLevel 35d28..35d88 selects one terrain plane. Opposite-side tagged
    // objects may still be submitted separately by the Scene object pass.
    return layer==0 || !originalGeometry;
  }
  static int visibleFace(int fromFace,int toFace,int fractionQ12){
    int from=fromFace==0?-4096:4096,to=toFace==0?-4096:4096;
    int y=from+OriginalCameraTarget.mul(to-from,fractionQ12);
    // 2bb6c..2bb84 reads the selected body's physical +128 and writes
    // CLevel+8 as 0 for y<0, 1 for y>=0.
    return y<0?0:1;
  }
  static int visibleFace(Game game) {
    int head=game.face(game.head);
    if(!game.doubleSided||game.wait||game.length<2)return head;
    int from=game.face(game.body[1]);
    int fraction=Math.max(0,Math.min(4096,Math.round(game.frac*4096)));
    return visibleFace(from,head,fraction);
  }
  static int indexDelta(int index,int origin,int extent,boolean periodic){
    int d=index-origin;
    if(periodic){
      int lo=-(extent/2),hi=(extent-1)/2;
      if(d<lo)d+=extent;
      if(d>hi)d-=extent;
    }
    return d;
  }
  static float relativeX(Game g,int p,int origin,boolean periodic){
    int row=g.gridZ(p),start=g.gridZ(origin);
    return indexDelta(g.gridX(p),g.gridX(origin),g.n,periodic)+g.gridRowOffset(row)-g.gridRowOffset(start);
  }
  static float relativeZ(Game g,int p,int origin,boolean periodic){
    return indexDelta(g.gridZ(p),g.gridZ(origin),g.n,periodic)*g.gridRowSpacing();
  }
  private TerrainChart(){}
}
