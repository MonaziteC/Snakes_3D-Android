package io.monazite.snakes;

/** Auditable ordinary-path submission, not a GL replacement. */
final class NativeSnakeSubmission {
  static final int[] BODY_PRIMITIVE_49={
    0,5,1,5,6,1,1,6,2,6,7,2,7,3,2,7,8,3,8,4,3,4,8,9,4,9,0,9,5,0
  };
  static int nativeTailLag(int count){
    // 3f260 starts at 2, 3f268 skips odd, 3f884 stops at count−1.
    return Math.max(0,(count-2)&~1);
  }
  static boolean joins(int[] previousVertex0,int[] nextVertex0) {
    // 3f6b0–3f740; Y not part of chart seam guard. On failure 3f858 still
    // advances the previous rim to the rejected next rim.
    return Math.abs((long)nextVertex0[0]-previousVertex0[0])<16384L
      &&Math.abs((long)nextVertex0[2]-previousVertex0[2])<16384L;
  }
  static boolean accepts(int mode,int[] a,int[] b,int[] c) {
    // Coordinates already screen-pixel integer via arithmetic >>12, per 964c–969c.
    // This is *after* depth/outcode handling. Fits int for 240×320 pixels.
    int cross=(b[0]-a[0])*(c[1]-a[1])-(b[1]-a[1])*(c[0]-a[0]);
    switch(mode){case 0:return true;case 1:return cross<0;case 2:return cross>=0;default:throw new IllegalArgumentException();}
  }
  static void selfCheck(){
    if(!java.util.Arrays.equals(SnakeMesh.BODY_F,BODY_PRIMITIVE_49))throw new AssertionError("P49 table mismatch");
    int[] a={5,6,0},b={10,6,0},c={5,16,0};
    if(!accepts(2,a,b,c)||accepts(1,a,b,c)||accepts(2,a,c,b)||!accepts(1,a,c,b)
       ||!accepts(2,a,a,b)||accepts(1,a,a,b))throw new AssertionError("original cross-mode sentinel");
    if(!joins(new int[]{0,0,0},new int[]{16383,32768,-16383})
       ||joins(new int[]{0,0,0},new int[]{16384,0,0})
       ||joins(new int[]{0,0,0},new int[]{0,0,-16384}))throw new AssertionError("seam guard");
    int[] counts={1,2,3,4,27,28,29,63,64},lags={0,0,0,2,24,26,26,60,62};
    for(int i=0;i<counts.length;i++)if(nativeTailLag(counts[i])!=lags[i])throw new AssertionError("terminal visible lag");
  }
}
