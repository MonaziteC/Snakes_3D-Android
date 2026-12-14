package io.monazite.snakes;
/** 6e79c vertex processing; includes both perspective paths and nonperspective path.
 * Bounds are literal gfx fields +150..164. Output is the original Q12 screen vertex and flags.
 * This is not the polygon clipper or rasterizer. */
public final class OriginalProjection {
    private OriginalProjection(){}
    public static final class Bounds {
        public int maxX,maxY,minX,minY,minW,maxW;
    }
    public static final class Vertex {
        public final int[] v; public final int flags;
        Vertex(int[] v,int flags){this.v=v;this.flags=flags;}
    }
    public static int flags(int[] v,Bounds b){return (v[0]<b.minX?2:v[0]>b.maxX?1:0)|(v[1]<b.minY?8:v[1]>b.maxY?4:0)|(v[3]<b.minW?16:0)|(v[3]>b.maxW?32:0);}
    public static Vertex project(int[] point,int[] model8,int[] view48,int[] projection88,Bounds b,boolean perspective,boolean split,int depth258){
        int[] v;
        if(!perspective){v=OriginalCameraSpecial.transform(model8,point);int flags=flags(v,b);v[3]=depth258;return new Vertex(v,flags);}
        v=split?OriginalCameraSpecial.transform(view48,OriginalCameraSpecial.transform(model8,point)):OriginalCameraSpecial.transform(OriginalView.compose(model8,view48),point);
        if(v[3]!=0){int r=1073741824/v[3];v[0]=(int)(((long)v[0]*r)>>18);v[1]=(int)(((long)v[1]*r)>>18);}
        int x=v[0],y=v[1],z=v[2];
        v[0]=(int)(((long)projection88[0]*x+(long)projection88[1]*y+(long)projection88[2]*z)>>12)+projection88[3];
        v[1]=(int)(((long)projection88[4]*x+(long)projection88[5]*y+(long)projection88[6]*z)>>12)+projection88[7];
        int f=flags(v,b);if((f&16)!=0){if((f&3)!=0)f|=3;if((f&12)!=0)f|=12;}
        return new Vertex(v,f);
    }
}
