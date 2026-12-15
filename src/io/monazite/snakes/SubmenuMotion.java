package io.monazite.snakes;

/** S60 CMenu slide for the audited non-root menu boundaries. Never advances game time. */
final class SubmenuMotion {
    private static final long T = OriginalWorldClock.PERIOD_NS;
    private static final long DURATION = 5*T;
    private long clock,frame,entered=-DURATION,leaving,inAtExit;
    private int owner;
    private Runnable next;

    void pause(){frame=0;}
    private void reset(){owner=0;next=null;entered=clock-DURATION;pause();}
    void tick(boolean running,long now,int page){
        if(page!=owner)reset();
        if(!running || owner==0){pause();return;}
        if(frame!=0)clock+=Math.min(100_000_000L,Math.max(0L,now-frame));
        frame=now;
    }
    void enter(int page,long now){
        owner=page; next=null;
        entered=clock-T; // old callback 5 is also the new page's first expansion callback
        frame=page==0?0:now;
    }
    void leave(int page,Runnable route){
        if(outgoing(page))return;
        if(owner!=page){owner=page;entered=clock-DURATION;}
        inAtExit=clock-entered;
        leaving=clock;
        next=route;
    }
    Runnable ready(int page,boolean running){
        if(!running||!outgoing(page)||clock-leaving<DURATION)return null;
        Runnable route=next;
        reset();
        return route;
    }
    boolean outgoing(int page){return owner==page&&next!=null;}
    boolean moving(int page){return owner==page&&page!=0&&(next!=null||clock-entered<DURATION);}
    static float progress(long age){return Math.max(0,Math.min(1,age/(4f*T)));}
    static float outTop(float rest,float h,float begin,long age){return begin+(h*(104f/320f)-rest)*progress(age);}
    static float inTop(float rest,float h,long age){return h*.5f+(rest-h*.5f)*progress(age);}
    float stretch(){
        if(next==null)return Math.max(.2f,progress(clock-entered));
        long age=clock-leaving;
        // At the instant of an interrupted entry, keep its height until the
        // next draw tick. The native exit then applies its countdown height.
        if(age<T)return Math.max(.2f,progress(inAtExit));
        return Math.max(.2f,1-progress(age));
    }
    float center(float rest,float radius,float h){
        float top=rest-radius;
        float height=radius*2*stretch();
        top=next==null?inTop(top,h,clock-entered):outTop(top,h,inTop(top,h,inAtExit),clock-leaving);
        return Math.max(0f,Math.min(h-height,top))+height*.5f;
    }
}
