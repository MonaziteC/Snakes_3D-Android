"""Replay the exact direction-retry ARM machine words from the SIS E32 payload.
Source: archive/raw/6r45_1b.exe, ref f7cec5b06751f58d28d2004c7e7943d8d1a0a532.
Only the bounded, call-free block is interpreted; no whole-game emulation.
"""
import csv
from pathlib import Path
WORDS='''
42fb0 e3590001
42fb4 d5940008
42fb8 d5840010
42fbc e5940010
42fc0 e3500082
42fc4 0a00003a
42fc8 ca000011
42fcc e3500004
42fd0 0a000023
42fd4 ca000007
42fd8 e3500001
42fdc 0a000018
42fe0 e3500002
42fe4 1a00001a
42fe8 e3570000
42fec 0a000016
42ff0 e3a00008
42ff4 ea000015
42ff8 e3500008
42ffc 0a00001b
43000 e3500081
43004 1a000012
43008 e3570000
4300c 0a00000a
43010 ea000025
43014 e3500083
43018 0a00001a
4301c e3500084
43020 0a00001f
43024 e3500085
43028 0a000019
4302c e3500086
43030 1a000007
43034 e3570000
43038 0a000023
4303c e3a00084
43040 ea000002
43044 e3570000
43048 0affffe8
4304c e3a00004
43050 e5840010
43054 e3590001
43058 d2277001
4305c e2899001
43060 ea00001e
43064 e3570000
43068 1a000004
4306c ea000001
43070 e3570000
43074 0a000001
43078 e3a00001
4307c eafffff3
43080 e3a00002
43084 eafffff1
43088 e3570000
4308c 1a00000c
43090 ea000001
43094 e3570000
43098 0a000007
4309c e3a00082
430a0 eaffffea
430a4 e3570000
430a8 1a000007
430ac e3a00086
430b0 eaffffe6
430b4 e3570000
430b8 0a000001
430bc e3a00083
430c0 eaffffe2
430c4 e3a00085
430c8 eaffffe0
430cc e3a00081
430d0 eaffffde
'''
words={int(a,16):int(b,16) for a,b in map(str.split,WORDS.strip().splitlines())}
MASK=0xffffffff

def execute(current,requested,side,attempt):
    r=[0]*16; r[4]=0x1000; r[7]=side; r[9]=attempt
    mem={8:current,16:requested}; n=z=c=v=False; pc=0x42fb0
    for _ in range(100):
        if pc==0x430e0: return mem[16],r[7],r[9]
        a=pc; x=words[pc]; pc+=4
        if not [z,not z,c,not c,n,not n,v,not v,c and not z,not c or z,n==v,n!=v,not z and n==v,z or n!=v,True,False][x>>28]:continue
        if x&0x0e000000==0x0a000000:
            off=x&0xffffff
            if off&0x800000:off-=1<<24
            pc=a+8+off*4;continue
        rd=(x>>12)&15;rn=(x>>16)&15
        if x&0x0c000000==0x04000000:
            assert rn==4
            if x&0x100000:r[rd]=mem[x&4095]
            else:mem[x&4095]=r[rd]
            continue
        op=(x>>21)&15
        if x&0x02000000:
            rot=((x>>8)&15)*2;rhs=x&255
            if rot:rhs=((rhs>>rot)|(rhs<<(32-rot)))&MASK
        else:
            assert not x&0xff0;rhs=r[x&15]
        lhs=r[rn]
        if op==1:r[rd]=lhs^rhs
        elif op==4:r[rd]=(lhs+rhs)&MASK
        elif op==10:
            t=(lhs-rhs)&MASK;z=t==0;n=bool(t&0x80000000);c=lhs>=rhs;v=bool((lhs^rhs)&(lhs^t)&0x80000000)
        elif op==13:r[rd]=rhs
        else:raise ValueError(hex(a))
    raise RuntimeError('step limit')

if __name__=='__main__':
    out=Path(__file__).with_name('arm-direction-reference.csv')
    dirs=[1,2,4,8,129,130,131,132,133,134]
    count=0
    with out.open('w',newline='') as f:
        wr=csv.writer(f);wr.writerow(['current','requested','side','attempt','result','next_side','next_attempt'])
        for a in dirs:
            for b in dirs:
                for side in range(2):
                    for attempt in range(6):
                        wr.writerow([a,b,side,attempt,*execute(a,b,side,attempt)]);count+=1
    print(f'Original ARM direction block: {count} cases')
