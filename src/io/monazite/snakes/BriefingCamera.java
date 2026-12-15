package io.monazite.snakes;

/** The SIS state-13 briefing orbit. Kept separate from PLAY's RuntimeCamera. */
final class BriefingCamera {
    // 292f4..29438, then 63a8 constructs view108/final48.
    static final int STEP=32, PITCH=-392, DISTANCE=8192, RECIPROCAL=105;
    static final int FOCAL=35000, CENTER_X=120,CENTER_Y=200;
    private final OriginalView.Fields fields=new OriginalView.Fields();
    private final int[] c8=OriginalView.identity();
    private Game owner;
    private int width,height;
    private float tx,tz,scaleX,scaleY;
    BriefingCamera() {
        c8[5]=-4096; c8[10]=0; c8[14]=RECIPROCAL;
        fields.f168=4096; fields.f178=DISTANCE; fields.f1b0=PITCH;
    }

    int[] nativeView(boolean hex,int tick,double sub) {
        fields.f170=hex?13555:4096; // DAT geometry header 3, not board size.
        int from=(tick*STEP)&4095;
        fields.f180=(from+STEP)&4095;
        if(sub<=0) {
            fields.f180=from;
            return OriginalView.view108(fields);
        }
        // Interpolate between original world callbacks, not between new camera parameters.
        return OriginalView.flatYaw(fields,from,(float)Math.min(1.0,sub));
    }

    private void configure(Game game,int w,int h) {
        if(owner==game&&width==w&&height==h)return;
        owner=game;width=w;height=h;
        boolean hex=game.dirs==6;
        // Legacy Scene builds briefing geometry relative to its stationary spawn.
        tx=game.x(game.head)-game.n/2f;
        tz=game.z(game.head)-game.n/2f;
        // Fit the stationary board envelope once, over the complete SIS turn.
        // A positive-depth perspective projects convex-box extrema at corners.
        // Full-cell model apron includes moving training props near board corners.
        // This covers both half-cell boundaries and a small model apron; it
        // never depends on which vertices are submitted in the current frame.
        double x0=-1.30-game.x(game.head),x1=game.n-1.0+(hex?.5:0)+1.30-game.x(game.head);
        double z0=-1.30-game.z(game.head),z1=(game.n-1.0)*game.gridRowSpacing()+1.30-game.z(game.head);
        double maxX=0,maxY=0;
        for(int t=0;t<4096/STEP;t++) {
            int[] q=OriginalView.compose(nativeView(hex,t,0),c8);
            for(int x=0;x<2;x++)for(int y=0;y<2;y++)for(int z=0;z<2;z++) {
                double a=x==0?x0:x1,b=y==0?-.25:1.80,c=z==0?z0:z1;
                double wt=project(q,3,a,b,c);
                maxX=Math.max(maxX,Math.abs(project(q,0,a,b,c)/wt));
                maxY=Math.max(maxY,Math.abs(project(q,1,a,b,c)/wt));
            }
        }
        double lens=FOCAL/4096.0;
        double fit=Math.min(.93*w*.5/(lens*maxX),.93*h*.5/(lens*maxY));
        scaleX=(float)(2.0*lens*fit/w);scaleY=(float)(2.0*lens*fit/h);
    }

    void apply(Game game,int w,int h,float[] vp,float[] view) {
        if(w<=0||h<=0)return;
        configure(game,w,h);
        double p=game.visualClock*1.0e9/OriginalWorldClock.PERIOD_NS;
        int tick=(int)Math.floor(p);
        int[] v=nativeView(game.dirs==6,tick,p-tick);
        int[] q=OriginalView.compose(v,c8);
        for(int i=0;i<4;i++) {
            float wx=coordinate(q,0,i), wy=coordinate(q,1,i), ww=coordinate(q,3,i);
            // Translate SIS's (120,200) optical center to the center of the
            // existing Android briefing rectangle; use uniform pixel scale.
            vp[i*4]  = scaleX*wx;
            vp[i*4+1]= -scaleY*wy;
            vp[i*4+2]= .98f*ww-(i==3?.25f:0f);
            vp[i*4+3]= ww;
            for(int j=0;j<4;j++)
                view[i*4+j]=coordinate(v,j,i)*(j==2?-.5f:.5f);
        }
    }

    private double project(int[] m,int row,double x,double y,double z) {
        return coordinate(m,row,0)*x+coordinate(m,row,1)*y
            +coordinate(m,row,2)*z+coordinate(m,row,3);
    }

    private float coordinate(int[] m,int row,int col) {
        int j=row*4;
        if(col<3)return m[j+col]/2048f;
        // Original terrain middles are y=0, front floor y=+4096.
        return (m[j]*2f*tx+m[j+1]+m[j+2]*2f*tz+m[j+3])/4096f;
    }
}
