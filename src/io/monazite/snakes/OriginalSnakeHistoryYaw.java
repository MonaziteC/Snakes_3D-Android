package io.monazite.snakes;

/** Research model for the ordinary saved angular producer only. The original
 * three 88-byte corner overrides are not implemented by a chord blend. */
final class OriginalSnakeHistoryYaw {
  private static final int[] S={-1024,0,1024,2048};
  private static final int[] H={-1024,-341,341,1024,1707,-1707};
  static final int UNKNOWN=Integer.MIN_VALUE;
  static int heading(Game g,int older,int newer){
    if(!g.onMap(older)||!g.onMap(newer)||g.face(older)!=g.face(newer)||g.gap(older)||g.gap(newer))return UNKNOWN;
    for(int d=0;d<g.dirs;d++)if(g.edgeProjectedNext(older,d,d)==newer)return d;
    return UNKNOWN;
  }
  static int orientation(int direction,int dirs,int face){
    int half=face==0?dirs/2:0;
    int raw=(dirs==6?H:S)[Math.floorMod(direction+half,dirs)];
    // Undo the Android world→raw facing adapter before Scene's tangent basis.
    return raw+1024+(face==0?2048:0);
  }
  // Native 42424..42570: only the three center records are replaced here.
  // Inputs are the five Q12 center triples after scratch construction 42218..423f4.
  // Recompute derivatives/flags in the native sequence separately, not via this helper.
  static int[][] cornerCenter(int[][] p){
    int[][] out=new int[3][3];
    for(int k=0;k<3;k++){
      int m=(p[1][k]+p[3][k])>>1;
      out[0][k]=(m+p[0][k])>>1;
      out[2][k]=(m+p[4][k])>>1;
      out[1][k]=(out[0][k]+m+m+out[2][k])>>2;
    }
    return out;
  }
  static int legYaw(Game g,int i,float phaseFromOlder){
    if(g.rawMode!=7||i<=0||i+1>=g.length)return UNKNOWN;
    int newer=g.body[i-1],older=g.body[i],before=g.body[i+1];
    if(g.face(newer)!=g.face(g.head))return UNKNOWN;
    int outbound=heading(g,older,newer),inbound=heading(g,before,older);
    if(inbound==UNKNOWN||outbound==UNKNOWN)return UNKNOWN;
    int a=orientation(inbound,g.dirs,g.face(older)),b=orientation(outbound,g.dirs,g.face(older));
    // 41db4 shortest signed delta, 42110..4212c Q12 quarter and
    // 42828..42834 accumulate; fractional render preview of one microstep.
    int per=OriginalView.angleDelta(a,b)>>2;
    int p=Math.max(0,Math.min(4096,Math.round(phaseFromOlder*4096)));
    return (a+((4*per*p)>>12))&4095;
  }
}