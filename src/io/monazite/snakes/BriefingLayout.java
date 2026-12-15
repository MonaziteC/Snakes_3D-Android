package io.monazite.snakes;

/** Layout of the scripted training pages. Coordinates are in the safe HUD area. */
final class BriefingLayout {
    static final int SLOTS=9;
    static final float FIRST=5f, PITCH=15f, FONT=10f;
    static float scale(float w,float h) {
        return Math.min(w/240f,h/320f);
    }
    static float textTop(float w,float h) {
        float unit=scale(w,h);
        return FIRST*unit+Math.min(.045f*h,(h-320*unit)*.12f);
    }
    static float mapTop(float w,float h) {
        return Math.max(.32f*h,textTop(w,h)+(SLOTS*PITCH+4f)*scale(w,h));
    }
    static float mapBottom(float h) {return h*.92f;}

    // Keep the original orbit and perspective. Fit the visible geometry in
    // projected space, preserving pixel aspect even on narrow phones.
    static void fit(float[] vp,float[] vertices,int count,int screenW,int screenH,int w,int h) {
        float left=Float.POSITIVE_INFINITY,right=-left,bottom=left,top=right;
        for(int j=0;j<count;j+=6) {
            float x=vertices[j],y=vertices[j+1],z=vertices[j+2];
            float depth=vp[3]*x+vp[7]*y+vp[11]*z+vp[15];
            if(depth<=.001f) continue;
            float u=(vp[0]*x+vp[4]*y+vp[8]*z+vp[12])/depth;
            float v=(vp[1]*x+vp[5]*y+vp[9]*z+vp[13])/depth;
            left=Math.min(left,u); right=Math.max(right,u);
            bottom=Math.min(bottom,v); top=Math.max(top,v);
        }
        if(!(right>left && top>bottom)) return;
        float factor=Math.min(1.68f*w/((right-left)*screenW),1.8f*h/((top-bottom)*screenH));
        float sx=factor*screenW/w, sy=factor*screenH/h;
        float cx=(left+right)*.5f, cy=(top+bottom)*.5f;
        for(int i=0;i<16;i+=4) {
            vp[i]=sx*(vp[i]-cx*vp[i+3]);
            vp[i+1]=sy*(vp[i+1]-cy*vp[i+3]);
        }
    }
    private BriefingLayout(){}
}
