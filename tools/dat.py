from pathlib import Path
import struct
def decode(f):
 b=f.read_bytes();q=6+3*int.from_bytes(b[3:5],'little')+48
 v=int.from_bytes(b[q:],'little');pos=1
 def read(k):
  nonlocal pos
  r=v>>pos&((1<<k)-1);pos+=k;return r
 d={}
 types=[read(16) for _ in range(37)]
 for i,count in enumerate(types):
  m=read(1)
  if m!=bool(count):raise ValueError(i,'mismatch',pos,count,m)
  if not m:continue
  mode=read(2)
  if mode==0:
   cells=[(read(8),read(8),read(8)) for _ in range(count)]
  elif mode==1:
   cells=[]
   for side in (0,1):
    if read(1)==0:continue
    x,w,z,h=read(8),read(8),read(8),read(8)
    cells+=[(x+k%(w+1),side,z+k//(w+1)) for k in range((w+1)*(h+1)) if w+h==0 or read(1)]
   if len(cells)!=count:raise ValueError(i,pos,side,x,w,z,h,len(cells),count)
  else:raise ValueError(i,'mode',mode,pos)
  d[i]=cells
 if v>>pos:raise ValueError('trailing',pos)
 return d
if __name__=='__main__':
 for f in sorted(Path('assets/original').glob('*.dat')):
  try:
   d=decode(f)
   if f.stem in ('level-01','intro1','intro5','level-15'):print(f.stem,{i:s[:8] for i,s in d.items()})
  except Exception as e:print(f.stem,e)
