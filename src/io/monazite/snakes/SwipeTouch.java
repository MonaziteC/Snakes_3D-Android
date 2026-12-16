package io.monazite.snakes;

import java.util.HashMap;

/** Swipe and tap recognizer in GameViewport units. */
final class SwipeTouch {
    private final HashMap<Integer, Finger> fingers = new HashMap<>();
    // Five non-overlapping tap zones. All zones still accept swipes.
    private static final int HARD_LEFT=0, LEFT=1, ITEM=2, RIGHT=3, HARD_RIGHT=4;
    private static final float TAP_SLOP = 12, TURN_DISTANCE = 24, SPEED_DISTANCE = 64;
    private static final long TAP_MS = 220, DOUBLE_MS = 300;
    private int pendingZone=-1;
    private long pendingUp;
    private float pendingX,pendingY;

    private static final class Finger {
        final float x, y;
        final long down;
        boolean tap=true, canDoubleTap, used;
        int speedTick = -1;
        Finger(float x, float y, long down, boolean canDoubleTap) {
            this.x=x; this.y=y; this.down=down; this.canDoubleTap=canDoubleTap;
        }
    }

    void clear() { fingers.clear(); pendingZone=-1; }

    void multitouch() {
        pendingZone=-1;
        // Two thumbs can overlap during ordinary steering. Only the paired
        // gestures are single-pointer, so the overlap cannot become a double.
        for (Finger finger : fingers.values()) finger.canDoubleTap=false;
    }

    void cancelTapsForButton() {
        multitouch();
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
        if (ax>TAP_SLOP || ay>TAP_SLOP) { f.tap=false; pendingZone=-1; }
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

    static int zone(float x,float width) {
        if (x<width*.14f) return HARD_LEFT;
        if (x<width*.40f) return LEFT;
        if (x<width*.60f) return ITEM;
        if (x<width*.86f) return RIGHT;
        return HARD_RIGHT;
    }

    TouchControls.Action up(int id,float x,float y,float width,float height,long now) {
        TouchControls.Action action=motion(id,x,y,true);
        Finger f=fingers.remove(id);
        if (action!=null) return action;
        if (f==null) return null;
        if (!f.tap || f.used || now-f.down>TAP_MS || now<f.down
                || x<0 || y<0 || x>=width || y>=height) {
            pendingZone=-1; return null;
        }
        // Use the DOWN zone; a few pixels of movement are normal on release.
        int z=zone(f.x,width);
        if (z==LEFT || z==RIGHT) {
            pendingZone=-1;
            return z==LEFT?TouchControls.Action.LEFT:TouchControls.Action.RIGHT;
        }
        if (!f.canDoubleTap) { pendingZone=-1; return null; }
        if (pendingZone==z && f.down>=pendingUp && now-pendingUp<=DOUBLE_MS
                && Math.abs(f.x-pendingX)<=36 && Math.abs(f.y-pendingY)<=36) {
            pendingZone=-1;
            return z==HARD_LEFT?TouchControls.Action.HARD_LEFT:
                    z==HARD_RIGHT?TouchControls.Action.HARD_RIGHT:TouchControls.Action.ACTIVATE;
        }
        pendingZone=z;pendingUp=now;pendingX=f.x;pendingY=f.y;
        return null;
    }
}
