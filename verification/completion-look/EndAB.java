package io.monazite.snakes;
import java.io.*;import java.nio.file.*;import java.util.*;import java.lang.reflect.*;
public class EndAB {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static Game stage(String n)throws Exception {
  Game g;try(InputStream b=Files.newInputStream(Paths.get("assets/maps",n));InputStream l=Files.newInputStream(Paths.get("assets/original",n+".lsc"))){g=new Game(b,l,n,s->{},new Random(4));}
  g.ordinaryCompletionEnabled=true;g.enableOriginalWhitePreview(n);g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
  for(int i=0;i<133;i++)g.stepRound(.046874f,0,true);
  return g;
 }
 static void out(String name,Scene sc)throws Exception{
   ByteArrayOutputStream r=new ByteArrayOutputStream();DataOutputStream d=new DataOutputStream(r);
   d.writeInt(sc.count);d.writeInt(sc.lineCount);
   for(float v:sc.vp)d.writeFloat(v);
   for(float v:sc.view)d.writeFloat(v);
   for(int i=0;i<sc.count;i++)d.writeFloat(sc.data[i]);
   for(int i=0;i<sc.lineCount;i++)d.writeFloat(sc.lines[i]);
   System.out.println(name+" "+Base64.getEncoder().encodeToString(r.toByteArray()));
 }
 static void run(String name)throws Exception{
  Game g=stage(name);Main h=new Main();h.screen=Main.PLAY;h.game=g;
  Scene sc=new Scene(h);sc.onSurfaceChanged(null,480,640);
  g.time=19.75f;g.progress=g.target;g.score=1000;g.checkCompletion();
  int score=g.score,head=g.head;
  for(int k=0;k<64;k++)g.stepRound(.046874f,0,true);
  sc.render(g);out(name+"-before",sc);
  g.stepRound(.046874f,0,true);sc.render(g);out(name+"-complete",sc);
  // Compare the same pose/camera matrices and assets with opening flag only.
  OrdinaryCompletionSequence scene=g.completionScene;g.completionScene=null;
  OriginalIntro intro=g.runtimeCamera.chain.intro;Field phase=OriginalIntro.class.getDeclaredField("phase");
  phase.setAccessible(true);phase.setInt(intro,1);
  sc.render(g);out(name+"-opening-same-pose",sc);
  phase.setInt(intro,0);g.completionScene=scene;
  check(head==g.head&&score==g.score&&g.time==19.75f);
 }
 public static void main(String[] x)throws Exception{run("level-03");run("level-20");}
}