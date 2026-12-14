from dat import *
from collections import Counter
for code in range(6):
 c=Counter()
 for p in Path('assets/original').glob('*.dat'):
  d=decode(p);b=p.read_bytes();n=b[0]
  if bool(b[5+3*int.from_bytes(b[3:5],'little')]&1)!=(code>0): continue
  a=set(d.get(4,[])+d.get(5,[])+d.get(6,[]))
  for i in [4,5,6]:
   for x,y,z in d.get(i,[]):
    dx=1 if z%2==code%2 else -1
    diff=[(1,0),(-1,0),(0,1),(0,-1)]+([ (dx,1),(dx,-1)]if 0<code<3 else ([(1,1 if x%2==code%2 else -1),(-1,1 if x%2==code%2 else -1)]if code>=3 else []))
    c[(i,sum(((x+xx)%n,y,(z+zz)%n) in a for xx,zz in diff))]+=1
 print(code,c)
