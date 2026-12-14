"""Run original 341c0 -> 26c30 (optional) -> 24ee0 -> 63a8 through the actual ARM
instructions. Input snake fields, dimensions, projection seed and update timing are
fixtures, not a full original game trace. No stubs for getters, terrain or matrices."""
from camera_target_audit import *
FIELDS=[0x168,0x16c,0x170,0x178,0x17c,0x180,0x184,0x190,0x194,0x198,0x1a0,0x1a4,0x1a8,0x1b0,0x1b4,0x1b8,0x1c0]
def main():
 n=0
 with (root/'verification/camera-chain-0.9.csv').open('w') as f:
  w=csv.writer(f)
  for tm in (2,3,7):
   for cm in (0,6,7,10):
    for sw,sh in ((240,320),(320,240),(208,176)):
     for trial in range(6):
      width=8;height=12;cx=4;cz=6;header=3 if trial%2 else 0;originx=cx<<12;originz=cz<<12;flag=1;bend=[0,128,511,512,900,4096][trial];inc=0;rem=4
      pos=[rng.randrange(8192,20480),rng.randrange(-4096,4097),rng.randrange(8192,40960)];delta=[rng.randrange(-4096,4097) for _ in range(3)];angles=[rng.randrange(-4096,4097) for _ in range(3)];da=[rng.randrange(-4096,4097) for _ in range(3)];weight=rng.randrange(4097);extra=rng.randrange(-2048,2049)
      c=fixture(tm,width,height,cx,cz,header,originx,originz,flag,bend,pos,delta,angles,da,weight,extra,[0]*((width+3)*16));c.put(L+0x304,inc);c.put(L+0x2f8,rem);run(c,0x341c0,L)
      for a,v in [(E+0x244,B),(E+0xf8,cm),(E+0xf4,{0:1,6:0,7:0,10:2}[cm]),(L+0x11c24,cm),(G+0x148,sw),(G+0x14c,sh),(0x400000,sw),(0x400004,sh)]:c.put(a,v)
      init=[rng.randrange(-2048,2049) for _ in FIELDS];init[14]=1536+20*trial
      for o,v in zip(FIELDS,init):c.put(G+o,v)
      mat=[rng.randrange(-4096,4097) for _ in range(16)]
      for i,v in enumerate(mat):c.put(G+0xc8+i*4,v)
      reset=trial%3==0;fd=trial%3!=2
      c.put(E+0xfd,int(fd))
      if reset:run(c,0x26c30,E)
      run(c,0x24ee0,E)
      w.writerow([tm,cm,sw,sh,width,height,cx,cz,header,originx,originz,flag,bend,inc,rem,weight,extra,int(reset),int(fd)]+pos+delta+angles+da+init+mat+[signed(c.get(G+o)) for o in FIELDS]+[signed(c.get(G+0xc8+i*4)) for i in range(16)]+[signed(c.get(G+0x108+i*4)) for i in range(16)]+[signed(c.get(G+0x48+i*4)) for i in range(16)]);n+=1
 print(n,'full camera chain executions, no modeled getter/matrix functions')
if __name__=='__main__':main()
