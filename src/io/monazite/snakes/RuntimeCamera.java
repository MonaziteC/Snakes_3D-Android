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
  float accumulator;
  float geometryX,geometryZ;
  private int previousPitch,previousYaw,previousRoll;
  private boolean interpolateAngles;
  private final OriginalView.Fields renderFields=new OriginalView.Fields();
  RuntimeCamera(Game g,int datCamera,int selected){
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
    sample(g);
    chain.begin(mode(selected),240,320,body,terrain);
    beginGeometry(g);
  }
  int mode(int selected){return selected<=0?level:MODES[(selected-1)%4];}
  static float headX(Game g){return g.x(g.head)+g.motionOffsetX();}
  static float headZ(Game g){return g.z(g.head)+g.motionOffsetZ();}
  void sample(Game g){
    float x=headX(g),z=headZ(g);
    int qx=Math.round(x*4096),qz=Math.round(z*4096);
    terrain.originX=qx;terrain.originZ=qz-2048;
    body.position[0]=qx;body.position[1]=0;body.position[2]=qz;
    // Rotation about Y maps Android +X heading to original positive camera Z.
    body.angles[0]=0;body.angles[1]=Math.round((g.angle+g.peek)*2048f/(float)Math.PI)-1024;body.angles[2]=0;
  }
  boolean opening(){return chain.intro.active();}
  float fill(){return Math.max(0,Math.min(1,(chain.intro.totalUpdates()-80)/53f));}
  void update(Game g,float dt,int selected){
    accumulator+=Math.max(0,dt)*Game.HZ;
    while(accumulator>=1){
      accumulator-=1;sample(g);
      int m=mode(selected);
      if(opening()){
        interpolateAngles=false;
        chain.advance(m,true,240,320,body,terrain);
      }else {
        OriginalView.Fields f=chain.camera.view;
        boolean sameMode=selection==selected;
        previousPitch=f.f17c;previousYaw=f.f180;previousRoll=f.f184;
        if(!sameMode)OriginalCameraTarget.reset(chain.camera,true,m);
        chain.final48=OriginalCameraTarget.completeView(chain.camera,true,m,true,240,320,body,terrain,chain.matrixC8);
        interpolateAngles=sameMode;
      }
      selection=selected;
    }
  }
  // Use identical Q12 terrain columns for mesh and camera. The Android mesh is in
  // half-original-world units, relative to the interpolated head.
  void beginGeometry(Game g){geometryX=headX(g);geometryZ=headZ(g);}
  void world(Game g,float x,float y,float z,float[] out){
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
  /** Algebraic GL clip transform of the original screen projection. No CPU perspective divide;
   * GLES clips polygons in homogeneous coordinates. Fit the original 240x320 canvas, no stretch. */
  void matrices(float aspect,float[] vp,float[] view){
    matrices(aspect,vp,view,chain.final48,OriginalView.view108(chain.camera.view));
  }

  // Render-only bridge. Preserve the recovered Q12 camera state and its 21.33 Hz
  // update cadence; rebase the tracked translation to the SAME pose as geometry.
  // Interpolate only angular fields, not the matrix entries (which would shear).
  void renderMatrices(Game g,float aspect,float[] vp,float[] view){
    if(opening()){
      matrices(aspect,vp,view);
      return;
    }
    sample(g);
    OriginalView.Fields f=chain.camera.view,r=renderFields;
    int[] target=OriginalCameraTarget.position(body,terrain);
    r.f168=-target[0];r.f16c=-target[1];r.f170=-target[2];
    r.f178=f.f178;
    r.f17c=f.f17c;r.f180=f.f180;r.f184=f.f184;
    if(chain.camera.mode==0){
      // Overhead mode directly tracks body angles in the original camera.
      int[] a=OriginalCameraTarget.angles(body,terrain);
      r.f17c=a[0]-1024;r.f180=a[1];r.f184=a[2];
    }else if(interpolateAngles){
      float alpha=Math.max(0,Math.min(1,accumulator));
      r.f17c=frameAngle(previousPitch,f.f17c,alpha);
      r.f180=frameAngle(previousYaw,f.f180,alpha);
      r.f184=frameAngle(previousRoll,f.f184,alpha);
    }
    r.f190=f.f190;r.f194=f.f194;r.f198=f.f198;
    r.f1a0=f.f1a0;r.f1a4=f.f1a4;r.f1a8=f.f1a8;
    r.f1b0=f.f1b0;r.f1b4=f.f1b4;r.f1b8=f.f1b8;r.f1c0=f.f1c0;
    int[] v=OriginalView.view108(r);
    matrices(aspect,vp,view,OriginalView.compose(v,chain.matrixC8),v);
  }

  static int frameAngle(int from,int to,float alpha){
    return from+Math.round(OriginalView.angleDelta(from,to)*alpha);
  }

  private void matrices(float aspect,float[] vp,float[] view,int[] a,int[] v){
    int[] p=chain.camera.projection88;
    float sx=Math.min(1f,.75f/aspect),sy=Math.min(1f,aspect/.75f);
    // On tall Android displays keep the original canvas above the controls.
    // Uniform pixel scale is preserved. This offset is Android layout policy.
    float shiftY=(1-sy)*.8f;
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
