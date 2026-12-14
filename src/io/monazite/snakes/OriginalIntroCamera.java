package io.monazite.snakes;
/** Original normal intro call ordering. Caller supplies body/terrain AFTER the 267dc world update.
 * No Android frame-rate assumption or fabricated body producer. */
public final class OriginalIntroCamera {
    public final OriginalCamera.State camera=new OriginalCamera.State();
    public final OriginalIntro intro=new OriginalIntro();
    public final int[] matrixC8=OriginalCameraTarget.initialize(camera);
    public int[] final48;
    public int framebufferMode=1;
    /** The camera is reset and calculated before the initial +1b4=1536 write. */
    public void begin(int level,int width,int height,OriginalCameraTarget.Body b,OriginalCameraTarget.Terrain t){
        OriginalCameraTarget.reset(camera,true,level);
        final48=OriginalCameraTarget.completeView(camera,true,level,true,width,height,b,t,matrixC8);
        camera.view.f1b4=intro.offset();
    }
    /** One engine update, not one draw. Retain camera matrix from the final tick even though +1b4 resets. */
    public void advance(int level,boolean fd,int width,int height,OriginalCameraTarget.Body b,OriginalCameraTarget.Terrain t){
        if(!intro.active())throw new IllegalStateException("intro completed");
        intro.advanceOneUpdate();camera.view.f1b4=intro.lastCameraOffset();
        final48=OriginalCameraTarget.completeView(camera,true,level,fd,width,height,b,t,matrixC8);
        camera.view.f1b4=intro.offset();
        if(intro.framebufferModeWrite()!=-1)framebufferMode=intro.framebufferModeWrite();
    }
}
