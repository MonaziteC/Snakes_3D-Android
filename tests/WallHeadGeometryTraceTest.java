package io.monazite.snakes;
import java.io.ByteArrayInputStream;
import java.nio.file.*;
import java.util.*;

final class WallHeadGeometryTraceTest {
 static final sun.misc.Unsafe U;
 static{try{var f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);U=(sun.misc.Unsafe)f.get(null);}catch(Exception e){throw new ExceptionInInitializerError(e);}}
 static Scene renderer(Game g,RuntimeCamera c)throws Exception{
  Scene s=(Scene)U.allocateInstance(Scene.class);
  for(String n:new String[]{"part","projected","data","snakePartWorld","snakePartBasis"}){
   var f=Scene.class.getDeclaredField(n);f.setAccessible(true);
   f.set(s,new float[n.equals("projected")?3:n.equals("data")?100000:n.equals("snakePartBasis")?60:45]);
  }
  for(String n:new String[]{"original","renderedGame","nativeFaceWorld","activeFace","drawFace","curve"}){
   var f=Scene.class.getDeclaredField(n);f.setAccessible(true);int face=g.face(g.head);
   f.set(s,n.equals("original")?c:n.equals("renderedGame")?g:n.equals("nativeFaceWorld")?true:n.equals("curve")?new BoardGeometry.Curve(g.rawMode,g.n,face,1024):face);
  }
  return s;
 }
 static double[] projected(float[] vp,float[] p,int j0){
  double x=0,y=0,w=0;
  for(int j=0;j<4;j++){float s=j==3?1:p[j+j0];x+=vp[4*j]*s;y+=vp[4*j+1]*s;w+=vp[4*j+3]*s;}
  return new double[]{120*(1+x/w),160*(1-y/w)};
 }
 static double[] headGeometry(Game g,RuntimeCamera cam)throws Exception{return headGeometry(g,cam,g.frac);}
 static double[] headGeometry(Game g,RuntimeCamera cam,float fraction)throws Exception{
  Scene s=renderer(g,cam);
  int prev=g.body[Math.min(1,g.length-1)];
  s.snake(g,g.dx(prev,g.head)*(1-fraction),g.dz(prev,g.head)*(1-fraction),fraction);
  float[] vp=new float[16],mv=new float[16];cam.matrices(.75f,vp,mv);
  int nose=0;for(int i=0;i<SnakeMesh.HEAD_F.length;i++)if(SnakeMesh.HEAD_F[i]==10){nose=i*6;break;}
  int ringStart=(SnakeMesh.HEAD_F.length+SnakeMesh.HEAD_EDGE.length*3)*6;
  double[] a=projected(vp,s.data,nose), b=projected(vp,s.data,ringStart), c=projected(vp,s.data,ringStart+6);
  return new double[]{a[0],a[1],b[0],b[1],c[0],c[1]};
 }
 static final float ROUND=.046874f;
 static byte[] read(Path a,String n)throws Exception{return Files.readAllBytes(a.resolve(n));}
 static Game game(Path a,String n,List<String> cues)throws Exception{
  Game g=new Game(new ByteArrayInputStream(read(a,"maps/"+n)),new ByteArrayInputStream(read(a,"original/"+n+".lsc")),n,cues::add,new Random(8));
  g.levelCamera=OriginalCamera.levelCameraByte(read(a,"original/"+n+".dat"));return g;
 }
 static int[] cases(Game g,boolean unique){
  for(int idx=0;idx<g.area*2;idx++)for(int d=0;d<g.dirs;d++){
   int w=g.next(idx,d),side=TouchControls.worldHeading(d,1,g.face(idx),g.dirs);
   if(g.wall(idx)||g.gap(idx)||!g.wall(w)||!g.solid(w))continue;
   int l=g.next(idx,side),r=g.next(idx,Math.floorMod(d*2-side,g.dirs));
   if(unique && (g.wall(l)==g.wall(r)))continue;
   if(g.wall(l)&&g.wall(r))continue;
   int prev=g.next(idx,(d+g.dirs/2)%g.dirs);
   if(g.wall(prev)||g.gap(prev))continue;
   if(!(g.wall(l)||g.wall(g.next(l,side)))||!(g.wall(r)||g.wall(g.next(r,Math.floorMod(d*2-side,g.dirs)))))return new int[]{idx,d,prev};
  }
  return null;
 }
 static double[] glPixel(RuntimeCamera cam,Game g,float lx,float ly,float lz){
  float[] vp=new float[16],mv=new float[16],p=new float[3];cam.beginGeometry(g);
  cam.world(g,lx,ly,lz,p);
  cam.matrices(.75f,vp,mv); double x=0,y=0,w=0;
  for(int j=0;j<4;j++){float s=j==3?1:p[j];x+=vp[4*j]*s;y+=vp[4*j+1]*s;w+=vp[4*j+3]*s;}
  return new double[]{120*(1+x/w),160*(1-y/w)};
 }
 static void run(Path a,String n,boolean unique,boolean collision)throws Exception {
  List<String> cues=new ArrayList<>();Game g=game(a,n,cues);int[] c=cases(g,unique);
  if(c==null)throw new AssertionError(n+" no source match");
  g.wait=false;g.head=g.body[0]=c[0];g.heading=c[1];g.body[1]=c[2];
  if(!collision){
   int ideal=1;
   if(g.wall(g.next(g.head,ideal)))throw new AssertionError();
   g.heading=ideal;g.body[1]=g.next(g.head,(ideal+g.dirs/2)%g.dirs);
  }
  g.fill=false;g.invulnerable=0;g.shield=0;g.launching=false;g.length=2;g.goal=7;g.units=24;g.energy=24;g.targetQ=g.neutral;g.currentQ=4096;g.frac=.875f;g.angle=g.heading*g.stepAngle();
  RuntimeCamera cam=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
  for(int k=0;k<134;k++)cam.advanceWorldCamera(g,0);
  cues.clear();boolean hit=false;int repeats=0,wallHits=0;
  final int landmark=g.next(g.head,g.heading);
  for(int nstep=-1;nstep<9;nstep++){
   if(nstep>=0)g.stepRound(ROUND,0,false);
   float blockX=RuntimeCamera.headX(g),blockZ=RuntimeCamera.headZ(g);
   int oldHead=g.body[Math.min(1,g.length-1)];
   System.out.printf(Locale.ROOT,"%s step=%d head=%d(%d,%d) prev=%d frac=%.4f q=%d target=%d units=%d d=%d angle=%.3f cue=%s xyz=(%.4f,%.4f)%n",
    n,nstep,g.head,g.gridX(g.head),g.gridZ(g.head),oldHead,g.frac,g.currentQ,g.targetQ,g.units,g.heading,g.angle,cues,blockX,blockZ);
   if(cues.contains("solid_wall4_2")){hit=true;wallHits++;}
   if(collision&&nstep==0 && (!hit||g.currentQ!=2048||g.units!=8))throw new AssertionError("not a hard-wall hit");
   for(int sub=0;sub<4;sub++){
    g.advanceVisual(ROUND/4);cam.update(g,ROUND/4,0);
    if(blockX==RuntimeCamera.headX(g)&&blockZ==RuntimeCamera.headZ(g))repeats++;
    double[] mesh=headGeometry(g,cam);
    double[] pixel=glPixel(cam,g,0,RuntimeCamera.bodyY(g)/8192f,0);
    double[] wall=glPixel(cam,g,g.x(landmark)-blockX,0,g.z(landmark)-blockZ);
    if(Math.abs(pixel[0]-120)>.001||Math.abs(pixel[1]-177.765)>.002)throw new AssertionError("center moved in mode2");
    System.out.printf(Locale.ROOT,"  mesh nose=(%.2f,%.2f) connect=(%.2f,%.2f)->(%.2f,%.2f)%n",mesh[0],mesh[1],mesh[2],mesh[3],mesh[4],mesh[5]);
    System.out.printf(Locale.ROOT,"  view %d body=(%d,%d) p=(%.3f,%.3f) wall=(%.3f,%.3f) angle=%.3f yaw=%d%n",sub,cam.body.position[0],cam.body.position[2],pixel[0],pixel[1],wall[0],wall[1],g.angle,cam.body.angles[1]);
   }
   cues.clear();
  }
  if(collision&&(!hit||wallHits!=1||repeats!=40))throw new AssertionError();
 }
 public static void main(String[] args)throws Exception{
  Path p=Path.of(args.length==0?"assets":args[0]);if(!Files.isDirectory(p.resolve("maps")))p=p.resolve("assets");
  run(p,"level-03",false,true);run(p,"level-01",true,true);run(p,"level-03",false,false);run(p,"level-01",true,false);
 }
}