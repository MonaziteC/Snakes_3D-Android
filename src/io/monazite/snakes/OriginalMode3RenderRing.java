package io.monazite.snakes;

import io.monazite.snakes.OriginalLiveOpeningBody.Point;
import io.monazite.snakes.OriginalLiveOpeningBody.Station;

/** Presentation-only mode 3 ring, from 4201c, 42870 and 43c60.
 * Work in integer Q12. Nothing here feeds movement or collision. */
final class OriginalMode3RenderRing {
    private static final Point ZERO=new Point(0,0,0);
    static final class Record {
        final Point pos,delta,angle,angleDelta;
        Record(Point p,Point d,Point a,Point ad){pos=p;delta=d;angle=a;angleDelta=ad;}
        Record pos(Point p){return new Record(p,delta,angle,angleDelta);}
        Record delta(Point d){return new Record(pos,d,angle,angleDelta);}
        Record angle(Point a){return new Record(pos,delta,a,angleDelta);}
        Record angleDelta(Point d){return new Record(pos,delta,angle,d);}
    }
    private final Record[] history=new Record[64], smoothed=new Record[7], source=new Record[7];
    private int cursor=4,phase,heading;
    private boolean easing;
    private Point step,angle,angleStep=ZERO;

    OriginalMode3RenderRing(Station[] seed,int raw){
        heading=raw;step=seed[4].quarterDelta;
        for(int i=0;i<=4;i++){
            Station s=seed[i];angle=angles(s.toFace,0,raw);
            history[i]=new Record(s.point,s.quarterDelta,angle,ZERO);
        }
    }
    OriginalMode3RenderRing() {}

    // Records and Points are immutable. The renderer gets private slot
    // arrays, so neither a prospective quarter nor an interpolated residual
    // can become a committed ring entry or alter the held-input route.
    void copyFrom(OriginalMode3RenderRing r) {
        System.arraycopy(r.history,0,this.history,0,this.history.length);
        System.arraycopy(r.smoothed,0,this.smoothed,0,this.smoothed.length);
        System.arraycopy(r.source,0,this.source,0,this.source.length);
        this.cursor=r.cursor; this.phase=r.phase; this.heading=r.heading;
        this.easing=r.easing; this.step=r.step; this.angle=r.angle;
        this.angleStep=r.angleStep;
    }

    private static Point sub(Point a,Point b){return new Point(a.x-b.x,a.y-b.y,a.z-b.z);}
    private static Point shr(Point a,int n){return new Point(a.x>>n,a.y>>n,a.z>>n);}
    private static int arc(int d) {
        // The ring keeps an unwrapped heading, but a new reservation
        // targets a canonical heading. Repeated turns can span several
        // revolutions. Preserve the sign of an exact half turn.
        d %= 4096;
        return d > 2048 ? d - 4096 : d < -2048 ? d + 4096 : d;
    }
    private static Point angular(Point to,Point from){
        return new Point(arc(to.x-from.x),arc(to.y-from.y),arc(to.z-from.z));
    }
    private static Point angles(int toFace,int dy,int raw){
        int pitch=dy>0?1024:dy<0?3072:toFace==0?2048:0;
        switch(raw){
            case 1:return new Point(pitch,0,0);
            case 2:return new Point(pitch,2048,0);
            case 4:return new Point(pitch,1024,0);
            case 8:return new Point(pitch,-1024,0);
            default:throw new IllegalArgumentException("not a square heading");
        }
    }
    Record record(int back){return history[(cursor-back)&63];}
    private void put(int back,Record r){history[(cursor-back)&63]=r;}
    Point center(int back,int residual){
        Record r=record(back);return r.pos.add(r.delta.scale(residual));
    }
    Point rawHeadAngles(int residual){return angle.add(angleStep.scale(residual));}
    Point visualAngles(int back,int residual){
        Record r=record(back);return r.angle.add(r.angleDelta.scale(residual));
    }

    // 42870 advances the rewrite slot across the three newest historical
    // records before the new raw completed quarter is pushed.
    void quarter(Point point){
        angle=angle.add(angleStep);
        put(0,record(0).angle(angle));
        if(easing){
            ++phase;
            put(2,smoothed[phase-1]);
            put(1,smoothed[phase]);
            put(0,smoothed[phase+1]);
        }
        cursor=(cursor+1)&63;
        put(0,new Record(point,step,angle,angleStep));
    }
    void reserve(Point point,Point newStep,int newRaw,int toFace){
        final Point toward=angles(toFace,newStep.y,newRaw);
        final Point spin=angular(toward,angle);
        easing=newStep.y!=0||spin.x!=0||heading!=newRaw;
        phase=0;heading=newRaw;step=newStep;angleStep=shr(spin,2);
        put(0,new Record(point,step,angle,angleStep));
        if(!easing)return;
        source[0]=record(2);
        source[1]=record(1).pos(source[0].pos.add(source[0].delta));
        source[2]=record(0).pos(source[1].pos.add(source[1].delta));
        for(int i=3;i<7;i++){
            Record r=source[i-1];
            source[i]=new Record(r.pos.add(step),step,r.angle.add(angleStep),angleStep);
        }
        System.arraycopy(source,0,smoothed,0,7);
        // 423dc places each future Euler sample two records earlier than
        // its raw position; 42414 clamps the final visible heading.
        for(int i=1;i<7;i++)smoothed[i]=smoothed[i].angle(source[Math.min(6,i+2)].angle);
        smoothed[2]=smoothed[2].pos(shr(smoothed[1].pos.add(smoothed[3].pos),1));
        smoothed[1]=smoothed[1].pos(shr(smoothed[0].pos.add(smoothed[2].pos),1));
        smoothed[3]=smoothed[3].pos(shr(smoothed[2].pos.add(smoothed[4].pos),1));
        smoothed[2]=smoothed[2].pos(shr(smoothed[1].pos.add(smoothed[2].pos.times(2)).add(smoothed[3].pos),2));
        for(int i=0;i<6;i++){
            smoothed[i]=smoothed[i].delta(sub(smoothed[i+1].pos,smoothed[i].pos))
                .angleDelta(angular(smoothed[i+1].angle,smoothed[i].angle));
            source[i]=source[i].delta(sub(smoothed[i].pos,source[i].pos))
                .angleDelta(angular(smoothed[i].angle,source[i].angle));
        }
    }
    // Latest and (in phase zero) preceding point interpolate from the
    // immutable source slab, not the already rewritten live ring.
    void residual(int r){
        if(!easing)return;
        Record b=source[phase+2],prev=record(1);
        Record now=record(0).pos(b.pos.add(b.delta.scale(r)))
                            .angle(b.angle.add(b.angleDelta.scale(r)));
        put(0,now);
        put(1,prev.delta(sub(now.pos,prev.pos)));
        if(phase==0){
            b=source[1];prev=record(1).pos(b.pos.add(b.delta.scale(r)))
                       .angle(b.angle.add(b.angleDelta.scale(r)));
            put(1,prev);
            put(2,record(2).delta(sub(prev.pos,record(2).pos)));
        }
    }
}
