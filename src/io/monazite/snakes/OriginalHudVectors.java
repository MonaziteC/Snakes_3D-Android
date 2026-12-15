package io.monazite.snakes;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LightingColorFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;
import android.graphics.Paint;
import android.graphics.Picture;
import android.graphics.Path;

/** Lazily decoded SIS-derived contour vectors. All scaling is at draw time. */
final class OriginalHudVectors {
  private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Frame[] digits=new Frame[10];
  private final Path colon=new Path(),multiplyCross=new Path(),nativeScoreCross=new Path();
  private final Paint nativeScoreCrossInk=new Paint(Paint.ANTI_ALIAS_FLAG);
  private final Paint shieldWindowInk=new Paint(Paint.ANTI_ALIAS_FLAG);
  private final HdHudAtlas hd;
  private final Paint texturePaint=new Paint(Paint.FILTER_BITMAP_FLAG);
  private final RectF textureDst=new RectF();
  private final LightingColorFilter[] shades=new LightingColorFilter[16];
  private final java.util.HashMap<Integer,PorterDuffColorFilter> tints=new java.util.HashMap<>();

  OriginalHudVectors(){this(null);}
  OriginalHudVectors(HdHudAtlas atlas){
    hd=atlas;
    // The Android m:ss display used a typeface colon; native digit atlas has
    // none. Use two square dots matching the open digit's original weight.
    colon.addRect(1.25f,4,2.75f,5.5f,Path.Direction.CW);
    colon.addRect(1.25f,8.5f,2.75f,10,Path.Direction.CW);
    // The SIS number atlas has no multiplication glyph. Match its diagonal stroke
    // weight with two filled, squared slashes, keeping color and scale with digits.
    cross(1,3,8,10);cross(8,3,1,10);
    // SIS 462e4 selects the original CVFont x (the same outline used by the multiplier burst).
    for(String contour:OriginalMultiplierBurst.contours('x').split("/")){
      for(int i=0;i<contour.length();i+=2){
        float x=contour.charAt(i)-'E'+5f, y=contour.charAt(i+1)-'E'+7f;
        if(i==0)nativeScoreCross.moveTo(x,y);else nativeScoreCross.lineTo(x,y);
      }
      nativeScoreCross.close();
    }
    nativeScoreCrossInk.setStyle(Paint.Style.STROKE);
    nativeScoreCrossInk.setStrokeWidth(1f);
    shieldWindowInk.setStyle(Paint.Style.STROKE);
    shieldWindowInk.setStrokeWidth(1f);
  }
  private void cross(float x0,float y0,float x1,float y1){
    float dx=x1-x0,dy=y1-y0,r=.88f/(float)Math.hypot(dx,dy);
    float nx=-dy*r,ny=dx*r;
    multiplyCross.moveTo(x0+nx,y0+ny);multiplyCross.lineTo(x1+nx,y1+ny);
    multiplyCross.lineTo(x1-nx,y1-ny);multiplyCross.lineTo(x0-nx,y0-ny);
    multiplyCross.close();
  }
  private static final class Frame {
    final Path[] paths;
    final int[] colors;
    Frame(String encoded) {
      String[] layers=encoded.split(";");
      paths=new Path[layers.length];colors=new int[layers.length];
      for(int i=0;i<layers.length;i++){
        String s=layers[i];
        colors[i]=0xff000000|Integer.parseInt(s.substring(0,6),16);
        Path p=new Path();p.setFillType(Path.FillType.EVEN_ODD);
        boolean start=true;
        for(int j=7;j<s.length();){
          char u=s.charAt(j++);
          if(u=='/'){p.close();start=true;continue;}
          char v=s.charAt(j++);
          if(start){p.moveTo(u-'A',v-'A');start=false;}else p.lineTo(u-'A',v-'A');
        }
        p.close();paths[i]=p;
      }
    }
  }
  private static int shaded(int color,int shade){
    return shade>=15?color:0xff000000|((((color>>16)&255)*shade/15)<<16)
        |((((color>>8)&255)*shade/15)<<8)|((color&255)*shade/15);
  }
  private void frame(Canvas c,Frame f,float x,float y,float scale,int tint,int shade){
    final int save=c.save();c.translate(x,y);c.scale(scale,scale);
    try{
      for(int i=0;i<f.paths.length;i++){
        int color=tint==0?f.colors[i]:tint;
        color=shaded(color,shade);
        ink.setColor(color);c.drawPath(f.paths[i],ink);
      }
    }finally{c.restoreToCount(save);}
  }
  void digit(Canvas c,int digit,float x,float y,float maxW,float maxH,int tint,int shade){
    if(shade<0)return;
    float s=Math.min(maxW/15,maxH/14);
    x+=(maxW-15*s)*.5f;y+=(maxH-14*s)*.5f;
    Picture vector=SisVectorHud.frame("bigfatnumbers",digit,10);
    Bitmap bitmap=vector==null&&hd!=null?hd.frame("bigfatnumbers",digit,10):null;
    if(vector!=null || bitmap!=null) {
      if(tint!=0){
        int color=shaded(tint,shade);
        PorterDuffColorFilter filter=tints.get(color);
        if(filter==null){
          // Draws currently use only few colors. Do not allow a dynamic theme to grow this cache.
          if(tints.size()>=16)tints.clear();
          filter=new PorterDuffColorFilter(color,PorterDuff.Mode.SRC_IN);
          tints.put(color,filter);
        }
        texturePaint.setColorFilter(filter);
      }else if(shade<15){
        if(shades[shade]==null)shades[shade]=new LightingColorFilter(shade*0x111111,0);
        texturePaint.setColorFilter(shades[shade]);
      }
      textureDst.set(x,y,x+15*s,y+14*s);
      try{
        if(vector!=null)SisVectorHud.drawPicture(c,vector,textureDst,texturePaint);
        else c.drawBitmap(bitmap,null,textureDst,texturePaint);
      }
      finally{texturePaint.setColorFilter(null);}
      return;
    }
    if(digits[digit]==null)digits[digit]=new Frame(OriginalHudVectorSource.DIGITS[digit]);
    frame(c,digits[digit],x,y,s,tint,shade);
  }
  // The preserved BigFatNumbers SVG bottoms are y=13.5 with 0.97-wide ink in a 15x14 viewBox.
  static float digitInkBaseline(float width,float height){
    float s=Math.min(width/15f,height/14f);
    return (height-14f*s)*.5f+13.985f*s;
  }
  // Stable frame 05 of the preserved window SVG; the shield itself is the unchanged 12-frame vector.
  void shieldWindow(Canvas c,float x,float y,float scale){
    int save=c.save();
    c.translate(x,y);c.scale(scale,scale);
    try {
      shieldWindowInk.setColor(0xff557755);
      c.drawRect(1.5f,1.5f,20.5f,20.5f,shieldWindowInk);
      shieldWindowInk.setColor(0xffbbffbb);
      c.drawRect(.5f,.5f,21.5f,21.5f,shieldWindowInk);
    } finally { c.restoreToCount(save); }
  }
  void multiplier(Canvas c,int n,float left,float top,float width,int tint){
    multiplier(c,n,left,top,width,tint,false);
  }
  void scoreMultiplier(Canvas c,int n,float left,float top,float width,int tint){
    multiplier(c,n,left,top,width,tint,true);
  }
  private void multiplier(Canvas c,int n,float left,float top,float width,int tint,boolean originalPrefix){
    String value=MultiplierReadout.value(n);
    float s=MultiplierReadout.scale(value.length(),width);
    float full=MultiplierReadout.sourceWidth(value.length())*s;
    float x=left+(width-full)*.5f,y=top+(14-14*s)*.5f;
    final int save=c.save();c.translate(x,y);c.scale(s,s);
    try{
      if(originalPrefix){nativeScoreCrossInk.setColor(tint);c.drawPath(nativeScoreCross,nativeScoreCrossInk);}
      else {ink.setColor(tint);c.drawPath(multiplyCross,ink);}
    }finally{c.restoreToCount(save);}
    x+=MultiplierReadout.PREFIX*s;
    for(int i=0;i<value.length();i++){
      digit(c,value.charAt(i)-'0',x,y,15*s,14*s,tint,15);x+=15*s;
    }
  }
  void remainingLabel(Canvas c,int leftSeconds,float x,float centerY,float maxWidth,int tint){
    int secs=Math.max(0,leftSeconds), mins=secs/60;
    String minutes=Integer.toString(mins);
    final float srcWidth=minutes.length()*15+5+2*15;
    final float s=Math.min(1,maxWidth/srcWidth);
    float px=x+(maxWidth-srcWidth*s)*.5f, y=centerY-7*s;
    for(int i=0;i<minutes.length();i++){
      digit(c,minutes.charAt(i)-'0',px,y,15*s,14*s,tint,15);px+=15*s;
    }
    final int save=c.save();c.translate(px,y);c.scale(s,s);
    try{ink.setColor(tint);c.drawPath(colon,ink);}finally{c.restoreToCount(save);}
    px+=5*s;
    digit(c,(secs%60)/10,px,y,15*s,14*s,tint,15);
    digit(c,secs%10,px+15*s,y,15*s,14*s,tint,15);
  }
}
