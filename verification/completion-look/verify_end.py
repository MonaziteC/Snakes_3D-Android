import os,sys,subprocess,json,base64,re,struct,ctypes as C
from pathlib import Path
HERE=Path(__file__).resolve().parent
os.chdir(HERE.parent.parent)
base=Path('src/io/monazite/snakes')
launcher=(HERE/'MemLaunch.java').read_text()
fixture=(HERE/'EndAB.java').read_text()
def fd(s):
 f=os.memfd_create('java');os.write(f,s.encode());return f
S={}
def java(n,s):S[n]=s
stub=Path('verification/select-surface/check_scene.py').read_text()
exec(stub[stub.index("state=(src/"):stub.index('# Test only')].replace("state=(src/'Scene.java').read_text()","state=(base/'Scene.java').read_text()"),globals())
for f in base.glob('*.java'):
 n=f.stem
 if n not in ['Main','Scene','TouchProbe','OriginalHudVectors']:S['io.monazite.snakes.'+n]=f.read_text()
S['io.monazite.snakes.Scene']=(base/'Scene.java').read_text()
S['io.monazite.snakes.EndAB']=fixture
f=fd(launcher);fds=[f]
cmd=['java','-m','jdk.compiler/com.sun.tools.javac.launcher.Main','/proc/self/fd/'+str(f),'io.monazite.snakes.EndAB','']
for n,s in S.items():
 f=fd(s);fds.append(f);cmd.extend([n,'/proc/self/fd/'+str(f)])
z=subprocess.run(cmd,pass_fds=fds,stdout=subprocess.PIPE,check=True).stdout.decode()
caps={n:base64.b64decode(b) for n,b in [line.split(' ',1) for line in z.splitlines()]}
p=Path('verification/select-surface/check_pixels.py').read_text()
exec(p[:p.index("result={}")].replace('918','480').replace('2048','640').replace('uniform("f"),660','uniform("f"),64'))
def raster(raw):
 n,k=struct.unpack_from('>ii',raw);v=struct.unpack_from('>'+str(32+n+k)+'f',raw,8)
 for u,off in [('m',0),('mv',16)]:g("UniformMatrix4fv",None,I,I,I,P)(uniform(u),1,0,(F*16)(*v[off:off+16]))
 g("ClearColor",None,F,F,F,F)(0,0,0,1);g("Clear",None,U)(0x4100)
 for at,cnt,primitive in [(32,n,4),(32+n,k,1)]:
  if not cnt:continue
  vv=(F*cnt)(*v[at:at+cnt])
  g("VertexAttribPointer",None,U,I,U,I,I,P)(attr("p"),3,0x1406,0,24,vv)
  g("VertexAttribPointer",None,U,I,U,I,I,P)(attr("c"),3,0x1406,0,24,C.byref(vv,12))
  g("DrawArrays",None,U,I,I)(primitive,0,cnt//6)
 pix=(C.c_ubyte*(w*h*4))();g("ReadPixels",None,I,I,I,I,U,U,P)(0,0,w,h,0x1908,0x1401,pix)
 assert not g("GetError",U)()
 return list(zip(*[bytes(pix)[i::4] for i in range(3)])),n//6,k//6
for level in ('level-03','level-20'):
 vals={tag:raster(caps[level+'-'+tag]) for tag in ['before','complete','opening-same-pose']}
 a,b,c=map(lambda k:vals[k][0],['before','complete','opening-same-pose'])
 def counts(p):
  return (sum(r==g==b==0 for r,g,b in p),sum(r==g==b and r>6 for r,g,b in p),
    sum(max(r,g,b)-min(r,g,b)>15 for r,g,b in p))
 diff=sum(x!=y for x,y in zip(b,c))
 print(level,'state6 c64,c65 and registered intro (tris verts,line verts;black,gray,chroma):',
   [(v[1:],counts(v[0])) for v in vals.values()],'matched diff',diff)
 assert vals['before'][2]<vals['complete'][2] and vals['complete'][2]>0
 assert counts(b)[1]>counts(a)[1]
 assert diff==0
for level in ('level-10','bonus_01'):
 a=raster(caps[level+'-route-live'])
 b=raster(caps[level+'-route-unpainted'])
 diff=sum(x!=y for x,y in zip(a[0],b[0]))
 print(level,'registered live sweep vs unpainted actual ground pixels changed',diff,'vertices',a[1],b[1])
 assert diff>0
print('SIS_COMPLETION_REGISTERED_OPENING_FULL_SCENE_MESA_PASS')