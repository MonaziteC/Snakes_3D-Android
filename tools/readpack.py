from pathlib import Path
import zlib,struct

for i in range(1,6):
 p=Path('verification',str(i)+'.pak').read_bytes()
 b=zlib.decompress(p[53:])
 print(len(b),b[:32])
 for row in struct.iter_unpack('<8I',b[:int.from_bytes(b[4:8],'little')]):
  n,a,_,s,d,*_=row
  f=b[a:a+n].rstrip(b'\0').decode()
  assert '/' not in f and '\\' not in f
  path=Path('assets/original',f.lower())
  assert path.read_bytes()==b[d:d+s]
