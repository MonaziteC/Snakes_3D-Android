#!/usr/bin/env python3
"""Host check of actual PixelText Canvas transforms; no Android raster substitute."""
import pathlib
import subprocess
import tempfile

root = pathlib.Path(__file__).resolve().parents[2]
java = {
    'android/graphics/Paint.java': '''
package android.graphics;
public final class Paint { public float size; }
''',
    'android/graphics/Canvas.java': '''
package android.graphics;
public final class Canvas {
    public float sx, sy, ox, oy, px, py, em, savedX, savedY;
    public int draws, depth;
    public Canvas(float scale, float x, float y) { sx=sy=scale; ox=x; oy=y; }
    public int save() { savedX=sx; savedY=sy; return ++depth; }
    public void scale(float x, float y) { sx*=x; sy*=y; }
    public void drawText(String s, float x, float y, Paint p) {
        ++draws; px=ox+x*sx; py=oy+y*sy; em=p.size*sy;
    }
    public void restoreToCount(int n) {
        if (n!=depth || --depth!=0) throw new AssertionError("unbalanced Canvas");
        sx=savedX; sy=savedY;
    }
}
''',
    'io/monazite/snakes/PixelTextHost.java': '''
package io.monazite.snakes;
import android.graphics.Canvas;
import android.graphics.Paint;
public final class PixelTextHost {
    private static void eq(float expected,float actual) {
        if (Math.abs(expected-actual)>.002f) throw new AssertionError(expected+" != "+actual);
    }
    public static void main(String[] args) {
        int cases=0;
        int[][] viewports={
            {360,780,0,0,0,12}, {1080,2340,0,48,0,24}, {1440,2500,27,70,27,40},
            {800,1100,0,0,0,0},{1920,1080,24,12,24,27},{640,360,0,14,0,20}};
        for (int[] v:viewports) {
            GameViewport g=GameViewport.create(v[0],v[1],v[2],v[3],v[4],v[5]);
            for(boolean opening:new boolean[]{false,true}) {
                float textScale=g.unit;
                float ox=g.left,oy=g.top,x=g.width*.5f,center=g.height*.5f;
                if (opening) {
                    float local=Math.min(g.width/240f,g.height/320f);
                    textScale*=local;
                    ox+=(g.width-240f*local)*g.unit*.5f;
                    oy+=(g.height-320f*local)*g.unit*.5f;
                    x=120f;center=76f;
                }
                Canvas c=new Canvas(textScale,ox,oy);
                Paint p=new Paint();p.size=11.25f*textScale;
                for(String s:new String[]{"清除进度和最高分","一路跟踪","Across the room","العربية"}) {
                    float baseline=center*textScale;
                    PixelText.draw(c,p,s,x,baseline,textScale,oy);
                    eq(ox+x*textScale,c.px);
                    eq(Math.round(oy+baseline),c.py);eq(p.size,c.em);
                    eq(textScale,c.sx);eq(textScale,c.sy);eq(0,c.depth);
                    if(Math.abs(c.py-(oy+baseline))>.50001f)throw new AssertionError("layout shift");
                    ++cases;
                }
                PixelText.draw(c,p,"",x,center,textScale,oy);
                eq(4,c.draws);
            }
        }
        System.out.println("PASS "+cases+" UI glyph transform and alignment cases");
    }
}
''',
}
with tempfile.TemporaryDirectory() as work:
    sources = []
    for path, code in java.items():
        path = pathlib.Path(work) / path
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(code)
        sources.append(str(path))
    sources += [str(root / 'src/io/monazite/snakes' / name) for name in ('PixelText.java', 'GameViewport.java')]
    subprocess.run(['java', '-m', 'jdk.compiler/com.sun.tools.javac.Main', '-d', work, *sources], check=True)
    subprocess.run(['java', '-cp', work, 'io.monazite.snakes.PixelTextHost'], check=True)
