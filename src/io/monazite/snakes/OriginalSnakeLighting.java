package io.monazite.snakes;

/** Normal-player snake lighting, SIS 97b0..9be4 (Q12, RGB444). */
final class OriginalSnakeLighting {
    private OriginalSnakeLighting() {}

    private static int mul(int a,int b) {return (int)(((long)a*b)>>12);}
    private static int rootStep(int n,int q) {
        return (q+(int)(((long)n*(0x40000000/q))>>18))>>1;
    }

    // Native body sets cull mode 2. 980c..9850 crosses
    // (v2 - v0) x (v1 - v0), with each product truncated separately.
    // Light direction is configured by the original foreground actor wrapper.
    static int red(int[] xyz,int a,int b,int c,int red444,boolean tail) {
        // 3fa98 selects native cull mode 1 for the separate tail cap;
        // 97d8..9808 reverses which difference occupies each cross operand.
        if(tail){int t=b;b=c;c=t;}
        int bx=xyz[b]-xyz[a],by=xyz[b+1]-xyz[a+1],bz=xyz[b+2]-xyz[a+2];
        int cx=xyz[c]-xyz[a],cy=xyz[c+1]-xyz[a+1],cz=xyz[c+2]-xyz[a+2];
        int x=mul(cy,bz)-mul(cz,by),y=mul(cz,bx)-mul(cx,bz),z=mul(cx,by)-mul(cy,bx);
        int sum=mul(x,x)+mul(y,y)+mul(z,z);
        int dot=0;
        if (sum>0) {
            // 3fc8 picks a binary initial estimate and takes two Newton steps.
            int shift=20-Integer.numberOfLeadingZeros(sum);
            int n=shift>0?sum>>(shift>>1):sum<<((-shift)>>1);
            int inv=0x40000000/rootStep(sum,rootStep(sum,n));
            int nx=(int)(((long)x*inv)>>18);
            int ny=(int)(((long)y*inv)>>18);
            int nz=(int)(((long)z*inv)>>18);
            dot=mul(nx,1519)+mul(ny,-3040)+mul(nz,2279);
        } else {
            // 6f448 leaves the original sub-quantum normal untouched.
            dot=mul(x,1519)+mul(y,-3040)+mul(z,2279);
        }
        // 9870 overwrites the normalizer's returned Z with 0x800.
        int level=Math.max(0,Math.min(15,(0xc00+(dot>>2))>>8));
        int red=(red444*((level<<12)/15))>>12;
        return (red*17)<<16;
    }
}
