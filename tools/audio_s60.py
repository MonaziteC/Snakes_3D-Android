import re,random,wave,audioop
from pathlib import Path
import numpy as np
random.seed(60)
dst=Path('assets/sound')
def save(name,d):
 with wave.open(str(dst/(name+'.wav')),'wb') as w:
  w.setparams((1,2,8000,0,'NONE','raw'));w.writeframes(d.clip(-32000,32000).astype('<i2').tobytes())
samples={}
for f in Path('assets/original').glob('*.adp'):
 a=np.frombuffer(audioop.adpcm2lin(f.read_bytes(),2,None)[0],'<i2').astype(float)
 samples[f.name]=a
 if f.name not in Path('assets/original/groovebank.txt').read_text().lower():save(f.stem,a)
for f in Path('assets/original').glob('*txt'):
 s=f.read_text().lower()
 if '[groovechannel]' not in s:continue
 m=dict(re.findall(r'\[sample\]\s*(\w+)\s+(\S+)',s))
 song=np.zeros(16646*28)
 for channel in re.findall(r'\[groovechannel\](.*?)\[/groovechannel\]',s,re.S):
  states=re.findall(r'\[groovestate\](.*?)\[/groovestate\]',channel,re.S)
  parts=re.findall(r'\[groovelet\](.*?)\[/groovelet\]',channel,re.S)
  i=int(re.search(r'startstate\s+(\d+)',channel)[1]);p=0
  while p<len(song):
   st=states[i];pat=parts[int(re.search(r'plays groovelet\s+(\d+)',st)[1])]
   for item in re.findall(r'\w+',pat):
    clip=m.get(item,'null')
    if clip.startswith('null'):p+=len(samples[clip[5:-1]]) if '(' in clip else 16646
    else:
     a=samples[clip];song[p:p+len(a)]+=a[:max(0,len(song)-p)];p+=len(a)
   choices=re.findall(r'selects state\s+(\d+)\s+(\d+)%',st)
   i=int(random.choices([v for v,_ in choices],[int(w) for _,w in choices])[0])
 song[:500]*=np.linspace(0,1,500);song[-1500:]*=np.linspace(1,0,1500)
 save(f.stem,song*min(6,26000/max(1,np.max(abs(song)))))
