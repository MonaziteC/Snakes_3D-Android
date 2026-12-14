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
  RuntimeCamera original;
  Game renderedGame;
  float introFill=1, cellVisibility=1;
  Game probeReported, probePending;
  int probeDraws;
  float[] lines=new float[65536];
  FloatBuffer lineBuf=ByteBuffer.allocateDirect(lines.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();
  int lineCount;
  Game cameraGame;
  float lastClock, cameraDistance, cameraBack, cameraAhead, cameraOrtho, cameraPeek;
  int previousScreen=-1;
  final float[] orthoProj=new float[16];
  int[] pathColors=new int[0];
  BoardGeometry.Curve curve = new BoardGeometry.Curve(2,32,1,0);
  final float[] projected = new float[3];
  boolean boundedBoard(){return original!=null&&original.terrain.mode!=2;}
  float renderDx(Game g,int p,int q){return boundedBoard()||curve.curved()?g.x(p)-g.x(q):g.dx(p,q);}
  float renderDz(Game g,int p,int q){return boundedBoard()?g.z(p)-g.z(q):g.dz(p,q);}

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
            "uniform mat4 m, mv; uniform float f; attribute vec3 p,c; varying lowp vec3 shade; void"
                + " main(){gl_Position=m*vec4(p,1.);float"
                + " fade=smoothstep(f*.5,f,-(mv*vec4(p,1.)).z);shade=mix(c,vec3(0.),fade);}"));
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
    probeReported=probePending=null;probeDraws=0;
    mat = glGetUniformLocation(program, "m");
    fog = glGetUniformLocation(program, "f");
    modelView = glGetUniformLocation(program,"mv");
    vertex = glGetAttribLocation(program, "p");
    rgb = glGetAttribLocation(program, "c");
    glEnable(GL_DEPTH_TEST);
    glDepthFunc(GL_LEQUAL);
    glClearColor(0,0,0,1);
  }

  public void onSurfaceChanged(GL10 gl, int w, int h) {
    width = w;
    height = h;
    glViewport(0, 0, w, h);
  }

  void v(float x, float y, float z, int c, float l) {
    if (count + 6 > data.length) {
      data = Arrays.copyOf(data, data.length * 2);
      buf = ByteBuffer.allocateDirect(data.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
    }
    project(x,y,z);
    l*=introFill*cellVisibility;
    data[count++] = projected[0];
    data[count++] = projected[1];
    data[count++] = projected[2];
    data[count++] = min(1, ((c >> 16) & 255) * (l / 255));
    data[count++] = min(1, ((c >> 8) & 255) * (l / 255));
    data[count++] = min(1, (c & 255) * (l / 255));
  }

  void project(float x,float y,float z){
    float h=BoardGeometry.y(y,drawFace,activeFace);
    if(original!=null)original.world(renderedGame,x,h,z,projected);
    else curve.project(x,h,z,projected);
  }
  void lineV(float x,float y,float z){
    if(lineCount+6>lines.length){lines=Arrays.copyOf(lines,lines.length*2);lineBuf=ByteBuffer.allocateDirect(lines.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();}
    project(x,y+.007f,z);
    lines[lineCount++]=projected[0];lines[lineCount++]=projected[1];lines[lineCount++]=projected[2];
    float c=(1-introFill)*cellVisibility;lines[lineCount++]=c;lines[lineCount++]=c;lines[lineCount++]=c;
  }
  void edge(float x,float z,float a,float b,float y,float h){
    if(introFill>=1)return;lineV(x,y,z);lineV(a,h,b);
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
      quad(x - radius, z - radius, x + radius, z + radius, y, col, l);
      return;
    }
    float r = radius * 1.1547f;
    for (int i = 0; i < 6; i++) {
      edge(x+r*X[i],z+r*Z[i],x+r*X[i+1],z+r*Z[i+1],y,y);
      v(x, y, z, col, l);
      v(x + r * X[i], y, z + r * Z[i], col, l);
      v(x + r * X[i + 1], y, z + r * Z[i + 1], col, l);
    }
  }

  void side(float x, float z, float xx, float zz, float y, float yy, int c, float light) {
    edge(x,z,x,z,y,yy);edge(x,z,xx,zz,y,y);
    v(x, y, z, c, light * .55f);
    v(xx, y, zz, c, light * .55f);
    v(xx, yy, zz, c, light);
    v(x, y, z, c, light * .55f);
    v(xx, yy, zz, c, light);
    v(x, yy, z, c, light);
  }

  // Match the DAT grid topology for raised surfaces as well as floor cells.
  void prism(float x,float z,float r,float y,float h,int c,boolean hex) {
    if(hex){
      float rr=r*1.1547f;
      for(int i=0;i<6;i++)side(x+rr*X[i],z+rr*Z[i],x+rr*X[i+1],z+rr*Z[i+1],y,h,c,.70f+.23f*abs(X[i]));
    }else{
      side(x-r,z-r,x+r,z-r,y,h,c,.86f);side(x-r,z+r,x+r,z+r,y,h,c,.70f);
      side(x-r,z-r,x-r,z+r,y,h,c,.59f);side(x+r,z-r,x+r,z+r,y,h,c,.90f);
    }
    tile(x,z,h,r,c,1,hex);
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
  void litTriangle(float[] t,int c,float fade){
    float ux=t[3]-t[0],uy=t[4]-t[1],uz=t[5]-t[2],vx=t[6]-t[0],vy=t[7]-t[1],vz=t[8]-t[2];
    float nx=uy*vz-uz*vy,ny=uz*vx-ux*vz,nz=ux*vy-uy*vx;
    float lit=.56f+.44f*abs(nx*.30f+ny*.86f+nz*.40f)/(float)sqrt(nx*nx+ny*ny+nz*nz+1e-8f);
    for(int k=0;k<9;k+=3)v(t[k],t[k+1],t[k+2],c,lit*fade);
  }

  // Q12 constructor coordinates, scaled by 1/4 and two world units per board cell.
  final float[] part = new float[45];

  void section(int[] model, int offset, float x, float z, float dx, float dz, float baseY, float tilt) {
    for (int i = 0; i < model.length; i += 3) {
      float side = model[i] / 32768f, f = model[i + 2] / 32768f;
      float h=.165f-model[i+1]/32768f;
      float along=f*(float)cos(tilt)+h*(float)sin(tilt);
      part[offset+i]=x+along*dx-side*dz;
      part[offset+i+1]=baseY+h*(float)cos(tilt)-f*(float)sin(tilt);
      part[offset+i+2]=z+along*dz+side*dx;
    }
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
        v(part[i], part[i + 1], part[i + 2], color, lit);
      }
    }
  }

  // Thin ribbons for the original edge pairs, independent of hardware line-width support.
  void ridges(int[] edges) {
    for (int j = 0; j < edges.length; j += 2) {
      int a = edges[j] * 3, b = edges[j + 1] * 3;
      float x = part[a],
          y = part[a + 1] + .018f,
          z = part[a + 2],
          u = part[b],
          w = part[b + 1] + .018f,
          t = part[b + 2];
      if(introFill<1){lineV(x,y,z);lineV(u,w,t);}
      float dx = u - x, dz = t - z, scale = .016f / (float) sqrt(dx * dx + dz * dz + .000001f);
      float ex = dz * scale, ez = -dx * scale;
      v(x - ex, y, z - ez, 0xffffff, 1);
      v(x + ex, y, z + ez, 0xffffff, 1);
      v(u + ex, w, t + ez, 0xffffff, 1);
      v(u + ex, w, t + ez, 0xffffff, 1);
      v(u - ex, w, t - ez, 0xffffff, 1);
      v(x - ex, y, z - ez, 0xffffff, 1);
    }
  }

  static final int[] TAIL_EDGE = {2, 7, 4, 9};
  final SnakeTrail.Pose snakePose = new SnakeTrail.Pose();

  void snake(Game g) {
    int color = g.shield > 0 ? 0x37efff : 0xff130d;
    float dx = (float) cos(g.angle), dz = (float) sin(g.angle);
    section(SnakeMesh.HEAD, 0, 0, 0, dx, dz, 0, 0);
    faceSet(SnakeMesh.HEAD_F, color);
    ridges(SnakeMesh.HEAD_EDGE);

    // A stable head-relative arc-length lattice: never restart spacing at a cell edge.
    g.trail.prepare(g);
    float length = max(0, (g.units - 1) * .25f);
    int rings = SnakeTrail.ringCount(length);
    for (int i = 1; i <= rings; i++) {
      g.trail.pose(min(length, i * SnakeTrail.RING_SPACING), snakePose);
      section(SnakeMesh.RING, 15, snakePose.x, snakePose.z,
          snakePose.dx, snakePose.dz, snakePose.y, snakePose.tilt);
      faceSet(SnakeMesh.BODY_F, color);
      ridges(SnakeMesh.RING_EDGE);
      System.arraycopy(part, 15, part, 0, 15);
    }
    if (rings == 0) {
      snakePose.x = snakePose.z = snakePose.y = snakePose.tilt = 0;
      snakePose.dx = dx; snakePose.dz = dz;
    }
    // The tail cap must share exactly the final ring's orientation and center.
    section(SnakeMesh.TAIL, 0, snakePose.x, snakePose.z,
        snakePose.dx, snakePose.dz, snakePose.y, snakePose.tilt);
    faceSet(SnakeMesh.TAIL_F, color);
    ridges(TAIL_EDGE);
  }

  void pickup(int style, float x, float y, float z, float time) {
    if (style == 5) mesh("sheild", x, y + .58f, z, time * 2, .86f, 0x31edff, 0);
    else if (style == 6) mesh("tunnel", x, y + .57f, z, time * 2, .56f, 0xffb833, 0);
    else if (style == 7) mesh("teleport", x, y + .62f, z, time * 2, .62f, 0xf382ff, 0);
    else {
      int color = style == 2 || style == 3 ? 0xff2a11 : 0x35ff0b;
      // Actual CPickup topology; placement, scale, spin and tint remain port estimates.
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
    }
  }

  static final String[] FX_NAMES={"pickup_explosion","wall_explosion","snake_explosion","seeker_explode","sheild_explosion","tunnel_explosion","teleport_explosion"};
  static final int[] FX_COLORS={0xaaff33,0xe22bbe,0xff3920,0xffb820,0x31edff,0xffb833,0xf382ff};
  void render(Game g) {
    count = lineCount = 0;
    renderedGame=g;
    original=g.runtimeCamera;
    if(original!=null)original.beginGeometry(g);
    introFill=original==null?1:original.fill();
    boolean menu = host.screen == Main.MENU,
        preview = host.screen == Main.INTRO || host.screen == Main.SELECT;
    int camera = host.camera;
    float time=g.visualClock;
    int viewportY=0,viewportH=height;
    if(host.screen==Main.INTRO){
      float u=min(width/360f,height/610f),h=height/u;
      int top=round(PresentationMath.previewTop()*u);
      int bottom=round(PresentationMath.previewBottom(h)*u);
      viewportY=height-bottom;viewportH=max(1,bottom-top);
    }
    glViewport(0,viewportY,width,viewportH);
    float asp=width/(float)viewportH;
    cellVisibility=1;
    int side = g.head / g.area;
    activeFace = drawFace = side;
    curve = new BoardGeometry.Curve(g.rawMode,g.n,side,1024);
    boolean hex = g.dirs == 6;
    float ox = g.motionOffsetX(), oz = g.motionOffsetZ();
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
    if(original!=null){original.renderMatrices(g,asp,vp,view);overhead=original.chain.camera.mode==0;}
    int radius = preview ? min(9, g.n / 2) : overhead ? 21 : 14;
    int scanRadius=preview?radius:radius+3;
    int hx = g.head % g.n, hz = g.head % g.area / g.n;
    float row = hex ? .8660254f : 1;
    // CLevel stores base and mutable per-cell colors; route lighting is not a white ribbon.
    if(pathColors.length!=g.colors.length)pathColors=new int[g.colors.length];
    System.arraycopy(g.colors,0,pathColors,0,pathColors.length);
    int pulse = (int)(time*8); // provisional cadence; original rate not yet recovered
    for(Game.Rule rule:g.rules) if(rule.on && rule.point>=0) {
      int[] path=g.routes[rule.point]; int remaining=path.length-rule.progress;
      if(path.length>1) for(int k=rule.progress;k<path.length;k++) {
        int p=path[k]; if(p>=0&&p<pathColors.length)
          pathColors[p]=PathLight.color(remaining,k-rule.progress,pulse);
      }
    }
    for (int layer=0;layer<(g.doubleSided || g.flip>0 ? 2:1);layer++) {
    side = drawFace = layer==0 ? activeFace : 1-activeFace;
    for (int dz = -scanRadius; dz <= scanRadius; dz++)
      for (int dx = -scanRadius; dx <= scanRadius; dx++) {
        if (g.training && (dx == -scanRadius || dz == -scanRadius)) continue;
        if((boundedBoard()||curve.curved())&&(hx+dx<0||hx+dx>=g.n))continue;
        if(boundedBoard()&&(hz+dz<0||hz+dz>=g.n))continue;
        // Each periodic cell appears once. Tile vertices stay in the chosen chart.
        if(original!=null&&original.terrain.mode==2&&(dx<-(g.n/2)||dx>(g.n-1)/2||dz<-(g.n/2)||dz>(g.n-1)/2))continue;
        int p = g.idx(hx + dx, hz + dz, side);
        float x = dx - ox + (hex ? (((hz + dz) & 1) - (hz & 1)) * .5f : 0), z = dz * row - oz;
        cellVisibility=preview?1:PresentationMath.visibility(x,z,row,radius);
        if(cellVisibility<=0)continue;
        int t = g.tile(p), c = pathColors[p];
        if (g.gap(p)) continue;
        if (t == 2) c = 0x22ff41;
        else if (t == 3) c = 0xff2410;
        // Reference footage: a single vivid surface per cell, separated by black gaps.
        // The color itself remains the decoded DAT RGB value.
        tile(x,z,0,.405f,c,1,hex);
        if (t == 0 || t == 1) {
          int wall = g.solid(p) ? 0xba008d : 0xff7a16;
          prism(x,z,.405f,.01f,g.solid(p)?.73f:.51f,wall,hex);
        }
      }
    for (Game.Rule rule : g.rules)
      if (rule.on && rule.point >= 0) {
        int j = rule.point;
        int[] path = g.routes[j];
        for (int k = rule.progress; k < path.length; k++) {
          int p = path[k];
          if (p < 0 || p / g.area != side) continue;
          int t = g.tile(p);
          if (t == 8 || t == 9 || (!preview && p == g.head && t == 15)) continue;
          float x = renderDx(g,p,g.head) - ox, z = renderDz(g,p,g.head) - oz;
          cellVisibility=preview?(abs(x)>radius||abs(z)>radius?0:1):PresentationMath.visibility(x,z,row,radius);
          if(cellVisibility<=0)continue;
          float bob = (float) sin(time * 4 + j) * .085f;
          if (path.length > 1) {
            // Low raised lit cells match both the grid and the video silhouette.
            // Exact original channel height and endpoint timing are not recovered.
            int upper=PresentationMath.inversePathColor(pathColors[p]);
            prism(x,z,.405f,.004f,.065f,upper,hex);
            if(k==rule.progress || (rule.progress==0 && k==path.length-1))
              mesh("trigger_pickup",x,.18f,z,0,1.3f,upper,0);
          } else {
            int s = g.style[j];
            tile(x, z, .016f, .32f, 0x000000, .6f, hex);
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
            else pickup(s, x, bob, z, time);
          }
        }
      }
    for (Game.Drop d : g.drops) {
      if (d.pos / g.area != side) continue;
      float x = renderDx(g,d.pos,g.head) - ox, z = renderDz(g,d.pos,g.head) - oz;
      cellVisibility=preview?(abs(x)>radius||abs(z)>radius?0:1):PresentationMath.visibility(x,z,row,radius);
      if(cellVisibility<=0)continue;
      tile(x, z, .016f, .32f, 0x000000, .6f, hex);
      pickup(d.type, x, (float) sin(time * 4 + d.pos) * .085f, z, time);
    }
    for (int i = 0; i < g.foes.size(); i++) {
      int p = g.foes.get(i);
      if (p < 0 || p / g.area != side) continue;
      cellVisibility=preview?1:PresentationMath.visibility(renderDx(g,p,g.head)-ox,renderDz(g,p,g.head)-oz,row,radius);
      if(cellVisibility<=0)continue;
      mesh(
          g.isThief(i) ? "seeker" : "snake_seeker",
          renderDx(g,p,g.head) - ox,
          .15f,
          renderDz(g,p,g.head) - oz,
          time,
          .58f,
          0xffc215,
          time * 1.5f);
    }
    for (int i = 0; i < g.fx.length; i++)
      if (g.fxTime[i] > 0) {
        int p = g.fx[i];
        if(p<0 || p/g.area!=side) continue;
        cellVisibility=preview?1:PresentationMath.visibility(renderDx(g,p,g.head)-ox,renderDz(g,p,g.head)-oz,row,radius);
        if(cellVisibility<=0)continue;
        float age = VisualMotion.clamp(1 - g.fxTime[i] / g.fxDuration[i]);
        int kind=g.fxType[i];
        String[] names=FX_NAMES;
        float fade=1-VisualMotion.ease((age-.82f)/.18f);
        mesh(names[kind],renderDx(g,p,g.head)-ox,.5f,renderDz(g,p,g.head)-oz,0,
            kind>=4?.5f:1,FX_COLORS[kind],age,false,fade);
      }
    }
    drawFace = activeFace;
    cellVisibility=1;
    if (!preview) snake(g);
    buf.clear();
    buf.put(data, 0, count);
    buf.position(0);
    glUniformMatrix4fv(mat, 1, false, vp, 0);
    glUniformMatrix4fv(modelView,1,false,view,0);
    glUniform1f(fog, original!=null?64:preview ? 42 : VisualMotion.mix(17,25,cameraOrtho));
    glEnableVertexAttribArray(vertex);
    glEnableVertexAttribArray(rgb);
    glVertexAttribPointer(vertex, 3, GL_FLOAT, false, 24, buf);
    buf.position(3);
    glVertexAttribPointer(rgb, 3, GL_FLOAT, false, 24, buf);
    glDrawArrays(GL_TRIANGLES, 0, count / 6);
    if(lineCount>0){
      lineBuf.clear();lineBuf.put(lines,0,lineCount);lineBuf.position(0);
      glVertexAttribPointer(vertex,3,GL_FLOAT,false,24,lineBuf);
      lineBuf.position(3);glVertexAttribPointer(rgb,3,GL_FLOAT,false,24,lineBuf);
      glDrawArrays(GL_LINES,0,lineCount/6);
    }
  }

  public void onDrawFrame(GL10 gl) {
    glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
    synchronized (host) {
      if(host.game != null && width>0 && height>0){
        render(host.game);
        if(host.renderProbe && host.game.runtimeCamera!=null && probeReported!=host.game){
          if(probePending!=host.game){probePending=host.game;probeDraws=0;}
          // Let the first frame swap before sampling a second complete frame.
          if(++probeDraws>=2){
            reportProbe(host.game);
            probeReported=host.game;
          }
        }
      }
    }
  }
  // Diagnostic only: sample actual GLES pixels before the compositor. The
  // system screenshot remains the mandatory visual release gate.
  void reportProbe(Game g){
    int drawError=glGetError();
    glFinish();
    ByteBuffer pixels=ByteBuffer.allocateDirect(width*height*4).order(ByteOrder.nativeOrder());
    glReadPixels(0,0,width,height,GL_RGBA,GL_UNSIGNED_BYTE,pixels);
    int readError=glGetError(),lit=0,sat=0,white=0,n=0;
    // Same region as the system screenshot (GL has an inverted Y axis).
    for(int y=(int)(height*.34f);y<(int)(height*.975f);y+=4)
      for(int x=0;x<width;x+=4){
        int at=4*(y*width+x),r=pixels.get(at)&255,gc=pixels.get(at+1)&255,b=pixels.get(at+2)&255;
        int hi=max(r,max(gc,b)),lo=min(r,min(gc,b));
        if(hi>35)lit++;
        if(hi-lo>40&&hi>70)sat++;
        if(lo>100&&hi-lo<35)white++;
        n++;
      }
    android.util.Log.i("SnakesProbe","ready name="+host.probeName+" camera="+host.camera+
      " ticks="+g.runtimeCamera.chain.intro.totalUpdates()+" tris="+(count/18)+
      " lines="+(lineCount/12)+" glError="+drawError+"/"+readError+
      " glLit="+lit+"/"+n+" glSat="+sat+"/"+n+" glWhite="+white+"/"+n);
  }

}
