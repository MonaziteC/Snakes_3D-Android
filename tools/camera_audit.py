"""Replay the camera front end 24ee0..256dc on a bounded ARM subset.
Original imports (float/double to int and signed division) and snake getters
447b0/44b44 are explicitly modeled at the ABI boundary. No full-engine claim.
"""
from decode_game import payload,root
from hashlib import sha256
from collections import Counter
import struct,random,csv
b=payload();assert sha256(b).hexdigest()=='b9c9898ca0e4bbb8f5f9b513d5a59e8f304acb1f97d42848c4d5a5ea0a34fb02'
M=0xffffffff
E,G,L,S=0x100000,0x120000,0x140000,0x180000
U=lambda a:struct.unpack_from('<I',b,a)[0]
def signed(x):return x if x<2**31 else x-2**32
class CPU:
 def __init__(self,mode,dispatch,use,level,fd,w,h,pos,ang,initial):
  self.r=[0]*16;self.r[0]=E;self.r[13]=S;self.mem={};self.n=self.z=self.c=self.v=False;self.pos=pos;self.ang=ang
  for a,v in [(E+0xe4,G),(E+0x100,L),(E+0xf8,mode),(E+0xf4,dispatch),(E+0xfc,use),(E+0xfd,fd),(E+0x108,0),(E+0x244,0x190000),(L+0x11c24,level),(G+0x148,w),(G+0x14c,h),(0x400000,w),(0x400004,h)]:self.put(a,v)
  for off,v in zip([0x17c,0x180,0x184],initial):self.put(G+off,v)
 def put(self,a,v):self.mem[a]=v&M
 def get(self,a):
  if a in self.mem:return self.mem[a]
  if 0<=a<len(b)-3:return U(a)
  return 0
 @staticmethod
 def shift(v,t,k,register=False):
  if register and k==0:return v
  if t==0:return (v<<k)&M
  if t==1:return v>>(k or 32)
  if t==2:return (signed(v)>>(k or 32))&M
  assert k; k%=32;return ((v>>k)|(v<<(32-k)))&M
 def run(self,start=0x24ee0,stop=0x256e0,stub_getters=True,budget=4000):
  r=self.r;p=start
  for _ in range(budget):
   if p==stop:return
   if stub_getters and p in (0x447b0,0x44b44):
    for i,x in enumerate(self.pos if p==0x447b0 else self.ang):self.put(r[1]+4*i,x)
    p=r[14];continue
   if p in (0x6df7c,0x6dfcc,0x6dfd4,0x6dfac,0x6dfb4):
    if p==0x6df7c:r[0]=int(struct.unpack('<f',struct.pack('<I',r[0]))[0])&M
    elif p==0x6dfcc:r[0]=int(struct.unpack('<d',struct.pack('<II',r[0],r[1]))[0])&M
    elif p==0x6dfac:r[0]=struct.unpack('<I',struct.pack('<f',signed(r[0])))[0]
    elif p==0x6dfb4:
     a,bf=(struct.unpack('<f',struct.pack('<I',r[i]))[0] for i in (0,1));self.c=a>=bf;self.z=a==bf;self.n=a<bf;self.v=False
    else:r[0]=(abs(signed(r[0]))//abs(signed(r[1]))*(-1 if (signed(r[0])<0)!=(signed(r[1])<0) else 1))&M
    p=r[14];continue
   w=U(p);cond=w>>28;r[15]=p+8;nxt=p+4
   ok=[self.z,not self.z,self.c,not self.c,self.n,not self.n,self.v,not self.v,self.c and not self.z,not self.c or self.z,self.n==self.v,self.n!=self.v,not self.z and self.n==self.v,self.z or self.n!=self.v,True,False][cond]
   if not ok:p=nxt;continue
   if w&0x0ffffff0==0x012fff10:p=r[w&15];continue
   if w&0x0e000000==0x0a000000:
    if w>>24&1:r[14]=p+4
    d=w&0xffffff;d=d if d<0x800000 else d-0x1000000;p=p+8+4*d;continue
   if w&0x0f8000f0==0x00800090:
    lo=w>>12&15;hi=w>>16&15;x=r[w&15];y=r[w>>8&15]
    if w>>22&1:x=signed(x);y=signed(y)
    v=x*y
    if w>>21&1:v+=(r[hi]<<32)|r[lo]
    r[lo]=v&M;r[hi]=(v>>32)&M;p=nxt;continue
   if w&0x0fc000f0==0x00000090:
    d=w>>16&15;v=r[w&15]*r[w>>8&15];r[d]=(v+(r[w>>12&15] if w>>21&1 else 0))&M;p=nxt;continue
   if w&0x0e000000==0x08000000:
    base=w>>16&15;regs=[i for i in range(16) if w>>i&1];up=w>>23&1;pre=w>>24&1
    a=r[base]+(4 if pre else 0) if up else r[base]-4*len(regs)+(0 if pre else 4)
    end=r[base]+(4 if up else -4)*len(regs)
    for i in regs:
     if w>>20&1:r[i]=self.get(a)
     else:self.put(a,r[i])
     a+=4
    if w>>21&1:r[base]=end
    p=r[15] if 15 in regs and w>>20&1 else nxt;continue
   if w&0x0c000000==0x04000000:
    base=w>>16&15;d=w>>12&15
    if w>>25&1:
     assert not(w&16),(hex(p),hex(w));offset=self.shift(r[w&15],w>>5&3,w>>7&31)
    else:offset=w&4095
    offset*=1 if w>>23&1 else -1;a=(r[base]+offset if w>>24&1 else r[base])&M
    if w>>20&1:r[d]=self.get(a)&(255 if w>>22&1 else M)
    else:self.put(a,r[d]&(255 if w>>22&1 else M))
    if w>>21&1 or not(w>>24&1):r[base]=(r[base]+offset)&M
    p=(r[15]-0x8000 if base==15 and w>>25&1 else r[15]) if d==15 and w>>20&1 else nxt;continue
   assert w&0x0c000000==0,(hex(p),hex(w))
   if w>>25&1:
    v=w&255;k=(w>>8&15)*2;v=((v>>k)|(v<<(32-k)))&M if k else v
   else:
    v=r[w&15];k=w>>7&31;t=w>>5&3
    if w&16:k=r[w>>8&15]&255;v=self.shift(v,t,k,True)
    else:v=self.shift(v,t,k)
   op=w>>21&15;x=r[w>>16&15];d=w>>12&15
   if op in (2,10):out=x-v
   elif op==3:out=v-x
   elif op in (4,11):out=x+v
   elif op in (0,8):out=x&v
   elif op==1:out=x^v
   elif op==14:out=x&~v
   elif op==12:out=x|v
   elif op==13:out=v
   elif op==15:out=~v
   else:raise AssertionError((hex(p),hex(w),op))
   val=out&M
   if w>>20&1 or op in (8,10,11):
    self.z=val==0;self.n=bool(val>>31)
    if op in (2,10):self.c=x>=v;self.v=bool(((x^v)&(x^val))>>31)
    elif op==3:self.c=v>=x;self.v=bool(((v^x)&(v^val))>>31)
    elif op in (4,11):self.c=out>M;self.v=bool(((~(x^v))&(x^val))>>31)
   if op not in (8,10,11):r[d]=val
   p=r[15] if d==15 and op not in (8,10,11) else nxt
  raise AssertionError('instruction budget')
if __name__=='__main__':
 # Pin DAT mode load and original scale literals and source boundaries.
 assert U(0x3b638)==0xe5860c24 and U(0x25444)==0x44b33333 and U(0x22da0)==0x51eb851f
 with (root/'verification/camera-levels-0.8.csv').open('w') as f:
  wr=csv.writer(f);wr.writerow(['map','terrain_mode','camera_byte','normalized_camera_mode']);counts=Counter()
  for p in sorted((root/'assets/original').glob('*.dat')):
   raw=p.read_bytes();q=5+3*int.from_bytes(raw[3:5],'little');v=int.from_bytes(raw[q:q+49],'little');terrain=(v>>1)&255;mode=(v>>(1+47*8))&255;counts[mode]+=1;wr.writerow([p.stem,terrain,mode,mode if mode in (0,6,7,10) else 7])
 print('DAT camera bytes:',dict(counts))
 # Cross mode, screen, fd, selection, random snake inputs and existing angles.
 rng=random.Random(0x24ee0);n=0
 with (root/'verification/camera-front-0.8.csv').open('w') as f:
  wr=csv.writer(f)
  for w,h in [(240,320),(320,240),(208,176),(176,208)]:
   for mode in (0,6,7,10,1,15):
    for use in (0,1):
     for fd in (0,1):
      for trial in range(6):
       level=mode if trial%2==0 else rng.choice([0,6,7,10,1,15]);dispatch=rng.randrange(9);pos=[rng.randrange(-160000,160000) for _ in range(3)];ang=[rng.randrange(-4096,4097) for _ in range(3)];initial=[rng.randrange(-4096,4097) for _ in range(3)]
       cpu=CPU(mode,dispatch,use,level,fd,w,h,pos,ang,initial);cpu.run()
       offs=[(E,x) for x in [0xf8,0xf4,0x254,0x258]]+[(G,x) for x in [0x18c,0x100,0x29c,0x94,0xa4,0xdc,0xf0,0x168,0x16c,0x170,0x178,0x17c,0x180,0x184,0x190,0x1a0,0x1a4,0x1a8,0x1b0]]+[(G,0x88+i*4) for i in range(16)]
       wr.writerow([mode,dispatch,use,level,fd,w,h]+pos+ang+initial+[signed(cpu.get(a+o)) for a,o in offs]);n+=1
 print(n,'bounded ARM front-end executions; getter outputs and imported conversions modeled')
