package io.monazite.snakes;

/** Android presentation policy; does not modify native simulation or camera state. */
final class SisPresentationMath {
    private SisPresentationMath(){}
    static float fade(float x,float z,float row,float radius){
        if(radius<=0 || row<=0)return 1f;
        // Terrain centers are scanned around a committed cell, while the display
        // follows a fractional position. Reserve room for the fractional offset,
        // hex stagger and the tile's own outer vertices before the hard cutoff.
        float d=Math.max(Math.abs(x),Math.abs(z)/row);
        float t=Math.max(0f,Math.min(1f,(radius-2.5f-d)/3f));
        return t*t*(3f-2f*t);
    }
    static float uiScale(float w,float h){return Math.min(w/176f,h/268f);}
    static float tutorialTop(float w,float h){return .37f*h+2*uiScale(w,h);}
    static float tutorialBottom(float w,float h){float u=uiScale(w,h);return h-Math.max(21*u,.106f*h)-16*u;}
    /** Returns Android top-origin pixel rect, clipped to the physical surface. */
    static int[] tutorialBounds(int width,int height,int left,int top,float w,float h,float unit){
        if(width<=0||height<=0||w<=0||h<=0||unit<=0)return null;
        float margin=2*uiScale(w,h);
        int l=Math.max(0,(int)Math.ceil(left+margin*unit));
        int r=Math.min(width,(int)Math.floor(left+(w-margin)*unit));
        int t=Math.max(0,(int)Math.ceil(top+tutorialTop(w,h)*unit));
        int b=Math.min(height,(int)Math.floor(top+tutorialBottom(w,h)*unit));
        return r>l&&b>t?new int[]{l,t,r,b}:null;
    }
    static void fitProjection(float[] vp,int width,int height,int w,int h){
        // The original projection used the full physical surface. Preserve a
        // uniform physical pixel scale inside the smaller preview viewport.
        float a=width/(float)height, b=w/(float)h;
        float sx=Math.min(1f,a/b), sy=Math.min(1f,b/a);
        for(int i=0;i<16;i+=4){vp[i]*=sx;vp[i+1]*=sy;}
    }
}
