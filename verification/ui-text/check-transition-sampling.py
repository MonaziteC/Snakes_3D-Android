#!/usr/bin/env python3
"""Read back the production cutscene quad with actual Mesa EGL/GLES.
Run with: EGL_PLATFORM=surfaceless python3 verification/ui-text/check-transition-sampling.py
Requires Mesa and NumPy; no Android/Adreno claims.
"""
import argparse
import ctypes as C
import json
import pathlib
import re
import numpy as np

parser=argparse.ArgumentParser()
parser.add_argument('--source-root', type=pathlib.Path, default=pathlib.Path(__file__).resolve().parents[2])
parser.add_argument('--glyph-dir',type=pathlib.Path,help='also export CJK sample cutscene comparison')
args=parser.parse_args()
shader_source=(args.source_root/'src/io/monazite/snakes/SisTransitionPalette.java').read_text()
def body(name):
    return json.loads(re.search(rf'{name}\s*=\s*("(?:\\.|[^"])*")',shader_source)[1])
def source(name,kind):
    return body(name)%f'varying {kind} vec2 uv;'
vertex=source('VERTEX_BODY','mediump')
fragment=source('FRAGMENT_BODY','mediump')
egl,gl = C.CDLL('libEGL.so.1'), C.CDLL('libGLESv2.so.2')
I,U,P,F = C.c_int,C.c_uint,C.c_void_p,C.c_float
PI,PU,PP = C.POINTER(I),C.POINTER(U),C.POINTER(P)
S = C.c_char_p
def sig(lib,name,ret,*types):
    fn=getattr(lib,name)
    fn.restype=ret
    fn.argtypes=types
    return fn
dpy=sig(egl,'eglGetDisplay',P,P)(None)
assert sig(egl,'eglInitialize',U,P,PI,PI)(dpy,None,None)
assert sig(egl,'eglBindAPI',U,U)(0x30a0)
config=P()
count=I()
attribs=(I*13)(0x3033,1,0x3040,4,0x3024,8,0x3023,8,0x3022,8,0x3021,8,0x3038)
assert sig(egl,'eglChooseConfig',U,P,PI,PP,I,PI)(dpy,attribs,C.byref(config),1,C.byref(count)) and count.value
context=sig(egl,'eglCreateContext',P,P,P,P,PI)(dpy,config,None,(I*3)(0x3098,2,0x3038))
assert context
createSurface=sig(egl,'eglCreatePbufferSurface',P,P,P,PI)
makeCurrent=sig(egl,'eglMakeCurrent',U,P,P,P,P)
destroySurface=sig(egl,'eglDestroySurface',U,P,P)

for n, ret, t in [
    ('CreateShader',U,(U,)),('ShaderSource',None,(U,I,C.POINTER(S),PI)),
    ('CompileShader',None,(U,)),('GetShaderiv',None,(U,U,PI)),('GetShaderInfoLog',None,(U,I,PI,S)),
    ('CreateProgram',U,()),('AttachShader',None,(U,U)),('LinkProgram',None,(U,)),
    ('GetProgramiv',None,(U,U,PI)),('GetProgramInfoLog',None,(U,I,PI,S)),
    ('DeleteShader',None,(U,)),('UseProgram',None,(U,)),('DeleteProgram',None,(U,)),
    ('GetAttribLocation',I,(U,S)),('GetUniformLocation',I,(U,S)),('Uniform1i',None,(I,I)),
    ('GenTextures',None,(I,PU)),('BindTexture',None,(U,U)),('TexParameteri',None,(U,U,I)),
    ('TexImage2D',None,(U,I,I,I,I,I,U,U,P)),('DeleteTextures',None,(I,PU)),
    ('Viewport',None,(I,I,I,I)),('GetString',S,(U,)),('GetError',U,()),
    ('GetShaderPrecisionFormat',None,(U,U,PI,PI)),('Disable',None,(U,)),
    ('EnableVertexAttribArray',None,(U,)),('DisableVertexAttribArray',None,(U,)),
    ('VertexAttribPointer',None,(U,I,U,C.c_ubyte,I,P)),('DrawArrays',None,(U,I,I)),
    ('ReadPixels',None,(I,I,I,I,U,U,P)),
]:
    globals()['gl'+n]=sig(gl,'gl'+n,ret,*t)

def shader(kind,source):
    shader=glCreateShader(kind)
    glShaderSource(shader,1,(S*1)(source.encode()),None)
    glCompileShader(shader)
    ok=I()
    glGetShaderiv(shader,0x8b81,C.byref(ok))
    if not ok.value:
        log=C.create_string_buffer(2048)
        glGetShaderInfoLog(shader,len(log),None,log)
        raise RuntimeError((source,log.value))
    return shader

def quad(vert,frag,w,h,inp,mode,step,linear=False):
    vs,fs=shader(0x8b31,vert),shader(0x8b30,frag)
    program=glCreateProgram()
    glAttachShader(program,vs)
    glAttachShader(program,fs)
    glLinkProgram(program)
    glDeleteShader(vs)
    glDeleteShader(fs)
    ok=I()
    glGetProgramiv(program,0x8b82,C.byref(ok))
    if not ok.value:
        log=C.create_string_buffer(2048)
        glGetProgramInfoLog(program,len(log),None,log)
        raise RuntimeError(log.value)
    glUseProgram(program)
    glUniform1i(glGetUniformLocation(program,b'source'),0)
    glUniform1i(glGetUniformLocation(program,b'mode'),mode)
    glUniform1i(glGetUniformLocation(program,b'stepId'),step)
    glUniform1i(glGetUniformLocation(program,b'decay'),step)
    tex=U()
    glGenTextures(1,C.byref(tex))
    glBindTexture(3553,tex)
    for setting,value in ((10241,9729 if linear else 9728),(10240,9729 if linear else 9728),(10242,33071),(10243,33071)):
        glTexParameteri(3553,setting,value)
    glTexImage2D(3553,0,6408,w,h,0,6408,5121,inp.ctypes.data)
    xy=(F*8)(-1,-1,1,-1,-1,1,1,1)
    p=glGetAttribLocation(program,b'p')
    glEnableVertexAttribArray(p)
    glVertexAttribPointer(p,2,5126,False,8,xy)
    glViewport(0,0,w,h)
    glDisable(3024)  # no dithering of 8-bit test values
    glDrawArrays(5,0,4)
    glDisableVertexAttribArray(p)
    res=np.empty_like(inp)
    glReadPixels(0,0,w,h,6408,5121,res.ctypes.data)
    assert glGetError()==0
    glBindTexture(3553,0)
    glDeleteTextures(1,C.byref(tex))
    glUseProgram(0)
    glDeleteProgram(program)
    return res

# Do not depend on whether the GLES implementation exercises the minimum allowed
# mediump precision: explicitly model float16 interpolation and Y flip as a negative control.
def half_negative(w,h,inp):
    u=((np.arange(w)+.5)/w).astype(np.float16)
    v=((np.arange(h)+.5)/h).astype(np.float16)
    x=np.minimum(w-1,np.floor(u.astype(float)*w).astype(int))
    y=np.minimum(h-1,np.floor((np.float16(1)-v).astype(float)*h).astype(int))
    return inp[y[:,None],x[None,:]]

def pixdiff(a,b):
    return int(np.any(a!=b,axis=2).sum())

hiV=source('VERTEX_BODY','highp')
hiF=source('FRAGMENT_BODY','highp')
old_history=source('HISTORY_BODY','mediump')
new_history=source('HISTORY_BODY','highp')
for w,h in ((360,780),(918,2048),(1080,2340),(1440,3120),(4,4096)):
    surface=createSurface(dpy,config,(I*5)(0x3057,w,0x3056,h,0x3038))
    assert surface and makeCurrent(dpy,surface,surface,context)
    pref,prec=(I*2)(),I()
    glGetShaderPrecisionFormat(0x8b30,0x8df1,pref,C.byref(prec))
    y,x=np.ogrid[:h,:w]
    inp=np.empty((h,w,4),dtype=np.uint8)
    inp[:,:,0]=x
    inp[:,:,1]=y
    inp[:,:,2]=((y//256)*31)^((x//256)*9)
    inp[:,:,3]=255
    expected=inp[::-1]
    old=quad(vertex,fragment,w,h,inp,9,0)
    high=quad(hiV,hiF,w,h,inp,9,0)
    high_linear=quad(hiV,hiF,w,h,inp,9,0,linear=True)
    negative=half_negative(w,h,inp)
    actual=pixdiff(old,expected)
    half=pixdiff(negative,expected)
    err=pixdiff(high,expected)
    err_linear=int(np.abs(high_linear.astype(np.int16)-expected).max())
    assert err==0 and err_linear<=1,(err,err_linear)
    if h>=2340: assert half>0,h
    # Test palette modes too: every output must preserve expected RGB444 arithmetic.
    # Use colors from all 16 stable bins, not integer boundaries sensitive to rounding.
    colors=(inp & 0xf0) | 0x08
    bins=np.floor(colors[:,:,:3]/16)
    for mode,step in ((1,7),(2,4),(3,8),(4,12)):
        target=np.empty_like(inp)
        if mode<=2:
            values=np.minimum(15,bins+(step if mode==1 else 15-step))
        else:
            f=15-step if mode==3 else step
            values=np.maximum(0,np.floor((bins*f-.5)/15))
        target[:,:,:3]=values*17
        target[:,:,3]=255
        candidate=quad(hiV,hiF,w,h,colors,mode,step)
        assert pixdiff(candidate,target)==0,(w,h,mode,step,pixdiff(candidate,target))
    old_h=quad(vertex,old_history,w,h,inp,0,0)
    new_h=quad(hiV,new_history,w,h,inp,0,0)
    assert pixdiff(new_h,inp)==0
    history_expected=np.empty_like(inp)
    history_expected[:,:,:3]=np.maximum(0,bins-1-(bins>=15))*16
    history_expected[:,:,3]=255
    new_decay=quad(hiV,new_history,w,h,colors,0,1)
    assert pixdiff(new_decay,history_expected)==0
    print(f'{w}×{h} history: old {pixdiff(old_h,inp)} errors, highp 0; decay exact')
    print(f'{w}×{h}: actual mediump {actual} changed pixels; half control {half}; highp {err}; '
          f'linear max error {err_linear}; palette 4/4; mediump {prec.value} bits, renderer {glGetString(0x1f01).decode()}')
    if args.glyph_dir and (w,h) in ((918,2048),(1080,2340)):
        from PIL import Image, ImageDraw, ImageFont
        args.glyph_dir.mkdir(parents=True,exist_ok=True)
        image=Image.new('RGBA',(w,h))
        draw=ImageDraw.Draw(image)
        sy=min(1,w/(.75*h))
        origin_y=(1-sy)*h*.1
        fontpath='/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc'
        for text,y,size in [('级别35',56,11),('「之字形路线」',75,11),
                            ('指示条全部变为空白时即可进入',95.5,10),('下一级别',113.5,10)]:
            font=ImageFont.truetype(fontpath,round(size*w/240),index=2)
            bb=draw.textbbox((0,0),text,font=font)
            x=(w-(bb[2]+bb[0]))*.5
            top=origin_y+y*w/240-(bb[3]+bb[1])*.5
            draw.text((round(x),round(top)),text,font=font,fill='white')
        glyph=np.ascontiguousarray(image)
        old_glyph=quad(vertex,fragment,w,h,glyph,9,0)[::-1]
        new_glyph=quad(hiV,hiF,w,h,glyph,9,0)[::-1]
        box=image.getbbox()
        assert pixdiff(new_glyph,glyph)==0
        print(f'{w}×{h} Noto CJK sample: mediump changed {pixdiff(old_glyph,glyph)}, highp 0')
        for tag,pixels in (('old',old_glyph),('new',new_glyph)):
            im=Image.fromarray(pixels)
            out=Image.new('RGBA',image.size,'black')
            out.alpha_composite(im)
            out.crop((box[0]-12,box[1]-12,box[2]+12,box[3]+12)).save(args.glyph_dir/f'{w}x{h}-{tag}.png')
    assert makeCurrent(dpy,None,None,None) and destroySurface(dpy,surface)
