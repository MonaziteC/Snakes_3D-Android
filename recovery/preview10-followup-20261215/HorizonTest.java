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
        check(!h.configure(m, .866f, 14, 32), "orthographic");
        m[15] = 3.2644043f;
        for (int i=0; i<4096; ++i) {
            float x=(float)Math.cos(i*Math.PI/2048), z=(float)Math.sin(i*Math.PI/2048);
            m[3]=x*.23730469f; m[11]=z*.23730469f;
            m[0]=-z*.4220825f; m[8]=x*.4220825f;
            check(h.configure(m,.8660254f,14,32), "perspective");
            float previous = 1;
            for (float d=5; d<=8; d+=.5f) {
                float center=h.shade(d*x,d*z);
                check(center<previous, "depth "+i);
                previous=center;
                for (float side : new float[]{-6.5f,6.5f}) {
                    float edge=h.shade(d*x-side*z,d*z+side*x);
                    check(Math.abs(center-edge)<.00001f, "horizon "+i);
                }
            }
            check(previous==0f && h.shade(0,0)==1f && h.shade(0,12)==0f, "window");
        }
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
