package io.monazite.snakes;
import java.nio.file.*;
import java.io.*;
class RuntimeCameraTest {
 public static void main(String[] args)throws Exception{
  int[] playViewport=RuntimeCamera.canvasFit(918f/2048).pixels(918,2048);
  assert java.util.Arrays.equals(playViewport,new int[]{0,741,918,1225});
  assert java.util.Arrays.equals(RuntimeCamera.canvasFit(.75f).pixels(240,320),new int[]{0,0,240,320});
  assert java.util.Arrays.equals(RuntimeCamera.canvasFit(16f/9).pixels(1920,1080),new int[]{555,0,810,1080});
  RuntimeCamera.CanvasFit portrait=RuntimeCamera.canvasFit(918f/2048);
  float nativeOutside=1-2*400f/320; // Original y=400 lies 80 px past the canvas.
  float androidY=(1-(portrait.sy*nativeOutside+portrait.shiftY))*2048*.5f;
  assert androidY>2048-playViewport[1] && androidY<2048; // Full GL clip used to admit it.
  // Exhaustive RGB444 channel values for factor14, not factor14/16.
  int[] decay={0,0,1,2,3,4,5,6,7,8,9,10,11,12,13,13};
  for(int n=0;n<16;n++){
    int rgb=n*0x111;
    assert OriginalFrameBuffer.multiply444(rgb,14)==decay[n]*0x111 : "RGB444 "+n;
  }
  assert java.util.Arrays.equals(BoardGeometry.terrainRim(false),new int[]{-4096,-4096,4096,-4096,4096,4096,-4096,4096});
  assert java.util.Arrays.equals(BoardGeometry.terrainRim(true),new int[]{-4096,-2364,-4096,2364,0,4729,4096,2364,4096,-2364,0,-4729});
  assert BoardGeometry.WALL_TOP_Q12==8192;
  assert BoardGeometry.wallHeight()==.5f;
  // Adjacent regular hexes share the full edge; diagonal error is the original
  // one-Q12 rounding residue, not the old 0.19-cell inset seam.
  int[] hexRim=BoardGeometry.terrainRim(true);
  assert hexRim[6]-hexRim[2]==8192 && hexRim[7]==hexRim[3];
  assert Math.abs(hexRim[5]-(2*3547+hexRim[1]))==1;
  assert Math.abs(hexRim[7]-(2*3547+hexRim[11]))==1;
  // Ordinary energy is archive resource index 0, not a shrunken huge variant.
  java.nio.ByteBuffer ordinary=java.nio.ByteBuffer.wrap(Files.readAllBytes(Paths.get("assets/original/pickup.bix"))).order(java.nio.ByteOrder.LITTLE_ENDIAN);
  assert ordinary.getInt(4)==1 && ordinary.getInt(8)==12 && ordinary.getInt(156)==20;
  assert PickupMesh.VERTICES.length/3==14 && PickupMesh.FACES.length/3==24;
  int tested=0;
  for(String name:Files.readAllLines(Paths.get("assets/order"))){
   name=name.trim();if(name.isEmpty())continue;
   try(InputStream m=Files.newInputStream(Paths.get("assets/maps",name));InputStream l=Files.newInputStream(Paths.get("assets/original",name+".lsc"))){
    Game g=new Game(m,l,name,id->{});
    int level=OriginalCamera.levelCameraByte(Files.readAllBytes(Paths.get("assets/original",name+".dat")));
    RuntimeCamera c=new RuntimeCamera(g,level,0);
    if(name.equals("level-07")||name.equals("level-20")){
      assert g.dirs==6;
      for(int f=0;f<2;f++){
        int p=g.idx(3,6,f),q=g.idx(3,7,f);
        assert Math.round(g.x(p)*4096)==12288;
        assert Math.round(g.x(q)*4096)==14336;
        assert Math.round(g.z(p)*4096)==21282;
        assert Math.round(g.z(q)*4096)==24829;
        assert Math.round(g.dz(q,p)*4096)==3547;
      }
    }
    if(name.equals("level-17")||name.equals("level-20")){
      int z=name.equals("level-17")?8:0;
      assert g.rawMode==7;
      assert g.tile(g.idx(0,z,0))==7 && g.tile(g.idx(0,z,1))==7;
      assert g.gap(g.idx(0,z,0)) && g.gap(g.idx(0,z,1));
    }
    if(name.equals("level-36_boss6")){
      // Original CLevel 0x3bf6c..0x3bfcc copies the type-7 terrain-hole flag
      // to the opposite face even when that face has a different base type.
      int lower=g.idx(0,0,0),upper=g.idx(0,0,1);
      assert g.tile(lower)==-1 && g.tile(upper)==7;
      assert g.gap(lower) && g.gap(upper);
    }
    int expectedHoles=name.equals("bonus_06")?2833:name.equals("level-35")?2435:name.equals("level-36_boss6")?1754:-1;
    if(expectedHoles>=0){
      int holes=0;
      for(int pos=0;pos<g.area;pos++){
        assert g.gap(pos)==g.gap(pos+g.area);
        if(g.gap(pos))holes++;
      }
      assert holes==expectedHoles : name+" actual hole count";
    }
    RuntimeCamera geometryOnly=new RuntimeCamera(g,level,0,true);
    int previewCenter=g.idx(g.n/2,g.n/2,g.head/g.area);
    geometryOnly.beginGeometryAt(g.x(previewCenter),g.z(previewCenter));
    float[] selectPos=new float[3];
    for(int row=0;row<g.n;row++)for(int col=0;col<g.n;col++){
      int p=g.idx(col,row,g.head/g.area);
      float x=g.x(p)-g.x(previewCenter),z=g.z(p)-g.z(previewCenter);
      geometryOnly.beginCell(x,z);geometryOnly.world(g,x,0,z,selectPos);geometryOnly.endCell();
      for(float value:selectPos)assert Float.isFinite(value) : name+" invalid preview cell";
    }
    float[] vp=new float[16],view=new float[16],pos=new float[3];
    assert c.opening()&&c.introTerrainFlag();
    for(int i=1;i<=133;i++){
      c.update(g,1.001f/Game.HZ,0);
      c.matrices(.6f,vp,view);c.world(g,0,0,0,pos);
      for(float v:vp)assert Float.isFinite(v);
      assert c.introTick()==i;
      if(i==80||i==99)assert c.introTerrainFlag()&&c.introFramebufferMode()==1;
      if(i==100||i==132)assert c.introTerrainFlag()&&c.introFramebufferMode()==2;
    }
    assert !c.opening()&&!c.introTerrainFlag()&&c.introFramebufferMode()==1;
    int[] prior={OriginalFrameBuffer.pack444(0xfff),OriginalFrameBuffer.pack444(0x111)};
    OriginalFrameBuffer.beforeDraw(prior,8,2,false);
    prior[1]=OriginalFrameBuffer.pack444(0x123); // new geometry is drawn after prior-color decay
    assert OriginalFrameBuffer.unpack444(prior[0])==0xddd;
    assert OriginalFrameBuffer.unpack444(prior[1])==0x123;
    c.beginGeometry(g);
    if((name.equals("level-17")||name.equals("level-20"))&&g.rawMode==7){
      // A cell straddling a column boundary must use one tangent frame, not
      // two separate world-column samples at the left/right extremities.
      float x=(float)Math.floor(c.geometryX)-c.geometryX,z=0;
      float[] center=new float[3],left=new float[3],right=new float[3];
      c.beginCell(x,z);c.world(g,x,0,z,center);
      c.world(g,x-.375f,0,z,left);c.world(g,x+.375f,0,z,right);c.endCell();
      int[] cellRef=c.terrain.localMatrix(Math.round((c.geometryX+x)*4096));
      assert Math.abs(center[0]-cellRef[3]/4096f)<.0003f;
      assert Math.abs(center[1]-cellRef[7]/4096f)<.0003f;
      for(int a=0;a<3;a++)assert Math.abs((left[a]+right[a])*0.5f-center[a])<.0003f : name+" rigid cell";
      assert !c.matrixForCell;
    }
    if(g.rawMode==2){
      // A tile edge straddling the former modulo seam must remain one edge.
      float[] a=new float[3],b=new float[3];float half=g.n/2f;
      c.world(g,half-.405f,0,half-.405f,a);
      c.world(g,half+.405f,0,half+.405f,b);
      assert Math.abs(b[0]-a[0]-1.62f)<.001f : name+" X seam";
      assert Math.abs(b[2]-a[2]-1.62f)<.001f : name+" Z seam";
    }
    for(int i=1;i<=4;i++){c.update(g,1.001f/Game.HZ,i);assert c.chain.camera.mode==RuntimeCamera.MODES[i-1];c.matrices(.6f,vp,view);for(float v:vp)assert Float.isFinite(v);
      // Compare GL homogeneous X/Y against actual recovered Q12 screen projection.
      c.world(g,0,0,0,pos);checkProjection(c,pos);c.world(g,.4f,.2f,.4f,pos);checkProjection(c,pos);
    }
    tested++;
   }
  }
  assert tested>0;System.out.println("Runtime camera: "+tested+" maps, opening, seam continuity and GL projection cross-check.");
 }
 static void checkProjection(RuntimeCamera c,float[] pos){
   float[] m=new float[16],view=new float[16];
   c.matrices(.75f,m,view);
   int[] q={Math.round(pos[0]*4096),Math.round(pos[1]*4096),Math.round(pos[2]*4096),4096};
   OriginalProjection.Bounds bounds=new OriginalProjection.Bounds();
   bounds.minX=bounds.minY=bounds.minW=Integer.MIN_VALUE;bounds.maxX=bounds.maxY=bounds.maxW=Integer.MAX_VALUE;
   OriginalProjection.Vertex ref=OriginalProjection.project(q,OriginalView.identity(),c.chain.final48,c.chain.camera.projection88,bounds,true,true,c.chain.camera.e258);
   float x=m[0]*pos[0]+m[4]*pos[1]+m[8]*pos[2]+m[12],y=m[1]*pos[0]+m[5]*pos[1]+m[9]*pos[2]+m[13],w=m[3]*pos[0]+m[7]*pos[1]+m[11]*pos[2]+m[15];
   if(w>.5f && Math.abs(x/w)<2 && Math.abs(y/w)<2){
     float px=(x/w+1)*120,py=(1-y/w)*160;
     assert Math.abs(px-ref.v[0]/4096f)<2 : "GL x mismatch "+px+" "+ref.v[0]/4096f;
     assert Math.abs(py-ref.v[1]/4096f)<2 : "GL y mismatch "+py+" "+ref.v[1]/4096f;
   }
 }
}
