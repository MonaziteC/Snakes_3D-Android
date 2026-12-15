package io.monazite.snakes;

import io.monazite.snakes.OriginalLiveOpeningBody.Point;
import io.monazite.snakes.OriginalLiveOpeningBody.Station;
import io.monazite.snakes.SignedApronSplineQ12.Slot;
import io.monazite.snakes.SignedApronSplineQ12.Vec;

/** Same-face authored visual turn. The simulation never reads these slots. */
final class SignedTurnRenderRing {
    private final Slot[] slots = new Slot[64];
    private SignedApronSplineQ12 spline;
    private Vec headEuler, headTurn;
    private long occupied;

    private static Vec vec(Point p) { return new Vec(p.x,p.y,p.z); }
    private static void seed(Slot[] slots,int i,Station s,int pitch,int yaw,Game game,Point origin) {
        Point p=s.point;
        // Lift both earlier slots into the current turn's chart before any
        // averaging. A seam's wrapped endpoints are neighboring points,
        // not points on opposite sides of a whole map.
        if (game.rawMode==2)
            p=new Point(origin.x+shortChart(p.x-origin.x,game.n<<12),p.y,
                    origin.z+shortChart(p.z-origin.z,OriginalLiveOpeningBody.chartZPeriod(game)));
        slots[i]=new Slot(vec(p),new Vec(pitch,yaw,0),vec(s.quarterDelta),
                SignedApronSplineQ12.ZERO);
    }

    static boolean ownsChart(Game g) {
        return g.rawMode==7 && g.dirs==6 && g.edgeMode()
                || g.rawMode==2 && !g.edgeMode() && (g.dirs==4 || g.dirs==6 && (g.n&1)==0);
    }

    private static int shortChart(int delta,int period) {
        if(delta>period/2)return delta-period;
        if(delta<-period/2)return delta+period;
        return delta;
    }

    static int yaw(Game g,int raw) {
        if(g.dirs==6)return SignedApronRenderRing.yaw(raw);
        switch(raw) {
            case 1:return 0;
            case 2:return 2048;
            case 4:return 1024;
            case 8:return -1024;
            default:throw new IllegalArgumentException("non-square turn heading");
        }
    }
    private void clear(int cursor) {
        slots[cursor]=null;
        occupied&=~(1L<<cursor);
    }
    private void changed(int cursor) {
        occupied |= 1L<<cursor | 1L<<((cursor-1)&63) | 1L<<((cursor-2)&63);
    }
    boolean empty() { return occupied==0; }

    static boolean retain(Game g,int from,int to,Point d) {
        // The last corrected on-map slots remain behind the first ordinary
        // outward leg. Hand over before any vertical/face-changing apron leg.
        return from!=to && g.onMap(from)&&g.face(from)==g.face(to)
                &&!g.gap(from)&&!g.wall(from)&&(!g.onMap(to)||(!g.gap(to)&&!g.wall(to)))
                &&d.y==0&&Math.abs(d.x)+Math.abs(d.z)>0
                &&Math.abs(d.x)<=1024&&Math.abs(d.z)<=(g.dirs==4?1024:887);
    }

    static boolean interior(Game g,int from,int to,Point d) {
        return g.onMap(to)&&retain(g,from,to,d);
    }

    // Test the committed leg, never a key event still waiting to be consumed.
    static boolean ready(Game g, int from, int to, Point d, int raw, Station[] trail, int cursor) {
        if(!interior(g,from,to,d))return false;
        Station last=trail[(cursor-1)&63];
        if(last==null||!interior(g,last.cell,from,last.quarterDelta)
                ||last.fromFace!=last.toFace||last.toFace!=g.face(from)||last.headingRaw==raw)
            return false;
        int yawDelta=Math.abs(OriginalView.angleDelta(yaw(g,last.headingRaw),yaw(g,raw)));
        if(g.dirs==4?yawDelta!=1024:yawDelta!=682&&yawDelta!=683)return false;
        for(int k=1;k<=4;k++) {
            Station s=trail[(cursor-k)&63];
            if(s==null||s.fromFace!=last.fromFace||s.toFace!=last.toFace||s.headingRaw!=last.headingRaw
                    ||s.quarterDelta.x!=last.quarterDelta.x||s.quarterDelta.y!=0
                    ||s.quarterDelta.z!=last.quarterDelta.z||s.point.y!=last.point.y)return false;
            int dx=s.point.x+(k-1)*last.quarterDelta.x-last.point.x;
            int dz=s.point.z+(k-1)*last.quarterDelta.z-last.point.z;
            if(g.rawMode==2) {
                dx=shortChart(dx,g.n<<12);
                dz=shortChart(dz,OriginalLiveOpeningBody.chartZPeriod(g));
            }
            if(dx!=0||dz!=0)return false;
        }
        return true;
    }

    void reserve(Game g,int from,int to,Point p,Point d,int raw,Station[] trail,int cursor,boolean cleanSeed) {
        clear(cursor);
        if(spline!=null) {
            spline.finish(slots,cursor);
            occupied|=1L<<((cursor-3)&63);
            spline=null;
            // Adjacent turns need their own original seed proof. Preserve the
            // completed leg's drawn history, but do not invent a second spline.
            return;
        }
        if(!cleanSeed||!ready(g,from,to,d,raw,trail,cursor))return;
        int prior=yaw(g,trail[(cursor-1)&63].headingRaw);
        int pitch=RuntimeCamera.restingPitch(g.face(from));
        headEuler=new Vec(pitch,prior,0);
        // 4201c: signed finest angular residual floors per quarter.
        headTurn=new Vec(0,OriginalView.angleDelta(prior,yaw(g,raw))>>2,0);
        seed(slots,(cursor-2)&63,trail[(cursor-2)&63],pitch,prior,g,p);
        seed(slots,(cursor-1)&63,trail[(cursor-1)&63],pitch,prior,g,p);
        Vec move=vec(d);
        spline=new SignedApronSplineQ12(slots[(cursor-2)&63],slots[(cursor-1)&63],
                headEuler,move,headTurn,g.n<<12,OriginalLiveOpeningBody.chartZPeriod(g));
        slots[cursor]=new Slot(vec(p),headEuler,move,headTurn);
        changed(cursor);
    }
    void quarter(int cursor,int phase) {
        clear(cursor);
        if(spline==null)return;
        spline.quarter(slots,cursor,phase);
        changed(cursor);
        occupied|=1L<<((cursor-3)&63);
    }
    void micro(int cursor,int phase,int residual) {
        if(spline!=null)spline.micro(slots,cursor,phase,residual);
    }
    boolean presentNext(Slot[] out,int cursor,int from,int speed) {
        if(spline==null||speed<=0||from+4*speed>=16384)return false;
        System.arraycopy(slots,0,out,0,64);
        int p=from,phase=p>>12;
        for(int j=0;j<4;j++) {
            p+=speed;
            while(p>=(phase+1)*4096) {
                cursor=(cursor+1)&63;
                spline.quarter(out,cursor,++phase);
            }
            spline.micro(out,cursor,phase,p&4095);
        }
        return true;
    }
    Point headAngles(int progress) {
        if(spline==null)return null;
        Vec e=headEuler.add(headTurn.scale(progress));
        return new Point(e.x,e.y,e.z);
    }
    Slot slot(int cursor,int back) { return slots[(cursor-back)&63]; }
}
