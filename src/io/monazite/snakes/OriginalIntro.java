package io.monazite.snakes;
/** Recovered normal intro state path, states 5/14, at ARM payload 0x29474.
 * Research component only. Not a replacement for the unresolved base camera.
 * One advance corresponds to one internal update, not one rendered frame.
 * Skip loop, end-of-campaign branch and framebuffer composition are not included.
 */
public final class OriginalIntro {
    private int phase=1, counter=0, offset=1536, total=0;
    private int framebufferWrite=-1;
    private int lastCameraOffset=0;
    /** At 294d4/298fc camera is called before the final offset reset at 29538. */
    public int lastCameraOffset(){return lastCameraOffset;}
    public int phase(){return phase;}
    public int counter(){return counter;}
    public int offset(){return offset;}
    public int totalUpdates(){return total;}
    public boolean active(){return phase!=0;}
    public boolean levelFlag(){return active();}
    /** -1 means no write this update, not a framebuffer mode. */
    public int framebufferModeWrite(){return framebufferWrite;}
    public boolean clearEngineC09c(){return total==80;}
    public void advanceOneUpdate(){
        framebufferWrite=-1;
        if(!active())return;
        total++;
        offset=(offset+(phase==1?20:17))&4095;
        lastCameraOffset=offset;
        counter++;
        if(phase==1 && counter>=100){phase=2;counter=0;framebufferWrite=2;}
        else if(phase==2 && counter==33){phase=0;counter=0;offset=0;framebufferWrite=1;}
    }
    // 0x3a98: preserve binary search, truncating integer interpolation and 8-bit neighbor wrap.
    static int quarter(int angle,int[] table){
        int row=128,step=128;
        while(step!=0){
            int v=row*4;
            if(v==angle)return table[row];
            row+=v<angle?step:-step;
            step>>=1;
        }
        int sign=row*4<angle?1:-1;
        int next=(row+sign)&255;
        return table[row]+(table[next]-table[row])*(angle-row*4)*sign/(4*(next-row));
    }
    static int trig(int angle,boolean cosine){
        int a=angle&4095,q=a>>10;
        int x=q==0?a:q==1?2048-a:q==2?a-2048:4096-a;
        int sign=cosine?(q==1||q==2?-1:1):(q>=2?-1:1);
        return sign*quarter(x,cosine?IntroTrigTable.COS:IntroTrigTable.SIN);
    }
    /** Row-major Q12 Y-axis matrix at 0x4824. Not the complete view matrix. */
    public int[] rotationYQ12(int baseY){
        int a=(baseY+offset)&4095,s=trig(a,false),c=trig(a,true);
        return new int[]{c,0,s,0,0,4096,0,0,-s,0,c,0,0,0,0,4096};
    }
}
