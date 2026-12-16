package io.monazite.snakes;

import io.monazite.snakes.OriginalLiveOpeningBody.Point;
import io.monazite.snakes.OriginalLiveOpeningBody.Station;

/** A frozen copy of the severed snake's chart stations, not live body geometry. */
final class DetachedSnakeTail {
    final int tick;
    final int[] x,y,z,pitch,yaw;
    final boolean nativeRing;

    private DetachedSnakeTail(int tick,int count,boolean nativeRing) {
        this.tick=tick;
        this.nativeRing=nativeRing;
        x=new int[count]; y=new int[count]; z=new int[count];
        pitch=new int[count]; yaw=new int[count];
    }

    int count() { return x.length; }
    int scaleQ12(int currentTick) {
        int age=currentTick-tick;
        return age<0 || age>=8?0:4096-age*512;
    }

    static DetachedSnakeTail capture(Game g,OriginalLiveOpeningBody body,int cut) {
        // The live tail stops just short of 'cut'; the detached copy also
        // includes the ring's last saved boundary at oldUnits.
        if(body!=null) {
            int end=Math.min(body.retained(),g.units);
            if(end<cut)return null;
            DetachedSnakeTail out=new DetachedSnakeTail(g.ticks,end-cut+1,true);
            OriginalMode3RenderRing ring=body.auditedSquareRing();
            Station oldest=null;
            for(int i=0;i<out.count();i++){
                int age=cut+i;
                Station s=age<body.retained()?body.station(age):body.savedStation(age);
                if(s==null)s=oldest;
                if(s==null)return null;
                oldest=s;
                Point p=s.point;
                int pitch=RuntimeCamera.restingPitch(s.fromFace)-(s.fromFace==s.toFace?0:s.slice*512);
                int yaw=stationYaw(g,body,s);
                if(ring!=null && age<body.retained() && ring.record(age)!=null) {
                    p=ring.center(age,0);
                    Point angles=ring.visualAngles(age,0);
                    pitch=angles.x; yaw=angles.y;
                }
                out.set(i,p.x,p.y,p.z,pitch,yaw);
            }
            return out;
        }
        int cursor=Math.max(0,Math.min(3,(int)(g.frac*4f)));
        // Old movers have whole-cell legs only; preserve those legs and their
        // quarter-grid correspondence, never derive positions from rendering.
        int last=g.length-1;
        if(last<1)return null;
        int older=g.presentationBodyCell(last+1);
        boolean haveOlder=g.presentationBodyCell(last)==g.body[last] && older>=0;
        int end=Math.min(g.units,cursor+4*(last-(haveOlder?0:1)));
        if(end<cut)return null;
        DetachedSnakeTail out=new DetachedSnakeTail(g.ticks,end-cut+1,false);
        for(int i=0;i<out.count();i++){
            int q=cursor-cut-i,leg=-Math.floorDiv(q,4),phase=Math.floorMod(q,4);
            int from=leg==last?older:g.body[leg+1], to=g.body[leg];
            float dx=g.dx(to,from),dz=g.dz(to,from);
            int f=g.face(from),t=g.face(to);
            float dxAim=dx,dzAim=dz;
            if(dx==0f && dz==0f) {
                if(leg>0){dxAim=g.dx(g.body[leg-1],to);dzAim=g.dz(g.body[leg-1],to);}
                if(dxAim==0f && dzAim==0f){dxAim=(float)Math.cos(g.angle);dzAim=(float)Math.sin(g.angle);}
            }
            int sign=f==0?-1:1;
            out.set(i,Math.round((g.x(from)+dx*phase*.25f)*4096f),
                    (f==0?-4096:4096)+(t-f)*2048*phase,
                    Math.round((g.z(from)+dz*phase*.25f)*4096f),
                    RuntimeCamera.restingPitch(f)-(f==t?0:phase*512),
                    (int)Math.round(-Math.atan2(dxAim*sign,dzAim*sign)*2048/Math.PI));
        }
        return out;
    }

    private static boolean hasYaw(Game g,int raw) {
        return g.dirs==6 ? raw>=129 && raw<=134 : raw==1 || raw==2 || raw==4 || raw==8;
    }

    private static int stationYaw(Game g,OriginalLiveOpeningBody body,Station s) {
        // An uninitialized/stale history heading must never let a visual
        // effect interrupt the hunter's already-admitted gameplay collision.
        if(hasYaw(g,s.headingRaw)) return SignedTurnRenderRing.yaw(g,s.headingRaw);
        Point d=s.quarterDelta;
        if(d.x!=0 || d.z!=0) {
            int sign=s.fromFace==0?-1:1;
            return (int)Math.round(-Math.atan2(d.x*sign,d.z*sign)*2048/Math.PI);
        }
        int raw=body.headingRaw();
        return hasYaw(g,raw)?SignedTurnRenderRing.yaw(g,raw):0;
    }

    private void set(int i,int px,int py,int pz,int tilt,int angle) {
        x[i]=px;y[i]=py;z[i]=pz;pitch[i]=tilt;yaw[i]=angle;
    }
}
