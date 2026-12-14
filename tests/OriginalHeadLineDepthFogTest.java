package io.monazite.snakes;

import java.util.HashMap;
import java.util.Map;

/** Reference subset of SIS 16280 and 17024, not Android's renderer.
 * Proven scope: nondegenerate intersections and ordinary pixel coordinates.
 */
final class OriginalHeadLineDepthFogTest {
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
    int seen=0;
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
      else if((f&16)!=0){axis=2;edge=box.loZ;}
      else {axis=2;edge=box.hiZ;}
      int bit=axis==0?(edge==box.loX?2:1):axis==1?(edge==box.loY?8:4):(edge==box.loZ?16:32);
      if((bit&seen&56)!=0)throw new IllegalArgumentException("native repeated-plane register reuse not modeled");
      seen|=bit;
      // The operand origin remains endpoint A even when replacing B (162f0..1635c).
      P p=intersect(a,b,axis,edge);
      if(ca!=0)a=p;else b=p;
    }
    throw new IllegalArgumentException("nonconvergent/native repeat branch not covered");
  }
  static int snap(int x){return (x>>12)+((x>>>11)&1);}
  static int blended444(int below,int originalFirst,int sortedFirst,int i) {
    int out=0;
    for(int sh=0;sh<12;sh+=4){
      int a=(below>>sh)&15,c=(originalFirst>>sh)&15,d=(sortedFirst>>sh)&15;
      int lut=(((c<<4)-d*i)>>4)&15; // 17154..17260 Q12 stepped LUT
      out|=((a*i+(lut<<4))>>4)<<sh;
    }
    return out;
  }
  record XY(int x,int y){}
  static void over(Map<XY,Integer> p,int x,int y,int c,int sorted,int i) {
    XY xy=new XY(x,y);p.put(xy,blended444(p.getOrDefault(xy,0),c,sorted,i));
  }
  static void paint(Map<XY,Integer> p,L l,int c){paint(p,l,c,c);}
  static void paint(Map<XY,Integer> p,L l,int c,int other) {
    P a=l.a,b=l.b;int sorted=a.y>b.y?other:c;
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
      over(p,x,y,c,sorted,i);over(p,dy>dx?x+sx:x,dy>dx?y:y+1,c,sorted,i^15);
    }
  }
  /** 6920 SMULL>>12, then >>6; 6eb6c clips >>8 factor before LUT. */
  static int fog(int rgb,int w,int minW,int range,int reciprocal) {
    int f=(int)(((long)(range-(w-minW))*reciprocal)>>26);
    return OriginalFrameBuffer.multiply444(rgb,Math.max(0,Math.min(15,f)));
  }
  static byte[] read(java.nio.file.Path root,String p)throws java.io.IOException{
    return java.nio.file.Files.readAllBytes(root.resolve(p));
  }
  static void level03(java.nio.file.Path assets)throws Exception {
    String n="level-03";
    Game g=new Game(new java.io.ByteArrayInputStream(read(assets,"maps/"+n)),
        new java.io.ByteArrayInputStream(read(assets,"original/"+n+".lsc")),n,ignored->{},new java.util.Random(8));
    g.levelCamera=OriginalCamera.levelCameraByte(read(assets,"original/"+n+".dat"));
    RuntimeCamera rc=new RuntimeCamera(g,g.levelCamera,0);
    for(int k=0;k<134;k++)rc.advanceWorldCamera(g,0);
    check(g.rawMode==2);
    int yaw=RuntimeCamera.rawYawQ12(g),pitch=RuntimeCamera.restingPitch(g.face(g.head));
    int[] head=rc.body.interpolatedPosition();
    int[] model=OriginalView.compose(OriginalView.translation(0,head[1],rc.terrain.zTranslation(head[2])),rc.terrain.localMatrix(head[0]));
    OriginalProjection.Bounds b=new OriginalProjection.Bounds();
    // Bounding rectangle here is a fixture, not a native framebuffer capture.
    b.minX=0;b.maxX=q(239);b.minY=0;b.maxY=q(319);b.minW=1;b.maxW=Integer.MAX_VALUE;
    P[] ps=new P[2];int at=0;
    for(int id:new int[]{2,7}){
      int[] v=new int[3];int i=id*3;
      OriginalSnakeMaterial.flatHeadVertexQ12(SnakeMesh.HEAD[i],SnakeMesh.HEAD[i+1],SnakeMesh.HEAD[i+2],yaw,pitch,v);
      OriginalProjection.Vertex p=OriginalProjection.project(new int[]{v[0],v[1],v[2],4096},
          model,rc.chain.final48,rc.chain.camera.projection88,b,true,true,0);
      ps[at++]=new P(p.v[0],p.v[1],p.v[3]);
    }
    eq(rc.chain.camera.mode,6);eq(yaw,0);
    check(new L(ps[0],ps[1]).equals(new L(new P(518465,732569,11825),new P(541612,696709,12714))));
  }
  static void check(boolean e){if(!e)throw new AssertionError();}
  static int q(int n){return n<<12;}
  static void eq(int got,int expected){if(got!=expected)throw new AssertionError(Integer.toHexString(got)+" != "+Integer.toHexString(expected));}
  public static void main(String[] args) throws Exception {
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
    L depth=clip(real,new Box(0,q(239),0,q(319),9000,10100));
    check(depth.equals(new L(new P(519538,646011,9000),new P(524224,644436,10100))));
    int fogA=fog(0xfff,real.a.z,1,40960,26214),fogB=fog(0xfff,real.b.z,1,40960,26214);
    eq(fogA,0xbbb);eq(fogB,0xaaa);
    Map<XY,Integer> colorCase=new HashMap<>();
    paint(colorCase,real,fogA,fogB);
    eq(colorCase.get(new XY(129,157)),0xbbb);eq(colorCase.get(new XY(126,158)),0xbbb);
    eq(colorCase.get(new XY(128,157)),0x777);eq(colorCase.get(new XY(128,158)),0x444);
    colorCase.clear();paint(colorCase,new L(real.b,real.a),fogB,fogA);
    eq(colorCase.get(new XY(129,157)),0xaaa);eq(colorCase.get(new XY(126,158)),0xaaa);
    // Standalone clip example: ordinary 289 submission would reject an
    // endpoint already over maxW (outcode32), not let it reach this helper.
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
    java.nio.file.Path assets=java.nio.file.Path.of(args.length==0?"assets":args[0]);
    if(!java.nio.file.Files.isDirectory(assets.resolve("maps"))) assets=assets.resolve("assets");
    level03(assets);
    System.out.println("SIS dry head clip/pixel fixture: real edge, dual clip, signed rounding, RGB444 painter counterexample.");
  }
}