"""SIS raw camera getter audit. Execute ARM getter and terrain sampling functions;
external float conversion/division imports retain existing camera_audit models.
The level's matrix array and snake fields are synthetic ABI fixtures, not game replay.
"""
from camera_audit import CPU,b,U,signed,root,E,G,L,S
import csv,random,struct
B=0x190000; O=0x1a0000; A=0x1b0000; END=0x1f0000
rng=random.Random(0x447b0)
def run(cpu,addr,*args):
 cpu.r=[0]*16;cpu.r[:len(args)]=args;cpu.r[13]=S;cpu.r[14]=END
 cpu.run(addr,END,False,250000)
 return cpu.r[0]
def fixture(mode,width,height,cx,cz,header,originx,originz,flag,bend,pos,delta,angles,da,weight,extra,cols):
 c=CPU(6,0,1,6,1,240,320,[0]*3,[0]*3,[0]*3)
 # E32 table pointer literals are linked at 0x8000. Materialize just the two real data tables at their linked addresses.
 for a in range(0x74088,0x740c8+257*16,4): c.put(a+0x8000,U(a))
 for o,v in [(0xc,width),(0x14,height),(0x18,cx),(0x1c,cz),(0x11b4c,header),(0x2e0,originx),(0x2e8,originz),(0x2f0,mode),(0x2fc,flag),(0x300,bend),(0x308,A)]:c.put(L+o,v)
 for o,v in [(0x664,L),(0xc80,weight),(0x160,extra)]:c.put(B+o,v)
 for o,vec in [(0x7c,pos),(0xd4,delta),(0x8c,angles),(0xe4,da)]:
  for i,v in enumerate(vec):c.put(B+o+i*4,v)
 for i,v in enumerate(cols):c.put(A+i*4,v)
 return c

def main():
 n=0
 with (root/'verification/camera-target-0.9.csv').open('w') as f:
  w=csv.writer(f)
  for mode in range(10):
   for trial in range(48):
    width=8;height=12;cx=4;cz=6;header=3 if trial%2 else 0;originx=(cx<<12)+(0 if trial%3==0 else 1200);originz=(cz<<12)+(0 if trial%3==0 else -1700);flag=trial%2;bend=rng.randrange(0,4097)
    pos=[rng.randrange(8192,20480),rng.randrange(-4096,4097),rng.randrange(8192,40960)];delta=[rng.randrange(-4096,4097) for _ in range(3)];angles=[rng.randrange(-4096,4097) for _ in range(3)];da=[rng.randrange(-4096,4097) for _ in range(3)];weight=rng.randrange(4097);extra=rng.randrange(-2048,2049)
    # mode 6 inverse-tangent input is fixed at 1024 and real trig table; column samples intentionally nontrivial.
    cols=[rng.randrange(-10000,10001) for _ in range((width+2)*16)]
    c=fixture(mode,width,height,cx,cz,header,originx,originz,flag,bend,pos,delta,angles,da,weight,extra,cols)
    run(c,0x447b0,B,O);p=[signed(c.get(O+4*i)) for i in range(4)]
    run(c,0x44b44,B,O+16);a=[signed(c.get(O+16+4*i)) for i in range(3)]
    w.writerow([mode,width,height,cx,cz,header,originx,originz,flag,bend,weight,extra]+pos+delta+angles+da+cols+p+a);n+=1
 print(n,'complete ARM getter pairs (synthetic struct fields and column matrices)')
if __name__=='__main__':main()
