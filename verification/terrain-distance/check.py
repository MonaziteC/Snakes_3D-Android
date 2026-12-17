"""Replay the real stage lifecycle and Scene geometry with test Android bindings."""
import sys
import pathlib
import re
import subprocess
import tempfile

root = pathlib.Path.cwd()
src = root / 'src/io/monazite/snakes'
args = sys.argv[1:]
fixture_name = 'DrawDistanceScene'
fixture = pathlib.Path(__file__).with_name("DrawDistanceScene.java")
with tempfile.TemporaryDirectory(prefix='snakes-draw-distance-') as temp:
    tmp = pathlib.Path(temp)
    state = (src / 'Scene.java').read_text()

    if '--native-aspect' in args:
        # Preview 1 reference on the exact same canvas and simulation frames.
        state=state.replace('sisRange.viewport(i,i2);','sisRange.viewport(240,320);')
    if '--exhaustive' in args:
        # Reference still uses production transforms, clip and shade, but the
        # broad phase must agree with drawing all physical cells.
        low='(original.terrain.mode==2 ? -((Game)o[0]).n/2 : -(int)n[12])'
        state=state.replace('sisRange.first((int)n[4])',low).replace(
                'sisRange.last((int)n[4])','('+low+'+((Game)o[0]).n-1)').replace(
                'for(int dz=sisRange.wrapLoZ;dz<=sisRange.wrapHiZ;dz++)','for(int dz=-64;dz<=64;dz++)').replace(
                'for(int dx=sisRange.wrapLoX;dx<=sisRange.wrapHiX;dx++)','for(int dx=-64;dx<=64;dx++)')
    def java(name, text):
        p = tmp / (name.replace('.', '/') + '.java')
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_text(text)

    shared = (root / 'verification/select-surface/check_scene.py').read_text()
    exec(shared[shared.index("java('android.opengl.GLES20'"):shared.index("java('io.monazite.snakes.Main'")],
         dict(java=java, state=state, re=re))
    java('android.opengl.GLSurfaceView', '''package android.opengl;
        import javax.microedition.khronos.egl.EGLConfig;
        import javax.microedition.khronos.opengles.GL10;
        public class GLSurfaceView { public interface Renderer {
          void onSurfaceCreated(GL10 gl,EGLConfig cfg);
          void onSurfaceChanged(GL10 gl,int width,int height);
          void onDrawFrame(GL10 gl);
        }}''')
    p = tmp / 'android/opengl/GLES20.java'
    p.write_text(p.read_text().replace('void glGetError(Object... args){}','int glGetError(Object... args){return 0;}'))
    p = tmp / 'android/util/Log.java'
    p.write_text(p.read_text().replace('public class Log {','public class Log {public static int w(Object... args){return 0;}'))
    java('android.graphics.Bitmap', '''package android.graphics;
        public class Bitmap {public static final int DENSITY_NONE=0;
        public enum Config {ARGB_8888} public static Bitmap createBitmap(int w,int h,Config c){return new Bitmap();}
        public void setDensity(int n){} public void eraseColor(int n){} public void recycle(){}}''')
    java('android.graphics.Canvas', 'package android.graphics; public class Canvas {public Canvas(Bitmap b){}}')
    java('android.opengl.GLUtils', '''package android.opengl; public class GLUtils {
        public static void texImage2D(Object... args){} public static void texSubImage2D(Object... args){}}''')
    actual = (src / 'Main.java').read_text()
    def method(signal):
        start = actual.index('\n    ' + signal) + 1
        return actual[start:actual.index('\n    }', start) + 6]
    methods = ['void begin(', 'void open(', 'private void configureCampaignOpening(',
               'private boolean orderAt(', 'static boolean supportsFlatNativeRound(',
               'private void tickWorldAndOpening(', 'private void reloadDeathAttempt(']
    main = '''package io.monazite.snakes;
        final class Main {
          static final int MENU=0,PLAY=1,INTRO=2,PAUSE=3,SELECT=4;
          int screen=PLAY,camera,frameProbeCase; boolean running=true,practice=false; Game game,frameProbeGame;
          final Hud hud=new Hud();
          public static final int OPTIONS=5, HELP=6, COMPLETE=8, END=10;
          final String[] order; final String[] tracks=new String[10]; int index,chapter,campaignSelectAnchor,campaignElapsedSeconds,stageScore,stageLives,stageLetters,stageNokia,stageNokiaMask;
          EpiloguePostlude epiloguePostlude; boolean unlockedSelectPreview;
          static final String CAMPAIGN_ELAPSED_KEY="campaignElapsedSeconds";
          final Prefs prefs=new Prefs(); static class Prefs {int getInt(String k,int d){return d;} SharedPreferences.Editor edit(){return new SharedPreferences.Editor();}}
          final CompletionScoreAudio completionScoreAudio=new CompletionScoreAudio(); final CompletionScoreAudio.Streams completionScoreStreams=new CompletionScoreAudio.Streams(){public void pause(int id){}public void resume(int id){}public void stop(int id){}};
          Main()throws java.io.IOException{order=java.nio.file.Files.readAllLines(java.nio.file.Paths.get("assets/order")).toArray(new String[0]);java.util.Arrays.fill(tracks,"test");}
          static class SharedPreferences { static class Editor { Editor remove(String k){return this;} Editor putBoolean(String k,boolean v){return this;} void apply(){} } }
          final TouchControls controls=new TouchControls();
          void rememberSelectionProgress(SharedPreferences.Editor e,int i){} void record(){}
          String t(int i){return "";} boolean showingSisEpilogue(){return false;} void leaveEpiloguePostlude(){}
          void finishGameOver(){screen=9;} boolean isOrdinaryCampaign(Game g){return !practice && !g.bonus && !g.training && !g.ending;}
          void tick(){tickWorldAndOpening(.046874f);}
          void clearInput(){} void stopWorldClock(){} void save(){} void tune(String s){} void sound(String s){}
          Game load(String n){return load(n,new java.util.Random(7));} Game load(String n,java.util.Random rng){try(java.io.InputStream a=java.nio.file.Files.newInputStream(java.nio.file.Paths.get("assets/maps",n));java.io.InputStream b=java.nio.file.Files.newInputStream(java.nio.file.Paths.get("assets/original",n+".lsc"))){Game g=new Game(a,b,n,x->{},rng);g.levelCamera=OriginalCamera.levelCameraByte(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("assets/original", n+".dat")));return g;}catch(java.io.IOException e){throw new RuntimeException(e);}}
          int sceneScreen(){return screen;} boolean selectionPreviewUnlocked(){return true;}
          boolean ordinaryGameplayPresentation(){return true;} long presentationElapsed(Game g){return 0;}
          android.content.res.AssetManager getAssets(){return new android.content.res.AssetManager();}
          static class Hud { long last; void expireSwipeSpeeds(int n){} GameViewport viewport=GameViewport.create(1080,2340,0,0,0,0); SisMenu sisMenu;
            void drawNativeTransitionInk(android.graphics.Canvas c,GameViewport v,boolean b){} void postInvalidate(){} }
        }'''
    java('io.monazite.snakes.Main', main[:main.rindex('}')] + '\n'.join(map(method, methods)) + '\n}')
    java('io.monazite.snakes.SisMenu', '''package io.monazite.snakes;
        final class SisMenu { void briefingBackground(Scene s){} void paintTile(android.graphics.Canvas c,int w,int h){} }''')
    java('io.monazite.snakes.Scene', state)
    out = tmp / 'classes'
    out.mkdir()
    sources = [p for p in src.glob('*.java')
               if p.stem not in {'Main','Scene'} and not re.search(r'^import (?:static )?(?:android\.|javax\.microedition)', p.read_text(), re.M)]
    more=([str(fixture.with_name('DistanceBoundary.java'))] if '--boundaries' in args else [])
    subprocess.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-d',str(out),
                    *map(str,tmp.rglob('*.java')),*map(str,sources),str(fixture),*more], check=True, cwd=root)
    if more:
        subprocess.run(['java','-ea','-cp',str(out),'io.monazite.snakes.DistanceBoundary'], cwd=root,check=True)
    subprocess.run(['java','-Xmx320m','-ea','-cp',str(out),f'io.monazite.snakes.{fixture_name}',
                    *args], cwd=root, check=True)
