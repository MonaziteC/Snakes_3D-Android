package io.monazite.snakes;

import java.nio.file.Path;
import java.nio.file.Files;
import java.io.ByteArrayInputStream;
import java.util.*;

final class NativeSnakeWhiteABTest {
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
  static NativeSnakeWireQueue queue(RuntimeCamera v,LiveCornerRing live,Game g,int shift) {
    NativeSnakeWireQueue p=new NativeSnakeWireQueue(v,shift);
    if(g.dying()||g.respawn!=null||g.wait||g.flip>0||g.face(g.head)!=RuntimeCamera.precedingFace(g))return p;
    int phase=Math.round(g.frac*16384)&4095;
    var front=live.physicalHead(phase);
    if(front==null)return p;
    int[][] head=nativeMesh(v,front,SnakeMesh.HEAD);
    var h=p.project(head);
    var cap=front;
    int[][] prev=Arrays.copyOf(head,5);
    p.faces(h,SnakeMesh.HEAD_F,1,false);
    p.edges(h,NativeSnakeWireQueue.HEAD_EDGES,1,false,false,0);
    for(int lag=2;lag<g.units-1&&lag<live.count();lag+=2){
      cap=live.atLag(lag,phase);
      int[][] rim=nativeMesh(v,cap,SnakeMesh.RING);
      if(NativeSnakeSubmission.joins(prev[0],rim[0])){
        int[][] pair=new int[10][];System.arraycopy(prev,0,pair,0,5);System.arraycopy(rim,0,pair,5,5);
        var points=p.project(pair);
        p.faces(points,SnakeMesh.BODY_F,2,false);
        p.edges(points,NativeSnakeWireQueue.RIM_EDGES,2,false,false,lag);
        p.edges(points,NativeSnakeWireQueue.LINKS,2,false,false,lag+64);
      }
      prev=rim;
    }
    int[][] tip=nativeMesh(v,cap,SnakeMesh.TAIL);
    yes(Arrays.deepEquals(prev,Arrays.copyOf(tip,5)),"tail rim must share vertices");
    var tail=p.project(tip);
    // 3f88c..3fa68 terminal bridge: the saved last rim is fed to both halves.
    // P49 remains mode2, then P289's two rung and two link commands are emitted.
    var terminal=new OriginalHeadLineDepthFogTest.P[10];
    System.arraycopy(tail,0,terminal,0,5);System.arraycopy(tail,0,terminal,5,5);
    p.faces(terminal,SnakeMesh.BODY_F,2,false,true);
    p.edges(terminal,NativeSnakeWireQueue.RIM_EDGES,3,false,true,120);
    p.edges(terminal,NativeSnakeWireQueue.LINKS,3,false,true,124);
    // Real cap switches to mode1. Its edges converge at vertex 5.
    p.faces(tail,SnakeMesh.TAIL_F,3,false);
    p.edges(tail,NativeSnakeWireQueue.TAIL_EDGES,3,false,false,128);
    return p;
  }
  static void checkOccluder(RuntimeCamera v){
    var w=new NativeSnakeWireQueue(v,0);
    var a=new OriginalHeadLineDepthFogTest.P(105<<12,100<<12,4000);
    var b=new OriginalHeadLineDepthFogTest.P(140<<12,100<<12,4000);
    w.edges(new OriginalHeadLineDepthFogTest.P[]{a,b},new int[]{0,1},2,false,false,1);
    // An intersecting rectangle with strictly greater and lesser key.
    var a0=new OriginalHeadLineDepthFogTest.P(110<<12,90<<12,1000);
    var b0=new OriginalHeadLineDepthFogTest.P(130<<12,90<<12,1000);
    var c0=new OriginalHeadLineDepthFogTest.P(130<<12,110<<12,1000);
    var d0=new OriginalHeadLineDepthFogTest.P(110<<12,110<<12,1000);
    for(var f:new OriginalHeadLineDepthFogTest.P[][]{{a0,b0,c0},{a0,c0,d0}})
      w.commands.add(new NativeSnakeWireQueue.Command(49,0,f,2,0));
    var x=w.paint(false);var y=w.paint(true);
    int c=100*240+120, outside=100*240+107;
    yes(x.type()[c]==2&&x.type()[outside]==4&&y.type()[c]==4,"near face must interrupt native edge, never white on top");
    for(int i=1;i<w.commands.size();i++){
      var f=w.commands.get(i);
      w.commands.set(i,new NativeSnakeWireQueue.Command(f.opcode(),6000,f.p(),f.inset(),f.tag()));
    }
    yes(w.paint(false).type()[c]==4,"far face must not punch a line");
  }
  static void dumpMesa(NativeSnakeWireQueue q){
    var commands=new ArrayList<>(q.commands);
    NativeSnakeWireQueue.sortNative(commands,0,commands.size()-1);
    for(var c:commands){
      StringBuilder s=new StringBuilder("MESACMD ");
      if(c.opcode()==NativeSnakeWireQueue.P49){
        s.append("T");
        for(var p:c.p())s.append(' ').append(p.x()/4096d).append(' ').append(p.y()/4096d);
      }else{
        var edge=new OriginalHeadLineDepthFogTest.L(c.p()[0],c.p()[1]);
        try{edge=OriginalHeadLineDepthFogTest.clip(edge,q.clip);}catch(IllegalArgumentException failure){continue;}
        if(edge==null)continue;
        var px=new HashMap<OriginalHeadLineDepthFogTest.XY,Integer>();
        OriginalHeadLineDepthFogTest.paint(px,edge,0xfff);
        s.append("L");
        for(var v:px.entrySet()){
          if(v.getValue()==0)continue;var xy=v.getKey();
          if(xy.x()>=0&&xy.x()<240&&xy.y()>=0&&xy.y()<320)
            s.append(' ').append(xy.x()+.5).append(' ').append(xy.y()+.5);
        }
      }
      System.out.println(s);
    }
  }
  static void map(Path p,String name,int face)throws Exception{
    Game g=instance(p,name),baseline=instance(p,name);
    Route route=find(g,face);setup(g,route);setup(baseline,route);
    LiveCornerRing live=new LiveCornerRing(g);g.ringAudit=live;
    RuntimeCamera view=new RuntimeCamera(g,OriginalCamera.levelCameraByte(Files.readAllBytes(p.resolve("original/"+name+".dat"))),0);
    for(int k=0;k<134;k++)view.advanceWorldCamera(g,0);
    checkOccluder(view);
    int ticks=0,normal=0,lines=0,triangles=0,occluded=0,topOver=0,ties=0,invalid=0,cropUnsupported=0,maxShapeLoss=0;
    for(int turn:route.steps){
      int direction=TouchControls.worldHeading(g.heading,turn,face,g.dirs);
      int next=g.edgeProjectedNext(g.head,direction,g.heading),before=g.head;
      if(turn!=0){g.turn(turn,11);baseline.turn(turn,11);}
      for(int tick=0;tick<18;tick++){
        if(ticks==0){g.move();baseline.move();}
        g.stepRound(.046874f,0,false);baseline.stepRound(.046874f,0,false);ticks++;
        view.advanceWorldCamera(g,0);
        var q=queue(view,live,g,0);var a=q.paint(false);var b=q.paint(true);
        if(name.equals("level-20")&&face==1&&ticks==26)dumpMesa(q);
        var nearEdge=queue(view,live,g,110<<12).paint(false);
        if(a.lines()>0)normal++;
        lines+=a.lines();triangles+=a.faces();ties+=a.equalMixed();invalid+=a.unsupported();
        cropUnsupported+=nearEdge.unsupported();occluded+=a.overlapsWereCovered();
        int frameLoss=0;
        for(int i=0;i<a.type().length;i++){
          if(a.type()[i]!=4&&b.type()[i]==4)topOver++;
          if(a.type()[i]==0&&b.type()[i]!=0)frameLoss++;
        }
        maxShapeLoss=Math.max(maxShapeLoss,frameLoss);
        yes(g.frac==baseline.frac&&g.currentQ==baseline.currentQ&&g.units==baseline.units
             &&g.head==baseline.head&&g.heading==baseline.heading,"render changes game");
        if(g.head!=before)break;
      }
      yes(g.head==next,"real path drift");
    }
    yes(lines>0&&normal==ticks&&triangles>0,"paths not exercised");
    System.out.printf(Locale.ROOT,"%s face%d ordinary frames=%d lines=%d faces=%d over-covered=%d alwaysTopExtra=%d shapeLoss=%d keyTies=%d unsupported(normal/crop)=%d/%d%n",
       name,face,ticks,lines,triangles,occluded,topOver,maxShapeLoss,ties,invalid,cropUnsupported);
    g.die();yes(g.dying()&&queue(view,live,g,0).commands.isEmpty(),"die ordinary wire must stay guarded");
    for(int k=0;k<4;k++){g.stepRound(.046874f,0,false);yes(queue(view,live,g,0).commands.isEmpty(),"death pass not implemented");}
  }
  static void flip(Path p,String name)throws Exception{
    int found=0;
    for(int face=0;face<2;face++){
      Game dummy=instance(p,name);int start=-1,heading=-1;
      for(int x=1;x<dummy.n-1&&start<0;x++)for(int z=1;z<dummy.n-1&&start<0;z++)for(int d=0;d<dummy.dirs;d++){
        int at=dummy.coordinate(x,z,face),toward=dummy.edgeProjectedNext(at,d,d);
        if(!dummy.gap(at)&&!dummy.wall(at)&&dummy.onMap(toward)&&dummy.gap(toward)&&dummy.face(toward)==face){start=at;heading=d;break;}
      }
      if(start<0)continue;
      Game g=instance(p,name);setup(g,new Route(start,heading,new int[0]));
      LiveCornerRing live=new LiveCornerRing(g);g.ringAudit=live;g.move();
      if(!g.gap(g.head))continue;
      RuntimeCamera view=new RuntimeCamera(g,OriginalCamera.levelCameraByte(Files.readAllBytes(p.resolve("original/"+name+".dat"))),0);
      for(int k=0;k<134;k++)view.advanceWorldCamera(g,0);
      int frames=0;
      for(int k=0;k<32;k++){
        g.stepRound(.046874f,0,false);g.advanceVisual(.046874f);view.advanceWorldCamera(g,0);
        if(RuntimeCamera.face(g)==RuntimeCamera.precedingFace(g))continue;
        yes(queue(view,live,g,0).commands.isEmpty(),"ordinary pass must not replace native flip branch");
        frames++;
      }
      found+=frames;
    }
    yes(found>1,"natural aperture not exercised");
    System.out.printf("%s native aperture %d fixed callbacks guarded, no flip equivalence claim%n",name,found);
  }
  public static void main(String[] args)throws Exception{
    Path p=Path.of(args[0],"assets");
    for(String name:new String[]{"level-20","level-26"})for(int f=0;f<2;f++)map(p,name,f);
    flip(p,"level-20");
  }
}