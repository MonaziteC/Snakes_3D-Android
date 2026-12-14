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
        0x3040,4,EGL10.EGL_NONE};
      EGLConfig[] configs=new EGLConfig[1];
      int[] found=new int[1];
      if(egl.eglChooseConfig(display,attr,configs,1,found)&&found[0]>0)return configs[0];
    }
    throw new IllegalArgumentException("No RGBA8 depth GLES2 config");
  }
}
