"""Run the real Java world and Scene buffers; no handset or Android GL timing."""
import os
import pathlib
import re
import subprocess
import tempfile

root = pathlib.Path(__file__).resolve().parents[2]
src = root / 'src/io/monazite/snakes'
fixture = pathlib.Path(__file__).with_name('TailOutlineTest.java')

with tempfile.TemporaryDirectory(prefix='snakes-tail-check-') as temp:
    tmp = pathlib.Path(temp)
    state = (src / 'Scene.java').read_text()
    baseline = os.environ.get('SNAKES_TAIL_BASE', '75f646a7e78bc5dbeeca30bc8fcedab5a1753a3a')
    original = subprocess.check_output(['git', 'show', baseline + ':src/io/monazite/snakes/Scene.java'],
                                       cwd=root, text=True)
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
    java('io.monazite.snakes.Main', '''package io.monazite.snakes;
        final class Main {
          static final int MENU=0,PLAY=1,INTRO=2,PAUSE=3,SELECT=4;
          int screen=PLAY,camera,frameProbeCase; boolean running=true,practice=false; Game game,frameProbeGame;
          final Hud hud=new Hud();
          int sceneScreen(){return screen;} boolean selectionPreviewUnlocked(){return true;}
          boolean ordinaryGameplayPresentation(){return true;} long presentationElapsed(Game g){return 0;}
          android.content.res.AssetManager getAssets(){return new android.content.res.AssetManager();}
          static class Hud { GameViewport viewport=GameViewport.create(480,780,0,0,0,0); SisMenu sisMenu;
            void drawNativeTransitionInk(android.graphics.Canvas c,GameViewport v,boolean b){} void postInvalidate(){} }
        }''')
    java('io.monazite.snakes.SisMenu', '''package io.monazite.snakes;
        final class SisMenu { void briefingBackground(Scene s){} void paintTile(android.graphics.Canvas c,int w,int h){} }''')
    # Run identical sources in separate processes to compare unmodified and fixed submissions.
    out = tmp / 'classes'
    out.mkdir()
    sources = [p for p in src.glob('*.java')
               if p.stem not in {'Main','Scene'} and not re.search(r'^import (?:static )?(?:android\.|javax\.microedition)', p.read_text(), re.M)]
    traces = []
    for check, scene in [('baseline', original), ('patched', state)]:
        java('io.monazite.snakes.Scene', scene)
        subprocess.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-d',str(out),
                        *map(str,tmp.rglob('*.java')),*map(str,sources),str(fixture)], check=True, cwd=root)
        trace = subprocess.check_output(
            ['java','-Xmx320m','-ea','-cp',str(out),'io.monazite.snakes.TailOutlineTest',check],
            cwd=root,text=True)
        traces.append(trace)
    if traces[0] != traces[1]:
        raise AssertionError('existing triangle/rib submission changed')
    cases = traces[1].splitlines()
    print(f'TAIL_OUTLINE_PASS {len(cases)} cases; '
          f'{sum("rails=2 " in case for case in cases)} noncoincident odd sleeves')
