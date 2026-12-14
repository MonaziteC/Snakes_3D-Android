package io.monazite.snakes;

import java.util.HashMap;
import java.util.Map;

/** Reference subset of SIS 16280 and 17024, not Android's renderer.
 * Proven scope: nondegenerate intersections, ordinary pixel coordinates,
 * equal endpoint RGB444 (not native fogged/differently colored endpoints).
 */
final class OriginalHeadLineRasterTest {
  record P(int x,int y,int z) {
    int axis(int axis){return axis==0?x:axis==1?y:z;}
  }
  record Box(int loX,int hiX,int loY,int hiY,int loZ,int hiZ) {
    int flags(P p){
      return (p.x<loX?2:p.x>hiX?1:0)|(p.y<loY?8:p.y>hiY?4:0)|(p.z<loZ?16:p.z>hiZ?32:0);
    }
  }
  record L(P a,P b){}
  static P intersect(P a,P b,int axis,int edge) {
    int d=b.axis(axis)-a.axis(axis);
    if(d==0)throw new IllegalArgumentException("native degenerate branch not modeled");
    int f=(int)(((long)(edge-a.axis(axis))*((1<<30)/d))>>18);
    return new P(axis==0?edge:mix(a.x,b.x,f),axis==1?edge:mix(a.y,b.y,f),axis==2?edge:mix(a.z,b.z,f));
  }
  static int mix(int a,int b,int f){return a+(int)(((long)(b-a)*f)>>12);}
  static L clip(L l,Box box) {
    P a=l.a,b=l.b;
    for(int i=0;i<8;i++){
      int ca=box.flags(a),cb=box.flags(b);
      if((ca|cb)==0)return new L(a,b);
      if((ca&cb)!=0)return null;
      int f=ca!=0?ca:cb;
      int axis,edge;
      if((f&4)!=0){axis=1;edge=box.hiY;}
      else if((f&8)!=0){axis=1;edge=box.loY;}
      else if((f&1)!=0){axis=0;edge=box.hiX;}
      else if((f&2)!=0){axis=0;edge=box.loX;}
      else throw new IllegalArgumentException("depth clip/repeated-plane path not covered");
      // The operand origin remains endpoint A even when replacing B (162f0..1635c).
      P p=intersect(a,b,axis,edge);
      if(ca!=0)a=p;else b=p;
    }
    throw new IllegalArgumentException("nonconvergent/native repeat branch not covered");
  }
  static int snap(int x){return (x>>12)+((x>>>11)&1);}
  static int blended444(int below,int color,int i) {
    int out=0;
    for(int sh=0;sh<12;sh+=4){
      int a=(below>>sh)&15,c=(color>>sh)&15;
      int lut=(c*(16-i))>>4; // 17154..17260 Q12 stepped LUT
      out|=((a*i+(lut<<4))>>4)<<sh;
    }
    return out;
  }
  record XY(int x,int y){}
  static void over(Map<XY,Integer> p,int x,int y,int c,int i) {
    XY xy=new XY(x,y);p.put(xy,blended444(p.getOrDefault(xy,0),c,i));
  }
  static void paint(Map<XY,Integer> p,L l,int c) {
    P a=l.a,b=l.b;
    if(a.y>b.y){P t=a;a=b;b=t;} // compare raw Q12 before integer snap
    int x=snap(a.x),y=snap(a.y),x1=snap(b.x),y1=snap(b.y);
    int dy=y1-y,dx=Math.abs(x1-x),sx=x1<x?-1:1;
    p.put(new XY(x,y),c);p.put(new XY(x1,y1),c); // direct opaque endpoints
    int major=Math.max(dx,dy),minor=Math.min(dx,dy);
    if(minor==0||major==minor){
      for(int j=1;j<major;j++)p.put(new XY(x+(dx==0?0:sx*j),y+(dy==0?0:j)),c);
      return;
    }
    if(major>320)throw new IllegalArgumentException("not a native-sized raster");
    int step=Integer.divideUnsigned(minor<<24,major)<<8,acc=0;
    for(int j=1;j<major;j++){
      int previous=acc;acc+=step;
      boolean wrapped=Integer.compareUnsigned(acc,previous)<=0;
      if(dy>dx){if(wrapped)x+=sx;y++;}
      else {if(wrapped)y++;x+=sx;}
      int i=acc>>>28;
      over(p,x,y,c,i);over(p,dy>dx?x+sx:x,dy>dx?y:y+1,c,i^15);
    }
  }
  static void check(boolean e){if(!e)throw new AssertionError();}
  static int q(int n){return n<<12;}
  static void eq(int got,int expected){if(got!=expected)throw new AssertionError(Integer.toHexString(got)+" != "+Integer.toHexString(expected));}
  public static void main(String[] args){
    OriginalProjection.Bounds b=new OriginalProjection.Bounds();
    b.minX=0;b.maxX=q(239);b.minY=0;b.maxY=q(319);b.minW=1;b.maxW=65536;
    int[] view=OriginalView.identity(),proj=OriginalView.identity();
    view[14]=4096;view[15]=8192;proj[0]=proj[5]=32<<12;proj[3]=120<<12;proj[7]=160<<12;
    P[] a=new P[2];int at=0;
    for(int id:new int[]{2,7}){
      int[] v=new int[3];int i=id*3;OriginalSnakeMaterial.flatHeadVertexQ12(SnakeMesh.HEAD[i],SnakeMesh.HEAD[i+1],SnakeMesh.HEAD[i+2],0,0,v);
      OriginalProjection.Vertex p=OriginalProjection.project(new int[]{v[0],v[1],v[2],4096},OriginalView.identity(),view,proj,b,true,true,0);
      a[at++]=new P(p.v[0],p.v[1],p.v[3]);
    }
    L real=new L(a[0],a[1]);
    Box viewport=new Box(q(127),q(128),0,q(319),1,65536);
    L clipped=clip(real,viewport);
    // Both endpoints move, one per horizontal side. Depth is interpolated but old queued key is not re-sorted.
    check(clipped!=null&&clipped.a.x==q(127)&&clipped.b.x==q(128));
    check(clipped.a.equals(new P(q(127),645791,9153))&&clipped.b.equals(new P(q(128),644415,10114)));
    check(clip(real,new Box(q(130),q(131),0,q(319),1,65536))==null);
    eq(snap(-2049),-1);eq(snap(-2048),0);eq(snap(2048),1);
    Map<XY,Integer> px=new HashMap<>();
    // Overlap a single green terrain pixel with real 2→7's shallow AA line.
    XY overlap=new XY(128,157),neighbor=new XY(128,158);
    px.put(overlap,0x0f0);px.put(neighbor,0x0f0);
    paint(px,real,0xfff);
    eq(px.get(overlap),0xaea);eq(px.get(neighbor),0x5e5);
    px.clear();paint(px,real,0xfff);px.put(overlap,0x0f0);eq(px.get(overlap),0x0f0);
    eq(px.get(new XY(129,157)),0xfff);eq(px.get(new XY(126,158)),0xfff);
    px.clear();paint(px,new L(new P(q(2),q(1),1),new P(q(3),q(4),1)),0xfff);
    eq(px.get(new XY(2,2)),0xaaa);eq(px.get(new XY(3,2)),0x555);
    px.clear();paint(px,new L(new P(q(3),q(1),1),new P(q(0),q(4),1)),0x888);
    check(px.size()==4);eq(px.get(new XY(2,2)),0x888);eq(px.get(new XY(1,3)),0x888);
    System.out.println("SIS dry head clip/pixel fixture: real edge, dual clip, signed rounding, RGB444 painter counterexample.");
  }
}