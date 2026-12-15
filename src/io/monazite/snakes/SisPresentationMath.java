package io.monazite.snakes;

/* loaded from: classes.dex */
final class SisPresentationMath {
    private SisPresentationMath() {
    }

    static float playFadeRadius(int i, int i2) {
        return Math.min(i2, (i * 0.5f) + 2.5f);
    }

    static float fade(float f, float f2, float f3, float f4) {
        if (f4 <= 0.0f || f3 <= 0.0f) {
            return 1.0f;
        }
        float fMax = Math.max(0.0f, Math.min(1.0f, ((f4 - 2.5f) - Math.max(Math.abs(f), Math.abs(f2) / f3)) / 3.0f));
        return fMax * fMax * (3.0f - (fMax * 2.0f));
    }

    // Repeating plane only. The fog distance stays independent of the sampled
    // rectangle. Intersect the camera frustum with each staggered board row.
    static final class Horizon {
        private float forwardX, forwardZ, end, row;
        private final float[] ax = new float[5], az = new float[5], bias = new float[5];
        int extent, first, last;

        boolean configure(float[] vp, float spacing, float radius) {
            float depth = (float)Math.hypot(vp[3], vp[11]);
            float lateral = (float)Math.hypot(vp[0], vp[8]);
            if (depth < 1e-5f || lateral < 1e-5f || spacing <= 0f || radius <= 2.5f) return false;
            forwardX = vp[3] / depth;
            forwardZ = vp[11] / depth;
            row = spacing;
            // Preserve the furthest corner of the original X/Z fade in every direction.
            end = (radius - 2.5f) * (float)Math.hypot(1f, row);
            // Plane inequalities in tile units. Include both wall heights and
            // the entire footprint so a tile entering from the side never pops.
            for (int i=0; i<4; i++) {
                int k=i/2, sign=(i%2==0 ? 1 : -1);
                ax[i]=vp[3]+sign*vp[k];
                az[i]=vp[11]+sign*vp[8+k];
                bias[i]=(vp[15]+sign*vp[12+k])*.5f + 1.5f*Math.abs(vp[7]+sign*vp[4+k])
                        + .66f*(Math.abs(ax[i])+Math.abs(az[i])) + .01f;
            }
            ax[4]=-forwardX;
            az[4]=-forwardZ;
            bias[4]=end+1f;
            // Bound the scan by the widest projected row, accounting for
            // off-centre views, stagger and the fractional movement of the head.
            float halfW=Math.abs(vp[15])*.5f + depth*(end+1f) + 1.5f*Math.abs(vp[7]);
            float side=(halfW+Math.abs(vp[12])*.5f+1.5f*Math.abs(vp[4]))/lateral;
            float back=(Math.abs(vp[15])*.5f+1.5f*Math.abs(vp[7]))/depth;
            // Bound work for a nearly vertical camera, where the W plane is flat.
            extent=Math.min(64,(int)Math.ceil((Math.hypot(Math.max(end,back),side)+3f)/row));
            return true;
        }

        void span(int dz, float shiftX, float shiftZ) {
            float z=dz*row-shiftZ;
            float lo=-extent, hi=extent;
            for (int i=0; i<5; i++) {
                float a=ax[i], b=az[i]*z+bias[i]+a*shiftX;
                if (a>0f) lo=Math.max(lo,-b/a);
                else if (a<0f) hi=Math.min(hi,-b/a);
                else if (b<0f) { lo=1; hi=0; break; }
            }
            first=(int)Math.ceil(lo);
            last=(int)Math.floor(hi);
        }

        private boolean intersects(float x, float z) {
            for (int i=0;i<5;i++) {
                if (ax[i]*x+az[i]*z+bias[i]<0f) return false;
            }
            return true;
        }

        // Match a unique item to its visible floor copy across a wrap. Keep
        // the nearest copy if several are in view on a small board.
        float itemX, itemZ;
        boolean place(float x, float z, int size) {
            itemX=x;
            itemZ=z;
            if (intersects(x,z)) return true;
            if (size*row*.5f>extent+1f) return false;
            float best=Float.POSITIVE_INFINITY;
            for (int j=-1;j<=1;j++) for (int i=-1;i<=1;i++) {
                if (i==0 && j==0) continue;
                float a=x+i*size, b=z+j*size*row;
                float r=a*a+b*b;
                if (r<best && intersects(a,b)) {
                    itemX=a;
                    itemZ=b;
                    best=r;
                }
            }
            return best<Float.POSITIVE_INFINITY;
        }

        float shade(float x, float z) {
            float t=Math.max(0f,Math.min(1f,(end-(x*forwardX+z*forwardZ))/3f));
            return t*t*(3f-2f*t);
        }
    }

    static int[] tutorialBounds(int i, int i2, int i3, int i4, float f, float f2, float f3) {
        if (i <= 0 || i2 <= 0 || f <= 0.0f || f2 <= 0.0f || f3 <= 0.0f) {
            return null;
        }
        int left=Math.max(0,i3), right=Math.min(i,Math.round(i3+f*f3));
        int top=Math.max(0,(int)Math.ceil(i4+BriefingLayout.mapTop(f,f2)*f3));
        int bottom=Math.min(i2,(int)Math.floor(i4+BriefingLayout.mapBottom(f2)*f3));
        if(right<=left || bottom<=top) return null;
        return new int[]{left,top,right,bottom};
    }
}
