package io.monazite.snakes;
/** Raw row-major 4x4 Q12 matrix operations recovered from S60. No guessed camera inputs.
 * 4fb8(out,a,b) invokes 6e2fc and computes b*a (not a*b).
 * 63a8 constructs gfx+108 and finally gfx+48. The caller must supply actual gfx fields,
 * including the existing +c8 matrix; the game-mode state producer remains separate.
 */
public final class OriginalView {
    private OriginalView(){}
    public static int[] identity(){return new int[]{4096,0,0,0,0,4096,0,0,0,0,4096,0,0,0,0,4096};}
    public static int[] translation(int x,int y,int z){int[] m=identity();m[3]=x;m[7]=y;m[11]=z;return m;}
    public static int[] rx(int a){int s=OriginalIntro.trig(a,false),c=OriginalIntro.trig(a,true);return new int[]{4096,0,0,0,0,c,-s,0,0,s,c,0,0,0,0,4096};}
    public static int[] ry(int a){int s=OriginalIntro.trig(a,false),c=OriginalIntro.trig(a,true);return new int[]{c,0,s,0,0,4096,0,0,-s,0,c,0,0,0,0,4096};}
    public static int[] rz(int a){int s=OriginalIntro.trig(a,false),c=OriginalIntro.trig(a,true);return new int[]{c,-s,0,0,s,c,0,0,0,0,4096,0,0,0,0,4096};}
    public static int[] compose(int[] a,int[] b){
        if(a.length!=16||b.length!=16)throw new IllegalArgumentException();
        int[] out=new int[16];
        for(int r=0;r<4;r++)for(int c=0;c<4;c++){long s=0;for(int k=0;k<4;k++)s+=(long)b[4*r+k]*a[4*k+c];out[4*r+c]=(int)(s>>12);}
        return out;
    }
    /** Offsets are literal gfx struct byte offsets, not camera semantic names. */
    public static final class Fields {
        public int f168,f16c,f170,f178,f17c,f180,f184,f190,f194,f198,f1a0,f1a4,f1a8,f1b0,f1b4,f1b8,f1c0;
    }
    public static int[] rotation(Fields f){return rotation(f,f.f180);}
    private static int[] rotation(Fields f,int yaw){
        int[] r=identity();
        if(f.f184!=0||f.f1b8!=0)r=compose(r,rz(f.f184+f.f1b8));
        if(yaw!=0||f.f1b4!=0)r=compose(r,ry(yaw+f.f1b4));
        if(f.f17c!=0||f.f1b0!=0)r=compose(r,rx(f.f17c+f.f1b0));
        return r;
    }
    /** 63a8..6700. Preserve each intermediate Q12 rounding and the original +17c gate. */
    public static int[] view108(Fields f){return view108(f,f.f180);}
    static int[] view108(Fields f,int yaw){
        return view108(f,yaw,f.f168,f.f16c,f.f170);
    }
    static int[] view108(Fields f,int yaw,int x,int y,int z){
        int[] r=rotation(f,yaw);
        r=compose(r,translation(0,0,f.f1a8));
        int[] v=compose(translation(x,y,z),r);
        v=compose(v,translation(0,0,f.f178));
        r=identity();
        if(f.f198!=0)r=compose(r,rz(f.f198));
        if(f.f194!=0)r=compose(r,ry(f.f194));
        if(f.f17c!=0)r=compose(r,rx(f.f190));
        v=compose(v,r);
        return compose(v,translation(f.f1a0+f.f1c0,f.f1a4,0));
    }
    public static int[] final48(Fields f,int[] matrixC8){return compose(view108(f),matrixC8);}
    /** 3ca0: signed shortest delta with both +/-2048 ties retained. */
    public static int angleDelta(int current,int target){int d=target-current;while(d>2048)d-=4096;while(d< -2048)d+=4096;return d;}
}
