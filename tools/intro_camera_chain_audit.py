"""Normal intro camera sequence, ARM camera + rotation snippets, synthetic 267dc outputs.
The entire game state machine and renderer are not emulated."""
from camera_target_audit import *
from camera_chain_audit import FIELDS

def segment(c,begin,end):
 c.r=[0]*16;c.r[4]=E;c.r[13]=S;c.run(begin,end,False,1000)

with (root/'verification/intro-camera-chain-0.10.csv').open('w') as f:
 w=csv.writer(f)
 for tm in (2,3,7):
  width,height,cx,cz,header=8,12,4,6,0;bend=1024 if tm==7 else 0
  c=fixture(tm,width,height,cx,cz,header,cx<<12,cz<<12,1,bend,[0]*3,[0]*3,[0]*3,[0]*3,0,0,[0]*((width+3)*16));c.put(L+0x2f8,4);run(c,0x341c0,L)
  c.put(E+0x244,B);c.put(E+0xfc,1);c.put(L+0x11c24,6);c.put(E+0xfd,1)
  # constructor selected slice uses r4=gfx and r5=0; original 0.9 audit equivalent values.
  c.r=[0]*16;c.r[4]=G;c.r[7]=4096;c.r[8]=S+24;c.r[13]=S;c.run(0xdfb8,0xe124,False,5000)
  run(c,0x26c30,E)
  for tick in range(134):
   pos=[rng.randrange(8192,20480),rng.randrange(-4096,4097),rng.randrange(8192,40960)];delta=[rng.randrange(-2048,2049) for _ in range(3)];ang=[rng.randrange(-2048,2049) for _ in range(3)];da=[rng.randrange(-2048,2049) for _ in range(3)];weight=rng.randrange(4097);extra=rng.randrange(-1024,1025)
   for off,vec in [(0x7c,pos),(0xd4,delta),(0x8c,ang),(0xe4,da)]:
    for i,v in enumerate(vec):c.put(B+off+i*4,v)
   c.put(B+0xc80,weight);c.put(B+0x160,extra)
   if tick>0:segment(c,0x298d0 if tick<=100 else 0x294a8,0x298f0 if tick<=100 else 0x294c8)
   run(c,0x24ee0,E)
   if tick==0:c.put(G+0x1b4,1536)
   if tick==133:c.put(G+0x1b4,0)
   w.writerow([tm,tick,width,height,cx,cz,header,bend,weight,extra]+pos+delta+ang+da+[signed(c.get(G+o)) for o in FIELDS]+[signed(c.get(G+0x48+i*4)) for i in range(16)])
print('402 sequential original camera calls, 3 normal intro sequences (synthetic world update outputs)')
