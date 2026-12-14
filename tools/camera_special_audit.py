"""Execute original secondary dispatches with synthetic object, ring and level state; no getter stubs."""
from camera_target_audit import *
from camera_chain_audit import FIELDS
OBJ=0x220000; LIST=0x221000; RINGS=0x230000; RECORDS=0x240000

def main():
 n=0
 with (root/'verification/camera-special-0.10.csv').open('w') as f:
  w=csv.writer(f)
  for tm in (2,3,7):
   for dispatch in (3,4,5,7,8):
    for trial in range(24):
     width=8;height=12;cx=4;cz=6;header=3 if trial%2 else 0;bend=[0,128,511,512,900,1024][trial%6];pos=[rng.randrange(8192,20480),rng.randrange(-4096,4097),rng.randrange(8192,40960)];delta=[rng.randrange(-4096,4097) for _ in range(3)];angles=[rng.randrange(-4096,4097) for _ in range(3)];da=[rng.randrange(-4096,4097) for _ in range(3)];weight=rng.randrange(4097);extra=rng.randrange(-2048,2049)
     c=fixture(tm,width,height,cx,cz,header,cx<<12,cz<<12,1,bend,pos,delta,angles,da,weight,extra,[0]*((width+3)*16));c.put(L+0x304,0);c.put(L+0x2f8,4);run(c,0x341c0,L)
     for a,v in [(E+0x244,B),(E+0xf8,99),(E+0xfc,0),(E+0xfd,0),(E+0xf4,dispatch),(L+0x11c04,LIST),(LIST,OBJ),(L+0x34,RECORDS),(B+0x17c,RINGS)]:c.put(a,v)
     obj=[rng.randrange(4096,24576),rng.randrange(-4096,4097),rng.randrange(4096,40960),4096];typ=[1,2,4,8,129,130,131,132,133,134,999][trial%11];c.put(OBJ+0x214,typ)
     for i,v in enumerate(obj):c.put(OBJ+0x25c+i*4,v)
     tail=[rng.randrange(4096,24576),rng.randrange(-4096,4097),rng.randrange(4096,40960)];ta=[rng.randrange(-4096,4097) for _ in range(2)];head=trial;length=8;c.put(B+4,head);c.put(B+0x180,length);ring=RINGS+((head-length+1)&63)*88
     for i,v in enumerate(tail):c.put(ring+16+i*4,v)
     for i,v in enumerate(ta):c.put(ring+32+i*4,v)
     target=[rng.randrange(-40960,40961) for _ in range(3)]+[4096];rec=RECORDS+1884*(trial%5);c.put(rec+55,1);c.put(rec+712,77824)
     for i,v in enumerate(target):c.put(rec+20+i*4,v)
     init=[rng.randrange(-2048,2049) for _ in FIELDS];init[3]=rng.randrange(10000,42000)
     for o,v in zip(FIELDS,init):c.put(G+o,v)
     mat=[rng.randrange(-4096,4097) for _ in range(16)]
     for i,v in enumerate(mat):c.put(G+0xc8+i*4,v)
     run(c,0x24ee0,E)
     w.writerow([tm,dispatch,width,height,cx,cz,header,bend,weight,extra,typ,head,length]+pos+delta+angles+da+obj+tail+ta+target+init+mat+[signed(c.get(G+o)) for o in FIELDS]+[signed(c.get(G+0x108+i*4)) for i in range(16)]+[signed(c.get(G+0x48+i*4)) for i in range(16)]);n+=1
 print(n,'special dispatches executed with original object/ring/level getters')
if __name__=='__main__':main()
