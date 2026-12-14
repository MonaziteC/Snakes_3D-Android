package io.monazite.snakes.deathtest;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicReference;

/** Local disposable-device coverage. This class is never linked into the game APK. */
public final class DeathInstrumentation extends Instrumentation {
  private static final String TAG="SnakesDeathTest";
  private static final String APP="io.monazite.snakes";
  private boolean capture, overlayOnly;
  private int overlayPhase=3;
  private int waitMs=180000;

  @Override public void onCreate(Bundle args) {
    super.onCreate(args);
    if(args!=null){
      capture="true".equals(args.getString("screens"));
      overlayOnly="true".equals(args.getString("overlay"));
      String phase=args.getString("overlay_phase");
      if("4".equals(phase)){overlayOnly=true;overlayPhase=4;}
      else if("3".equals(phase)){overlayOnly=true;overlayPhase=3;}
      capture|=overlayOnly;
      String s=args.getString("wait_ms");
      if(s!=null)waitMs=Math.max(15000,Integer.parseInt(s));
    }
    start();
  }
  interface Op<T>{T run() throws Exception;}
  interface Gate{boolean accept(State s);}
  private <T>T onUi(Op<T> op)throws Exception{
    AtomicReference<T> value=new AtomicReference<>();
    AtomicReference<Throwable> fail=new AtomicReference<>();
    runOnMainSync(()->{try{value.set(op.run());}catch(Throwable e){fail.set(e);}});
    if(fail.get()!=null)throw new IllegalStateException("UI fixture",fail.get());
    return value.get();
  }
  private static Field field(Object t,String n)throws Exception{
    Field f=t.getClass().getDeclaredField(n);f.setAccessible(true);return f;
  }
  private static Object get(Object t,String n)throws Exception{return field(t,n).get(t);}
  private static int integer(Object t,String n)throws Exception{return field(t,n).getInt(t);}
  private static boolean flag(Object t,String n)throws Exception{return field(t,n).getBoolean(t);}
  private static float real(Object t,String n)throws Exception{return field(t,n).getFloat(t);}
  private static void set(Object t,String n,Object v)throws Exception{field(t,n).set(t,v);}
  private static Object call(Object t,String n,Class<?>[] types,Object... p)throws Exception{
    Method f=t.getClass().getDeclaredMethod(n,types);f.setAccessible(true);return f.invoke(t,p);
  }
  private static void need(boolean ok,String why){if(!ok)throw new AssertionError(why);}

  private static final class State {
    int screen,units,lives,death,respawn=-1,phase=-1,frame,ticks,head,spawn,limit;
    boolean wait,opening;
    float time;
    @Override public String toString(){return "screen="+screen+" head="+head+" spawn="+spawn
        +" units="+units+" lives="+lives+" dying="+death+" respawn="+respawn+" phase="+phase
        +" intro="+frame+" opening="+opening+" wait="+wait+" ticks="+ticks+" clock="+time+"/"+limit;}
  }
  private State state(Activity act)throws Exception{
    return onUi(()->{
      Object g=get(act,"game"),c=get(g,"runtimeCamera"),d=get(g,"death"),r=get(g,"respawn");
      State s=new State();
      s.screen=integer(act,"screen");s.units=integer(g,"units");s.lives=integer(g,"lives");
      s.head=integer(g,"head");s.spawn=integer(g,"spawn");s.ticks=integer(g,"ticks");
      s.time=real(g,"time");s.limit=integer(g,"limit");s.wait=flag(g,"wait");
      s.death=integer(d,"state");
      if(r!=null){s.respawn=integer(r,"state");s.phase=integer(r,"phase");}
      if(c!=null){
        s.opening=(Boolean)call(c,"opening",new Class<?>[0]);
        s.frame=(Integer)call(c,"introTick",new Class<?>[0]);
      }
      return s;
    });
  }
  private State await(Activity a,String phase,Gate gate)throws Exception{
    long deadline=SystemClock.elapsedRealtime()+waitMs;
    State s;
    do{
      s=state(a);
      if(gate.accept(s)){Log.i(TAG,phase+" "+s);return s;}
      SystemClock.sleep(22);
    }while(SystemClock.elapsedRealtime()<deadline);
    throw new AssertionError("timeout "+phase+" last="+s);
  }
  private void shot(Activity a,String name)throws Exception{
    if(!capture||(overlayOnly&&!name.equals("03a-state10-life-phase"+overlayPhase)))return;
    State before=state(a);
    Bitmap im=getUiAutomation().takeScreenshot();
    need(im!=null,"Android did not return screenshot");
    File dir=getTargetContext().getExternalFilesDir("instrumentation");
    need(dir!=null&&(dir.isDirectory()||dir.mkdirs()),"screenshot output directory");
    try(FileOutputStream stream=new FileOutputStream(new File(dir,name+".png"))){
      need(im.compress(Bitmap.CompressFormat.PNG,100,stream),"PNG write "+name);
    }finally{im.recycle();}
    State after=state(a);
    Log.i(TAG,"image "+name+" before="+before+" after="+after);
    if(overlayOnly)need(before.respawn==10&&before.phase==overlayPhase&&after.respawn==10&&after.phase==overlayPhase,
        "phase"+overlayPhase+" image inconclusive: emulator left native phase during capture");
  }

  private int primeWall(Activity a,int units,int lives)throws Exception{
    return onUi(()->{
      String[] order=(String[])get(a,"order");
      int index=-1;
      for(int i=0;i<order.length;i++)if("level-03".equals(order[i]))index=i;
      need(index>=0,"find original level-03");
      call(a,"open",new Class<?>[]{int.class},index);
      Object g=get(a,"game");
      int area=integer(g,"area"),dirs=integer(g,"dirs");
      for(int p=area;p<2*area;p++){
        if((Integer)call(g,"tile",new Class<?>[]{int.class},p)!=-1
            ||(Boolean)call(g,"wall",new Class<?>[]{int.class},p)
            ||(Boolean)call(g,"gap",new Class<?>[]{int.class},p))continue;
        for(int h=0;h<dirs;h++){
          int dest=(Integer)call(g,"next",new Class<?>[]{int.class,int.class},p,h);
          if(!(Boolean)call(g,"solid",new Class<?>[]{int.class},dest))continue;
          set(g,"head",p);((int[])get(g,"body"))[0]=p;
          set(g,"heading",h);set(g,"angle",(float)(2*Math.PI*h/dirs));
          set(g,"length",1);set(g,"goal",Math.max(1,(units+3)/4));set(g,"frac",1f);
          set(g,"units",units);set(g,"energy",(float)units);set(g,"invulnerable",0f);set(g,"lives",lives);
          return p;
        }
      }
      throw new AssertionError("no regular hard-wall fixture");
    });
  }

  @Override public void onStart(){
    Bundle result=new Bundle();
    Activity a=null;
    try{
      Intent i=new Intent(Intent.ACTION_MAIN).setClassName(APP,APP+".Main").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
      a=startActivitySync(i);
      primeWall(a,15,3);
      await(a,"hard-wall nonfatal",s->!s.opening&&!s.wait&&s.ticks>0&&s.units==4&&s.lives==3&&s.death==0);
      shot(a,"01-hard-wall-nonfatal");

      final int lethal=primeWall(a,4,3);
      await(a,"death explosion",s->s.death==2&&s.lives==3&&s.head==lethal);
      shot(a,"02-explosion-before-debit");
      await(a,"death state10",s->s.respawn==10&&s.lives==2&&s.head==lethal);
      shot(a,"03-state10");
      if(overlayOnly){
        await(a,"state10 life overlay phase"+overlayPhase,s->s.respawn==10&&s.phase==overlayPhase&&s.lives==2);
        shot(a,"03a-state10-life-phase"+overlayPhase);
      }
      await(a,"new respawn opening",s->s.respawn==5&&s.opening&&s.frame>0&&s.frame<115&&s.head==s.spawn
          &&s.lives==2&&s.ticks==0&&s.time==s.limit);
      shot(a,"04-respawn-opening");
      await(a,"auto resumed",s->s.screen==1&&s.respawn==-1&&!s.opening&&!s.wait&&s.ticks>0&&s.time<s.limit&&s.lives==2);
      shot(a,"05-auto-active");
      
      primeWall(a,4,1);
      await(a,"last life state10",s->s.respawn==10&&s.lives==0&&s.screen==1);
      shot(a,"06-last-life-state10");
      await(a,"last life result",s->s.screen==9&&s.respawn==-1&&!s.opening&&s.lives==0);
      shot(a,"07-last-life-result");
      result.putString("stream","\nSNAKES_ANDROID_DEATH_PASS\n");
      finish(Activity.RESULT_OK,result);
    }catch(Throwable t){
      Log.e(TAG,"test failed",t);
      result.putString("stream","\nSNAKES_ANDROID_DEATH_FAIL: "+t+"\n");
      finish(Activity.RESULT_CANCELED,result);
    }
  }
}
