package io.monazite.snakes;

import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLDisplay;

/** Prefer stencil for terrain-occluded ribs; preserve a depth-only fallback. */
final class OriginalSnakeRibConfig {
  private OriginalSnakeRibConfig(){}
  static EGLConfig choose(EGL10 egl,EGLDisplay display) {
    for(int stencil:new int[]{8,0}) {
      int[] attr={EGL10.EGL_RED_SIZE,8,EGL10.EGL_GREEN_SIZE,8,EGL10.EGL_BLUE_SIZE,8,
        EGL10.EGL_ALPHA_SIZE,8,EGL10.EGL_DEPTH_SIZE,16,EGL10.EGL_STENCIL_SIZE,stencil,
        EGL10.EGL_SURFACE_TYPE,EGL10.EGL_WINDOW_BIT,0x3040,4,EGL10.EGL_NONE};
      int[] found=new int[1],value=new int[1];
      if(!egl.eglChooseConfig(display,attr,null,0,found)||found[0]==0)continue;
      EGLConfig[] configs=new EGLConfig[found[0]];
      if(!egl.eglChooseConfig(display,attr,configs,configs.length,found))continue;
      for(int i=0;i<found[0];i++){
        EGLConfig c=configs[i];
        if(exact(egl,display,c,value,EGL10.EGL_RED_SIZE,8)
            &&exact(egl,display,c,value,EGL10.EGL_GREEN_SIZE,8)
            &&exact(egl,display,c,value,EGL10.EGL_BLUE_SIZE,8)
            &&exact(egl,display,c,value,EGL10.EGL_ALPHA_SIZE,8))return c;
      }
    }
    throw new IllegalArgumentException("No RGBA8 depth GLES2 config");
  }
  private static boolean exact(EGL10 egl,EGLDisplay d,EGLConfig c,int[] value,int att,int wanted) {
    return egl.eglGetConfigAttrib(d,c,att,value)&&value[0]==wanted;
  }
}
