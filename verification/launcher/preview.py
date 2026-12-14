"""Render the actual Android vector words and test launcher mask fit on the host."""
from pathlib import Path
from xml.etree import ElementTree as ET
from xml.sax.saxutils import quoteattr as attr
import math, subprocess
from PIL import Image, ImageDraw
root=Path(__file__).resolve().parents[2]
build=root/'build'; build.mkdir(exist_ok=True)
a='{http://schemas.android.com/apk/res/android}'
N=432
def render(name):
 v=ET.parse(root/'res/drawable'/f'launcher_{name}.xml').getroot()
 assert all(v.get(a+d)=='108' for d in ('viewportWidth','viewportHeight'))
 g=v.find('group'); sx,sy,tx,ty=[g.get(a+d) for d in ('scaleX','scaleY','translateX','translateY')]
 lines=[]
 for e in g.findall('path'):
  color=e.get(a+'fillColor')
  if color is None:
   gr=e.find('.//gradient')
   x1,y1,x2,y2=[gr.get(a+k) for k in ('startX','startY','endX','endY')]
   c0,c1=[gr.get(a+k) for k in ('startColor','endColor')]
   lines+=['<defs><linearGradient id="g" gradientUnits="userSpaceOnUse" '
           f'x1="{x1}" y1="{y1}" x2="{x2}" y2="{y2}">'
           f'<stop offset="0" stop-color="{c0}"/><stop offset="1" stop-color="{c1}"/>'
           '</linearGradient></defs>']
   color='url(#g)'
  lines+=['<path d='+attr(e.get(a+'pathData'))+' fill='+attr(color)+'/>']
 svg=('<svg xmlns="http://www.w3.org/2000/svg" width="108" height="108" viewBox="0 0 108 108">'
      f'<g transform="translate({tx} {ty}) scale({sx} {sy})">'+''.join(lines)+'</g></svg>')
 fp=build/(name+'.svg');fp.write_text(svg)
 png=build/(name+'.png'); subprocess.run(['inkscape',str(fp),f'--export-width={N}',f'--export-filename={png}'],capture_output=True,check=True)
 return Image.open(png).convert('RGBA')
def mask(kind):
 r=(N//3); m=Image.new('L',(2*r,2*r)); m.putdata([
    255 if (abs((x+.5-r)/r)**kind+abs((y+.5-r)/r)**kind)<=1 else 0
    for y in range(2*r) for x in range(2*r)])
 return m
def fit(p,kind,base,fg=None):
 r=N//3; mid=N//2; alpha=p.getchannel('A')
 core=(mid-r,mid-r,mid+r,mid+r); box=alpha.getbbox()
 h=max(math.hypot(x+.5-mid,y+.5-mid) for y in range(box[1],box[3]) for x in range(box[0],box[2]) if alpha.getpixel((x,y))>0) / 4
 assert h<33,h
 p=p.crop(core)
 if fg:
  tinted=Image.new('RGBA',p.size,fg);tinted.putalpha(p.getchannel('A'));p=tinted
 bg=Image.new('RGBA',p.size,base);bg.alpha_composite(p)
 m=mask(kind); bg.putalpha(m)
 print(f'{kind=} RGBA bbox={box} radius={h:.3f} dp, clipped=0')
 return bg
colored=render('foreground');mono=render('monochrome')
sheet=Image.new('RGB',(570,291),'#E8E9ED'); draw=ImageDraw.Draw(sheet)
bg=ET.parse(root/'res/values/launcher.xml').find('color').text
for i,(label,n,p,base,tint) in enumerate([
 ('Circle',2,colored,bg,None), ('Squircle',4,colored,bg,None),
 ('Rounded square',6,colored,bg,None), ('Android 13+ themed',2,mono,'#263B4D','#C5E3F6')]):
 out=fit(p,n,base,tint)
 x=14+i*140
 sheet.paste(out.resize((120,120),Image.Resampling.LANCZOS),(x,35),out.resize((120,120),Image.Resampling.LANCZOS))
 out48=out.resize((48,48),Image.Resampling.LANCZOS)
 sheet.paste(out48,(x+36,204),out48)
 draw.text((x,12),label,fill='#202A35')
 draw.text((x+38,258),'48 px',fill='#202A35')
sheet.save(build/'Snakes-Launcher-Masks.png')
