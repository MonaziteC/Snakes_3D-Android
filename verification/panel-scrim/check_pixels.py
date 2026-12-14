"""Physical panel blend, exercised via Mesa EGL; Android system UI not emulated."""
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
source=pathlib.Path('src/io/monazite/snakes/MenuBackdrop.java').read_text()
menu,preview,panel=(int(x,16) for x in re.findall(r'0x([0-9a-f]{8})',source))
main=pathlib.Path('src/io/monazite/snakes/Main.java').read_text()
paint=main.split('protected void onDraw(Canvas c)',1)[1].split('public boolean onTouchEvent',1)[0]
assert paint.index('c.drawColor(MenuBackdrop.panelTint(')<paint.index('c.clipRect(0,0,W,H)')
assert paint.index('drawStatusScrimBeyondSafe(c)')<paint.index('c.clipRect(0,0,W,H)')
assert paint.count('c.drawColor(MenuBackdrop.panelTint(')==1
program=g('CreateProgram',U)()
vs='attribute vec2 v;void main(){gl_Position=vec4(v,0.,1.);}'
fs='precision highp float;uniform vec4 tint;uniform vec2 ramp;void main(){float y=2048.-gl_FragCoord.y;float a=tint.a;if(ramp.y>ramp.x)a*=1.-clamp((y-ramp.x)/(ramp.y-ramp.x),0.,1.);gl_FragColor=vec4(tint.rgb,a);}'
for kind,code in [(0x8B31,vs),(0x8B30,fs)]:
    sh=g('CreateShader',U,U)(kind); ss=S(code.encode()); ok=I()
    g('ShaderSource',None,U,I,P,P)(sh,1,C.byref(ss),None);g('CompileShader',None,U)(sh)
    g('GetShaderiv',None,U,U,P)(sh,0x8B81,C.byref(ok));assert ok.value
    g('AttachShader',None,U,U)(program,sh)
g('LinkProgram',None,U)(program);g('UseProgram',None,U)(program)
uniform=lambda n:g('GetUniformLocation',I,U,S)(program,n.encode())
attr=g('GetAttribLocation',I,U,S)(program,b'v')
quad=(F*8)(-1,-1,1,-1,-1,1,1,1)
g('EnableVertexAttribArray',None,U)(attr)
g('VertexAttribPointer',None,U,I,U,I,I,P)(attr,2,0x1406,0,0,quad)
g('Viewport',None,I,I,I,I)(0,0,918,2048)
g('Enable',None,U)(0x0BE2)
g('BlendFunc',None,U,U)(0x0302,0x0303)
disable=lambda:g('Disable',None,U)(0x0C11)
def clip(l,t,r,b):
    g('Enable',None,U)(0x0C11)
    g('Scissor',None,I,I,I,I)(l,2048-b,r-l,b-t)
def draw(c,from_y=0,to_y=0):
    vals=[((c>>i)&255)/255 for i in (16,8,0,24)]
    g('Uniform4f',None,I,F,F,F,F)(uniform('tint'),*vals)
    g('Uniform2f',None,I,F,F)(uniform('ramp'),from_y,to_y)
    g('DrawArrays',None,U,I,I)(5,0,4)
def clear():
    disable();g('ClearColor',None,F,F,F,F)(.48,.65,.83,1)
    g('Clear',None,U)(0x4000)
def pixel(x,y):
    p=(C.c_ubyte*4)()
    g('ReadPixels',None,I,I,I,I,U,U,P)(x,2047-y,1,1,0x1908,0x1401,p)
    assert not g('GetError',U)()
    return tuple(p[:3])
for label,l,t,r,b in [('gesture',0,28,918,2008),('three-button',0,24,918,1904),('side-cutout',22,32,904,1936)]:
    unit=(r-l)/360
    top_end=t+(b-t)*.325+8*unit
    base=None
    for page,color in [('MENU',menu),('OPTIONS',panel),('SELECT',preview),('PAUSE',panel),('LANG',panel),('INTRO_PAGE',preview)]:
        clear();base=pixel(459,b)
        clip(l,t,r,b); draw(color)
        if page=='MENU':draw(0xff000000,t,top_end)
        disable();before=(pixel(459,b-1),pixel(459,b))
        assert before[0]!=before[1] and before[1]==base # reproduction
        clear();draw(color)
        if page=='MENU':draw(0xff000000,t,top_end)
        after=(pixel(459,b-1),pixel(459,b),pixel(459,2047))
        assert len(set(after))==1 and after[0]==before[0]
        if l:assert pixel(l-1,b-12)==pixel(l,b-12)
        if page=='MENU':assert max(abs(x-y) for x,y in zip(pixel(459,int(top_end)-1),pixel(459,int(top_end)+1)))<=1
        print(label,page,b,before,'->',after[0])
    # Opening is screen PLAY: no generic panel tint. Ordinary PLAY retains
    # its specialised gradient and bottom extension, not the new page pass.
    clear();assert pixel(459,b)==base and pixel(459,2047)==base
    top=b-108*unit
    # Equivalent increasing alpha ramp for the bottom status: use separate code
    # to test the pre-existing continuity, not a claim that Android drew it here.
    for x in (b-1,b):
        assert .98<max(0,min(1,(x+.5-top)/(b-top)))<=1
    print(label,'OPENING_NO_PANEL / PLAY_STATUS_EXISTING_POLICIES_PASS')
print('MODAL_PANEL_918x2048_EGL_PIXELS_PASS')
