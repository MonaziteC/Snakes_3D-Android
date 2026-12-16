package io.monazite.snakes;

import java.util.HashMap;

/** Optional swipe/double-tap recognizer in GameViewport units. */
final class SwipeTouch {
    private final HashMap<Integer, Finger> fingers = new HashMap<>();
    private int tapZone = -1;
    private long tapUp;
    private float tapX, tapY;
    private static final float TAP_SLOP = 12, TURN_DISTANCE = 24, SPEED_DISTANCE = 64;
    private static final long TAP_MS = 220, DOUBLE_MS = 300;

    private static final class Finger {
        final float x, y;
        final long down;
        boolean tap, used;
        int speedTick = -1;
        Finger(float x, float y, long down, boolean tap) {
            this.x=x; this.y=y; this.down=down; this.tap=tap;
        }
    }

    void clear() { fingers.clear(); tapZone=-1; }

    void multitouch() {
        tapZone=-1;
        for (Finger finger : fingers.values()) finger.tap=false;
    }

    void down(int id, float x, float y, long now, boolean single) {
        if (!single || !fingers.isEmpty()) multitouch();
        fingers.put(id,new Finger(x,y,now,single && fingers.isEmpty()));
    }

    TouchControls.Action move(int id, float x, float y) { return motion(id,x,y,true); }

    private TouchControls.Action motion(int id, float x, float y, boolean speed) {
        Finger f=fingers.get(id);
        if (f==null || f.used) return null;
        float dx=x-f.x, dy=y-f.y, ax=Math.abs(dx), ay=Math.abs(dy);
        if (ax>TAP_SLOP || ay>TAP_SLOP) { f.tap=false; tapZone=-1; }
        TouchControls.Action action=null;
        if (ax>=TURN_DISTANCE && ax>=ay*1.35f)
            action=dx<0?TouchControls.Action.LEFT:TouchControls.Action.RIGHT;
        else if (speed && ay>=SPEED_DISTANCE && ay>=ax*1.35f)
            action=dy<0?TouchControls.Action.BOOST:TouchControls.Action.SLOW;
        if (action!=null) f.used=true;
        return action;
    }

    void speedStarted(int id,int tick) {
        Finger f=fingers.get(id);
        if (f!=null) f.speedTick=tick;
    }

    int speedTick(int id) {
        Finger f=fingers.get(id);
        return f==null?-1:f.speedTick;
    }

    private static int zone(float x,float width) {
        return x<width/3?0:x>=2*width/3?2:1;
    }

    TouchControls.Action up(int id,float x,float y,float width,float height,long now) {
        TouchControls.Action action=motion(id,x,y,true);
        Finger f=fingers.remove(id);
        if (action!=null) return action;
        if (f==null) return null;
        if (!f.tap || f.used || now-f.down>TAP_MS || now<f.down
                || x<0 || y<0 || x>=width || y>=height) {
            tapZone=-1; return null;
        }
        int z=zone(f.x,width);
        if (z!=zone(x,width)) { tapZone=-1; return null; }
        if (tapZone==z && f.down>=tapUp && now-tapUp<=DOUBLE_MS
                && Math.abs(f.x-tapX)<=36 && Math.abs(f.y-tapY)<=36) {
            tapZone=-1;
            return z==0?TouchControls.Action.HARD_LEFT:z==2?TouchControls.Action.HARD_RIGHT:TouchControls.Action.ACTIVATE;
        }
        tapZone=z; tapUp=now; tapX=x; tapY=y;
        return null;
    }
}
