package io.monazite.snakes;
import java.nio.file.*;
import java.io.*;
class RuntimeCameraTest {
 public static void main(String[] args)throws Exception{
  int tested=0;
  for(String name:Files.readAllLines(Paths.get("assets/order"))){
   name=name.trim();if(name.isEmpty())continue;
   try(InputStream m=Files.newInputStream(Paths.get("assets/maps",name));InputStream l=Files.newInputStream(Paths.get("assets/original",name+".lsc"))){
    Game g=new Game(m,l,name,id->{});
    int level=OriginalCamera.levelCameraByte(Files.readAllBytes(Paths.get("assets/original",name+".dat")));
    RuntimeCamera c=new RuntimeCamera(g,level,0);
    float[] vp=new float[16],view=new float[16],pos=new float[3];
    assert c.opening()&&c.fill()==0;
    for(int i=0;i<133;i++){c.update(g,1.001f/Game.HZ,0);c.matrices(.6f,vp,view);c.world(g,0,0,0,pos);for(float v:vp)assert Float.isFinite(v);}
    assert !c.opening()&&c.fill()==1;
    for(int i=1;i<=4;i++){c.update(g,1.001f/Game.HZ,i);assert c.chain.camera.mode==RuntimeCamera.MODES[i-1];c.matrices(.6f,vp,view);for(float v:vp)assert Float.isFinite(v);}
    tested++;
   }
  }
  assert tested>0;System.out.println("Runtime camera: "+tested+" maps, opening and four camera modes.");
 }
}
