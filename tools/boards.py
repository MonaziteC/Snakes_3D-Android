from dat import decode
from pathlib import Path
from PIL import Image
import struct

def generate():
 out=Path('assets')
 for p in sorted(Path('assets/original').glob('*.dat')):
  b=p.read_bytes();d=decode(p);n=b[0];q=5+3*int.from_bytes(b[3:5],'little')
  # E32 3b110 reads a single bit. The remaining fields continue unaligned.
  hexgrid=bool(b[q]&1)
  hdr=(int.from_bytes(b[q:q+50],'little')>>1).to_bytes(50,'little')[1:49]
  def idx(x,y,z):return (y*n+z)*n+x
  def neighbours(x,y,z):
   s=1 if z%2 else -1
   return [((x+a)%n,y,(z+c)%n)for a,c in [(1,0),(0,1),(-1,0),(0,-1)]+([(s,1),(s,-1)]if hexgrid else [])]
  grid=bytearray(2*n*n);cells={}
  for t,arr in d.items():
   if t==11:continue
   for pos in arr:
    grid[idx(*pos)]=t+1;cells[pos]=t
  points=[tuple(b[5+3*j:8+3*j]) for j in range(int.from_bytes(b[3:5],"little"))]
  assert all(cells[x] in [5,8,9,15,*range(24,36)] for x in points)
  def route(start):
   paths=[[start]];seen={start}
   for path in paths:
    for pos in neighbours(*path[-1]):
     if pos in seen:continue
     if pos in d.get(6,[]):return path+[pos]
     if pos in d.get(4,[]):
      seen.add(pos);paths.append(path+[pos])
   return [start]
  with (out/'maps'/p.stem).open('wb') as sink:
   def u(x):sink.write(struct.pack('>H',x))
   u(n);u(idx(*d[11][0]));u(3 if hexgrid else 2);u(int.from_bytes(hdr[:2],'little'));u(int.from_bytes(hdr[8:10],'little'));u(hdr[47]);u(hdr[42])
   for value in hdr[2:6]:u(value)
   u(int.from_bytes(hdr[6:8],'little'))
   sink.write(hdr[10:42])
   sink.write(grid);u(len(points))
   for pt in points:
    line=route(pt) if cells[pt]==5 else [pt]
    assert cells[pt]!=5 or len(line)>1, (p.stem,pt)
    u(len(line))
    for loc in line:u(idx(*loc))
   for side in [0,1]:
    spr=Path('assets/sprites',p.stem+('_u'if not side else '')+'.png')
    if not spr.exists():spr=Path('assets/sprites',p.stem+'.png')
    if not spr.exists():spr=Path('assets/sprites','level-02.png')
    im=Image.open(spr).convert('RGB').resize((n,n))
    for z in range(n):
     for x in range(n):sink.write(bytes(im.getpixel((x,n-1-z))))
   # Preserve original 8-bit mode (semantics not yet fully recovered).
   mode=(int.from_bytes(b[q:q+2],'little')>>1)&255
   reverse=Path('assets/original',p.stem+'_u.spt').exists() or any(y==0 for t,arr in d.items() if t!=11 for x,y,z in arr) or d[11][0][1]==0
   sink.write(bytes((mode,int(reverse))))


if __name__=="__main__":generate()
