package io.monazite.snakes;

/** Adapter from the Android simulation to the recovered Q12 S60 camera.
 * The body producer, time mapping and GL rasterization are port adaptations. */
final class RuntimeCamera {
  static final int[] MODES={0,6,7,10};
  final OriginalIntroCamera chain=new OriginalIntroCamera();
  final OriginalCameraTarget.Terrain terrain=new OriginalCameraTarget.Terrain();
  final OriginalCameraTarget.Body body=new OriginalCameraTarget.Body();
  final int level;
  int selection;
  private float visualRawYaw;
  float accumulator;
  private boolean renderYawActive;
  private int renderYaw, renderHeading;
  private int[] curvedView;
  float geometryX,geometryZ;
  float cellX,cellZ;
  int cellZTranslation;
  final int[] cellMatrix=new int[16];
  boolean matrixForCell;
  RuntimeCamera(Game g,int datCamera,int selected){this(g,datCamera,selected,false);}
  RuntimeCamera(Game g,int datCamera,int selected,boolean geometryOnly){
    level=OriginalCamera.selectMode(7,true,datCamera);
    selection=selected;
    terrain.mode=g.rawMode;terrain.width=terrain.height=g.n;
    terrain.centerX=terrain.centerZ=g.n/2;
    terrain.header=g.dirs==6?3:0;
    OriginalTerrainMatrices.State ts=new OriginalTerrainMatrices.State();
    ts.mode=g.rawMode;ts.width=g.n;ts.centerX=terrain.centerX;
    ts.bend=g.rawMode==7?1024:0;ts.remaining=1;
    OriginalTerrainMatrices.update(ts);
    terrain.columns=ts.columns;terrain.bend=ts.bend;
    if(!geometryOnly){
      visualRawYaw=rawYawRadians(g);
      sample(g);
      chain.begin(mode(selected),240,320,body,terrain);
    }
    beginGeometry(g);
  }
  int mode(int selected){return selected<=0?level:MODES[(selected-1)%4];}
  static int shortLeg(Game g){
    if(g.length!=1||g.units!=4||(g.rawMode!=7&&g.rawMode!=2)||g.bonus||g.training||g.ending
        ||g.wait||g.launching||g.dying()||g.done||g.over||g.respawn!=null||g.flip>0
        ||g.runtimeCamera==null||g.runtimeCamera.opening())return -1;
    int p=g.presentationLegFrom,h=g.head;
    if(!g.onMap(p)||!g.onMap(h)||g.face(p)!=g.face(h)||g.gap(p)||g.gap(h))return -1;
    int mode=g.runtimeCamera.chain.camera.mode;
    // SIS 0/10 also place the camera on its selected body (dispatch 1/2).
    // For a same-face flat leg body X/Z are the chart origins; follow angles
    // and the original 0/10 view dispatch stay unchanged.
    if(mode!=6&&mode!=7&&!(g.rawMode==2&&(mode==0||mode==10)))return -1;
    if(g.rawMode==2){
      // The shortest body no longer stores body[1]. Use the actual committed
      // neighbour, including staggered diagonals and periodic chart seams.
      for(int d=0;d<g.dirs;d++)if(g.next(p,d)==h)return p;
      return -1;
    }
    // A live short snake has no body[1]. Reuse only the ordinary leg that
    // Game.move actually committed; curve rebases the view at this same pose.
    if(g.runtimeCamera.chain.camera.view.f1b4!=0||g.peek!=0||g.time<=.19f
        ||g.frac<0||g.frac>=1||Math.abs(g.gridX(p)-g.gridX(h))>1
        ||Math.abs(g.gridZ(p)-g.gridZ(h))>1)return -1;
    for(int foe:g.foes)if(foe>=0)return -1;
    for(int d=0;d<g.dirs;d++)if(g.next(p,d)==h)return p;
    return -1;
  }
  static int geometryPrevious(Game g){
    if(g.wait)return g.head;
    if(g.length>=2)return g.body[1];
    int p=shortLeg(g);
    return p>=0?p:g.head;
  }
  static float headX(Game g){return headX(g,g.frac);}
  static float headX(Game g,float frac){int p=geometryPrevious(g);float d=g.dx(p,g.head);if(g.rawMode!=2&&Math.abs(g.x(p)-g.x(g.head))>g.n/2f)d=0;return g.x(g.head)+d*(1-frac);}
  static float headZ(Game g){return headZ(g,g.frac);}
  static float headZ(Game g,float frac){int p=geometryPrevious(g);float d=g.dz(p,g.head);if(g.rawMode!=2&&Math.abs(g.z(p)-g.z(g.head))>g.n*.4f)d=0;return g.z(g.head)+d*(1-frac);}
  static int face(Game g){return g.face(g.head);}
  static int precedingFace(Game g){return g.wait||g.length<2?face(g):g.face(g.body[1]);}
  static int faceNormal(int face){return face==0?-1:1;}
  static int restingY(int face){return faceNormal(face)*4096;}
  static float localHeadY(Game g){return faceNormal(face(g))*bodyY(g)/8192f;}
  static int restingPitch(int face){return face==0?2048:0;}
  static int faceStepQ12(Game g){return Math.max(0,Math.min(4096,Math.round(g.frac*4096)));}
  static int bodyY(Game g){
    int next=restingY(face(g)),previous=restingY(precedingFace(g));
    return previous+OriginalCameraTarget.mul(next-previous,faceStepQ12(g));
  }
  static int bodyPitch(Game g){
    int next=face(g),prev=precedingFace(g);
    if(next==prev)return restingPitch(next);
    // ARM 41ef0..41f0c: upward crosses pitch 1024, downward crosses 3072.
    // Android interpolates the matching half turn over its own body stride;
    // this does not purport to reconstruct the native 88-byte ring timing.
    return (restingPitch(prev)-(faceStepQ12(g)>>1))&4095;
  }

  // 41f48..4200c raw headings. Game uses world headings (face0 is half-turned);
  // 42d20 changes faces while keeping the raw heading. Preserve the camera yaw
  // through the crossing rather than smoothing the world-frame half-turn twice.
  private static final int[] SNAKE_YAW_S={-1024,0,1024,2048};
  private static final int[] SNAKE_YAW_H={-1024,-341,341,1024,1707,-1707};
  static int rawYawQ12(Game g) {
    int[] yaw=g.dirs==6?SNAKE_YAW_H:SNAKE_YAW_S;
    int i=Math.floorMod(g.heading+(face(g)==0?yaw.length/2:0),yaw.length);
    return yaw[i];
  }
  static float rawYawRadians(Game g) {return rawYawQ12(g)*(float)Math.PI/2048f;}
  void sample(Game g){
    float x=headX(g),z=headZ(g);
    int qx=Math.round(x*4096),qz=Math.round(z*4096);
    terrain.originX=qx;terrain.originZ=qz-2048;
    body.position[0]=qx;body.position[1]=bodyY(g);body.position[2]=qz;
    body.angles[0]=bodyPitch(g);
    body.angles[1]=Math.round((visualRawYaw+g.peek)*2048f/(float)Math.PI);
    body.angles[2]=0;
  }
  boolean opening(){return chain.intro.active();}
  int introTick(){return chain.intro.totalUpdates();}
  int introFramebufferMode(){return chain.framebufferMode;}
  boolean introTerrainFlag(){return chain.intro.levelFlag();}
  void update(Game g,float dt,int selected){update(g,dt,selected,false);}
  void update(Game g,float dt,int selected,boolean present){
    renderYawActive=false;
    // The state10 camera is advanced exactly once by Game.stepRound.
    if(g.respawn!=null&&g.respawn.state==10)return;
    accumulator+=Math.max(0,dt)*Game.HZ;
    while(accumulator>=1){
      accumulator-=1;
      advanceWorldCamera(g,selected);
    }
    int m=mode(selected);
    if(present&&canPresentYaw(g,m)){
      // Do not call the native 1433/4096 tracking filter an extra time.
      // Predict its next sample without committing; all physics and persisted
      // camera fields stay on their fixed update schedule.
      float nextRaw=VisualMotion.angle(visualRawYaw,rawYawRadians(g),1f/Game.HZ,15);
      int yaw=chain.camera.view.f180;
      int next=OriginalCamera.stepAngle(yaw,Math.round(nextRaw*2048f/(float)Math.PI));
      renderYaw=yaw+Math.round(OriginalView.angleDelta(yaw,next)*accumulator);
      renderYawActive=renderYaw!=yaw;
      renderHeading=g.heading;
    }
  }
  private boolean canPresentYaw(Game g,int m){
    return (m==6||m==7)&&chain.camera.mode==m&&terrain.mode==2&&!opening()&&!g.wait
        &&!g.dying()&&!g.done&&!g.over&&g.respawn==null&&g.flip<=0
        &&precedingFace(g)==face(g)&&chain.camera.view.f1b4==0&&g.peek==0&&OriginalSegmentPresentation.eligible(g);
  }
  void advanceWorldCamera(Game g,int selected){advanceWorldCamera(g,selected,-1);}
  void advanceDeathCamera(Game g,int selected,int yaw){
    advanceWorldCamera(g,selected,yaw);
  }
  private void advanceWorldCamera(Game g,int selected,int deathYaw){
    renderYawActive=false;
    // Smooth actual raw-direction changes at the existing visual rate. An
    // aperture/edge changes pitch only, because rawYawQ12 is unchanged.
    visualRawYaw=VisualMotion.angle(visualRawYaw,rawYawRadians(g),1f/Game.HZ,15);
    sample(g);int m=mode(selected);
    if(opening())chain.advance(m,true,240,320,body,terrain);
    else {
      if(selection!=selected)OriginalCameraTarget.reset(chain.camera,true,m);
      // SIS state10 updates gfx+436 by +17 before 24ee0; palette is separate.
      if(deathYaw>=0)chain.camera.view.f1b4=deathYaw;
      else if(g.respawn!=null&&g.respawn.state!=5)chain.camera.view.f1b4=g.respawn.yawOffset;
      else if(g.completionScene!=null)chain.camera.view.f1b4=g.completionScene.yawQ12;
      chain.final48=OriginalCameraTarget.completeView(chain.camera,true,m,true,240,320,body,terrain,chain.matrixC8);
    }
    selection=selected;
  }
  // Use identical Q12 terrain columns for mesh and camera. The Android mesh is in
  // half-original-world units, relative to the interpolated head.
  void beginGeometry(Game g){beginGeometry(g,g.frac);}
  void beginGeometry(Game g,float fraction){beginGeometry(g,fraction,true);}
  void beginGeometry(Game g,float fraction,boolean present){
    if(renderYawActive&&(!present||g.heading!=renderHeading||!canPresentYaw(g,chain.camera.mode)))renderYawActive=false;
    beginGeometryAt(headX(g,fraction),headZ(g,fraction));
  }

  void beginGeometryAt(float x,float z){curvedView=null;geometryX=x;geometryZ=z;endCell();}
  void beginCurvedWallGeometry(Game g,float fraction){
    beginGeometry(g,fraction,false);
    if(OriginalSegmentPresentation.curveEligible(g))anchorCurvedView(g);
  }
  void beginPlayGeometry(Game g,float fraction,boolean present){
    beginGeometry(g,fraction,present);
    // World callbacks and the HUD camera accumulator can differ by a tick.
    // Curved boards use absolute coordinates, so even an unpredicted move
    // needs the view origin of this frame. Keep the fixed-step angles intact.
    if(terrain.mode==7&&!opening()&&!g.wait&&!g.training&&!g.launching&&!g.ending
        &&!g.dying()&&!g.done&&!g.over&&g.respawn==null&&g.flip==0
        &&precedingFace(g)==face(g))anchorCurvedView(g);
  }
  private void anchorCurvedView(Game g){
    int x=Math.round(geometryX*4096), z=Math.round(geometryZ*4096);
    terrain.sampleColumn(x,cellMatrix);
    int[] basis=cellMatrix;
    // Native getter's homogeneous origin: terrain matrix * (0,bodyY,z,1).
    int y=bodyY(g),zz=terrain.zTranslation(z);
    int tx=-columnOrigin(basis,0,y,zz),ty=-columnOrigin(basis,4,y,zz),tz=-columnOrigin(basis,8,y,zz);
    OriginalView.Fields f=chain.camera.view;
    if(tx!=f.f168||ty!=f.f16c||tz!=f.f170)
      curvedView=OriginalView.view108(f,f.f180,tx,ty,tz);
  }
  private static int columnOrigin(int[] m,int i,int y,int z){
    return m[i+3]+(int)(((long)m[i+1]*y+(long)m[i+2]*z)>>12);
  }
  // CLevel samples its column transform once at the cell center, then submits
  // all local offsets through that same frame (0x36164/0x36f6c, 0x36224).
  void beginCell(float x,float z){
    if(terrain.mode!=7)return;
    cellX=x;cellZ=z;
    cellZTranslation=terrain.zTranslation(Math.round((geometryZ+z)*4096));
    terrain.sampleColumn(Math.round((geometryX+x)*4096),cellMatrix);
    matrixForCell=true;
  }
  void endCell(){matrixForCell=false;}
  void world(Game g,float x,float y,float z,float[] out){
    if(matrixForCell){
      int qx=Math.round((x-cellX)*8192),qy=Math.round(y*8192);
      out[0]=(cellMatrix[3]+OriginalCameraTarget.mul(cellMatrix[0],qx)+OriginalCameraTarget.mul(cellMatrix[1],qy))/4096f;
      out[1]=(cellMatrix[7]+OriginalCameraTarget.mul(cellMatrix[4],qx)+OriginalCameraTarget.mul(cellMatrix[5],qy))/4096f;
      out[2]=(cellZTranslation+Math.round((z-cellZ)*8192))/4096f;
      return;
    }
    // A tile is submitted in a single unwrapped coordinate chart. Wrapping
    // each vertex would turn a short edge at the seam into a board-wide edge.
    // In mode 2 the camera getter is centered at originX/originZ+2048.
    if(terrain.mode==2){
      out[0]=2*x;out[1]=2*y;out[2]=2*z;return;
    }
    int qx=Math.round((geometryX+x)*4096),qz=Math.round((geometryZ+z)*4096),qy=Math.round(y*8192);
    int xx,yy;
    if(terrain.mode==7){
      int i=qx>>12; i=Math.max(-1,Math.min(terrain.width,i));
      int f=Math.max(0,Math.min(4096,qx-(i<<12)));
      int a=(i+1)*16,b=a+16;int[] c=terrain.columns;
      int m1=lerp(c[a+1],c[b+1],f),m3=lerp(c[a+3],c[b+3],f);
      int m5=lerp(c[a+5],c[b+5],f),m7=lerp(c[a+7],c[b+7],f);
      xx=m3+OriginalCameraTarget.mul(m1,qy);yy=m7+OriginalCameraTarget.mul(m5,qy);
    }else{
      xx=(qx-(terrain.centerX<<12))<<1;yy=qy;
    }
    out[0]=xx/4096f;out[1]=yy/4096f;out[2]=terrain.zTranslation(qz)/4096f;
  }
  static int lerp(int a,int b,int f){return a+OriginalCameraTarget.mul(b-a,f);}
  /** Pixel-space bounds in GL's bottom-left origin, shared with the draw clip
   * and the intro feedback texture. This is canvas fitting, not a camera zoom. */
  static final class CanvasFit {
    final float sx,sy,shiftY;
    CanvasFit(float aspect){this(aspect,true);}
    CanvasFit(float aspect,boolean originalFrame){
      sx=Math.min(1f,.75f/aspect);
      sy=Math.min(1f,aspect/.75f);
      shiftY=originalFrame ? (1-sy)*.8f : 0;
    }
    int[] pixels(int w,int h){
      int left=Math.max(0,(int)Math.floor((1-sx)*w*.5f));
      int bottom=Math.max(0,(int)Math.floor((1+shiftY-sy)*h*.5f));
      int right=Math.min(w,(int)Math.ceil((1+sx)*w*.5f));
      int top=Math.min(h,(int)Math.ceil((1+shiftY+sy)*h*.5f));
      return new int[]{left,bottom,right-left,top-bottom};
    }
  }
  static CanvasFit canvasFit(float aspect){return new CanvasFit(aspect);}
  // Preserve the original maximum in each constrained axis, but leave the
  // rest of the actual raster visible rather than clipping to the 4:3 box.
  static CanvasFit worldCanvas(float aspect){return new CanvasFit(aspect,false);}

  /** Algebraic GL clip transform of the original screen projection. No CPU perspective divide;
   * GLES clips polygons in homogeneous coordinates. Fit the original 240x320 canvas, no stretch. */
  void matrices(float aspect,float[] vp,float[] view){matrices(canvasFit(aspect),vp,view);}
  void matrices(CanvasFit fit,float[] vp,float[] view){
    int[] p=chain.camera.projection88;
    int[] v=curvedView!=null?curvedView:renderYawActive?OriginalView.view108(chain.camera.view,renderYaw):OriginalView.view108(chain.camera.view);
    int[] a=curvedView!=null||renderYawActive?OriginalView.compose(v,chain.matrixC8):chain.final48;
    float sx=fit.sx,sy=fit.sy,shiftY=fit.shiftY;
    float px=p[0]/4096f,py=p[5]/4096f,cx=p[3]/4096f,cy=p[7]/4096f;
    for(int i=0;i<4;i++){
      float X=a[i]/4096f,Y=a[4+i]/4096f,Z=a[8+i]/4096f,W=a[12+i]/4096f;
      vp[i*4]=sx*(2*px/240*X+(2*cx/240-1)*W);
      vp[i*4+1]=sy*(-2*py/320*Y+(1-2*cy/320)*W)+shiftY*W;
      // Depth is monotonic in the original view-space Z (or W for perspective).
      vp[i*4+2]=chain.camera.mode==0?v[8+i]/4096f/96f:.98f*W-(i==3?.25f:0);
      vp[i*4+3]=W;
      for(int r=0;r<4;r++)view[i*4+r]=(r==2?-1:1)*v[r*4+i]/8192f;
    }
    // Affine fog matrix keeps homogeneous bottom row conventional.
    view[15]=1;
  }
}
