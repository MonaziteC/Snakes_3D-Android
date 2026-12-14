package io.monazite.snakes;

/** SIS 24ee0 through 256dc, BEFORE secondary dispatch at 256e0.
 * Raw snake getter inputs are supplied by caller; this is not a complete view controller.
 * The original float-to-int and double-to-int imports are modeled as truncation.
 */
public final class OriginalCamera {
    private OriginalCamera(){}
    public static int selectMode(int current, boolean useLevel, int level){
        if(!useLevel)return current;
        return level==0||level==6||level==7||level==10?level:7;
    }
    /** 22d1c and 22cb0 use unsigned 32-bit products and a reciprocal multiply. */
    public static int scale(int value,int width,int height,boolean second){
        int percent=0;
        if(width==240&&height==320)percent=second?115:100;
        else if(width==320&&height==240)percent=second?115:85;
        else if(width==208&&height==176)percent=second?105:95;
        if(percent==0)return value;
        long p=Integer.toUnsignedLong(value*percent);
        return (int)((p*0x51eb851fL)>>>37);
    }
    public static int stepAngle(int current,int target){
        return current+(int)(((long)OriginalView.angleDelta(current,target)*1433)>>12);
    }
    public static final class State {
        // Engine offsets f4/f8, 254/258, gfx raw fields. Defaults deliberately zero.
        public int mode,dispatch,e254,e258,g18c,g100,g29c,g94,ga4,gdc,gf0;
        public final OriginalView.Fields view=new OriginalView.Fields();
        public int[] projection88=new int[16];
    }
    /** Source coordinates from 447b0 and angles from 44b44 (three Q12/angle words).
     * Those getters and the secondary dispatch are not implemented here. */
    public static void front(State s,boolean useLevel,int level,boolean fd,int width,int height,int[] position,int[] angles){
        if(position.length!=3||angles.length!=3)throw new IllegalArgumentException();
        OriginalView.Fields f=s.view;
        s.mode=selectMode(s.mode,useLevel,level);
        if(s.mode==0&&fd){
            s.g29c=1;s.dispatch=1;
            f.f17c=angles[0]-1024;f.f180=angles[1];f.f184=angles[2];
            s.e258=40000;f.f178=scale(29,width,height,false)<<12;
            s.e254=scale(4096,width,height,false)<<12;s.g18c=s.e254;
            reciprocal(s);s.gf0=0;s.gdc=-4096;projection(s,width);
            s.ga4=((height>>1)+(height>>3)+(height>>4))<<12;s.projection88[7]=s.ga4;
        }else if(s.mode==10&&fd){
            s.e254=12032;s.g18c=s.e254;reciprocal(s);
            f.f178=12084;s.e258=180224;projection(s,width);s.ga4=0x95480;s.projection88[7]=s.ga4;
            f.f1b0=f.f1a0=f.f1a4=f.f1a8=f.f190=0;s.dispatch=2;
        }else if(s.mode==6||s.mode==7){
            boolean six=s.mode==6;
            if(fd){
                f.f178=scale(six?0x7119:0x4268,width,height,false);
                s.g18c=scale(six?8320:12160,width,height,false);reciprocal(s);
                s.gf0=0;s.gdc=-4096;s.e258=scale(six?0x2c0b2:0x29632,width,height,true);
                projection(s,width);s.ga4=six?((height>>1)+20)<<12:0x88780;s.projection88[7]=s.ga4;
                f.f1b0=six?-696:-600;f.f1a0=0;f.f1a4=six?512:640;
                f.f1a8=six?-13696:-2048;f.f190=0;s.dispatch=0;
            }
            // 7 copies position even if fd==0; 6 updates both position and angles regardless.
            f.f168=-position[0];f.f16c=-position[1];f.f170=-position[2];
            if(six||fd){
                f.f17c=stepAngle(f.f17c,angles[0]);f.f180=stepAngle(f.f180,angles[1]);f.f184=stepAngle(f.f184,angles[2]);
            }
        }
    }
    private static void reciprocal(State s){s.g100=(int)(((long)(1073741824/s.g18c)*4096)>>18);}
    private static void projection(State s,int width){s.projection88=OriginalView.identity();s.projection88[0]=s.projection88[5]=s.projection88[10]=s.e258;s.g94=(width>>1)<<12;s.projection88[3]=s.g94;}
    /** Actual camera byte: after 1-bit grid, 1-byte terrain, 46 bytes of header. */
    public static int levelCameraByte(byte[] dat){
        if(dat.length<5)throw new IllegalArgumentException("short DAT");
        int q=5+3*((dat[3]&255)|((dat[4]&255)<<8))+47;
        if(q+1>=dat.length)throw new IllegalArgumentException("short header");
        return ((dat[q]&255)>>>1)|((dat[q+1]&1)<<7);
    }
}
