package io.monazite.snakes;

import io.monazite.snakes.OriginalLiveOpeningBody.Point;
import io.monazite.snakes.OriginalLiveOpeningBody.Station;
import io.monazite.snakes.SignedApronSplineQ12.Slot;

/** One head-relative chart and one vertex winding for every native sleeve.
 * Sample immutable stations once per tick. Interpolate positions and angles,
 * never a pair of vertices on opposite sides of a bend. */
final class SectionFrames {
    private static final int STRIDE=5;
    private int[] prior=new int[64*STRIDE],current=new int[64*STRIDE];
    private long valid,previous;
    private int tick;
    private OriginalLiveOpeningBody owner;
    private long age;
    int x,y,z,pitch,yaw,cosYaw,sinYaw;

    void reset() { owner=null; valid=previous=0; }
    void begin(OriginalLiveOpeningBody b,int step,long elapsed,boolean continuous) {
        if(b==null) { reset(); return; }
        if(b!=owner || tick!=step || !continuous) {
            previous=continuous && b==owner && step==tick+1 ? valid : 0;
            int[] swap=prior;prior=current;current=swap;
            valid=0; owner=b;tick=step;
        }
        age=elapsed;
    }

    private void capture(Game g,OriginalLiveOpeningBody b,int back,int i) {
        Point head=b.pose(),p=null,e=null;
        int residual=b.quarterResidualQ12(),cursor=b.ringCursor();
        SignedApronRenderRing apron=b.apronRenderRing();
        SignedTurnRenderRing turn=b.sameFaceTurnRenderRing();
        if(back==0) {
            if(apron!=null)e=apron.headAngles(b.progressQ14());
            if(e==null && turn!=null)e=turn.headAngles(b.progressQ14());
            p=head;
        } else {
            Slot slot=apron==null?null:apron.slot(cursor,back);
            if(slot==null && turn!=null)slot=turn.slot(cursor,back);
            if(slot!=null) {
                p=SignedApronRenderRing.center(slot,residual);
                e=SignedApronRenderRing.angles(slot,residual);
            }
        }
        if(e!=null) {
            current[i+3]=e.x;current[i+4]=e.y;
        } else {
            Station s=b.station(back);
            if(p==null)p=s.point.add(s.quarterDelta.scale(residual));
            // A back-face heading in world space has already turned by 180
            // degrees. Applying it to a ring with a flipped pitch reverses
            // the left and right edges a second time. Keep the raw yaw.
            int tilt=s.fromFace==s.toFace?0:((s.slice*4096+residual)>>3);
            current[i+3]=RuntimeCamera.restingPitch(s.fromFace)-tilt;
            current[i+4]=SignedTurnRenderRing.yaw(g,s.headingRaw);
        }
        int dx=p.x-head.x,dz=p.z-head.z;
        if(!g.edgeMode()) {
            dx=FlatTurnFrames.nearest(dx,g.n<<12);
            dz=FlatTurnFrames.nearest(dz,OriginalLiveOpeningBody.chartZPeriod(g));
        }
        current[i]=dx;current[i+1]=p.y-head.y;current[i+2]=dz;
    }
    private int value(int i,boolean angle,boolean interpolate) {
        if(!interpolate)return current[i];
        int a=prior[i],b=current[i];
        int d=angle?OriginalView.angleDelta(a,b):b-a;
        return a+(int)(d*age/OriginalWorldClock.PERIOD_NS);
    }
    void sample(Game g,OriginalLiveOpeningBody b,int back) {
        Point head=b.pose();
        long bit=1L<<back;
        int i=back*STRIDE;
        if(owner!=b || (valid&bit)==0) {
            capture(g,b,back,i);
            if(owner==b)valid|=bit;
        }
        boolean blend=owner==b && (previous&bit)!=0 && age<OriginalWorldClock.PERIOD_NS
                && Math.abs(current[i]-prior[i])<=8192 && Math.abs(current[i+2]-prior[i+2])<=8192;
        x=head.x+value(i,false,blend);
        y=head.y+value(i+1,false,blend);
        z=head.z+value(i+2,false,blend);
        pitch=value(i+3,true,blend);
        yaw=value(i+4,true,blend);
        int a=prior[i+4],toYaw=current[i+4];
        if(blend && a!=toYaw && Math.abs(OriginalView.angleDelta(a,toYaw))<1024) {
            // Smooth the native lookup-table endpoints without shrinking
            // the lateral axis. Large bounces use the signed angle above.
            double t=(double)age/OriginalWorldClock.PERIOD_NS;
            double c=(1-t)*OriginalIntro.trig(-a,true)+t*OriginalIntro.trig(-toYaw,true);
            double s=(1-t)*OriginalIntro.trig(-a,false)+t*OriginalIntro.trig(-toYaw,false);
            double scale=4096/Math.sqrt(c*c+s*s);
            cosYaw=(int)Math.round(c*scale);
            sinYaw=(int)Math.round(s*scale);
        } else {
            cosYaw=OriginalIntro.trig(-yaw,true);
            sinYaw=OriginalIntro.trig(-yaw,false);
        }
    }
}
