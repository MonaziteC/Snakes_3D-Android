"""Read this release's E32Image compressed payload. Format reference: EKA2L1 common/flate."""
from pathlib import Path
import struct, hashlib
root=Path(__file__).resolve().parents[1]
def payload():
    exe=(root/'archive/raw/6r45_1b.exe').read_bytes()
    assert exe[16:20]==b'EPOC' and len(exe)==237918
    start=struct.unpack_from('<I',exe,100)[0]
    size=struct.unpack_from('<I',exe,124)[0]
    bits=''.join(format(c,'08b') for c in exe[start:])
    pos=0
    def table(lens):
        codes={}
        n=0
        for k in range(1,max(lens)+1):
            n*=2
            for i,l in enumerate(lens):
                if l==k:
                    codes[format(n,'0%db'%k)]=i
                    n+=1
        assert n==1<<max(lens)
        def symbol():
            nonlocal pos
            for k in range(1,28):
                v=codes.get(bits[pos:pos+k])
                if v is not None:
                    pos+=k
                    return v
            raise ValueError('bad prefix')
        return symbol
    code=table([2,3,2,3,4,4,5,6,6,6,7,7,7,7,8,8,8,9,10,11,12,14,15,15,15,15,15,16,16])
    seq=list(range(28))
    widths=[]
    r=0
    while len(widths)+r<329:
        v=code()
        if v<2:
            r=r*2+1+v
        else:
            widths.extend([seq[0]]*r)
            r=0
            seq.insert(0,seq.pop(v-1))
            widths.append(seq[0])
    widths.extend([seq[0]]*r)
    literal=table(widths[:285])
    distance=table(widths[285:])
    def value(v):
        nonlocal pos
        if v<8:return v
        k=v//4-1
        pos+=k
        return ((4+v%4)<<k)+int(bits[pos-k:pos],2)
    out=bytearray()
    while len(out)<=size:
        c=literal()
        if c==284:break
        if c<256:out.append(c)
        else:
            n=value(c-256)+3
            off=value(distance())+1
            for _ in range(n):out.append(out[-off])
    assert len(out)==size
    return bytes(out)
if __name__=='__main__':
    b=payload()
    print(len(b),hashlib.sha256(b).hexdigest())
    (root/'build').mkdir(exist_ok=True)
    (root/'build/game.bin').write_bytes(b)
