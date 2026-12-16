package io.monazite.snakes;

final class OpeningHudPlacementTest {
  static void near(float a,float b){if(Math.abs(a-b)>.0005f)throw new AssertionError(a+" != "+b);}
  static void check(boolean b){if(!b)throw new AssertionError();}
  static void view(int w,int h,int top,int bottom) {
    GameViewport g=GameViewport.create(w,h,7,top,11,bottom);
    OpeningHudPlacement p=new OpeningHudPlacement(g.width,g.height);
    check(p.barY(1,48)+p.barHeight()<p.clockY(1,48));
    for(int k=0;k<=16;k++){
      near(p.barY(2,k),p.barY(1,80));
      near(p.clockX(2,k),p.clockX(1,80));
      near(p.clockY(2,k),p.clockY(1,80));
    }
    near(p.barY(2,24),(p.barY(1,80)+p.playBarY)/2);
    near(p.clockY(2,24),(p.clockY(1,80)+p.playClockY)/2);
    PlayStatusPlacement pad=new PlayStatusPlacement(g.width,g.height-203);
    OpeningHudPlacement buttons=new OpeningHudPlacement(g.width,g.height,pad);
    check(buttons.playStatus==pad);
    for(int k=0;k<=32;k++){
      near(buttons.barY(2,k),p.barY(2,k));
      near(buttons.clockX(2,k),p.clockX(2,k));
      near(buttons.clockSize(2,k),p.clockSize(2,k));
      near(buttons.clockY(2,k),p.clockY(2,k)-203*Math.max(0,k-16)/16f);
    }
    near(buttons.clockY(2,32),pad.clockTop);
    near(p.barY(2,32),p.playBarY);
    near(p.clockX(2,32),p.playClockX);
    near(p.clockY(2,32),p.playClockY);
    // The opening dial is scaled to fit the scene. The final dial is 28 HUD units.
    near(p.clockSize(2,32),PlayStatusPlacement.ROW_HEIGHT);
    check(p.playBarY>0&&p.barX+p.barWidth()<g.width);
    for(int k=0;k<=32;k++){
      check(p.clockY(2,k)>=0&&p.clockY(2,k)+p.clockSize(2,k)<g.height);
      check(buttons.clockY(2,k)>=0&&buttons.clockY(2,k)+buttons.clockSize(2,k)<g.height);
    }
    check(buttons.playClockY+buttons.clockSize(2,32)<g.height-203);
    float xl=GameViewport.pauseLeft(g.width),yt=GameViewport.pauseTop(g.height);
    float physicalX=g.left+(xl+GameViewport.PAUSE_WIDTH*.5f)*g.unit;
    float physicalY=g.top+(yt+GameViewport.PAUSE_HEIGHT*.5f)*g.unit;
    float hitX=g.x(physicalX),hitY=g.y(physicalY);
    check(hitX>xl&&hitX<xl+GameViewport.PAUSE_WIDTH&&hitY>yt&&hitY<yt+GameViewport.PAUSE_HEIGHT);
    check(TouchControls.gesture(hitX,hitY,g.width,g.height,g.height-108,6,false)==null);
  }
  public static void main(String[] a){
    view(918,2048,45,38);view(1600,2560,12,40);view(2048,918,12,21);
    System.out.println("SIS_OPENING_HUD_ANCHORS_PASS: upper evolver, lower timer, shared endpoints, safe pause");
  }
}
