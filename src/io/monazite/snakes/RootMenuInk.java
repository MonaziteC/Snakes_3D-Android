package io.monazite.snakes;

/** S60 root-menu CMenuEntry RGB444 palette and focus paint clocks. */
final class RootMenuInk {
    private static final int ONE=4096, HALF=2048;
    private final int[] flash,wave;
    private final boolean[] rising;
    private int focus=-1, arrowDirection, arrowTicks;
    private long clock,remainder;

    RootMenuInk(){this(6);}
    RootMenuInk(int items){
        flash=new int[items];wave=new int[items];rising=new boolean[items];
    }

    void reset() {
        focus=-1;
        arrowDirection=arrowTicks=0;
        remainder=0L;
        for(int i=0;i<flash.length;i++){flash[i]=0;wave[i]=0;rising[i]=false;}
    }

    void advance(int n,double elapsed) {
        long now=(long)(elapsed*1e9+.5);
        if(focus>=0) {
            remainder+=Math.max(0L,now-clock);
            while(remainder>=OriginalWorldClock.PERIOD_NS) {
                remainder-=OriginalWorldClock.PERIOD_NS;
                step();
            }
        }
        clock=now;
        if(focus==n)return;
        focus=n;
        flash[n]=ONE;wave[n]=HALF;
    }

    private void step() {
        if(arrowTicks>0)arrowTicks--;
        for(int i=0;i<flash.length;i++) {
            flash[i]=Math.max(0,flash[i]-512);
            if(rising[i]) {
                if(wave[i]>=ONE) {wave[i]=ONE;rising[i]=false;}
                else wave[i]+=256;
            } else {
                if(wave[i]<=HALF) {wave[i]=HALF;rising[i]=true;}
                else wave[i]-=256;
            }
        }
    }

    private static int mixWhite(int rgb,int q) {
        int out=0;
        for(int k=0;k<=8;k+=4) {
            int a=(rgb>>>k)&15;
            out|=(a+(((15-a)*q)>>12))<<k;
        }
        return out;
    }

    private static int argb(int v) {
        return 0xff000000 | (((v>>>8)&15)*17<<16) | (((v>>>4)&15)*17<<8) | ((v&15)*17);
    }

    // SIS CLeftRightButton 574c4/5754c, 57128: flash only the arrow used.
    void flashArrow(int direction){arrowDirection=direction;arrowTicks=8;}
    int arrow(int direction){return argb((7+(direction==arrowDirection?arrowTicks:0))<<4);}

    int body(int i){return argb(mixWhite(0x106,flash[i]));}
    int label(int i){return argb(mixWhite(i==focus?0xaaf:0x669,flash[i]));}
    int rail(int i){
        int level=15*Math.min(ONE,flash[i]+wave[i])>>12;
        // Native RGB444 LUT: Q12 factor truncated before applying it per nibble.
        int f=(level*ONE)/15;
        return argb(((10*f>>12)<<8)|((10*f>>12)<<4)|(15*f>>12));
    }
}
