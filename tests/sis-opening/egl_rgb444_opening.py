#!/usr/bin/env python3
"""Test-only Mesa software EGL/GLES2: two whole-window render targets; no Android changes."""
import ctypes as c
import os
os.environ.setdefault("LIBGL_ALWAYS_SOFTWARE", "1")
os.environ.setdefault("EGL_PLATFORM", "surfaceless")
E = c.CDLL("libEGL.so.1")
G = c.CDLL("libGLESv2.so.2")
I, U, P, F, S = c.c_int, c.c_uint, c.c_void_p, c.c_float, c.c_char_p
def api(lib,name,ret,*args):
    f=getattr(lib,name); f.restype=ret; f.argtypes=args
    return f
def egl(name,ret,*a): return api(E,"egl"+name,ret,*a)
def gl(name,ret,*a): return api(G,"gl"+name,ret,*a)
def fail(msg):
    raise RuntimeError(msg)
d=egl("GetDisplay",P,P)(None)
major,minor=I(),I()
if not egl("Initialize",U,P,P,P)(d,c.byref(major),c.byref(minor)):
    fail("eglInitialize: "+hex(egl("GetError",I)()))
attrs=(I*13)(0x3033,1,0x3040,4,0x3024,8,0x3023,8,0x3022,8,0x3021,8,0x3038)
config,n=P(),I()
assert egl("ChooseConfig",U,P,P,P,I,P)(d,attrs,c.byref(config),1,c.byref(n)) and n.value == 1
assert egl("BindAPI",U,U)(0x30A0)
surf=egl("CreatePbufferSurface",P,P,P,P)(d,config,(I*5)(0x3057,1,0x3056,1,0x3038))
ctx=egl("CreateContext",P,P,P,P,P)(d,config,None,(I*3)(0x3098,2,0x3038))
assert surf and ctx and egl("MakeCurrent",U,P,P,P,P)(d,surf,surf,ctx)
print("GL",gl("GetString",S,U)(0x1F02),gl("GetString",S,U)(0x1F01),flush=True)
prec, ranges=I(),(I*2)()
gl("GetShaderPrecisionFormat",None,U,U,P,P)(0x8B30,0x8DF2,ranges,c.byref(prec))
assert prec.value>=16, f"fragment highp precision insufficient: {prec.value}"
if b"OpenGL ES 2." not in gl("GetString",S,U)(0x1F02):
    fail("Context not GLES2: use MESA_GLES_VERSION_OVERRIDE=2.0 on Mesa")
def shader(kind,body):
    sh=gl("CreateShader",U,U)(kind)
    gl("ShaderSource",None,U,I,P,P)(sh,1,c.byref(S(body.encode())),None)
    gl("CompileShader",None,U)(sh)
    status=I();gl("GetShaderiv",None,U,U,P)(sh,0x8B81,c.byref(status))
    if not status.value:
        log=c.create_string_buffer(4096)
        gl("GetShaderInfoLog",None,U,I,P,P)(sh,4096,None,log)
        fail(log.value.decode())
    return sh
vs="attribute vec2 pos; varying highp vec2 uv; void main(){gl_Position=vec4(pos,0.,1.);uv=pos*0.5+0.5;}"
fs="""precision highp float;
varying highp vec2 uv;
uniform sampler2D source;
uniform float q12;
void main(){
    vec3 n=floor(texture2D(source,uv).rgb*15.+.5);
    gl_FragColor=vec4(floor(n*q12/4096.)/15.,1.);
}"""
pr=gl("CreateProgram",U)()
for tag,src in ((0x8B31,vs),(0x8B30,fs)):
    gl("AttachShader",None,U,U)(pr,shader(tag,src))
gl("BindAttribLocation",None,U,U,S)(pr,0,b"pos")
gl("LinkProgram",None,U)(pr)
status=I();gl("GetProgramiv",None,U,U,P)(pr,0x8B82,c.byref(status))
assert status.value
gl("UseProgram",None,U)(pr)
uniform=gl("GetUniformLocation",I,U,S)(pr,b"q12")
quad=(F*8)(-1,-1,1,-1,-1,1,1,1)
gl("VertexAttribPointer",None,U,I,U,c.c_ubyte,I,P)(0,2,0x1406,0,0,quad)
gl("EnableVertexAttribArray",None,U)(0)
gl("Disable",None,U)(0x0BD0) # no dithering for RGB444 reconstruction
frames,tex=(U*2)(),(U*2)()
gl("GenTextures",None,I,P)(2,tex)
gl("GenFramebuffers",None,I,P)(2,frames)
btex=gl("BindTexture",None,U,U); bf=gl("BindFramebuffer",None,U,U)
texparam=gl("TexParameteri",None,U,U,I)
def alloc(w,h):
    for texid,fbo in zip(tex,frames):
        btex(0x0DE1,texid)
        for k,v in ((0x2800,0x2600),(0x2801,0x2600),(0x2802,0x812F),(0x2803,0x812F)):
            texparam(0x0DE1,k,v)
        gl("TexImage2D",None,U,I,I,I,I,I,U,U,P)(0x0DE1,0,0x1908,w,h,0,0x1908,0x1401,None)
        bf(0x8D40,fbo)
        gl("FramebufferTexture2D",None,U,U,U,U,I)(0x8D40,0x8CE0,0x0DE1,texid,0)
        assert gl("CheckFramebufferStatus",U,U)(0x8D40)==0x8CD5
    gl("Viewport",None,I,I,I,I)(0,0,w,h)
def mul(src,dst,factor):
    assert src!=dst
    bf(0x8D40,frames[dst]);btex(0x0DE1,tex[src])
    gl("Uniform1f",None,I,F)(uniform,(factor<<12)//15)
    gl("DrawArrays",None,U,I,I)(5,0,4)
def fill(x,y,w,h,rgb):
    gl("Enable",None,U)(0x0C11);gl("Scissor",None,I,I,I,I)(x,y,w,h)
    gl("ClearColor",None,F,F,F,F)(*( (rgb>>s&15)/15 for s in (8,4,0)),1)
    gl("Clear",None,U)(0x4000);gl("Disable",None,U)(0x0C11)
def pix(x,y):
    "Readback isolated test only."
    p=(c.c_ubyte*4)()
    gl("ReadPixels",None,I,I,I,I,U,U,P)(x,y,1,1,0x1908,0x1401,p)
    assert p[3]==255 and all(v%17==0 for v in p[:3]),list(p)
    return sum((v//17)<<shift for v,shift in zip(p[:3],(8,4,0)))
def ref(color,f):
    q=(f<<12)//15
    return sum(((color>>s&15)*q>>12)<<s for s in (8,4,0))
def visit(w,h):
    alloc(w,h)
    # Prepares a complete frame A, then repeated same-tick submissions write B, then A.
    bf(0x8D40,frames[0]);fill(0,0,w,h,0)
    world=0x8bc;text=0xfff; mid=(w//2,h//2)
    def write(clockx):
        fill(0,0,w,1,world);fill(0,h-1,w,1,world)
        fill(0,0,1,h,world);fill(w-1,0,1,h,world)
        fill(mid[0],mid[1],33,7,world)
        # Three pixel strokes for a minimal glyph, placed over the world.
        fill(clockx,mid[1],1,4,text);fill(clockx,mid[1]+3,3,1,text)
    edges=((0,1),(w-1,h-2),(1,0),(w-2,h-1))
    for factor in range(16):
        mul(0,1,14)
        write(mid[0])
        # All nibble/factor combinations via world swatches.
        for value in range(16):fill(value,h//4,1,1,value*0x111)
        mul(1,0,factor)
        for value in range(16):assert pix(value,h//4)==ref(value*0x111,factor)
        assert all(pix(*p)==ref(world,factor) for p in edges)
        assert pix(*mid)==ref(text,factor) and pix(mid[0]+4,mid[1])==ref(world,factor)
    # No redraw in the old glyph footprint: keep new world elsewhere, redraw overlay at a new position.
    for want in (0xddd,0xccc):
        mul(0,1,14)
        fill(mid[0]+60,mid[1],10,7,world)
        fill(mid[0]+60,mid[1],1,4,text)
        mul(1,0,15)
        assert pix(*mid)==want and pix(mid[0]+60,mid[1])==text
    assert not gl("GetError",U)()
    print(f"GLES2_RGB444_OPENING_PASS {w}x{h} factors=16 nibbles=16 history=fff->ddd->ccc",flush=True)
for dims in ((240,320),(918,2048),(2048,918)):
    visit(*dims)
egl("DestroyContext",U,P,P)(d,ctx)
egl("DestroySurface",U,P,P)(d,surf)
egl("Terminate",U,P)(d)
