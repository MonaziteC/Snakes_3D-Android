package io.monazite.snakes;

/** Exact position of the <=3-life sprite draw in native state10, for the original game
 * canvas before Android fits it. This does not render tint, pixels or a countdown. */
final class OriginalDeathLifeLayout {
  private static final int[][] COL = {{}, {88}, {44,132}, {31,88,145}};
  static final int SPRITE_W = 56, SPRITE_H = 17, AX = 28, AY = 8;
  private static int tween(int from,int to,int tick) {
    return from + (((to-from)*tick)>>4);
  }
  /** Writes packed x/y centres to out in increasing life-slot order, spending the last slot.
   * Returns -1 for the native numeric/mixed layout (not implemented here). */
  static int centers(int phase,int tick,int after,int w,int h,int[] out) {
    if(tick<0||tick>15||after<0||out.length<6) throw new IllegalArgumentException();
    if(phase==4) {out[0]=w/2;out[1]=h/2;return 1;}
    if(phase!=2&&phase!=3) return 0;
    if(after>=3) return -1;
    int n=after+1, dx=w/2-88, bottom=h-36;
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
  private OriginalDeathLifeLayout() {}
}
