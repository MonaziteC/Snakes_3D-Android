package io.monazite.snakes;

import java.util.Arrays;

/** Q12 port of the native exterior apron ring writer. Not a movement owner. */
final class SignedApronSplineQ12 {
    static final int Q=4096;
    static final class Vec {
        final int x,y,z;
        Vec(int x,int y,int z){this.x=x;this.y=y;this.z=z;}
        Vec add(Vec b){return new Vec(x+b.x,y+b.y,z+b.z);}
        Vec sub(Vec b){return new Vec(x-b.x,y-b.y,z-b.z);}
        Vec scale(int q){return new Vec((int)(((long)x*q)>>12),(int)(((long)y*q)>>12),(int)(((long)z*q)>>12));}
        Vec shift(int n){return new Vec(x>>n,y>>n,z>>n);}
        @Override public String toString(){return x+","+y+","+z;}
    }
    static final Vec ZERO=new Vec(0,0,0);
    static final class Slot {
        final Vec xyz,euler,step,turn;
        Slot(Vec xyz,Vec euler,Vec step,Vec turn){this.xyz=xyz;this.euler=euler;this.step=step;this.turn=turn;}
        String rows(){return xyz+" "+euler+" "+step+" "+turn;}
    }
    private static int wrap(int d,int p) {
        if(d> p/2)return d-p;
        if(d<-p/2)return d+p;
        return d;
    }
    static Vec tangent(Vec to,Vec from,int px,int pz){
        Vec d=to.sub(from);
        return new Vec(wrap(d.x,px),d.y,wrap(d.z,pz));
    }
    static Vec turn(Vec to,Vec from){
        Vec d=to.sub(from);
        return new Vec(-Math.abs(wrap(d.x,Q)),wrap(d.y,Q),wrap(d.z,Q));
    }

    // Scope geometry is an existing bounded SAME-COORDINATE signed exterior
    // reservation. No admission on authored holes or ordinary same-face legs.
    static boolean allowsEntry(boolean edgeMode,boolean srcOnMap,boolean dstOnMap,
                               int sx,int sz,int dx,int dz,int srcFace,int dstFace,Vec actualDelta){
        return edgeMode&&!srcOnMap&&!dstOnMap&&sx==dx&&sz==dz&&srcFace!=dstFace
            && (srcFace==0||srcFace==1)&&(dstFace==0||dstFace==1)
            && actualDelta.x==0&&actualDelta.z==0&&actualDelta.y==(1-2*srcFace)*2048;
    }
    private final Slot[] settled=new Slot[7], residual=new Slot[7];
    private final int px,pz;
    private final Vec rawMove, rawTurn;
    SignedApronSplineQ12(Slot twoBack,Slot oneBack, Vec startEuler,Vec rawMove,Vec rawTurn, int px,int pz) {
        this.rawMove=rawMove;this.rawTurn=rawTurn;this.px=px;this.pz=pz;
        Vec[] p=new Vec[7],e=new Vec[7];
        // 42218-4233c: two measured preceding slots; new render origin
        // descends from a prior station endpoint, not the authoritative head.
        p[0]=twoBack.xyz;
        p[1]=twoBack.xyz.add(twoBack.step);
        p[2]=oneBack.xyz.add(oneBack.step);
        e[0]=twoBack.euler;e[1]=oneBack.euler;e[2]=startEuler;
        for(int j=3;j<7;j++){p[j]=p[j-1].add(rawMove);e[j]=e[j-1].add(rawTurn);}
        Vec[] s=Arrays.copyOf(p,p.length);
        // Fixed signed shifts, in original dependent order (42424..42570).
        p[2]=p[1].add(p[3]).shift(1);p[1]=p[0].add(p[2]).shift(1);
        p[3]=p[2].add(p[4]).shift(1);p[2]=p[1].add(p[2]).add(p[2]).add(p[3]).shift(2);
        Vec[] a={e[0],e[3],e[4],e[5],e[6],e[6],e[6]};
        for(int j=0;j<7;j++){
            settled[j]=new Slot(p[j],a[j],j<6?tangent(p[j+1],p[j],px,pz):rawMove,j<6?turn(a[j+1],a[j]):rawTurn);
            residual[j]=new Slot(s[j],e[j],tangent(p[j],s[j],px,pz),turn(a[j],e[j]));
        }
    }
    Slot currentCurve(int phase){return residual[phase+2];}
    Slot prevCurve(){return residual[1];}

    // Original 428d0-f0/42928/4295c: copy three table slots on the completed
    // quarter. Preserve raw motion/angular increments on the new current slot.
    private void settlePredecessors(Slot[] ring,int cursor,int phase) {
        // 428f0/42928/4295c act before the cursor advances. The oldest
        // of these three is back3, not back2, after the new slot is born.
        ring[(cursor-3)&63]=settled[phase-1];
        ring[(cursor-2)&63]=settled[phase];
        ring[(cursor-1)&63]=settled[phase+1];
    }
    void finish(Slot[] ring,int cursor) {
        settlePredecessors(ring,cursor,4);
    }
    void quarter(Slot[] ring,int cursor,int phase){
        settlePredecessors(ring,cursor,phase);
        Slot s=settled[phase+2];
        ring[cursor]=new Slot(s.xyz,s.euler,rawMove,rawTurn);
    }
    void micro(Slot[] ring,int current,int phase,int rem){
        int prev=(current-1)&63,older=(current-2)&63;
        Slot c=ring[current],s=currentCurve(phase);
        ring[current]=new Slot(s.xyz.add(s.step.scale(rem)),s.euler.add(s.turn.scale(rem)),c.step,c.turn);
        Slot n=ring[prev];
        // 43d84 compares against PREVIOUS XYZ before 43df8 updates it.
        n=new Slot(n.xyz,n.euler,tangent(ring[current].xyz,n.xyz,px,pz),n.turn);
        if(phase==0) {
            Slot b=prevCurve();
            n=new Slot(b.xyz.add(b.step.scale(rem)),b.euler.add(b.turn.scale(rem)),n.step,n.turn);
            b=ring[older];
            ring[older]=new Slot(b.xyz,b.euler,tangent(n.xyz,b.xyz,px,pz),b.turn);
        }
        ring[prev]=n;
    }
}

