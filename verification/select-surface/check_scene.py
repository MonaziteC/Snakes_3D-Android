"""Host geometry audit: compile real Scene with test-only Android binding stubs."""
import pathlib as P, re, tempfile, subprocess, sys
root=P.Path.cwd(); src=root/'src/io/monazite/snakes'
work=P.Path(tempfile.mkdtemp(prefix='snakes-select-scene-'))
def put(path,s):
 p=work/path; p.parent.mkdir(parents=True,exist_ok=True);p.write_text(s);return p
def java(path,s):return put(path.replace('.','/')+'.java',s)
state=(src/'Scene.java').read_text()
java('android.opengl.GLES20','package android.opengl; public class GLES20 {\n'+
 '\n'.join('public static final int '+n+'=0;' for n in sorted(set(re.findall(r'\bGL_[A-Z_0-9]+',state))))+'\n'+
 '\n'.join('public static '+t+' '+n+'(Object... args){'+('return 0;' if t=='int' else 'return "";' if t=='String' else '')+'}'
 for n in sorted(set(re.findall(r'\bgl[A-Z][a-zA-Z_0-9]+(?=\()',state)))
 for t in ['int' if n in {'glCreateProgram','glCreateShader','glGetAttribLocation','glGetUniformLocation'} else 'String' if n.endswith('InfoLog') else 'void'])+'}')
java('android.util.Log','package android.util; public class Log {public static int i(String a,String b){return 0;}}')
java('android.opengl.GLSurfaceView','package android.opengl; public class GLSurfaceView{public interface Renderer{}}')
java('javax.microedition.khronos.egl.EGLConfig','package javax.microedition.khronos.egl; public interface EGLConfig{}')
java('javax.microedition.khronos.opengles.GL10','package javax.microedition.khronos.opengles; public interface GL10{}')
java('android.content.res.AssetManager','''package android.content.res;
import java.io.*;import java.nio.file.*;
public class AssetManager {
  public String[] list(String dir)throws IOException{return new File("assets",dir).list();}
  public InputStream open(String key)throws IOException{return Files.newInputStream(Paths.get("assets",key));}
}''')
java('android.opengl.Matrix','''package android.opengl;
public class Matrix {
  public static void multiplyMM(float[] out,int oi,float[] a,int ai,float[] b,int bi){
    float[] r=new float[16];
    for(int c=0;c<4;c++)for(int y=0;y<4;y++)for(int d=0;d<4;d++)
      r[c*4+y]+=a[ai+d*4+y]*b[bi+c*4+d];
    System.arraycopy(r,0,out,oi,16);
  }
  public static void scaleM(float[] m,int j,float x,float y,float z){
    for(int i=0;i<4;i++){m[j+i]*=x;m[j+i+4]*=y;m[j+i+8]*=z;}
  }
  public static void orthoM(float[] m,int j,float l,float r,float b,float t,float n,float f){
    java.util.Arrays.fill(m,j,j+16,0f);
    m[j]=2/(r-l);m[j+5]=2/(t-b);m[j+10]=-2/(f-n);
    m[j+12]=-(r+l)/(r-l);m[j+13]=-(t+b)/(t-b);m[j+14]=-(f+n)/(f-n);m[j+15]=1;
  }
  public static void perspectiveM(float[] m,int j,float fovy,float aspect,float n,float f){
    java.util.Arrays.fill(m,j,j+16,0f);
    float a=(float)(1/Math.tan(fovy*Math.PI/360));m[j]=a/aspect;m[j+5]=a;
    m[j+10]=(f+n)/(n-f);m[j+11]=-1;m[j+14]=2*f*n/(n-f);
  }
  public static void setLookAtM(float[] m,int j,float ex,float ey,float ez,float cx,float cy,float cz,float ux,float uy,float uz){
    float fx=cx-ex,fy=cy-ey,fz=cz-ez;
    float d=(float)Math.sqrt(fx*fx+fy*fy+fz*fz);fx/=d;fy/=d;fz/=d;
    float sx=fy*uz-fz*uy,sy=fz*ux-fx*uz,sz=fx*uy-fy*ux;
    d=(float)Math.sqrt(sx*sx+sy*sy+sz*sz);sx/=d;sy/=d;sz/=d;
    float tx=sy*fz-sz*fy,ty=sz*fx-sx*fz,tz=sx*fy-sy*fx;
    float[] v={sx,tx,-fx,0,sy,ty,-fy,0,sz,tz,-fz,0,
      -sx*ex-sy*ey-sz*ez,-tx*ex-ty*ey-tz*ez,fx*ex+fy*ey+fz*ez,1};
    System.arraycopy(v,0,m,j,16);
  }
}''')
java('io.monazite.snakes.Main','''package io.monazite.snakes;
public class Main {
 static final int MENU=0,PLAY=1,INTRO=2,PAUSE=3,SELECT=4;
 int screen=SELECT,camera,frameProbeCase;Game frameProbeGame,game;boolean forceEntry;
 long presentationElapsed(Game g){return 0;}
 final java.util.Set<Integer> attempted=new java.util.HashSet<>(),emitted=new java.util.HashSet<>();
 android.content.res.AssetManager getAssets(){return new android.content.res.AssetManager();}
}''')
# Test only: capture membership immediately either side of the real hole guard.
state=state.replace('int mapFace=selectionPreview?', 'int mapFace=selectionPreview&&!host.forceEntry?')
state=state.replace('        int p = g.idx(hx + dx, hz + dz, side);','        int p = g.idx(hx + dx, hz + dz, side); host.attempted.add(p);')
state=state.replace('        if(original!=null)original.beginCell(x,z);\n        if(t==2||t==3)', '        host.emitted.add(p);\n        if(original!=null)original.beginCell(x,z);\n        if(t==2||t==3)')
java('io.monazite.snakes.Scene',state)
files=[str(p) for p in work.rglob('*.java')]+[str(p) for p in src.glob('*.java') if p.stem not in {'Main','Scene','TouchProbe','OriginalHudVectors'}]
out=work/'classes';out.mkdir()
subprocess.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-source','8','-target','8','-d',str(out),*files,str(root/'verification/select-surface/RealSelectSurfaceTest.java')],check=True)
subprocess.run(['java','-ea','-cp',str(out),'io.monazite.snakes.RealSelectSurfaceTest',*sys.argv[1:]],check=True)
