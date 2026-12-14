package io.monazite.snakes;
import android.app.*;import android.graphics.*;import android.view.*;import android.content.*;import android.os.*;
import java.io.*;import java.util.concurrent.*;
public class Check extends Instrumentation {
 Main a;Main.Hud h;File dir;Bitmap out,base;
 Throwable problem;int seen=0,keyCount;
 @Override public void onCreate(Bundle b){super.onCreate(b);start();}
 void note(String s){Bundle b=new Bundle();b.putString("result",s);sendStatus(1,b);}
 void assertTrue(boolean b,String why){if(!b)throw new AssertionError(why);}
 void action(final int tap,final int expected){
  runOnMainSync(new Runnable(){public void run(){
   try{
    if(tap==-5){a.prefs.edit().putBoolean("skipLogo",false).apply();a.hud.sisMenu=null;}
    if(tap==-6){
        java.lang.reflect.Field stamp=SisMenu.class.getDeclaredField("launched");
        stamp.setAccessible(true);stamp.setLong(h.sisMenu,SystemClock.elapsedRealtimeNanos()-1100000000L);
        java.lang.reflect.Field flag=SisMenu.class.getDeclaredField("splash");
        flag.setAccessible(true);flag.setBoolean(h.sisMenu,true);
    }
    if(tap>=0){
     RectF r=h.bounds.get(tap);
     float x=r.centerX()*h.unit+h.viewport.left,y=r.centerY()*h.unit+h.viewport.top;
     long t=SystemClock.uptimeMillis();
     for(int phase=0;phase<2;phase++){
      MotionEvent e=MotionEvent.obtain(t,t+phase*30,phase,x,y,0);
      h.onTouchEvent(e);e.recycle();
     }
    }else if(tap==-2)a.onBackPressed();
    else if(tap==-3)a.screen=expected; // render-only fixture
    else if(tap==-4){a.menu();a.hud.sisMenu=null;} // rebuild with saved launch option

    assertTrue(a.screen==expected,"tap "+tap+" screen="+a.screen+" wanted "+expected);
    Bitmap image=Bitmap.createBitmap(h.getWidth(),h.getHeight(),Bitmap.Config.ARGB_8888);
    Canvas c=new Canvas(image);
    if(base!=null)c.drawBitmap(base,0,0,null);
    h.draw(c);out=image;keyCount=h.actions.size();
    assertTrue(!h.actions.isEmpty()&&h.actions.size()==h.bounds.size(),"missing actions");
    for(int i=0;i<h.bounds.size();i++){
     RectF r=h.bounds.get(i);
     assertTrue(r.left>=-0.1f&&r.right<=h.W+.1f&&r.top>=0&&r.bottom<=h.H,"offscreen "+r);
     for(int j=0;j<i;j++)assertTrue(!RectF.intersects(r,h.bounds.get(j)),"overlap "+i+" "+j);
    }
   }catch(Throwable e){problem=e;}
  }});
  if(problem!=null)throw new RuntimeException(problem);
 }
 void shot(int tap,int screen,String name)throws Exception{
  base=null;
  action(tap,screen);
  if(screen==4||screen==2){
   Thread.sleep(2400);
   final CountDownLatch latch=new CountDownLatch(1);
   final int[] code={-1};
   base=Bitmap.createBitmap(h.getWidth(),h.getHeight(),Bitmap.Config.ARGB_8888);
   PixelCopy.request(a.gl,base,new PixelCopy.OnPixelCopyFinishedListener(){public void onPixelCopyFinished(int n){code[0]=n;latch.countDown();}},new Handler(Looper.getMainLooper()));
   latch.await(10,TimeUnit.SECONDS);note("GL "+code[0]+" selection="+a.selection);assertTrue(code[0]==0,"GL readback");
   action(-1,screen);
  }
  if(name!=null){
   FileOutputStream o=new FileOutputStream(new File(dir,name+".png"));
   out.compress(Bitmap.CompressFormat.PNG,100,o);o.close();
   note(name+" keys="+keyCount+" page="+a.page);
  }
  seen++;
 }
 @Override public void onStart(){
   Bundle b=new Bundle();
   try{
    Intent i=new Intent().setClassName("io.monazite.snakes","io.monazite.snakes.Main").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    a=(Main)startActivitySync(i);h=a.hud;
    dir=new File(a.getFilesDir(),"screens");dir.mkdirs();
    for(int n=0;n<60&&h.getWidth()<=0;n++) Thread.sleep(300);
    final Throwable[] vectorFailure={null};
    runOnMainSync(()->{
      try{
        int count=0;
        String[] keys={"mainlogo","mastlogo","life","health_normal","boost","clock","evolver_bar-empty","evolver_bar-full","shield","tunnel","tele","bigfatnumbers"};
        int[] totals={1,1,1,65,52,9,1,1,12,12,12,10};
        for(int j=0;j<keys.length;j++){
          int k=totals[j];
          for(int f=0;f<k;f++){
            Picture picture=SisVectorHud.frame(keys[j],f,k);
            assertTrue(picture!=null&&picture.getWidth()>0&&picture.getHeight()>0,"invalid "+keys[j]+"#"+f);
            count++;
          }
          assertTrue(SisVectorHud.frame(keys[j],k,k)==null,"range fallback "+keys[j]);
        }
        assertTrue(count==177&&SisVectorHud.frame("unknown",0,1)==null,"registry or fallback");
        Picture p=SisVectorHud.frame("clock",4,9);
        Paint tint=new Paint();RectF bounds=new RectF(0,0,72,72);
        Bitmap bright=Bitmap.createBitmap(72,72,Bitmap.Config.ARGB_8888);
        Bitmap dim=Bitmap.createBitmap(72,72,Bitmap.Config.ARGB_8888);
        SisVectorHud.drawPicture(new Canvas(bright),p,bounds,tint);
        tint.setColorFilter(new LightingColorFilter(0x555555,0));
        SisVectorHud.drawPicture(new Canvas(dim),p,bounds,tint);
        boolean darker=false;
        for(int y=0;y<72;y++)for(int x=0;x<72;x++){
          int u=bright.getPixel(x,y),v=dim.getPixel(x,y);
          if(Color.alpha(u)==255&&Color.red(u)>=120){assertTrue(Color.red(v)<Color.red(u),"native dimming ignored");darker=true;}
        }
        assertTrue(darker,"empty vector for clock");
      }catch(Throwable e){vectorFailure[0]=e;}
    });
    if(vectorFailure[0]!=null)throw new RuntimeException(vectorFailure[0]);
    note("VECTOR_FRAMES_177_DARKENING_AND_FALLBACK_PASS");
    shot(-5,0,"launch");assertTrue(keyCount==1,"logo");
    shot(-6,0,"gameLogo");assertTrue(keyCount==1,"game logo");
    Thread.sleep(1700);
    shot(-1,0,"home");shot(0,0,"start");shot(1,4,"select");shot(2,4,"selectNext");
    assertTrue(a.selection==1,"next level");shot(0,4,null);assertTrue(a.selection==0,"prev level");
    shot(3,0,"afterSelect");shot(-2,0,null);
    shot(2,5,"options");shot(0,5,"controls");
    shot(0,5,"skipOn");assertTrue(a.prefs.getBoolean("skipLogo",false),"skip did not persist");
    shot(-4,0,"skipped");assertTrue(keyCount==6,"skip on");
    shot(2,5,null);shot(0,5,null);shot(0,5,null);
    assertTrue(!a.prefs.getBoolean("skipLogo",false),"skip off");shot(-2,5,null);
    shot(1,5,"sound");shot(0,5,null);shot(0,5,null);shot(3,5,null);
    shot(2,12,"language");shot(-2,5,null);shot(3,5,"data");shot(0,5,"confirm");
    shot(0,5,null);shot(-2,5,null);shot(4,11,"staff");shot(-2,5,null);shot(5,0,null);
    shot(1,7,"scores");shot(0,0,null);shot(3,6,"help");shot(1,6,"help2");shot(2,0,null);
    shot(4,11,"copyright");shot(1,11,"credits");shot(2,0,null);shot(5,0,"exit");shot(0,0,null);
    shot(0,0,null);shot(0,2,"tutorial");
    note("Fixtures from here: PAUSE, COMPLETE, OVER, END");
    shot(-3,3,"pause");shot(2,5,"pauseOptions");shot(-2,3,null);
    shot(1,6,null);shot(-2,3,null);
    shot(-3,8,"complete");shot(-3,9,"over");shot(-3,10,"end");
    b.putString("result","PASS "+seen);finish(Activity.RESULT_OK,b);
   }catch(Throwable e){b.putString("error",android.util.Log.getStackTraceString(e));finish(Activity.RESULT_CANCELED,b);}
 }
}
