package io.monazite.snakes;

import java.nio.file.Path;
import java.nio.file.Files;
import java.io.ByteArrayInputStream;
import java.util.*;

final class SnakeWindingABTest {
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
  static Game instance(Path path,String level)throws Exception{
    return new Game(new ByteArrayInputStream(Files.readAllBytes(path.resolve("maps/"+level))),
          new ByteArrayInputStream(Files.readAllBytes(path.resolve("original/"+level+".lsc"))),level,cue->{},new Random(8));
  }
  static void setup(Game g,Route route){
    g.head=g.body[0]=route.head;g.wait=g.launching=g.fill=false;g.energy=g.units=29;g.goal=12;
    g.length=1;g.heading=route.heading;g.frac=0;
  }
  static final class Result{
    int frames,removed,guarded,holeGrow,peakHole,peakLoss,holesFrames,splitFrames,peakBefore,peakAfter,peakIslandsBefore,peakIslandsAfter;
    int[] max=new int[6];String witness="";
    void add(SnakeSoftwareRaster a,SnakeSoftwareRaster b,boolean inspectHoles,String at){
      frames++;removed+=b.removed;guarded+=b.guarded;int[] d=SnakeSoftwareRaster.maskDiff(a,b);
      for(int i=0;i<max.length;i++)max[i]=Math.max(max[i],d[i]);
      int ha=inspectHoles?SnakeSoftwareRaster.holes(a.owner):0,hb=inspectHoles?SnakeSoftwareRaster.holes(b.owner):0;
      int h=hb-ha;peakBefore=Math.max(peakBefore,ha);peakAfter=Math.max(peakAfter,hb);
      int ca=SnakeSoftwareRaster.components(a.owner),cb=SnakeSoftwareRaster.components(b.owner);
      peakIslandsBefore=Math.max(peakIslandsBefore,ca);peakIslandsAfter=Math.max(peakIslandsAfter,cb);
      if(cb>ca)splitFrames++;
      if(h>0){holeGrow+=h;holesFrames++;peakHole=Math.max(peakHole,h);}
      if(d[0]>peakLoss){peakLoss=d[0];witness=at;}
      yes(d[1]==0,"mask removal cannot add silhouette");
    }
    void print(String s){
      System.out.printf(Locale.ROOT,"%s frames=%d removed=%d clipped/guarded=%d peak lost/gain/whiteLost/whiteRevealed/headLost/tailLost=%s holeGrowthPx=%d max=%d frames=%d @%s absoluteHolePeak=%d→%d componentPeak=%d→%d newSplitFrames=%d%n",
          s,frames,removed,guarded,Arrays.toString(max),holeGrow,peakHole,holesFrames,witness,peakBefore,peakAfter,peakIslandsBefore,peakIslandsAfter,splitFrames);
    }
  }
  static Scene render(Game g,RuntimeCamera v)throws Exception{
    Scene s=WallHeadGeometryTraceTest.renderer(g,v);
    v.beginGeometry(g);
    s.presentationRasterAudit=new ArrayList<>();
    int prev=g.body[Math.min(1,g.length-1)];
    s.snake(g,g.dx(prev,g.head)*(1-g.frac),g.dz(prev,g.head)*(1-g.frac));return s;
  }
  static int[][] nativeMesh(RuntimeCamera v,NativeCornerRecords.Ring r,int[] model){
    int scale=(r.flags&1024)!=0?1638:1024,one=4096;
    int[] rot=OriginalView.compose(OriginalView.rx(-r.angle[0]),OriginalView.ry(-r.angle[1]));
    int[] scaled=OriginalView.compose(new int[]{scale,0,0,0,0,scale,0,0,0,0,scale,0,0,0,0,one},rot);
    int[] moved=OriginalView.compose(scaled,OriginalView.translation(0,r.position[1],v.terrain.zTranslation(r.position[2])));
    int[] world=OriginalView.compose(moved,v.terrain.localMatrix(r.position[0]));
    int[][] raw=new int[model.length/3][3];
    for(int k=0;k<raw.length;k++)for(int j=0;j<3;j++){
      int x=4*j, y=3*k;
      long a=(long)world[x]*model[y]+(long)world[x+1]*model[y+1]+(long)world[x+2]*model[y+2]+((long)world[x+3]<<12);
      raw[k][j]=(int)(a>>12);
    }
    return raw;
  }
  static void mesh(SnakeSoftwareRaster r,float[] vp,int[][] coords,int[] face,int label,int mode){
    var v=new SnakeSoftwareRaster.V[coords.length];
    for(int j=0;j<v.length;j++)v[j]=SnakeSoftwareRaster.project(vp,new float[]{coords[j][0]/4096f,coords[j][1]/4096f,coords[j][2]/4096f},0);
    for(int j=0;j<face.length;j+=3)r.triangle(v[face[j]],v[face[j+1]],v[face[j+2]],label,mode);
  }
  static SnakeSoftwareRaster reconstructed(RuntimeCamera v,LiveCornerRing live,Game g,float[] vp,boolean cull){
    SnakeSoftwareRaster pix=new SnakeSoftwareRaster();
    int phase=Math.round(g.frac*16384)&4095;
    var front=live.physicalHead(phase);
    if(front==null)return pix;
    var cap=front;
    int[][] head=nativeMesh(v,front,SnakeMesh.HEAD),prev=Arrays.copyOf(head,5);
    mesh(pix,vp,head,SnakeMesh.HEAD_F,SnakeSoftwareRaster.HEAD,cull?2:0);
    for(int lag=2;lag<g.units-1&&lag<live.count();lag+=2){
      cap=live.atLag(lag,phase);
      int[][] rim=nativeMesh(v,cap,SnakeMesh.RING);
      if(NativeSnakeSubmission.joins(prev[0],rim[0])){
        int[][] pair=new int[10][];System.arraycopy(prev,0,pair,0,5);System.arraycopy(rim,0,pair,5,5);
        mesh(pix,vp,pair,SnakeMesh.BODY_F,SnakeSoftwareRaster.BODY,cull?2:0);
      }
      prev=rim;
    }
    int[][] tip=nativeMesh(v,cap,SnakeMesh.TAIL);
    yes(Arrays.deepEquals(prev,Arrays.copyOf(tip,5)),"head/body to last tail anchor must coincide");
    mesh(pix,vp,tip,SnakeMesh.TAIL_F,SnakeSoftwareRaster.TAIL,cull?1:0);
    return pix;
  }
  static void map(Path p,String name,int face)throws Exception{
    Game g=instance(p,name),baseline=instance(p,name);
    Route route=find(g,face);setup(g,route);setup(baseline,route);
    LiveCornerRing live=new LiveCornerRing(g);g.ringAudit=live;
    RuntimeCamera view=new RuntimeCamera(g,OriginalCamera.levelCameraByte(Files.readAllBytes(p.resolve("original/"+name+".dat"))),0);
    for(int k=0;k<134;k++)view.advanceWorldCamera(g,0);
    int ticks=0;Result body=new Result(),tail=new Result(),clip=new Result(),nativeAB=new Result(),nativeClip=new Result(),nativeAA=new Result(),nativeAACrop=new Result();
    for(int turn:route.steps){
      int direction=TouchControls.worldHeading(g.heading,turn,face,g.dirs);
      int next=g.edgeProjectedNext(g.head,direction,g.heading),before=g.head;
      if(turn!=0){g.turn(turn,11);baseline.turn(turn,11);}
      for(int tick=0;tick<18;tick++){
        if(ticks==0){g.move();baseline.move();}
        g.stepRound(.046874f,0,false);baseline.stepRound(.046874f,0,false);ticks++;
        view.advanceWorldCamera(g,0);
        Scene scene=render(g,view);
        float[] vp=new float[16],matrix=new float[16];view.matrices(.75f,vp,matrix);
        String desc="frame="+ticks+" head=(" +g.gridX(g.head)+","+g.gridZ(g.head)+") frac="+g.frac;
        var a=SnakeSoftwareRaster.actual(scene,vp,false,false);
        var b=SnakeSoftwareRaster.actual(scene,vp,true,false);
        var c=SnakeSoftwareRaster.actual(scene,vp,true,true);
        body.add(a,b,true,desc);tail.add(b,c,true,desc);
        var nA=reconstructed(view,live,g,vp,false);
        var nB=reconstructed(view,live,g,vp,true);
        nativeAB.add(nA,nB,true,desc);
        SnakeSoftwareRaster.multiSample=true;
        nativeAA.add(reconstructed(view,live,g,vp,false),reconstructed(view,live,g,vp,true),true,desc);
        SnakeSoftwareRaster.multiSample=false;
        if(name.equals("level-20")&&face==1&&SnakeSoftwareRaster.components(nA.owner)>1){
          System.out.println("SPLIT BEFORE "+desc+" "+SnakeSoftwareRaster.componentStats(nA.owner));
          System.out.println("SPLIT AFTER "+desc+" "+SnakeSoftwareRaster.componentStats(nB.owner));
          SnakeSoftwareRaster.multiSample=true;
          var aa=reconstructed(view,live,g,vp,true);
          SnakeSoftwareRaster.multiSample=false;
          System.out.println("SPLIT 2x2 "+desc+" "+SnakeSoftwareRaster.componentStats(aa.owner));
          yes(SnakeSoftwareRaster.components(aa.owner)==1,"expected tail-tip sampling isolate");
          yes(Arrays.equals(nA.owner,nB.owner),"winding must not be the cause of this specific split");
          int phase=Math.round(g.frac*16384)&4095;
          var ph=live.physicalHead(phase);
          System.out.printf("Q12 head original=%s android=(%d,%d,%d) delta=(%d,%d,%d)%n",Arrays.toString(ph.position),Math.round(RuntimeCamera.headX(g)*4096),RuntimeCamera.bodyY(g),Math.round(RuntimeCamera.headZ(g)*4096),ph.position[0]-Math.round(RuntimeCamera.headX(g)*4096),ph.position[1]-RuntimeCamera.bodyY(g),ph.position[2]-Math.round(RuntimeCamera.headZ(g)*4096));
          yes(Math.abs(ph.position[0]-Math.round(RuntimeCamera.headX(g)*4096))<=3&&Math.abs(ph.position[2]-Math.round(RuntimeCamera.headZ(g)*4096))<=3&&ph.position[1]==RuntimeCamera.bodyY(g),"mapped physical head coordinates diverged");
          for(int lag=0;lag<live.count()&&lag<g.units-1;lag+=2){
            var ring=lag==0?ph:live.atLag(lag,phase);
            var pts=nativeMesh(view,ring,SnakeMesh.RING);
            int ax=9999,bx=-9999,ay=9999,by=-9999;
            for(int[] pos:pts){
              var v=SnakeSoftwareRaster.project(vp,new float[]{pos[0]/4096f,pos[1]/4096f,pos[2]/4096f},0);
              int x=(int)v.x(),y=(int)v.y();ax=Math.min(ax,x);bx=Math.max(bx,x);ay=Math.min(ay,y);by=Math.max(by,y);
            }
            System.out.printf(" lag=%d native %s yaw%d world rim0=%s screen=(%d,%d..%d,%d)%n",
             lag,Arrays.toString(ring.position),ring.angle[1],Arrays.toString(pts[0]),ax,ay,bx,by);
          }
        }
        // A translated viewport probes actual model triangles crossing crop edges.
        // Perspective W and clip lines remain unchanged.
        for(int k=0;k<16;k+=4)vp[k]+=.92f*vp[k+3];
        clip.add(SnakeSoftwareRaster.actual(scene,vp,false,false),SnakeSoftwareRaster.actual(scene,vp,true,true),true,desc);
        nativeClip.add(reconstructed(view,live,g,vp,false),reconstructed(view,live,g,vp,true),true,desc);
        SnakeSoftwareRaster.multiSample=true;
        nativeAACrop.add(reconstructed(view,live,g,vp,false),reconstructed(view,live,g,vp,true),true,desc);
        SnakeSoftwareRaster.multiSample=false;
        yes(g.frac==baseline.frac&&g.currentQ==baseline.currentQ&&g.units==baseline.units
             &&g.head==baseline.head&&g.heading==baseline.heading,"render changes game");
        if(g.head!=before)break;
      }
      yes(g.head==next,"real path drift");
    }
    yes(body.removed>0&&clip.guarded>0,"must exercise cull and clip guard");
    body.print(name+" "+face+" BODY");tail.print(name+" "+face+" TAIL added");clip.print(name+" "+face+" CROP+BODY+TAIL");
    nativeAB.print(name+" "+face+" RECONSTRUCTED NO RIBBON");nativeClip.print(name+" "+face+" NATIVE CROP NO RIBBON");
    nativeAA.print(name+" "+face+" AA2×2");nativeAACrop.print(name+" "+face+" AA2×2 CROP");
  }
  static void flip(Path p,String name)throws Exception{
    boolean found=false;
    for(int face=0;face<2;face++){
      Game dummy=instance(p,name);int start=-1,heading=-1;
      for(int x=1;x<dummy.n-1&&start<0;x++)for(int z=1;z<dummy.n-1&&start<0;z++)for(int d=0;d<dummy.dirs;d++){
        int at=dummy.coordinate(x,z,face),toward=dummy.edgeProjectedNext(at,d,d);
        if(!dummy.gap(at)&&!dummy.wall(at)&&dummy.onMap(toward)&&dummy.gap(toward)&&dummy.face(toward)==face){
          start=at;heading=d;break;
        }
      }
      if(start<0)continue;
      Game g=instance(p,name);setup(g,new Route(start,heading,new int[0]));g.move();
      if(!g.gap(g.head))continue;
      int aperture=g.head;
      RuntimeCamera view=new RuntimeCamera(g,OriginalCamera.levelCameraByte(Files.readAllBytes(p.resolve("original/"+name+".dat"))),0);
      for(int k=0;k<134;k++)view.advanceWorldCamera(g,0);
      int frames=0;Result guard=new Result(),unsafe=new Result();
      for(int k=0;k<32;k++){
        g.stepRound(.046874f,0,false);g.advanceVisual(.046874f);view.advanceWorldCamera(g,0);
        if(RuntimeCamera.face(g)==RuntimeCamera.precedingFace(g))continue;
        Scene scene=render(g,view);float[] vp=new float[16],matrix=new float[16];view.matrices(.75f,vp,matrix);
        var work=SnakeSoftwareRaster.actual(scene,vp,false,false);
        // Narrow experiment, never applies on crossing or clipped vertices.
        boolean allow=g.flip<=0&&RuntimeCamera.face(g)==RuntimeCamera.precedingFace(g);
        guard.add(work,SnakeSoftwareRaster.actual(scene,vp,allow,true),true,"flip");
        unsafe.add(work,SnakeSoftwareRaster.actual(scene,vp,true,true),true,"flip");
        frames++;
      }
      if(frames>0){found=true;yes(guard.removed==0&&guard.max[0]==0&&guard.max[2]==0,"flip gate must not modify shape");
       guard.print(name+" natural aperture ("+dummy.gridX(aperture)+","+dummy.gridZ(aperture)+") face"+face+" guarded");
       unsafe.print(name+" natural aperture "+"face"+face+" raw unguarded");}
    }
    yes(found,"must cover a true aperture flip");
  }
  static void sentinel(){
    // Exact mode discriminator, clipped triangles stay Android-identical.
    var a=new SnakeSoftwareRaster();var b=new SnakeSoftwareRaster();var c=new SnakeSoftwareRaster();
    var p=new SnakeSoftwareRaster.V(-.5,.5,0,1);var q=new SnakeSoftwareRaster.V(.5,.5,0,1);
    var r=new SnakeSoftwareRaster.V(.5,-.5,0,1);
    a.triangle(p,q,r,3,0);b.triangle(p,q,r,3,2);c.triangle(p,q,r,3,1);
    yes(SnakeSoftwareRaster.maskDiff(a,b)[0]==0&&SnakeSoftwareRaster.maskDiff(a,c)[0]>0,"tail mode must invert");
    b=new SnakeSoftwareRaster();c=new SnakeSoftwareRaster();
    r=new SnakeSoftwareRaster.V(-1.5,-.5,0,1);
    b.triangle(p,q,r,3,0);c.triangle(p,q,r,3,1);
    yes(c.guarded==1&&Arrays.equals(b.owner,c.owner),"cropped triangle changed");
  }
  public static void main(String[] args)throws Exception{
    sentinel();Path p=Path.of(args[0],"assets");
    for(String name:new String[]{"level-20","level-26"})for(int f=0;f<2;f++)map(p,name,f);
    flip(p,"level-20");
  }
}