package io.monazite.snakes;

import static java.lang.Math.*;

/** Visual movement history, independent of the collision body and its current length.
 *  Resample the continuous centerline at fixed distances from the head, not at grid edges.
 *  Keeps the original mesh and nominal half-cell ring spacing used by the Android renderer.
 */
final class SnakeTrail {
  static final float RING_SPACING = .5f;
  private static final int CAP = 32; // maximum visible centerline is 15.5 cells
  private static final float EPS = .000001f;
  private final int[] cells = new int[CAP];
  private int newest, count;
  private final float[] xs = new float[CAP+1], zs = new float[CAP+1],
      ys = new float[CAP+1], tilts = new float[CAP+1], distances = new float[CAP+1];
  private int points;
  private float fallbackX, fallbackZ, headX, headZ;
  private final Pose ahead = new Pose(), behind = new Pose();

  static final class Pose {
    float x, z, y, tilt, dx, dz;
  }

  void reset(int head) {
    newest = 0; count = 1; cells[0] = head;
  }
  void seed(int older) {
    if (count == 1 && older != cells[newest]) {
      cells[(newest+CAP-1)%CAP] = older; count = 2;
    }
  }
  void record(int head) {
    if (count == 0) { reset(head); return; }
    if (cells[newest] == head) return;
    newest = (newest+1)%CAP; cells[newest] = head;
    count = min(CAP,count+1);
  }
  static int ringCount(float length) {
    return max(0,(int)ceil(length/RING_SPACING));
  }

  private void append(float x,float z,float y,float tilt) {
    int i=points-1;
    float horizontal=(float)hypot(x-xs[i],z-zs[i]);
    float span=max(horizontal,abs(y-ys[i]));
    if(span<=EPS)return;
    if(horizontal>EPS) {
      fallbackX=(x-xs[i])/horizontal; fallbackZ=(z-zs[i])/horizontal;
    }
    xs[points]=x;zs[points]=z;ys[points]=y;tilts[points]=tilt;
    distances[points]=distances[i]+span;points++;
  }

  void prepare(Game g) {
    points=1;
    xs[0]=zs[0]=ys[0]=tilts[0]=distances[0]=0;
    headX=(float)cos(g.angle);headZ=(float)sin(g.angle);
    fallbackX=-headX;fallbackZ=-headZ;
    if(count==0 || cells[newest]!=g.head)return;
    float x=-g.motionOffsetX(),z=-g.motionOffsetZ();
    int from=g.head, face=g.head/g.area;
    for(int i=1;i<count;i++) {
      int to=cells[(newest+CAP-i)%CAP];
      // A bounded chart seam is a discontinuity, not a board-wide mesh edge.
      if(g.rawMode!=2 && (abs(g.x(from)-g.x(to))>g.n/2f ||
          abs(g.z(from)-g.z(to))>g.n*.4f))break;
      x-=g.dx(from,to);z-=g.dz(from,to);
      append(x,z,BoardGeometry.surface(to/g.area,face),to/g.area==face?0:(float)PI);
      from=to;
    }
  }

  private void position(float s,Pose out) {
    int last=points-1;
    for(int i=1;i<points;i++) {
      if(s<=distances[i]) {
        float f=(s-distances[i-1])/(distances[i]-distances[i-1]);
        out.x=xs[i-1]+f*(xs[i]-xs[i-1]);
        out.z=zs[i-1]+f*(zs[i]-zs[i-1]);
        out.y=ys[i-1]+f*(ys[i]-ys[i-1]);
        out.tilt=tilts[i-1]+f*(tilts[i]-tilts[i-1]);
        return;
      }
    }
    float remaining=s-distances[last];
    out.x=xs[last]+remaining*fallbackX;out.z=zs[last]+remaining*fallbackZ;
    out.y=ys[last];out.tilt=tilts[last];
  }

  void pose(float s,Pose out) {
    s=max(0,s);
    position(s,out);
    // A centered tangent varies continuously while a corner passes a ring.
    // Near the head use a one-sided sample; degenerate/vertical paths use heading.
    position(max(0,s-.125f),ahead);position(s+.125f,behind);
    float dx=ahead.x-behind.x,dz=ahead.z-behind.z;
    float norm=(float)hypot(dx,dz);
    if(norm<=EPS) { dx=headX;dz=headZ;norm=1; }
    out.dx=dx/norm;out.dz=dz/norm;
  }
}
