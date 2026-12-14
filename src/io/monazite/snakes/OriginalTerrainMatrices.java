package io.monazite.snakes;
/** 341c0: all three terrain modes present in the supplied DAT set (2,3,7).
 * One call is one original matrix-builder update, not one Android rendered frame. */
public final class OriginalTerrainMatrices {
    private OriginalTerrainMatrices(){}
    public static final class State {
        public int mode,width,centerX,bend,increment,remaining;
        public boolean deforming;
        public int[] columns;
    }
    public static void update(State s){
        if(s.width<=0||s.width>4096)throw new IllegalArgumentException("terrain width");
        if(s.mode!=2&&s.mode!=3&&s.mode!=7)throw new IllegalArgumentException("unported matrix producer "+s.mode);
        s.columns=new int[(s.width+3)*16];
        int extent=0;
        if(s.mode==7){s.bend+=s.increment;if(--s.remaining==0)s.deforming=false;extent=Math.max(-1024,-s.bend);}
        else s.deforming=false;
        for(int i=-1;i<=s.width+1;i++){
            int d=i-s.centerX;int[] a;
            if(s.mode==2)a=OriginalView.identity();
            else if(extent==0)a=OriginalView.translation(d<<13,0,0);
            else{
                boolean blend=s.bend<512;int e=blend?-512:extent;
                int step=e/s.width,divisor=OriginalCameraTarget.mul(e,25739);
                int radius=(int)(((long)(1073741824/divisor)*(s.width<<13))>>18);
                a=OriginalView.compose(OriginalView.translation(0,radius,0),OriginalView.rz(-step*d));
                a=OriginalView.compose(a,OriginalView.translation(0,-radius,0));
                if(blend){int q=(int)(((long)s.bend*2097152)>>18);int[] flat=OriginalView.translation(d<<13,0,0);for(int j=0;j<16;j++)a[j]=OriginalCameraTarget.mul(a[j],q)+OriginalCameraTarget.mul(flat[j],4096-q);}
            }
            System.arraycopy(a,0,s.columns,(i+1)*16,16);
        }
    }
}
