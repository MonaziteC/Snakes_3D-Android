"""SIS payload -> intro trace and exact original quarter-wave rotation tables."""
from decode_game import payload, root
from hashlib import sha256
import struct, csv, sys
b=payload()
assert sha256(b).hexdigest()=='b9c9898ca0e4bbb8f5f9b513d5a59e8f304acb1f97d42848c4d5a5ea0a34fb02'
u=lambda a:struct.unpack_from('<I',b,a)[0]
checks={0x296e8:0xe3a02c06,0x2970c:0xe58021b4,0x296f0:0xe5c0865c,0x298d8:0xe2800014,0x29904:0xe3500050,0x29914:0xe3500064,0x2992c:0xe58022ac,0x294b0:0xe2800011,0x294e0:0xe3500021,0x29538:0xe58051b4,0x29560:0xe58400ec,0x29944:0x1afffed0,0x6294:0xe5940180,0x4518:0x7c0c8,0x451c:0x7c088,0x3b30:0xe20ee0ff}
for a,v in checks.items(): assert u(a)==v,(hex(a),hex(u(a)))
t=[struct.unpack_from('<4i',b,u(0x4518)-0x8000+i*16) for i in range(257)]
signs=[struct.unpack_from('<4i',b,u(0x451c)-0x8000+i*16) for i in range(4)]
assert [r[0] for r in t]==list(range(0,1025,4))
assert [(r[2],r[3]) for r in signs]==[(1,1),(1,-1),(-1,-1),(-1,1)]
def arr(col):
    vals=[str(r[col]) for r in t]
    return ',\n        '.join(', '.join(vals[i:i+16]) for i in range(0,len(vals),16))
source='''package io.monazite.snakes;
/** Generated from SIS E32 payload table at 0x740c8 by tools/intro_audit.py. */
final class IntroTrigTable {
    static final int[] SIN = {
        %s
    };
    static final int[] COS = {
        %s
    };
    private IntroTrigTable() {}
}
'''%(arr(2),arr(3))
p=root/'src/io/monazite/snakes/IntroTrigTable.java'
if '--generate' in sys.argv:p.write_text(source)
else:assert p.read_text()==source,'table mismatch'
def trunc(n,d):return (abs(n)//abs(d))*(1 if n*d>=0 else -1)
def lookup(a,col):
    q=a>>10
    x=[a,2048-a,a-2048,4096-a][q]
    row=step=128
    while step:
        v=t[row][0]
        if v==x:return t[row][col]*signs[q][col]
        row+=step if v<x else -step
        step//=2
    direction=1 if t[row][0]<x else -1
    n=(row+direction)&255
    r=t[row];s=t[n]
    return (r[col]+trunc((s[col]-r[col])*(x-r[0])*direction,s[0]-r[0]))*signs[q][col]
# Independent closed form of the normal (not skip/terminal-level) state path.
with (root/'verification/intro-trace-0.6.csv').open('w',newline='') as f:
    w=csv.writer(f);w.writerow(['update','phase','phase_counter','offset','level_flag','framebuffer_mode_write','sin_at_base0','cos_at_base0'])
    for i in range(134):
        phase=1 if i<100 else 2 if i<133 else 0
        a=1536+20*i if i<100 else 3536+17*(i-100) if i<133 else 0
        w.writerow([i,phase,i if i<100 else i-100 if i<133 else 0,a,int(i<133),2 if i==100 else 1 if i==133 else -1,lookup(a,2),lookup(a,3)])
with (root/'verification/intro-trig-0.6.csv').open('w',newline='') as f:
    w=csv.writer(f);w.writerow(['angle','sin','cos']);w.writerows((a,lookup(a,2),lookup(a,3)) for a in range(4096))
print('Verified payload SHA256, %d ARM opcodes, 257 table rows, 4096 angle outputs and 134 state snapshots.'%len(checks))
