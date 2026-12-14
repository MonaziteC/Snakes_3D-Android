package io.monazite.snakes.tests;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import java.lang.reflect.*;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

/** Android-only, separate test APK. No modifications to the installed target's source. */
public final class TurnChainInstrumentation extends Instrumentation {
  private static final String TAG="SnakeTurnChain";
  private static final float DT=.046874f;
  private Activity target;
  private int serial;
  private String scenario="?";
  private long time;
  @Override public void onCreate(Bundle args){super.onCreate(args);start();}
  @Override public void onStart(){
    Bundle out=new Bundle(); int result=Activity.RESULT_CANCELED;
    try{
      Intent i=new Intent(Intent.ACTION_MAIN).setClassName("io.monazite.snakes","io.monazite.snakes.Main");
      i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
      target=startActivitySync(i);
      awaitViewport();
      ui(()->exercise());
      out.putString("stream","\nTURN_CHAIN_ANDROID_PASS\n");
      result=Activity.RESULT_OK;
    }catch(Throwable e){
      Log.e(TAG,"instrumented touch-chain failed",e);
      out.putString("stream","\nTURN_CHAIN_ANDROID_FAIL: "+e+"\n");
    }finally{
      if(target!=null)runOnMainSync(()->target.finish());
      finish(result,out);
    }
  }
  private void awaitViewport()throws Exception{
    long end=SystemClock.uptimeMillis()+12_000L;
    while(SystemClock.uptimeMillis()<end){
      final boolean[] ok={false};
      ui(()->{View v=(View)get(target,"hud");ok[0]=get(v,"viewport")!=null&&v.getWidth()>0&&v.isShown();});
      if(ok[0])return;
      SystemClock.sleep(25);
    }
    throw new IllegalStateException("existing Android HUD never laid out");
  }
  interface Job {void run() throws Exception;}
  private void ui(Job f)throws Exception{
    AtomicReference<Throwable> failure=new AtomicReference<>();
    runOnMainSync(()->{try{f.run();}catch(Throwable e){failure.set(e);}});
    if(failure.get()!=null)throw new Exception(failure.get());
  }
  private static Field field(Object o,String k)throws Exception{
    Class<?> c=o.getClass();
    while(c!=null)try{Field f=c.getDeclaredField(k);f.setAccessible(true);return f;}
      catch(NoSuchFieldException e){c=c.getSuperclass();}
    throw new NoSuchFieldException(k);
  }
  private static Object get(Object o,String k)throws Exception{return field(o,k).get(o);}
  private static void set(Object o,String k,Object v)throws Exception{field(o,k).set(o,v);}
  private static int num(Object o,String k)throws Exception{return field(o,k).getInt(o);}
  private static float fl(Object o,String k)throws Exception{return field(o,k).getFloat(o);}
  private static Object call(Object o,String n,Class<?>[] types,Object... a)throws Exception{
    Method m=o.getClass().getDeclaredMethod(n,types);m.setAccessible(true);return m.invoke(o,a);
  }
  private static final Class<?>[] VOID=new Class<?>[0], ONE={int.class}, TWO={int.class,int.class},
      TRIPLE={int.class,int.class,int.class}, ROUND={float.class,int.class,boolean.class};
  private static void need(boolean v,String why){if(!v)throw new AssertionError(why);}
  private Object game()throws Exception{return get(target,"game");}
  private void clockStop() throws Exception{call(target,"stopWorldClock",VOID);}
  private void advance(int tick,boolean full)throws Exception {
    Object g=game();
    call(g,full?"stepRound":"worldTick",full?ROUND:new Class<?>[]{float.class},
        full?new Object[]{DT,num(target,"camera"),true}:new Object[]{DT});
    Log.i(TAG,"case="+scenario+" WORLD tick="+tick+" "+state(g));
  }
  private Object open(String level)throws Exception{
    String[] order=(String[])get(target,"order");
    final int at=Arrays.asList(order).indexOf(level);
    need(at>=0,"test level not present: "+level);
    set(target,"practice",true); // avoid levels/scores writing profile preferences
    call(target,"open",ONE,at);clockStop();return game();
  }
  private String state(Object g)throws Exception{
    return "q="+num(g,"queue")+"/"+num(g,"queueOwner")+" q2="+num(g,"second")+"/"+num(g,"secondOwner")
        +" applied="+num(g,"turnEvents")+" requested="+num(g,"lastRelativeTurn")
        +" selected="+num(g,"lastTurnHeading")+" forced="+num(g,"forcedTurnEvents")
        +" reason="+num(g,"lastTurnSuppression")+" heading="+num(g,"heading")+" head="+num(g,"head")
        +" screen="+num(target,"screen");
  }
  private int id(){return ++serial;}
  private MotionEvent event(int action,int index,int[] ids,float[] ux,float[] uy,long down,int offset)throws Exception{
    View h=(View)get(target,"hud");
    Object viewport=get(h,"viewport");
    int[] origin=new int[2],decor=new int[2];
    h.getLocationOnScreen(origin);target.getWindow().getDecorView().getLocationOnScreen(decor);
    float fieldH=fl(viewport,"height")-108f,unit=fl(viewport,"unit");
    MotionEvent.PointerProperties[] p=new MotionEvent.PointerProperties[ids.length];
    MotionEvent.PointerCoords[] c=new MotionEvent.PointerCoords[ids.length];
    for(int j=0;j<ids.length;j++){
      p[j]=new MotionEvent.PointerProperties();p[j].id=ids[j];p[j].toolType=MotionEvent.TOOL_TYPE_FINGER;
      c[j]=new MotionEvent.PointerCoords();
      c[j].x=origin[0]+num(viewport,"left")+ux[j]*fl(viewport,"width")*unit;
      c[j].y=origin[1]+num(viewport,"top")+uy[j]*fieldH*unit;
      c[j].pressure=1;c[j].size=.05f;
    }
    MotionEvent e=MotionEvent.obtain(down,down+offset,action|(index<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),
        ids.length,p,c,0,0,1,1,0,0,InputDevice.SOURCE_TOUCHSCREEN,0);
    e.offsetLocation(-decor[0],-decor[1]);
    return e;
  }
  private void send(int action,int index,int[] ids,float[] x,float[] y,long down,int offset,String expected)
      throws Exception{
    MotionEvent e=event(action,index,ids,x,y,down,offset);
    try{
      long ev=e.getEventTime();String before=state(game());
      boolean handled=target.dispatchTouchEvent(e);
      Log.i(TAG,"case="+scenario+" id="+ids[index]+" token="+down+":"+ids[index]+" t="+ev
          +" action="+action+" routeExpected="+expected+" xy="+x[index]+","+y[index]
          +" handled="+handled+" BEFORE "+before+" AFTER "+state(game()));
      need(handled,"Activity did not handle test MotionEvent");
    }finally{e.recycle();}
    clockStop(); // All GAME ticks below are explicit; do not let Main Handler race the fixture.
  }
  private void sendOne(int kind,int id,float x,float y,long down,int offset,String expected)throws Exception{
    send(kind,0,new int[]{id},new float[]{x},new float[]{y},down,offset,expected);
  }
  private float x(int sign){return sign>0?.17f:.83f;}
  private long stamp(){return time+=200;}
  private boolean boolCall(Object g,String m,int p)throws Exception{return (Boolean)call(g,m,ONE,p);}
  private int intCall(Object g,String m,Class<?>[] sig,int... v)throws Exception{
    Object[] a=new Object[v.length];for(int i=0;i<v.length;i++)a[i]=v[i];
    return (Integer)call(g,m,sig,a);
  }
  private int next(Object g,int p,int h)throws Exception{return intCall(g,"next",TWO,p,h);}
  private boolean safe(Object g,int p)throws Exception{return !boolCall(g,"wall",p)&&!boolCall(g,"gap",p);}
  private void setBody(Object g,int cell,int heading)throws Exception{
    set(g,"head",cell); ((int[])get(g,"body"))[0]=cell;
    set(g,"length",1); set(g,"goal",1);set(g,"wait",false);set(g,"launching",false);
    set(g,"heading",heading);set(g,"currentQ",4096);set(g,"targetQ",4096);
    set(g,"frac",.85f);set(g,"invulnerable",3f);
    ((java.util.List<?>)get(g,"drops")).clear();((java.util.List<?>)get(g,"foes")).clear();
    call(target,"clearInput",VOID);
  }
  private int location(Object g)throws Exception{
    int n=num(g,"n");
    for(int z=2;z<n-2;z++)for(int x=2;x<n-2;x++){
      int p=intCall(g,"idx",TRIPLE,x,z,1),lp=next(g,p,2),rp=next(g,p,0);
      if(safe(g,p)&&safe(g,lp)&&safe(g,rp)&&safe(g,next(g,lp,1))&&safe(g,next(g,rp,1)))return p;
    }
    throw new AssertionError("missing symmetric L03 road");
  }
  private void exercise()throws Exception{
    time=Math.max(0,SystemClock.uptimeMillis()-10_000L);
    Object g=open("level-03");
    int p=location(g);
    for(int sign:new int[]{1,-1}){
      scenario="opening-reject-"+sign;
      long t=stamp();
      sendOne(MotionEvent.ACTION_DOWN,5,x(sign),.46f,t,0,"turn during opening must not queue");
      sendOne(MotionEvent.ACTION_UP,5,x(sign),.46f,t,8,"up");
      need(num(g,"queue")==0,"opening accepted a turn");
    }
    for(int k=1;k<=133;k++)call(g,"stepRound",ROUND,DT,num(target,"camera"),true);
    need(!(Boolean)get(g,"wait"),"ordinary intro failed to start automatically");
    for(int sign:new int[]{1,-1}){
      scenario="ordinary-120ms-"+sign;
      setBody(g,p,1);int applied=num(g,"turnEvents");long t=stamp();
      sendOne(MotionEvent.ACTION_DOWN,5,x(sign),.46f,t,0,"turn:"+sign);
      need(num(g,"queue")==sign&&num(g,"queueOwner")==5,"correct DOWN not queued");
      advance(1,false);
      sendOne(MotionEvent.ACTION_UP,5,x(sign),.46f,t,120,"up");
      need(num(g,"turnEvents")==applied+1&&num(g,"heading")==1+sign&&num(g,"head")==next(g,p,1+sign),"wrong committed direction");
      scenario="later-stream-cancel-previous-tap-"+sign;
      setBody(g,p,1);applied=num(g,"turnEvents");t=stamp();
      sendOne(MotionEvent.ACTION_DOWN,5,x(sign),.46f,t,0,"first legitimate tap");
      sendOne(MotionEvent.ACTION_UP,5,x(sign),.46f,t,20,"finished first stream");
      long newer=t+25;
      sendOne(MotionEvent.ACTION_DOWN,5,x(-sign),.46f,newer,0,"reused pointer ID, another stream");
      sendOne(MotionEvent.ACTION_CANCEL,5,x(-sign),.46f,newer,3,"cancel only the unfinished second stream");
      need(num(g,"queue")==sign&&num(g,"queueOwner")==5&&num(g,"second")==0,
          "later-stream CANCEL erased previously finished tap");
      advance(1,false);
      need(num(g,"turnEvents")==applied+1&&num(g,"heading")==1+sign,"retained tap did not turn");
      scenario="cancel-before-world-"+sign;
      setBody(g,p,1);applied=num(g,"turnEvents");t=stamp();
      sendOne(MotionEvent.ACTION_DOWN,6,x(sign),.46f,t,0,"turn");
      sendOne(MotionEvent.ACTION_CANCEL,6,x(sign),.46f,t,3,"cancellation");
      need(num(g,"queue")==0,"cancel did not flush pending touch");
      advance(1,false);need(num(g,"turnEvents")==applied,"cancelled token applied");
      scenario="edge-inset-and-lower-"+sign;
      setBody(g,p,1);t=stamp();
      float edge=sign>0?-.005f:1.005f;
      sendOne(MotionEvent.ACTION_DOWN,6,edge,.46f,t,0,"outside safe x");
      sendOne(MotionEvent.ACTION_UP,6,edge,.46f,t,3,"up");
      need(num(g,"queue")==0,"outside safe region queued turn");
      t=stamp();
      sendOne(MotionEvent.ACTION_DOWN,6,x(sign),.86f,t,0,"speed band, not turn");
      sendOne(MotionEvent.ACTION_UP,6,x(sign),.86f,t,3,"up");
      need(num(g,"queue")==0,"speed band queued turn");
      scenario="rapid-two-pointers-and-replacement-"+sign;
      setBody(g,p,1);applied=num(g,"turnEvents");t=stamp();
      sendOne(MotionEvent.ACTION_DOWN,8,x(sign),.46f,t,0,"queue 1");
      int[] both={8,12};float[] xx={x(sign),x(-sign)}, yy={.46f,.46f};
      send(MotionEvent.ACTION_POINTER_DOWN,1,both,xx,yy,t,3,"queue 2");
      send(MotionEvent.ACTION_POINTER_UP,1,both,xx,yy,t,8,"release pointer 12, queue preserved");
      need(num(g,"second")==-sign&&num(g,"secondOwner")==12,"second pointer was dropped");
      int[] repl={8,13};
      send(MotionEvent.ACTION_POINTER_DOWN,1,repl,new float[]{x(sign),x(sign)},yy,t,12,"replace second item");
      need(num(g,"second")==sign&&num(g,"secondOwner")==13,"two-slot replacement changed");
      send(MotionEvent.ACTION_POINTER_UP,1,repl,new float[]{x(sign),x(sign)},yy,t,15,"quick release");
      sendOne(MotionEvent.ACTION_UP,8,x(sign),.46f,t,18,"quick release");
      advance(1,false);
      need(num(g,"turnEvents")==applied+1&&num(g,"queueOwner")==13,"first token did not commit in FIFO");
      scenario="wall-after-accepted-"+sign;
      int cell=intCall(g,"idx",TRIPLE,2,4,1);
      setBody(g,cell,sign>0?3:1);applied=num(g,"turnEvents");t=stamp();
      sendOne(MotionEvent.ACTION_DOWN,9,x(sign),.46f,t,0,"turn into real hard wall");
      sendOne(MotionEvent.ACTION_UP,9,x(sign),.46f,t,3,"short tap");
      advance(1,false);
      need(num(g,"turnEvents")==applied+1&&num(g,"lastTurnHeading")==0&&num(g,"heading")==1,"wall replacement not distinguished");
    }
    scenario="play-to-pause";
    setBody(g,p,1);long t=stamp();
    sendOne(MotionEvent.ACTION_DOWN,9,.17f,.46f,t,0,"turn pending");
    sendOne(MotionEvent.ACTION_UP,9,.17f,.46f,t,3,"up");
    target.onBackPressed();need(num(g,"queue")==0,"pause did not flush queue");
    Log.i(TAG,"case="+scenario+" PAUSE flush "+state(g));
    for(int sign:new int[]{1,-1})forceHoleAndApron(sign);
  }

  private void forceHoleAndApron(int sign)throws Exception{
    for(String name:new String[]{"level-27","level-20"}){
      Object g=open(name);
      for(int k=1;k<=133;k++)call(g,"stepRound",ROUND,DT,num(target,"camera"),true);
      int n=num(g,"n"),dirs=num(g,"dirs"),from=-1,heading=-1;
      boolean hole=name.equals("level-27");
      for(int d=0;d<dirs&&from<0;d++)for(int z=-1;z<=n&&from<0;z++)for(int x=-1;x<=n&&from<0;x++){
        if(hole&&(x<0||z<0||x>=n||z>=n))continue;
        int q=intCall(g,hole?"idx":"coordinate",TRIPLE,x,z,1);
        if(hole){if(safe(g,q)&&boolCall(g,"gap",next(g,q,d))){from=q;heading=d;}}
        else if(!boolCall(g,"onMap",q)){
          int v=intCall(g,"edgeProjectedNext",TRIPLE,q,d,d);
          if(intCall(g,"face",ONE,v)==0&&!boolCall(g,"wall",v)){from=q;heading=d;}
        }
      }
      need(from>=0,"missing forced fixture "+name);
      setBody(g,from,heading);
      if(hole){call(g,"move",VOID);need(boolCall(g,"gap",num(g,"head")),"did not enter hole");}
      scenario=(hole?"forced-hole-":"forced-apron-")+sign;
      set(g,"frac",.85f);set(g,"currentQ",4096);set(g,"targetQ",4096);
      long t=stamp();sendOne(MotionEvent.ACTION_DOWN,10,x(sign),.46f,t,0,"turn before forced transition");
      sendOne(MotionEvent.ACTION_UP,10,x(sign),.46f,t,4,"short up");
      need(num(g,"queueOwner")==10,"forced test needs an accepted, queued touch");
      int count=num(g,"turnEvents"),forced=num(g,"forcedTurnEvents");
      advance(1,false);
      need(num(g,"turnEvents")==count&&num(g,"forcedTurnEvents")==forced+1
          &&num(g,"lastTurnSuppression")== (hole?1:2)
          &&intCall(g,"face",ONE,num(g,"head"))==0,"forced transition was not separated from tap");
    }
  }
}
