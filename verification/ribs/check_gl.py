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
p=e("CreatePbufferSurface",P,P,P,P)(d,cfg,(I*5)(0x3057,64,0x3056,64,0x3038))
c=e("CreateContext",P,P,P,P,P)(d,cfg,None,(I*3)(0x3098,2,0x3038))
assert p and c and e("MakeCurrent",I,P,P,P,P)(d,p,p,c)
src=pathlib.Path("src/io/monazite/snakes/Scene.java").read_text()
# Compile the production shader text, not a second implementation.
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
u=uniform("ribBias"); assert u>=0
# p=(clip X,clip Y,W) and clip Z=.98*W-.25.
mat=(F*16)(1,0,0,0,0,1,0,0,0,0,.98,1,0,0,-.25,0)
identity=(F*16)(1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1)
g("UniformMatrix4fv",None,I,I,I,P)(uniform("m"),1,0,mat)
g("UniformMatrix4fv",None,I,I,I,P)(uniform("mv"),1,0,identity)
g("Uniform1f",None,I,F)(uniform("f"),64)
g("Viewport",None,I,I,I,I)(0,0,64,64)
g("Enable",None,U)(0x0B71)
g("DepthFunc",None,U)(0x0203)
g("Clear",None,U)(0x4500)
for a in [attr("p"),attr("c")]:g("EnableVertexAttribArray",None,U)(a)
def draw(vertices,col,w,primitive):
    p=(F*(len(vertices)*3))(*[v for x,y in vertices for v in (x*w,y*w,w)])
    c=(F*(len(vertices)*3))(*(col*len(vertices)))
    for a,v in [(attr("p"),p),(attr("c"),c)]:g("VertexAttribPointer",None,U,I,U,I,I,P)(a,3,0x1406,0,0,v)
    g("DrawArrays",None,U,I,I)(primitive,0,len(vertices))
rect=lambda l,r:[(l,-.8),(r,-.8),(l,.8),(r,.8)]
line=lambda:draw([(-.8,0),(.8,0)],[1.,1.,1.],3.,1)
draw(rect(-1,0),[0.,1.,0.],2.5,5) # wall in left half
g("Enable",None,U)(0x0B90)
g("StencilMask",None,U)(1)
g("StencilFunc",None,U,I,U)(0x0207,1,1)
g("StencilOp",None,U,U,U)(0x1E00,0x1E00,0x1E01)
g("ColorMask",None,I,I,I,I)(0,0,0,0);g("DepthMask",None,I)(0)
line()
g("ColorMask",None,I,I,I,I)(1,1,1,1);g("DepthMask",None,I)(1);g("Disable",None,U)(0x0B90)
draw(rect(-1,1),[1.,0.,0.],2.75,5)
g("Enable",None,U)(0x0B90)
g("StencilFunc",None,U,I,U)(0x0202,1,1)
g("StencilOp",None,U,U,U)(0x1E00,0x1E00,0x1E00)
g("DepthMask",None,I)(0)
g("Uniform1i",None,I,I)(u,1);line()
p=(C.c_ubyte*(64*64*4))()
g("ReadPixels",None,I,I,I,I,U,U,P)(0,0,64,64,0x1908,0x1401,p)
assert g("GetError",U)()==0
def px(x,y):return list(p[(y*64+x)*4:(y*64+x)*4+3])
assert all(px(16,y)==[0,255,0] for y in range(30,34))
assert any(px(48,y)==[255,255,255] for y in range(30,34))
assert px(48,35)==[255,0,0]
print("GLES2_RIB_VISIBLE_OVER_BODY_AND_OCCLUDED_BY_WALL_PASS")
