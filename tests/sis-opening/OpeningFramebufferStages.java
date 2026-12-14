package io.monazite.snakes;

/** Independent RGB444 reference for native opening color stages. No Android/GL I/O. */
public final class OpeningFramebufferStages {
  private int committed, fade=0;
  public int commits(){return committed;}
  public int nextFadeFactor(){return fade<16?fade:15;}

  /** Same single target: consume previous complete frame, draw opaque world and text commands,
   * then apply the post palette. A submit, not a world logic tick, advances the post counter. */
  public void submit(int[] packedFrame,int mode,int[] world,int[] text) {
    if(world.length!=packedFrame.length||text.length!=packedFrame.length)
      throw new IllegalArgumentException("all layers must describe the same framebuffer");
    OriginalFrameBuffer.beforeDraw(packedFrame,packedFrame.length*4,mode,false);
    for(int i=0;i<packedFrame.length;i++){
      if(world[i]>=0)packedFrame[i]=OriginalFrameBuffer.pack444(world[i]);
      if(text[i]>=0)packedFrame[i]=OriginalFrameBuffer.pack444(text[i]);
    }
    if(fade<16){
      for(int i=0;i<packedFrame.length;i++){
        int rgb=OriginalFrameBuffer.unpack444(packedFrame[i]);
        packedFrame[i]=OriginalFrameBuffer.pack444(OriginalFrameBuffer.multiply444(rgb,fade));
      }
      fade++;
    }
    committed++;
  }
}
