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
requested=0 if os.environ.get("NO_STENCIL") else 8
attrs=(I*15)(0x3024,8,0x3023,8,0x3022,8,0x3025,16,0x3026,requested,0x3033,1,0x3040,4,0x3038)
assert e("ChooseConfig",I,P,P,P,I,P)(d,attrs,C.byref(cfg),1,C.byref(count)) and count.value
p=e("CreatePbufferSurface",P,P,P,P)(d,cfg,(I*5)(0x3057,918,0x3056,2048,0x3038))
c=e("CreateContext",P,P,P,P,P)(d,cfg,None,(I*3)(0x3098,2,0x3038))
assert p and c and e("MakeCurrent",I,P,P,P,P)(d,p,p,c)
bits=I();g("GetIntegerv",None,U,P)(0xd57,C.byref(bits));assert bits.value==requested,bits.value
import array,sys,struct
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
D=g("DrawArrays",None,U,I,I)
enable=g("Enable",None,U); disable=g("Disable",None,U)
depth=g("DepthMask",None,I); color=g("ColorMask",None,I,I,I,I)
func=g("StencilFunc",None,U,I,U);op=g("StencilOp",None,U,U,U)
bias=g("Uniform1i",None,I,I)
for path in sorted(pathlib.Path(sys.argv[1]).glob("*.bin")):
    raw=path.read_bytes()
    n,l,r,world,b=struct.unpack_from(">iiiii",raw)
    aa=array.array("f");aa.frombytes(raw[20:])
    if sys.byteorder=="little":aa.byteswap()
    assert len(aa)==32+n+l+r and world*6<=n
    for u,off in [("m",0),("mv",16)]:g("UniformMatrix4fv",None,I,I,I,P)(uniform(u),1,0,(F*16)(*aa[off:off+16]))
    g("Uniform1f",None,I,F)(uniform("f"),64)
    g("ClearColor",None,F,F,F,F)(0,0,0,1);g("Clear",None,U)(0x4500 if requested else 0x4100)
    def use(o,nn):
        v=(F*nn).from_buffer_copy(aa[o:o+nn])
        g("VertexAttribPointer",None,U,I,U,I,I,P)(attr("p"),3,0x1406,0,24,v)
        g("VertexAttribPointer",None,U,I,U,I,I,P)(attr("c"),3,0x1406,0,24,C.byref(v,12))
        return v
    v=use(32,n)
    if r:
        assert requested
        D(4,0,world)
        lv=use(32+n+l,r)
        enable(0x0B90);g("StencilMask",None,U)(1);func(0x0207,1,1);op(0x1e00,0x1e00,0x1e01)
        color(0,0,0,0);depth(0);D(1,0,r//6);color(1,1,1,1);depth(1);disable(0x0B90)
        v=use(32,n);D(4,world,n//6-world)
        lv=use(32+n+l,r);enable(0x0B90);func(0x0202,1,1);op(0x1e00,0x1e00,0x1e00)
        depth(0);bias(uniform("ribBias"),b);
        if not os.environ.get("MASK_ONLY"): D(1,0,r//6)
        bias(uniform("ribBias"),0);depth(1);disable(0x0B90)
    else:
        assert requested or r==0
        D(4,0,n//6)
    if l: lv=use(32+n,l);D(1,0,l//6)
    pixel=(C.c_ubyte*(w*h*4))()
    g("ReadPixels",None,I,I,I,I,U,U,P)(0,0,w,h,0x1908,0x1401,pixel)
    assert not g("GetError",U)()
    im=Image.frombytes("RGBA",(w,h),bytes(pixel)).convert("RGB").transpose(Image.Transpose.FLIP_TOP_BOTTOM)
    im.save(path.with_suffix(".png"))
    print(path.stem,"EGL stencil",bits.value,"original-visible-rings submitted",r//24)
