package io.monazite.snakes;

import java.util.Arrays;

/** SIS camera target getters 447b0/44b44, with terrain helpers 33028/331c4/3a974.
 * Inputs are original Q12 struct fields and original column matrices, not Android grid coordinates.
 * Column generation and runtime field production are separate from these getters. */
public final class OriginalCameraTarget {
    private OriginalCameraTarget(){}
    static int mul(int a,int b){return (int)(((long)a*b)>>12);}
    static int wrapOnce(int x,int period,int half){if(x< -half)x+=period;if(x>half)x-=period;return x;}
    public static final class Terrain {
        public int mode,width,height,centerX,centerZ,header,originX,originZ,bend;
        public boolean deforming;
        /** CLevel+308: original column matrix array, including boundary columns. */
        public int[] columns;
        public int zTranslation(int z){
            int period=height<<12;
            if(header==3)period=mul(period,3547);
            if(mode==2||mode==8)return wrapOnce(z-(originZ+2048),period,period>>1)<<1;
            if(mode==9&&originZ!=(centerZ<<12))return wrapOnce(z-originZ,period,period>>1)<<1;
            return (z-(centerZ<<12))<<1;
        }
        public int[] localMatrix(int x){
            int i=x>>12;
            if(mode!=2&&mode!=1&&mode!=9&&x==(i<<12))return column(i);
            if(mode==4||mode==6||mode==7||mode==8){
                int[] a=column(i),b=column(i+1);int f=x-(i<<12);
                for(int j=0;j<16;j++)a[j]+=mul(b[j]-a[j],f);
                return a;
            }
            int p=x-(centerX<<12);
            if(mode==2||(mode==9&&originX!=(centerX<<12)))p=wrapOnce(x-originX,width<<12,(width/2)<<12);
            return OriginalView.translation(p<<1,0,0);
        }
        void sampleColumn(int x,int[] out){
            int i=Math.max(-1,Math.min(width,x>>12));
            int f=Math.max(0,Math.min(4096,x-(i<<12)));
            int a=(i+1)*16,b=a+16;
            for(int j=0;j<16;j++)out[j]=columns[a+j]+mul(columns[b+j]-columns[a+j],f);
        }
        private int[] column(int i){int o=(i+1)*16;if(columns==null||o<0||o+16>columns.length)throw new IllegalArgumentException("missing original column matrix "+i);return Arrays.copyOfRange(columns,o,o+16);}
        public int tilt(int x){
            int d=x-(centerX<<12);
            if(mode==7)return mul(-(-1024/width),d);
            if(mode==4)return mul(-((deforming?bend:4096)/width),d);
            // 3c00(1024) is a fixed inverse tangent lookup result from original table (159).
            if(mode==6)return mul(159,OriginalIntro.trig(d>>3,true));
            return 0;
        }
    }
    public static final class Body {
        public final int[] position=new int[3],positionDelta=new int[3],angles=new int[3],angleDelta=new int[3];
        public int weight,yawOffset;
        public int[] interpolatedPosition(){return interpolate(position,positionDelta,weight);}
        public int[] interpolatedAngles(){return interpolate(angles,angleDelta,weight);}
    }
    private static int[] interpolate(int[] base,int[] delta,int weight){int[] a=new int[3];for(int i=0;i<3;i++)a[i]=base[i]+mul(delta[i],weight);return a;}
    public static int[] position(Body b,Terrain t){
        int[] p=b.interpolatedPosition(),a=b.interpolatedAngles();
        int[] m=OriginalView.compose(OriginalView.rx(-a[0]),OriginalView.ry(-(a[1]+b.yawOffset)));
        m[3]=0;m[7]=p[1];m[11]=t.zTranslation(p[2]);
        m=OriginalView.compose(m,t.localMatrix(p[0]));
        // 4fe0 transform of homogeneous origin; return four transformed coordinates.
        return new int[]{m[3],m[7],m[11],m[15]};
    }
    public static int[] angles(Body b,Terrain t){int[] a=b.interpolatedAngles();return new int[]{a[0],a[1]+b.yawOffset,-t.tilt(b.interpolatedPosition()[0])};}
    /** 26c30: clear the three transient vectors; caller owns +fd and C8 lifecycle. */
    public static void reset(OriginalCamera.State s,boolean useLevel,int level){
        s.mode=OriginalCamera.selectMode(s.mode,useLevel,level);
        OriginalView.Fields f=s.view;
        f.f190=f.f194=f.f198=f.f1a0=f.f1a4=f.f1a8=f.f1b0=f.f1b4=f.f1b8=0;
    }
    /** 306f8: user view selection clears +fc and sets +fd (caller owns flags). */
    public static int cycleMode(int mode){switch(mode){case 0:return 6;case 6:return 7;case 7:return 10;case 10:return 0;default:return mode;}}
    /** Constructor subset dfb8..e124. Returns initial C8; view108 starts identity. */
    public static int[] initialize(OriginalCamera.State s){
        s.view.f178=s.g18c=16793;
        s.g100=(int)(((long)(1073741824/s.g18c)*4096)>>18);
        OriginalView.Fields f=s.view;f.f190=f.f194=f.f198=f.f1a0=f.f1a4=f.f1a8=f.f1b0=f.f1b4=f.f1b8=0;
        int[] c=OriginalView.identity();c[5]=-4096;c[10]=0;c[14]=s.g100;return c;
    }
    /** 24ee0 through final 63a8, convenience overload for regular gameplay.
     * Special dispatches 3/5/7/8 require the overload with explicit inputs.
     * The supplied C8 is an in/out array. */
    public static int[] completeView(OriginalCamera.State s,boolean useLevel,int level,boolean fd,int width,int height,Body b,Terrain t,int[] matrixC8){
        return completeView(s,useLevel,level,fd,width,height,b,t,matrixC8,new OriginalCameraSpecial.Inputs());
    }
    /** Full secondary dispatch; caller supplies actual selected body and level/object state. */
    public static int[] completeView(OriginalCamera.State s,boolean useLevel,int level,boolean fd,int width,int height,Body b,Terrain t,int[] matrixC8,OriginalCameraSpecial.Inputs special){
        if(matrixC8.length!=16)throw new IllegalArgumentException("C8");
        int[] p=position(b,t),a=angles(b,t);
        OriginalCamera.front(s,useLevel,level,fd,width,height,Arrays.copyOf(p,3),a);
        if(fd&&(s.mode==0||s.mode==6||s.mode==7)){matrixC8[5]=-4096;matrixC8[10]=0;}
        if(fd&&(s.mode==0||s.mode==6||s.mode==7||s.mode==10))matrixC8[14]=s.g100;
        OriginalView.Fields f=s.view;
        OriginalCameraSpecial.apply(s.dispatch,f,p,a,t,special);
        return OriginalView.final48(f,matrixC8);
    }
}
