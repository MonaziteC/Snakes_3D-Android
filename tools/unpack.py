import re, struct, zlib, pathlib
pathlib.Path('verification/raw').mkdir(exist_ok=True)
src=next(pathlib.Path('archive').glob('*.sis')).read_bytes()
ctl=zlib.decompress(src[68:])
names=[v.decode('utf-16le').split('\\')[-1] for v in re.findall(rb'!\x00:\x00(?:[\x20-\x7e]\x00)+',ctl)]
p=4016
for i,n in enumerate(names):
 length,t,size,algo,rawsz=struct.unpack_from('<IIIIQ',src,p)
 data=src[p+24:p+12+size]
 if algo:data=zlib.decompress(data)
 assert len(data)==rawsz
 if i<4 or n.endswith('pakc'):print(i,n,len(data),data[:72])
 assert pathlib.Path('archive/raw',n).read_bytes()==data
 pathlib.Path('verification/raw',n).write_bytes(data)
 p+=4+((length+3)&~3)
print(len(names),p,len(src))
