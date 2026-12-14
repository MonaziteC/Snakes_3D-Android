package io.monazite.snakes;

/** Positions of the native life sprite and number draw in native state10, for the original game
 * canvas before Android fits it. This does not render tint, pixels or a countdown. */
final class OriginalDeathLifeLayout {
  private static final int[][] COL = {{}, {88}, {44,132}, {31,88,145}};
  static final int SPRITE_W = 56, SPRITE_H = 17, AX = 28, AY = 8;
  private static int tween(int from,int to,int tick) {
    return from + (((to-from)*tick)>>4);
  }
  /** Writes packed x/y centres, survivors first and spent sprite last. */
  static int centers(int phase,int tick,int after,int w,int h,int[] out) {
    if(tick<0||tick>15||after<0||out.length<8) throw new IllegalArgumentException();
    if(phase==4) {out[0]=w/2;out[1]=h/2;return 1;}
    if(phase!=2&&phase!=3) return 0;
    int n=after+1, dx=w/2-88, bottom=h-36;
    if(after>=3) {
      int icon=dx+71;
      if(phase==2) {out[0]=icon;out[1]=bottom;return 1;}
      int survivors=after==3?3:1;
      for(int i=0;i<survivors;i++) {
        out[i*2]=after==3?tween(icon,COL[3][i]+dx,tick):icon;
        out[i*2+1]=bottom;
      }
      out[survivors*2]=tween(icon,w/2,tick);
      out[survivors*2+1]=tween(bottom,h/2,tick);
      return survivors+1;
    }
    for(int i=0;i<n;i++) {
      int x=COL[n][i]+dx;
      if(phase==3) {
        int target=i==n-1?w/2:COL[n-1][i]+dx;
        out[2*i]=tween(x,target,tick);
        out[2*i+1]=i==n-1?tween(bottom,h/2,tick):bottom;
      } else {
        out[2*i]=x;out[2*i+1]=bottom;
      }
    }
    return n;
  }
  /** x and decimal count are native text/number commands, not a countdown.
   * out: x anchor, y anchor, count X, count Y, literal count, text RGB444. */
  static boolean label(int phase,int tick,int after,int w,int h,int[] out) {
    if(after<3||(phase!=2&&phase!=3)) return false;
    int dx=w/2-88;
    out[0]=dx+102;out[1]=h-41;out[2]=dx+114;out[3]=h-46;
    out[4]=after+1;
    int grey=phase==2?tick:after==3?15-tick:15;
    out[5]=grey*0x111;
    return true;
  }
  private OriginalDeathLifeLayout() {}
}
