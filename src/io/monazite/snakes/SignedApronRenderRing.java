package io.monazite.snakes;

import io.monazite.snakes.OriginalLiveOpeningBody.Point;
import io.monazite.snakes.OriginalLiveOpeningBody.Station;
import io.monazite.snakes.SignedApronSplineQ12.Slot;
import io.monazite.snakes.SignedApronSplineQ12.Vec;

/** A presentation overlay; never supplies position or input to the world. */
final class SignedApronRenderRing {
    private static final Vec FLIP_TURN = new Vec(-256, 0, 0);
    private final Slot[] slots = new Slot[64];
    private final int px, pz;
    private SignedApronSplineQ12 spline;
    private Vec headEuler, inbound;
    private int heading, leg; // 1 = exterior face crossing; 2 = outbound leg.
    private long occupied;

    SignedApronRenderRing(int n) {
        px = n << 12;
        pz = n * 3547;
    }

    static int yaw(int raw) {
        switch (raw) {
            case 130: return -1024;
            case 132: return -341;
            case 131: return 341;
            case 129: return 1024;
            case 133: return 1707;
            case 134: return -1707;
            default: throw new IllegalArgumentException("nonhex apron heading");
        }
    }

    private static Vec vec(Point p) { return new Vec(p.x,p.y,p.z); }
    private static Point point(Vec p) { return new Point(p.x,p.y,p.z); }

    boolean active() { return spline!=null; }
    boolean empty() { return occupied == 0; }
    private void clear(int cursor) {
        slots[cursor]=null;
        occupied &= ~(1L << cursor);
    }
    private void changed(int cursor) {
        occupied |= 1L << cursor | 1L << ((cursor-1)&63) | 1L << ((cursor-2)&63);
    }

    static boolean incoming(Game g, int from, int to, Point d, int raw, Station[] trail, int cursor) {
        if (d.x!=0 || d.z!=0 || Math.abs(d.y)!=2048) return false;
        if (!SignedApronSplineQ12.allowsEntry(g.edgeMode(),g.onMap(from),g.onMap(to),
                g.gridX(from),g.gridZ(from),g.gridX(to),g.gridZ(to),g.face(from),g.face(to),vec(d)))
            return false;
        // Two seeds must come from a proven straight slot chain, not a
        // periodic wrap, a retained turn, or a previous overlapping spline.
        Station last=trail[(cursor-1)&63];
        if (last==null || last.quarterDelta.y!=0 ||
                Math.abs(last.quarterDelta.x)+Math.abs(last.quarterDelta.z)==0) return false;
        for(int k=1;k<=4;k++) {
            Station q=trail[(cursor-k)&63];
            if(q==null || q.fromFace!=g.face(from) || q.toFace!=q.fromFace || q.headingRaw!=raw ||
                    q.quarterDelta.x!=last.quarterDelta.x || q.quarterDelta.y!=0 ||
                    q.quarterDelta.z!=last.quarterDelta.z ||
                    q.point.x+(k-1)*q.quarterDelta.x!=last.point.x ||
                    q.point.y!=last.point.y || q.point.z+(k-1)*q.quarterDelta.z!=last.point.z) return false;
        }
        return true;
    }

    private static Slot seed(Station s,Vec angle) {
        return new Slot(vec(s.point),angle,vec(s.quarterDelta),SignedApronSplineQ12.ZERO);
    }

    void reserve(Game g, int from, int to, Point p, Point d, int raw, Station[] trail, int cursor) {
        clear(cursor);
        if (leg==0 && empty() && incoming(g,from,to,d,raw,trail,cursor)) {
            heading=raw; leg=1;
            inbound=vec(trail[(cursor-1)&63].quarterDelta);
            headEuler=new Vec(2048*(1-g.face(from)),yaw(raw),0);
            slots[(cursor-2)&63]=seed(trail[(cursor-2)&63], headEuler);
            slots[(cursor-1)&63]=seed(trail[(cursor-1)&63], headEuler);
        } else if (leg!=0) {
            // Native also settles the retiring third predecessor, which
            // keeps rendering after it drops out of the microstep writer.
            spline.finish(slots,cursor);
            occupied |= 1L << ((cursor-3)&63);
            if (leg==1 && !g.onMap(from) && g.face(from)==g.face(to)
                    && (!g.onMap(to) || !g.gap(to)) && d.y==0 && heading==raw
                    && Math.abs(d.x+inbound.x)<=1 && Math.abs(d.z+inbound.z)<=1) {
                leg=2;
                headEuler=new Vec((2048*(1-g.face(to))+1024)&4095,yaw(raw),0);
            } else {
                leg=0; spline=null;
                return;
            }
        } else return;
        Vec move=vec(d);
        spline=new SignedApronSplineQ12(slots[(cursor-2)&63],slots[(cursor-1)&63],
                headEuler,move,FLIP_TURN,px,pz);
        slots[cursor]=new Slot(vec(p),headEuler,move,FLIP_TURN);
        changed(cursor);
    }

    void quarter(int cursor,int phase) {
        clear(cursor);
        if (spline==null) return;
        spline.quarter(slots,cursor,phase);
        changed(cursor);
        occupied |= 1L << ((cursor-3)&63);
    }

    void micro(int cursor,int phase,int residual) {
        if (spline!=null) spline.micro(slots,cursor,phase,residual);
    }

    Point headAngles(int progress) {
        return spline==null?null:point(headEuler.add(FLIP_TURN.scale(progress)));
    }

    Slot slot(int cursor,int back) { return slots[(cursor-back)&63]; }

    static Point center(Slot s,int residual) { return point(s.xyz.add(s.step.scale(residual))); }
    static Point angles(Slot s,int residual) { return point(s.euler.add(s.turn.scale(residual))); }
}
