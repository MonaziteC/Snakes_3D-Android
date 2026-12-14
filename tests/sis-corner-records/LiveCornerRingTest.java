package io.monazite.snakes;

import java.nio.file.Path;
import java.nio.file.Files;
import java.io.ByteArrayInputStream;
import java.util.*;

final class LiveCornerRingTest {
  static void eq(int[] a,int... e){if(!Arrays.equals(a,e))throw new AssertionError(Arrays.toString(a)+" expected "+Arrays.toString(e));}
  static void yes(boolean b,String s){if(!b)throw new AssertionError(s);}
  static int[] v(int x,int y,int z){return new int[]{x,y,z};}
  static NativeCornerRecords.Ring r(int[] p,int[] a,int[] s,int f){
    return new NativeCornerRecords.Ring(p,a,s,v(0,0,0),f);
  }
  static void fixture(){
    int[] angle=v(0,0,0),oldStep=v(1024,0,0);
    var p2=r(v(-2048,4096,0),angle,oldStep,11);var p1=r(v(-1024,4096,0),angle,oldStep,22);
    var live=r(v(0,4096,0),angle,v(0,0,0),33);
    var s=NativeCornerRecords.build(p2,p1,live,v(0,0,1024),v(0,256,0),32,32);
    var half=s.within(0,2048,live,p1);
    eq(half[0].position,-320,4096,320);eq(half[1].position,-1152,4096,128);
    eq(half[1].step,832,0,192);
    var q0=s.onQuarter(0,33,22,11);eq(q0[0].position,-640,4096,640);eq(q0[1].position,-1280,4096,256);
    yes(q0[0].flags==33&&q0[1].flags==22&&q0[2].flags==11,"overwrite native live visual flags");
    var q1=s.onQuarter(1,66,55,44);eq(q1[0].position,-256,4096,1280);eq(q1[0].angle,0,256,0);
    eq(s.within(1,2048,q1[0],q1[1])[0].position,-128,4096,1152);
    eq(s.within(1,2048,q1[0],q1[1])[1].position,-640,4096,640);
    yes(NativeCornerRecords.wrapDiff(16<<12,0,32)==16<<12,"positive tie");
    yes(NativeCornerRecords.wrapDiff(-17<<12,0,32)==15<<12,"negative wrap");
  }
  static boolean clear(Game g,int p,int f){return g.onMap(p)&&g.face(p)==f&&!g.gap(p)&&!g.wall(p);}
  record Route(int head,int heading,int[] steps){}
  static Route find(Game g,int f){
    int spawnX=g.gridX(g.spawn),spawnZ=g.gridZ(g.spawn);
    int[][] patterns={{0,1,0,-2,0,1,0},{0,1,0,-1,0,1,0},{0,1,0,-1,0,-1,0}};
    for(int r=0;r<g.n;r++)for(int z=Math.max(1,spawnZ-r);z<=Math.min(g.n-2,spawnZ+r);z++)
      for(int x=Math.max(1,spawnX-r);x<=Math.min(g.n-2,spawnX+r);x++)for(int d=0;d<g.dirs;d++)for(int[] steps:patterns){
        if(Math.max(Math.abs(x-spawnX),Math.abs(z-spawnZ))!=r)continue;
        int start=g.coordinate(x,z,f),q=start,heading=d;Set<Integer> seen=new HashSet<>();seen.add(q);
        boolean good=clear(g,q,f);
        for(int turn:steps){
          heading=TouchControls.worldHeading(heading,turn,f,g.dirs);
          int next=g.edgeProjectedNext(q,heading,heading);
          if(!clear(g,next,f)||!seen.add(next)){good=false;break;}
          q=next;
        }
        if(good)return new Route(start,d,steps);
      }
    throw new AssertionError("no true S bend");
  }
  static int[] pos(Game g,int p){
    int z=g.gridZ(p),x=g.gridX(p);return v((x<<12)+((z&1)<<11),g.face(p)==0?-4096:4096,z*3547);
  }
  static int[] sub(int[] a,int[] b){return v(a[0]-b[0],a[1]-b[1],a[2]-b[2]);}
  static int[] quarter(int[] a,int[] b){return v((b[0]-a[0])>>2,(b[1]-a[1])>>2,(b[2]-a[2])>>2);}
  static double[] minus(double[] a,double[] b){return new double[]{a[0]-b[0],a[1]-b[1],a[2]-b[2]};}
  static double[] cross(double[] a,double[] b){return new double[]{a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]};}
  static double dot(double[] a,double[] b){return a[0]*b[0]+a[1]*b[1]+a[2]*b[2];}
  static boolean nativeDirectionalMesh;
  static double[][] sceneAdaptedMesh(Game g,RuntimeCamera c,int face, NativeCornerRecords.Ring p){
    float yaw=(p.angle[1]+1024)*(float)Math.PI/2048f-(face==0?(float)Math.PI:0);
    float dx=(float)Math.cos(yaw),dz=(float)Math.sin(yaw);
    float x=p.position[0]/4096f,z=p.position[2]/4096f;
    c.beginCell(x,z);
    double[][] out=new double[5][];
    for(int i=0;i<5;i++){
      float side=SnakeMesh.RING[3*i]/32768f,y=-SnakeMesh.RING[3*i+1]/32768f,f=SnakeMesh.RING[3*i+2]/32768f;
      float[] v=new float[3];
      c.world(g,x+f*dx-side*dz,p.position[1]/8192f+y*(face==0?-1:1),z+f*dz+side*dx,v);
      out[i]=new double[]{v[0],v[1],v[2]};
    }
    c.endCell();return out;
  }
  static double[][] mesh(Game g,RuntimeCamera c,int face, NativeCornerRecords.Ring p){
    if(!nativeDirectionalMesh)return sceneAdaptedMesh(g,c,face,p);
    // Native 3f50c/524/538 order and quarter scale, instead of the current Scene side basis.
    int[] rot=OriginalView.compose(OriginalView.ry(-p.angle[1]),OriginalView.rx(-p.angle[0]));
    float x=p.position[0]/4096f,z=p.position[2]/4096f;
    c.beginCell(x,z);
    double[][] out=new double[5][];
    for(int i=0;i<5;i++){
      int sx=SnakeMesh.RING[3*i]>>2,sy=SnakeMesh.RING[3*i+1]>>2,sz=SnakeMesh.RING[3*i+2]>>2;
      int X=OriginalCameraTarget.mul(rot[0],sx)+OriginalCameraTarget.mul(rot[1],sy)+OriginalCameraTarget.mul(rot[2],sz);
      int Y=OriginalCameraTarget.mul(rot[4],sx)+OriginalCameraTarget.mul(rot[5],sy)+OriginalCameraTarget.mul(rot[6],sz);
      int Z=OriginalCameraTarget.mul(rot[8],sx)+OriginalCameraTarget.mul(rot[9],sy)+OriginalCameraTarget.mul(rot[10],sz);
      float[] v=new float[3];
      c.world(g,x+X/8192f,(p.position[1]+Y)/8192f,z+Z/8192f,v);
      out[i]=new double[]{v[0],v[1],v[2]};
    }
    c.endCell();return out;
  }
  static double winding(double[][] a,double[][] b){
    double v=1;int[] faces=SnakeMesh.BODY_F;
    for(int k=0;k<faces.length;k+=6){
      double[][] p=new double[6][];
      for(int j=0;j<6;j++){int i=faces[k+j];p[j]=i<5?a[i]:b[i-5];}
      double[] f1=cross(minus(p[1],p[0]),minus(p[2],p[0])),f2=cross(minus(p[4],p[3]),minus(p[5],p[3]));
      v=Math.min(v,dot(f1,f2)/Math.sqrt(Math.max(1e-18,dot(f1,f1)*dot(f2,f2))));
    }
    return v;
  }
  static Game instance(Path path,String level)throws Exception{
    return new Game(new ByteArrayInputStream(Files.readAllBytes(path.resolve("maps/"+level))),
          new ByteArrayInputStream(Files.readAllBytes(path.resolve("original/"+level+".lsc"))),level,cue->{},new Random(8));
  }
  static void setup(Game g,Route route){
    g.head=g.body[0]=route.head;g.wait=g.launching=g.fill=false;g.energy=g.units=29;g.goal=12;
    g.length=1;g.heading=route.heading;g.frac=0;
  }
  static void map(Path p,String name,int face)throws Exception{
    Game g=instance(p,name),baseline=instance(p,name);
    var route=find(g,face);setup(g,route);setup(baseline,route);
    var live=new LiveCornerRing(g);g.ringAudit=live;
    RuntimeCamera c=new RuntimeCamera(g,7,0,true);c.beginGeometryAt(0,0);
    int ticks=0,negative=0;double min=1,flatMin=1;int bad=0,lagBad=0;
    for(int turn:route.steps){
      int direction=TouchControls.worldHeading(g.heading,turn,face,g.dirs);
      int next=g.edgeProjectedNext(g.head,direction,g.heading);
      if(turn!=0){g.turn(turn,11);baseline.turn(turn,11);}
      int before=g.head;
      for(int tick=0;tick<18;tick++){
        if(ticks==0){g.move();baseline.move();} // seed first committed leg, then only the real scheduler
        g.stepRound(.046874f,0,false);baseline.stepRound(.046874f,0,false);ticks++;
        yes(g.frac==baseline.frac&&g.currentQ==baseline.currentQ&&g.units==baseline.units
             &&g.head==baseline.head&&g.heading==baseline.heading,"observer changed game");
        int q=Math.round(g.frac*16384)&4095;
        for(int lag=2;lag+2<live.count()&&lag+2<g.units;lag+=2){
          double w=winding(mesh(g,c,face,live.atLag(lag,q)),mesh(g,c,face,live.atLag(lag+2,q)));
          int mode=c.terrain.mode;c.terrain.mode=2;
          double flat=winding(mesh(g,c,face,live.atLag(lag,q)),mesh(g,c,face,live.atLag(lag+2,q)));
          c.terrain.mode=mode; flatMin=Math.min(flatMin,flat);
          if(w<min){min=w;bad=ticks;lagBad=lag;
           if(w<0){var h=live.atLag(lag,q);var t=live.atLag(lag+2,q);
             System.out.printf("  bad %s face%d cell=(%d,%d) frac=%.5f phase=%d lag%d %s/%s yaw %d→%d cos %.5f%n",
                name,face,g.gridX(g.head),g.gridZ(g.head),g.frac,q,lag,Arrays.toString(h.position),Arrays.toString(t.position),h.angle[1],t.angle[1],w);}
          }
          if(w<0)negative++;
        }
        if(g.head!=before)break;
      }
      yes(g.head==next,"real clock departed requested path");
    }
    System.out.printf(Locale.ROOT,"%s face%d observed commits=%d quarter-events=%d active-turns=%d ticks=%d min BODY_F cos %.5f (%d negative, t%d lag%d), forced flat chart min %.5f%n",
       name,face,live.commits,live.quarters,live.turns,ticks,min,negative,bad,lagBad,flatMin);
    yes(live.turns>=3&&live.quarters>=14,"moving quarter history not exercised");
  }
  public static void main(String[] args)throws Exception{
    fixture();Path p=Path.of(args[0],"assets");
    for(boolean mode:new boolean[]{false,true}){
      nativeDirectionalMesh=mode;System.out.println("direct native model rotation="+mode);
      for(String n:new String[]{"level-20","level-26"})for(int f=0;f<2;f++)map(p,n,f);
    }
  }
}