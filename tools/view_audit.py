"""Audit S60 LUT loop over every possible index using vectorized instruction decoding.
Only the specific straight-line ddec loop body is executed; division import is modeled
as positive integer division. Matrix reference follows the verified call order, not a full ARM execution.
Requires numpy. Run intro_audit.py first for original trig table reference.
"""
from decode_game import payload,root
from hashlib import sha256
import struct,csv,random
import numpy as np
b=payload(); assert sha256(b).hexdigest()=='b9c9898ca0e4bbb8f5f9b513d5a59e8f304acb1f97d42848c4d5a5ea0a34fb02'
u=lambda a:struct.unpack_from('<I',b,a)[0]
M=0xffffffff
N=65536
# A lane represents one input index. Execute all non-branch instructions of one loop iteration.
r=[np.zeros(N,dtype=np.int64) for i in range(16)];r[4]=np.arange(N,dtype=np.int64);r[7][:]=15;r[8][:]=61440
r[6][:]=0x10000;r[13][:]=0x20000
memory={0x10000+0x26c:0x40000,0x10000+0x270:0x60000};tables={};z=np.zeros(N,dtype=bool);lt=z.copy()
def signed(v):return np.where(v>=0x80000000,v-0x100000000,v)
def sh(v,t,n):
    if t==0:return (v<<n)&M
    if t==1:return v>>(n or 32)
    if t==2:return (signed(v)>>(n or 32))&M
    assert n;return ((v>>n)|(v<<(32-n)))&M
for a in range(0xde1c,0xdf80,4):
    w=u(a);c=w>>28;mask={14:np.ones(N,dtype=bool),1:~z,11:lt}.get(c);assert mask is not None,(hex(a),c)
    def put(d,v):r[d]=np.where(mask,v,r[d])&M
    if a==0xde34:
        assert w==0xeb018066 and np.all(r[1]==15);put(0,r[0]//r[1]);continue
    if w&0x0f8000f0==0x00800090: # signed/unsigned long multiply
        assert not (w>>21&1);x=r[w&15];y=r[w>>8&15]
        if w>>22&1:x=signed(x);y=signed(y)
        v=x*y;put(w>>12&15,v&M);put(w>>16&15,(v>>32)&M);continue
    if w&0x0e0000f0==0x000000b0: # STRH immediate, no writeback
        assert not(w>>20&1) and w>>22&1
        addr=r[w>>16&15]+(((w>>8)&15)*16+(w&15));base=addr[0];assert np.array_equal(addr,base+2*np.arange(N));tables[int(base)]=r[w>>12&15].astype('<u2');continue
    if w&0x0c000000==0x04000000: # immediate stack load/store
        assert not(w>>25&1) and w>>24&1 and w>>23&1 and not(w>>21&1)
        addr=r[w>>16&15]+(w&4095);assert np.all(addr==addr[0]);addr=int(addr[0]);d=w>>12&15
        if w>>20&1:put(d,memory[addr])
        else:memory[addr]=np.where(mask,r[d],memory.get(addr,0))
        continue
    assert w&0x0c000000==0,(hex(a),hex(w))
    if w>>25&1:
        v=w&255;n=(w>>8&15)*2;v=((v>>n)|(v<<(32-n)))&M if n else v
    else:
        assert not(w&16);v=sh(r[w&15],w>>5&3,w>>7&31)
    x=r[w>>16&15];op=w>>21&15;d=w>>12&15
    if op==8:z=(x&v)==0;continue
    if op==10:z=x==v;lt=signed(x)<signed(np.asarray(v));continue
    out={0:lambda:x&v,4:lambda:x+v,12:lambda:x|v,13:lambda:v}[op]();put(d,out)
assert set(tables)=={0x40000,0x60000}
(root/'verification/framebuffer-lut-0.7.bin').write_bytes(tables[0x40000].tobytes()+tables[0x60000].tobytes())
# Verify independent algebra against actual instruction loop execution.
for i in range(N):
    a=i>>12;rgb=[i>>8&15,i>>4&15,i&15]
    assert tables[0x40000][i]==sum((x*((a<<12)//15)>>12)<<s for x,s in zip(rgb,[8,4,0]))
    assert tables[0x60000][i]==sum(min(x+a,15)<<s for x,s in zip(rgb,[8,4,0]))
# Pin the matrix callsites and operand order, no floating point camera fit.
checks={0x4fb8:0xe92d4070,0x6e304:0xe8b21008,0x6e310:0xe5919010,0x6e334:0xe1866a07,0x6e338:0xe5806000,0x625c:0xebfff9be,0x62e4:0xebfff94e,0x6370:0xebfff8dd,0x6404:0xebfff9bf,0x6410:0xebffff77,0x6438:0xebfffade,0x647c:0xebfffacd,0x64ac:0xebfffac1,0x6548:0xebfff903,0x65b0:0xebfff89b,0x65e8:0xe594017c,0x6608:0xe5940190,0x6618:0xebfff833,0x6654:0xebfffa57,0x66e4:0xebfffa33,0x6744:0xebfffa1b,0x1979c:0xeb002486,0x22aac:0xe3811a0e,0x22b10:0xe38cca01}
for a,w in checks.items():assert u(a)==w,(hex(a),hex(u(a)))
with (root/'verification/intro-trig-0.6.csv').open() as f:
    trig=[tuple(map(int,row[1:])) for row in list(csv.reader(f))[1:]]
I=np.eye(4,dtype=np.int64)*4096
def t(x,y,z):m=I.copy();m[:3,3]=[x,y,z];return m
def rot(axis,a):
    s,c=trig[a&4095];m=I.copy();i,j=[(1,2),(2,0),(0,1)][axis];m[i,i]=m[j,j]=c;m[i,j]=-s;m[j,i]=s;return m
def mul(a,b):return (a@b)>>12
rng=random.Random(0x63a8)
with (root/'verification/view-matrix-0.7.csv').open('w') as f:
    w=csv.writer(f)
    for n in range(512):
        a=[rng.randint(-200000,200000) for _ in range(17)]
        for i in [4,5,6,7,8,9,13,14,15]:a[i]=0 if rng.randrange(5)==0 else rng.randint(-4096,4096)
        x,y,z,zoom,rx,ry,rz,rx2,ry2,rz2,tx,ty,tz,ox,oy,oz,dx=a
        R=mul(rot(0,rx+ox),mul(rot(1,ry+oy),rot(2,rz+oz)))
        R2=mul(rot(0,rx2 if rx else 0),mul(rot(1,ry2),rot(2,rz2)))
        V=mul(t(tx+dx,ty,0),mul(R2,mul(t(0,0,zoom),mul(mul(t(0,0,tz),R),t(x,y,z)))))
        C=np.array([rng.randint(-8192,8192) for _ in range(16)],dtype=np.int64).reshape(4,4)
        w.writerow(a+V.flatten().tolist()+C.flatten().tolist()+mul(C,V).flatten().tolist())
# Execute the original 6e2fc matrix kernel for the 512 fixture pairs, instruction by instruction.
# Each lane is a matrix pair; the input/output memory addresses are constant across lanes.
with (root/'verification/view-matrix-0.7.csv').open() as f:
    cases=np.array([list(map(int,row)) for row in csv.reader(f)],dtype=np.int64)
K=len(cases)
regs=[np.zeros(K,dtype=np.int64) for _ in range(16)]
for i,v in enumerate([0x1000,0x2000,0x3000]):regs[i][:]=v
mem={0x2000+i*4:cases[:,17+i]&M for i in range(16)}
mem.update({0x3000+i*4:cases[:,33+i]&M for i in range(16)})
for a in range(0x6e300,0x6e674,4):
    w=u(a);assert w>>28==14
    def put(d,v):regs[d]=np.broadcast_to(np.asarray(v,dtype=np.int64)&M,(K,)).copy()
    if w&0x0f8000f0==0x00800090:
        x,y=regs[w&15],regs[w>>8&15]
        if w>>22&1:x,y=signed(x),signed(y)
        v=x*y;lo,hi=w>>12&15,w>>16&15
        if w>>21&1:v+=regs[lo]+(signed(regs[hi])<<32)
        put(lo,v&M);put(hi,(v>>32)&M);continue
    if w&0x0e000000==0x08000000:
        assert w>>20&1 and w>>23&1 and not(w>>24&1)
        rn=w>>16&15;addr=int(regs[rn][0])
        for d in range(16):
            if w>>d&1:put(d,mem[addr]);addr+=4
        if w>>21&1:put(rn,addr)
        continue
    if w&0x0c000000==0x04000000:
        assert w>>24&1 and w>>23&1 and not(w>>25&1) and not(w>>21&1)
        addr=int(regs[w>>16&15][0])+(w&4095);d=w>>12&15
        if w>>20&1:put(d,mem[addr])
        else:mem[addr]=regs[d].copy()
        continue
    assert w&0x0c000000==0
    if w>>25&1:
        v=w&255;n=(w>>8&15)*2;v=((v>>n)|(v<<(32-n)))&M if n else v
    else:
        assert not(w&16);v=sh(regs[w&15],w>>5&3,w>>7&31)
    op=w>>21&15;d=w>>12&15;x=regs[w>>16&15]
    put(d,{12:lambda:x|v,13:lambda:v}[op]())
out=np.stack([signed(mem[0x1000+i*4]) for i in range(16)],axis=1)
assert np.array_equal(out,cases[:,49:65])
print(f'ARM LUT loop: 65,536 inputs, 131,072 entries; all match. {len(checks)} callsite opcodes checked; 512 matrix compositions match ARM kernel 6e2fc (8192 elements).')
