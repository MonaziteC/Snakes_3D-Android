package io.monazite.snakes;

import java.nio.file.*;
import java.util.*;

final class NativeSnakeBendWidthAudit {
  static double len(double[] d){return Math.sqrt(dot(d,d));}
  static double dot(double[] a,double[] b){double r=0;for(int i=0;i<3;i++)r+=a[i]*b[i];return r;}
  static double[] minus(double[] a,double[] b){return new double[]{a[0]-b[0],a[1]-b[1],a[2]-b[2]};}
  static double[] cross(double[] a,double[] b){return new double[]{a[1]*b[2]-a[2]*b[1],a[2]*b[0]-a[0]*b[2],a[0]*b[1]-a[1]*b[0]};}
  static double[] p(float[] row,int i){int j=7+3*i;return new double[]{row[j],row[j+1],row[j+2]};}
  static double angle(double[] a,double[] b){return 180/Math.PI*Math.acos(Math.max(-1,Math.min(1,dot(a,b)/(len(a)*len(b)))));}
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
  static void audit(Path assets,String name,int face,boolean candidate)throws Exception{
    Game g=WallHeadGeometryTraceTest.game(assets,name,new ArrayList<>());
    Route r=find(g,face);g.wait=false;g.fill=false;g.launching=false;g.head=g.body[0]=r.head;g.length=1;g.goal=12;g.units=29;g.energy=29;g.heading=r.heading;
    StringBuilder path=new StringBuilder().append(g.gridX(g.head)).append(',').append(g.gridZ(g.head));
    for(int d:r.steps){
      if(d!=0)g.turn(d,11);
      int predicted=TouchControls.worldHeading(g.heading,d,face,g.dirs);
      int next=g.edgeProjectedNext(g.head,predicted,g.heading);
      g.move();
      if(g.head!=next||g.face(g.head)!=face)throw new AssertionError("path diverged");
      path.append(" ").append(g.gridX(g.head)).append(',').append(g.gridZ(g.head));
    }
    RuntimeCamera c=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
    for(int k=0;k<134;k++)c.advanceWorldCamera(g,0);
    Scene render=WallHeadGeometryTraceTest.renderer(g,c);render.auditSections=new ArrayList<>();render.auditHistoryYaw=candidate;
    double widthMin=Double.POSITIVE_INFINITY,widthMax=0,maxRatio=0,maxTwist=0,minWinding=1,closest=Double.POSITIVE_INFINITY;
    String worst="";
    for(float frac:new float[]{.02f,.249f,.251f,.499f,.501f,.749f,.751f,.98f}){
      g.frac=frac;g.angle=g.heading*g.stepAngle();
      c.advanceWorldCamera(g,0);c.beginGeometry(g);
      render.count=0;render.auditSections.clear();
      int prev=g.body[1];render.snake(g,g.dx(prev,g.head)*(1-frac),g.dz(prev,g.head)*(1-frac));
      var rows=render.auditSections;
      for(int i=1;i<rows.size()-1;i++){
        float[] a=rows.get(i);
        if(a[0]!=1)continue;
        double w=len(minus(p(a,2),p(a,4)));
        widthMin=Math.min(w,widthMin);widthMax=Math.max(w,widthMax);
        if(i+1>=rows.size()||rows.get(i+1)[0]!=1)continue;
        float[] b=rows.get(i+1);
        double l=len(minus(p(a,4),p(b,4))),rr=len(minus(p(a,2),p(b,2)));
        double ratio=Math.max(l,rr)/Math.max(.00001,Math.min(l,rr));
        if(ratio>maxRatio){maxRatio=ratio;worst=String.format(Locale.ROOT,"frac %.3f ring %d local (%.3f,%.3f)→(%.3f,%.3f), edge %.3f/%.3f",frac,i,a[1],a[2],b[1],b[2],l,rr);}
        closest=Math.min(closest,Math.min(l,rr));
        maxTwist=Math.max(maxTwist,angle(minus(p(a,2),p(a,4)),minus(p(b,2),p(b,4))));
        for(int k=0;k<SnakeMesh.BODY_F.length;k+=6){
          double[][] pts=new double[6][];
          for(int j=0;j<6;j++){int idx=SnakeMesh.BODY_F[k+j];pts[j]=p(idx<5?a:b,idx%5);}
          double[] f1=cross(minus(pts[1],pts[0]),minus(pts[2],pts[0])),f2=cross(minus(pts[4],pts[3]),minus(pts[5],pts[3]));
          double norm=dot(f1,f2)/(Math.max(.00000001,len(f1)*len(f2)));
          minWinding=Math.min(minWinding,norm);
        }
      }
    }
    System.out.printf(Locale.ROOT,"%s face%d candidate=%s true %s width %.4f..%.4f max edge ratio %.3f twist %.2fdeg paired normal cos %.4f shortest %.3f: %s%n",name,face,candidate,path,widthMin,widthMax,maxRatio,maxTwist,minWinding,closest,worst);
  }
  static void centerProof(){
    // Same center and physical base per face. Incoming/outgoing quarter steps
    // (1024,0,0) and (0,0,1024) are legal square original grid units.
    int[][] a={{-2048,4096,0},{-1024,4096,0},{0,4096,0},{0,4096,1024},{0,4096,2048}};
    int[][] x=OriginalSnakeHistoryYaw.cornerCenter(a);
    int[][] e={{-1280,4096,256},{-640,4096,640},{-256,4096,1280}};
    if(!Arrays.deepEquals(x,e))throw new AssertionError(Arrays.deepToString(x));
    for(int[] r:a)r[1]-=8192;
    int[][] other=OriginalSnakeHistoryYaw.cornerCenter(a);
    for(int i=0;i<3;i++)if(other[i][0]!=e[i][0]||other[i][2]!=e[i][2]||other[i][1]!=-4096)throw new AssertionError("face transform");
    // Hardware ASR on negative odd sums; division toward zero fails.
    a[1][0]=-1025;
    if(OriginalSnakeHistoryYaw.cornerCenter(a)[1][0]!=-641)throw new AssertionError("Q12 negative half");
    System.out.println("Native corner center Q12 midpoint fixture "+Arrays.deepToString(x));
  }
  public static void main(String[] args)throws Exception {
    Path p=Path.of(args.length==0?"assets":args[0]);if(!Files.isDirectory(p.resolve("maps")))p=p.resolve("assets");
    centerProof();
    for(String n:new String[]{"level-20","level-26"})for(int f=0;f<2;f++){audit(p,n,f,false);audit(p,n,f,true);}
  }
}