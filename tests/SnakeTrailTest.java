package io.monazite.snakes;

import java.io.*;
import java.util.Arrays;

/** Pure JVM regression for the geometry consumed by Scene.snake. */
class SnakeTrailTest {
  static Game board(int dirs,int mode)throws Exception {
    ByteArrayOutputStream bytes=new ByteArrayOutputStream();
    DataOutputStream d=new DataOutputStream(bytes);
    int n=32;
    for(int v:new int[]{n,16*n+12,dirs/2,120,1,100,dirs==4?8:130,1,1,1,1,1})d.writeShort(v);
    d.write(new byte[32]);d.write(new byte[n*n*2]);d.writeShort(0);
    d.write(new byte[n*n*2*3]);d.writeByte(mode);d.writeByte(1);d.close();
    Game g=new Game(new ByteArrayInputStream(bytes.toByteArray()),new ByteArrayInputStream(new byte[0]),"intro-trail-test",id->{});
    g.wait=false;g.launchingGrowth=false;g.units=16;g.goal=4;g.length=1;
    g.heading=0;g.angle=0;g.head=g.previousHead=g.idx(12,16,0);g.body[0]=g.head;
    g.trail.reset(g.head);
    return g;
  }
  static void step(Game g,int heading) {
    g.heading=heading;g.frac=0;g.move();
    assert !g.wait && !g.over;
  }
  static void near(float a,float b,String label) {
    assert abs(a-b)<.002f:label+": "+a+" vs "+b;
  }
  static float abs(float x){return Math.abs(x);}
  static float[] snapshot(Game g,float phase,float length) {
    g.frac=phase;g.trail.prepare(g);
    SnakeTrail.Pose p=new SnakeTrail.Pose();
    float[] out=new float[SnakeTrail.ringCount(length)*6];
    for(int i=0;i<out.length/6;i++){
      g.trail.pose(Math.min(length,(i+1)*SnakeTrail.RING_SPACING),p);
      int k=i*6;out[k]=p.x;out[k+1]=p.z;out[k+2]=p.y;out[k+3]=p.tilt;out[k+4]=p.dx;out[k+5]=p.dz;
      for(int j=k;j<k+6;j++)assert Float.isFinite(out[j]);
    }
    return out;
  }
  static void equal(float[] a,float[] b,String label) {
    assert a.length==b.length:label+" ring count";
    for(int i=0;i<a.length;i++)near(a[i],b[i],label+" component "+i);
  }
  public static void main(String[] args)throws Exception {
    for(int dirs:new int[]{4,6})for(int mode:new int[]{2,7,9}){
      Game g=board(dirs,mode);
      for(int i=0;i<6;i++)step(g,0);
      float length=3.75f;
      float[] reference=snapshot(g,0,length);
      assert reference.length==48;
      for(int i=0;i<=100;i++){
        float[] a=snapshot(g,i/100f,length);
        equal(a,reference,"straight lattice");
        for(int j=0;j<a.length/6;j++){
          near(a[j*6],-Math.min(length,(j+1)*.5f),"ring x");
          near(a[j*6+1],0,"ring z");
        }
      }
      // A turn must not shift any centerline sample or tangent at the cell boundary.
      float[] before=snapshot(g,1,length);
      step(g,1);
      equal(before,snapshot(g,0,length),"turn boundary");
      before=snapshot(g,1,length);
      step(g,1);
      equal(before,snapshot(g,0,length),"post-turn boundary");
      // Damage removes collision cells, not the history needed by the visible tail.
      float[] shortBefore=snapshot(g,.37f,.75f);
      g.invulnerable=0;g.shield=0;g.fill=false;g.hit(16);
      assert g.units==4 && g.length==1;
      equal(shortBefore,snapshot(g,.37f,.75f),"damage preserves prefix");
      before=snapshot(g,1,.75f);step(g,1);
      equal(before,snapshot(g,0,.75f),"short snake boundary");
      g.power=2;g.use();
      g.angle=0;
      float[] after=snapshot(g,.5f,.75f);
      near(after[0],-.5f,"teleport fresh history");near(after[1],0,"teleport z");
    }
    // Periodic seam: no board-wide edge and unchanged ring lattice.
    Game g=board(4,2);
    g.head=g.previousHead=g.idx(g.n-2,16,0);g.body[0]=g.head;g.trail.reset(g.head);
    step(g,0);step(g,0);
    float[] a=snapshot(g,.7f,3.75f);
    for(int j=0;j<a.length/6;j++)near(a[j*6],-Math.min(3.75f,(j+1)*.5f),"wrap x");
    System.out.println("Snake trail: fixed ring positions, grid/turn continuity, damage, reset and periodic seam OK");
  }
}
