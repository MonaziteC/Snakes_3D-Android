package io.monazite.snakes;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import javax.imageio.ImageIO;

final class OriginalHudVectorInkTest {
  static Path2D shape(String layer){
    Path2D p=new Path2D.Float(Path2D.WIND_EVEN_ODD);
    for(String s:layer.substring(7).split("/")){
      p.moveTo(s.charAt(0)-65,s.charAt(1)-65);
      for(int i=2;i<s.length();i+=2)p.lineTo(s.charAt(i)-65,s.charAt(i+1)-65);
      p.closePath();
    }
    return p;
  }
  static BufferedImage draw(String[] specs,int w,int h,int scale,boolean aa){
    BufferedImage im=new BufferedImage(w*scale,h*scale,BufferedImage.TYPE_INT_ARGB);
    Graphics2D g=im.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,aa?RenderingHints.VALUE_ANTIALIAS_ON:RenderingHints.VALUE_ANTIALIAS_OFF);
    g.scale(scale,scale);
    for(String layer:specs){
      g.setColor(new Color(Integer.parseInt(layer.substring(0,6),16)));
      g.fill(shape(layer));
    }
    g.dispose();return im;
  }
  static void check(String family,String[] rows,int w,int h)throws Exception{
    BufferedImage orig=ImageIO.read(Path.of("assets/sprites",family+".png").toFile());
    int mismatches=0, partial=0,diagonals=0;
    for(int n=0;n<rows.length;n++){
      String[] specs=rows[n].split(";");
      for(String layer:specs)for(String p:layer.substring(7).split("/"))
        for(int j=0;j<p.length();j+=2){
          int k=(j+2)%p.length();
          if(p.charAt(j)!=p.charAt(k)&&p.charAt(j+1)!=p.charAt(k+1))diagonals++;
        }
      BufferedImage one=draw(specs,w,h,1,false),four=draw(specs,w,h,4,true);
      for(int y=0;y<h;y++)for(int x=0;x<w;x++){
        final int u=orig.getRGB(x,n*h+y),v=one.getRGB(x,y);
        if(((u|v)>>>24)!=0&&u!=v)mismatches++;
      }
      for(int y=0;y<four.getHeight();y++)for(int x=0;x<four.getWidth();x++){
        int a=four.getRGB(x,y)>>>24;
        if(a>0&&a<255)partial++;
      }
    }
    if(partial==0||diagonals==0)throw new AssertionError("integer rectangle render: "+family);
    System.out.printf("SIS_HUD_VECTOR_RASTER %s frames=%d one_x_AWT_diff=%d four_x_fractional_ink=%d diag=%d%n",
        family,rows.length,mismatches,partial,diagonals);
  }
  public static void main(String[] args)throws Exception{
    check("bigfatnumbers",OriginalHudVectorSource.DIGITS,15,14);
    check("clock",OriginalHudVectorSource.CLOCK,22,22);
  }
}
