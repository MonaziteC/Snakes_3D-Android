import pathlib,struct,re,ctypes as C,sys,os
base=pathlib.Path(sys.argv[1]); os.chdir(pathlib.Path(__file__).resolve().parents[2])
script=pathlib.Path('verification/select-surface/check_pixels.py').read_text().split('result={}')[0]
a=script.index('from PIL')
b=script.index('program=g("CreateProgram"')
script=script[:a]+r'''w,h=540,720
src=pathlib.Path("src/io/monazite/snakes/Scene.java").read_text()
vs=re.search(r'shader\(35633, "([^"]+)"\)',src)[1]
fs=re.search(r'shader\(35632, "([^"]+)"\)',src)[1]
'''+script[b:]
exec(script.replace('918,0x3056,2048','540,0x3056,720').replace('uniform("f"),660','uniform("f"),64'))
def raster(path,hide):
 raw=path.read_bytes();values=struct.unpack_from(">"+str((len(raw)-4)//4)+"f",raw,4)
 for u,o in [('m',0),('mv',16)]:
    g("UniformMatrix4fv",None,I,I,I,P)(uniform(u),1,0,(F*16)(*values[o:o+16]))
 g("ClearColor",None,F,F,F,F)(0,0,0,1)
 g("ClearDepthf",None,F)(0.0 if hide else 1.0)
 g("Clear",None,U)(0x4100)
 verts=(F*(len(values)-32))(*values[32:])
 g("VertexAttribPointer",None,U,I,U,I,I,P)(attr("p"),3,0x1406,0,24,verts)
 g("VertexAttribPointer",None,U,I,U,I,I,P)(attr("c"),3,0x1406,0,24,C.byref(verts,12))
 g("DrawArrays",None,U,I,I)(4,0,len(verts)//6)
 buf=(C.c_ubyte*(w*h*4))()
 g("ReadPixels",None,I,I,I,I,U,U,P)(0,0,w,h,0x1908,0x1401,buf)
 assert not g("GetError",U)()
 return bytes(buf)
for mode in ['false','true']:
 for hide in [False,True]:
    a,b=[raster(base/(p+'-'+mode+'.bin'),hide) for p in ['before','after']]
    changed=sum(a[i:i+3]!=b[i:i+3] for i in range(0,len(a),4))
    print('Outline',mode,'Occluded',hide,'changed pixels',changed)
    assert (changed==0 if hide else changed>0)
