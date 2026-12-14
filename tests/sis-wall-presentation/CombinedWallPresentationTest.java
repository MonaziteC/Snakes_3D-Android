package io.monazite.snakes;

import java.nio.file.*;
import java.util.*;

final class CombinedWallPresentationTest {
 static final long P=OriginalWorldClock.PERIOD_NS;
 static void yes(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 record Frame(int head,int previous,int heading,int q,int units,int fracBits,int[] camera,int[][] samples){}
 static List<Frame> trace(Path p,String n,boolean unique,int switches)throws Exception{
  ArrayList<String> sounds=new ArrayList<>();
  Game g=WallHeadGeometryTraceTest.game(p,n,sounds);
  int[] cc=WallHeadGeometryTraceTest.cases(g,unique);
  g.wait=false;g.launching=false;g.fill=false;g.shield=0;g.invulnerable=0;g.head=g.body[0]=cc[0];g.body[1]=cc[2];
  g.heading=cc[1];g.angle=g.heading*g.stepAngle();g.currentQ=4096;g.targetQ=g.neutral;g.frac=.875f;
  g.length=2;g.goal=7;g.units=24;g.energy=24;
  RuntimeCamera c=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
  for(int k=0;k<134;k++)c.advanceWorldCamera(g,0);
  OriginalSegmentPresentation present=new OriginalSegmentPresentation();
  int marker=g.next(g.head,g.heading);
  List<Frame> frames=new ArrayList<>();
  for(int tick=0;tick<9;tick++) {
   g.stepRound(WallHeadGeometryTraceTest.ROUND,0,false);
   if(tick==0){
     yes(g.currentQ==2048&&g.units==8&&sounds.contains("solid_wall4_2"),"not actual wall");
     yes(OriginalSegmentPresentation.eligible(g),"real hard wall didn't open flat gate");
     if(switches==3){
       System.out.printf("%s contact=(%d,%d,%d) wall=(%d,%d) heading %d→%d%n",n,
          g.gridX(cc[0]),g.gridZ(cc[0]),g.face(cc[0]),g.gridX(marker),g.gridZ(marker),cc[1],g.heading);
       OriginalSegmentPresentation guards=new OriginalSegmentPresentation();
       float pose=guards.sample(g,P/2);
       yes(guards.sample(g,-1)==pose,"pause does not freeze shown phase");
       g.flip=.25f;yes(guards.sample(g,P)==g.frac,"flip leaked extrapolation");g.flip=0;
       int saved=g.presentationHardWallTick;g.presentationHardWallTick=-100;
       yes(guards.sample(g,P)==g.frac,"wall-free/reset leaked extrapolation");g.presentationHardWallTick=saved;
       int face=g.face(g.head),prev0=g.body[1];
       g.body[1]=g.coordinate(g.gridX(prev0),g.gridZ(prev0),1-face);
       yes(!OriginalSegmentPresentation.eligible(g),"cross-face leg ungated");g.body[1]=prev0;
       g.wait=true;yes(guards.sample(g,P)==g.frac,"waiting/resurrection leaked extrapolation");g.wait=false;
     }
   }
   int head=g.head,prev=g.body[1],heading=g.heading,q=g.currentQ,units=g.units;float f=g.frac;
   int[][] samples=new int[4][9];float last=f;
   for(int sub=0;sub<4;sub++){
    g.advanceVisual(WallHeadGeometryTraceTest.ROUND/4);c.update(g,WallHeadGeometryTraceTest.ROUND/4,0,(switches&1)!=0);
    float tf=(switches&2)==0?f:present.sample(g,(sub+1)*P/4);
    yes(tf>=last&&tf<1,"presentation crossed leg/end");
    last=tf;
    c.beginGeometry(g,tf);
    float x=RuntimeCamera.headX(g,tf),z=RuntimeCamera.headZ(g,tf);
    double[] tile=WallHeadGeometryTraceTest.glPixel(c,g,g.x(marker)-x,0,g.z(marker)-z);
    c.beginGeometry(g,tf);
    double[] snake=WallHeadGeometryTraceTest.headGeometry(g,c,tf);
    for(int j=0;j<6;j++)samples[sub][j]=(int)Math.round(snake[j]*1000);
    for(int j=0;j<2;j++)samples[sub][6+j]=(int)Math.round(tile[j]*1000);
    samples[sub][8]=Float.floatToRawIntBits(tf);
   }
   yes(g.head==head&&g.body[1]==prev&&g.heading==heading&&g.currentQ==q&&g.units==units&&g.frac==f,"render changes Game");
   frames.add(new Frame(head,prev,heading,q,units,Float.floatToRawIntBits(f),c.chain.final48.clone(),samples));
  }
  return frames;
 }
 static void compare(Path p,String n,boolean unique)throws Exception{
  List<Frame> a=trace(p,n,unique,0),y=trace(p,n,unique,1),x=trace(p,n,unique,2),b=trace(p,n,unique,3);
  for(int t=0;t<9;t++){
   Frame base=a.get(t),overlay=b.get(t);
   for(Frame f:new Frame[]{x.get(t),y.get(t),overlay}){
    yes(base.head==f.head&&base.previous==f.previous&&base.heading==f.heading
     &&base.q==f.q&&base.units==f.units&&base.fracBits==f.fracBits&&Arrays.equals(base.camera,f.camera),"native authoritative mismatch");
    for(int k=0;k<2;k++)yes(base.samples[3][k]==f.samples[3][k],"head nose tick-end changed");
   }
   for(int j=0;j<4;j++){
    yes(y.get(t).samples[j][0]==overlay.samples[j][0]&&y.get(t).samples[j][1]==overlay.samples[j][1],"position re-applied to nose");
   }
   if(t>0&&overlay.head==b.get(t-1).head)
    yes(Float.intBitsToFloat(b.get(t-1).samples[3][8])<=Float.intBitsToFloat(overlay.fracBits),"authoritative pose retreats");
  }
  int[][] orig=a.get(0).samples,z=b.get(0).samples,onlyYaw=y.get(0).samples,onlyX=x.get(0).samples;
  yes(orig[3][0]>orig[2][0],"expected known original nose rebound");
  for(int i=1;i<4;i++){
   yes(z[i][0]<=z[i-1][0],"first contact nose reversed");
   yes(z[i][6]>z[i-1][6],"first contact tile stalls/reverses in X");
  }
  for(int i=0;i<4;i++)System.out.printf(Locale.ROOT,"%s.%d nose base/yaw/both %.3f %.3f %.3f tile X base/pos/yaw/both %.3f %.3f %.3f %.3f ring2=(%.3f,%.3f)%n",
   n,i,orig[i][0]*.001,onlyYaw[i][0]*.001,z[i][0]*.001,orig[i][6]*.001,onlyX[i][6]*.001,onlyYaw[i][6]*.001,z[i][6]*.001,z[i][4]*.001,z[i][5]*.001);
 }
 static void curveIsNotFlat(Path p)throws Exception{
  int tested=0;double maxHeadDrift=0,maxFixedTileDrift=0;
  for(int face=0;face<2;face++)for(int x:new int[]{4,16,28})for(int d:new int[]{0,1,4}){
   Game g=WallHeadGeometryTraceTest.game(p,"level-20",new ArrayList<>());
   yes(g.rawMode==7&&g.dirs==6,"should be original L20 convex hex");
   int start=g.coordinate(x,24,face),end=g.edgeProjectedNext(start,d,d);
   if(g.wall(start)||g.gap(start)||!g.onMap(end)||g.face(end)!=face||g.wall(end)||g.gap(end))continue;
   g.wait=false;g.fill=false;g.launching=false;g.head=g.body[0]=start;g.length=1;g.goal=2;g.heading=d;g.angle=d*g.stepAngle();
   g.move();yes(g.head==end,"actual L20 movement");g.frac=.30f;
   RuntimeCamera c=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
   for(int k=0;k<134;k++)c.advanceWorldCamera(g,0);
   yes(!OriginalSegmentPresentation.eligible(g)&&new OriginalSegmentPresentation().sample(g,P)==g.frac,"L20 must not use flat predictor");
   float[] vp=new float[16],view=new float[16];c.matrices(.75f,vp,view);
   double[][] center=new double[2][],fixed=new double[2][];
   for(int j=0;j<2;j++){
    float f=j==0?.30f:.55f;
    c.beginGeometry(g,f);float[] pos=new float[3];
    c.beginCell(0,0);c.world(g,0,RuntimeCamera.bodyY(g)/8192f,0,pos);c.endCell();
    center[j]=WallHeadGeometryTraceTest.projected(vp,pos,0);
    int tile=g.coordinate(x,25,face);
    float dx=g.x(tile)-RuntimeCamera.headX(g,f),dz=g.z(tile)-RuntimeCamera.headZ(g,f);
    c.beginCell(dx,dz);c.world(g,dx,0,dz,pos);c.endCell();
    fixed[j]=WallHeadGeometryTraceTest.projected(vp,pos,0);
   }
   double drift=Math.hypot(center[1][0]-center[0][0],center[1][1]-center[0][1]);
   double tileDrift=Math.hypot(fixed[1][0]-fixed[0][0],fixed[1][1]-fixed[0][1]);
   yes(Double.isFinite(drift)&&Double.isFinite(tileDrift),"real camera projection");maxHeadDrift=Math.max(maxHeadDrift,drift);
   maxFixedTileDrift=Math.max(maxFixedTileDrift,tileDrift);
   tested++;
  }
  yes(tested>=12&&maxHeadDrift>1&&maxFixedTileDrift<.1,"flat-only presentation has curve discriminator");
  System.out.printf(Locale.ROOT,"L20 convex: %d real moves both faces; forcing geometry only shifts nose anchor %.3f px, fixed cell drift %.3f px%n",tested,maxHeadDrift,maxFixedTileDrift);
 }
 static void hardWallScope(Path p,String name,int expectedMode,boolean forbid)throws Exception{
  ArrayList<String> cues=new ArrayList<>();
  Game g=WallHeadGeometryTraceTest.game(p,name,cues);
  int from=-1,dir=-1,prev=-1;
  for(int row=2;row<g.n-2&&from<0;row++)for(int col=2;col<g.n-2&&from<0;col++)for(int h=0;h<g.dirs&&from<0;h++){
   int cell=g.coordinate(col,row,1),wall=g.edgeMode()?g.edgeProjectedNext(cell,h,h):g.next(cell,h);
   if(g.wall(cell)||g.gap(cell)||!g.solid(wall))continue;
   int prior=g.next(cell,(h+g.dirs/2)%g.dirs);
   if(g.wall(prior)||g.gap(prior))continue;
   from=cell;dir=h;prev=prior;
  }
  yes(from>=0,"no authored hard wall in "+name);
  g.wait=false;g.launching=false;g.fill=false;g.shield=0;g.invulnerable=0;
  g.head=g.body[0]=from;g.body[1]=prev;g.length=2;g.goal=7;g.heading=dir;
  g.angle=dir*g.stepAngle();g.units=24;g.currentQ=4096;g.frac=.875f;
  RuntimeCamera camera=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
  for(int i=0;i<134;i++)camera.advanceWorldCamera(g,0);
  yes(camera.chain.camera.mode==expectedMode,"unexpected AUTO camera in "+name);
  g.stepRound(WallHeadGeometryTraceTest.ROUND,0,false);
  yes(cues.contains("solid_wall4_2")&&g.currentQ==2048,"must exercise a real hard wall in "+name);
  float priorFrac=g.frac;int priorHead=g.head;int priorHeading=g.heading;
  boolean active=OriginalSegmentPresentation.eligible(g);
  float shown=new OriginalSegmentPresentation().sample(g,P);
  if(forbid)yes(!active&&shown==priorFrac,"flat chase-only patch escaped scope in "+name);
  yes(shown>=priorFrac&&shown<1&&g.frac==priorFrac&&g.head==priorHead&&g.heading==priorHeading,
      "presentation mutated or crossed the authored move "+name);
  System.out.printf("%s HARD_WALL_SCOPE PASS mode=%d terrain=%d prediction=%s%n",name,expectedMode,g.rawMode,active);
 }
 public static void main(String[] args)throws Exception {
  Path p=Path.of(args.length==0?"assets":args[0]);if(!Files.isDirectory(p.resolve("maps")))p=p.resolve("assets");
  compare(p,"level-01",true);compare(p,"level-03",false);curveIsNotFlat(p);
  hardWallScope(p,"level-18_boss3",6,false);hardWallScope(p,"level-26",6,true);
 }
}