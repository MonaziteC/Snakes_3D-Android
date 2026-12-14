package io.monazite.snakes;

import java.util.Arrays;

/** Offline CPU fixture, not a render patch. Project original head coordinates
 * through original Q12 path, emit only unclipped primitive 289 commands. */
final class OriginalHeadLineCommandsTest {
  static final int[] NATIVE_EDGES={2,7,7,10,4,9,9,10}; // raw @766fc
  static int snap(int x){return (x>>12)+((x>>>11)&1);} // ARM ASRS+ADC
  static boolean enqueues(int a,int b,int clip512){
    return ((a|b)&32)==0 && (clip512==0 ? (a|b)==0 : (a&b)==0);
  }
  record EdgeCommand(int x0,int y0,int x1,int y1,int key,int flags0,int flags1) {
    int[] uncutPixels(){
      if((flags0|flags1)!=0) throw new IllegalStateException("16280 clip must run before snap");
      return y0>y1?new int[]{snap(x1),snap(y1),snap(x0),snap(y0)}
                   :new int[]{snap(x0),snap(y0),snap(x1),snap(y1)};
    }
  }
  static EdgeCommand encode(OriginalProjection.Vertex a,OriginalProjection.Vertex b,int bias,int clip512){
    if(!enqueues(a.flags,b.flags,clip512))return null;
    return new EdgeCommand(a.v[0],a.v[1],b.v[0],b.v[1],Math.min(a.v[3],b.v[3])-bias,a.flags,b.flags);
  }
  static void check(boolean v){if(!v)throw new AssertionError();}
  public static void main(String[] args){
    check(Arrays.equals(NATIVE_EDGES,SnakeMesh.HEAD_EDGE));
    check(!enqueues(32,0,1));check(!enqueues(2,2,1));check(!enqueues(2,0,0));
    check(enqueues(2,0,1));check(enqueues(2,1,1));check(enqueues(0,0,0));
    check(snap(-2049)==-1&&snap(-2048)==0&&snap(2047)==0&&snap(2048)==1);
    OriginalProjection.Bounds b=new OriginalProjection.Bounds();
    b.minX=0;b.maxX=239<<12;b.minY=0;b.maxY=319<<12;b.minW=1;b.maxW=65536;
    // Camera pose is a controlled fixture, not captured game telemetry.
    // W'=Z+8192, projection center (120,160), scale 32 pixels.
    int[] view=OriginalView.identity(), project=OriginalView.identity();
    view[14]=4096;view[15]=8192;
    project[0]=project[5]=32<<12;project[3]=120<<12;project[7]=160<<12;
    int[] expectedKeys={7168,9984,7168,9984,4352,0,4352,0};
    int[][] expectedPixels={{129,157,126,158},{129,157,120,159},{111,157,114,158},{111,157,120,159},
                            {126,162,138,166},{138,166,120,168},{114,162,102,166},{102,166,120,168}};
    int count=0;
    for(int face:new int[]{1,0}){
      OriginalProjection.Vertex[] points=new OriginalProjection.Vertex[15];
      for(int i=0;i<15;i++){
        int[] p=new int[3];int j=i*3;
        OriginalSnakeMaterial.flatHeadVertexQ12(SnakeMesh.HEAD[j],SnakeMesh.HEAD[j+1],SnakeMesh.HEAD[j+2],0,face==1?0:2048,p);
        points[i]=OriginalProjection.project(new int[]{p[0],p[1],p[2],4096},OriginalView.identity(),view,project,b,true,true,0);
      }
      for(int i=0;i<8;i+=2){
        EdgeCommand e=encode(points[NATIVE_EDGES[i]],points[NATIVE_EDGES[i+1]],1024,1);
        check(e!=null);check(e.key==expectedKeys[count]);check(Arrays.equals(e.uncutPixels(),expectedPixels[count]));
        count++;
      }
    }
    check(count==8);
    EdgeCommand clipped=encode(new OriginalProjection.Vertex(new int[]{-8192,0,0,8192},2),
        new OriginalProjection.Vertex(new int[]{8192,4096,0,4096},0),1024,1);
    try{clipped.uncutPixels();throw new AssertionError("flags bypassed native clipper");}
    catch(IllegalStateException expected){}
    System.out.println("8 original head line commands checked before raster; no runtime changes.");
  }
}