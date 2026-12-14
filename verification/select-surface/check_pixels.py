"""GLES2 surrogate visibility fixture; no Android/handset claims."""
import ctypes as C, os, re, pathlib
os.environ.setdefault("EGL_PLATFORM","surfaceless")
E=C.CDLL("libEGL.so.1"); G=C.CDLL("libGLESv2.so.2")
I,U,F,P,S=C.c_int,C.c_uint,C.c_float,C.c_void_p,C.c_char_p
def bind(L,n,result,*args):
    f=getattr(L,n);f.restype=result;f.argtypes=args;return f
def e(n,r,*a):return bind(E,"egl"+n,r,*a)
def g(n,r,*a):return bind(G,"gl"+n,r,*a)
d=e("GetDisplay",P,P)(None)
assert e("Initialize",I,P,P,P)(d,None,None)
cfg=P(); count=I()
attrs=(I*15)(0x3024,8,0x3023,8,0x3022,8,0x3025,16,0x3026,8,0x3033,1,0x3040,4,0x3038)
assert e("ChooseConfig",I,P,P,P,I,P)(d,attrs,C.byref(cfg),1,C.byref(count)) and count.value
p=e("CreatePbufferSurface",P,P,P,P)(d,cfg,(I*5)(0x3057,918,0x3056,2048,0x3038))
c=e("CreateContext",P,P,P,P,P)(d,cfg,None,(I*3)(0x3098,2,0x3038))
assert p and c and e("MakeCurrent",I,P,P,P,P)(d,p,p,c)
import array,sys
from PIL import Image
w,h=918,2048
src=pathlib.Path("src/io/monazite/snakes/Scene.java").read_text()
def java_shader(start,end):
    return ''.join(re.findall(r'"([^"]*)"',src.split(start,1)[1].split(end,1)[0]))
vs=java_shader('            GL_VERTEX_SHADER,','    glAttachShader(\n        program,')
fs=java_shader('            GL_FRAGMENT_SHADER,','    glLinkProgram(program);')
program=g("CreateProgram",U)()
for kind,code in zip((0x8B31,0x8B30),(vs,fs)):
    sh=g("CreateShader",U,U)(kind); ss=S(code.encode())
    g("ShaderSource",None,U,I,P,P)(sh,1,C.byref(ss),None);g("CompileShader",None,U)(sh)
    status=I();g("GetShaderiv",None,U,U,P)(sh,0x8B81,C.byref(status))
    if not status.value:
        log=C.create_string_buffer(2048);g("GetShaderInfoLog",None,U,I,P,P)(sh,2048,None,log);raise AssertionError(log.value)
    g("AttachShader",None,U,U)(program,sh)
g("LinkProgram",None,U)(program);g("UseProgram",None,U)(program)
def uniform(n):return g("GetUniformLocation",I,U,S)(program,n.encode())
def attr(n):return g("GetAttribLocation",I,U,S)(program,n.encode())
g("Uniform1f",None,I,F)(uniform("f"),660)
g("Viewport",None,I,I,I,I)(0,0,w,h);g("Enable",None,U)(0x0B71);g("DepthFunc",None,U)(0x0203)
for a in [attr("p"),attr("c")]:g("EnableVertexAttribArray",None,U)(a)
result={}
for path in sorted(pathlib.Path(sys.argv[1]).glob('*.bin')):
    raw=path.read_bytes()
    a=array.array('f');a.frombytes(raw[4:])
    if sys.byteorder=='little':a.byteswap()
    n=int.from_bytes(raw[:4],'big');assert n==len(a)-32
    for u,off in [('m',0),('mv',16)]:g("UniformMatrix4fv",None,I,I,I,P)(uniform(u),1,0,(F*16)(*a[off:off+16]))
    v=(F*n)(*a[32:])
    g("VertexAttribPointer",None,U,I,U,I,I,P)(attr("p"),3,0x1406,0,24,v)
    g("VertexAttribPointer",None,U,I,U,I,I,P)(attr("c"),3,0x1406,0,24,C.byref(v,12))
    g("ClearColor",None,F,F,F,F)(0,0,0,1);g("Clear",None,U)(0x4100)
    g("DrawArrays",None,U,I,I)(4,0,n//6)
    p=(C.c_ubyte*(w*h*4))()
    g("ReadPixels",None,I,I,I,I,U,U,P)(0,0,w,h,0x1908,0x1401,p)
    assert not g("GetError",U)()
    im=Image.frombytes("RGBA",(w,h),bytes(p)).convert("RGB").transpose(Image.Transpose.FLIP_TOP_BOTTOM)
    box=im.getbbox(); assert box and box[0]>10 and box[1]>60 and box[2]<w-10 and box[3]<h-60
    colored=sum(c for c,rgb in im.getcolors(w*h) if rgb[2]>60 and rgb[2]>rgb[1]+15 and rgb[2]>rgb[0]+15)
    result[path.stem]=(box,colored)
    im.save(path.with_suffix('.png'))
    print(path.stem,"actual shader nonblack bounds",box,"blue-dominant pixels",colored)
assert result['bonus_06'][1]>result['bonus_06-OLD'][1]
ground=Image.open(pathlib.Path(sys.argv[1])/'level-36_boss6.png')
rows=(pathlib.Path(sys.argv[1])/'word-pixels.tsv').read_text().splitlines()
assert ''.join(row.split()[0] for row in rows)=='SNAKES'
for row in rows:
    _,*xy=row.split()
    x,y,xx,yy=map(lambda v:round(float(v)),xy)
    assert ground.getpixel((x,y))==(255,255,0) and ground.getpixel((xx,yy))==(119,0,255)
print('L36_TWELVE_AUTHORED_LETTER_PIXELS_PASS')

print('SELECT_SCENE_MESA_RASTER_BOUNDS_PASS')
