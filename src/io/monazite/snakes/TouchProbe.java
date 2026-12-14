package io.monazite.snakes;

import android.os.SystemClock;
import android.util.Log;
import android.view.InputDevice;
import android.view.MotionEvent;

/** Optional debuggable APK driver. It uses the actual Android HUD event entry. */
final class TouchProbe {
  final Main.Hud hud;
  final long down=SystemClock.uptimeMillis();
  TouchProbe(Main.Hud hud){this.hud=hud;}

  private float[] point(float fx,float fy){
    // Same projected 240x320 playfield as the gesture router.
    float fw=Math.min(hud.W,hud.H*.75f), fh=Math.min(hud.H,hud.W/.75f);
    float top=(hud.H-fh)*.1f, visible=Math.min(fh,hud.H-108-top);
    return new float[]{((hud.W-fw)*.5f+fw*fx)*hud.unit,(top+visible*fy)*hud.unit};
  }

  private void send(int action,int index,int[] ids,float[]... locations){
    MotionEvent.PointerProperties[] props=new MotionEvent.PointerProperties[ids.length];
    MotionEvent.PointerCoords[] coords=new MotionEvent.PointerCoords[ids.length];
    for(int i=0;i<ids.length;i++){
      props[i]=new MotionEvent.PointerProperties();
      props[i].id=ids[i]; props[i].toolType=MotionEvent.TOOL_TYPE_FINGER;
      coords[i]=new MotionEvent.PointerCoords();
      coords[i].x=locations[i][0]; coords[i].y=locations[i][1];
      coords[i].pressure=1; coords[i].size=1;
    }
    MotionEvent event=MotionEvent.obtain(down,SystemClock.uptimeMillis(),
        action|(index<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),
        ids.length,props,coords,0,0,1,1,0,0,InputDevice.SOURCE_TOUCHSCREEN,0);
    try { need(hud.dispatchTouchEvent(event),"HUD did not accept action "+action); }
    finally { event.recycle(); }
  }

  private static void need(boolean valid,String what){
    if(!valid)throw new IllegalStateException("touch probe: "+what);
  }

  static void exercise(Main host,Game g,int test){
    synchronized(host){
      need(host.game==g&&host.screen==Main.PLAY&&g.wait&&g.queue==0,"not a fresh ready game");
      TouchProbe d=new TouchProbe(host.hud);
      int[] p={11}, q={23}, both={11,23};
      boolean hard=test==1, left=test==2||test==4;
      float[] modifier=hard?d.point(.50f,.46f):d.point(.82f,.83f);
      float[] steer=d.point(left?.17f:.83f,.46f);
      d.send(MotionEvent.ACTION_DOWN,0,p,modifier);
      need(hard?host.controls.hard():g.boost,"first pointer did not hold its own action");
      d.send(MotionEvent.ACTION_POINTER_DOWN,1,both,modifier,steer);
      need(g.queue==0,"touch-down was already counted as a turn");
      if(hard){
        d.send(MotionEvent.ACTION_POINTER_UP,0,both,modifier,steer);
        need(!host.controls.hard(),"Hard stuck after its own finger lifted");
        d.send(MotionEvent.ACTION_UP,0,q,steer);
        need(g.dirs==6&&g.queue==-2&&g.queueOwner==23,"Hard was not latched or pointer index changed owner");
      }else{
        d.send(MotionEvent.ACTION_POINTER_UP,1,both,modifier,steer);
        need(g.boost&&g.queue==(left?1:-1)&&g.queueOwner==23,
            "steering release lost boost or misrouted direction");
        if(test==4){
          // Cancel must drop touch-owned pending input but preserve a separately queued key.
          g.turn(-1,TouchControls.keyOwner(22));
          d.send(MotionEvent.ACTION_CANCEL,0,p,modifier);
          need(!g.boost&&!g.brake&&g.peek==0&&g.queue==-1&&g.queueOwner==TouchControls.keyOwner(22),
              "CANCEL left a hold/touch turn or erased a keyboard turn");
        }else{
          d.send(MotionEvent.ACTION_UP,0,p,modifier);
          need(!g.boost&&g.queue==(left?1:-1),"own release altered another completed turn");
        }
      }
      Log.i("SnakesProbeInput","PASS scenario="+test+" entry=hud_dispatch distinct_ids=11,23");
    }
  }
}
