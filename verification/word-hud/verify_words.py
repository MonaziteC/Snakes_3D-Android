"""Real Java Game -> exact Canvas call extraction -> offscreen host pixel raster, not Android Skia."""
from pathlib import Path
import os,subprocess
here=Path(__file__).resolve().parent
os.chdir(here.parent.parent)
env={'__file__':str(here.parent/'pickup-effects/verify_scene.py')}
prefix=Path(env['__file__']).read_text().split("host+=method",1)[0]
exec(compile(prefix,env['__file__'],'exec'),env)
host=env['host'].replace('static class Hud{long last;}','''
 final class Hud{
 long last;float C,W,H;
 void wordTest(Canvas c,float w,float h){W=w;H=h;C=w/2;drawLetterWords(c);}
'''+''.join(env['method'](line)+'\n' for line in ['    private android.graphics.Path wordShape(', '    private void drawLetterWords(', '    private void drawLetterRow('])+'''
 private final Paint wordInk=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final android.graphics.Path[] wordShapes=new android.graphics.Path[128];
 }
''').replace('import java.io.*;','import android.graphics.*;import static java.lang.Math.*;import java.io.*;')
env['env']['java']('io.monazite.snakes.Main',host+env['method']('  void begin(')+env['method']('  void open(')+'\n}')
env['env']['java']('android.graphics.Paint','''package android.graphics;
public final class Paint {public static final int ANTI_ALIAS_FLAG=1;int ink;public Paint(int n){}public void setColor(int n){ink=n;}}
''')
env['env']['java']('android.graphics.Path','''package android.graphics;
public final class Path {
 enum Internal{} public enum FillType {EVEN_ODD}
 final java.awt.geom.Path2D.Float p=new java.awt.geom.Path2D.Float();
 public void setFillType(FillType t){p.setWindingRule(java.awt.geom.Path2D.WIND_EVEN_ODD);}
 public void moveTo(int x,int y){p.moveTo(x,y);} public void lineTo(int x,int y){p.lineTo(x,y);}
 public void close(){p.closePath();}
}
''')
env['env']['java']('android.graphics.Canvas','''package android.graphics;
import java.awt.*;import java.awt.geom.*;import java.awt.image.*;import java.util.*;
public final class Canvas {
 final BufferedImage image; Graphics2D g; final ArrayDeque<Graphics2D> parents=new ArrayDeque<>();
 public Canvas(int w,int h){image=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);g=image.createGraphics();
 g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);}
 public void save(){parents.push(g);g=(Graphics2D)g.create();}
 public void restore(){g.dispose();g=parents.pop();}
 public void clipRect(float a,float b,float c,float d){g.clip(new Rectangle2D.Float(a,b,c-a,d-b));}
 public void translate(float a,float b){g.translate(a,b);} public void rotate(float a){g.rotate(a*Math.PI/180);}
 public void scale(float a,float b){g.scale(a,b);}
 public void drawPath(Path p,Paint ink){g.setColor(new Color(ink.ink,true));g.fill(p.p);}
 public int painted(){int n=0;for(int v:((DataBufferInt)image.getRaster().getDataBuffer()).getData())if(v!=0)n++;return n;}
 public void write(java.nio.file.Path path)throws Exception{javax.imageio.ImageIO.write(image,"png",path.toFile());}
}
''')
work=env['work'];src=env['src'];out=work/'classes';out.mkdir()
files=[str(p) for p in work.rglob('*.java')]+[str(p) for p in src.glob('*.java') if p.stem not in {'Main','OriginalSnakeRibConfig','TouchProbe','HdHudAtlas','OriginalHudVectors','HudHanWeights'}]
subprocess.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-source','8','-target','8','-d',str(out),*files,str(here.parent/'pickup-effects/RetirementFrames.java'),str(here/'WordFrames.java')],check=True)
subprocess.run(['java','-Djava.awt.headless=true','-ea','-cp',str(out),'io.monazite.snakes.WordFrames'],check=True)
