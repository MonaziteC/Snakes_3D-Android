package io.monazite.snakes;

import android.os.SystemClock;
import android.util.Log;
import android.view.InputDevice;
import android.view.MotionEvent;

/** Optional debuggable APK driver. It uses the Android Activity dispatch entry. */
final class TouchProbe {
  final Main.Hud hud;
  final long down=SystemClock.uptimeMillis();
  long eventDelta;
  TouchProbe(Main.Hud hud){this.hud=hud;}

  private float[] point(float fx,float fy){
    // The interaction field deliberately exceeds the clipped render canvas.
    TouchControls.Field area=TouchControls.field(hud.W,hud.H,hud.H-108);
    return new float[]{hud.viewport.left+(area.x+area.w*fx)*hud.unit,
        hud.viewport.top+(area.y+area.h*fy)*hud.unit};
  }

  private void send(int action,int index,int[] ids,float[]... locations){
    MotionEvent.PointerProperties[] props=new MotionEvent.PointerProperties[ids.length];
    MotionEvent.PointerCoords[] coords=new MotionEvent.PointerCoords[ids.length];
    int[] origin=new int[2];hud.getLocationOnScreen(origin);
    for(int i=0;i<ids.length;i++){
      props[i]=new MotionEvent.PointerProperties();
      props[i].id=ids[i]; props[i].toolType=MotionEvent.TOOL_TYPE_FINGER;
      coords[i]=new MotionEvent.PointerCoords();
      coords[i].x=locations[i][0]+origin[0]; coords[i].y=locations[i][1]+origin[1];
      coords[i].pressure=1; coords[i].size=1;
    }
    MotionEvent event=MotionEvent.obtain(down,down+eventDelta,
        action|(index<<MotionEvent.ACTION_POINTER_INDEX_SHIFT),
        ids.length,props,coords,0,0,1,1,0,0,InputDevice.SOURCE_TOUCHSCREEN,0);
    try { need(((Main)hud.getContext()).dispatchTouchEvent(event),"Activity did not accept action "+action); }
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
      if(test==5||test==6){
        boolean left=test==5;
        float[] key=d.point(left?.05f:.95f,.60f);
        d.send(MotionEvent.ACTION_DOWN,0,p,key);
        need(!g.wait&&g.queue==(left?1:-1)&&g.queueOwner==11,"outer direct-touch area did not steer on press");
        d.send(MotionEvent.ACTION_UP,0,p,key);
        need(g.second==0,"direct touch repeated a turn on release");
        g.clearTurns();
        for(float band:new float[]{.10f}){
          float[] side=d.point(left?.15f:.85f,band);
          d.eventDelta+=20;d.send(MotionEvent.ACTION_DOWN,0,p,side);
          need(g.queue==0&&!g.boost&&!g.brake&&g.peek==0,"brief side DOWN already activated hold");
          d.eventDelta+=79;d.send(MotionEvent.ACTION_UP,0,p,side);
          need(g.queue==(left?1:-1)&&g.second==0&&g.queueOwner==11,"short reserved side tap lost or repeated");
          g.clearTurns();
          d.eventDelta+=20;d.send(MotionEvent.ACTION_DOWN,0,p,side);
          d.eventDelta+=40;d.send(MotionEvent.ACTION_CANCEL,0,p,side);
          need(g.queue==0&&!g.boost&&!g.brake&&g.peek==0,"cancelled side tap executed");
        }
        float[] lower=d.point(left?.22f:.78f,.86f), corner=d.point(left?.08f:.92f,.86f);
        d.eventDelta+=20;d.send(MotionEvent.ACTION_DOWN,0,p,lower);
        need(g.queue==(left?1:-1)&&g.second==0,"lower inner steering was not immediate");
        d.eventDelta+=30;d.send(MotionEvent.ACTION_UP,0,p,corner);
        need(g.queue==(left?1:-1)&&g.second==0,"dragged release became a speed/second turn");
        g.clearTurns();
        d.eventDelta+=20;d.send(MotionEvent.ACTION_DOWN,0,p,corner);
        d.eventDelta+=79;d.send(MotionEvent.ACTION_UP,0,p,corner);
        need(g.queue==0&&g.second==0&&!g.boost&&!g.brake,"short speed corner fired an action");
        Log.i("SnakesProbeInput","PASS scenario="+test+" entry=activity_dispatch outer_direct_touch=1 side_tap=1 side_cancel=1");
        return;
      }
      boolean hard=test==1, left=test==2||test==4;
      float[] modifier=hard?d.point(.50f,.46f):d.point(.92f,.83f);
      float[] steer=d.point(left?.17f:.83f,.46f);
      d.send(MotionEvent.ACTION_DOWN,0,p,modifier);
      if(!hard){
        need(!g.boost&&g.queue==0,"held speed was applied during tap window");
        d.eventDelta=TouchControls.SIDE_HOLD_MS;
        host.hud.activateSideHold(11,host.hud.playTouches.get(11));
      }
      need(hard?host.controls.hard():g.boost,"first pointer did not hold its own action");
      d.send(MotionEvent.ACTION_POINTER_DOWN,1,both,modifier,steer);
      need(g.queue==(hard?-2:left?1:-1)&&g.queueOwner==23,"touch-down did not steer with the first sampled modifier");
      if(hard){
        d.send(MotionEvent.ACTION_POINTER_UP,0,both,modifier,steer);
        need(!host.controls.hard(),"Hard stuck after its own finger lifted");
        d.send(MotionEvent.ACTION_UP,0,q,steer);
        need(g.dirs==6&&g.queue==-2&&g.queueOwner==23&&g.second==0,"Hard was not sampled on DOWN or duplicated on UP");
      }else{
        d.send(MotionEvent.ACTION_POINTER_UP,1,both,modifier,steer);
        need(g.boost&&g.queue==(left?1:-1)&&g.queueOwner==23,
            "steering release lost boost or misrouted direction");
        if(test==4){
          // Cancel must drop touch-owned pending input but preserve a separately queued key.
          g.turn(-1,TouchControls.keyOwner(22));
          d.send(MotionEvent.ACTION_CANCEL,0,p,modifier);
          need(!g.boost&&!g.brake&&g.peek==0&&g.queue==(left?1:-1)&&g.queueOwner==23
               &&g.second==-1&&g.secondOwner==TouchControls.keyOwner(22),
              "CANCEL left a hold or erased a completed turn");
        }else{
          d.send(MotionEvent.ACTION_UP,0,p,modifier);
          need(!g.boost&&g.queue==(left?1:-1),"own release altered another completed turn");
        }
      }
      Log.i("SnakesProbeInput","PASS scenario="+test+" entry=activity_dispatch distinct_ids=11,23");
    }
  }
}
