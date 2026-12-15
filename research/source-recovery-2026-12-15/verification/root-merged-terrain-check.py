
import sys, subprocess, difflib,hashlib
def replace(s,a,b):
 if s.count(a)!=1:raise ValueError((s.count(a),a))
 return s.replace(a,b,1)
def terrain(s):
 s=replace(s,"  private float terrainFadeRadius, terrainFadeRow;\n",'''  private float terrainFadeRadius, terrainFadeRow;
  private boolean terrainEdgeFade;
  private float terrainEdgeMinX, terrainEdgeMaxX, terrainEdgeMinZ, terrainEdgeMaxZ;
  private float terrainEdgeCellX, terrainEdgeCellZ, terrainEdgeInvRow;

  // The window uses the same chart, unique wrapping range and physical bounds
  // as the terrain loop. Fade into its last three cells rather than cutting
  // colour off several cells before the old wire window.
  private void beginTerrainEdgeFade(Game g,int radius,int hx,int hz,float row,boolean hex) {
    int lo=-radius,hi=radius;
    if(original.terrain.mode==2){lo=max(lo,-(g.n/2));hi=min(hi,(g.n-1)/2);}
    boolean clipX=boundedBoard()||curve.curved()||g.edgeMode();
    boolean clipZ=boundedBoard()||g.edgeMode();
    float rimZ=hex?BoardGeometry.halfWorld(BoardGeometry.HEX_RIM[5])/row:.5f;
    terrainEdgeMinX=(clipX?max(lo,-hx):lo)-.5f;
    terrainEdgeMaxX=(clipX?min(hi,g.n-1-hx):hi)+.5f;
    terrainEdgeMinZ=(clipZ?max(lo,-hz):lo)-rimZ;
    terrainEdgeMaxZ=(clipZ?min(hi,g.n-1-hz):hi)+rimZ;
    terrainEdgeInvRow=1f/row;
    terrainEdgeFade=true;
  }

  private float terrainEdgeLight(float x,float z) {
    // Undo only this cell's interpolation & row stagger, not its projection.
    x-=terrainEdgeCellX;
    z=(z-terrainEdgeCellZ)*terrainEdgeInvRow;
    float room=min(min(x-terrainEdgeMinX,terrainEdgeMaxX-x),
        min(z-terrainEdgeMinZ,terrainEdgeMaxZ-z));
    float t=max(0f,min(1f,room/3f));
    return t*t*(3f-2f*t);
  }
''')
 s=replace(s,"    if(terrainFadeRadius>0)l*=SisPresentationMath.fade(x,z,terrainFadeRow,terrainFadeRadius);\n","    if(terrainEdgeFade)l*=terrainEdgeLight(x,z);\n    else if(terrainFadeRadius>0)l*=SisPresentationMath.fade(x,z,terrainFadeRow,terrainFadeRadius);\n")
 s=replace(s,"    float c=(8f/15)*SisPresentationMath.fade(x,z,terrainFadeRow,terrainFadeRadius);lines[lineCount++]=c;lines[lineCount++]=c;lines[lineCount++]=c;\n","    float c=(8f/15)*(terrainEdgeFade?terrainEdgeLight(x,z):SisPresentationMath.fade(x,z,terrainFadeRow,terrainFadeRadius));\n    lines[lineCount++]=c;lines[lineCount++]=c;lines[lineCount++]=c;\n")
 s=replace(s,"    // Fade world colors before the player pass, without changing geometry,\n    // simulation, camera, depth fog, or the existing cutoff.\n    final boolean fadeTerrain=","    // Leave the pre-existing object/FX fade alone; terrain has its own shared edge.\n    final boolean fadeObjects=")
 s=replace(s,"    terrainFadeRadius=fadeTerrain?radius:0;terrainFadeRow=row;\n","    terrainFadeRadius=fadeObjects?radius:0;terrainFadeRow=row;\n")
 s=replace(s,"    if(TerrainChart.paintsTerrainLayer(layer,original!=null)){\n    nativeTerrainPass=original!=null;\n","    if(TerrainChart.paintsTerrainLayer(layer,original!=null)){\n    nativeTerrainPass=original!=null;\n    if(host.screen==Main.PLAY&&!g.training&&original!=null)\n      beginTerrainEdgeFade(g,radius,hx,hz,row,hex);\n")
 s=replace(s,"        // Plain CLevel terrain uses an opaque dark outer ring and a bright inset.\n","        if(terrainEdgeFade){terrainEdgeCellX=x-dx;terrainEdgeCellZ=z-dz*row;}\n        // Plain CLevel terrain uses an opaque dark outer ring and a bright inset.\n")
 s=replace(s,"    nativeTerrainPass=false;\n    }\n    terrainWire=false;\n","    terrainEdgeFade=false;\n    nativeTerrainPass=false;\n    }\n    terrainWire=false;\n")
 return s

java="\npackage io.monazite.snakes;\nimport java.io.*;\nimport java.nio.file.*;\nimport java.util.*;\nfinal class TerrainDistanceHostCheck {\n  static final class Vertex {\n    final int point,dx,dz,kind;\n    final float x,z,weight;\n    Vertex(int p,int i,int j,int k,float x,float z,float w){\n      point=p;dx=i;dz=j;kind=k;this.x=x;this.z=z;weight=w;\n    }\n    String key(){\n      return point+\":\"+Math.round(10000*x)+\":\"+Math.round(10000*z);\n    }\n  }\n  static final class Frame {\n    final Map<Integer,Integer> cells;\n    final List<Vertex> vertices;\n    final float[] vp,view,draw,lines,objects;\n    final int radius;\n    Frame(Main h,float[] vp0,float[] view0,float[] data,int count,float[] lineData,int lineCount){\n      cells=new LinkedHashMap<>(h.terrainCells); vertices=new ArrayList<>(h.vertices);\n      vp=vp0.clone();view=view0.clone();\n      draw=Arrays.copyOf(data,count);lines=Arrays.copyOf(lineData,lineCount);\n      objects=Arrays.copyOfRange(data,h.terrainEnd,count);\n      radius=h.radius;\n    }\n  }\n  static void check(boolean b,String message){if(!b)throw new AssertionError(message);}\n  static Game game(String name,int camera,boolean settleOpening)throws Exception{\n    try(InputStream m=Files.newInputStream(Paths.get(\"assets/maps\",name));\n        InputStream s=Files.newInputStream(Paths.get(\"assets/original\",name+\".lsc\"))){\n      Game g=new Game(m,s,name,k->{},new Random(17));\n      g.enableOriginalWhitePreview(name);\n      g.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(Paths.get(\"assets/original\",name+\".dat\")));\n      g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,camera);\n      if(settleOpening){\n        for(int t=0;t<133;t++)g.stepRound(1f/Game.HZ,camera,true);\n        check(!g.runtimeCamera.opening(),\"real opening did not settle\");\n      }\n      return g;\n    }\n  }\n  static String level;\n  static Frame frame(Game g,int screen,boolean wire,boolean old)throws Exception{\n    Main h=new Main();h.game=g;h.screen=screen;h.forceWire=wire;h.camera=g.runtimeCamera.selection;\n    if(old){\n      LegacyScene s=new LegacyScene(h);s.onSurfaceChanged(null,1080,2400);s.render(g);\n      return new Frame(h,s.vp,s.view,s.data,s.count,s.lines,s.lineCount);\n    }\n    Scene s=new Scene(h);s.onSurfaceChanged(null,1080,2400);s.render(g);\n    return new Frame(h,s.vp,s.view,s.data,s.count,s.lines,s.lineCount);\n  }\n  static int compareFar(Frame filled,Frame wire,int cutoff) {\n    Map<String,Float> light=new HashMap<>();\n    for(Vertex f:filled.vertices) if(f.kind==0){\n      Float w=light.put(f.key(),f.weight);\n      if(w!=null)check(Math.abs(w-f.weight)<3e-5,level+\" duplicate filled weights differ\");\n    }\n    int same=0;\n    for(Vertex w:wire.vertices) if(w.kind==1&&Math.max(Math.abs(w.dx),Math.abs(w.dz))>=cutoff&&light.containsKey(w.key())){\n      float f=light.get(w.key());\n      check(Math.abs(f-w.weight)<3e-5,level+\" unmatched far weight: \"+f+\"/\"+w.weight);\n      if(f>.025f&&f<.98f) same++;\n    }\n    return same;\n  }\n  static void pair(String name,int camera,boolean extended)throws Exception{\n    level=name;\n    Game g=game(name,camera,true);\n    Frame oldF=frame(g,Main.PLAY,false,true),oldW=frame(g,Main.PLAY,true,true);\n    Frame fill=frame(g,Main.PLAY,false,false),wire=frame(g,Main.PLAY,true,false);\n    check(Arrays.equals(fill.vp,wire.vp)&&Arrays.equals(fill.view,wire.view),\"not same camera \"+name);\n    check(Arrays.equals(fill.vp,oldF.vp)&&Arrays.equals(wire.vp,oldW.vp),\"camera changed \"+name);\n    check(fill.cells.equals(wire.cells)&&fill.cells.equals(oldF.cells)&&wire.cells.equals(oldW.cells),\"scan/hole changed \"+name);\n    check(fill.draw.length==oldF.draw.length&&wire.lines.length==oldW.lines.length,\"vertex count changed \"+name);\n    for(int i=0;i<fill.draw.length;i+=6)for(int j=0;j<3;j++)check(fill.draw[i+j]==oldF.draw[i+j],\"triangle moved \"+name);\n    for(int i=0;i<wire.lines.length;i+=6)for(int j=0;j<3;j++)check(wire.lines[i+j]==oldW.lines[i+j],\"line moved \"+name);\n    check(Arrays.equals(fill.objects,oldF.objects)&&Arrays.equals(wire.objects,oldW.objects),\"nonterrain geometry/color changed \"+name);\n    if(camera==1)check(fill.radius==21,\"overhead bound not exercised\");\n    int arm=Math.min(fill.radius,g.n/2);\n    int far=compareFar(fill,wire,(int)Math.ceil(arm*.75));\n    check(far>0,\"no paired partial gradient \"+name);\n    int fade0=0,fadeMid=0,fade1=0,revived=0;\n    Map<String,Float> prior=new HashMap<>();\n    for(Vertex w:oldF.vertices)prior.put(w.key(),w.weight);\n    for(Vertex v:fill.vertices) if(v.kind==0) {\n      if(v.weight<1e-5)fade0++;\n      else if(v.weight<.9999f)fadeMid++;\n      else fade1++;\n      Float z=prior.get(v.key());\n      if(z!=null&&z<1e-5&&v.weight>.025f)revived++;\n    }\n    if(extended)check(revived>0,\"did not extend beyond old colour cutoff \"+name);\n    check(fade1>0&&fade0>0&&fadeMid>0,\"edge or core gradient absent \"+name+\" \"+fade0+\"/\"+fadeMid+\"/\"+fade1);\n    System.out.printf(\"%s n%d dirs%d raw%d radius%d cells%d same_far%d dark%d graded%d full%d recovered_color%d%n\",\n       name,g.n,g.dirs,g.rawMode,fill.radius,fill.cells.size(),far,fade0,fadeMid,fade1,revived);\n    if(name.equals(\"level-03\")||name.equals(\"level-26\")||name.equals(\"level-35\")){\n      for(int screen:new int[]{Main.SELECT,Main.INTRO,Main.MENU,Main.PAUSE}){\n        Frame a=frame(g,screen,false,true),b=frame(g,screen,false,false);\n        check(a.cells.equals(b.cells)&&Arrays.equals(a.draw,b.draw)&&Arrays.equals(a.lines,b.lines)&&Arrays.equals(a.vp,b.vp),\n               \"non-PLAY capture changed \"+name+\" \"+screen);\n      }\n      System.out.println(name+\" SELECT/INTRO/MENU/PAUSE full buffers equal\");\n    }\n  }\n  static void nativeOutlineStates()throws Exception{\n    level=\"level-26\";\n    Game opening=game(level,0,false);\n    check(opening.runtimeCamera.opening()&&opening.runtimeCamera.introTerrainFlag(),\"expected natural intro wire\");\n    Frame a=frame(opening,Main.PLAY,false,false),b=frame(opening,Main.PLAY,false,true);\n    check(a.lines.length>0&&a.lines.length==b.lines.length&&a.cells.equals(b.cells)&&Arrays.equals(a.vp,b.vp),\"opening wire disappeared or camera changed\");\n    check(a.vertices.stream().anyMatch(v->v.kind==1&&v.weight>.025f&&v.weight<.98f),\"natural opening never fades\");\n    Game win=game(level,0,true);win.ordinaryCompletionEnabled=true;\n    // The real state machine is exercised after a controlled victory predicate.\n    win.progress=win.target;win.checkCompletion();\n    for(int t=0;t<65;t++)win.stepRound(1f/Game.HZ,0,true);\n    check(win.completionScene.fieldFilter(),\"expected natural P2 wire flag\");\n    a=frame(win,Main.PLAY,false,false);b=frame(win,Main.PLAY,false,true);\n    check(a.lines.length>0&&a.lines.length==b.lines.length&&a.cells.equals(b.cells)&&Arrays.equals(a.vp,b.vp),\"P2 wire disappeared or camera changed\");\n    check(a.vertices.stream().anyMatch(v->v.kind==1&&v.weight>.025f&&v.weight<.98f),\"native P2 never fades\");\n    System.out.println(\"Unforced intro and actual completion-P2 outline flags PASS\");\n  }\n  public static void main(String[] unused)throws Exception{\n    for(String n:new String[]{\"level-01\",\"level-02\",\"level-03\",\"level-04\",\"level-05\",\"level-07\",\"level-20\",\"level-15\",\"level-26\",\"level-35\"})\n      pair(n,0,n.equals(\"level-26\"));\n    pair(\"level-26\",1,true);\n    nativeOutlineStates();\n    System.out.println(\"TERRAIN_WINDOW_ACTUAL_SCENE_PASS same-camera wire/color, authored maps, saved outer core, nonterrain and non-PLAY parity\");\n  }\n}\n"

import os,pathlib,re
P=pathlib.Path
root=P(sys.argv[1]).resolve()
base="9026f0c55d8ac2eea37d3be630a1fe7d58fc58f1"
pkg="io.monazite.snakes."
xp="src/io/monazite/snakes/"
def at(path):return subprocess.check_output(["git","-C",str(root),"show",base+":"+path]).decode()
old=at(xp+"Scene.java")
candidate=terrain(old)
patch=''.join(difflib.unified_diff(old.splitlines(True),candidate.splitlines(True),"a/"+xp+"Scene.java","b/"+xp+"Scene.java"))
print("TERRAIN_PATCH",len(patch.encode()),hashlib.sha256(patch.encode()).hexdigest(),flush=True)
if os.environ.get("DIFF_ONLY"):
 print("===PATCH===")
 print(patch,end='')
 raise SystemExit(0)
def instrument(s,previous):
 s=replace(s,"    final boolean wireBoard=!selectionPreview&&original!=null",
             "    final boolean wireBoard=host.forceWire||!selectionPreview&&original!=null")
 s=replace(s,"    int hx = g.gridX(boardOrigin), hz = g.gridZ(boardOrigin);",
             "    host.radius=radius;\n    int hx = g.gridX(boardOrigin), hz = g.gridZ(boardOrigin);")
 s=replace(s,"        if(original!=null)original.beginCell(x,z);\n        if(t==2||t==3)",
             "        host.enter(p,dx,dz);\n        if(original!=null)original.beginCell(x,z);\n        if(t==2||t==3)")
 s=replace(s,"        if(original!=null)original.endCell();\n      }\n","        if(original!=null)original.endCell();\n        host.leave(count);\n      }\n")
 s=replace(s,"  void v(float x, float y, float z, int c, float l) {\n","  void v(float x, float y, float z, int c, float l) {\n    float unshaded=l;\n")
 s=replace(s,"    emitWorld(projected[0],projected[1],projected[2],c,l);\n","    emitWorld(projected[0],projected[1],projected[2],c,l);\n    if(unshaded>0)host.vertex(0,x,z,l/unshaded);\n")
 if previous:s=replace(s,"float c=(8f/15)*SisPresentationMath.fade(x,z,terrainFadeRow,terrainFadeRadius);lines","float c=(8f/15)*SisPresentationMath.fade(x,z,terrainFadeRow,terrainFadeRadius);host.vertex(1,x,z,c/(8f/15));lines")
 else:s=replace(s,"    lines[lineCount++]=c;lines[lineCount++]=c;lines[lineCount++]=c;\n","    host.vertex(1,x,z,c/(8f/15));\n    lines[lineCount++]=c;lines[lineCount++]=c;lines[lineCount++]=c;\n")
 if previous:
    s=s.replace("final class Scene implements","final class LegacyScene implements").replace("  Scene(Main m)","  LegacyScene(Main m)")
 return s
stubs=at("verification/select-surface/check_scene.py").split("java('io.monazite.snakes.Main'",1)[0]
stubs=stubs[stubs.index("java('android.opengl.GLES20'"):]
files={}
def stub(c,text):files[c]=text
exec(stubs,{"java":stub,"re":re,"state":candidate})
files[pkg+"Main"]="""
package io.monazite.snakes;
final class Main{
 static final int MENU=0,PLAY=1,INTRO=2,PAUSE=3,SELECT=4;
 int screen,camera,frameProbeCase,terrainEnd,radius;
 Game game,frameProbeGame;
 boolean running=true,forceWire,terrain;
 final Hud hud=new Hud();static class Hud {GameViewport viewport=GameViewport.create(1080,2400,0,0,0,0);}
 final java.util.Map<Integer,Integer> terrainCells=new java.util.LinkedHashMap<>();
 final java.util.List<TerrainDistanceHostCheck.Vertex> vertices=new java.util.ArrayList<>();
 int point,dx,dz;
 void enter(int p,int x,int z){point=p;dx=x;dz=z;terrain=true;terrainCells.put(p,(x+128)*257+(z+128));}
 void leave(int count){terrain=false;terrainEnd=count;}
 void vertex(int kind,float x,float z,float v){if(terrain)vertices.add(new TerrainDistanceHostCheck.Vertex(point,dx,dz,kind,x,z,v));}
 long presentationElapsed(Game g){return 0;}
 android.content.res.AssetManager getAssets(){return new android.content.res.AssetManager();}
}
"""
files[pkg+"Scene"]=instrument(candidate,False)
files[pkg+"LegacyScene"]=instrument(old,True)
files[pkg+"TerrainDistanceHostCheck"]=java
paths=subprocess.check_output(["git","-C",str(root),"ls-tree","-r","--name-only",base]).decode().splitlines()
for path in paths:
 if not path.startswith(xp) or not path.endswith(".java"):continue
 n=path[len(xp):-5]
 if n in {"Main","Scene"}:continue
 source=at(path)
 if not re.search(r"^import (?:static )?(android|javax.microedition)|\bMain\.",source,re.M):
    files[pkg+n]=source
launch=at("verification/completion-look/MemLaunch.java")
fds=[]
def fd(s):
 d=os.memfd_create("java");os.write(d,s.encode());fds.append(d)
 return f"/proc/self/fd/{d}"
try:
 cmd=["java","-Xmx320m","-ea","-m","jdk.compiler/com.sun.tools.javac.launcher.Main",fd(launch),pkg+"TerrainDistanceHostCheck",""]
 for n,s in files.items():cmd+=[n,fd(s)]
 r=subprocess.run(cmd,cwd=root,pass_fds=fds)
 raise SystemExit(r.returncode)
finally:
 for d in fds:os.close(d)

