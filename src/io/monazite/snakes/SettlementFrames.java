package io.monazite.snakes;

/** Display-only interpolation. The simulation, palette and score still step at SIS cadence. */
final class SettlementFrames {
    private static final class Snapshot {
        final float[] vp=new float[16], view=new float[16];
        float[] mesh=new float[0], lines=new float[0], ribs=new float[0];
        int n, l, r;
        float x,z;
        void camera(RuntimeCamera c,float[] projection,float[] model) {
            System.arraycopy(projection,0,vp,0,16);
            System.arraycopy(model,0,view,0,16);
            x=c.geometryX;
            z=c.geometryZ;
            n=l=r=-1;
        }
        static float[] capture(float[] out,float[] src,int offset,int length) {
            if(out.length<length) out=new float[length+512];
            System.arraycopy(src,offset,out,0,length);
            return out;
        }
    }
    private Snapshot from=new Snapshot(), to=new Snapshot();
    private OrdinaryCompletionSequence owner;
    private int tick,mode;
    private boolean continuous;
    private float shiftX,shiftZ,weight;

    void begin(Game g,RuntimeCamera camera,long age,float[] vp,float[] view) {
        weight=0;
        if(!g.completionActive() || age<0 || camera.opening()) {
            owner=null;
            return;
        }
        OrdinaryCompletionSequence seq=g.completionScene;
        int selection=camera.chain.camera.mode;
        if(owner!=seq || tick!=seq.updates || mode!=selection) {
            continuous=owner==seq && tick+1==seq.updates && mode==selection;
            owner=seq;
            tick=seq.updates;
            mode=selection;
            Snapshot swap=from; from=to; to=swap;
            to.camera(camera,vp,view);
            shiftX=shiftZ=0;
            if(continuous && camera.terrain.mode==2) {
                // Flat vertices are relative to the current head. Move the
                // ground back toward the old origin, compensating the actor below.
                shiftX=2*Scene.liveChartOffset(g,Math.round((to.x-from.x)*4096));
                shiftZ=2*Scene.liveChartOffsetZ(g,Math.round((to.z-from.z)*4096));
                if(Math.abs(shiftX)+Math.abs(shiftZ)>3f) continuous=false;
            }
        }
        if(!continuous) return;
        weight=1f-Math.min(1f,age/(float)OriginalWorldClock.PERIOD_NS);
        if(weight==0) return;
        matrix(vp,from.vp,to.vp);
        matrix(view,from.view,to.view);
    }

    private void matrix(float[] m,float[] previous,float[] current) {
        for(int i=0;i<16;i++) m[i]=current[i]+weight*(previous[i]-current[i]);
        for(int i=0;i<4;i++) m[12+i]+=weight*(m[i]*shiftX+m[8+i]*shiftZ);
    }

    void actor(Scene s,int solid,int edge,int rib) {
        if(owner==null) return;
        int n=s.count-solid, l=s.lineCount-edge, r=s.ribCount-rib;
        if(to.n<0) {
            to.mesh=Snapshot.capture(to.mesh,s.data,solid,to.n=n);
            to.lines=Snapshot.capture(to.lines,s.lines,edge,to.l=l);
            to.ribs=Snapshot.capture(to.ribs,s.ribData,rib,to.r=r);
        }
        if(weight==0) return;
        // Never mix dissimilar strips when the length or topology changes.
        boolean same=n==from.n && n==to.n && l==from.l && l==to.l && r==from.r && r==to.r;
        if(same) {
            for(int i=0;i<n;i+=6) {
                if(Math.abs(from.mesh[i]-to.mesh[i])>3f || Math.abs(from.mesh[i+1]-to.mesh[i+1])>3f
                        || Math.abs(from.mesh[i+2]-to.mesh[i+2])>3f) { same=false; break; }
            }
        }
        positions(s.data,solid,n,from.mesh,same);
        positions(s.lines,edge,l,from.lines,same);
        positions(s.ribData,rib,r,from.ribs,same);
    }

    private void positions(float[] v,int start,int length,float[] prev,boolean same) {
        for(int i=0;i<length;i+=6) {
            int j=start+i;
            if(same) {
                v[j]+=weight*(prev[i]-v[j]);
                v[j+1]+=weight*(prev[i+1]-v[j+1]);
                v[j+2]+=weight*(prev[i+2]-v[j+2]);
            }
            v[j]-=weight*shiftX;
            v[j+2]-=weight*shiftZ;
        }
    }
}
