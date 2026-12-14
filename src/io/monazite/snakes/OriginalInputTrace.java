package io.monazite.snakes;

/** Debug-only bounded timing records, no logcat writes on the render/input path.
 * Worlds and Touch events use nanoTime; platform event age is a delta in uptime ms. */
final class OriginalInputTrace {
  static final int ANDROID_DOWN=1,HUD_BEFORE_LOCK=2,HUD_LOCK_ENTER=3,RESOLVE=4,QUEUED=5,
      WORLD_DISPATCH=6,WORLD_LOCK_ENTER=7,WORLD_APPLIED=8,WORLD_FORCED=9,WORLD_END=10,
      GL_LOCK_ENTER=11,GL_SUBMIT_START=12,GL_SUBMIT_END=13,GL_LOCK_LEAVE=14,
      DOWN_GUARD=15,CANCEL=16,WORLD_DROPPED=17,ANDROID_RETURN=18,SIDE_INSETS=19;
  static final int COUNT=4096;
  private final long[] nanos=new long[COUNT], note=new long[COUNT];
  private final int[] type=new int[COUNT],owner=new int[COUNT],a=new int[COUNT],b=new int[COUNT];
  private int written;
  synchronized void mark(int tag,int via,int x,int y,long extra){
    int i=(written++)&(COUNT-1);
    nanos[i]=System.nanoTime();type[i]=tag;owner[i]=via;a[i]=x;b[i]=y;note[i]=extra;
  }
  synchronized String snapshot(){
    int first=Math.max(0,written-COUNT),end=written;
    StringBuilder out=new StringBuilder((end-first)*50);
    for(int p=first;p<end;p++){
      int i=p&(COUNT-1);
      out.append(nanos[i]).append(',').append(type[i]).append(',').append(owner[i]).append(',')
          .append(a[i]).append(',').append(b[i]).append(',').append(note[i]).append('\n');
    }
    return out.toString();
  }
}