import struct,ctypes as C
from pathlib import Path
icu=C.CDLL('libicuuc.so.76').ucnv_convert_76
def texts(p):
 b=p.read_bytes()
 t=struct.unpack('<%dH'%((len(b)-int.from_bytes(b[-2:],'little'))//2),b[int.from_bytes(b[-2:],'little'):])
 for i in range(len(t)-1):
  data=b[t[i]:t[i+1]]
  if b[19+i//8]>>(i%8)&1:
   out=b'';compressed=True
   while data:
    n=data[0];data=data[1:]
    if n>=128:n=((n&127)<<8)+data[0];data=data[1:]
    s=data[:n];data=data[n:]
    if compressed and s:
     buf=C.create_string_buffer(4096);err=C.c_int(0)
     ln=icu(b'UTF-16LE',b'SCSU',buf,4096,s,n,C.byref(err))
     assert err.value<=0
     s=(b'\xab' if len(out)%2 else b'')+buf.raw[:ln]
    out+=s;compressed=not compressed
   data=out
  yield data[2:].decode('utf-16le','replace') if len(data)>1 and len(data)==data[0]*2+2 else ''
if __name__=='__main__':
 en=list(texts(Path('archive/raw/6r45_1b.r01')))
 zh=list(texts(Path('archive/raw/6r45_1b.r31')))
 for i,(a,b) in enumerate(zip(en,zh),1):
  if 47<i<135 or 0x15b<=i<=0x18c:print(i,a,b)
