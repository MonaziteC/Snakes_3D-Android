package io.monazite.snakes;

import java.util.HashMap;

/** Swipe and tap recognizer in GameViewport units. */
final class SwipeTouch {
    private final HashMap<Integer, Finger> fingers = new HashMap<>();
    private Tap pending, ready;
    static final class Tap {
        final int owner, zone;
        final long up;
        final float x, y;
        Tap(int owner,int zone,long up,float x,float y) {
            this.owner=owner; this.zone=zone; this.up=up; this.x=x; this.y=y;
        }
        long deadline() { return up+(zone==1?CENTER_DOUBLE_MS:SIDE_DOUBLE_MS); }
        TouchControls.Action turn() { return zone==0?TouchControls.Action.LEFT:TouchControls.Action.RIGHT; }
    }
    private static final float TAP_SLOP = 12, TURN_DISTANCE = 24, SPEED_DISTANCE = 64;
    private static final long TAP_MS = 220, CENTER_DOUBLE_MS = 300;
    static final long SIDE_DOUBLE_MS = 160;

    private static final class Finger {
        final float x, y;
        final long down;
        boolean tap, used;
        int speedTick = -1;
        Finger(float x, float y, long down, boolean tap) {
            this.x=x; this.y=y; this.down=down; this.tap=tap;
        }
    }

    void clear() { fingers.clear(); pending=ready=null; }

    void multitouch() {
        pending=ready=null;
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
        if (ax>TAP_SLOP || ay>TAP_SLOP) { f.tap=false; pending=ready=null; }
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
            pending=ready=null; return null;
        }
        int z=zone(f.x,width);
        if (z!=zone(x,width)) { pending=ready=null; return null; }
        Tap previous=pending;
        if (previous!=null && previous.zone==z && f.down>=previous.up && now<=previous.deadline()
                && Math.abs(f.x-previous.x)<=36 && Math.abs(f.y-previous.y)<=36) {
            pending=null;
            return z==0?TouchControls.Action.HARD_LEFT:z==2?TouchControls.Action.HARD_RIGHT:TouchControls.Action.ACTIVATE;
        }
        // A valid, nonmatching tap proves the previous tap was single.
        // A swipe/cancel never enters this branch.
        ready=previous!=null && previous.zone!=1?previous:null;
        pending=new Tap(id,z,now,x,y);
        return null;
    }

    long sideDeadline() {
        return pending!=null && pending.zone!=1?pending.deadline()+1:-1;
    }

    Tap takeSideTurn(long now) {
        if (ready!=null) {
            Tap tap=ready;
            ready=null;
            return tap;
        }
        if (sideDeadline()<0 || now<sideDeadline()) return null;
        Tap tap=pending;
        pending=null;
        return tap;
    }
}
