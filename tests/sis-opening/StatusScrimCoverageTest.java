package io.monazite.snakes;
final class StatusScrimCoverageTest {
  static void need(boolean b){if(!b)throw new AssertionError();}
  static void check(int w,int h,int l,int t,int r,int b){
    GameViewport p=GameViewport.create(w,h,l,t,r,b);
    StatusScrimCoverage s=new StatusScrimCoverage(p);
    need(s.left==l&&s.right==w-r&&s.bottom==h-b);
    need(s.top>t&&s.top<s.bottom&&s.bottom<=s.height&&s.right<=s.width);
    need(s.hasExtension()==(l+r+b>0));
    float logicalY=p.y((s.top+s.bottom)*.5f);
    // Decoration must not turn a safe inset into a steering hotspot.
    if(l>0)need(TouchControls.gesture(p.x(l-1),logicalY,p.width,p.height,p.height-108,4,false)==null);
    if(r>0)need(TouchControls.gesture(p.x(w-r+1),logicalY,p.width,p.height,p.height-108,4,false)==null);
    if(b>0)need(TouchControls.gesture(p.x(w*.5f),p.y(h-b+1),p.width,p.height,p.height-108,4,false)==null);
    need(GameViewport.pauseTop(p.height)+GameViewport.PAUSE_HEIGHT<p.height);
  }
  public static void main(String[] args){
    check(918,2048,0,45,0,72);check(918,2048,0,45,0,0);check(2048,918,44,15,30,21);
    check(1600,2560,12,0,32,0);
    System.out.println("STATUS_SCRIM_EXTENDS_WITHOUT_EXTENDING_TOUCH_PASS");
  }
}
