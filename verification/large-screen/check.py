"""Compile the Android app, then test its real layout/routing methods with host View/Canvas stubs."""
import os
import pathlib
import subprocess
import tempfile

root=pathlib.Path(__file__).resolve().parents[2]
app=root/'src/io/monazite/snakes'
sdk=pathlib.Path(os.environ.get('ANDROID_HOME') or os.environ['ANDROID_SDK_ROOT'])
jar=sdk/'platforms/android-35/android.jar'
java=['java','-m','jdk.compiler/com.sun.tools.javac.Main']
src=(app/'Main.java').read_text()
def method(sig,src=src):
    start=src.index(sig)
    brace=src.index('{',start)
    depth=1
    for end in range(brace+1,len(src)):
        depth+=(src[end]=='{')-(src[end]=='}')
        if depth==0:return src[start:end+1]
    raise AssertionError(sig)
methods=['void bind(float f,','private void bindPlayKey(','private void drawVirtualPadKey(',
         'private void drawVirtualPad(Canvas canvas)','private void drawPlayPause(Canvas canvas,boolean',
         'private void drawPlaySystemButton(','void startVirtualPadTouch(',
         'private OpeningHudPlacement openingPlacement(','private void drawCompletionOverlay(Canvas canvas, boolean',
         'private void drawDeathOverlay(','private void drawPlayClock(','private void drawPlayStatus(',
         'void drawNativeTransitionInk(']
with tempfile.TemporaryDirectory(prefix='snakes-wide-') as scratch:
    tmp=pathlib.Path(scratch)
    classes=tmp/'classes'
    classes.mkdir()
    subprocess.run(java+['-encoding','UTF-8','-source','8','-target','8','-cp',str(jar),
         '-d',str(classes),*map(str,app.glob('*.java'))],check=True,cwd=root)
    palette=(app/'SisTransitionPalette.java').read_text()
    clock=method('static int playClockFrame(',palette).replace('Game game','Main.GameStub game')
    core=tmp/'Main.java'
    core.write_text('''package io.monazite.snakes;
        import java.util.*;
        class Canvas {
          ArrayList<float[]> rects=new ArrayList<>(),clocks=new ArrayList<>(),bars=new ArrayList<>();
          ArrayList<float[]> transforms=new ArrayList<>();
          float x,y,s=1;
          int save(){transforms.add(new float[]{x,y,s});return transforms.size();}
          void restoreToCount(int n){while(transforms.size()>=n){
            float[] v=transforms.remove(transforms.size()-1);x=v[0];y=v[1];s=v[2];}}
          void clipRect(float l,float t,float r,float b){}
          void translate(float xx,float yy){x+=xx*s;y+=yy*s;} void scale(float a,float b){s*=a;}
          void drawRoundRect(float l,float t,float r,float b,float rx,float ry,Paint p) {
            rects.add(new float[]{x+l*s,y+t*s,x+r*s,y+b*s});
          }
        }
        class Paint {
          enum Style{FILL,STROKE} enum Align{CENTER}
          void setTypeface(Object o){} void setTextAlign(Align a){} void setStyle(Style st){}
          void setColor(int c){} void setStrokeWidth(float w){}
        }
        class RectF {
          final float l,t,r,b;
          RectF(float l,float t,float r,float b){this.l=l;this.t=t;this.r=r;this.b=b;}
          boolean contains(float x,float y){return x>=l&&x<r&&y>=t&&y<b;}
        }
        class SisTransitionPalette {
          ''' + clock + '''
          static boolean deathActive(Main.GameStub g){return g.respawn!=null;}
        }
        class Main {
          static final int PLAY=1,PAUSE=3,SELECT=4,OPTIONS=5,HELP=6,OVER=9,LANG=10;
          static int min(int a,int b){return Math.min(a,b);} static int max(int a,int b){return Math.max(a,b);}
          static double ceil(double x){return Math.ceil(x);}
          String t(int id){return "";}
          final Hud hud=new Hud();
          final TouchControls controls=new TouchControls();
          final GameStub game=new GameStub();
          static class GameStub {
            boolean bonus;
            float time=45f,limit=60f,visualClock;
            int power,units=32,fuel=100;
            OrdinaryCompletionSequence completionScene;
            OriginalRespawnTimeline respawn;
            boolean dying(){return respawn!=null;}
          }
          TouchControls.Action pressed,swiped;
          void playPress(int pointer,TouchControls.Action a){pressed=a;}
          void playSwipeRelease(int pointer,TouchControls.Action a){swiped=a;}
          class Hud {
            GameViewport viewport;
            float W,H;
            OpeningHudPlacement cachedOpeningPlacement;
            final int white=-1;
            final Effects recoveredEffects=new Effects();
            class Effects {void drawMultiplier(GameStub g,Canvas c,float w,float h){}}
            final Vectors hudVectors=new Vectors();
            class Vectors {
              void remainingLabel(Canvas c,int n,float x,float y,float w,int color){}
              void shieldWindow(Canvas c,float x,float y,float s){}
            }
            boolean livePlayStatus(){return true;}
            void originalClock(Canvas c,int frame,float l,float t,float extent,int shade){
              c.clocks.add(new float[]{c.x+l*c.s,c.y+t*c.s,extent*c.s,frame});
            }
            void sprite(Canvas c,String name,int frame,int count,float l,float t,float w,float h){
              if(name.equals("boost"))c.bars.add(new float[]{l,t,w,h});
            }
            void completionTitle(Canvas c,String text,int y,int shade){}
            void completionDigits(Canvas c,int score,float x,float y,int n,float w,int shade){}
            void timeDigits(Canvas c,int seconds,int shade){}
            void openingSprite(Canvas c,String sprite,int frame,int count,float x,float y,float w,float h,int shade){}
            void drawNativeDeathLives(Canvas c){}
            void drawOpeningOverlay(Canvas c){}
            void drawStatus(Canvas c,boolean pad){drawPlayStatus(c,pad?viewport.playHud.padStatus:viewport.playHud.status);}
            final Paint virtualPadInk=new Paint();
            final Object titleFace=new Object();
            final List<TouchControls.Action> playBindings=new ArrayList<>();
            final List<RectF> bounds=new ArrayList<>();
            final List<Runnable> actions=new ArrayList<>();
            final Map<Integer,PlayTouch> playTouches=new HashMap<>();
            void drawVirtualPadIcon(Canvas c,float x,float y,TouchControls.Action a,Paint p,float s){}
            void buttonInk(Canvas c,String glyph,float x,float y,float w,float h,boolean a,boolean b){
              c.drawRoundRect(x,y,x+w,y+h,0,0,virtualPadInk);
            }
            class PlayTouch {
              final TouchControls.Action action;
              RectF virtualBounds;
              PlayTouch(TouchControls.Action a,float x,float y,long ms,TouchControls.Action turn){action=a;}
            }
            void drawPad(Canvas c){drawVirtualPad(c);}
            void drawPause(Canvas c,boolean bind){drawPlayPause(c,bind);}
        '''+'\n'.join(map(method,methods))+'}}')
    test=pathlib.Path(__file__).with_name('WideViewportTest.java')
    subprocess.run(java+['-cp',str(classes),'-d',str(tmp),str(core),str(test)],check=True,cwd=root)
    subprocess.run(['java','-cp',str(tmp)+os.pathsep+str(classes),'-ea',
                    'io.monazite.snakes.WideViewportTest'],check=True,cwd=root)
