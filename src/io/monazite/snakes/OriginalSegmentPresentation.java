package io.monazite.snakes;

/** Bounded Android presentation only, never determines a movement/trigger.
 * Stay on the committed leg, never forecast a new cell.
 */
final class OriginalSegmentPresentation {
  private Game owner;
  private RuntimeCamera camera;
  private int head, previous;
  private float shown;
  private final boolean curved;
  OriginalSegmentPresentation(){this(false);}
  OriginalSegmentPresentation(boolean curved){this.curved=curved;}
  static boolean eligible(Game g){return eligible(g,false);}
  static boolean curveEligible(Game g){return eligible(g,true);}
  private static boolean eligible(Game g,boolean curved){
    boolean shortLeg=g!=null&&g.length==1&&(curved?g.rawMode==7:g.rawMode==2)
        &&RuntimeCamera.shortLeg(g)>=0;
    if(g==null||g.runtimeCamera==null||g.runtimeCamera.opening()||(curved?g.rawMode!=7:g.rawMode!=2||(!shortLeg&&g.dirs!=4))
        ||(!shortLeg&&(g.ticks<g.presentationHardWallTick||g.ticks-g.presentationHardWallTick>9))
        ||g.wait||g.training||g.launching||g.dying()||g.done||g.over||g.ending
        ||g.respawn!=null||g.flip>0||(g.length<2&&!shortLeg)||g.time<=.19f||g.frac<0||g.frac>=1)return false;
    int mode=g.runtimeCamera.chain.camera.mode;
    if(mode!=6&&mode!=7&&!(shortLeg&&!curved&&(mode==0||mode==10)))return false;
    if(curved&&(g.runtimeCamera.chain.camera.view.f1b4!=0||g.peek!=0))return false;
    int p=RuntimeCamera.geometryPrevious(g),h=g.head;
    if(!g.onMap(p)||!g.onMap(h)||g.face(p)!=g.face(h)||g.gap(p)||g.gap(h))return false;
    // Avoid changing a periodic chart or an unproved non-adjacent move.
    if(curved){
      if(!shortLeg&&(g.curvedWallFrom!=p||g.curvedWallTo!=h))return false;
      boolean neighbors=false;
      for(int d=0;d<g.dirs;d++)if(g.next(p,d)==h){neighbors=true;break;}
      if(!neighbors||Math.abs(g.gridX(p)-g.gridX(h))>1||Math.abs(g.gridZ(p)-g.gridZ(h))>1)return false;
    }else if(!shortLeg&&Math.abs(g.gridX(p)-g.gridX(h))+Math.abs(g.gridZ(p)-g.gridZ(h))!=1)return false;
    for(int foe:g.foes)if(foe>=0){
      // A distant hunter cannot reach the head in the next seeker step.
      // Near contact use the committed fraction, still interpolating the leg.
      if(!shortLeg||curved||foe==h)return false;
      for(int d=0;d<g.dirs;d++)if(g.next(foe,d)==h)return false;
    }
    return true;
  }
  static int nextQFloor(int currentQ) {
    // Brake/normal may reduce Q, or boost may clip an already high Q to 12288.
    return Math.max(0,Math.min(12288,currentQ-Math.max(250,(currentQ-4096)>>4)));
  }
  static float nextLegFloor(float frac,int currentQ) {
    return Math.min(1f,frac+4*(nextQFloor(currentQ)>>2)/16384f);
  }
  /** elapsedNs < 0 freezes a previously drawn pose of the same leg (Pause/lifecycle).
   * Main must provide the latest successful world update timestamp, never the HUD tick.
   */
  float sample(Game g,long elapsedNs){
    if(!eligible(g,curved)) {
      owner=null;camera=null;shown=0;
      return g==null?0:g.frac;
    }
    int p=RuntimeCamera.geometryPrevious(g),h=g.head;
    if(g!=owner||g.runtimeCamera!=camera||p!=previous||h!=head){
      owner=g;camera=g.runtimeCamera;head=h;previous=p;shown=g.frac;
    }
    if(elapsedNs>=0){
      float phase=Math.min(1f,elapsedNs/(float)OriginalWorldClock.PERIOD_NS);
      float lower=nextLegFloor(g.frac,g.currentQ);
      shown=Math.max(shown,g.frac+(lower-g.frac)*phase);
    }
    // Stay just inside the current cell. Only Game may commit the endpoint.
    shown=Math.min(Math.nextDown(1f),Math.max(shown,g.frac));
    return shown;
  }
}