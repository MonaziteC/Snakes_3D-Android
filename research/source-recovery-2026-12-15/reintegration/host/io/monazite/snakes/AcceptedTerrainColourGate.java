package io.monazite.snakes;
import java.io.*;
import java.nio.file.*;
import java.lang.reflect.*;
import java.util.*;
final class AcceptedTerrainColourGate {
 static float eps=0.00002f;
 static void near(float a,float b,String msg){if(Math.abs(a-b)>eps)throw new AssertionError(msg+": "+a+" != "+b);}
 static Main activity()throws Exception{
   Field u=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");u.setAccessible(true);
   return (Main)((sun.misc.Unsafe)u.get(null)).allocateInstance(Main.class);
 }
 static Method method(String n,Class<?>... x)throws Exception{Method m=Scene.class.getDeclaredMethod(n,x);m.setAccessible(true);return m;}
 static Field field(String n)throws Exception{Field f=Scene.class.getDeclaredField(n);f.setAccessible(true);return f;}
 public static void main(String[] args)throws Exception {
   Method begin=method("beginSharedTerrainFade",Game.class,int.class,int.class,int.class,float.class);
   Method cell=method("setSharedTerrainCell",float.class,float.class,int.class,int.class,float.class);
   Field cache=field("cacheOrdinaryFloor");
   Field live=field("terrainEdgeFade");
   int checked=0,cacheChecks=0;
   for(String name:new String[]{"level-01","level-02","level-03","level-04","level-05","level-07","level-15","level-20","level-26","level-35"})
   for(int radius:new int[]{14,21}){
     Path assets=Paths.get(args[0]);
     Game g;
     try(InputStream map=Files.newInputStream(assets.resolve("maps").resolve(name));
         InputStream script=Files.newInputStream(assets.resolve("original").resolve(name+".lsc"))){
       g=new Game(map,script,name,id->{},new Random(0));
     }
     g.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(assets.resolve("original").resolve(name+".dat")));
     g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
     g.runtimeCamera.beginPlayGeometry(g,g.frac,false);
     Main m=activity();m.screen=Main.PLAY;
     Scene s=new Scene(m);s.original=g.runtimeCamera;s.renderedGame=g;s.nativeFaceWorld=true;s.nativeTerrainPass=true;
     s.activeFace=s.drawFace=g.face(g.head);s.curve=new BoardGeometry.Curve(g.rawMode,g.n,s.activeFace,1024);
     int mid=g.n/2;float row=g.gridRowSpacing();boolean hex=g.dirs==6;
     begin.invoke(s,g,radius,mid,mid,row);
     if(!live.getBoolean(s))throw new AssertionError("PLAY fade disabled "+name);
     int edge=radius;
     if(s.original.terrain.mode==2)edge=Math.min(edge,(g.n-1)/2);
     if(s.boundedBoard()||s.curve.curved()||g.edgeMode())edge=Math.min(edge,g.n-1-mid);
     for(int dx:new int[]{0,edge-2,edge-1,edge}) {
       float cx=dx+.19f, cz=-.12f;
       cell.invoke(s,cx,cz,dx,0,row);
       for(float inset:new float[]{-.5f,0,.5f}) {
         float x=cx+inset,z=cz;
         s.count=s.lineCount=0;
         s.v(x,0,z,0xffffff,1f);s.lineV(x,0,z);
         float expected=Math.max(0f,Math.min(1f,((edge+.5f)-(dx+inset))/3f));
         expected=expected*expected*(3f-2f*expected);
         near(s.data[3],expected,name+" filled");
         near(s.lines[3]/(8f/15),expected,name+" wire");
         checked++;
       }
       cache.setBoolean(s,false);s.count=0;s.ordinaryTerrainFloor(cx,cz,0xffffff,hex);
       float[] plain=Arrays.copyOf(s.data,s.count);
       cache.setBoolean(s,true);s.count=0;s.ordinaryTerrainFloor(cx,cz,0xffffff,hex);
       if(s.count!=plain.length)throw new AssertionError("cache topology "+name);
       for(int i=0;i<s.count;i++)near(s.data[i],plain[i],name+" cached vs uncached");
       cacheChecks++;
     }
     for(int screen:new int[]{Main.SELECT,Main.INTRO,Main.MENU,Main.PAUSE}){
       m.screen=screen;
       begin.invoke(s,g,radius,mid,mid,row);
       if(live.getBoolean(s))throw new AssertionError("non-PLAY scope "+name);
       s.count=s.lineCount=0;
       s.v(edge+.5f,0,0,0xffffff,1f);s.lineV(edge+.5f,0,0);
       near(s.data[3],1f,"nonplay fill");
       near(s.lines[3],8f/15,"nonplay wire");
     }
   }
   System.out.println("ACCEPTED_TERRAIN_COLOUR_PASS samples="+checked+" cached="+cacheChecks+" 10 authored maps, both radii, four excluded modes");
 }
}
