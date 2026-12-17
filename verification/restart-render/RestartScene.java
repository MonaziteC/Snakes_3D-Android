package io.monazite.snakes;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import java.util.Arrays;
import java.util.Map;
import java.util.LinkedHashMap;

final class RestartScene {
    static final class Count {
        int frames, draws, vertices, copies, writes, allocs, deletes, peak;
        void add() {
            frames++; draws+=GLES20.draws; vertices+=GLES20.vertices;
            copies+=GLES20.copies; writes+=GLUtils.inkWrites;
            allocs+=GLES20.allocs; deletes+=GLES20.deletes; peak=Math.max(peak,GLES20.textures.size());
        }
        public String toString() {
            return "frames="+frames+" draws="+draws+" verts="+vertices+" copies="+copies+" inkUploads="+writes
                   +" gen/del="+allocs+"/"+deletes+" peakTextures="+peak;
        }
    }
    final Main m;
    final Scene s;
    final String level;
    final int index,w,h;
    long deathInkDigest=1L, deathWorldDigest=1L;
    final Map<String,Count> results=new LinkedHashMap<>();
    RestartScene(String level,int w,int h)throws Exception {
        GLES20.textures.clear();
        this.level=level; this.w=w; this.h=h;
        m=new Main(); index=Arrays.asList(m.order).indexOf(level);
        m.hud.viewport=GameViewport.create(w,h,0,0,0,0,2f);
        m.hud.W=m.hud.viewport.width; m.hud.H=m.hud.viewport.height;
        m.begin(index,false,false);
        s=new Scene(m); s.onSurfaceCreated(null,null); s.onSurfaceChanged(null,w,h);
    }
    String tag() {
        if(m.screen!=Main.PLAY) return "menu";
        Game g=m.game;
        if(SisTransitionPalette.deathActive(g)) return "death"+g.respawn.state+"p"+g.respawn.phase;
        if(g.runtimeCamera.opening()) return "opening";
        if(g.dying()) return "dying";
        return "live";
    }
    void draw(String prefix) {
        GLES20.resetCounters(); GLUtils.inkWrites=0;
        s.onDrawFrame(null);
        results.computeIfAbsent(prefix+" "+tag(),k->new Count()).add();
        if (tag().startsWith("death")) {
            deathInkDigest=deathInkDigest*31+GLUtils.currentInk;
            deathWorldDigest=deathWorldDigest*31+signature()*31+GLES20.draws*17+GLES20.copies;
        }
    }
    int enter(String name) {
        int t=0;
        for(;t<400;t++) {
            draw(name);
            if(tag().equals("live")) break;
            m.tick();m.game.advanceEffectClock(.046874f);
        }
        if(t>=400 || m.game.wait) throw new AssertionError(name+" never entered live play: "+tag());
        return t;
    }
    long signature() {
        return 31L*(31L*Arrays.hashCode(Arrays.copyOf(s.data,s.count))
                +Arrays.hashCode(Arrays.copyOf(s.lines,s.lineCount)))
                +Arrays.hashCode(Arrays.copyOf(s.ribData,s.ribCount));
    }
    long[] window(String prefix) {
        long[] signatures=new long[19];
        for(int i=0;i<signatures.length;i++) {
            if(!tag().equals("live")) throw new AssertionError(prefix+" t"+i+" prematurely left play: "+tag());
            draw(prefix); signatures[i]=signature();
            if(i==0) System.out.printf("%s %s camera=%d head=%d dims=%dx%d first vertices=%d/%d/%d gl=%d tex=%d%n",
                    level,prefix,s.original.chain.camera.mode,m.game.head,w,h,s.count/6,s.lineCount/6,
                    s.ribCount/6,GLES20.draws,GLES20.textures.size());
            if(i==0) {
              System.out.printf("    worldBeforeSnake=%d mvhash=%d vphash=%d  snakeLength=%d  fuel=%.1f dropCount=%d face=%d%n",s.worldBeforeSnake/6,Arrays.hashCode(s.view),Arrays.hashCode(s.vp),m.game.length,m.game.fuel,m.game.drops.size(),m.game.face(m.game.head));
              for (Game.Drop drop:m.game.drops) System.out.printf("    drop type=%d cell=%d%n",drop.type,drop.pos);
            }
            if(GLES20.copies!=0 || GLUtils.inkWrites!=0 || GLES20.textures.size()>1)
                throw new AssertionError(prefix+" lingering full-screen compositor");
            m.tick();m.game.advanceEffectClock(.046874f);
        }
        return signatures;
    }
    void run() {
        enter("fresh intro"); long[] fresh=window("first LIVE window");
        m.game.lives=2; m.game.die();
        int t=enter("retry from remaining life");
        long[] retry=window("respawn LIVE window");
        System.out.println(level+" reload "+t+" ticks; exact geometry windows equal: "+Arrays.equals(fresh,retry));
        m.game.lives=1; m.game.die();
        for(int i=0;i<250&&m.screen==Main.PLAY;i++){draw("final death");m.tick();m.game.advanceEffectClock(.046874f);}
        if(m.screen!=Main.MENU) throw new AssertionError("no return to root "+m.screen);
        draw("root after game over");
        m.begin(index,false,false);
        enter("fresh intro after game over");
        long[] again=window("game-over new LIVE window");
        if(!Arrays.equals(fresh,again)) throw new AssertionError("new live geometry shifted after previous game");
        results.forEach((k,v)->System.out.println(level+" "+w+"x"+h+" "+k+": "+v));
        System.out.println("DEATH_FRAME_WITNESS "+level+" "+w+"x"+h+" ink="+deathInkDigest+" world="+deathWorldDigest);
    }
    public static void main(String[] a)throws Exception {
        for (int[] size : new int[][]{{2560,1600},{1812,2176}})
            for(String level:new String[]{"level-01","level-20"})
                new RestartScene(level,size[0],size[1]).run();
    }
}
