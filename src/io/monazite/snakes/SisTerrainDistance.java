package io.monazite.snakes;

import java.util.Arrays;

/** Perspective terrain based on original SIS camera W, never distance in tiles. */
final class SisTerrainDistance {
    static final int NEAR = 3072, FAR = 37376;
    static final float NEAR_W = NEAR/4096f;
    private static final int NATIVE_SPAN = FAR - NEAR;
    private static final float MAX_PORTRAIT_MARGIN = 3f/7f; // 21:9
    private static final float PORTRAIT_GAIN = .60f;
    private int far = FAR;
    private float toNative = 1f;
    private boolean adaptedViewport;
    private static final int WRAP_GUARD = 96;
    private final float[] wrapX=new float[6],wrapZ=new float[6],wrapBias=new float[6];
    int wrapLoZ, wrapHiZ, wrapLoX, wrapHiX;

    void viewport(int width, int height) {
        // Same 3:4 reference frustum as RuntimeCamera.CanvasFit. Stretch only the
        // terrain depth span into part of the extra area of a tall portrait.
        float margin=width>0&&height>0 ? 1f-width/(.75f*height) : 0f;
        margin=Math.max(0f,Math.min(MAX_PORTRAIT_MARGIN,margin));
        far=NEAR+Math.round(NATIVE_SPAN*(1f+PORTRAIT_GAIN*margin));
        toNative=(float)NATIVE_SPAN/(far-NEAR);
        adaptedViewport=width>0&&height>0&&4L*width!=3L*height;
    }

    boolean clipsFar(int depth) { return depth>far; }

    int fogAt(int depth) {
        // Stretch the fade along with the clip distance, keeping near colors
        // and the terminal fog intensity from the SIS ramp.
        return fog(NEAR+Math.round((depth-NEAR)*toNative));
    }
    private static final int[][] SWATCH = new int[16][16];
    static {
        for (int f=0; f<16; f++) for (int c=0; c<16; c++)
            SWATCH[f][c] = ((f*4096/15)*c >> 12)*17;
    }
    static int fog(int depth) {
        return (int)Math.max(0L,Math.min(15L,((43033L-depth)*26869)>>26));
    }
    static int rgb(int rgb, int f) {
        int[] c=SWATCH[f];
        return c[(rgb>>>20)&15]<<16 | c[(rgb>>>12)&15]<<8 | c[(rgb>>>4)&15];
    }
    static int depth(float[] vp,float x,float y,float z) {
        // RuntimeCamera.matrices copies row 3 of final48 (Q12) straight to the GL W row;
        // world() has already converted columns and doubled tile coordinates where appropriate.
        return (int)Math.floor((vp[3]*x+vp[7]*y+vp[11]*z+vp[15])*4096f);
    }

    // Broad phase: each original cell has one chart position. Find a conservative horizontal
    // span on each row using the transformed column cross section (including both wall heights).
    // For maps 2, 3, 7 the same column translated by dz moves only in world Z. Hex parity changes X.
    // This avoids a camera/player-radius cut, and doesn't tessellate or fill real map holes.
    int minZ, maxZ;
    private int[] lo=new int[0],hi=new int[0];
    private final float[] pos=new float[3],xv=new float[3],yv=new float[3];
    int first(int dz) { return lo[dz-minZ]; }
    int last(int dz) { return hi[dz-minZ]; }
    boolean prepare(RuntimeCamera cam,Game g,int hx,int hz,float fx,float fz,float[] m) {
        if(cam==null || cam.chain.camera.mode==0 || g==null ||
           (cam.terrain.mode!=2&&cam.terrain.mode!=3&&cam.terrain.mode!=7)) return false;
        int n=g.n;
        if (lo.length<n) {lo=new int[n]; hi=new int[n];}
        Arrays.fill(lo,0,n,n);Arrays.fill(hi,0,n,-n);
        // The SIS visits each physical cell once (35cc8->35c28). Mode 2 puts it
        // in the nearest wrapped chart via 331c4/33028; modes 3 and 7 are bounded.
        boolean wrap=cam.terrain.mode==2;
        int minX=wrap?-n/2:-hx;
        minZ=wrap?-n/2:-hz;maxZ=minZ+n-1;
        float row=g.gridRowSpacing();
        for (int dx=minX;dx<minX+n;dx++) for(int j=0;j<(g.dirs==6?2:1);j++) {
            float x=dx-fx+g.gridRowOffset(hz+j)-g.gridRowOffset(hz);
            float z=-fz;
            cam.beginCell(x,z);
            cam.world(g,x,0,z,pos); cam.world(g,x+.51f,0,z,xv); cam.world(g,x,.54f,z,yv);
            cam.endCell();
            for(int i=0;i<3;i++){xv[i]-=pos[i];yv[i]-=pos[i];}
            float low=minZ,high=maxZ;
            for(int p=0;p<6;p++) {
                float a,b,c,d;
                if(p<4) {
                    int k=p/2,sign=(p%2==0?1:-1);
                    a=m[3]+sign*m[k]; b=m[7]+sign*m[4+k];
                    c=m[11]+sign*m[8+k]; d=m[15]+sign*m[12+k];
                } else {
                    int sign=p==4?1:-1;
                    a=sign*m[3]; b=sign*m[7]; c=sign*m[11];
                    d=sign*m[15]+(p==4?-NEAR_W:far/4096f);
                }
                float extent=Math.abs(a*xv[0]+b*xv[1]+c*xv[2])+Math.abs(a*yv[0]+b*yv[1]+c*yv[2])
                        +1.18f*Math.abs(c)+.01f;
                float base=a*pos[0]+b*pos[1]+c*pos[2]+d+extent,step=c*(2*row);
                if(step>0)low=Math.max(low,-base/step);
                else if(step<0)high=Math.min(high,-base/step);
                else if(base<0){high=minZ-1;break;}
            }
            int from=(int)Math.ceil(low),to=(int)Math.floor(high);
            for(int dz=from;dz<=to;dz++) {
                if(g.dirs==6 && ((dz&1)!=j))continue;
                int r=dz-minZ;lo[r]=Math.min(lo[r],dx);hi[r]=Math.max(hi[r],dx);
            }
        }
        return true;
    }

    // For non-SIS aspect ratios, continue only the static floor of a true
    // flat wrapping map where the frustum reaches past its closest copy.
    // Clip the ground plane against projected X/Y/W planes, padded by a tile.
    // This keeps the period seam out of the view without drawing a square radius.
    boolean prepareWrappedFloor(RuntimeCamera cam,Game g,float fz,float[] m) {
        if(!adaptedViewport || cam.terrain.mode!=2 || g.edgeMode())return false;
        for(int p=0;p<6;p++){
            float a,b,d;
            if(p<4){
                int k=p/2, sign=(p%2==0?1:-1);
                a=m[3]+sign*m[k]; b=m[11]+sign*m[8+k];
                d=m[15]+sign*m[12+k];
            } else {
                int sign=p==4?1:-1;
                a=sign*m[3]; b=sign*m[11];
                d=sign*m[15]+(p==4?-NEAR_W:far/4096f);
            }
            wrapX[p]=a*2f;wrapZ[p]=b*2f;
            wrapBias[p]=d+1.02f*Math.abs(a)+1.18f*Math.abs(b)+.01f;
        }
        float lo=Float.POSITIVE_INFINITY, hi=Float.NEGATIVE_INFINITY;
        for(int u=0;u<6;u++)for(int v=u+1;v<6;v++){
            float det=wrapX[u]*wrapZ[v]-wrapX[v]*wrapZ[u];
            if(Math.abs(det)<1e-6f)continue;
            float x=(wrapZ[u]*wrapBias[v]-wrapZ[v]*wrapBias[u])/det;
            float z=(wrapX[v]*wrapBias[u]-wrapX[u]*wrapBias[v])/det;
            boolean inside=true;
            for(int p=0;p<6;p++)if(p!=u&&p!=v&&wrapX[p]*x+wrapZ[p]*z+wrapBias[p]<-.001f){
                inside=false;break;
            }
            if(inside){lo=Math.min(lo,z);hi=Math.max(hi,z);}
        }
        if(lo>hi)return false;
        // A guard only for unsupported degenerate/panoramic projection matrices;
        // the ordinary viewport bounds come from the intersections above.
        float row=g.gridRowSpacing();
        wrapLoZ=Math.max(-WRAP_GUARD,(int)Math.floor((lo+fz)/row));
        wrapHiZ=Math.min(WRAP_GUARD,(int)Math.ceil((hi+fz)/row));
        return wrapLoZ<=wrapHiZ;
    }

    void wrappedSpan(float z,float xShift){
        float lo=-WRAP_GUARD,hi=WRAP_GUARD;
        for(int p=0;p<6;p++){
            float a=wrapX[p], base=wrapZ[p]*z+wrapBias[p]+a*xShift;
            if(a>0f)lo=Math.max(lo,-base/a);
            else if(a<0f)hi=Math.min(hi,-base/a);
            else if(base<0){lo=1f;hi=0f;break;}
        }
        wrapLoX=(int)Math.ceil(lo);
        wrapHiX=(int)Math.floor(hi);
    }

    // Near clipping on a straddling triangle / segment. Far is intentionally NOT
    // interpolated: the SIS rejects the primitive if even one far flag is set.
    final int[] triW=new int[3]; int triN;
    int firstLineW; boolean secondLine;
    private final float[] clipped=new float[24];
    int finishTriangle(float[] a,int end) {
        int start=end-18;
        if(clipsFar(triW[0]) || clipsFar(triW[1]) || clipsFar(triW[2])) return start;
        if(triW[0]>=NEAR && triW[1]>=NEAR && triW[2]>=NEAR)return end;
        if(triW[0]<NEAR && triW[1]<NEAR && triW[2]<NEAR)return start;
        int n=0;
        for(int i=0,j=2;i<3;j=i++) {
            boolean was=triW[j]>=NEAR,now=triW[i]>=NEAR;
            int old=start+j*6,cur=start+i*6;
            if(now!=was) {
                float t=(float)(NEAR-triW[j])/(triW[i]-triW[j]);
                for(int k=0;k<6;k++)clipped[n++]=a[old+k]+t*(a[cur+k]-a[old+k]);
            }
            if(now) {System.arraycopy(a,cur,clipped,n,6);n+=6;}
        }
        System.arraycopy(clipped,0,a,start,18);
        if(n==18)return end;
        System.arraycopy(clipped,0,a,end,6);System.arraycopy(clipped,12,a,end+6,12);
        return end+18;
    }
    int finishLine(float[] a,int end,int w) {
        if(!secondLine){firstLineW=w;secondLine=true;return end;}
        secondLine=false;
        if(clipsFar(firstLineW)||clipsFar(w)||(firstLineW<NEAR&&w<NEAR))return end-12;
        if(firstLineW<NEAR||w<NEAR){
            int i=end-12,j=end-6, dest=firstLineW<NEAR?i:j;
            float t=(float)(NEAR-firstLineW)/(w-firstLineW);
            for(int k=0;k<6;k++)a[dest+k]=a[i+k]+t*(a[j+k]-a[i+k]);
        }
        return end;
    }
}
