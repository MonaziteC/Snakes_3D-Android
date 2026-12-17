package io.monazite.snakes;
import java.util.*;
import java.io.*;
import java.nio.file.*;
public final class DrawDistanceScene {
 static void dump(Scene s,Path path)throws Exception{
  try(DataOutputStream o=new DataOutputStream(Files.newOutputStream(path))){
   o.writeInt(s.count);o.writeInt(s.lineCount);o.writeInt(s.ribCount);
   o.writeInt(s.worldBeforeSnake);o.writeInt(s.original.chain.camera.mode==0?2:1);
   for(float x:s.vp)o.writeFloat(x);for(float x:s.view)o.writeFloat(x);
   for(int i=0;i<s.count;i++)o.writeFloat(s.data[i]);for(int i=0;i<s.lineCount;i++)o.writeFloat(s.lines[i]);
   for(int i=0;i<s.ribCount;i++)o.writeFloat(s.ribData[i]);
  }
 }
 public static void main(String[]a)throws Exception{

  Path out=Paths.get(System.getenv("PIXEL_OUT"));Files.createDirectories(out);
  int w=Integer.parseInt(System.getenv().getOrDefault("SCENE_WIDTH","1080"));
  int h=Integer.parseInt(System.getenv().getOrDefault("SCENE_HEIGHT","2340"));
  boolean motion=System.getenv("SCENE_MOTION")!=null;
  String camera=System.getenv("SCENE_CAMERA");
  String levels=System.getenv().getOrDefault("SCENE_LEVELS","level-01,level-16,level-20,level-24_boss4,level-26,level-35,bonus_01");
  for(String level:levels.split(",")){
   Main m=new Main();m.begin(Arrays.asList(m.order).indexOf(level),false,true);
   if(camera!=null)m.camera=Integer.parseInt(camera);
   m.hud.viewport=GameViewport.create(w,h,0,0,0,0);
   Scene s=new Scene(m);s.onSurfaceChanged(null,w,h);s.ribStencil=true;
   boolean live=false,opening=false;
   int seam=0, liveFrames=0;
   for(int t=0;t<(motion?450:250);t++){
    Game before=m.game;
    int head=before.head;
    if(motion&&level.equals("level-20")&&(t==145||t==182||t==225))
      before.turnFromControls(t==182?1:-1,7); // Actual input queue.
    m.tick();m.game.advanceEffectClock(.046874f);
    boolean isLive=!OriginalOpeningMaterial.active(m.game);
    boolean wrapped=motion&&isLive&&before==m.game&&!before.edgeMode()&&
      (Math.abs(before.gridX(head)-before.gridX(before.head))>before.n/2 ||
       Math.abs(before.gridZ(head)-before.gridZ(before.head))>before.n/2);
    if(wrapped)seam++;
    if(t==20||(!live && t>15 && isLive)||(motion&&isLive&&(wrapped||t%20==0))){
      s.onDrawFrame(null);
      if(s.original==null||s.count+s.lineCount==0)throw new AssertionError(level+" empty geometry");
      String k=OriginalOpeningMaterial.active(m.game)?"open":"live";
      if(k.equals("live"))live=true;else opening=true;
      System.out.printf("%s %s t%d camera=%d mode=%d wrow=%.3f %.3f %.3f %.3f vertices=%d lines=%d%n",level,k,t,s.original.chain.camera.mode,s.original.terrain.mode,s.vp[3],s.vp[7],s.vp[11],s.vp[15],s.count/6,s.lineCount/6);
      if(isLive)liveFrames++;
      dump(s,out.resolve(level+"-"+k+(motion?String.format("-%03d",t):"")+".bin"));
      if(!motion&&live&&opening)break;
      if(motion&&(level.equals("level-01") ? seam>0&&liveFrames>10 : liveFrames>10))break;
    }
   }
   if(motion) {
    if(liveFrames<10||(level.equals("level-01")&&seam==0))
      throw new AssertionError(level+" insufficient motion coverage "+liveFrames+" live "+seam+" warp");
    System.out.printf("%s motion=%d live frames wrap=%d%n",level,liveFrames,seam);
   }
  }
 }
}
