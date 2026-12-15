package io.monazite.snakes;
import java.nio.file.*;
import java.lang.reflect.*;
import java.util.*;
/** All playable campaign maps, plus repeated underside turns on level 20.
 * Bypasses Android GL initialization. No display scheduling or GPU timings are inferred.
 */
public class CampaignFrames {
 static int clipped,checked,index;
 // Rolling state signatures from the same inputs on 5f44e92.
 static final int[] baseline={
    0x46a8c4bc,0x7c44184c,0x4bab8253,0x65ad335b,0xe3aa7988,0x192bad4c,0xfe03a06e,0xdcd01489,
    0x80b0db3a,0x7bf6761a,0xb33e4b6b,0x305b92d0,0xf9ca7fdc,0xd96ec80e,0x73e9f824,0x7d18cb05,
    0xec6ad12,0xf90c8b5f,0x3969583f,0xae9c116a,0xe6f9b738,0x62fd7bef,0xbd387423,0x1d08a8a8,
    0x3dc00eda,0x2af23ad4,0xbb9f1a36,0x996d32bc,0xf4efb677,0xb0cad23c,0x45c7a09a,0xec7c827f,
    0x3d529c6b,0x3f0274df,0xac96e6b1,0x9a165d9e,0xecb79b0a,0x5bc2137d,0x2ffb51bf,0xaf807ac8,
    0xd1c5dee3,0xbd7545be,0x5fa6c3f2,0x354e676,0xc80ac802,0x2a512b48,0xa94400b9,0x6fe0d99c,
    0xf441e3e6,0xd9eee9e5,0xd7b26dec,0x1052314a,0x636986f1,0xd903c63d,0x9d3d45c3,0x3a948cfa,
    0x5c0919f4,0xeeb9ec5b,0xaf329d88,0xa87f1175,0x59525566,0xe2cfcb36,0x20d6b5fb,0x9e248681,
    0x890124c2,0x1b6fe000,0xb415608c,0x13145f45,0xc04e1e37,0xe526027b,0x696bc44b,0x8620eb8f,
    0x4df397c,0x6d6c471,0xc6064e05,0x7d0c00b7,0xd98dc3c9,0x26aeefb3,0x753609ea,0x166bccb5,
    0xbedfcc34,0xdeb7a125,0xf8a78173,0x74fcbbd5,0x784cdec2,0xf1ef6bf,0x784cdec2,0xf1ef6bf,
    0x784cdec2,0xf1ef6bf,0x784cdec2,0xf1ef6bf,0x784cdec2,0xf1ef6bf,
 };
 static void checkTiles(Game g, RuntimeCamera c, float[] m) {
   float[] p=new float[3];
   int[] rim=BoardGeometry.terrainRim(g.dirs==6);
   for(int i=-10;i<=10;i+=2)for(int j=-10;j<=10;j+=2){
     float x=i+.25f,z=j-.125f;
     c.beginCell(x,z);
     checked++;
     if(c.offscreenFloor(g,m,x,z)){
       clipped++;
       int common=15;
       for(int k=0;k<rim.length;k+=2) {
         c.world(g,x+BoardGeometry.halfWorld(rim[k]),0,z+BoardGeometry.halfWorld(rim[k+1]),p);
         float u=m[0]*p[0]+m[4]*p[1]+m[8]*p[2]+m[12];
         float v=m[1]*p[0]+m[5]*p[1]+m[9]*p[2]+m[13];
         float w=m[3]*p[0]+m[7]*p[1]+m[11]*p[2]+m[15];
         common &= (u>w?1:0)|(u< -w?2:0)|(v>w?4:0)|(v< -w?8:0);
       }
       if(common==0)throw new AssertionError("clipped visible rim");
     }
     c.endCell();
   }
 }
 static Method section;
 static Scene scene(Game g) throws Exception {
   Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);
   Scene s=(Scene)((sun.misc.Unsafe)f.get(null)).allocateInstance(Scene.class);
   Field data=Scene.class.getDeclaredField("part");data.setAccessible(true);data.set(s,new float[45]);
   for(String name:new String[]{"snakePartWorld","snakePartBasis","projected"}){
      Field a=Scene.class.getDeclaredField(name);a.setAccessible(true);a.set(s,new float[60]);
   }
   for(String name:new String[]{"rigidSnakeColumns","nativeTerrainPass"}){
      Field a=Scene.class.getDeclaredField(name);a.setAccessible(true);a.setBoolean(s,!name.equals("rigidSnakeColumns") || g.rawMode==7);
   }
   s.renderedGame=g;
   s.original=g.runtimeCamera;s.nativeFaceWorld=true;
   section=Scene.class.getDeclaredMethod("liveSection",Game.class,OriginalLiveOpeningBody.class,int[].class,int.class,int.class);
   section.setAccessible(true);return s;
 }
 static double[] project(float[] m,float[] a,int j){
   double x=a[j],y=a[j+1],z=a[j+2],w=x*m[3]+y*m[7]+z*m[11]+m[15];
   return new double[]{540*(1+(x*m[0]+y*m[4]+z*m[8]+m[12])/w),1205*(1-(x*m[1]+y*m[5]+z*m[9]+m[13])/w)};
 }
 static void run(String level,int sel,int route,int fps)throws Exception{
   Path assets=Paths.get("assets");Game g;
   try(var m=Files.newInputStream(assets.resolve("maps/"+level));var l=Files.newInputStream(assets.resolve("original/"+level+".lsc"))){
    g=new Game(m,l,level,id->{},new Random(9));
   }
   g.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(assets.resolve("original/"+level+".dat")));
   g.ordinaryCompletionEnabled=true;g.enableOriginalWhitePreview(level);
   if(g.bonus){if(g.supportsNativeBonusSettlement())g.enableAuditedBonusSettlement();}
   else if(!g.ending&&!g.training){
     if(level.equals("level-07"))g.enableL07CompletionTrial();
     else if(level.equals("level-26"))g.enableL26HeldTrial();
     else if(g.supportsAuditedMode3Settlement())g.enableAuditedTimedMode3Settlement();
     else if(level.equals("level-01")&&OriginalLiveOpeningBody.supportsAuthoredFlatOpening(g))g.enableAuditedTimedSquareSettlement();
     else if(OriginalLiveOpeningBody.supportsAuthoredFlatOpening(g)||level.equals("level-20"))g.enableNativeOpeningBodyTrial();
   }
   RuntimeCamera c=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,sel);
   for(int tick=0;tick<260&&c.opening();tick++)g.stepRound(1f/Game.HZ,sel,true);

   Scene s=scene(g);
   OriginalLiveOpeningBody.DisplaySample audit=new OriginalLiveOpeningBody.DisplaySample();
   OriginalSegmentPresentation wall=new OriginalSegmentPresentation(true);
   OriginalSegmentPresentation flat=new OriginalSegmentPresentation();
   int ticks=0,hash=17,flips=0,frames=0,held=0,backFrames=0,twists=0,staticFrames=0;
   boolean across=false;
   float[] m=new float[16],v=new float[16],old=new float[16];
   long world=0,hud=0;
   for(long t=0;t<48000000L*(route==0?180:150);t+=1000000000L/fps){
     if(t>=world){
       if(route==1 && (ticks==16||ticks==41||ticks==69||ticks==93))g.turnFromControls(ticks==16||ticks==69?1:-1,0);
       if(route>=2 && (ticks==91||ticks==102||ticks==112||ticks==120))g.turn(route==2?1:-1);
       g.stepRound(1f/Game.HZ,sel,true);ticks++;world+=48000000L;
       hash=31*hash+Objects.hash(g.head,g.heading,g.units,g.score,g.ticks,g.currentQ,g.frac,g.turnEvents);
     }
     if(g.dying()||g.over||g.done||g.respawn!=null)break;
     float dt=(t-hud)*1e-9f;hud=t;g.advanceVisual(dt);c.update(g,dt,sel,true);
     long age=t-world+48000000L;
     OriginalLiveOpeningBody body=g.nativeOpeningBody();
     audit.owner=null;
     if(body!=null)body.sampleDisplay(audit,age);
     boolean special=OriginalSegmentPresentation.curveEligible(g);
     float fraction=(special?wall:flat).sample(g,age);
     c.beginPlayGeometry(g,fraction,true);c.presentCurvedFrame(g,age,special||audit.owner!=null,true);
     c.matrices(RuntimeCamera.worldCanvas(1080f/2410),m,v,audit);
     if(audit.owner!=null)c.alignDisplayBody(audit,m,v);
     s.activeFace=g.face(g.head);s.drawFace=s.activeFace;
     if(age<1000000000L/fps && ticks%7==0)checkTiles(g,c,m);
     boolean same=Arrays.equals(old,m);
     if(same)staticFrames++;
     for(float value:m)if(!Float.isFinite(value))throw new AssertionError("bad projection "+level);
     System.arraycopy(m,0,old,0,16);
     boolean crossing=RuntimeCamera.precedingFace(g)!=s.activeFace ||
        (body!=null&&body.apronRenderRing()!=null&&body.apronRenderRing().active());
     if(crossing&&!across)flips++;
     if(crossing){frames++;if(same)held++;}
     across=crossing;
     if(body!=null && body.auditedSquareRing()==null){
       int last=body.retained()-1;
       boolean back=s.activeFace==0 && !crossing;
       if(back)backFrames++;
       double leftX=0,leftZ=0;
       for(int j=0;j<=last+1;j+=2){
         int k=Math.min(j,last);
         section.invoke(s,g,body,j==0?SnakeMesh.HEAD:SnakeMesh.RING,0,k);
         double x=s.part[3]-s.part[0],z=s.part[5]-s.part[2],len=Math.hypot(x,z);
         if(!(len>.18 && len<.20))throw new AssertionError("bad width "+level+" "+len);
         if(back && j>0 && (leftX*x+leftZ*z)/len<-.96)twists++;
         leftX=x/len;leftZ=z/len;
       }
       section.invoke(s,g,body,SnakeMesh.TAIL,0,last);
       for(float value:s.part)if(!Float.isFinite(value))throw new AssertionError("bad vertices");
     }
   }
   System.out.printf("%s c%d r%d hz%d ticks%d turns%d flip%d held%d/%d still%d back%d reversed%d hash%x%n",level,sel,route,fps,ticks,g.turnEvents,flips,held,frames,staticFrames,backFrames,twists,hash);
   if(hash!=baseline[index++])throw new AssertionError("changed world state "+level);
   if(twists!=0 || (route>=2 && (g.turnEvents<2 || backFrames<10)))
     throw new AssertionError("underside sleeve reversed: "+level);
   if(held!=0)throw new AssertionError("stalled crossing: "+level);
 }
 public static void main(String[] args)throws Exception {
    int count=0;
    for(String level:Files.readAllLines(Paths.get("assets/order"))) {
       if(level.startsWith("intro")||level.equals("level-37"))continue;
       count++;
       for(int route=0;route<=1;route++)run(level,0,route,60);
    }
    for(int sel=0;sel<=4;sel++)for(int route=2;route<=3;route++)run("level-20",sel,route,120);
    if(count!=42 || index!=baseline.length || clipped==0 || clipped>=checked)throw new AssertionError("missing coverage");
    System.out.printf("Verified %d maps and %d/%d rejected tile bounds%n",count,clipped,checked);
 }
}
