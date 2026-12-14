package io.monazite.snakes;

final class TouchMirrorZoneTest {
 static void yes(boolean b){if(!b)throw new AssertionError();}
 static TouchControls.Action sample(GameViewport v,float px,float py,int dirs){
  return TouchControls.gesture(v.x(px),v.y(py),v.width,v.height,v.height-108,dirs,false);
 }
 static void test(int width,int height,int l,int r,int top,int bottom){
  GameViewport v=GameViewport.create(width,height,l,top,r,bottom);
  int safeW=width-l-r;float fieldH=(v.height-108)*v.unit;
  for(int dirs:new int[]{4,6})for(int face:new int[]{0,1})for(float gap:new float[]{.04f,.12f,.32f,.415f}){
   float x=l+safeW*gap,x2=width-r-safeW*gap,y=top+.55f*fieldH;
   yes(sample(v,x,y,dirs)==TouchControls.Action.LEFT);
   yes(sample(v,x2,y,dirs)==TouchControls.Action.RIGHT);
   for(int d=0;d<dirs;d++)
    yes(Math.floorMod(TouchControls.worldHeading(d,1,face,dirs)+TouchControls.worldHeading(d,-1,face,dirs)-2*d,dirs)==0);
  }
  for(float margin:new float[]{.08f,.30f}){
   float x=l+safeW*margin,x2=width-r-safeW*margin;
   yes(sample(v,x,top+.10f*fieldH,4)==TouchControls.Action.LOOK_LEFT);
   yes(sample(v,x2,top+.10f*fieldH,4)==TouchControls.Action.LOOK_RIGHT);
   yes(sample(v,x,top+.85f*fieldH,4)==TouchControls.Action.SLOW);
   yes(sample(v,x2,top+.85f*fieldH,4)==TouchControls.Action.BOOST);
  }
  if(l>0)yes(sample(v,l-.5f,top+.5f*fieldH,4)==null);
  if(r>0)yes(sample(v,width-r+.5f,top+.5f*fieldH,4)==null);
 }
 public static void main(String[] ignored){
  test(1080,2400,0,0,60,80);
  test(1080,2400,43,6,60,80);
  test(2400,1080,60,36,24,0);
  System.out.println("safe-relative left/right symmetry on portrait/landscape; not system event delivery");
 }
}