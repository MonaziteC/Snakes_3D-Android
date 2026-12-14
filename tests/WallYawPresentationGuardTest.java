package io.monazite.snakes;

import java.nio.file.*;
import java.util.*;

final class WallYawPresentationGuardTest {
 static void yes(boolean a){if(!a)throw new AssertionError();}
 static float[] matrix(RuntimeCamera c){float[] vp=new float[16],v=new float[16];c.matrices(.75f,vp,v);return vp;}
 static boolean active(RuntimeCamera c)throws Exception{
  var f=RuntimeCamera.class.getDeclaredField("renderYawActive");f.setAccessible(true);return f.getBoolean(c);
 }
 static RuntimeCamera ready(Game g){
  g.wait=false;g.flip=0;g.fill=false;g.shield=0;g.invulnerable=0;g.launching=false;
  g.head=g.body[0]=g.coordinate(2,4,1);
  g.body[1]=g.coordinate(1,4,1);g.heading=0;g.angle=0;g.frac=.875f;g.length=2;g.goal=7;g.units=24;g.energy=24;
  RuntimeCamera c=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
  for(int j=0;j<134;j++)c.advanceWorldCamera(g,0);
  return c;
 }
 static void midpoint(Game g,RuntimeCamera c)throws Exception {
  g.heading=1;c.update(g,1f/Game.HZ/4,0);
  yes(active(c));
 }
 static void bench(Path p)throws Exception{
  Game g=WallHeadGeometryTraceTest.game(p,"level-03",new ArrayList<>());
  RuntimeCamera c=ready(g);
  midpoint(g,c);
  int[] nativeTick=c.chain.final48.clone();
  float[] start=matrix(c); // PAUSE: Main advances neither world nor render yaw while this image is held.
  c.beginGeometry(g);yes(Arrays.equals(start,matrix(c)));yes(Arrays.equals(nativeTick,c.chain.final48));
  g.goal=g.length;g.turn(1,11);g.turn(-1,23);g.move(); // change heading between HUD/GLES; second owner remains queued.
  yes(g.queueOwner==23);
  c.beginGeometry(g);yes(!active(c));

  c=ready(g);midpoint(g,c);
  c.update(g,1f/Game.HZ/8,1); // switch away from AUTO to camera 0 (no predictor before camera commit).
  yes(!active(c));c.update(g,1f/Game.HZ,1);yes(!active(c));
  c.update(g,1f/Game.HZ,0);yes(c.chain.camera.mode==6); // explicit to AUTO
  c=ready(g);midpoint(g,c);
  g.power=2;int side=g.face(g.head);g.use();yes(side!=g.face(g.head)&&g.flip>0);
  c.beginGeometry(g);yes(!active(c));c.update(g,1f/Game.HZ/4,0);yes(!active(c));

  c=ready(g);midpoint(g,c);
  g.die();c.beginGeometry(g);yes(!active(c));
  c=new RuntimeCamera(g,g.levelCamera,0);yes(!active(c)); // camera epoch identity replaced

  // True map: choose a hard wall with the open forced side immediately facing a second hard wall.
  var cues=new ArrayList<String>();
  g=WallHeadGeometryTraceTest.game(p,"level-03",cues);c=ready(g);
  boolean found=false;
  outer:for(int i=0;i<2*g.area;i++)for(int heading=0;heading<g.dirs;heading++){
   int p0=g.next(i,heading),p1=g.next(i,(heading+1)%g.dirs),p2=g.next(i,(heading+g.dirs-1)%g.dirs);
   if(g.wall(i)||g.gap(i)||!g.wall(p0)||!g.solid(p0)||g.wall(p1)||g.gap(p1))continue;
   int turn=0;
   for(int step:new int[]{0,1,-1}){
    int d2=TouchControls.worldHeading((heading+1)%g.dirs,step,g.face(p1),g.dirs),w2=g.next(p1,d2);
    if(g.wall(w2)&&g.solid(w2)){turn=step;break;}
   }
   if(turn==0&&!g.solid(g.next(p1,(heading+1)%g.dirs)))continue;
   int before=g.next(i,(heading+g.dirs/2)%g.dirs);
   if(g.wall(before)||g.gap(before))continue;
   g.head=g.body[0]=i;g.body[1]=before;g.heading=heading;
   g.move();yes(g.head==p1);yes(g.currentQ==2048);
   c.update(g,1f/Game.HZ/4,0); c.beginGeometry(g);
   int last=g.heading;if(turn!=0)g.turn(turn,11);g.move();c.beginGeometry(g);
   if(g.heading!=last||g.dying())yes(!active(c));
   long hits=cues.stream().filter("solid_wall4_2"::equals).count();yes(hits==2);
   found=true;break outer;
  }
  yes(found);

  Game hole=WallHeadGeometryTraceTest.game(p,"level-27",new ArrayList<>());
  c=ready(hole);int source=-1,raw=-1;
  outer:for(int i=hole.area;i<hole.area*2;i++)for(int d=0;d<hole.dirs;d++){
   if(!hole.wall(i)&&!hole.gap(i)&&hole.gap(hole.next(i,d))){source=i;raw=d;break outer;}
  }
  yes(source>=0);hole.head=hole.body[0]=source;hole.length=1;hole.goal=1;hole.heading=raw;
  hole.move();yes(hole.gap(hole.head)); int side0=hole.face(hole.head);
  hole.move();yes(hole.face(hole.head)!=side0&&hole.flip>0);
  c.beginGeometry(hole);c.update(hole,1f/Game.HZ/4,0);yes(!active(c));
 }
 public static void main(String[] args)throws Exception {
  Path p=Path.of(args.length==0?"assets":args[0]);if(!Files.isDirectory(p.resolve("maps")))p=p.resolve("assets");
  bench(p);
  System.out.println("Display-yaw CPU guards: unchanged frozen image, rapid opposite input, camera cycle, tunnel and natural hole, death epoch, double hard wall.");
 }
}