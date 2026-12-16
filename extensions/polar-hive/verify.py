"""Structural and oriented route audit for generated Android asset."""
from collections import deque
from pathlib import Path
from struct import unpack_from
import sys
raw=Path(sys.argv[1]).read_bytes()
n,spawn,dirs,limit,goal,base,heading,*_=unpack_from('>12H',raw)
assert (n,dirs,limit,goal,base,heading)==(48,3,150,22000,50,135)
area=n*n; m=raw[56:56+2*area];off=56+2*area
count,=unpack_from('>H',raw,off);off+=2
rs=[]
for _ in range(count):
 k,=unpack_from('>H',raw,off);off+=2
 rs.append(unpack_from(f'>{k}H',raw,off));off+=2*k
assert len(raw)-off==6*area+2 and raw[-2:]==bytes([2,0])
def step(i,h):
 z,x=divmod(i-area,n)
 if h==0:x+=1
 elif h==3:x-=1
 else:
  x+=(z&1)-(h in (2,4));z+=1 if h<3 else -1
 if not(0<=x<n and 0<=z<n):return -1
 return area+z*n+x
def safe(i):return i>=area and 0<=m[i]!=8 and m[i]!=2
def seek(start,destination):
 q=deque([(start,0)])
 seen={start}
 while q:
  (i,h),length=q.popleft()
  if (i,h)==destination:return length
  for k in ((h-1)%6,h,(h+1)%6):
    j=step(i,k)
    s=(j,k)
    if safe(j) and s not in seen:seen.add(s);q.append((s,length+1))
 raise ValueError((start,destination))
prev=(spawn,3)
moves=0
# Goal pacing approximation (no collision with trailing body or hunter simulation).
for ri in [2,0,4,5,8,6,1,7,12,13,14,15,16,17]:
 r=rs[ri]
 d=[next(h for h in range(6) if step(a,h)==b) for a,b in zip(r,r[1:])]
 assert all((b-a)%6 in (0,1,5) for a,b in zip(d,d[1:])),(ri,d)
 # Enter from the same native heading as the route direction.
 moves+=seek(prev,(r[0],d[0]))+len(d)
 prev=(r[-1],d[-1])
 print(ri,'valid',len(r),moves)
assert not any(m[:area]), "unused face must not mark active cells as gaps"
i=spawn
for _ in range(12):
 i=step(i,3)
 assert m[i]==0
print('Orientable 14-path layout:',moves,'moves; spawn has ≥12 westward clear cells.')
