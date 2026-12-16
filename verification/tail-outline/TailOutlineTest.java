package io.monazite.snakes;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Random;

public final class TailOutlineTest {
    static final Method snake;
    static final Method section;
    static final Field retained;
    static final Field original, renderedGame, nativeFaceWorld;
    static {
        try {
            snake=Scene.class.getDeclaredMethod("liveSnake",Game.class,OriginalLiveOpeningBody.class);
            section=Scene.class.getDeclaredMethod("liveSection",Game.class,OriginalLiveOpeningBody.class,int[].class,int.class,int.class);
            snake.setAccessible(true);
            section.setAccessible(true);
            retained=field(OriginalLiveOpeningBody.class,"retained");
            original=field(Scene.class,"original");
            renderedGame=field(Scene.class,"renderedGame");
            nativeFaceWorld=field(Scene.class,"nativeFaceWorld");
        } catch (Exception e) {throw new ExceptionInInitializerError(e);}
    }
    static Field field(Class<?> owner,String name)throws Exception {
        Field f=owner.getDeclaredField(name);f.setAccessible(true);return f;
    }
    static Game start(String name,boolean audited)throws Exception {
        Game g;
        try (InputStream map=Files.newInputStream(Paths.get("assets/maps",name));
             InputStream script=Files.newInputStream(Paths.get("assets/original",name+".lsc"))) {
            g=new Game(map,script,name,s->{},new Random(4));
        }
        g.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(Paths.get("assets/original", name+".dat")));
        g.ordinaryCompletionEnabled=true;
        g.enableOriginalWhitePreview(name);
        if(audited) g.enableAuditedSquareOpeningTrial(); else g.enableNativeOpeningBodyTrial();
        g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
        while(g.runtimeCamera.opening()) g.runtimeCamera.advanceWorldCamera(g,0);
        return g;
    }
    static int sample(Game g,Scene s,boolean stencil,int slots,boolean patched,boolean expectedOutline)throws Exception {
        OriginalLiveOpeningBody body=g.nativeOpeningBody();
        retained.setInt(body,slots);
        s.activeFace=s.drawFace=g.face(g.head);
        s.ribStencil=stencil;
        s.count=s.ribCount=0;
        g.runtimeCamera.beginGeometry(g);
        boolean audited=body.auditedSquareRing()!=null;
        int join=slots-1, span=0;
        if(!audited && (join&1)!=0) {
            section.invoke(s,g,body,SnakeMesh.HEAD,0,0);
            section.invoke(s,g,body,SnakeMesh.RING,0,join-1);
            section.invoke(s,g,body,SnakeMesh.RING,15,join);
            for(int i=0;i<OriginalSnakeRib.LONGITUDINAL.length;i+=2) {
                int p=3*OriginalSnakeRib.LONGITUDINAL[i],q=3*OriginalSnakeRib.LONGITUDINAL[i+1];
                if(s.part[p]!=s.part[q] || s.part[p+2]!=s.part[q+2])span++;
            }
        }
        snake.invoke(s,g,body);
        int bands=audited?Math.max(0,(join-1)/2):join/2;
        boolean odd=!audited&&(join&1)!=0;
        int head=SnakeMesh.HEAD_F.length+3*SnakeMesh.HEAD_EDGE.length;
        int tail=SnakeMesh.TAIL_F.length+3*Scene.TAIL_EDGE.length;
        int verts=head+tail+bands*(SnakeMesh.BODY_F.length+(stencil?12:24));
        if((audited&&join>0)||odd)verts+=SnakeMesh.BODY_F.length;
        if(odd&&!stencil)verts+=12;
        if(patched&&span>0)verts+=12;
        check(s.count==verts*6,"triangle count "+g.levelName+" "+slots+" "+s.count+" != "+verts*6);
        check(s.ribCount==(stencil?(bands+(odd?1:0))*24:0),"transverse ribs changed");
        check(OriginalOpeningMaterial.snakeOutline(g)==expectedOutline,"phase control");
        if(patched&&span>0) {
            int at=s.count-(tail+12)*6;
            float ink=expectedOutline?136/255f:1f;
            for(int i=0;i<12;i++)for(int c=3;c<6;c++)check(s.data[at+i*6+c]==ink,"material mismatch");
        }
        String export=System.getenv("SNAKES_TAIL_CAPTURE");
        if(export!=null && g.levelName.equals("level-20") && stencil && span==2) {
            float[] vp=new float[16],view=new float[16];
            g.runtimeCamera.matrices(.75f,vp,view);
            try(java.io.DataOutputStream d=new java.io.DataOutputStream(Files.newOutputStream(
                    Paths.get(export,(patched?"after":"before")+"-"+expectedOutline+".bin")))) {
                d.writeInt(s.count);
                for(float v:vp)d.writeFloat(v);
                for(float v:view)d.writeFloat(v);
                for(int i=0;i<s.count;i++)d.writeFloat(s.data[i]);
            }
        }
        // Fingerprint everything except the two added longitudinal strips.
        int cut=s.count-tail*6-(patched&&span>0?72:0);
        int unchanged=Arrays.hashCode(Arrays.copyOf(s.data,cut))*31
                +Arrays.hashCode(Arrays.copyOfRange(s.data,s.count-tail*6,s.count))*37
                +Arrays.hashCode(Arrays.copyOf(s.ribData,s.ribCount));
        System.out.println(g.levelName+" outline="+expectedOutline+" stencil="+stencil+" slots="+slots
                +" rails="+span+" baseHash="+unchanged);
        return span;
    }
    static void check(boolean ok,String message) {if(!ok)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception {
        boolean patched=args[0].equals("patched");
        int positive=0;
        for(String level:new String[]{"level-01","level-20","level-26","level-17"}) {
            boolean audited=level.equals("level-17");
            Game g=start(level,audited);
            Main h=new Main();h.game=g;
            Scene s=new Scene(h);
            original.set(s,g.runtimeCamera); renderedGame.set(s,g); nativeFaceWorld.setBoolean(s,true);
            for (int warm : new int[]{0,1}) {
                if(warm!=0) {
                    g.units=12;g.currentQ=8192;
                    for(int i=0;i<4;i++)g.nativeOpeningBody().advanceSettlement(false,0);
                }
                for(boolean outline:new boolean[]{false,true}) {
                    if(outline) {
                        g.completionScene=new OrdinaryCompletionSequence(30,10,100);
                        g.completionScene.updates=65;
                    }
                    for(boolean stencil:new boolean[]{false,true}) for(int slots:new int[]{4,5}) {
                        int span=sample(g,s,stencil,slots,patched,outline);
                        if(span>0)positive++;
                    }
                }
                g.completionScene=null;
            }
        }
        check(positive>0,"no distinct odd terminal sleeves exercised");
    }
}
