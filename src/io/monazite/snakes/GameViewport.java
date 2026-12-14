package io.monazite.snakes;

/** Common Android screen-to-UI mapping. Scene renders the full physical raster;
 * platform safe insets constrain overlay controls and their touch coordinates. */
final class GameViewport {
  final int pixelWidth,pixelHeight,left,top;
  final float width,height,unit;
  private GameViewport(int w,int h,int left,int top,int right,int bottom){
    pixelWidth=w;pixelHeight=h;this.left=left;this.top=top;
    int safeWidth=w-left-right, safeHeight=h-top-bottom;
    unit=Math.min(safeWidth/360f,safeHeight/610f);
    width=safeWidth/unit;
    height=safeHeight/unit;
  }
  static GameViewport create(int w,int h,int left,int top,int right,int bottom){
    if(w<=0||h<=0||left<0||top<0||right<0||bottom<0
        ||(long)left+right>=w||(long)top+bottom>=h)return null;
    return new GameViewport(w,h,left,top,right,bottom);
  }
  float x(float px){return (px-left)/unit;}
  float y(float py){return (py-top)/unit;}
  static float pauseLeft(float safeWidth){return safeWidth-51;}
  static float pauseTop(float safeHeight){return safeHeight-98;}
  static final int PAUSE_WIDTH=42, PAUSE_HEIGHT=41;
}
