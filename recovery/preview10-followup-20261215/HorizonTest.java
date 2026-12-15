package io.monazite.snakes;

import java.nio.file.*;
import java.util.Random;

/** Camera-relative floor shading and the actual five-point section used by the rib pass. */
public class HorizonTest {
    static void check(boolean ok, String where) {
        if (!ok) throw new AssertionError(where);
    }

    static void sweep() {
        SisPresentationMath.Horizon h = new SisPresentationMath.Horizon();
        float[] m = new float[16];
        check(!h.configure(m,.866f,14), "orthographic");
        m[15]=3.2644043f;
        m[7]=-.43115234f;
        m[13]=-.31137428f;
        m[5]=.123405695f;
        for (int i=0; i<4096; ++i) {
            float x=(float)Math.cos(i*Math.PI/2048), z=(float)Math.sin(i*Math.PI/2048);
            m[3]=x*.23730469f; m[11]=z*.23730469f;
            m[1]=x*.14796609f; m[9]=z*.14796609f;
            for (float width : new float[]{.4220825f,.21104125f}) {
                m[0]=-z*width; m[8]=x*width;
                for (float spacing : new float[]{.8660254f,1f}) {
                    check(h.configure(m,spacing,14), "perspective");
                    float far=11.5f*(float)Math.hypot(1,spacing);
                    check(h.shade(11.5f*x,11.5f*z)==1f, "lost reach");
                    check(h.shade((far+.01f)*x,(far+.01f)*z)==0f,"fog end");
                    float d=far-1.5f;
                    float side=(m[15]*.5f+d*.23730469f)/width;
                    for (int sign=-1;sign<=1;sign++) {
                        float a=d*x-sign*side*z, b=d*z+sign*side*x;
                        check(Math.abs(h.shade(a,b)-.5f)<.00001f,"uneven horizon");
                        int dz=Math.round(b/spacing);
                        float shift=spacing<1 && (dz&1)!=0?.5f:0;
                        int dx=Math.round(a-shift);
                        h.span(dz,shift,0);
                        check(Math.abs(dz)<=h.extent && dx>=h.first && dx<=h.last,"missing side");
                    }
                }
            }
        }
        m[3]=0; m[11]=.23730469f; m[0]=.4220825f; m[8]=0; m[1]=0; m[9]=.14796609f;
        check(h.configure(m,.8660254f,14),"wrapped");
        check(h.place(0,-15*.8660254f,32) && Math.abs(h.itemZ-17*.8660254f)<.001f,"far item");
        check(h.place(1,3,32) && h.itemX==1 && h.itemZ==3,"near item");
        check(!h.place(0,-12,64),"behind");
    }

    static void ring(String name) throws Exception {
        Path root=Paths.get("assets/original");
        Game g;
        try (var map=Files.newInputStream(Paths.get("assets/maps",name));
             var script=Files.newInputStream(root.resolve(name+".lsc"))) {
            g=new Game(map,script,name,id->{},new Random(9));
        }
        g.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(root.resolve(name+".dat")));
        g.ordinaryCompletionEnabled=true;
        g.enableOriginalWhitePreview(name);
        if(name.equals("level-07"))g.enableL07CompletionTrial();
        else if(name.equals("level-26"))g.enableL26HeldTrial();
        else if(name.equals("level-15"))g.enableAuditedTimedMode3Settlement();
        else if(!name.equals("level-16"))g.enableNativeOpeningBodyTrial();
        RuntimeCamera camera=g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
        for(int i=0;i<260&&camera.opening();i++)g.stepRound(1f/Game.HZ,0,true);
        for(int i=0;i<4;i++)g.stepRound(1f/Game.HZ,0,true);
        Scene s=CampaignFrames.scene(g);
        s.activeFace=s.drawFace=g.face(g.head);
        OriginalLiveOpeningBody body=g.nativeOpeningBody();
        if(body==null) {
            check(name.equals("level-16"),name);
            s.section(SnakeMesh.RING,0,0,0,0,1,.5f,0);
        } else if(body.auditedSquareRing()!=null) {
            var method=Scene.class.getDeclaredMethod("auditedSquareSection",int[].class,int.class,
                    Game.class,OriginalLiveOpeningBody.Point.class,OriginalLiveOpeningBody.Point.class,
                    OriginalLiveOpeningBody.Point.class);
            method.setAccessible(true);
            method.invoke(s,SnakeMesh.RING,0,g,body.pose(),body.pose(),
                    body.auditedSquareRing().rawHeadAngles(body.quarterResidualQ12()));
        } else {
            CampaignFrames.section.invoke(s,g,body,SnakeMesh.RING,0,0);
        }
        // part is in the active face's local coordinates. project() applies
        // the face normal later, including the underside start on level 26.
        if (name.equals("level-26")) check(s.activeFace==0, "underside");
        int[] rib=OriginalSnakeRib.TRANSVERSE;
        for(int k:new int[]{rib[0],rib[3]}) {
            check((s.part[3*rib[1]+1]-s.part[k*3+1])>.11f,name+" inverted seam");
            check((s.part[k*3+1]-s.part[1])>.11f,name+" hidden edge");
        }
    }

    public static void main(String[] args)throws Exception {
        sweep();
        for (String name:new String[]{"07","15","16","20","25","26"}) ring("level-"+name);
        for(int n:new int[]{0,1,2,9,10,12})check(PlayScorePlacement.multiplier(n)==(n==0?1:n),"score");
        System.out.println("HorizonTest passed: 4096 yaws, 6 ring poses, 6 score cases");
    }
}
