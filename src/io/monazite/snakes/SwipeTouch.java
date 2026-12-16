package io.monazite.snakes;

import java.util.HashMap;

/** Swipe and tap recognizer in GameViewport units. */
final class SwipeTouch {
    private final HashMap<Integer, Finger> fingers = new HashMap<>();
    private static final int LEFT=0, ITEM=1, RIGHT=2;
    private static final float DOUBLE_TAP_SLOP=12, LEGACY_TAP_RADIUS_SQ=36*36;
    private static final float TURN_DISTANCE=24, SPEED_DISTANCE=64;
    private static final long TAP_MS = 220, DOUBLE_MS = 300;
    private int pendingZone=-1;
    private long pendingUp;
    private float pendingX,pendingY;

    private static final class Finger {
        final float x, y;
        final long down;
        final boolean swipeTurns;
        boolean hex, centerModifier, leftHalf;
        boolean tap=true, canDoubleTap, used, provisionalTurn;
        int speedTick = -1;
        Finger(float x, float y, long down, boolean canDoubleTap, boolean swipeTurns) {
            this.x=x; this.y=y; this.down=down; this.canDoubleTap=canDoubleTap; this.swipeTurns=swipeTurns;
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
        for (Finger finger : fingers.values()) { finger.tap=false; finger.centerModifier=false; }
    }

    void down(int id, float x, float y, long now, boolean single, boolean swipeTurns) {
        if (!single || !fingers.isEmpty()) multitouch();
        fingers.put(id,new Finger(x,y,now,single && fingers.isEmpty(),swipeTurns));
    }

    TouchControls.Action downGameplay(int id, float x, float y, long now, boolean single,
                                      boolean swipeTurns, int dirs, float width) {
        int z=zone(x,width,swipeTurns);
        Finger center=null;
        if (dirs==6 && !swipeTurns && z!=ITEM && fingers.size()==1) {
            Finger only=fingers.values().iterator().next();
            if (only.centerModifier && !only.used) center=only;
        }
        down(id,x,y,now,single,swipeTurns);
        Finger f=fingers.get(id);
        f.hex=dirs==6;
        f.leftHalf=x<width*.5f;
        f.centerModifier=f.hex && !swipeTurns && z==ITEM && single && fingers.size()==1;
        if (center!=null) {
            center.tap=false; // The held finger must not seed an item double tap.
            f.used=true; f.tap=false;
            return z==LEFT?TouchControls.Action.Z_LEFT:TouchControls.Action.Z_RIGHT;
        }
        return null;
    }

    TouchControls.Action move(int id, float x, float y) { return motion(id,x,y); }

    private TouchControls.Action motion(int id, float x, float y) {
        Finger f=fingers.get(id);
        if (f==null || f.used) return null;
        float dx=x-f.x, dy=y-f.y, ax=Math.abs(dx), ay=Math.abs(dy);
        if (ax>DOUBLE_TAP_SLOP || ay>DOUBLE_TAP_SLOP) {
            f.canDoubleTap=false;
            f.centerModifier=false;
            pendingZone=-1;
        }
        if (dx*dx+dy*dy>LEGACY_TAP_RADIUS_SQ) f.tap=false;
        TouchControls.Action action=null;
        // The existing horizontal and vertical sectors are unchanged.
        // Z occupies only the gap between them, and only downwards on hex.
        if (f.hex && f.swipeTurns && dy>=TURN_DISTANCE && ax>=TURN_DISTANCE
                && ax<ay*1.35f && ay<ax*1.35f) {
            action=f.leftHalf?TouchControls.Action.Z_LEFT:TouchControls.Action.Z_RIGHT;
        } else if (ax>=TURN_DISTANCE && ax>=ay*1.35f) {
            if (f.swipeTurns) action=dx<0?TouchControls.Action.LEFT:TouchControls.Action.RIGHT;
            else f.tap=false; // A horizontal drag must not masquerade as a fallback tap.
        } else if (ay>=SPEED_DISTANCE && ay>=ax*1.35f)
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

    static TouchControls.Action fastTap(float x,float y,float width,float height,int dirs) {
        TouchControls.Action classic=TouchControls.gesture(x,y,width,height,height-108f,dirs,false);
        return classic==TouchControls.Action.LEFT || classic==TouchControls.Action.RIGHT?classic:null;
    }

    private static int zone(float x,float width,boolean swipeTurns) {
        float left=swipeTurns?width/3f:width*.42f;
        float right=swipeTurns?width*2f/3f:width*.58f;
        return x<left?LEFT:x>=right?RIGHT:ITEM;
    }

    void fastTapAttempted(int id,boolean accepted) {
        Finger f=fingers.get(id);
        if (f!=null) {
            f.provisionalTurn=accepted;
            f.tap=false;
            pendingZone=-1;
        }
    }

    boolean provisionalTurn(int id) {
        Finger f=fingers.get(id);
        return f!=null && f.provisionalTurn;
    }

    TouchControls.Action up(int id,float x,float y,float width,float height,long now) {
        TouchControls.Action action=motion(id,x,y);
        Finger f=fingers.remove(id);
        if (action!=null) return action;
        if (f==null) return null;
        if (!f.tap || f.used || f.provisionalTurn || now-f.down>TAP_MS || now<f.down
                || x<0 || y<0 || x>=width || y>=height) {
            pendingZone=-1; return null;
        }
        // Use the DOWN zone; a few pixels of movement are normal on release.
        int z=zone(f.x,width,f.swipeTurns);
        if (!f.swipeTurns && z!=ITEM) {
            pendingZone=-1;
            return z==LEFT?TouchControls.Action.LEFT:TouchControls.Action.RIGHT;
        }
        if (!f.canDoubleTap) { pendingZone=-1; return null; }
        if (pendingZone==z && f.down>=pendingUp && now-pendingUp<=DOUBLE_MS
                && Math.abs(f.x-pendingX)<=36 && Math.abs(f.y-pendingY)<=36) {
            pendingZone=-1;
            return z==LEFT?TouchControls.Action.HARD_LEFT:
                    z==RIGHT?TouchControls.Action.HARD_RIGHT:TouchControls.Action.ACTIVATE;
        }
        pendingZone=z;pendingUp=now;pendingX=f.x;pendingY=f.y;
        return null;
    }
}
