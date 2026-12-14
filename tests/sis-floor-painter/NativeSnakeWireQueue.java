package io.monazite.snakes;

import java.util.*;

/** Sprite-local, opaque-mask approximation for P49, exact in-scope P289 line path.
 * Does not implement terrain/native polygons, fog tables or death painter.
 */
final class NativeSnakeWireQueue {
  static final int P49=0x31,P97=0x61,P65=0x41,P289=0x121,W=240,H=320;
  static final int[] HEAD_EDGES={2,7,7,10,4,9,9,10};
  static final int[] RIM_EDGES={2,3,3,4};
  static final int[] LINKS={2,7,4,9};
  static final int[] TAIL_EDGES={2,5,4,5};
  record Command(int opcode,int key,OriginalHeadLineDepthFogTest.P[] p,int inset,int tag){}
  record Shot(int[] rgb,byte[] type,int lines,int faces,int unsupported,int equalMixed,int whitePixels,
              int overFaces,int overBackground,int overlapsWereCovered,int terrainWireErase){}
  final ArrayList<Command> commands=new ArrayList<>();
  final OriginalHeadLineDepthFogTest.Box clip=new OriginalHeadLineDepthFogTest.Box(0,239<<12,0,319<<12,1,1<<27);
  final RuntimeCamera view;
  int dropped,unsupported;
  final int cropQ12;
  NativeSnakeWireQueue(RuntimeCamera view,int cropQ12){this.view=view;this.cropQ12=cropQ12;}
  static int bias(int part,boolean line,boolean opposite,boolean bridge){
    int v=part==1?(line?1024:10):part==2?(line?3072:1536):line?(bridge?512:1024):250;
    return opposite?-v:v; // r6 differs from the inverse terrain face class at rest.
  }
  static int key(int bias,OriginalHeadLineDepthFogTest.P... p){
    int low=Integer.MAX_VALUE;for(var a:p)low=Math.min(low,a.z());return low-bias;
  }
  OriginalHeadLineDepthFogTest.P[] project(int[][] world){
    OriginalProjection.Bounds b=new OriginalProjection.Bounds();
    b.minX=clip.loX();b.minY=clip.loY();b.maxX=clip.hiX();b.maxY=clip.hiY();b.minW=clip.loZ();b.maxW=clip.hiZ();
    var out=new OriginalHeadLineDepthFogTest.P[world.length];
    for(int i=0;i<out.length;i++){
      int[] s=world[i];
      var p=OriginalProjection.project(new int[]{s[0],s[1],s[2],4096},OriginalView.identity(),view.chain.final48,
          view.chain.camera.projection88,b,true,false,0);
      out[i]=new OriginalHeadLineDepthFogTest.P(p.v[0]+cropQ12,p.v[1],p.v[3]);
    }
    return out;
  }
  void faces(OriginalHeadLineDepthFogTest.P[] v,int[] index,int part,boolean opposite){faces(v,index,part,opposite,false);}
  void faces(OriginalHeadLineDepthFogTest.P[] v,int[] index,int part,boolean opposite,boolean bridge){
    for(int i=0;i<index.length;i+=3){
      var a=v[index[i]];var b=v[index[i+1]];var c=v[index[i+2]];
      int fa=clip.flags(a),fb=clip.flags(b),fc=clip.flags(c);
      if(((fa|fb|fc)&32)!=0||(fa&fb&fc)!=0){dropped++;continue;}
      if((fa|fb|fc)!=0){unsupported++;continue;} // original face clip + shared terrain queue are outside this fixture
      if(!NativeSnakeSubmission.accepts(part==3?1:2,screen(a),screen(b),screen(c)))continue;
      commands.add(new Command(P49,key(bias(bridge?3:part,false,opposite,bridge),a,b,c),new OriginalHeadLineDepthFogTest.P[]{a,b,c},part,0));
    }
  }
  void edges(OriginalHeadLineDepthFogTest.P[] v,int[] index,int part,boolean opposite,boolean bridge,int tag){
    for(int i=0;i<index.length;i+=2){
      var a=v[index[i]];var b=v[index[i+1]];
      int fa=clip.flags(a),fb=clip.flags(b);
      if(((fa|fb)&32)!=0||(fa&fb)!=0){dropped++;continue;}
      commands.add(new Command(P289,key(bias(part,true,opposite,bridge),a,b),new OriginalHeadLineDepthFogTest.P[]{a,b},part,tag*16+i/2));
    }
  }
  /** Native regular floor is a single command per convex rim, not independent triangle depths. */
  void ground(OriginalHeadLineDepthFogTest.P[] p,int tag,int layerBias) {
    int union=0,common=63;for(var a:p){int f=clip.flags(a);union|=f;common&=f;}
    if(common!=0||(union&32)!=0){dropped++;return;}
    if(union!=0){unsupported++;return;} // Native polygon clipping is still outside this fixture.
    commands.add(new Command(p.length==6?P97:P65,key(layerBias,p),p,5,tag));
  }
  static int[] screen(OriginalHeadLineDepthFogTest.P p){return new int[]{p.x()>>12,p.y()>>12};}
  static double edge(double ax,double ay,double bx,double by,double x,double y){return (bx-ax)*(y-ay)-(by-ay)*(x-ax);}
  static void fill(Command c,int[] rgb,byte[] type,int[] erase){
    for(int j=1;j+1<c.p.length;j++)fill3(c,c.p[0],c.p[j],c.p[j+1],rgb,type,erase);
  }
  static void fill3(Command c,OriginalHeadLineDepthFogTest.P a,OriginalHeadLineDepthFogTest.P b,OriginalHeadLineDepthFogTest.P d,int[] rgb,byte[] type,int[] erase){
    double ax=a.x()/4096d,ay=a.y()/4096d,bx=b.x()/4096d,by=b.y()/4096d,cx=d.x()/4096d,cy=d.y()/4096d;
    double det=edge(ax,ay,bx,by,cx,cy);
    if(det==0)return;
    int lx=Math.max(0,(int)Math.floor(Math.min(ax,Math.min(bx,cx)))),hx=Math.min(W-1,(int)Math.ceil(Math.max(ax,Math.max(bx,cx))));
    int ly=Math.max(0,(int)Math.floor(Math.min(ay,Math.min(by,cy)))),hy=Math.min(H-1,(int)Math.ceil(Math.max(ay,Math.max(by,cy))));
    for(int y=ly;y<=hy;y++)for(int x=lx;x<=hx;x++){
      double u=edge(bx,by,cx,cy,x+.5,y+.5)/det;
      double v=edge(cx,cy,ax,ay,x+.5,y+.5)/det;
      if(u>=0&&v>=0&&u+v<=1){
        int k=y*W+x;if(type[k]==4){erase[0]++;if(c.inset==5)erase[1]++;}
        rgb[k]=c.inset==5?0x222:0x900;type[k]=(byte)c.inset;
      }
    }
  }
  static void sortNative(ArrayList<Command> p,int lo,int hi){
    // 67a8 middle-pivot descending partition, which can swap equals.
    if(lo>=hi)return;
    int l=lo,h=hi,x=p.get((lo+hi)>>1).key;
    do{
      while(p.get(l).key>x)l++;
      while(p.get(h).key<x)h--;
      if(l<=h){Collections.swap(p,l,h);if(h!=0)h--;l++;}
    }while(l<=h);
    if(h>lo)sortNative(p,lo,h);
    if(l<hi)sortNative(p,l,hi);
  }
  Shot paint(boolean alwaysTop) {
    var sorted=new ArrayList<>(commands);
    sortNative(sorted,0,sorted.size()-1);
    if(alwaysTop)sorted.sort(Comparator.comparingInt((Command q)->q.opcode==P289?1:0));
    int[] rgb=new int[W*H],erased={0,0};
    byte[] used=new byte[W*H];
    int face=0,line=0,tie=0,overFaces=0,overBackground=0,uncertain=unsupported;
    for(int i=1;i<sorted.size();i++)if(sorted.get(i).key==sorted.get(i-1).key&&sorted.get(i).opcode!=sorted.get(i-1).opcode)tie++;
    for(var c:sorted){
      if(c.opcode!=P289){face++;fill(c,rgb,used,erased);continue;}
      var edge=new OriginalHeadLineDepthFogTest.L(c.p[0],c.p[1]);
      try{edge=OriginalHeadLineDepthFogTest.clip(edge,clip);}catch(IllegalArgumentException e){uncertain++;continue;}
      if(edge==null)continue;
      line++;
      var arr=new HashMap<OriginalHeadLineDepthFogTest.XY,Integer>();
      // Run line path first to determine exact write set; rerun with prior RGB444 in that set.
      OriginalHeadLineDepthFogTest.paint(arr,edge,0xfff);
      for(var xy:arr.keySet())if(xy.x()>=0&&xy.x()<W&&xy.y()>=0&&xy.y()<H)arr.put(xy,rgb[xy.y()*W+xy.x()]);
      OriginalHeadLineDepthFogTest.paint(arr,edge,0xfff);
      for(var pixel:arr.entrySet()){
        int x=pixel.getKey().x(),y=pixel.getKey().y();
        if(x<0||y<0||x>=W||y>=H)continue;
        int k=y*W+x;if(rgb[k]==pixel.getValue())continue;
        if(used[k]==0)overBackground++;else if(used[k]!=4)overFaces++;
        rgb[k]=pixel.getValue();used[k]=4;
      }
    }
    int white=0;for(byte x:used)if(x==4)white++;
    return new Shot(rgb,used,line,face,uncertain,tie,white,overFaces,overBackground,erased[0],erased[1]);
  }
}
