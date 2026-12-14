import ctypes as C,os,sys
os.environ.setdefault('EGL_PLATFORM','surfaceless')
os.environ.setdefault('LIBGL_ALWAYS_SOFTWARE','1')
egl=C.CDLL('libEGL.so.1');gl=C.CDLL('libGLESv2.so.2')
I=C.c_int;U=C.c_uint;P=C.c_void_p;F=C.c_float;B=C.c_ubyte; S=C.c_char_p
def fn(lib,n,r,*a):
 f=getattr(lib,n);f.restype=r;f.argtypes=list(a);return f
d=fn(egl,'eglGetDisplay',P,P)(None); ma=I();mi=I()
assert fn(egl,'eglInitialize',U,P,C.POINTER(I),C.POINTER(I))(d,C.byref(ma),C.byref(mi))
assert fn(egl,'eglBindAPI',U,U)(0x30A0)
cfg=P();n=I()
attr=(I*15)(0x3033,1,0x3040,4,0x3024,8,0x3023,8,0x3022,8,0x3021,8,0x3025,0,0x3038)
assert fn(egl,'eglChooseConfig',U,P,C.POINTER(I),C.POINTER(P),I,C.POINTER(I))(d,attr,C.byref(cfg),1,C.byref(n)) and n.value
surface=fn(egl,'eglCreatePbufferSurface',P,P,P,C.POINTER(I))(d,cfg,(I*5)(0x3057,240,0x3056,320,0x3038))
ctx=fn(egl,'eglCreateContext',P,P,P,P,C.POINTER(I))(d,cfg,None,(I*3)(0x3098,2,0x3038))
assert fn(egl,'eglMakeCurrent',U,P,P,P,P)(d,surface,surface,ctx)
getstr=fn(gl,'glGetString',S,U)
print('EGL',ma.value,mi.value,'GLES',getstr(0x1F02).decode(),'renderer',getstr(0x1F01).decode())
def shader(typ,source):
 s=fn(gl,'glCreateShader',U,U)(typ); st=S(source.encode())
 fn(gl,'glShaderSource',None,U,I,C.POINTER(S),C.POINTER(I))(s,1,C.byref(st),None)
 fn(gl,'glCompileShader',None,U)(s)
 ok=I();fn(gl,'glGetShaderiv',None,U,U,C.POINTER(I))(s,0x8B81,C.byref(ok))
 assert ok.value
 return s
v=shader(0x8B31,'attribute vec2 p;void main(){ gl_Position=vec4(p.x/120.0-1.0,1.0-p.y/160.0,0.0,1.0);gl_PointSize=1.0;}')
f=shader(0x8B30,'precision mediump float;uniform vec4 color;void main(){gl_FragColor=color;}')
p=fn(gl,'glCreateProgram',U)()
attach=fn(gl,'glAttachShader',None,U,U);attach(p,v);attach(p,f)
fn(gl,'glLinkProgram',None,U)(p);ok=I();fn(gl,'glGetProgramiv',None,U,U,C.POINTER(I))(p,0x8B82,C.byref(ok));assert ok.value
fn(gl,'glUseProgram',None,U)(p)
loc=fn(gl,'glGetAttribLocation',I,U,S)(p,b'p');color=fn(gl,'glGetUniformLocation',I,U,S)(p,b'color')
fn(gl,'glViewport',None,I,I,I,I)(0,0,240,320)
fn(gl,'glDisable',None,U)(0x0BD0) # dithering
fn(gl,'glEnableVertexAttribArray',None,U)(loc)
clearColor=fn(gl,'glClearColor',None,F,F,F,F);clear=fn(gl,'glClear',None,U)
uniform=fn(gl,'glUniform4f',None,I,F,F,F,F)
attrp=fn(gl,'glVertexAttribPointer',None,U,I,U,B,I,P)
draw=fn(gl,'glDrawArrays',None,U,I,I)
read=fn(gl,'glReadPixels',None,I,I,I,I,U,U,P)
cmd=[]
for row in sys.stdin:
 if row.startswith('MESACMD '):
  _,kind,*vs=row.split();vs=list(map(float,vs))
  if vs:cmd.append((kind,vs))
assert cmd
print('commands',len(cmd),'white',sum(typ=='L' for typ,v in cmd))
def paint(cmd):
 clearColor(0,0,0,1);clear(0x4000)
 for typ,coords in cmd:
  a=(F*len(coords))(*coords)
  uniform(color,1,1 if typ=='L' else 0,1 if typ=='L' else 0,1)
  attrp(loc,2,0x1406,0,0,C.cast(a,P));draw(0 if typ=='L' else 4,0,len(coords)//2)
 pix=(B*(240*320*4))()
 read(0,0,240,320,0x1908,0x1401,C.cast(pix,P))
 return [(pix[i]!=0,pix[i+1]!=0) for i in range(0,len(pix),4)]
a=paint(cmd); b=paint(sorted(cmd,key=lambda k:k[0]=='L'))
print('Mesa actual draw shader coverage normal/alwaysTop',sum(x[0] for x in a),sum(x[0] for x in b))
print('Mesa actual draw shader whites normal/alwaysTop',sum(x[1] for x in a),sum(x[1] for x in b),'false white extras',sum(not u[1] and v[1] for u,v in zip(a,b)))
assert sum(x[0] for x in a)==sum(x[0] for x in b)
assert sum(x[1] for x in b)>sum(x[1] for x in a)
