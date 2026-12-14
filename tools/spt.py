from PIL import Image
from pathlib import Path
def convert(f):
 b=f.read_bytes()
 frames,w,h=b[4],b[8],b[12]
 p=13 if b[0]==2 else 21
 count=b[p];p+=1
 palette=[]
 for _ in range(count):
  a,c=b[p:p+2];p+=2
  palette.append(tuple(17*v for v in [a%16,c//16,c%16,a//16]))
 while not any(b[p:p+4]) and p<len(b):p+=4
 im=Image.new("RGBA",(w,h*frames))
 for k in range(frames):
  end=p+4+int.from_bytes(b[p:p+4],'big');p+=4
  pix=[]
  while p<end:
   x=b[p];p+=1;r=1
   if x&128:
    x&=127
    r=x>>4 if count<=16 else 0
    if count<=16:x&=15
    if r==0:
     r=b[p];p+=1
     if r>=128:r=(r&127)+128*b[p];p+=1
   pix.extend([palette[x]]*r)
  assert len(pix)==w*h,(len(pix),w*h,k)
  tmp=Image.new('RGBA',(w,h));tmp.putdata(pix);im.paste(tmp,(0,k*h))
 im.save('assets/sprites/'+f.stem+'.png')
for f in Path('assets/original').glob('*.spt'):
 convert(f)
