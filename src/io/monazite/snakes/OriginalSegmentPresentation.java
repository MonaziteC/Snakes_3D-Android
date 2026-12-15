package io.monazite.snakes;

/* loaded from: classes.dex */
final class OriginalSegmentPresentation {
    private RuntimeCamera camera;
    private final boolean curved;
    private int head;
    private Game owner;
    private int previous;
    private float shown;

    OriginalSegmentPresentation() {
        this(false);
    }

    OriginalSegmentPresentation(boolean z) {
        this.curved = z;
    }

    static boolean eligible(Game game) {
        return eligible(game, false);
    }

    static boolean curveEligible(Game game) {
        return eligible(game, true);
    }

    /* JADX WARN: Removed duplicated region for block: B:14:0x001b  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static boolean eligible(Game g,boolean curved){
    // The legacy curved branch can interpolate only the legacy leg fraction.
    // The native body already owns the curved camera's frame interpolation.
    if(curved && g!=null && g.nativeOpeningBody()!=null) return false;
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

    static int nextQFloor(int i) {
        return Math.max(0, Math.min(12288, i - Math.max(250, (i - 4096) >> 4)));
    }

    static float nextLegFloor(float f, int i) {
        return Math.min(1.0f, f + (((nextQFloor(i) >> 2) * 4) / 16384.0f));
    }

    float sample(Game game, long j) {
        if (!eligible(game, this.curved)) {
            this.owner = null;
            this.camera = null;
            this.shown = 0.0f;
            if (game == null) {
                return 0.0f;
            }
            return game.frac;
        }
        int iGeometryPrevious = RuntimeCamera.geometryPrevious(game);
        int i = game.head;
        if (game != this.owner || game.runtimeCamera != this.camera || iGeometryPrevious != this.previous || i != this.head) {
            this.owner = game;
            this.camera = game.runtimeCamera;
            this.head = i;
            this.previous = iGeometryPrevious;
            this.shown = game.frac;
        }
        if (j >= 0) {
            this.shown = Math.max(this.shown, game.frac + ((nextLegFloor(game.frac, game.currentQ) - game.frac) * Math.min(1.0f, j / 4.6874E7f)));
        }
        this.shown = Math.min(Math.nextDown(1.0f), Math.max(this.shown, game.frac));
        return this.shown;
    }
}
