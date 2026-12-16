package io.monazite.snakes;

/* loaded from: classes.dex */
public final class OriginalView {

    public static final class Fields {
        public int f168;
        public int f16c;
        public int f170;
        public int f178;
        public int f17c;
        public int f180;
        public int f184;
        public int f190;
        public int f194;
        public int f198;
        public int f1a0;
        public int f1a4;
        public int f1a8;
        public int f1b0;
        public int f1b4;
        public int f1b8;
        public int f1c0;
    }

    private OriginalView() {
    }

    public static int[] identity() {
        return new int[]{4096, 0, 0, 0, 0, 4096, 0, 0, 0, 0, 4096, 0, 0, 0, 0, 4096};
    }

    public static int[] translation(int i, int i2, int i3) {
        int[] iArrIdentity = identity();
        iArrIdentity[3] = i;
        iArrIdentity[7] = i2;
        iArrIdentity[11] = i3;
        return iArrIdentity;
    }

    public static int[] rx(int i) {
        int iTrig = OriginalIntro.trig(i, false);
        int iTrig2 = OriginalIntro.trig(i, true);
        return new int[]{4096, 0, 0, 0, 0, iTrig2, -iTrig, 0, 0, iTrig, iTrig2, 0, 0, 0, 0, 4096};
    }

    public static int[] ry(int i) {
        int iTrig = OriginalIntro.trig(i, false);
        int iTrig2 = OriginalIntro.trig(i, true);
        return new int[]{iTrig2, 0, iTrig, 0, 0, 4096, 0, 0, -iTrig, 0, iTrig2, 0, 0, 0, 0, 4096};
    }

    public static int[] rz(int i) {
        int iTrig = OriginalIntro.trig(i, false);
        int iTrig2 = OriginalIntro.trig(i, true);
        return new int[]{iTrig2, -iTrig, 0, 0, iTrig, iTrig2, 0, 0, 0, 0, 4096, 0, 0, 0, 0, 4096};
    }

    public static int[] compose(int[] iArr, int[] iArr2) {
        if (iArr.length != 16 || iArr2.length != 16) {
            throw new IllegalArgumentException();
        }
        int[] iArr3 = new int[16];
        for (int i = 0; i < 4; i++) {
            for (int i2 = 0; i2 < 4; i2++) {
                long j = 0;
                for (int i3 = 0; i3 < 4; i3++) {
                    j += iArr2[(i * 4) + i3] * iArr[(i3 * 4) + i2];
                }
                iArr3[(i * 4) + i2] = (int) (j >> 12);
            }
        }
        return iArr3;
    }

    public static int[] rotation(Fields fields) {
        return rotation(fields, fields.f180);
    }

    private static int[] rotation(Fields fields, int i) {
        return rotation(fields,fields.f17c,i,fields.f184);
    }

    private static int[] rotation(Fields fields,int pitch,int yaw,int roll) {
        int[] matrix=identity();
        if(roll!=0||fields.f1b8!=0)matrix=compose(matrix,rz(roll+fields.f1b8));
        if(yaw!=0||fields.f1b4!=0)matrix=compose(matrix,ry(yaw+fields.f1b4));
        return (pitch==0&&fields.f1b0==0)?matrix:compose(matrix,rx(pitch+fields.f1b0));
    }

    public static int[] view108(Fields fields) {
        return view108(fields, fields.f180);
    }

    static int[] view108(Fields fields, int i) {
        return view108(fields, i, fields.f168, fields.f16c, fields.f170);
    }

    static int[] view108(Fields fields, int i, int i2, int i3, int i4) {
        return view108(fields, fields.f17c, i, fields.f184, i2, i3, i4);
    }

    static int[] view108(Fields fields, int pitch,int yaw,int roll,int i2,int i3,int i4) {
        return viewWithRotation(fields,rotation(fields,pitch,yaw,roll),i2,i3,i4);
    }

    private static int[] betweenRotations(int from,int to,double u,boolean yaw) {
        return betweenRotations(from,to,u,yaw?1:2);
    }

    private static int[] betweenRotations(int from,int to,double u,int axis) {
        int c0=OriginalIntro.trig(from,true),s0=OriginalIntro.trig(from,false);
        int c1=OriginalIntro.trig(to,true),s1=OriginalIntro.trig(to,false);
        int c=c0,s=s0;
        if(c0!=c1||s0!=s1) {
            // Interpolate the endpoint radius as well as its direction, so
            // native Q12 endpoint rounding is preserved exactly. Renormalize
            // the pair, rather than shrinking/shearing the camera basis.
            double cs=c0+(c1-c0)*u,ss=s0+(s1-s0)*u;
            double a=Math.sqrt((double)c0*c0+(double)s0*s0);
            double b=Math.sqrt((double)c1*c1+(double)s1*s1);
            double d=Math.sqrt(cs*cs+ss*ss);
            double norm=d==0?1:(a+(b-a)*u)/d;
            c=(int)Math.round(cs*norm);s=(int)Math.round(ss*norm);
        }
        if(axis==0)return new int[]{4096,0,0,0,0,c,-s,0,0,s,c,0,0,0,0,4096};
        if(axis==1)return new int[]{c,0,s,0,0,4096,0,0,-s,0,c,0,0,0,0,4096};
        return new int[]{c,-s,0,0,s,c,0,0,0,0,4096,0,0,0,0,4096};
    }

    // Blend the actual native sine/cosine pairs. Looking up a rounded
    // intermediate angle reintroduces quantization as the camera settles.
    static int[] flatYaw(Fields f,int from,float phase) {
        int[] m=betweenRotations(from,f.f180,phase,true);
        if(f.f184!=0||f.f1b8!=0)m=compose(rz(f.f184+f.f1b8),m);
        if(f.f17c!=0||f.f1b0!=0)m=compose(m,rx(f.f17c+f.f1b0));
        return viewWithRotation(f,m,f.f168,f.f16c,f.f170);
    }

    static int[] steadyTerrainRoll(Fields f,int[] a,int[] b,long sub,long span,int x,int y,int z) {
        if(sub<=0||sub>=span||a[5]==b[5])
            return view108(f,a[3],a[4],sub>=span?b[5]:a[5],x,y,z);
        int[] m=betweenRotations(a[5]+f.f1b8,b[5]+f.f1b8,(double)sub/span,false);
        if(a[4]!=0||f.f1b4!=0) m=compose(m,ry(a[4]+f.f1b4));
        if(a[3]!=0||f.f1b0!=0) m=compose(m,rx(a[3]+f.f1b0));
        return viewWithRotation(f,m,x,y,z);
    }

    static int[] straightTerrainView(Fields f,int[] a,int[] b,long sub,long span,int x,int y,int z) {
        if(sub<=0) return view108(f,a[3],a[4],a[5],x,y,z);
        if(sub>=span) return view108(f,b[3],b[4],b[5],x,y,z);
        double u=(double)sub/span;
        int[] m=betweenRotations(a[5]+f.f1b8,b[5]+f.f1b8,u,2);
        m=compose(m,betweenRotations(a[4]+f.f1b4,b[4]+f.f1b4,u,1));
        m=compose(m,betweenRotations(a[3]+f.f1b0,b[3]+f.f1b0,u,0));
        return viewWithRotation(f,m,x,y,z);
    }

    private static int[] idealRotation(double q) {
        double rad=q*Math.PI/2048.0;
        int c=(int)Math.round(4096.0*Math.cos(rad)),s=(int)Math.round(4096.0*Math.sin(rad));
        return new int[]{c,-s,0,0,s,c,0,0,0,0,4096,0,0,0,0,4096};
    }

    // Render-only reference: preserve native pitch/yaw and evaluate the
    // already sampled fractional bank directly, avoiding the uneven LUT.
    static int[] idealDisplayView(Fields f,int pitch,int yaw,double roll,int x,int y,int z) {
        int[] m=idealRotation(roll+f.f1b8);
        if(yaw!=0||f.f1b4!=0)m=compose(m,ry(yaw+f.f1b4));
        if(pitch!=0||f.f1b0!=0)m=compose(m,rx(pitch+f.f1b0));
        return viewWithRotation(f,m,x,y,z);
    }

    private static int[] viewWithRotation(Fields fields,int[] rotation,int i2,int i3,int i4) {
        int[] iArrCompose = compose(compose(translation(i2, i3, i4), compose(rotation, translation(0, 0, fields.f1a8))), translation(0, 0, fields.f178));
        int[] iArrIdentity = identity();
        if (fields.f198 != 0) {
            iArrIdentity = compose(iArrIdentity, rz(fields.f198));
        }
        if (fields.f194 != 0) {
            iArrIdentity = compose(iArrIdentity, ry(fields.f194));
        }
        if (fields.f17c != 0) {
            iArrIdentity = compose(iArrIdentity, rx(fields.f190));
        }
        return compose(compose(iArrCompose, iArrIdentity), translation(fields.f1a0 + fields.f1c0, fields.f1a4, 0));
    }

    public static int[] final48(Fields fields, int[] iArr) {
        return compose(view108(fields), iArr);
    }

    public static int angleDelta(int i, int i2) {
        int i3 = i2 - i;
        while (i3 > 2048) {
            i3 -= 4096;
        }
        while (i3 < -2048) {
            i3 += 4096;
        }
        return i3;
    }
}
