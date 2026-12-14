package io.monazite.snakes;
import java.nio.file.*;
import java.io.*;
import java.util.*;

final class SideTapPolicyTest {
 static void yes(boolean v,String why){if(!v)throw new AssertionError(why);}
 static Game map(Path p,String n)throws Exception{
  return new Game(Files.newInputStream(p.resolve("maps/"+n)),
    Files.newInputStream(p.resolve("original/"+n+".lsc")),n,k->{},new Random(8));
 }
 static void checkGame(Game g,int face){
   int x=g.rawMode==7?2:0,z=g.rawMode==7?18:10;
   g.head=g.body[0]=g.coordinate(x,z,face);g.length=1;g.goal=1;g.wait=false;
   g.heading=1;g.units=32;g.fill=false;g.invulnerable=0;
   for(boolean left:new boolean[]{true,false}){
    float xpos=left?40:360;
    for(float ypos:new float[]{50,540}){
      var a=TouchControls.gesture(xpos,ypos,400,740,632,g.dirs,false);
      yes(TouchControls.sideTap(a)==(left?TouchControls.Action.LEFT:TouchControls.Action.RIGHT),"mirrored short side action");
      yes(TouchControls.shortSideRelease(0,false,false,true),"initial short");
      yes(TouchControls.shortSideRelease(159,false,false,true),"159ms short");
      yes(!TouchControls.shortSideRelease(160,false,false,true),"160ms hold boundary");
      yes(!TouchControls.shortSideRelease(250,false,false,true),"timer delayed release not a turn");
      yes(!TouchControls.shortSideRelease(12,true,false,true),"dragged");
      yes(!TouchControls.shortSideRelease(12,false,true,true),"hold already fired");
      yes(!TouchControls.shortSideRelease(12,false,false,false),"release in system/bar region");
      g.clearTurns();g.turn(left?1:-1,11);
      yes(g.queue==(left?1:-1)&&g.queueOwner==11&&g.second==0,"actual map single owner queue");
      int predicted=TouchControls.worldHeading(g.heading,g.queue,g.face(g.head),g.dirs);
      yes(predicted==Math.floorMod(1+(left?1:-1)*(face==1?1:-1),g.dirs),"actual map face sign");
    }
   }
   g.clearTurns();
   for(float y:new float[]{50,300,540}) {
    TouchControls.Action a=TouchControls.gesture(200,y,400,740,632,g.dirs,false);
    yes(a==null||TouchControls.sideTap(a)==null,"center control retained");
   }
 }
 static void l26Release(Path p,int face,int sign)throws Exception{
   Game g=map(p,"level-26");int from=-1,to=-1,heading=-1,chosen=-1;
   for(int z=2;z<g.n-2&&from<0;z++)for(int x=2;x<g.n-2&&from<0;x++)for(int d=0;d<g.dirs&&from<0;d++){
     int q=g.coordinate(x,z,face);
     if(g.wall(q)||g.gap(q))continue;
     int h=TouchControls.worldHeading(d,sign,face,g.dirs),candidate=g.edgeProjectedNext(q,h,d);
     if(g.onMap(candidate)&&g.face(candidate)==face&&!g.wall(candidate)&&!g.gap(candidate)){
       from=q;to=candidate;heading=d;chosen=h;
     }
   }
   yes(from>=0,"L26 ordinary safe target");
   g.wait=false;g.head=g.body[0]=from;g.length=1;g.goal=1;g.heading=heading;
   g.fuel=0;g.drops.clear();g.foes.clear();
   final GameViewport vp=GameViewport.create(918,2048,11,43,23,72);
   final float x=vp.width*(sign>0?.10f:.90f),y=(vp.height-108)*.89f;
   final TouchControls.Action held=TouchControls.gesture(x,y,vp.width,vp.height,vp.height-108,g.dirs,false);
   yes(held==(sign>0?TouchControls.Action.SLOW:TouchControls.Action.BOOST),"side-band hold still available");
   yes(g.queue==0,"reserved-band DOWN must not queue a turn");
   final TouchControls.Action shortAction=TouchControls.sideTap(held);
   yes((sign>0?TouchControls.Action.LEFT:TouchControls.Action.RIGHT)==shortAction,"short route mirror");
   yes(TouchControls.shortSideRelease(92,false,false,true),"92ms released tap, no fuel");
   g.turn(sign,23);g.move();
   yes(g.turnEvents==1&&g.heading==chosen&&g.head==to,"short release did not produce actual next cell on L26");
   System.out.printf("L26_SIDE_SHORT_RELEASE_NEXT_CELL_PASS face%d sign=%d durationMs=92 fuel=0%n",face,sign);
 }
 public static void main(String[] args)throws Exception{
  Path p=Path.of(args.length==0?"assets":args[0]);if(!Files.isDirectory(p.resolve("maps")))p=p.resolve("assets");
  for(String n:new String[]{"level-01","level-26"})for(int face:new int[]{0,1})checkGame(map(p,n),face);
  for(int face:new int[]{0,1})for(int sign:new int[]{1,-1})l26Release(p,face,sign);
  System.out.println("Actual L01/L26 map queues + mirrored reserved-band tap thresholds on both faces.");
 }
}