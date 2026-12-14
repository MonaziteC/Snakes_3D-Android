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
 public static void main(String[] args)throws Exception{
  Path p=Path.of(args.length==0?"assets":args[0]);if(!Files.isDirectory(p.resolve("maps")))p=p.resolve("assets");
  for(String n:new String[]{"level-01","level-26"})for(int face:new int[]{0,1})checkGame(map(p,n),face);
  System.out.println("Actual L01/L26 map queues + mirrored reserved-band tap thresholds on both faces.");
 }
}