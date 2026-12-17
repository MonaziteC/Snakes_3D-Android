package io.monazite.snakes;
import java.util.*;
public final class OpeningSoftWallScene {
 static int cases, frames, wallFrames, stationaryFrames, impacts, changedWalls,maxDebrisVertices;
 static long sceneHash = 0x9e3779b97f4a7c15L;
 static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 static int[] activeWalls(Game g){
  int[] slots=new int[g.fx.length];int n=0;
  for(int i=0;i<g.fx.length;i++) if(g.fxType[i]==Game.TURN_HOLE && g.fxTime[i]>0) slots[n++]=i;
  return Arrays.copyOf(slots,n);
 }
 static int[] exercise(String level,boolean practice,boolean retry,boolean expectMotion,boolean expectMesh)throws Exception{
  Main m=new Main(); m.begin(Arrays.asList(m.order).indexOf(level),false,practice);
  if(m.game.training||m.game.ending)return null;
  Scene s=new Scene(m);s.onSurfaceChanged(null,1080,2340);
  final Game initial=m.game;
  int frames=0, displayed=0, activeCount=0, impacts=0, cleared=0, openingEpoch=1;
  Game previous=m.game; byte[] last=previous.map.clone();
  for(int i=0;i<(retry?600:135);i++){
   if(retry&&i==140)m.game.die(); // force a real retry, not a synthetic effect
   m.game.advanceEffectClock(.046874f);
   final Game before=m.game;
   final int fxStart=before.fxIdx;
   m.tick();
   Game g=m.game;
   if(previous!=g){openingEpoch++;previous=g;last=g.map.clone();}
   boolean opening=OriginalOpeningMaterial.active(g);
   if(!opening || (retry&&openingEpoch==1)) continue;
   int[] live=activeWalls(g);activeCount+=live.length>0?1:0;
   s.onDrawFrame(null);frames++;
   if(live.length==0){
     sceneHash=Long.rotateLeft(sceneHash,9)^Arrays.hashCode(Arrays.copyOf(s.data,s.count));
     sceneHash=Long.rotateLeft(sceneHash,9)^Arrays.hashCode(Arrays.copyOf(s.lines,s.lineCount));
     sceneHash=Long.rotateLeft(sceneHash,9)^Arrays.hashCode(Arrays.copyOf(s.ribData,s.ribCount));
   }
   if (live.length>0){
    final int drawn=s.count, outline=s.lineCount;
    // Capture the true world buffer at first L35 contact: a mere nonzero
    // triangle count misses a whole burst projected behind the camera.
    float[] impact=level.equals("level-35") && activeCount==1 && expectMesh
            ? Arrays.copyOf(s.data,drawn):null;
    float[] times=new float[live.length];
    for(int n=0;n<live.length;n++){times[n]=g.fxTime[live[n]];g.fxTime[live[n]]=0f;}
    s.onDrawFrame(null);
    check(outline==s.lineCount,"debris changed floor wire geometry");
    if(expectMesh)check(drawn>s.count,"missing wall mesh "+level+" frame "+i);
    else check(drawn==s.count,"wall mesh rendered through original outline branch");
    if(impact!=null) checkImpactInFront(impact,s);
    displayed+=drawn>s.count?1:0; maxDebrisVertices=Math.max(maxDebrisVertices,(drawn-s.count)/6);
    for(int n=0;n<live.length;n++)g.fxTime[live[n]]=times[n];
   }
   int created=0;
   if(before==g){
    for(int n=fxStart;n<g.fxIdx;n++) if(g.fxType[n%g.fx.length]==Game.TURN_HOLE) created++;
   }
   for(int cell=0;cell<g.map.length;cell++){
    if(last[cell]!=g.map[cell]){
      if(last[cell]==1&&g.map[cell]==0)cleared++;
      last[cell]=g.map[cell];
    }
   }
   impacts+=created;
  }
  if(level.equals("level-35")){
   check(impacts==(expectMotion?1:0),"L35 actual impact missing or duplicated in "+(retry?"retry":"initial")+" count="+impacts);
   check(cleared==impacts,"wall removal does not match burst enqueue");
   check(!expectMesh||displayed==activeCount&&displayed>0,"L35 active frames missing");
  }
  return new int[]{frames,displayed,activeCount,impacts,cleared};
 }
 static void checkImpactInFront(float[] withBurst,Scene without) {
  int start=0;
  while(start<without.count && withBurst[start]==without.data[start]) start++;
  start-=start%6;
  final int added=withBurst.length-without.count;
  check(added>0 && added%18==0,"invalid inserted triangles");
  for(int i=start;i<without.count;i++)
   check(withBurst[i+added]==without.data[i],"non-burst world geometry changed");
  final float[] m=without.vp;
  boolean inside=false;
  for(int i=start;i<start+added;i+=6) {
   float x=withBurst[i], y=withBurst[i+1], z=withBurst[i+2];
   float w=m[3]*x+m[7]*y+m[11]*z+m[15];
   float a=m[0]*x+m[4]*y+m[8]*z+m[12];
   float b=m[1]*x+m[5]*y+m[9]*z+m[13];
   float c=m[2]*x+m[6]*y+m[10]*z+m[14];
   inside |= w>0 && Math.abs(a)<w && Math.abs(b)<w && Math.abs(c)<w;
  }
  check(inside,"L35 wall fragments all outside opening viewport or behind camera");
 }
 public static void main(String[] args)throws Exception{
  List<String> flags=Arrays.asList(args);
  boolean motion=!flags.contains("--old-motion");
  boolean mesh=motion&&!flags.contains("--old-renderer");
  final Main m=new Main();
  for(String level:m.order){
   for(boolean practice:new boolean[]{false,true}){
    int[] r=exercise(level,practice,false,motion,mesh);
    if(r==null)continue;
    cases++;frames+=r[0];wallFrames+=r[1];stationaryFrames+=r[0]-r[2]; impacts+=r[3];changedWalls+=r[4];
    if(r[3]>0||level.equals("level-35")) System.out.printf("%s / %s %s%n",level,practice? "select":"story",Arrays.toString(r));
   }
  }
  System.out.printf("SWEEP cases=%d openingFrames=%d effectFrames=%d noWallFrames=%d created=%d cleared=%d noFXdigest=%016x maxDebrisVertices=%d%n",
       cases,frames,wallFrames,stationaryFrames,impacts,changedWalls,sceneHash,maxDebrisVertices);
  for(boolean practice:new boolean[]{false,true})
   System.out.printf("RETRY level-35 %s %s%n",practice? "select":"story",Arrays.toString(exercise("level-35",practice,true,motion,mesh)));
 }
}
