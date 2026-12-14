package io.monazite.snakes;

import java.util.Iterator;
import java.util.LinkedHashMap;

/** Routes physical-key and Android pointer owners without duplicating world-space turns. */
final class TouchControls {
  enum Action { LEFT,RIGHT,HARD_LEFT,HARD_RIGHT,HARD,BOOST,SLOW,LOOK_LEFT,LOOK_RIGHT,
                ACTIVATE,CAMERA,START,PAUSE }
  private final LinkedHashMap<Integer,Action> held=new LinkedHashMap<>();
  static int keyOwner(int androidKey){return -1-androidKey;}

  boolean press(int owner,Action action){
    if(held.containsKey(owner))return false;
    held.put(owner,action);return true;
  }
  boolean release(int owner){return held.remove(owner)!=null;}
  void clear(){held.clear();}
  void releaseTouch(){
    for(Iterator<Integer> it=held.keySet().iterator();it.hasNext();)
      if(it.next()>=0)it.remove();
  }
  boolean hard(){return held.containsValue(Action.HARD);}
  int turnStep(int dirs){return dirs==6&&hard()?2:1;}
  Action snapshotTurn(Action action,int dirs,boolean physicalHard){
    if(dirs!=6||!(physicalHard||hard()))return action;
    if(action==Action.LEFT)return Action.HARD_LEFT;
    if(action==Action.RIGHT)return Action.HARD_RIGHT;
    return action;
  }
  static int nextCameraSelection(int resolvedMode){
    switch(resolvedMode){case 0:return 2;case 6:return 3;case 7:return 4;default:return 1;}
  }
  static boolean heldAction(Action action){
    return action==Action.BOOST||action==Action.SLOW||action==Action.LOOK_LEFT
        ||action==Action.LOOK_RIGHT||action==Action.HARD;
  }
  Action speed(){return priority(Action.BOOST,Action.SLOW);}
  Action look(){return priority(Action.LOOK_RIGHT,Action.LOOK_LEFT);}
  private Action priority(Action a,Action b){
    return held.containsValue(a)?a:held.containsValue(b)?b:null;
  }

  // Logical turns are relative; use one surface sign conversion at the move.
  static int worldHeading(int heading,int relative,int face,int dirs) {
    return Math.floorMod(heading+(face==1?relative:-relative),dirs);
  }

  static final class Field {
    final float x,y,w,h;
    Field(float x,float y,float w,float h){this.x=x;this.y=y;this.w=w;this.h=h;}
  }
  /** The playable image uses the 0.12 aspect-fitted 240x320 projection. */
  static Field field(float w,float h,float hudTop){
    if(w<=0||h<=0)return null;
    float fw=Math.min(w,h*.75f),fh=Math.min(h,w/.75f);
    float top=(h-fh)*.1f;
    float visibleH=Math.min(fh,hudTop-top);
    return visibleH<=0?null:new Field((w-fw)*.5f,top,fw,visibleH);
  }
  static Action gesture(float x,float y,float w,float h,float hudTop,int dirs,boolean waiting){
    Field f=field(w,h,hudTop);
    if(f==null)return null;
    float px=(x-f.x)/f.w,py=(y-f.y)/f.h;
    if(px<0||px>=1||py<0||py>=1)return null;
    if(py<.24f)
      return px<.34f?Action.LOOK_LEFT:px>=.66f?Action.LOOK_RIGHT:Action.CAMERA;
    if(py>=.72f)
      return px<.34f?Action.SLOW:px>=.66f?Action.BOOST:Action.ACTIVATE;
    if(px<.42f)return Action.LEFT;
    if(px>=.58f)return Action.RIGHT;
    return waiting&&dirs!=6?Action.START:dirs==6?Action.HARD:null;
  }

  static int moveFocus(float[] x,float[] y,int from,int dx,int dy){
    if(x.length==0)return -1;
    if(from<0||from>=x.length)return 0;
    float best=Float.POSITIVE_INFINITY;
    int nearest=from;
    for(int i=0;i<x.length;i++){
      float ax=x[i]-x[from],ay=y[i]-y[from];
      float forward=ax*dx+ay*dy;
      if(forward<=0)continue;
      float sideways=Math.abs(ax*dy-ay*dx);
      float cost=forward+3*sideways;
      if(cost<best){best=cost;nearest=i;}
    }
    return nearest;
  }
}
