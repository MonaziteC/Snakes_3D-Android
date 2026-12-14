package io.monazite.snakes;

import static android.opengl.GLES20.*;
import static java.lang.Math.*;

import android.content.res.AssetManager;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import java.io.*;
import java.nio.*;
import java.util.*;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

final class Scene implements GLSurfaceView.Renderer {
  final Main host;
  int width, height, program, vertex, rgb, mat, fog, modelView;
  final float[] vp = new float[16], view = new float[16], proj = new float[16];
  float[] data = new float[1800000];
  FloatBuffer buf =
      ByteBuffer.allocateDirect(data.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
  final Map<String, Mesh> models = new HashMap<>();
  int count, activeFace, drawFace;
  String lastProbeFrame;
  boolean countProbeMap;
  int probeHole,probeHoleFaces,probeWallHard,probeWallSoft,probeEnergy,probeMax,probeChannel;
  RuntimeCamera.CanvasFit originalCanvas;
  RuntimeCamera original, selectionGeometry;
  Game selectionGame;
  int selectionFace;
  boolean selectionPreview;
  final float[] previewExtents=new float[4];
  Game renderedGame;
  boolean terrainWire, nativeFaceWorld, nativeTerrainPass;
  int historyProgram, historyPos, historySampler, historyDecay, historyTex;
  int historyX, historyY, historyW, historyH, historyTick=-1;
  RuntimeCamera historyCamera;
  final int[] historyName=new int[1];
  final FloatBuffer historyQuad=ByteBuffer.allocateDirect(32).order(ByteOrder.nativeOrder()).asFloatBuffer();
  float[] lines=new float[65536];
  FloatBuffer lineBuf=ByteBuffer.allocateDirect(lines.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();
  int lineCount;
  Game cameraGame;
  float lastClock, cameraDistance, cameraBack, cameraAhead, cameraOrtho, cameraPeek;
  int previousScreen=-1;
  final float[] orthoProj=new float[16];
  int[] previewPathColors=new int[0];
  BoardGeometry.Curve curve = new BoardGeometry.Curve(2,32,1,0);
  final float[] projected = new float[3];
  static boolean edgeMapCellExists(Game g,int x,int z){return x>=0&&x<g.n&&z>=0&&z<g.n;}
  boolean boundedBoard(){return original!=null&&original.terrain.mode!=2;}
  float renderDx(Game g,int p,int q){
    if(original!=null)return TerrainChart.relativeX(g,p,q,!selectionPreview&&original.terrain.mode==2);
    return selectionPreview||curve.curved()?g.x(p)-g.x(q):g.dx(p,q);
  }
  float renderDz(Game g,int p,int q){
    if(original!=null)return TerrainChart.relativeZ(g,p,q,!selectionPreview&&original.terrain.mode==2);
    return selectionPreview?g.z(p)-g.z(q):g.dz(p,q);
  }

  static final class Mesh {
    final int frames, verts;
    final float[] v;
    final int[] face;

    Mesh(ByteBuffer b) {
      b.order(ByteOrder.LITTLE_ENDIAN);
      b.getInt();
      frames = b.getInt();
      verts = b.getInt();
      v = new float[frames * verts * 3];
      for (int i = 0; i < v.length; i++) v[i] = b.getFloat();
      face = new int[b.getInt() * 3];
      for (int i = 0; i < face.length; i++) face[i] = 3 * b.getInt();
    }
  }

  Scene(Main m) {
    host = m;
    AssetManager assets = m.getAssets();
    try {
      for (String name : assets.list("original"))
        if (name.endsWith(".bix")) {
          try (DataInputStream stream = new DataInputStream(assets.open("original/" + name))) {
            byte[] raw = new byte[stream.available()];
            stream.readFully(raw);
            models.put(name.substring(0, name.length() - 4), new Mesh(ByteBuffer.wrap(raw)));
          }
        }
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  int shader(int kind, String src) {
    int s = glCreateShader(kind);
    glShaderSource(s, src);
    glCompileShader(s);
    int[] ok = new int[1];
    glGetShaderiv(s, GL_COMPILE_STATUS, ok, 0);
    if (ok[0] == 0) throw new IllegalStateException(glGetShaderInfoLog(s));
    return s;
  }

  public void onSurfaceCreated(GL10 unused, EGLConfig config) {
    program = glCreateProgram();
    glAttachShader(
        program,
        shader(
            GL_VERTEX_SHADER,
            "uniform mat4 m, mv; uniform float f,sisAdd; uniform int ribBias; attribute vec3 p,c; varying lowp vec3 shade; void"
                + " main(){gl_Position=m*vec4(p,1.);"
                + " if(ribBias==1 && gl_Position.w>.13) {float w=gl_Position.w;"
                + " float nearW=max(.13,w-.999755859375);gl_Position.z-=.25*(w/nearW-1.);}"
                + " if(ribBias==2)gl_Position.z-=.01041412;"
                + " float"
                + " fade=smoothstep(f*.5,f,-(mv*vec4(p,1.)).z);shade=mix(mix(c,vec3(0.),fade),vec3(1.),sisAdd);}"));
    glAttachShader(
        program,
        shader(
            GL_FRAGMENT_SHADER,
            "precision mediump float; varying lowp vec3 shade; void"
                + " main(){gl_FragColor=vec4(shade,1.);}"));
    glLinkProgram(program);
    int[] linked=new int[1];
    glGetProgramiv(program,GL_LINK_STATUS,linked,0);
    if(linked[0]==0)throw new IllegalStateException(glGetProgramInfoLog(program));
    glUseProgram(program);
    mat = glGetUniformLocation(program, "m");
    fog = glGetUniformLocation(program, "f");
    completionLightUniform=glGetUniformLocation(program,"sisAdd");
    modelView = glGetUniformLocation(program,"mv");
    ribBias=glGetUniformLocation(program,"ribBias");
    int[] stencilBits=new int[1];
    glGetIntegerv(GL_STENCIL_BITS,stencilBits,0);
    ribStencil=stencilBits[0]>0;
    modelView = glGetUniformLocation(program,"mv");
    vertex = glGetAttribLocation(program, "p");
    rgb = glGetAttribLocation(program, "c");
    glEnable(GL_DEPTH_TEST);
    glDepthFunc(GL_LEQUAL);
    glClearColor(0,0,0,1);
    historyTex=0;historyTick=-1;historyCamera=null;
    // GL copy and sampling both use bottom-left origin: (-1,-1) maps to UV(0,0).
    historyQuad.clear();historyQuad.put(new float[]{-1,-1,1,-1,-1,1,1,1});historyQuad.position(0);
    historyProgram=glCreateProgram();
    glAttachShader(historyProgram,shader(GL_VERTEX_SHADER,
        "attribute vec2 p; varying mediump vec2 uv; void main(){uv=p*.5+.5;gl_Position=vec4(p,0.,1.);}"));
    glAttachShader(historyProgram,shader(GL_FRAGMENT_SHADER,
        "precision mediump float; varying mediump vec2 uv; uniform sampler2D oldColor; uniform bool decay;"
        +"void main(){vec3 c=texture2D(oldColor,uv).rgb;"
        // 8-bit capture -> high RGB444 nibbles. floor(floor(14*4096/15)*c/4096)
        // is max(c-1,0) for c<15, and takes 15 to 13.
        +"if(decay){vec3 n=floor(floor(c*255.+.5)*.0625);"
        +"c=max(vec3(0.),n-1.-step(vec3(15.),n))*(16./255.);} gl_FragColor=vec4(c,1.);}"));
    glLinkProgram(historyProgram);
    int[] ok=new int[1];
    glGetProgramiv(historyProgram,GL_LINK_STATUS,ok,0);
    if(ok[0]==0)throw new IllegalStateException(glGetProgramInfoLog(historyProgram));
    historyPos=glGetAttribLocation(historyProgram,"p");
    historySampler=glGetUniformLocation(historyProgram,"oldColor");
    historyDecay=glGetUniformLocation(historyProgram,"decay");
  }

  public void onSurfaceChanged(GL10 gl, int w, int h) {
    width = w;
    height = h;
    glViewport(0, 0, w, h);
    if(historyTex!=0){historyName[0]=historyTex;glDeleteTextures(1,historyName,0);}
    historyTex=0;historyTick=-1;historyCamera=null;
    if(w>0&&h>0){
      originalCanvas=RuntimeCamera.worldCanvas(w/(float)h);
      historyX=0;historyY=0;historyW=w;historyH=h;
    }
  }

  void drawHistory(boolean decay){
    glViewport(historyX,historyY,historyW,historyH);
    glDisable(GL_DEPTH_TEST);
    glUseProgram(historyProgram);
    glActiveTexture(GL_TEXTURE0);
    glBindTexture(GL_TEXTURE_2D,historyTex);
    glUniform1i(historySampler,0);glUniform1i(historyDecay,decay?1:0);
    historyQuad.position(0);
    glEnableVertexAttribArray(historyPos);
    glVertexAttribPointer(historyPos,2,GL_FLOAT,false,8,historyQuad);
    glDrawArrays(GL_TRIANGLE_STRIP,0,4);
    glDisableVertexAttribArray(historyPos);
    glEnable(GL_DEPTH_TEST);
    glViewport(0,0,width,height);
    glUseProgram(program);
  }

  void captureHistory(int tick){
    glActiveTexture(GL_TEXTURE0);
    if(historyTex==0){
      glGenTextures(1,historyName,0);
      historyTex=historyName[0];
      glBindTexture(GL_TEXTURE_2D,historyTex);
      glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_NEAREST);
      glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_NEAREST);
      glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_S,GL_CLAMP_TO_EDGE);
      glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_WRAP_T,GL_CLAMP_TO_EDGE);
      glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA,historyW,historyH,0,GL_RGBA,GL_UNSIGNED_BYTE,null);
    }else glBindTexture(GL_TEXTURE_2D,historyTex);
    // Capture the current GL color before EGL swaps. The Android View HUD is
    // composited separately and is not part of this framebuffer.
    glCopyTexSubImage2D(GL_TEXTURE_2D,0,0,0,historyX,historyY,historyW,historyH);
    glBindTexture(GL_TEXTURE_2D,0);
    historyTick=tick;
  }

  private int completionLightUniform;
  private float terrainFadeRadius, terrainFadeRow;

  void v(float x, float y, float z, int c, float l) {
    if(terrainFadeRadius>0)l*=SisPresentationMath.fade(x,z,terrainFadeRow,terrainFadeRadius);
    project(x,y,z);
    emitWorld(projected[0],projected[1],projected[2],c,l);
  }

  void emitWorld(float x,float y,float z,int c,float l) {
    if (count + 6 > data.length) {
      data = Arrays.copyOf(data, data.length * 2);
      buf = ByteBuffer.allocateDirect(data.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
    }
    data[count++] = x;
    data[count++] = y;
    data[count++] = z;
    data[count++] = min(1, ((c >> 16) & 255) * (l / 255));
    data[count++] = min(1, ((c >> 8) & 255) * (l / 255));
    data[count++] = min(1, (c & 255) * (l / 255));
  }

  void project(float x,float y,float z){
    // While crossing the plane, keep the selected skin at native Y=0,
    // even when the logical destination face has already changed.
    float h=nativeTerrainPass&&!selectionPreview
        ? y*BoardGeometry.normal(drawFace,activeFace)
        : BoardGeometry.y(y,drawFace,activeFace);
    // Keep native terrain's active plane at zero; its outward Y is negative
    // on the underside. The menu preview intentionally keeps its old frame.
    if(nativeFaceWorld)h*=RuntimeCamera.faceNormal(activeFace);
    if(original!=null)original.world(renderedGame,x,h,z,projected);
    else curve.project(x,h,z,projected);
  }
  void lineV(float x,float y,float z){
    if(lineCount+6>lines.length){lines=Arrays.copyOf(lines,lines.length*2);lineBuf=ByteBuffer.allocateDirect(lines.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();}
    project(x,y+.007f,z);
    lines[lineCount++]=projected[0];lines[lineCount++]=projected[1];lines[lineCount++]=projected[2];
    // Port wire geometry is still approximate; only the terrain flag and RGB444
    // foreground tint are from the recovered renderer state.
    float c=(8f/15)*SisPresentationMath.fade(x,z,terrainFadeRow,terrainFadeRadius);lines[lineCount++]=c;lines[lineCount++]=c;lines[lineCount++]=c;
  }
  void edge(float x,float z,float a,float b,float y,float h){
    if(!terrainWire)return;lineV(x,y,z);lineV(a,h,b);
  }
  void quad(float x, float z, float a, float b, float y, int col, float light) {
    v(x, y, z, col, light);
    v(a, y, z, col, light);
    v(a, y, b, col, light);
    v(x, y, z, col, light);
    v(a, y, b, col, light);
    v(x, y, b, col, light);
  }

  static final float[] X = {.866f, 0, -.866f, -.866f, 0, .866f, .866f},
      Z = {.5f, 1, .5f, -.5f, -1, -.5f, .5f};

  void tile(float x, float z, float y, float radius, int col, float l, boolean hex) {
    if (!hex) {
      edge(x-radius,z-radius,x+radius,z-radius,y,y);
      edge(x+radius,z-radius,x+radius,z+radius,y,y);
      edge(x+radius,z+radius,x-radius,z+radius,y,y);
      edge(x-radius,z+radius,x-radius,z-radius,y,y);
      if(!terrainWire)quad(x - radius, z - radius, x + radius, z + radius, y, col, l);
      return;
    }
    float r = radius * 1.1547f;
    for (int i = 0; i < 6; i++) {
      edge(x+r*X[i],z+r*Z[i],x+r*X[i+1],z+r*Z[i+1],y,y);
      if(terrainWire)continue;
      v(x, y, z, col, l);
      v(x + r * X[i], y, z + r * Z[i], col, l);
      v(x + r * X[i + 1], y, z + r * Z[i + 1], col, l);
    }
  }

  void side(float x, float z, float xx, float zz, float y, float yy, int c, float light) {
    edge(x,z,x,z,y,yy);edge(x,z,xx,zz,y,y);
    if(terrainWire)return;
    v(x, y, z, c, light * .55f);
    v(xx, y, zz, c, light * .55f);
    v(xx, yy, zz, c, light);
    v(x, y, z, c, light * .55f);
    v(xx, yy, zz, c, light);
    v(x, yy, z, c, light);
  }

  // CLevel original local perimeter; no inset generic .405 model.
  void terrainRing(float x,float z,float y,int c,boolean hex) {
    terrainRing(x,z,y,c,hex,4096);
  }

  private void terrainRing(float x,float z,float y,int c,boolean hex,int scale) {
    int[] rim=BoardGeometry.terrainRim(hex);
    for(int i=0;i<rim.length;i+=2) {
      int j=(i+2)%rim.length;
      edge(x+OriginalSpeedTile.local(rim[i],scale),z+OriginalSpeedTile.local(rim[i+1],scale),
          x+OriginalSpeedTile.local(rim[j],scale),z+OriginalSpeedTile.local(rim[j+1],scale),y,y);
    }
    if(terrainWire)return;
    for(int i=2;i+2<rim.length;i+=2) {
      v(x+OriginalSpeedTile.local(rim[0],scale),y,z+OriginalSpeedTile.local(rim[1],scale),c,1);
      v(x+OriginalSpeedTile.local(rim[i],scale),y,z+OriginalSpeedTile.local(rim[i+1],scale),c,1);
      v(x+OriginalSpeedTile.local(rim[i+2],scale),y,z+OriginalSpeedTile.local(rim[i+3],scale),c,1);
    }
  }

  void ordinaryTerrainFloor(float x,float z,int c,boolean hex) {
    if(terrainWire){terrainRing(x,z,0,c,hex);return;}
    OriginalFloorSurface.Mesh m=OriginalFloorSurface.ordinary(hex);
    int dark=OriginalFloorSurface.darkRgb(c);
    for(int i=0;i<m.xz.length;i+=2)
      v(x+BoardGeometry.halfWorld(m.xz[i]),0,z+BoardGeometry.halfWorld(m.xz[i+1]),
        i<m.brightFrom?dark:c,1);
  }

  void terrainWall(float x,float z,int c,boolean hex,boolean hard) {
    // BoardGeometry.y supplies the outward sign for the corresponding face.
    final float h=BoardGeometry.wallHeight();
    final int[] rim=BoardGeometry.terrainRim(hex);
    for(int i=0;i<rim.length;i+=2) {
      int j=(i+2)%rim.length;
      float a=x+BoardGeometry.halfWorld(rim[i]), b=z+BoardGeometry.halfWorld(rim[i+1]);
      float xx=x+BoardGeometry.halfWorld(rim[j]), zz=z+BoardGeometry.halfWorld(rim[j+1]);
      if(hard)side(a,b,xx,zz,0,h,c,.82f);
      else {
        edge(a,b,x,z,0,h);
        if(!terrainWire){v(a,0,b,c,.55f);v(xx,0,zz,c,.55f);v(x,h,z,c,1);}
      }
    }
    if(hard)terrainRing(x,z,h,c,hex);
  }

  final float[] tri=new float[9];
  void mesh(String name,float x,float y,float z,float spin,float scale,int c,float phase){
    mesh(name,x,y,z,spin,scale,c,phase,true,1f);
  }
  void mesh(String name,float x,float y,float z,float spin,float scale,int c,float phase,boolean loop,float fade){
    Mesh m=models.get(name);if(m==null)return;
    float frame=VisualMotion.frame(phase,m.frames,loop);
    int i0=(int)frame,i1=VisualMotion.nextFrame(i0,m.frames,loop);
    int base=i0*m.verts*3,next=i1*m.verts*3;
    float mix=frame-i0,cs=(float)cos(spin)*scale,sn=(float)sin(spin)*scale;
    boolean up=name.startsWith("letter");
    for(int j=0;j<m.face.length;j+=3){
      for(int k=0;k<3;k++){
        int v=m.face[j+k];
        float px=VisualMotion.mix(m.v[base+v],m.v[next+v],mix);
        float py=VisualMotion.mix(m.v[base+v+(up?2:1)],m.v[next+v+(up?2:1)],mix);
        float pz=VisualMotion.mix(m.v[base+v+(up?1:2)],m.v[next+v+(up?1:2)],mix);
        tri[3*k]=x+px*cs-pz*sn;tri[3*k+1]=y+py*scale;tri[3*k+2]=z+px*sn+pz*cs;
      }
      litTriangle(tri,c,fade);
    }
  }
  private final float[] energyPoint=new float[3];
  final ArrayList<OriginalPickupRetirement.Burst> submittedBursts=new ArrayList<>();
  private boolean nativeRetirement(OriginalPickupRetirement.Burst burst,int frame,float x,float z) {
    Mesh m=models.get("pickup_explosion");
    if(frame<0||original==null||m==null||m.frames!=OriginalPickupRetirement.FRAMES)return false;
    boolean saved=nativeTerrainPass;
    // Only the world pivot is deformed by CLevel's chart, not the BIX vertices.
    nativeTerrainPass=true;
    original.beginCell(x,z);
    project(x,.5f,z);
    original.endCell();
    nativeTerrainPass=saved;
    float cx=projected[0],cy=projected[1],cz=projected[2];
    int color=OriginalWhitePlatePose.rgb24(burst.rgb444),offset=frame*m.verts*3;
    for(int faceIndex:m.face){
      int idx=offset+faceIndex;
      OriginalPickupRetirement.rotate(m.v[idx],m.v[idx+1],m.v[idx+2],burst,energyPoint);
      emitWorld(cx+energyPoint[0],cy+energyPoint[1],cz+energyPoint[2],color,1);
    }
    return true;
  }
  private boolean staticEnergyPreview(){
    return selectionPreview||host.screen==Main.MENU||host.screen==Main.INTRO;
  }
  void energyMesh(String name,float x,float y,float z,int age,int tint) {
    Mesh m=models.get(name); if(m==null)return;
    double angle=OriginalEnergyPose.angle(age)*(2*PI/4096);
    float c=(float)cos(angle),s=(float)sin(angle);
    // Non-playing map previews have no native pickup callbacks. Show their
    // settled size, while actual gameplay and opening retain the birth scale.
    boolean staticPreview=staticEnergyPreview();
    float scale=OriginalEnergyPose.scaleQ12(staticPreview?Math.max(age,8):age)/8192f;
    if(original!=null)original.beginCell(x,z);
    for(int j=0;j<m.face.length;j+=3){
      for(int k=0;k<3;k++){
        int v0=m.face[j+k];
        OriginalEnergyPose.rotate(m.v[v0],m.v[v0+1],m.v[v0+2],scale,c,s,energyPoint);
        tri[k*3]=x+energyPoint[0];tri[k*3+1]=y+energyPoint[1];tri[k*3+2]=z+energyPoint[2];
      }
      litTriangle(tri,tint,1f);
    }
    if(original!=null)original.endCell();
  }

  private void nativeWhitePlate(Game.WhiteDraw state,float x,float z,int face) {
    Mesh m=models.get("trigger_pickup");
    if(m==null)return;
    int color=OriginalWhitePlatePose.rgb24(state.rgb444);
    float scale=OriginalWhitePlatePose.modelScale(state.scaleQ12);
    float co=OriginalIntro.trig(state.angleQ12,true)/4096f;
    float si=OriginalIntro.trig(state.angleQ12,false)/4096f;
    boolean oldTerrain=nativeTerrainPass;
    nativeTerrainPass=original!=null;
    if(original!=null)original.beginCell(x,z);
    for(int j=0;j<m.face.length;j+=3) {
      for(int k=0;k<3;k++) {
        int p=m.face[j+k];
        OriginalEnergyPose.rotate(m.v[p],m.v[p+1],m.v[p+2],scale,co,si,energyPoint);
        tri[k*3]=x+energyPoint[0];
        tri[k*3+1]=OriginalWhitePlatePose.localY(energyPoint[1],face);
        tri[k*3+2]=z+energyPoint[2];
      }
      for(int k=0;k<9;k+=3)v(tri[k],tri[k+1],tri[k+2],color,1);
    }
    if(original!=null)original.endCell();
    nativeTerrainPass=oldTerrain;
  }

  void litTriangle(float[] t,int c,float fade){
    float ux=t[3]-t[0],uy=t[4]-t[1],uz=t[5]-t[2],vx=t[6]-t[0],vy=t[7]-t[1],vz=t[8]-t[2];
    float nx=uy*vz-uz*vy,ny=uz*vx-ux*vz,nz=ux*vy-uy*vx;
    float lit=.56f+.44f*abs(nx*.30f+ny*.86f+nz*.40f)/(float)sqrt(nx*nx+ny*ny+nz*nz+1e-8f);
    for(int k=0;k<9;k+=3)v(t[k],t[k+1],t[k+2],c,lit*fade);
  }

  // Q12 constructor coordinates, scaled by 1/4 and two world units per board cell.
  final float[] part = new float[45];
  float[] ribData=new float[768];
  FloatBuffer ribBuf=ByteBuffer.allocateDirect(ribData.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();
  int ribCount, ribBias, worldBeforeSnake;
  boolean ribStencil;
  final float[] snakePartWorld=new float[45], snakePartBasis=new float[60];
  boolean rigidSnakeColumns;

  void snakeVertex(int i,float dx,float dy,float dz,int rgb,float light) {
    if(!rigidSnakeColumns){
      v(part[i]+dx,part[i+1]+dy,part[i+2]+dz,rgb,light);
      return;
    }
    // Ribbons keep their old width/style; offsets are expressed in the same
    // ring tangent as the endpoint rather than re-sampling an adjacent column.
    int a=(i/3)*4;
    emitWorld(snakePartWorld[i]+snakePartBasis[a]*dx+snakePartBasis[a+1]*dy,
        snakePartWorld[i+1]+snakePartBasis[a+2]*dx+snakePartBasis[a+3]*dy,
        snakePartWorld[i+2]+2f*dz,rgb,light);
  }

  void section(int[] model, int offset, float x, float z, float dx, float dz, float baseY, float tilt) {
    if(rigidSnakeColumns)original.beginCell(x,z);
    int faceSign=nativeFaceWorld?RuntimeCamera.faceNormal(activeFace):1;
    for (int i = 0; i < model.length; i += 3) {
      float side = model[i] / 32768f, f = model[i + 2] / 32768f;
      float h=(nativeFaceWorld?0f:.165f)-model[i+1]/32768f;
      float along=f*(float)cos(tilt)+h*(float)sin(tilt);
      part[offset+i]=x+along*dx-side*dz;
      part[offset+i+1]=baseY+h*(float)cos(tilt)-f*(float)sin(tilt);
      part[offset+i+2]=z+along*dz+side*dx;
      if(rigidSnakeColumns) {
        int p=offset+i,b=(p/3)*4;
        project(part[p],part[p+1],part[p+2]);
        snakePartWorld[p]=projected[0];snakePartWorld[p+1]=projected[1];snakePartWorld[p+2]=projected[2];
        int[] m=original.cellMatrix;
        snakePartBasis[b]=m[0]/2048f;snakePartBasis[b+1]=faceSign*m[1]/2048f;
        snakePartBasis[b+2]=m[4]/2048f;snakePartBasis[b+3]=faceSign*m[5]/2048f;
      }
    }
    if(rigidSnakeColumns)original.endCell();
  }

  void faceSet(int[] faces, int color) {
    for (int j = 0; j < faces.length; j += 3) {
      int a = 3 * faces[j], b = 3 * faces[j + 1], c = 3 * faces[j + 2];
      float ux = part[b] - part[a],
          uy = part[b + 1] - part[a + 1],
          uz = part[b + 2] - part[a + 2],
          vx = part[c] - part[a],
          vy = part[c + 1] - part[a + 1],
          vz = part[c + 2] - part[a + 2];
      float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
      float lit =
          .52f
              + .61f
                  * abs(.32f * nx + .86f * ny + .4f * nz)
                  / (float) sqrt(nx * nx + ny * ny + nz * nz + .00000001f);
      for (int k = j; k < j + 3; k++) {
        int i = 3 * faces[k];
        snakeVertex(i,0,0,0,color,lit);
      }
    }
  }

  // Thin ribbons for the original edge pairs, independent of hardware line-width support.
  void ridges(int[] edges, int color) {
    for (int j = 0; j < edges.length; j += 2) {
      int a = edges[j] * 3, b = edges[j + 1] * 3;
      float x = part[a],
          z = part[a + 2],
          u = part[b],
          t = part[b + 2];
      float dx = u - x, dz = t - z, scale = .016f / (float) sqrt(dx * dx + dz * dz + .000001f);
      float ex = dz * scale, ez = -dx * scale;
      snakeVertex(a,-ex,.018f,-ez,color,1);
      snakeVertex(a,ex,.018f,ez,color,1);
      snakeVertex(b,ex,.018f,ez,color,1);
      snakeVertex(b,ex,.018f,ez,color,1);
      snakeVertex(b,-ex,.018f,-ez,color,1);
      snakeVertex(a,-ex,.018f,-ez,color,1);
    }
  }

  void snakeRibVertex(int vertex,int color) {
    int i=vertex*3;
    if(ribCount+6>ribData.length) {
      ribData=Arrays.copyOf(ribData,ribData.length*2);
      ribBuf=ByteBuffer.allocateDirect(ribData.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();
    }
    if(rigidSnakeColumns)System.arraycopy(snakePartWorld,i,ribData,ribCount,3);
    else {
      project(part[i],part[i+1],part[i+2]);
      System.arraycopy(projected,0,ribData,ribCount,3);
    }
    ribData[ribCount+3]=((color>>16)&255)/255f;
    ribData[ribCount+4]=((color>>8)&255)/255f;
    ribData[ribCount+5]=(color&255)/255f;
    ribCount+=6;
  }

  void drawRibs() {
    ribBuf.position(0);
    glVertexAttribPointer(vertex,3,GL_FLOAT,false,24,ribBuf);
    ribBuf.position(3);
    glVertexAttribPointer(rgb,3,GL_FLOAT,false,24,ribBuf);
    glDrawArrays(GL_LINES,0,ribCount/6);
  }

  static final int[] TAIL_EDGE = {2, 7, 4, 9};

  void snake(Game g, float ox, float oz){snake(g,ox,oz,g.frac);}
  // Read older positions only when every needed leg was actually committed,
  // agrees with all readable official body cells, and is one flat straight line.
  static int retainedStraightTail(Game g,int deepest,int leading) {
    if(deepest<g.length||deepest<2||g.presentationBodyCell(deepest)<0||g.head!=g.presentationBodyCell(0)
        ||g.presentationLegFrom!=leading||g.presentationBodyCell(1)!=leading)return -1;
    int h=g.head,next=g.presentationBodyCell(1),face=g.face(h);
    if(!g.onMap(h)||g.gap(h)||!g.onMap(next)||g.gap(next)||g.face(next)!=face)return -1;
    int dx=g.gridX(h)-g.gridX(next),dz=g.gridZ(h)-g.gridZ(next);
    if(Math.abs(dx)+Math.abs(dz)!=1)return -1;
    for(int i=1;i<=deepest;i++){
      int cell=g.presentationBodyCell(i);
      if(!g.onMap(cell)||g.face(cell)!=face||g.gap(cell)||(i<g.length&&g.body[i]!=cell)
          ||g.gridX(cell)!=g.gridX(h)-i*dx||g.gridZ(cell)!=g.gridZ(h)-i*dz)return -1;
    }
    return deepest;
  }
  void snake(Game g, float ox, float oz,float presentationFrac) {
    // SIS 3efac..3f04c and 3f5c4..3f644 use one CLevel column matrix per ring.
    rigidSnakeColumns=nativeFaceWorld&&original.terrain.mode==7;
    boolean introMaterial = nativeFaceWorld && OriginalOpeningMaterial.snakeOutline(g);
    int color = OriginalOpeningMaterial.faceColor(introMaterial, g.shield > 0);
    int edgeColor = OriginalOpeningMaterial.edgeColor(introMaterial);
    int targetFace=g.face(g.head);
    int sourceFace=RuntimeCamera.precedingFace(g);
    boolean crossing=nativeFaceWorld&&targetFace!=sourceFace;
    float angle=crossing?g.heading*g.stepAngle():g.angle;
    float dx = (float) cos(angle), dz = (float) sin(angle), x = 0, z = 0;
    // Body+128 is centered at ±4096 Q12 on the respective native face.
    // Keep Android mesh scale/shape adaptation, but move its ring origin
    // with the same physical position supplied to the original camera.
    float datum=nativeFaceWorld?.5f:0f;
    float headY=nativeFaceWorld?RuntimeCamera.localHeadY(g):0f;
    float headTilt=crossing?OriginalSnakeHeadPose.tilt(sourceFace,targetFace,RuntimeCamera.faceStepQ12(g)):0f;
    section(SnakeMesh.HEAD, 0, 0, 0, dx, dz, headY, headTilt);
    faceSet(SnakeMesh.HEAD_F, color);
    ridges(SnakeMesh.HEAD_EDGE, edgeColor);
    float left = (g.units - 1) * .25f, by = headY, bn = headTilt;
    float oppositeTilt=crossing?OriginalSnakeHeadPose.localBodyTilt(true):(float)PI;
    float ringDue=nativeFaceWorld?OriginalSnakeRingStations.firstDistance(presentationFrac):.5f;
    boolean ordinaryBody=nativeFaceWorld&&!crossing
        &&!g.training&&!g.wait&&!g.launching&&!g.dying()&&g.respawn==null&&!g.done&&!g.over&&g.flip==0;
    boolean planarBodyResidual=ordinaryBody&&g.rawMode==2&&g.dirs==4;
    boolean playing=ordinaryBody&&!g.ending&&!original.opening();
    int trail=playing?g.curvedPresentationLength():0;
    boolean followLeg=playing&&(planarBodyResidual||g.rawMode==7&&g.dirs==6);
    // Walk directly from the interpolated head. Adding the unconsumed quarter
    // and undoing it on individual legs loses the last ring and skips corners.
    if(trail>0)ringDue=OriginalSnakeRingStations.VISIBLE_INTERVAL;
    float ringResidual=(planarBodyResidual||followLeg)?ringDue-OriginalSnakeRingStations.VISIBLE_INTERVAL:0f;
    int retained=planarBodyResidual&&presentationFrac>=0&&presentationFrac<1
        ?retainedStraightTail(g,1+(int)Math.ceil(max(0,left-presentationFrac)),RuntimeCamera.geometryPrevious(g)):-1;
    if(trail>0)retained=trail-1;
    int knownCount=retained>=0?retained+1:g.length;
    // A partial movement tick can leave as little as 1/16384 of a cell.
    float endEpsilon=trail>0?OriginalSnakeRingStations.EPS:.001f;
    float stepEpsilon=trail>0?OriginalSnakeRingStations.EPS:.0001f;
    for (int i = 1; left > endEpsilon; i++) {
      boolean known = i < knownCount;
      int from=known?(retained>=0?g.presentationBodyCell(i-1):g.body[i-1]):-1;
      int to=known?(retained>=0?g.presentationBodyCell(i):g.body[i]):-1;
      float ax = known ? g.dx(from,to) + (i == 1 ? ox : 0) : dx * left;
      float az = known ? g.dz(from,to) + (i == 1 ? oz : 0) : dz * left;
      if(known && ((boundedBoard()||curve.curved()) && abs(g.x(from)-g.x(to))>g.n/2f || boundedBoard()&&abs(g.z(from)-g.z(to))>g.n*.4f)) {
        x=renderDx(g,to,g.head)-ox; z=renderDz(g,to,g.head)-oz;
        by=datum+BoardGeometry.surface(g.face(to),activeFace);
        bn=g.face(to)!=activeFace?oppositeTilt:0f;
        section(SnakeMesh.RING,0,x,z,dx,dz,by,bn);
        float skip=min(left,nativeFaceWorld&&i==1?presentationFrac:1f);
        left-=skip;
        if(nativeFaceWorld)ringDue=OriginalSnakeRingStations.skipGap(ringDue,skip);
        continue;
      }
      float endY = known ? datum+BoardGeometry.surface(g.face(to),activeFace) : by;
      float endN = known ? (g.face(to)!=activeFace?oppositeTilt:0f) : bn;
      float startY=by, startN=bn;
      float horizontal = (float) sqrt(ax * ax + az * az);
      float span = max(horizontal, abs(endY-startY));
      if (span < stepEpsilon) continue;
      if (horizontal > stepEpsilon) { dx = ax / horizontal; dz = az / horizontal; }
      // Native body history spacing is measured in motion phases, not distance in
      // the curved scene. Carry the next retained even ring across cell boundaries.
      float phaseSpan=nativeFaceWorld&&known?(i==1?presentationFrac:1f):span;
      if(phaseSpan<stepEpsilon)continue;
      float travelled=0, distance=min(phaseSpan,left);
      if(!nativeFaceWorld)ringDue=.5f;
      while (distance > stepEpsilon) {
        float step = min(ringDue,distance);
        x -= ax * step / phaseSpan;
        z -= az * step / phaseSpan;
        travelled += step;
        by=startY+(endY-startY)*travelled/phaseSpan;
        bn=startN+(endN-startN)*travelled/phaseSpan;
        left -= step;
        distance -= step;
        ringDue-=step;
        boolean visibleRing=ringDue<=OriginalSnakeRingStations.EPS;
        if(visibleRing)ringDue=OriginalSnakeRingStations.VISIBLE_INTERVAL;
        // The tail-cap geometry needs a final section, but a clipped partial
        // ring (or an ordinary cell border) is not an extra white seam.
        if(nativeFaceWorld&&!visibleRing&&left>endEpsilon)continue;
        float tx = dx, tz = dz;
        if(trail>0&&known){
          // Centre the tangent on this section, including a clipped cap.
          // Sample 1/8 cell on either side of the actual path position.
          boolean older=phaseSpan-travelled<travelled;
          float overlap=.125f-(older?phaseSpan-travelled:travelled);
          int k=older?i+1:i-2;
          if(overlap>0&&k>=0&&k<trail){
            int other=g.presentationBodyCell(k),pivot=older?to:from;
            float w=older?overlap:-overlap;
            float mx=dx*(.25f-overlap)+w*g.dx(pivot,other);
            float mz=dz*(.25f-overlap)+w*g.dz(pivot,other);
            float len=(float)sqrt(mx*mx+mz*mz);
            if(len>.01f){tx=mx/len;tz=mz/len;}
          }
          if(left<=endEpsilon){dx=tx;dz=tz;}
        }else if (distance < .0001f && left > endEpsilon && i + 1 < knownCount) {
          int next=retained>=0?g.presentationBodyCell(i+1):g.body[i+1];
          float mx = dx + g.dx(to,next), mz = dz + g.dz(to,next);
          float len = (float) sqrt(mx * mx + mz * mz);
          if (len > .01f) {
            tx = mx / len;
            tz = mz / len;
          }
        }
        // SIS 3f3d4–3f494 keeps the selected even records, but adds each
        // record's own position/angle vectors times the unconsumed quarter.
        // Preserve the ring schedule and the tail. On adjacent same-face legs,
        // approximate the tangent by sampling the path 1/8 step on either side.
        float rx=x,rz=z;
        if(ringResidual>0&&visibleRing&&known&&(retained>=0?left>endEpsilon:left>=OriginalSnakeRingStations.RECORD_PHASE)
            &&by==headY&&bn==headTilt&&travelled>=ringResidual
            &&Math.abs(horizontal-phaseSpan)<1e-4f
            &&g.onMap(from)&&g.onMap(to)&&g.face(from)==targetFace
            &&g.face(to)==targetFace&&!g.gap(from)&&!g.gap(to)) {
          if(followLeg&&abs(g.gridX(from)-g.gridX(to))<=1&&abs(g.gridZ(from)-g.gridZ(to))<=1) {
            rx+=ringResidual*g.dx(from,to);
            rz+=ringResidual*g.dz(from,to);
            boolean older=distance<.0001f;
            float overlap=.125f-(older?ringResidual:travelled-ringResidual);
            int k=older?i+1:i-2;
            if(k>=0&&k<knownCount&&(older||overlap>0)) {
              int other=retained>=0?g.presentationBodyCell(k):g.body[k],pivot=older?to:from;
              if(g.onMap(other)&&!g.gap(other)&&g.face(other)==targetFace
                  &&abs(g.gridX(other)-g.gridX(pivot))<=1&&abs(g.gridZ(other)-g.gridZ(pivot))<=1) {
                float w=max(0,overlap)*(older?1:-1);
                float mx=dx*(.25f-abs(w))+w*g.dx(pivot,other);
                float mz=dz*(.25f-abs(w))+w*g.dz(pivot,other);
                float len=(float)sqrt(mx*mx+mz*mz);
                if(len>.01f) {tx=mx/len;tz=mz/len;}
              }
            }
          } else if(planarBodyResidual&&tx==dx&&tz==dz) {
            rx+=dx*ringResidual;
            rz+=dz*ringResidual;
          }
        }
        section(SnakeMesh.RING, 15, rx, rz, tx, tz, by, bn);
        faceSet(SnakeMesh.BODY_F, color);
        if(visibleRing||!nativeFaceWorld) {
          if(nativeFaceWorld&&ribStencil) {
            // 3f828: previous vertex table +5 selects 7–8 and 8–9 only.
            for(int ribVertex:OriginalSnakeRib.TRANSVERSE)snakeRibVertex(ribVertex,edgeColor);
            // 3f84c joins rings, and keeps the existing longitudinal appearance.
            ridges(OriginalSnakeRib.LONGITUDINAL,edgeColor);
          }else ridges(SnakeMesh.RING_EDGE,edgeColor);
        }
        System.arraycopy(part, 15, part, 0, 15);
        if(rigidSnakeColumns){
          System.arraycopy(snakePartWorld,15,snakePartWorld,0,15);
          System.arraycopy(snakePartBasis,20,snakePartBasis,0,20);
        }
      }
    }
    section(SnakeMesh.TAIL, 0, x, z, dx, dz, by, bn);
    faceSet(SnakeMesh.TAIL_F, color);
    ridges(TAIL_EDGE, edgeColor);
    rigidSnakeColumns=false;
  }

  void nativeGiantEnergy(float x,float z,int age) {
    boolean staticPreview=staticEnergyPreview();
    int phase=OriginalEnergyPose.angle(age);
    float co=OriginalIntro.trig(phase,true)/4096f;
    float si=OriginalIntro.trig(phase,false)/4096f;
    float scale=PickupMesh.giantBirth(staticPreview?8:age)*(original==null?.5f:1f);
    // 0x47644–0x476e0 computes the center in the terrain's local frame.
    // 0x47124–0x47134 copies only that translation into the full three-axis
    // model transform: a curved column must not rotate each model vertex.
    boolean save=nativeTerrainPass;
    if(original!=null){nativeTerrainPass=true;original.beginCell(x,z);}
    project(x,.5f,z);
    float cx=projected[0],cy=projected[1],cz=projected[2];
    if(original!=null)original.endCell();
    nativeTerrainPass=save;
    int[] vv=PickupMesh.VERTICES,ff=PickupMesh.FACES;
    for(int index:ff){
      int a=index*3;
      OriginalEnergyPose.rotate(vv[a]/4096f,vv[a+1]/4096f,vv[a+2]/4096f,scale,co,si,energyPoint);
      emitWorld(cx+energyPoint[0],cy+energyPoint[1],cz+energyPoint[2],
          PickupMesh.giantVertexColor(index),1f);
    }
  }

  void pickup(int style, float x, float y, float z, float time, int energyTick) {
    final int probeBefore=count;
    if (style == 5) mesh("sheild", x, y + .58f, z, time * 2, .86f, 0x31edff, 0);
    else if (style == 6) mesh("tunnel", x, y + .57f, z, time * 2, .56f, 0xffb833, 0);
    else if (style == 7) mesh("teleport", x, y + .62f, z, time * 2, .62f, 0xf382ff, 0);
    else if(style==0) {
      // CPickup 0x11000 resolves resource index 0, archive pickup.bix.
      energyMesh("pickup",x,.50f,z,energyTick,OriginalEnergyPose.ORDINARY_TINT);
    } else if(PickupMesh.isGiant(style))nativeGiantEnergy(x,z,energyTick);
    else {
      int color = style == 2 ? 0xff2a11 : 0x35ff0b;
      // Compatibility fallback for non-giant pickup styles not covered here.
      if(original!=null)original.beginCell(x,z);
      float size = style == 1 || style == 3 ? .42f : .32f;
      float cs=(float)cos(time*2), sn=(float)sin(time*2);
      int[] vv=PickupMesh.VERTICES, ff=PickupMesh.FACES;
      for(int j=0;j<ff.length;j+=3) {
        for(int k=0;k<3;k++) {
          int a=ff[j+k]*3;float px=vv[a]/4096f,py=vv[a+1]/4096f,pz=vv[a+2]/4096f;
          tri[k*3]=x+size*(px*cs-pz*sn);tri[k*3+1]=y+.50f+size*py;tri[k*3+2]=z+size*(px*sn+pz*cs);
        }
        litTriangle(tri,color,1);
      }
      if(original!=null)original.endCell();
    }
    if(countProbeMap && count>probeBefore){
      if(style==0)probeEnergy++;
      else if(style==1||style==3)probeMax++;
    }
  }

  static final String[] FX_NAMES={"pickup_explosion","wall_explosion","snake_explosion","seeker_explode","sheild_explosion","tunnel_explosion","teleport_explosion"};
  static final int[] FX_COLORS={0xaaff33,0xe22bbe,0xff3920,0xffb820,0x31edff,0xffb833,0xf382ff};
  // Android-only level browser composition. The geometry is the same recovered
  // terrain as PLAY; framing is not claimed to reproduce the native menu.
  void includePreviewPoint(float x,float y,float z){
    float a=view[0]*x+view[4]*y+view[8]*z+view[12];
    float b=view[1]*x+view[5]*y+view[9]*z+view[13];
    previewExtents[0]=min(previewExtents[0],a);previewExtents[1]=max(previewExtents[1],a);
    previewExtents[2]=min(previewExtents[2],b);previewExtents[3]=max(previewExtents[3],b);
  }
  void fitSelectionPreview(Game g,int origin,float aspect) {
    // Fixed chart view, never the body-relative PLAY camera. Preserve
    // pitch/distance, keep X left-to-right, and put increasing DAT Z up:
    // L36's authored n/A caps are at z57-58, not z49-50.
    Matrix.setLookAtM(view,0,0,194,(float)hypot(36,67), 0,0,0, 0,1,0);
    Matrix.scaleM(view,0,1,1,-1); // identical orientation on both faces, SELECT only
    previewExtents[0]=previewExtents[2]=Float.POSITIVE_INFINITY;
    previewExtents[1]=previewExtents[3]=Float.NEGATIVE_INFINITY;
    for(int k=0;k<count;k+=6)includePreviewPoint(data[k],data[k+1],data[k+2]);
    // Include the entire rectangular chart's boundary even if a corner or edge is
    // a true hole; do not recenter on whichever fragments survived the hole mask.
    final float ox=g.x(origin),oz=g.z(origin),edgeZ=g.dirs==6?4729/8192f:.5f;
    for(int col=0;col<g.n;col++)for(int edge=0;edge<2;edge++){
      int row=edge==0?0:g.n-1;
      int p=g.idx(col,row,activeFace);
      float x=g.x(p)-ox,z=g.z(p)-oz;
      original.beginCell(x,z);
      for(int j=-1;j<=1;j+=2){
        project(x+j*.5f,0,z+(row==0?-edgeZ:edgeZ));
        includePreviewPoint(projected[0],projected[1],projected[2]);
      }
      original.endCell();
    }
    float spanX=max(1,previewExtents[1]-previewExtents[0]),spanY=max(1,previewExtents[3]-previewExtents[2]);
    float midX=(previewExtents[0]+previewExtents[1])*.5f,midY=(previewExtents[2]+previewExtents[3])*.5f;
    float sy=min(1.82f*aspect/spanX,.74f/spanY),halfH=1/sy,halfW=aspect*halfH;
    Matrix.orthoM(proj,0,midX-halfW,midX+halfW,midY-halfH,midY+halfH,.25f,440);
    proj[13]-=.10f; // Fits between the level captions and controls.
    Matrix.multiplyMM(vp,0,proj,0,view,0);
  }

  private final OriginalSegmentPresentation segmentPresentation=new OriginalSegmentPresentation();
  private final OriginalSegmentPresentation curvedWallPresentation=new OriginalSegmentPresentation(true);
  private Game deathTerrainOwner;
  private OriginalRespawnTimeline deathTerrainSequence;
  private boolean deathTerrainWritten;
  private boolean deathTerrainBeforeWorld(Game g) {
    OriginalRespawnTimeline current=g.respawn;
    boolean terminal=g.over&&g.lives==0;
    boolean opening=g.runtimeCamera!=null&&g.runtimeCamera.opening();
    if(deathTerrainOwner!=g||opening||(current!=null&&current!=deathTerrainSequence)
        ||(current==null&&!terminal)){
      deathTerrainOwner=g;
      deathTerrainSequence=current;
      deathTerrainWritten=false;
    }
    return deathTerrainWritten;
  }
  private void deathTerrainAfterWorld(Game g) {
    // SIS 2f078 submits the world first. Phase 1 then writes CLevel+0x1265c
    // at 2f0e4, so only a subsequent frame can see it. This is not a tick flag.
    OriginalRespawnTimeline r=g.respawn;
    if(host.screen==Main.PLAY&&host.running&&r!=null&&r.state==10&&r.phase==1)
      deathTerrainWritten=true;
  }
  void render(Game g) {
    boolean curveWall=host.screen==Main.PLAY||host.screen==Main.PAUSE;
    curveWall=curveWall&&OriginalSegmentPresentation.curveEligible(g);
    long elapsed=host.presentationElapsed(g);
    float flatFrac=segmentPresentation.sample(g,elapsed);
    float curveFrac=curvedWallPresentation.sample(curveWall?g:null,elapsed);
    float presentationFrac=curveWall?curveFrac:flatFrac;
    count = lineCount = ribCount = 0;
    submittedBursts.clear();
    renderedGame=g;
    countProbeMap=host.frameProbeGame==g;
    probeHole=probeHoleFaces=probeWallHard=probeWallSoft=probeEnergy=probeMax=probeChannel=0;
    selectionPreview=host.screen==Main.SELECT;
    int entryFace=g.face(g.head);
    if(selectionPreview&&selectionGame!=g)selectionFace=SelectionMapFace.choose(g,entryFace);
    int mapFace=selectionPreview?selectionFace:entryFace;
    final int boardOrigin=selectionPreview?g.idx(g.n/2,g.n/2,mapFace):g.head;
    original=g.runtimeCamera;
    nativeFaceWorld=!selectionPreview&&original!=null;
    if(selectionPreview){
      if(selectionGame!=g){selectionGame=g;selectionGeometry=new RuntimeCamera(g,g.levelCamera,0,true);}
      original=selectionGeometry;
      original.beginGeometryAt(g.x(boardOrigin),g.z(boardOrigin));
    }else if(original!=null){
      if(curveWall)original.beginCurvedWallGeometry(g,presentationFrac);
      else original.beginPlayGeometry(g,presentationFrac,elapsed>=0);
    }
    final boolean deathWire=deathTerrainBeforeWorld(g);
    final boolean wireBoard=!selectionPreview&&original!=null
        &&(deathWire||OriginalOpeningMaterial.terrainOutline(g,original.introTerrainFlag()));
    boolean menu = host.screen == Main.MENU,
        preview = host.screen == Main.INTRO || host.screen == Main.SELECT;
    int camera = host.camera;
    float time = g.visualClock, asp = width / (float) height;
    int side=mapFace;
    activeFace = drawFace = side;
    curve = new BoardGeometry.Curve(g.rawMode,g.n,side,1024);
    boolean hex = g.dirs == 6;
    int prev = RuntimeCamera.geometryPrevious(g);
    float ox = g.dx(prev, g.head) * (1 - presentationFrac), oz = g.dz(prev, g.head) * (1 - presentationFrac);
    if((boundedBoard()||curve.curved()) && abs(g.x(prev)-g.x(g.head))>g.n/2f) ox=0;
    if(boundedBoard()&&abs(g.z(prev)-g.z(g.head))>g.n*.4f)oz=0;
    if(selectionPreview)ox=oz=0;
    float frameDt=cameraGame==g?max(0,min(.1f,time-lastClock)):0;
    cameraPeek=cameraGame==g?VisualMotion.approach(cameraPeek,g.peek,frameDt,14):g.peek;
    float camAngle = menu ? time * .14f : preview ? .8f + time * .22f : g.angle + cameraPeek;
    float forward = (float) cos(camAngle), right = (float) sin(camAngle);
    float dist = camera == 0 ? 6.35f : camera == 1 ? 8.9f : 12,
        back = camera == 0 ? 3.05f : camera == 1 ? 3.8f : .04f;
    float ahead = camera == 2 ? 1 : camera == 1 ? 1.1f : 1.8f;
    if (menu) {
      dist = 6;
      back = 6;
      ahead = 1;
    }
    if (preview) {
      dist = g.training ? 14 : 18;
      back = g.training ? 10 : 12;
      ahead = 0;
    }
    if (side == 0) right = -right;
    float targetOrtho=camera==2&&!menu&&!preview?1:0;
    float dt=frameDt;
    if(cameraGame!=g || previousScreen!=host.screen && (menu||preview)){
      cameraDistance=dist;cameraBack=back;cameraAhead=ahead;cameraOrtho=targetOrtho;
    }else{
      cameraDistance=VisualMotion.approach(cameraDistance,dist,dt,12);
      cameraBack=VisualMotion.approach(cameraBack,back,dt,12);
      cameraAhead=VisualMotion.approach(cameraAhead,ahead,dt,12);
      cameraOrtho=VisualMotion.approach(cameraOrtho,targetOrtho,dt,12);
    }
    cameraGame=g;previousScreen=host.screen;lastClock=time;
    dist=cameraDistance;back=cameraBack;ahead=cameraAhead;
    float roll=VisualMotion.flipAngle(g.flip),sr=(float)sin(roll),cr=(float)cos(roll);
    boolean overhead=cameraOrtho>.5f;
    float extent=min(15f,6.25f/asp),offset=.29f*extent;
    float shift=offset*cameraOrtho;
    // Rotate both eye and up vector about the local forward axis. At the pole
    // the up vector retains its forward component, including during a face flip.
    float pitchBack=back+ahead;
    float norm=(float)hypot(dist,pitchBack),uy=pitchBack/norm,uf=dist/norm;
    Matrix.setLookAtM(view,0,
        (shift-back)*forward-right*(dist+BoardGeometry.SEPARATION/2)*sr,
        -BoardGeometry.SEPARATION/2+(dist+BoardGeometry.SEPARATION/2)*cr,
        (shift-back)*right+forward*(dist+BoardGeometry.SEPARATION/2)*sr,
        (shift+ahead)*forward,0,(shift+ahead)*right,
        uf*forward-uy*right*sr,uy*cr,uf*right+uy*forward*sr);
    Matrix.perspectiveM(proj,0,asp<1?67:51,asp,.25f,80);
    if(cameraOrtho>0.0001f){
      Matrix.orthoM(orthoProj,0,-extent*asp,extent*asp,-extent,extent,.25f,80);
      // Normalize homogeneous scale at the focus plane before interpolation.
      for(int i=0;i<16;i++)proj[i]=VisualMotion.mix(proj[i]/norm,orthoProj[i],cameraOrtho);
    }
    if (side == 0) Matrix.scaleM(view, 0, 1, 1, -1);
    Matrix.multiplyMM(vp, 0, proj, 0, view, 0);
    if(!selectionPreview&&original!=null){original.matrices(originalCanvas,vp,view);overhead=original.chain.camera.mode==0;}
    int radius = preview ? min(9, g.n / 2) : overhead ? 21 : 14;
    int hx = g.gridX(boardOrigin), hz = g.gridZ(boardOrigin);
    float row = g.gridRowSpacing();
    // Fade world colors before the player pass, without changing geometry,
    // simulation, camera, depth fog, or the existing cutoff.
    final boolean fadeTerrain=host.screen==Main.PLAY&&!g.training&&!g.done&&!g.over
        &&g.respawn==null&&original!=null&&!original.opening()&&!wireBoard&&g.n>2*radius+1;
    // CLevel stores base and mutable per-cell colors; route lighting is not a white ribbon.
    final Game.WhiteDraw[] white=g.whiteDrawSnapshot();
    if(host.screen==Main.PLAY)SisEffects.mark(g);
    if(white==null) {
      // No live world ticks are run for menu/selection cards; retain their
      // existing route illustration, keeping it out of live ground state.
      if(previewPathColors.length!=g.colors.length)previewPathColors=new int[g.colors.length];
      Arrays.fill(previewPathColors,-1);
      int pulse=(int)(time*8);
      for(Game.Rule rule:g.rules)if(rule.on&&rule.point>=0){
        int[] path=g.routes[rule.point];int remaining=path.length-rule.progress;
        if(path.length>1)for(int k=rule.progress;k<path.length;k++){
          int p=path[k];
          if(p>=0&&p<previewPathColors.length)
            previewPathColors[p]=PathLight.color(remaining,k-rule.progress,pulse);
        }
      }
    }
    int terrainFace=original!=null&&!selectionPreview?TerrainChart.visibleFace(g):activeFace;
    terrainFadeRadius=fadeTerrain?radius:0;terrainFadeRow=row;
    for (int layer=0;layer<(g.doubleSided || g.flip>0 ? 2:1);layer++) {
    side = drawFace = layer==0 ? terrainFace : 1-terrainFace;
    terrainWire=wireBoard;
    if(TerrainChart.paintsTerrainLayer(layer,original!=null)){
    nativeTerrainPass=original!=null;
    for (int dz = selectionPreview?-hz:-radius; dz <= (selectionPreview?g.n-1-hz:radius); dz++)
      for (int dx = selectionPreview?-hx:-radius; dx <= (selectionPreview?g.n-1-hx:radius); dx++) {
        if (g.training && (dx == -radius || dz == -radius)) continue;
        if((boundedBoard()||curve.curved())&&(hx+dx<0||hx+dx>=g.n))continue;
        if(boundedBoard()&&(hz+dz<0||hz+dz>=g.n))continue;
        // Each periodic cell appears once. Tile vertices stay in the chosen chart.
        if(original!=null&&original.terrain.mode==2&&(dx<-(g.n/2)||dx>(g.n-1)/2||dz<-(g.n/2)||dz>(g.n-1)/2))continue;
        if(g.edgeMode()&&!edgeMapCellExists(g,hx+dx,hz+dz))continue;
        int p = g.idx(hx + dx, hz + dz, side);
        float x = original==null ? dx-ox+g.gridRowOffset(hz+dz)-g.gridRowOffset(hz) : renderDx(g,p,boardOrigin)-ox;
        float z = original==null ? dz*row-oz : renderDz(g,p,boardOrigin)-oz;
        int t=g.tile(p);
        int routeColor=white==null?previewPathColors[p]:g.nativeRouteFloorColor(p);
        int c=routeColor<0?g.colors[p]:routeColor;
        if(host.screen==Main.PLAY&&!wireBoard)c=SisEffects.tint(g,p,c,routeColor);
        // SIS 0x360a4/0x36ebc: hole bit rejects terrain on both faces.
        // This guard is before both the floor and the vertical wall mesh.
        if (!OriginalFloorSurface.paintsTerrain(g,p)) {
          if(countProbeMap){probeHole++;probeHoleFaces|=1<<side;}
          continue;
        }
        // Plain CLevel terrain uses an opaque dark outer ring and a bright inset.
        // Route/speed/wall branches keep their own geometry.
        if(original!=null)original.beginCell(x,z);
        if(t==2||t==3) {
          int pulseQ12=OriginalSpeedTile.pulse(g.ticks);
          terrainRing(x,z,0,OriginalSpeedTile.color(t,pulseQ12),hex,OriginalSpeedTile.scale(pulseQ12));
        } else if((OriginalFloorSurface.ordinaryTile(t)&&(white==null||routeColor<0))||
            (OriginalFloorSurface.authoredRouteTile(t)&&routeColor<0))ordinaryTerrainFloor(x,z,c,hex);
        else terrainRing(x,z,0,c,hex);
        if (t == 0 || t == 1) {
          int wall = g.solid(p) ? 0xba008d : 0xff7a16;
          terrainWall(x,z,wall,hex,g.solid(p));
          if(countProbeMap){if(g.solid(p))probeWallHard++;else probeWallSoft++;}
        }
        if(original!=null)original.endCell();
      }
    nativeTerrainPass=false;
    }
    terrainWire=false;
    for (Game.Rule rule : g.rules)
      if (rule.on && rule.point >= 0) {
        int j = rule.point;
        int[] path = g.routes[j];
        // A multi-cell route is map material, not an opposite-face CPickup.
        if(original!=null&&layer!=0&&path.length>1)continue;
        for (int k = rule.progress; k < path.length; k++) {
          int p = path[k];
          if (p < 0 || p / g.area != side) continue;
          int t = g.tile(p);
          if (t == 8 || t == 9 || (!preview && p == g.head && t == 15)) continue;
          float x = renderDx(g,p,boardOrigin) - ox, z = renderDz(g,p,boardOrigin) - oz;
          if (!selectionPreview&&(abs(x)>radius||abs(z)>radius)) continue;
          float bob = (float) sin(time * 4 + j) * .085f;
          if (path.length > 1) {
            if(countProbeMap)probeChannel++;
            // CLevel intermediate/start/end flags select a floor primitive.
            // The floor emission already used the route's animated cell color.
            if(k==rule.progress || (rule.progress==0 && k==path.length-1))
              if(white==null)mesh("trigger_pickup",x,.105f,z,0,1,0x31feff,0);
          } else {
            if(white!=null&&g.nativeWhiteSwitch(rule))continue;
            int s = g.style[j];
            if(s!=0&&!PickupMesh.isGiant(s))tile(x, z, .016f, .32f, 0x000000, .6f, hex);
            if (t >= 24 && t <= 34) {
              String key = "letter_" + "snakesnokia".charAt(t - 24);
              mesh(
                  key,
                  x,
                  .65f + bob,
                  z,
                  camAngle - 1.57f + .4f * (float) sin(time * 2),
                  .75f,
                  0xffd432,
                  0);
            } else if (t == 35) mesh("1up", x, .68f + bob, z, time * 2, .45f, 0xffff22, 0);
            else pickup(s, x, bob, z, time, g.pickupVisualAge(rule));
          }
        }
      }
    if(white!=null)for(Game.WhiteDraw slot:white) {
      int p=slot.cell;
      if(!g.onMap(p)||g.face(p)!=side)continue;
      float x=renderDx(g,p,boardOrigin)-ox,z=renderDz(g,p,boardOrigin)-oz;
      if(!selectionPreview&&(abs(x)>radius||abs(z)>radius))continue;
      nativeWhitePlate(slot,x,z,side);
    }
    for (Game.Drop d : g.drops) {
      if (d.pos / g.area != side) continue;
      float x = renderDx(g,d.pos,boardOrigin) - ox, z = renderDz(g,d.pos,boardOrigin) - oz;
      if (!selectionPreview&&(abs(x)>radius||abs(z)>radius)) continue;
      if(d.type!=0&&!PickupMesh.isGiant(d.type))tile(x, z, .016f, .32f, 0x000000, .6f, hex);
      pickup(d.type, x, (float) sin(time * 4 + d.pos) * .085f, z, time, g.pickupVisualAge(d));
    }
    for (int i = 0; i < g.foes.size(); i++) {
      int p = g.foes.get(i);
      if (p < 0 || p / g.area != side) continue;
      mesh(
          g.isThief(i) ? "seeker" : "snake_seeker",
          renderDx(g,p,boardOrigin) - ox,
          .15f,
          renderDz(g,p,boardOrigin) - oz,
          time,
          .58f,
          0xffc215,
          time * 1.5f);
    }
    if(!preview)for(OriginalPickupRetirement.Burst b:g.pickupRetirements.active)
      if(g.face(b.cell)==side&&nativeRetirement(b,
          g.pickupRetirements.visibleFrame(b,host.screen==Main.PLAY&&host.running),renderDx(g,b.cell,boardOrigin)-ox,
          renderDz(g,b.cell,boardOrigin)-oz))submittedBursts.add(b);
    for (int i = 0; i < g.fx.length; i++)
      if (g.fxTime[i] > 0) {
        int p = g.fx[i];
        if(p<0 || g.face(p)!=side) continue;
        float age = VisualMotion.clamp(1 - g.fxTime[i] / g.fxDuration[i]);
        int kind=g.fxType[i];
        String[] names=FX_NAMES;
        float fade=1-VisualMotion.ease((age-.82f)/.18f);
        mesh(names[kind],renderDx(g,p,boardOrigin)-ox,.5f,renderDz(g,p,boardOrigin)-oz,0,
            kind>=4?.5f:1,FX_COLORS[kind],age,false,fade);
      }
    }
    drawFace = activeFace;
    terrainFadeRadius=0;
    worldBeforeSnake=count/6;
    if(!preview){
      if(!g.respawnHidesSnake())snake(g,ox,oz,presentationFrac);
      else if(g.death.flashStrength()>0)
        // The old BIX remains a presentation adapter for the native-style
        // death clock; native CExplosion trajectories are not replaced by it.
        mesh("snake_explosion",0,.5f,0,g.angle-(float)(PI/2),1,FX_COLORS[2],
            g.death.meshPhase(),false,g.death.flashStrength());
    }
    if(selectionPreview)fitSelectionPreview(g,boardOrigin,asp);
    buf.clear();
    buf.put(data, 0, count);
    buf.position(0);
    int[] tutorialRect=null;
    if(host.screen==Main.INTRO&&host.hud!=null){
      GameViewport v=host.hud.viewport;
      if(v!=null&&v.pixelWidth==width&&v.pixelHeight==height){
        tutorialRect=SisPresentationMath.tutorialBounds(width,height,v.left,v.top,v.width,v.height,v.unit);
        if(tutorialRect!=null){
          int w=tutorialRect[2]-tutorialRect[0],h=tutorialRect[3]-tutorialRect[1];
          SisPresentationMath.fitProjection(vp,width,height,w,h);
          glViewport(tutorialRect[0],height-tutorialRect[3],w,h);
        }
      }
    }
    try {
    glUniformMatrix4fv(mat, 1, false, vp, 0);
    glUniformMatrix4fv(modelView,1,false,view,0);
    glUniform1f(fog, selectionPreview?660:original!=null?64:preview ? 42 : VisualMotion.mix(17,25,cameraOrtho));
    glEnableVertexAttribArray(vertex);
    glEnableVertexAttribArray(rgb);
    glVertexAttribPointer(vertex, 3, GL_FLOAT, false, 24, buf);
    buf.position(3);
    glVertexAttribPointer(rgb, 3, GL_FLOAT, false, 24, buf);
    if(ribCount>0) {
      // Test the *unbiased* real endpoints against the scene before snake
      // surfaces write depth. A wall/floor-covered sample cannot be revealed
      // by the small native-style bias in the subsequent snake-only pass.
      glDrawArrays(GL_TRIANGLES,0,worldBeforeSnake);
      ribBuf.clear();ribBuf.put(ribData,0,ribCount);
      glEnable(GL_STENCIL_TEST);
      glStencilMask(1);
      glStencilFunc(GL_ALWAYS,1,1);
      glStencilOp(GL_KEEP,GL_KEEP,GL_REPLACE);
      glColorMask(false,false,false,false);
      glDepthMask(false);
      drawRibs();
      glColorMask(true,true,true,true);
      glDepthMask(true);
      glDisable(GL_STENCIL_TEST);
      buf.position(0);
      glVertexAttribPointer(vertex,3,GL_FLOAT,false,24,buf);
      buf.position(3);
      glVertexAttribPointer(rgb,3,GL_FLOAT,false,24,buf);
      glDrawArrays(GL_TRIANGLES,worldBeforeSnake,count/6-worldBeforeSnake);
      glEnable(GL_STENCIL_TEST);
      glStencilFunc(GL_EQUAL,1,1);
      glStencilOp(GL_KEEP,GL_KEEP,GL_KEEP);
      glDepthMask(false);
      glUniform1i(ribBias,original.chain.camera.mode==0?2:1);
      drawRibs();
      glUniform1i(ribBias,0);
      glDepthMask(true);
      glDisable(GL_STENCIL_TEST);
    }else glDrawArrays(GL_TRIANGLES,0,count/6);
    if(lineCount>0){
      lineBuf.clear();lineBuf.put(lines,0,lineCount);lineBuf.position(0);
      glVertexAttribPointer(vertex,3,GL_FLOAT,false,24,lineBuf);
      lineBuf.position(3);glVertexAttribPointer(rgb,3,GL_FLOAT,false,24,lineBuf);
      glDrawArrays(GL_LINES,0,lineCount/6);
    }
    } finally {
      if(tutorialRect!=null)glViewport(0,0,width,height);
    }
    if(nativeFaceWorld)deathTerrainAfterWorld(g);
  }

  public void onDrawFrame(GL10 gl) {
    synchronized (host) {
      Game g=host.game;
      float white=host.screen==Main.PLAY?SisEffects.light(g)/15f:0;
      glUseProgram(program);
      glClearColor(white,white,white,1);
      glUniform1f(completionLightUniform,white);
      glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT | (ribStencil?GL_STENCIL_BUFFER_BIT:0));
      RuntimeCamera cam=g==null?null:g.runtimeCamera;
      if(historyCamera!=cam){historyCamera=cam;historyTick=-1;}
      if(g==null||width<=0||height<=0){historyTick=-1;return;}
      int tick=cam==null?-1:cam.introTick();
      boolean opening=cam!=null&&cam.opening()&&historyW>0&&historyH>0;
      if(!opening||tick<historyTick)historyTick=-1;
      boolean historyUsed=opening&&cam.introFramebufferMode()==2&&historyTick>=0;
      if(historyUsed) drawHistory(tick!=historyTick);
      // Projection keeps square pixels while the full target reveals more world.
      render(g);
      if(host.screen==Main.PLAY&&host.running)
        for(OriginalPickupRetirement.Burst b:submittedBursts)g.pickupRetirements.submitted(b);
      if(opening)captureHistory(tick);
        if(host.frameProbeGame==g && ((host.screen==Main.PLAY&&original!=null)||host.screen==Main.SELECT)){
          // Compare the post-render state of this exact game, not a UI label.
          String state="case="+host.frameProbeCase+" camera="+(original==null?0:original.chain.camera.mode)
              +" opening="+(original!=null&&original.opening()?1:0)+" wait="+(g.wait?1:0)
              +" head="+g.head+" heading="+g.heading+" queue="+g.queue+" dirs="+g.dirs+" area="+g.area
              +" turns="+g.turnEvents+" turn="+g.lastRelativeTurn+" turn_heading="+g.lastTurnHeading
              +" triangles="+(count/18)+" lines="+(lineCount/12)
              +" matrix="+Integer.toHexString(java.util.Arrays.hashCode(vp))
              +" intro="+Math.max(0,tick)+" fbmode="+(cam==null?0:cam.introFramebufferMode())
              +" history="+(historyUsed?1:0)+" screen="+host.screen
              +" grid="+g.n+" terrain="+g.rawMode+" holes="+probeHole+" hole_faces="+probeHoleFaces
              +" soft="+probeWallSoft+" hard="+probeWallHard+" small="+probeEnergy+" large="+probeMax
              +" channel="+probeChannel;
          if(!state.equals(lastProbeFrame)){
            lastProbeFrame=state;
            android.util.Log.i("SnakesProbe",state);
          }
        }
    }
  }
}

