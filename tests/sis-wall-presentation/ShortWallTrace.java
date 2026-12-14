package io.monazite.snakes;
import java.nio.file.*;import java.io.*;import java.util.*;
public class ShortWallTrace{
 static final float DT=.046874f;
 static class N {int p,h; List<Integer> path;N(int p,int h,List<Integer> a){this.p=p;this.h=h;path=a;}}
 static class Run{Game g;RuntimeCamera c;ArrayList<String> cues=new ArrayList<>();int prev=-1,hits=0;
  Run(String n)throws Exception{Path a=Paths.get("assets");try(InputStream m=Files.newInputStream(a.resolve("maps/"+n));InputStream l=Files.newInputStream(a.resolve("original/"+n+".lsc"))){g=new Game(m,l,n,cues::add,new Random(9));}
   g.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(a.resolve("original/"+n+".dat")));
  }
 }
 static int next(Game g,int p,int d,int h){return g.edgeMode()?g.edgeProjectedNext(p,d,h):g.next(p,d);}
 static boolean plain(Game g,int p,int face){return g.onMap(p)&&g.face(p)==face&&!g.wall(p)&&!g.gap(p)&&g.tile(p)==-1&&g.active(p)==null;}
 static int target(Game g,int p,int h,int rel){return rel==0?h:TouchControls.worldHeading(h,rel,g.face(p),g.dirs);}
 static int substitute(Game g,int p,int d,int h){
  for(int k=1;k<=g.dirs/2;k++){int t=d+k,q=next(g,p,t,h);if(g.wall(q))t=d-k;q=next(g,p,t,h);if(!g.wall(q))return q;}return -1;
 }
 static int[] start(Game g){
  for(int p=0;p<g.area*2;p++)for(int h=0;h<g.dirs;h++){
   int f=g.face(p);if(f!=1||!plain(g,p,f)||!g.solid(next(g,p,h,h)))continue;
   int q=substitute(g,p,h,h), r=next(g,p,Math.floorMod(h+g.dirs/2,g.dirs),h);
   if(plain(g,q,f)&&plain(g,r,f))return new int[]{p,h,r};}
  return null;
 }
 static List<Integer> path(Game g,int mind,boolean wall){
  int f=g.face(g.head);
  ArrayDeque<N> todo=new ArrayDeque<>();HashSet<Long> seen=new HashSet<>();
  todo.add(new N(g.head,g.heading,Collections.emptyList()));
  while(!todo.isEmpty()){
   N a=todo.remove();
   long key=(long)a.p*144+a.h*24+Math.min(a.path.size(),mind);
   if(!seen.add(key)||a.path.size()>18)continue;
   if(!wall&&a.path.size()>=mind)return a.path;
   for(int rel:new int[]{0,1,-1}){
    int d=target(g,a.p,a.h,rel),p=next(g,a.p,d,a.h);
    ArrayList<Integer> path=new ArrayList<>(a.path);path.add(rel);
    if(wall&&a.path.size()>=mind&&g.solid(p)&&plain(g,substitute(g,a.p,d,a.h),f))return path;
    if(plain(g,p,f))todo.add(new N(p,d,path));
   }
  }
  return null;
 }
 static double[] pixel(Game g,RuntimeCamera c,float x,float z,int fixed){return pixel(g,c,x,z,fixed,-1);}
 static double[] pixel(Game g,RuntimeCamera c,float x,float z,int fixed,float phase){
  if(phase<0)c.beginGeometryAt(x,z);else {
   if(!OriginalSegmentPresentation.curveEligible(g))throw new AssertionError("actual paired curve route");
   c.beginCurvedWallGeometry(g,phase);
   if(c.geometryX!=x||c.geometryZ!=z)throw new AssertionError("shared Q12 source");
  }
  float dx=g.dx(fixed,g.head)+g.x(g.head)-x,dz=g.dz(fixed,g.head)+g.z(g.head)-z;
  float[] v=new float[16],view=new float[16],a=new float[3];
  c.beginCell(dx,dz);c.world(g,dx,0,dz,a);c.endCell();c.matrices(.75f,v,view);
  double sx=v[0]*a[0]+v[4]*a[1]+v[8]*a[2]+v[12];
  double sy=v[1]*a[0]+v[5]*a[1]+v[9]*a[2]+v[13];
  double sw=v[3]*a[0]+v[7]*a[1]+v[11]*a[2]+v[15];
  return new double[]{120*(1+sx/sw),160*(1-sy/sw)};
 }
 static void leg(Run r,int rel)throws Exception{
  final Game g=r.g; final int milestone=g.head; if(rel!=0)g.turn(rel);
  for(int t=0;t<20&&g.head==milestone&&!g.dying();t++){
   int before=g.units;
   g.stepRound(DT,r.c.selection,false);r.c.advanceWorldCamera(g,r.c.selection);
   if(g.head!=milestone)r.prev=milestone;
   if(g.length>=2){
    int earlier=g.body[1];float sample=.37f;
    float dx=g.dx(earlier,g.head),dz=g.dz(earlier,g.head);
    if(g.rawMode!=2&&Math.abs(g.x(earlier)-g.x(g.head))>g.n/2f)dx=0;
    if(g.rawMode!=2&&Math.abs(g.z(earlier)-g.z(g.head))>g.n*.4f)dz=0;
    if(Float.floatToRawIntBits(RuntimeCamera.headX(g,sample))!=Float.floatToRawIntBits(g.x(g.head)+dx*(1-sample))
        ||Float.floatToRawIntBits(RuntimeCamera.headZ(g,sample))!=Float.floatToRawIntBits(g.z(g.head)+dz*(1-sample)))throw new AssertionError("longer pose identity");
   }
   if(g.units<before){r.hits++;System.out.printf(" hit %d: %d -> %d len=%d q=%d cell %d -> %d%n",r.hits,before,g.units,g.length,g.currentQ,milestone,g.head);}
  }
  if(g.head==milestone||g.dying())throw new IllegalStateException("stopped at "+g.head+" h="+g.heading+" units="+g.units+" len="+g.length+" dying="+g.dying());
 }
 static void fixture(String n,int selected,boolean baseline)throws Exception{
  Run r=new Run(n); Game g=r.g;
  g.wait=false;g.launching=false;g.launchingGrowth=false;g.fill=false;g.grow=0;
  int[] a=start(g);if(a==null){System.out.println(n+" no first authored walls");return;}
  g.head=g.body[0]=a[0];g.body[1]=a[2];g.heading=a[1];g.angle=g.heading*g.stepAngle();g.length=2;g.units=37;g.energy=37;g.goal=10;g.currentQ=4096;g.frac=.875f;g.invulnerable=0;
  r.c=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,selected);
  for(int i=0;i<134;i++)r.c.advanceWorldCamera(g,r.c.selection);
  leg(r,0);
  for(int i=0;i<2;i++){
   List<Integer> route=path(g,4,true);
   if(route==null){System.out.println(n+" route unsupported");return;}
   for(int q:route)leg(r,q);
  }
  if(g.length!=1||r.hits<3){System.out.printf("%s no cap: units=%d hits=%d%n",n,g.units,r.hits);return;}
  List<Integer> route=path(g,4,false);if(route==null)throw new IllegalStateException("no normal continuation");
  int safe=0;int legacyFlat=0;int trueNonzero=0;double maxTile=0; boolean guarded=baseline&&g.rawMode==7;
  for(int rel:route){
   int prevHead=g.head;leg(r,rel);
   if(g.length!=1)throw new AssertionError("lost short fixture");
   float dx=g.dx(prevHead,g.head),dz=g.dz(prevHead,g.head);
   if(dx==0&&dz==0)throw new AssertionError("fixture not actual movement");
   int fixed=g.head;float legStart=g.frac;
   float rawX=g.x(g.head),rawZ=g.z(g.head);
   double[] old0=pixel(g,r.c,rawX,rawZ,fixed),old1=pixel(g,r.c,rawX,rawZ,fixed);
   if(Math.hypot(old0[0]-old1[0],old0[1]-old1[1])<1e-8)legacyFlat++;
   boolean allowed=RuntimeCamera.shortLeg(g)==prevHead;
   if(allowed==guarded)throw new AssertionError("wrong terrain scope");
   if(!guarded&&RuntimeCamera.geometryPrevious(g)!=prevHead)throw new AssertionError("missing committed predecessor");
   if(!guarded) {
    boolean w=g.wait;g.wait=true;if(RuntimeCamera.shortLeg(g)>=0)throw new AssertionError("wait anchor");g.wait=w;
    float f0=g.flip;g.flip=.1f;if(RuntimeCamera.shortLeg(g)>=0)throw new AssertionError("flip anchor");g.flip=f0;
    int old=g.presentationLegFrom;g.presentationLegFrom=g.coordinate(g.gridX(prevHead),g.gridZ(prevHead),1-g.face(prevHead));
    if(RuntimeCamera.shortLeg(g)>=0)throw new AssertionError("cross face");g.presentationLegFrom=old;
   }
   OriginalSegmentPresentation sample=new OriginalSegmentPresentation(g.rawMode==7);
   float x=RuntimeCamera.headX(g,legStart),z=RuntimeCamera.headZ(g,legStart);
   double[] tc0=pixel(g,r.c,x,z,fixed,g.rawMode==7&&!guarded?legStart:-1);
   for(int sub=1;sub<=4;sub++){
    float f=sample.sample(g,sub*OriginalWorldClock.PERIOD_NS/4);
    if(f<legStart||f>=1||f>OriginalSegmentPresentation.nextLegFloor(legStart,g.currentQ))throw new AssertionError("scope/endpoint");
    float xx=RuntimeCamera.headX(g,f),zz=RuntimeCamera.headZ(g,f);
    double[] tc=pixel(g,r.c,xx,zz,fixed,g.rawMode==7&&!guarded?f:-1);
    if(Math.hypot(tc[0]-tc0[0],tc[1]-tc0[1])>.01)trueNonzero++;
    maxTile=Math.max(maxTile,Math.hypot(tc[0]-tc0[0],tc[1]-tc0[1]));
   }
   if(!guarded) {
    float held=sample.sample(g,-1);
    if(sample.sample(g,-1)!=held)throw new AssertionError("paused pose");
    float prev=sample.sample(g,33333333);
    if(prev<held)throw new AssertionError("render phase rewind");
   }
   if(g.units!=4)throw new AssertionError("not minimum");
   safe++;
  }
  System.out.printf(Locale.ROOT,"%s mode=%d terrain=%d genuineHits=%d length=%d normalLegs=%d oldZero=%d correctedDiagnosticSubframes=%d maxFixedTile=%.3fpx%n",n,r.c.chain.camera.mode,g.rawMode,r.hits,g.length,safe,legacyFlat,trueNonzero,maxTile);
  if(legacyFlat!=safe||safe<4||(guarded?trueNonzero!=0:trueNonzero<safe))throw new AssertionError();
  if(!guarded){
   byte[] original=g.map.clone();
   for(int d=0;d<g.dirs;d++)g.map[g.next(g.head,d)]=2;
   g.invulnerable=1;int h=g.head;g.move();
   if(g.head!=h||g.presentationLegFrom!=-1||RuntimeCamera.shortLeg(g)>=0)throw new AssertionError("blocked stale leg");
   System.arraycopy(original,0,g.map,0,g.map.length);
   g.reset();
   if(g.presentationLegFrom!=-1||RuntimeCamera.shortLeg(g)>=0)throw new AssertionError("reset anchor");
  }
 }
 public static void main(String[] args)throws Exception{
  boolean baseline=args.length>0&&args[0].equals("baseline");
  fixture("level-01",0,baseline);
  fixture("level-26",0,baseline);
  fixture("level-26",3,baseline);
 }
}
