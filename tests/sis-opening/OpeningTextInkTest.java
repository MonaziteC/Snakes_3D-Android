package io.monazite.snakes;
import java.awt.*;
import java.awt.font.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.List;

final class OpeningTextInkTest {
  static void need(boolean b,String why){if(!b)throw new AssertionError(why);}
  static void view(Game g,String[] labels,Font font,int w,int h,int il,int it,int ir,int ib){
    GameViewport v=GameViewport.create(w,h,il,it,ir,ib);
    OpeningHudPlacement p=new OpeningHudPlacement(v.width,v.height);
    BufferedImage im=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
    Graphics2D c=im.createGraphics();
    c.setColor(Color.WHITE);
    c.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
    float scale=v.unit*p.scale, ox=il+v.unit*p.originalLeft, oy=it+v.unit*p.originalTop;
    c.translate(ox,oy);c.scale(scale,scale);
    for(int slot=0;slot<5;slot++){
      String label=labels[slot];float size=OpeningTextSlots.nominal(slot);
      Font fitted=font.deriveFont(size);
      FontRenderContext frc=c.getFontRenderContext();
      GlyphVector glyph=null;
      Rectangle bounds=null;
      float fit=0;
      for(int tries=0;tries<=3;tries++){
        fitted=font.deriveFont(size);glyph=fitted.createGlyphVector(frc,label);
        bounds=glyph.getVisualBounds().getBounds();
        fit=OpeningTextSlots.fit(slot,bounds.width,bounds.height,
            (float)glyph.getGlyphPosition(glyph.getNumGlyphs()).getX());
        if(fit>=1)break;size*=fit*.97f;
      }
      need(fit>=1,"label cannot fit: "+label);
      float x=OpeningTextSlots.x(bounds.x,bounds.x+bounds.width);
      float y=OpeningTextSlots.baseline(slot,bounds.y,bounds.y+bounds.height);
      Rectangle ink=glyph.getPixelBounds(frc,x,y);
      // Pixel-bounds origin depends on the font transform, so validate actual raster separately.
      need(ink.width>0&&ink.height>0,"empty label "+label);
      c.drawGlyphVector(glyph,x,y);
    }
    c.dispose();
    int[] hits=new int[5];
    for(int y=0;y<h;y++)for(int x=0;x<w;x++)if(im.getRGB(x,y)!=0){
      float rx=(x-ox)/scale,ry=(y-oy)/scale;int count=0;
      for(int slot=0;slot<5;slot++)if(ry>=OpeningTextSlots.top(slot)-.6f&&ry<=OpeningTextSlots.bottom(slot)+.6f){
        count++;hits[slot]++;
      }
      need(count==1&&rx>=8&&rx<=232,"ink outside designated box "+rx+","+ry);
      need(!(ry>=128&&ry<=132)&&!(ry>=170&&ry<=192),"text overlapped bar or time instrument");
    }
    for(int used:hits)need(used>0,"label disappeared in raster");
    need(79+22<=102&&OpeningTextSlots.DIGITS_TOP+OpeningTextSlots.DIGITS_HEIGHT<=192,
        "clock/digits occupy intersecting rectangles");
    int moveFrames=0;
    for(int tick=0;tick<133;tick++){
      int phase=tick<100?1:2,k=tick<100?tick:tick-100;
      float barY=p.barY(phase,k), clockY=p.clockY(phase,k);
      if(tick>=116) {
        moveFrames++;
        need(OriginalOpeningOverlay.titleShade(phase,k)<0&&OriginalOpeningOverlay.hintShade(phase,k)<0
            &&OriginalOpeningOverlay.secondsShade(phase,k)<0,"text remains during bar/clock move");
      } else {
        need(Math.abs(barY-(p.originalTop+128*p.scale))<.001
          &&Math.abs(clockY-(p.originalTop+170*p.scale))<.001,"sprites move under text");
      }
      need(barY>=0&&barY+p.barHeight()<p.height&&clockY>=0&&clockY+p.clockSize()<p.height,"outside safe HUD");
    }
    need(moveFrames==17,"transition gate");
    System.out.printf("OPENING_TEXT_INK_PASS %s %dx%d %s%n",g.nameId,w,h,labels[0]);
  }
  public static void main(String[] args)throws Exception{
    Path fonts=Path.of(args.length==0?"/usr/share/fonts/opentype/noto/NotoSansCJK-Bold.ttc":args[0]);
    Font font=Font.createFonts(fonts.toFile())[2];
    for(String lang:new String[]{"31","01"}){
      List<String> words=Files.readAllLines(Path.of("assets/lang",lang));
      for(String id:new String[]{"level-01","level-03","level-36_boss6"}){
        Game g=OriginalOpeningOverlayTest.level(id);
        String[] labels={words.get(OriginalOpeningOverlay.TITLE).replace("%U",id.substring(6,8)),
          "\""+words.get(g.nameId)+"\"",words.get(OriginalOpeningOverlay.HINT1),
          words.get(OriginalOpeningOverlay.HINT2),words.get(OriginalOpeningOverlay.SECONDS)};
        view(g,labels,font,918,2048,0,45,0,38);
        view(g,labels,font,360,640,0,24,0,26);
        view(g,labels,font,1600,2560,12,0,32,40);
      }
    }
  }
}
