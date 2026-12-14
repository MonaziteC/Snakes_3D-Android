import pathlib,tempfile,subprocess,re,sys
base=pathlib.Path(__file__).resolve().parents[2]
s=(base/'src/io/monazite/snakes/Main.java').read_text()
def part(sig):
 a=s.index(sig); pos=s.index('{',a); depth=1
 for i in range(pos+1,len(s)):
  depth+=(s[i]=='{')-(s[i]=='}')
  if not depth:return s[a:i+1]
 raise ValueError(sig)
a='\n'.join(part(k) for k in ('@Override public boolean dispatchTouchEvent(MotionEvent event)','private void playPress(','private void applyHolds(','private void releaseInput('))
b='\n'.join(part(k) for k in ('final class PlayTouch','void activateSideHold(','void startPlayTouch(','final class MenuTouch','public boolean onTouchEvent(MotionEvent e)'))
src="""package io.monazite.snakes;
import java.util.*;
class Base {public boolean dispatchTouchEvent(MotionEvent e){throw new AssertionError("window missed PLAY");}}
class RectF {float l,t,r,b;RectF(float a,float y,float c,float d){l=a;t=y;r=c;b=d;}RectF(RectF a){this(a.l,a.t,a.r,a.b);}boolean contains(float x,float y){return x>=l&&x<r&&y>=t&&y<b;}}
class MotionEvent {
 static final int ACTION_DOWN=0,ACTION_UP=1,ACTION_MOVE=2,ACTION_CANCEL=3,ACTION_POINTER_DOWN=5,ACTION_POINTER_UP=6;
 int kind,idx; long ms; int[] ids; float[] x,y; float windowX,windowY;
 MotionEvent(int k,int i,long m,int[] id,float[] x0,float[] y0){kind=k;idx=i;ms=m;ids=id;x=x0;y=y0;}
 static MotionEvent obtain(MotionEvent a){var n=new MotionEvent(a.kind,a.idx,a.ms,a.ids,a.x.clone(),a.y.clone());n.windowX=a.windowX;n.windowY=a.windowY;return n;}
 int getActionMasked(){return kind;}int getActionIndex(){return idx;}int getPointerId(int i){return ids[i];}
 int getPointerCount(){return ids.length;}long getEventTime(){return ms;}
 float getX(){return x[0];}float getY(){return y[0];}float getRawX(){return x[0]+windowX;}float getRawY(){return y[0]+windowY;}
 float getX(int i){return x[i];}float getY(int i){return y[i];}
 void offsetLocation(float a,float b){for(int i=0;i<x.length;i++){x[i]+=a;y[i]+=b;}}void recycle(){}
}
class Main extends Base {
 static class android{static class view{static class HapticFeedbackConstants{static int CLOCK_TICK;}}}
 static final int PLAY=1;int screen=PLAY;boolean playTouchStream,renderProbe;int[] hudScreenOrigin=new int[2];
 Game game;final Hud hud=new Hud();final TouchControls controls=new TouchControls();
 ArrayList<String> trace=new ArrayList<>();
 void sound(String s){}void syncWorldClock(){}void cyclePlayCamera(){}void pauseGame(){throw new AssertionError("unexpected pause");}
"""+a+"""
 class Hud {
  GameViewport viewport;float W,H;int layoutScreen=PLAY;boolean keyFocus;long last;
  ArrayList<RectF> bounds=new ArrayList<>();ArrayList<Runnable> actions=new ArrayList<>();ArrayList<TouchControls.Action> playBindings=new ArrayList<>();
  HashMap<Integer,MenuTouch> menuTouches=new HashMap<>();HashMap<Integer,PlayTouch> playTouches=new HashMap<>();
  int originX=15,originY=33;ArrayList<Runnable> pending=new ArrayList<>();
  int getWidth(){return viewport.pixelWidth;}boolean isShown(){return true;}
  void getLocationOnScreen(int[] a){a[0]=originX;a[1]=originY;}
  boolean dispatchTouchEvent(MotionEvent e){return onTouchEvent(e);}
  void invalidate(){}boolean performClick(){return true;}boolean performHapticFeedback(int n){return true;}
  void postDelayed(Runnable r,long t){pending.add(r);}
  void probeRoute(String ph,int i,TouchControls.Action v,float x,float y){trace.add(ph+":"+i+":"+v);}
"""+b+"""
 }
}
"""
with tempfile.TemporaryDirectory(prefix='snakes-serial-route-') as td:
 p=pathlib.Path(td);(p/'Main.java').write_text(src)
 app=str(base/'build/classes')
 tests=(base/'tests/OriginalTurnRouteTraceTest.java')
 (p/'WindowSerialTest.java').write_text((base/'verification/input-corners/WindowSerialTest.java').read_text())
 j=['java','-m','jdk.compiler/com.sun.tools.javac.Main']
 extra=[]
 serial='io.monazite.snakes.WindowSerialTest'
 args=[]
 if '--repeat' in sys.argv or '--legacy-two-slots' in sys.argv:
  extra=[str(base/'verification/input-corners/RepeatedSideTest.java')]
  serial='io.monazite.snakes.RepeatedSideTest'
  if '--legacy-two-slots' in sys.argv:args=['old']
 subprocess.run(j+['-cp',app,'-d',td,str(p/'Main.java'),str(p/'WindowSerialTest.java'),str(tests)]+extra,check=True)
 subprocess.run(['java','-Xmx256m','-ea','-cp',td+':'+app,serial]+args,cwd=base,check=True)
