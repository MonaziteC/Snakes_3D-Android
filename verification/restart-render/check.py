"""Host-only Stage/Scene audit. Real production Java, stub GLES calls (no timings)."""
from pathlib import Path
import os
import sys
source=Path('verification/terrain-distance/check.py')
script=source.read_text()
script=script.replace("fixture_name = 'DrawDistanceScene'","fixture_name = 'RestartScene'")
script=script.replace("fixture = pathlib.Path(__file__).with_name(\"DrawDistanceScene.java\")","fixture = pathlib.Path('verification/restart-render/RestartScene.java')")
script=script.replace("""    p = tmp / 'android/util/Log.java'""","""    gl = p.read_text().replace('public class GLES20 {', '''public class GLES20 {
            public static final java.util.Set<Integer> textures=new java.util.HashSet<>();
            public static int draws,vertices,copies,allocs,deletes,images;
            private static int next=0;
            public static void resetCounters(){draws=vertices=copies=allocs=deletes=images=0;}
         ''')
    stubs = {
      'glGenTextures': 'int[] ids=(int[])args[1]; ids[(int)args[2]]=++next; textures.add(next); allocs++;',
      'glDeleteTextures': 'int id=((int[])args[1])[(int)args[2]]; if (!textures.remove(id)) throw new AssertionError("No texture "+id); deletes++;',
      'glTexImage2D': 'images++;',
      'glDrawArrays': 'draws++; vertices+=(int)args[2];',
      'glCopyTexSubImage2D': 'copies++;',
      'glGetIntegerv': '((int[])args[1])[(int)args[2]]=(int)args[0]==3379?8192:8;',
      'glGetShaderPrecisionFormat': '((int[])args[4])[(int)args[5]]=24;',
      'glGetProgramiv': '((int[])args[2])[(int)args[3]]=1;',
      'glGetShaderiv': '((int[])args[2])[(int)args[3]]=1;',
    }
    for name,body in stubs.items():
        old=f'void {name}(Object... args){{}}'
        if old not in gl: raise AssertionError(name)
        gl=gl.replace(old,f'void {name}(Object... args){{{body}}}')
    gl=gl.replace('int glCreateProgram(Object... args){return 0;}','int glCreateProgram(Object... args){return ++next;}')
    p.write_text(gl)
    p = tmp / 'android/util/Log.java'""")
script=script.replace('public static void texImage2D(Object... args){} public static void texSubImage2D(Object... args){}','''public static int inkWrites;
        public static void texImage2D(Object... args){inkWrites++;} public static void texSubImage2D(Object... args){inkWrites++;}''')
script=script.replace("'private void tickWorldAndOpening(', 'private void reloadDeathAttempt(']","""'private void tickWorldAndOpening(', 'private void reloadDeathAttempt(', 'void menu(', 'void retryAfterGameOver(', 'private void startFreshCampaign(', 'private boolean isOrdinaryCampaign(', 'private void finishGameOver(']""")
script=script.replace('final class Main {','final class Main { int page; final int HIGH=7,OVER=9; boolean selectFromPracticeMenu; int writeRecord(SharedPreferences.Editor e,boolean b){return -1;}')
script=script.replace('static class Prefs {int getInt','static class Prefs {boolean contains(String k){return false;} int getInt')
script=script.replace('void finishGameOver(){screen=9;} boolean isOrdinaryCampaign(Game g){return !practice && !g.bonus && !g.training && !g.ending;}','')
if __import__('os').getenv('SAME_POOL_SEED') is not None:
    script=script.replace('Game g=new Game(a,b,n,x->{},rng);','rng.setSeed(7);Game g=new Game(a,b,n,x->{},rng);')

if '--legacy-ink-key' in sys.argv:
    old="state = (src / 'Scene.java').read_text()"
    script=script.replace(old,old+"""
    state=state.replace('SisTransitionPalette.deathInkFrame(g, death)',
                        'death.state == 3 ? 96 : death.phase * 16 + death.tickInPhase')""")
# Use the real HUD clock/life/dispatch methods, and record the parameters that
# would be drawn by Canvas. The result is a command digest, not raster pixels.
script=script.replace('public enum Config {ARGB_8888}', 'public long ink=1L; public enum Config {ARGB_8888}')
script=script.replace('public void eraseColor(int n){}', 'public void eraseColor(int n){ink=1L;}')
script=script.replace('public Canvas(Bitmap b){}', """public final Bitmap bitmap; public Canvas(Bitmap b){bitmap=b;}
      public int save(){record(0);return 0;} public void restoreToCount(int k){record(1,k);}
      public void translate(float x,float y){record(2,x,y);} public void scale(float x,float y){record(3,x,y);}
      public void clipRect(float x,float y,float w,float h){record(4,x,y,w,h);}
      public void record(float... values){for(float x:values)bitmap.ink=bitmap.ink*31+Float.floatToRawIntBits(x);}
      """.replace('\n',' '))
script=script.replace('public static int inkWrites;', 'public static int inkWrites; public static long currentInk;')
script=script.replace('void texImage2D(Object... args){inkWrites++;}', 'void texImage2D(Object... args){inkWrites++;currentInk=((android.graphics.Bitmap)args[2]).ink;}')
script=script.replace('void texSubImage2D(Object... args){inkWrites++;}', 'void texSubImage2D(Object... args){inkWrites++;currentInk=((android.graphics.Bitmap)args[4]).ink;}')
script=script.replace('final class Main {', 'import android.graphics.Canvas; final class Main {')
script=script.replace('static class Hud { long last;', 'class Hud { long last; int[] deathLifeCenters=new int[6]; float W,H; PlayStatusPlacement cachedPlayStatus;')
script=script.replace('void drawNativeTransitionInk(android.graphics.Canvas c,GameViewport v,boolean b){} void postInvalidate(){}', """
      void drawCompletionOverlay(Canvas c,boolean b){c.record(20);}
      void drawOpeningOverlay(Canvas c){c.record(21);}
      void drawPlayPause(Canvas c,boolean b){
          PlayHudLayout.Key k=viewport.playHud.pause;c.record(22,k.x,k.y,k.w,k.h,k.scale);}
      void originalClock(Canvas c,int frame,float x,float y,float size,int shade){c.record(23,frame,x,y,size,shade);}
      void sprite(Canvas c,String id,int i,int j,float x,float y,float w,float h){c.record(24,i,j,x,y,w,h);}
      void drawNativeDeathScatter(Canvas c,int tick,float x,float y,float w,float h){c.record(25,tick,x,y,w,h);}
      void postInvalidate(){}
      HUD_METHODS_TOKEN
      """)
script=script.replace("    java('io.monazite.snakes.Main', main", """
    def hud_method(signal):
        start=actual.index('\\n        '+signal)+1
        return actual[start:actual.index('\\n        }',start)+10]
    main=main.replace('HUD_METHODS_TOKEN','\\n'.join(hud_method(q) for q in (
        'void drawNativeTransitionInk(', 'private void drawDeathOverlay(',
        'private void drawNativeDeathLives(', 'private void drawPlayClock(')))
    java('io.monazite.snakes.Main', main""")

exec(compile(script,str(source),'exec'))
