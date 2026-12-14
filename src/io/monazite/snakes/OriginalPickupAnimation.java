package io.monazite.snakes;

/** Local CPickup transform and counters in native update units, not wall-clock
 * animation. The original dispatch owner for CPickup+53 is not recovered. */
final class OriginalPickupAnimation {
  private OriginalPickupAnimation() {}
  static final int ONE = 4096;
  static final int NATIVE_FRAGMENTS = 24;
  private static final int[][] PIVOT = new int[NATIVE_FRAGMENTS][3];

  static {
    for(int tri=0;tri<NATIVE_FRAGMENTS;tri++) {
      for(int axis=0;axis<3;axis++) {
        int sum=0;
        for(int k=0;k<3;k++)sum+=PickupMesh.VERTICES[3*PickupMesh.FACES[3*tri+k]+axis];
        // 46b48..46c88: signed multiply of the negated sum and arithmetic shift.
        PIVOT[tri][axis]=(int)((-0x15555L*sum)>>18);
      }
    }
  }

  static int spawnScale(int completedUpdates) {
    // CPickup+716 starts true at scale 0. 47574..47598 advances 512 and caps.
    if(completedUpdates<0)throw new IllegalArgumentException("negative pickup age");
    return Math.min(completedUpdates,8)*512;
  }

  static int pivotComponent(int tri,int axis) {return PIVOT[tri][axis];}

  static final class Fragment {
    private int count, angle, scale;
    private boolean hidden;

    Fragment(int initialScale) {
      if(initialScale<0||initialScale>ONE)throw new IllegalArgumentException("pickup scale");
      scale=initialScale;
    }

    int count() {return count;}
    int angle() {return angle;}
    int scale() {return scale;}
    boolean visible() {return !hidden;}

    void advance() {
      if(hidden)return;
      // 476f0..47758: even the terminal update rotates/moves before hiding.
      angle=(angle+128)&4095;
      if(count==16){hidden=true;return;}
      if(++count>8)scale-=512;
    }

    int[] localVertex(int tri,int corner) {
      if(hidden)throw new IllegalStateException("fragment hidden");
      int[] n=PIVOT[tri];
      int[] m=OriginalView.translation(n[0],n[1],n[2]);
      int[] uniform=OriginalView.identity();
      uniform[0]=uniform[5]=uniform[10]=scale;
      m=OriginalView.compose(m,uniform);
      m=OriginalView.compose(m,OriginalView.rz(angle));
      // 46c8c..46cf4 seed position and velocity with -N.
      m=OriginalView.compose(m,OriginalView.translation(-(count+1)*n[0],-(count+1)*n[1],-(count+1)*n[2]));
      int v=3*PickupMesh.FACES[3*tri+corner];
      int x=PickupMesh.VERTICES[v],y=PickupMesh.VERTICES[v+1],z=PickupMesh.VERTICES[v+2];
      int[] out=new int[3];
      for(int row=0;row<3;row++){
        int o=4*row;
        out[row]=(int)(((long)m[o]*x+(long)m[o+1]*y+(long)m[o+2]*z+((long)m[o+3]<<12))>>12);
      }
      return out;
    }
  }
}
