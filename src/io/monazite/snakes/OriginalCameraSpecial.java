package io.monazite.snakes;

/** Secondary camera dispatch 3/4/5/7/8 in 24ee0. Inputs are original ABI state. */
public final class OriginalCameraSpecial {
    private OriginalCameraSpecial(){}
    public static final class Inputs {
        /** First level object (4a0bc,4a0d0); raw four-component position and type. */
        public int[] objectPosition;
        public int objectType;
        /** 39c84: qualifying level record, raw world point. */
        public int[] levelTarget;
    /** 449a8: tail ring record, position and two angles. */
        public int[] tailPosition,tailAngles;
    }
    static int mul(int a,int b){return (int)(((long)a*b)>>12);}
    static int[] transform(int[] m,int[] p){int[] o=new int[4];for(int r=0;r<4;r++){long v=0;for(int k=0;k<4;k++)v+=(long)m[r*4+k]*p[k];o[r]=(int)(v>>12);}return o;}
    public static int[] objectWorld(int[] p,OriginalCameraTarget.Terrain t){
        if(p==null||p.length<3)throw new IllegalArgumentException("object position");
        int[] m=t.localMatrix(p[0]);m[11]=t.zTranslation(p[2]);
        // 33028 writes the Z translation directly; 52fc transforms homogeneous origin.
        return transform(m,new int[]{0,0,0,4096});
    }
    public static int objectYaw(int type){switch(type){case 2:return 2048;case 4:case 129:return 1024;case 8:case 130:return -1024;case 131:return 341;case 132:return -341;case 133:return 1706;case 134:return -1706;default:return 0;}}
        /** 39c84 scans 512 records twice: exact type 77824 first, then all eligible.
     * The match counter carries across passes, including duplicate eligible records. */
    public static final class LevelRecord {
        public boolean active,flag52,flag53;
        public int type;
        public int[] position=new int[4],alternate=new int[4];
    }
    public static int[] levelTarget(LevelRecord[] records,int ordinal,boolean alternate){
        if(records.length!=512||ordinal<0)throw new IllegalArgumentException("level records");
        int count=0;
        for(int pass=0;pass<2;pass++)for(LevelRecord r:records){
            if(r!=null&&r.active&&!r.flag52&&!r.flag53&&(pass!=0||r.type==77824)){
                if(count++==ordinal)return (alternate?r.alternate:r.position).clone();
            }
        }
        return new int[]{0,0,0,4096};
    }
    /** 449a8: chosen ring is (headIndex-length+1)&63, record stride 88. */
    public static int tailRing(int headIndex,int length){return (headIndex-length+1)&63;}
    public static int[] tailWorld(int[] p,int[] a,OriginalCameraTarget.Terrain t){
        if(p==null||p.length<3||a==null||a.length<2)throw new IllegalArgumentException("tail ring");
        int[] m=OriginalView.compose(OriginalView.rx(-a[0]),OriginalView.ry(-a[1]));m[3]=0;m[7]=p[1];m[11]=t.zTranslation(p[2]);
        return transform(OriginalView.compose(m,t.localMatrix(p[0])),new int[]{0,0,0,4096});
    }
    /** 3fc8: two original reciprocal/Newton iterations, not Math.sqrt. */
    public static int sqrtQ12(int x){if(x==0)return 0;if(x<0)throw new IllegalArgumentException("negative squared distance");int e=20-Integer.numberOfLeadingZeros(x);int v=e>0?x>>(e>>1):x<<((-e)>>1);for(int i=0;i<2;i++)v=(v+(int)(((long)x*(1073741824/v))>>18))>>1;return v;}
    /** 3d0c, including original decreasing cosine lookup at 3a98. */
    public static int acosRatio(int n,int d){if(d==0)return 0;int q=(int)(((long)n*(1073741824/d))>>18);if(q>4096)return 0;if(q< -4096)return 2048;int a=Math.abs(q),row=128,step=128;int[] c=IntroTrigTable.COS;while(step!=0){int v=c[row];if(v==a)return q<0?2048-row*4:row*4;row+=v<=a?-step:step;step>>=1;}int sign=c[row]<a?-1:1,next=(row+sign)&255;int den=(c[next]-c[row])*sign;int out=row*4+((next-row)*4*sign)*((a-c[row])*sign)/den;return q<0?2048-out:out;}
    static int targetYaw(int[] p,int[] target){int dx=p[0]-target[0],dz=p[2]-target[2];int len=sqrtQ12(mul(dx,dx)+mul(dz,dz));int a=p[1]>0?-acosRatio(-dz,len):acosRatio(dz,len);return dx>0?-a:a;}
    static void place(OriginalView.Fields f,int[] p){f.f168=-p[0];f.f16c=-p[1];f.f170=-p[2];}
    static void track(OriginalView.Fields f,int[] a,boolean shiftCurrentYaw){f.f17c=OriginalCamera.stepAngle(f.f17c,a[0]-327);f.f180+=mul(OriginalView.angleDelta(f.f180-(shiftCurrentYaw?327:0),a[1]),1433);f.f184=OriginalCamera.stepAngle(f.f184,a[2]);}
    public static void apply(int dispatch,OriginalView.Fields f,int[] p,int[] a,OriginalCameraTarget.Terrain t,Inputs in){
        switch(dispatch){
            case 0:return;
            case 1:case 6:place(f,p);return;
            case 2:place(f,p);track(f,a,false);return;
            case 4:place(f,p);track(f,a,true);return;
            case 8:place(f,objectWorld(in.objectPosition,t));return;
            case 7:place(f,objectWorld(in.objectPosition,t));track(f,new int[]{0,objectYaw(in.objectType),0},false);return;
            case 3:case 5:
                int[] target=dispatch==3?in.levelTarget:tailWorld(in.tailPosition,in.tailAngles,t);
                if(target==null||target.length<3)throw new IllegalArgumentException("missing level target");
                f.f180=OriginalCamera.stepAngle(f.f180,targetYaw(p,target));f.f17c=a[0]-327;
                if(dispatch==5){f.f184-=2;if(f.f178<32768)f.f178+=2048;}
                place(f,p);return;
            default: return;
        }
    }
}
