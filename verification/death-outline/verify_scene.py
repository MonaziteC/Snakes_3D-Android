"""Build real Game and Scene with test-only Android bindings and actual opening methods."""
from pathlib import Path
import subprocess
import sys
import os
P=Path
here=P(__file__).resolve().parent
os.chdir(here.parent.parent)
# Reuse the repo's actual existing Matrix/AssetManager/GL test stubs, unchanged.
stub=(here.parent/"select-surface/check_scene.py").read_text().split("java('io.monazite.snakes.Main'",1)[0]
env={}
exec(compile(stub,"select-surface/check_scene.py","exec"),env)
work=env["work"]
src=env["src"]
actual=(src/"Main.java").read_text()
def method(sig):
 a=actual.index(sig);j=actual.index("{",a);depth=1
 for k in range(j+1,len(actual)):
  depth+=(actual[k]=="{")-(actual[k]=="}")
  if depth==0:return actual[a:k+1]
 raise ValueError(sig)
host='''package io.monazite.snakes;
import static java.lang.Math.*;import java.io.*;import java.nio.file.*;import java.util.*;
final class Main {
 static final int MENU=0,PLAY=1,INTRO=2,PAUSE=3,SELECT=4,END=5,OVER=9;
 int screen=MENU,camera,frameProbeCase,index,chapter,stageScore,stageLives,stageLetters,stageNokia,stageNokiaMask;
 Game frameProbeGame,game;boolean practice,running=true;
 final String[] order; final String[] tracks=new String[8];
 final Hud hud=new Hud();static class Hud{long last;}
 final Prefs prefs=new Prefs();static class Prefs{int getInt(String k,int v){return v;}Prefs edit(){return this;}Prefs remove(String s){return this;}Prefs putBoolean(String s,boolean b){return this;}void apply(){}}
 Main()throws IOException {order=Files.readAllLines(Paths.get("assets/order")).toArray(new String[0]);}
 Game load(String n){
  try(InputStream a=Files.newInputStream(Paths.get("assets/maps",n));InputStream b=Files.newInputStream(Paths.get("assets/original",n+".lsc"))){return new Game(a,b,n,x->{},new Random(7));}catch(IOException e){throw new IllegalStateException(e);}
 }
 void clearInput(){}void stopWorldClock(){}void record(){}void save(){}void tune(String s){}void sound(String s){}
 long presentationElapsed(Game g){return 0;}
 android.content.res.AssetManager getAssets(){return new android.content.res.AssetManager();}
'''
host+=method("  void begin(")+"\n"+method("  void open(")+"\n}"
env["java"]("io.monazite.snakes.Main",host)
exclude={"Main","OriginalSnakeRibConfig","HdHudAtlas","TouchProbe","OriginalHudVectors","HudHanWeights"}
if os.environ.get("BASE_SCENE"):
 env["java"]("io.monazite.snakes.Scene",P(os.environ["BASE_SCENE"]).read_text())
 exclude.add("Scene")
files=[str(p) for p in work.rglob("*.java")]+[str(p) for p in src.glob("*.java")
 if p.stem not in exclude]
out=work/"classes";out.mkdir()
subprocess.run(["java","-m","jdk.compiler/com.sun.tools.javac.Main","-source","8","-target","8","-d",str(out),*files,str(here/"DeathOutlineFrames.java")],check=True)
P("build/frames").mkdir(parents=True,exist_ok=True)
subprocess.run(["java","-ea","-cp",str(out),"io.monazite.snakes.DeathOutlineFrames",*sys.argv[1:]],check=True)
