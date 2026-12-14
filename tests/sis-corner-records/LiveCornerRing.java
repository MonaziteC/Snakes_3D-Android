package io.monazite.snakes;

import java.util.ArrayList;

/** Research bridge for ordinary interior same-face records only. */
final class LiveCornerRing implements Game.RingAudit {
  final Game g;
  private final ArrayList<NativeCornerRecords.Ring> history=new ArrayList<>();
  private NativeCornerRecords corner;
  private int[] point, euler, delta, da;
  private int k;
  int commits,quarters,turns;
  LiveCornerRing(Game g){this.g=g;}
  public void reset(){history.clear();corner=null;point=null;k=0;}
  static int[] xyz(Game g,int p){
    int x=g.gridX(p),z=g.gridZ(p);
    return new int[]{(x<<12)+(g.dirs==6?((z&1)<<11):0),RuntimeCamera.restingY(g.face(p)),z*(g.dirs==6?3547:4096)};
  }
  static int yaw(Game g,int heading,int face){
    int[] h = g.dirs==6?new int[]{-1024,-341,341,1024,1707,-1707}:new int[]{-1024,0,1024,2048};
    return h[Math.floorMod(heading+(face==0?h.length/2:0),h.length)];
  }
  static int[] add(int[] a,int[] b){return new int[]{a[0]+b[0],a[1]+b[1],a[2]+b[2]};}
  static NativeCornerRecords.Ring r(int[] p,int[] a,int[] s,int[] d){
    return new NativeCornerRecords.Ring(p,a,s,d,0);
  }
  public void commit(int from,int to,int oldHeading,int heading){
    commits++;
    if(!g.onMap(from)||!g.onMap(to)||g.face(from)!=g.face(to)||g.gap(from)||g.gap(to)
        ||Math.abs(g.gridX(from)-g.gridX(to))>1||Math.abs(g.gridZ(from)-g.gridZ(to))>1||g.flip>0){reset();return;}
    int[] a=xyz(g,from),b=xyz(g,to);
    int pitch=RuntimeCamera.restingPitch(g.face(from)),old=yaw(g,oldHeading,g.face(from)),newYaw=yaw(g,heading,g.face(from));
    int d=newYaw-old;
    while(d>2048)d-=4096;
    while(d< -2048)d+=4096;
    point=a;euler=new int[]{pitch,old,0};
    delta=new int[]{(b[0]-a[0])>>2,0,(b[2]-a[2])>>2};da=new int[]{0,d>>2,0};
    // 42ba4/42bc4 re-seat newest position/angle from exact target, then 421cc/421f0 replace deltas.
    var committed=r(a,euler,delta,da).flags(0x8800);
    if(history.isEmpty())history.add(committed);else history.set(history.size()-1,committed);
    k=0;corner=null;
    if(oldHeading!=heading&&history.size()>=3){
      int h=history.size()-1;
      corner=NativeCornerRecords.build(history.get(h-2),history.get(h-1),r(point,euler,delta,da),delta,da,g.n,g.n);
      turns++;
    }
  }
  public void quarter(int j){
    quarters++;
    if(point==null)return;
    int h=history.size()-1;
    if(corner!=null&&k<4&&h>=2){
      var out=corner.onQuarter(k++,history.get(h).flags,history.get(h-1).flags,history.get(h-2).flags);
      for(int i=0;i<3;i++)history.set(h-i,out[i]);
    }
    point=add(point,delta);euler=add(euler,da);
    history.add(r(point,euler,delta,da).flags(0x8000));
    if(history.size()>64)history.remove(0);
  }
  NativeCornerRecords.Ring atLag(int lag,int phase){
    int end=history.size()-1;
    if(lag<0||lag>end||phase<0||phase>=4096)throw new IllegalArgumentException();
    var p=history.get(end-lag);
    if(corner!=null&&k<4&&lag<=2&&end>=2){
      var pair=corner.within(k,phase,history.get(end),history.get(end-1));
      if(lag<=1)return pair[lag];
      if(k==0){ // 43e70..43eb4 writes lag2 +48 from the live lag1/lag2 positions.
        var pos=pair[1].position;
        p=r(p.position,p.angle,new int[]{NativeCornerRecords.wrapDiff(pos[0],p.position[0],g.n),
            pos[1]-p.position[1],NativeCornerRecords.wrapDiff(pos[2],p.position[2],g.n)},p.angleStep).flags(p.flags);
      }
    }
    return r(new int[]{p.position[0]+OriginalCameraTarget.mul(p.step[0],phase),p.position[1]+OriginalCameraTarget.mul(p.step[1],phase),p.position[2]+OriginalCameraTarget.mul(p.step[2],phase)},
        new int[]{p.angle[0]+OriginalCameraTarget.mul(p.angleStep[0],phase),p.angle[1]+OriginalCameraTarget.mul(p.angleStep[1],phase),p.angle[2]+OriginalCameraTarget.mul(p.angleStep[2],phase)},p.step,p.angleStep);
  }
  NativeCornerRecords.Ring physicalHead(int phase){
    if(point==null)return null;
    return r(new int[]{point[0]+OriginalCameraTarget.mul(delta[0],phase),point[1]+OriginalCameraTarget.mul(delta[1],phase),point[2]+OriginalCameraTarget.mul(delta[2],phase)},
        new int[]{euler[0]+OriginalCameraTarget.mul(da[0],phase),euler[1]+OriginalCameraTarget.mul(da[1],phase),euler[2]+OriginalCameraTarget.mul(da[2],phase)},delta,da);
  }
  int count(){return history.size();}
}
