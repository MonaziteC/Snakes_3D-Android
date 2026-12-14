package io.monazite.snakes;

import java.io.*;
import java.nio.file.*;
import java.util.*;
final class OriginalFlipProjectionTest {
 static byte[] b(String n,String t)throws Exception {
   Path a=Paths.get("assets");
   return Files.readAllBytes(t.equals("map")?a.resolve("maps").resolve(n):a.resolve("original").resolve(n+"."+t));
 }
 static Game open(String n)throws Exception{
  Game g=new Game(new ByteArrayInputStream(b(n,"map")),new ByteArrayInputStream(b(n,"lsc")),n,id->{},new Random(8));
  g.levelCamera=OriginalCamera.levelCameraByte(b(n,"dat"));return g;
 }
 static int choose(Game g,int f,int d){
  for(int z=-1;z<=g.n;z++)for(int x=-1;x<=g.n;x++){
   if(!g.edgeMode()&&(x<0||z<0||x>=g.n||z>=g.n))continue;
   int p=g.coordinate(x,z,f);
   if(g.edgeMode()){
    if(g.onMap(p))continue;
    int t=g.edgeProjectedNext(p,d,d);
    if(g.face(t)==f)continue;
    int nd=OriginalHoleStep.onDestinationFace(d,f,1-f,g.dirs);
    int v=g.edgeProjectedNext(t,nd,nd);
    if(g.face(v)==g.face(t)&&g.onMap(v)&&!g.wall(v)&&!g.gap(v))return p;
   }else if(g.gap(g.next(p,d))&&!g.gap(p)&&!g.wall(p)){
    int t=g.next(p,d)+((f==0?1:-1)*g.area);
    int nd=OriginalHoleStep.onDestinationFace(d,f,1-f,g.dirs);
    int q=g.next(t,nd);
    if(!g.wall(q)&&!g.gap(q))return p;
   }
  }
  return -1;
 }
 static double[] px(Game g,RuntimeCamera c,float[] m,float x,float y,float z){
  float[] xyz=new float[3];c.world(g,x,y,z,xyz);
  double a=0,b=0,w=0;
  for(int i=0;i<4;i++){float t=i==3?1:xyz[i];a+=m[4*i]*t;b+=m[4*i+1]*t;w+=m[4*i+3]*t;}
  return w>0?new double[]{a/w,-b/w}:new double[]{Double.NaN,Double.NaN};
 }
 static void test(String n,int face,int mode)throws Exception{
  Game g=open(n);
  int from=-1,d=0;
  for(;d<g.dirs;d++){from=choose(g,face,d);if(from>=0)break;}
  if(from<0)throw new AssertionError(n+" face "+face);
  g.wait=false;g.head=g.body[0]=from;g.length=1;g.goal=2;g.heading=d;g.angle=d*g.stepAngle();
  if(!g.edgeMode()) g.move();
  if(g.face(g.head)!=face)throw new AssertionError("no horizontal approach");
  int originalRawYaw=RuntimeCamera.rawYawQ12(g);
  int old=g.head;
  g.move();
  if(g.face(g.head)==face)throw new AssertionError("no actual flip");
  if(RuntimeCamera.rawYawQ12(g)!=originalRawYaw)throw new AssertionError("face switch altered raw heading");
  int turned=g.head, landed= g.edgeMode()?g.edgeProjectedNext(turned,g.heading,g.heading):g.next(turned,g.heading);
  RuntimeCamera c=new RuntimeCamera(g,g.levelCamera,mode);
  for(int i=0;i<134;i++)c.advanceWorldCamera(g,mode);
  for(int part:new int[]{1,2,3,4,5}){
   // Fourth fraction endpoint still vertical; fifth sample is actual first stable same-face step.
   if(part==5){g.move();if(g.head!=landed)throw new AssertionError("land mismatch");}
   g.frac=part==5?.55f:part*.25f;
   g.advanceVisual(1f);
   for(int i=0;i<18;i++)c.advanceWorldCamera(g,mode);
   if((c.body.angles[1]&4095)!=(originalRawYaw&4095))throw new AssertionError("yaw jumped through crossing");
   int expectedPitch=part==5?RuntimeCamera.restingPitch(1-face):(RuntimeCamera.restingPitch(face)-512*part)&4095;
   if(RuntimeCamera.bodyPitch(g)!=expectedPitch)throw new AssertionError("native side transition pitch");
   c.beginGeometry(g);
   float[] m=new float[16]; c.matrices(918f/2048,m,new float[16]);
   float y=RuntimeCamera.bodyY(g)/8192f,xx=(float)Math.cos(g.angle),zz=(float)Math.sin(g.angle);
   double[] p=px(g,c,m,0,y,0),
     head=px(g,c,m,(28672/32768f)*xx,y+(1024/32768f)*RuntimeCamera.faceNormal(g.face(g.head)),(28672/32768f)*zz);
   int q=g.head,b=g.body[Math.min(1,g.length-1)];
   float prevY=RuntimeCamera.restingY(g.face(b))/8192f;
   double[] prev=px(g,c,m,g.dx(b,q)-(RuntimeCamera.headX(g)-g.x(q)),prevY,g.dz(b,q)-(RuntimeCamera.headZ(g)-g.z(q)));
   if(part==5&&(!(head[1]-p[1]<0)||!(p[1]-prev[1]<0)))
     throw new AssertionError(n+" "+face+" mode"+c.mode(mode)+" nose="+(head[1]-p[1])+" body="+(p[1]-prev[1]));
  }
 }
 public static void main(String[]args)throws Exception{
  for(String n:new String[]{"level-17","level-20","level-27"})for(int f=0;f<2;f++)for(int m=1;m<=4;m++)test(n,f,m);
  System.out.println("Original raw-heading flip projection: 24 actual flips, both directions, all four camera modes.");
 }
}
