package io.monazite.snakes;

/** SIS state 7 game-over presentation state only, from 2857c/2a4b0 and 2f86c.
 * Unlike state10, this does not draw/follow the world. No Android scene integration. */
final class OriginalGameOverPresentation {
  static final int TITLE_LANGUAGE_INDEX=0x73;
  int phase;
  int tick;
  int storedYaw;
  boolean scoreRoutingPoint;
  int framebufferLayerWrite=-1; // raw gfx+684; independent of palette gfx+676
  int paletteWrite=-1;

  OriginalGameOverPresentation(int incomingYaw) { storedYaw=incomingYaw&4095; }

  /** One observed default dispatch. At tick63, the external score/menu code
   * owns the resulting branch. Do not accept arbitrary input in lieu of it. */
  void dispatch() {
    framebufferLayerWrite=paletteWrite=-1;
    scoreRoutingPoint=false;
    if(phase==0) {
      if(tick==0) framebufferLayerWrite=2;
      storedYaw=(storedYaw+8)&4095;
    }
    if(phase<6) {
      if(++tick==16) {
        if(phase==3) framebufferLayerWrite=1;
        phase++;
        tick=0;
      }
    } else {
      ++tick;
      if(tick==48) paletteWrite=3;
      if(tick==63) scoreRoutingPoint=true;
    }
  }
  boolean hasTableau() { return phase>=3; }
  boolean rendersSelectedSnakeWorld() { return false; }
  static int titleY(int canvasHeight) { return canvasHeight/2-104+93; }
  static int tableauXQ12(int canvasWidth) { return (canvasWidth/2-88+15)<<12; }
  static int tableauYQ12(int canvasHeight) { return (canvasHeight/2-104+42)<<12; }
  static int tableauDistanceQ12() { return 65536; }
}
