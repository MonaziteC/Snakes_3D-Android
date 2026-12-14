package io.monazite.snakes;

final class GameViewportTest {
  static void near(float a,float b){if(Math.abs(a-b)>.0005f)throw new AssertionError(a+" != "+b);}
  static void check(boolean b){if(!b)throw new AssertionError();}
  static void view(int w,int h,int l,int t,int r,int b){
    GameViewport p=GameViewport.create(w,h,l,t,r,b);
    check(p!=null&&p.width>=359.999f&&p.height>=609.999f);
    near(p.x(l),0);near(p.y(t),0);near(p.x(w-r),p.width);near(p.y(h-b),p.height);
    near(p.x(l+.17f*p.width*p.unit),.17f*p.width);
    float playY=.46f*(p.height-108);
    check(TouchControls.gesture(p.x(l+.17f*p.width*p.unit),p.y(t+playY*p.unit),
        p.width,p.height,p.height-108,6,false)==TouchControls.Action.LEFT);
    check(TouchControls.gesture(p.x(l+.83f*p.width*p.unit),p.y(t+playY*p.unit),
        p.width,p.height,p.height-108,6,false)==TouchControls.Action.RIGHT);
    if(l>0)check(TouchControls.gesture(p.x(l-1),p.y(t+playY*p.unit),
        p.width,p.height,p.height-108,6,false)==null);
    if(b>0)check(TouchControls.gesture(p.x(l+1),p.y(h-b+1),
        p.width,p.height,p.height-108,6,false)==null);
    RuntimeCamera.CanvasFit world=RuntimeCamera.worldCanvas(w/(float)h);
    near(world.sx*w/240,world.sy*h/320);
    near(world.shiftY,0);
    check(world.sx<=1f&&world.sy<=1f&&(world.sx==1f||world.sy==1f));
  }
  public static void main(String[] args){
    view(918,2048,0,45,0,38);
    view(1600,2560,12,0,32,40);
    view(2048,918,44,15,30,21);
    check(GameViewport.create(10,10,5,0,5,0)==null);
    check(GameViewport.create(918,2048,-2,0,0,0)==null);
    System.out.println("EDGE_TO_EDGE_VIEWPORT_PASS: phone/tablet/resize, safe touches, no projection stretch");
  }
}
