package io.monazite.snakes;

/** Pure source-derived subset of the S60 corner path; not wired to Android. */
final class NativeCornerRecords {
  // Coordinates/angles +16/+32; increments +48/+64; visual flags +80.
  static final class Ring {
    final int[] position, angle, step, angleStep;
    final int flags;
    Ring(int[] p,int[] a,int[] s,int[] d,int f) {
      position=p.clone();angle=a.clone();step=s.clone();angleStep=d.clone();flags=f;
    }
    Ring flags(int f){return new Ring(position,angle,step,angleStep,f);}
  }
  private final Ring[] a,b;
  private final int width,depth;
  private NativeCornerRecords(Ring[] a,Ring[] b,int width,int depth) {
    this.a=a;this.b=b;this.width=width;this.depth=depth;
  }
  private static int[] add(int[] a,int[] b){return new int[]{a[0]+b[0],a[1]+b[1],a[2]+b[2]};}
  private static int[] sumShift(int[] a,int[] b,int k){
    return new int[]{(a[0]+b[0])>>k,(a[1]+b[1])>>k,(a[2]+b[2])>>k};
  }
  static int wrapDiff(int a,int b,int n) {
    int d=a-b,half=(n>>1)<<12;
    if(d>half)d-=n<<12;else if(d< -half)d+=n<<12;
    return d;
  }
  private static int angular(int next,int old){
    int d=next-old;
    while(d>2048)d-=4096;
    while(d< -2048)d+=4096;
    return d;
  }
  private static int[] angleDiff(int[] next,int[] old){
    return new int[]{-Math.abs(angular(next[0],old[0])),
        angular(next[1],old[1]),angular(next[2],old[2])};
  }
  private static int[] diff(int[] next,int[] old,int w,int d){
    return new int[]{wrapDiff(next[0],old[0],w),next[1]-old[1],wrapDiff(next[2],old[2],d)};
  }
  private static int[] phase(int[] b,int[] delta,int q){
    return new int[]{b[0]+(int)(((long)delta[0]*q)>>12),b[1]+(int)(((long)delta[1]*q)>>12),b[2]+(int)(((long)delta[2]*q)>>12)};
  }

  /** Ordinary stable same-face subset. Starts from SIS-equivalent record fields, not guessed visual positions. */
  static NativeCornerRecords build(Ring past2,Ring past1,Ring live,int[] quarter,int[] quarterAngle,int width,int depth) {
    if(past2.angle[0]!=past1.angle[0]||past1.angle[0]!=live.angle[0]||quarterAngle[0]!=0
        ||past2.position[1]!=past1.position[1]||past1.position[1]!=live.position[1]||quarter[1]!=0)
      throw new IllegalArgumentException("crossing / pitch not in ordinary same-face reference");
    Ring[] a=new Ring[7],b=new Ring[7];
    int[][] p=new int[7][], e=new int[7][];
    int[] f = {past2.flags,past1.flags,live.flags|2048,live.flags,live.flags,live.flags,live.flags};
    p[0]=past2.position.clone();
    p[1]=add(p[0],past2.step);                    // 422c8
    p[2]=add(p[1],past1.step);                    // 42320 old saved increment
    e[0]=past2.angle.clone();e[1]=past1.angle.clone();e[2]=live.angle.clone();
    for(int j=3;j<7;j++){p[j]=add(p[j-1],quarter);e[j]=add(e[j-1],quarterAngle);}
    int[][] ap=p.clone();
    int[] mid=sumShift(p[1],p[3],1);                // 42430–42468
    ap[1]=sumShift(mid,p[0],1);ap[3]=sumShift(mid,p[4],1);
    ap[2]=sumShift(add(ap[1],mid),add(mid,ap[3]),2);
    for(int j=0;j<6;j++){                         // 42574–425f0
      a[j]=new Ring(ap[j],e[j],diff(ap[j+1],ap[j],width,depth),angleDiff(e[j+1],e[j]),f[j]|4096);
      b[j]=new Ring(p[j],e[j],diff(ap[j],p[j],width,depth),angleDiff(e[j],e[j]),f[j]);
    }
    // Last record is only needed as input to the preceding delta. Its complete
    // native copy is outside this window API.
    return new NativeCornerRecords(a,b,width,depth);
  }
  /** 43c50..43eb4. k is body+360, q=body+3200; newest-first head, previous. */
  Ring[] within(int k,int q,Ring oldHead,Ring oldPrev){
    if(k<0||k>3||q<0||q>=4096)throw new IllegalArgumentException("turn phase");
    Ring head=new Ring(phase(b[k+2].position,b[k+2].step,q),phase(b[k+2].angle,b[k+2].angleStep,q),
        oldHead.step,oldHead.angleStep,oldHead.flags);
    Ring prev=k==0?new Ring(phase(b[1].position,b[1].step,q),phase(b[1].angle,b[1].angleStep,q),
        oldPrev.step,oldPrev.angleStep,oldPrev.flags):oldPrev;
    prev=new Ring(prev.position,prev.angle,diff(head.position,prev.position,width,depth),prev.angleStep,prev.flags);
    return new Ring[]{head,prev};
  }
  /** 428d0..429b8: k before increment. Old newest-first flags; rewrite head, prev, prev2. */
  Ring[] onQuarter(int k,int flagsHead,int flagsPrev,int flagsPrev2){
    if(k<0||k>3)throw new IllegalArgumentException("quarter index");
    return new Ring[]{a[k+2].flags(flagsHead),a[k+1].flags(flagsPrev),a[k].flags(flagsPrev2)};
  }
}
