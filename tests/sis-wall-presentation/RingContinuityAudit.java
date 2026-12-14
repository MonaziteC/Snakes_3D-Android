package io.monazite.snakes;
import java.util.*;
public class RingContinuityAudit {

 static Game path(int level,boolean corner,int sel) throws Exception {
  String name=String.format("level-%02d",level);
  Game g=OriginalFlipProjectionTest.open(name);
   for(int z=1;z<g.n-2;z++)for(int x=1;x<g.n-9;x++){
   int p0=g.idx(x,z,1),p=p0;
   for(int i=0;i<=8;i++){
    if(!g.onMap(p)||g.wall(p)||g.gap(p)||g.face(p)!=1)break;
    if(i<8){p=g.next(p,i==7&&corner?1:0);continue;}

    g.head=g.body[0]=p0;g.heading=0;g.angle=0;g.goal=4;g.length=1;
    g.units=16;g.energy=16;g.grow=0;g.currentQ=4096;g.targetQ=4096;g.frac=0;
    g.wait=false;g.launching=false;g.launchingGrowth=false;g.fill=false;
    for(int k=0;k<8;k++){if(k==7&&corner)g.turn(1);g.move();}
     g.angle=g.heading*g.stepAngle(); if(g.head!=p||g.length!=4||g.dying()||g.done||g.over)throw new AssertionError();
    RuntimeCamera c=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,sel);
    for (int k=0;k<134;k++)c.advanceWorldCamera(g,sel);
    return g;
   }
  }
  return null;
 }
 static double[] proj(float[] vp,float[] p,int i) {
   return WallHeadGeometryTraceTest.projected(vp,p,i);
 }
 static double[] one(Game g,float fraction,int sel)throws Exception {
   RuntimeCamera cam=g.runtimeCamera;g.frac=fraction;
   cam.advanceWorldCamera(g,sel);
   Scene s=WallHeadGeometryTraceTest.renderer(g,cam);
   s.ribStencil=true; s.ribData=new float[768]; 
   cam.beginGeometry(g,fraction);
   int p=RuntimeCamera.geometryPrevious(g);
   s.snake(g,g.dx(p,g.head)*(1-fraction),g.dz(p,g.head)*(1-fraction),fraction);
   float[] vp=new float[16],mv=new float[16];cam.matrices(RuntimeCamera.worldCanvas(.75f),vp,mv);
   int nose=0;for(int j=0;j<SnakeMesh.HEAD_F.length;j++)if(SnakeMesh.HEAD_F[j]==10){nose=j*6;break;}
   if(s.ribCount!=7*24)throw new AssertionError("expected 7 visible ribs: "+s.ribCount);
   double[] a=new double[2+4*6];
   double[] n=proj(vp,s.data,nose);a[0]=n[0];a[1]=n[1];
   int q=2;
   // First 4 ribs are fully on known ordinary legs in these 4-cell traces.
   for(int r=0;r<4;r++)for(int vertex:new int[]{0,6,18}){
     double[] pair=proj(vp,s.ribData,24*r+vertex);
     a[q++]=pair[0]; a[q++]=pair[1];
   }
   return a;
 }
 public static void main(String[] args)throws Exception {
   int cases=0,fail=0;
   double worst=0,head=0;
   for(int lv:new int[]{3,20,27})for(boolean corner:new boolean[]{false,true})for(int sel=1;sel<=4;sel++){
     Game g=path(lv,corner,sel);if(g==null)throw new AssertionError("no test path");
     for(float f:new float[]{.25f,.5f,.75f}){
       double[] a=one(g,f-1f/4096f,sel), b=one(g,f,sel);
       double max=0;int idx=-1;
       for(int i=2;i<a.length;i+=2){
         double d=Math.hypot(a[i]-b[i],a[i+1]-b[i+1]); if(!Double.isFinite(d))throw new AssertionError();
         if(d>max){max=d;idx=(i-2)/2;}
       }
       double n=Math.hypot(a[0]-b[0],a[1]-b[1]);
       double center=Math.hypot(a[4]-b[4],a[5]-b[5]);
       worst=Math.max(worst,max);head=Math.max(head,n);cases++;
       if(max>0.75)fail++;
       if(max>0.75||sel==3&&f==.75f)
         System.out.printf(Locale.ROOT,"L%d mode=%d turn=%s f=%.2f nose %.4f first %.4f worst %.4f vertex %d%n",
            lv,g.runtimeCamera.chain.camera.mode,corner,f,n,center,max,idx);
     }
   }
   System.out.printf(Locale.ROOT,"cases=%d over=.75px: %d; max=%.5fpx noseMax=%.5fpx%n",cases,fail,worst,head);
   if(fail!=0)throw new AssertionError("ring jump");
 }
}
