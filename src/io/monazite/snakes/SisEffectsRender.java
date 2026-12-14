package io.monazite.snakes;

import android.graphics.Canvas;
import android.graphics.Color;

final class SisEffectsRender {
    // 0x2ad70 (flight), 0x2b944 (xN). Do not update time from the display refresh.
    static void overlay(Game g,Canvas c,OriginalHudVectors digits,float w,float h,float barBottom){
        SisEffects e=g.sisFX;
        if(e==null||g.over||g.multi<1)return;
        int now=g.ticks;
        float u=Math.min(w/240f,h/320f);
        float left=5*u,top=barBottom+8;
        if(now>=e.lastCell && now-e.lastCell<32 && e.subtotal>0){
            int n=count(e.subtotal);
            float end=left+Math.max(0,3-n)*5*u;
            number(c,digits,e.subtotal,end,top,10*u,15);
            for(int i=0;i<16;i++){
                int age=now-e.born[i],v=e.amounts[i];
                if(v<=0||age<0||age>=8)continue;
                float k=(8-age)/8f;
                float x=end+(w*.5f-60*u-end)*k,y=top+(h*.5f-20*u-top)*k;
                number(c,digits,v,x,y,10*u*(1+1.5f*k),Math.min(15,8+age));
            }
        }
        int age=now-e.pulse;
        if(age>=0&&age<16&&g.multi==e.multiple){
            float q=1+age*(age-1)*.25f;
            int shade=Math.min(15,7+(int)Math.ceil(q))*17;
            int color=Color.rgb(shade,shade,shade);
            float source=10+15*count(e.multiple);
            int save=c.save();
            c.translate(w*.5f,h*.5f);
            c.scale(q*u*10/14,q*u*10/14);
            digits.multiplier(c,e.multiple,-source*.5f,-7,source,color);
            c.restoreToCount(save);
        }
    }
    private static int count(int n){int k=1;while(n>=10){k++;n/=10;}return k;}
    private static void number(Canvas c,OriginalHudVectors d,int v,float x,float y,float width,int light){
        for(int j=count(v)-1;j>=0;j--){
            d.digit(c,v%10,x+width*j,y,width,width,0xffffffff,light);v/=10;
        }
    }
}
