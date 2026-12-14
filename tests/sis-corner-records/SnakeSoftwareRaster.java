package io.monazite.snakes;

import java.util.ArrayList;
import java.util.Arrays;

/** Triangle mask reference at 240×320, not a pixelfaithful port of S60/GLES. */
final class SnakeSoftwareRaster {
  static final int W=240,H=320;
  static final int HEAD=1,BODY=2,TAIL=3,WHITE=4;
  final byte[] owner=new byte[W*H];
  final float[] depth=new float[W*H];
  int removed,guarded;
  static boolean multiSample;
  SnakeSoftwareRaster(){Arrays.fill(depth,Float.POSITIVE_INFINITY);}
  static final class V {
    final double[] h;
    V(double... h){this.h=h;}
    double x(){return (h[0]/h[3]+1)*120;}
    double y(){return (1-h[1]/h[3])*160;}
    double z(){return h[2]/h[3];}
    double e(int p){return h[3]+h[p>>1]*((p&1)==0?1:-1);}
    boolean in(){for(int p=0;p<6;p++)if(e(p)<0)return false;return h[3]>0;}
    V cut(V end,int p){
      double a=e(p),b=end.e(p),k=a/(a-b);
      return new V(h[0]+k*(end.h[0]-h[0]),h[1]+k*(end.h[1]-h[1]),h[2]+k*(end.h[2]-h[2]),h[3]+k*(end.h[3]-h[3]));
    }
  }
  static V project(float[] vp,float[] d,int i){
    double[] c=new double[4];
    for(int y=0;y<4;y++)c[y]=(double)vp[y]*d[i]+(double)vp[y+4]*d[i+1]+(double)vp[y+8]*d[i+2]+vp[y+12];
    return new V(c);
  }
  static boolean keeps(int r,V a,V b,V c){
    if(r==0)return true;
    return NativeSnakeSubmission.accepts(r,new int[]{(int)Math.floor(a.x()),(int)Math.floor(a.y())},
        new int[]{(int)Math.floor(b.x()),(int)Math.floor(b.y())},new int[]{(int)Math.floor(c.x()),(int)Math.floor(c.y())});
  }
  void triangle(V a,V b,V c,int label,int cull){
    if(a.in()&&b.in()&&c.in()){
      if(!keeps(cull,a,b,c)){removed++;return;}
      rgbaMask(a,b,c,label);return;
    }
    // Not an argument to extrapolate native raster on clipped wedges:
    // preserve Android's original geometry for candidate comparisons.
    if(cull!=0)guarded++;
    ArrayList<V> in=new ArrayList<>(java.util.List.of(a,b,c));
    for(int p=0;p<6&&in.size()>2;p++){
      ArrayList<V> out=new ArrayList<>();V prev=in.get(in.size()-1);
      for(V cur:in){
        boolean pInside=prev.e(p)>=0,cInside=cur.e(p)>=0;
        if(pInside!=cInside)out.add(prev.cut(cur,p));
        if(cInside)out.add(cur);
        prev=cur;
      }
      in=out;
    }
    for(int i=1;i+1<in.size();i++)rgbaMask(in.get(0),in.get(i),in.get(i+1),label);
  }
  static double edge(double ax,double ay,double bx,double by,double x,double y){return (bx-ax)*(y-ay)-(by-ay)*(x-ax);}
  void rgbaMask(V a,V b,V c,int label){
    if(a.h[3]<=0||b.h[3]<=0||c.h[3]<=0)return;
    double ax=a.x(),ay=a.y(),bx=b.x(),by=b.y(),cx=c.x(),cy=c.y(),d=edge(ax,ay,bx,by,cx,cy);
    if(d==0||!Double.isFinite(d))return;
    int x0=Math.max(0,(int)Math.floor(Math.min(ax,Math.min(bx,cx)))),x1=Math.min(W-1,(int)Math.ceil(Math.max(ax,Math.max(bx,cx))));
    int y0=Math.max(0,(int)Math.floor(Math.min(ay,Math.min(by,cy)))),y1=Math.min(H-1,(int)Math.ceil(Math.max(ay,Math.max(by,cy))));
    for(int y=y0;y<=y1;y++)for(int x=x0;x<=x1;x++){
      int samples=multiSample?4:1;
      for(int j=0;j<samples;j++){
        double px=x+(samples==1?.5:(j&1)==0?.25:.75),py=y+(samples==1?.5:j<2?.25:.75);
        double u=edge(bx,by,cx,cy,px,py)/d,v=edge(cx,cy,ax,ay,px,py)/d,w=1-u-v;
        if(u<0||v<0||w<0)continue;
        float z=(float)(u*a.z()+v*b.z()+w*c.z());int i=y*W+x;
        if(z<depth[i]){depth[i]=z;owner[i]=(byte)label;}
      }
    }
  }
  static int[] maskDiff(SnakeSoftwareRaster a,SnakeSoftwareRaster b){
    int loss=0,gain=0,whiteLoss=0,whiteGain=0,headLoss=0,tailLoss=0;
    for(int i=0;i<a.owner.length;i++){
      int v=a.owner[i],w=b.owner[i];
      if(v!=0&&w==0)loss++;else if(v==0&&w!=0)gain++;
      if(v==WHITE&&w!=WHITE)whiteLoss++;
      if(v!=WHITE&&w==WHITE)whiteGain++;
      if(v==HEAD&&w!=HEAD)headLoss++;
      if(v==TAIL&&w!=TAIL)tailLoss++;
    }
    return new int[]{loss,gain,whiteLoss,whiteGain,headLoss,tailLoss};
  }
  static int holes(byte[] pix) {
    boolean[] done=new boolean[pix.length];int[] q=new int[pix.length];int holes=0;
    for(int i=0;i<pix.length;i++)if(pix[i]==0&&!done[i]){
      int s=0,e=1;q[0]=i;done[i]=true;boolean ext=false;
      while(s<e){
        int u=q[s++],x=u%W,y=u/W;
        if(x==0||x+1==W||y==0||y+1==H)ext=true;
        if(x>0&&pix[u-1]==0&&!done[u-1]){done[u-1]=true;q[e++]=u-1;}
        if(x+1<W&&pix[u+1]==0&&!done[u+1]){done[u+1]=true;q[e++]=u+1;}
        if(y>0&&pix[u-W]==0&&!done[u-W]){done[u-W]=true;q[e++]=u-W;}
        if(y+1<H&&pix[u+W]==0&&!done[u+W]){done[u+W]=true;q[e++]=u+W;}
      }
      if(!ext)holes+=e;
    }
    return holes;
  }
  static int components(byte[] pix) {
    boolean[] done=new boolean[pix.length];int[] q=new int[pix.length];int count=0;
    for(int i=0;i<pix.length;i++)if(pix[i]!=0&&!done[i]){
      int s=0,e=1;q[0]=i;done[i]=true;count++;
      while(s<e){
        int u=q[s++],x=u%W,y=u/W;
        for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){
          int a=x+dx,b=y+dy;if(a<0||a>=W||b<0||b>=H)continue;
          int p=b*W+a;if(pix[p]==0||done[p])continue;done[p]=true;q[e++]=p;
        }
      }
    }
    return count;
  }
  static String componentStats(byte[] pix) {
    boolean[] done=new boolean[pix.length];int[] q=new int[pix.length];ArrayList<String> out=new ArrayList<>();
    for(int i=0;i<pix.length;i++)if(pix[i]!=0&&!done[i]){
      int s=0,e=1;q[0]=i;done[i]=true;int ax=240,bx=0,ay=320,by=0;int[] types=new int[5];
      while(s<e){
        int u=q[s++],x=u%W,y=u/W;
        ax=Math.min(ax,x);bx=Math.max(bx,x);ay=Math.min(ay,y);by=Math.max(by,y);types[pix[u]]++;
        for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){
          int a=x+dx,b=y+dy;if(a<0||a>=W||b<0||b>=H)continue;
          int p=b*W+a;if(pix[p]==0||done[p])continue;done[p]=true;q[e++]=p;
        }
      }
      out.add(e+"@("+ax+","+ay+".."+bx+","+by+") types="+Arrays.toString(types));
    }
    return out.toString();
  }
  static SnakeSoftwareRaster actual(Scene source,float[] vp,boolean enable,boolean tail){
    SnakeSoftwareRaster s=new SnakeSoftwareRaster();
    var list=source.presentationRasterAudit;
    for(int j=0;j<list.size();j++){
      int[] seg=list.get(j);
      int end=j+1<list.size()?list.get(j+1)[0]:source.count,label=seg[1];
      for(int i=seg[0];i+17<end;i+=18){
        int mode=!enable?0:label==BODY?2:label==TAIL&&tail?1:0;
        s.triangle(project(vp,source.data,i),project(vp,source.data,i+6),project(vp,source.data,i+12),label,mode);
      }
    }
    return s;
  }
}
