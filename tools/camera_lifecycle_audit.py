"""Execute SIS trig and camera lifecycle snippets directly on bounded ARM interpreter."""
from camera_target_audit import *
from camera_audit import M

def main():
 c=fixture(2,8,12,4,6,0,0,0,0,0,[0]*3,[0]*3,[0]*3,[0]*3,0,0,[0]*176)
 rows=list(csv.DictReader((root/'verification/intro-trig-0.6.csv').open()))
 for row in rows:
  a=int(row['angle'])
  for k,fn in [(2,'sin'),(3,'cos')]:
   val=signed(run(c,0x3b78,k,a));assert val==int(row[fn]),(a,k,val,row[fn])
 print('8192 SIS trig calls match corrected table fixtures')
 with (root/'verification/camera-lifecycle-0.9.csv').open('w') as f:
  w=csv.writer(f)
  for mode in range(12):
   c.put(E+0xf8,mode);c.put(E+0xfc,1);c.put(E+0xfd,0);run(c,0x306f8,E)
   w.writerow([mode,c.get(E+0xf8),c.get(E+0xfc),c.get(E+0xfd)])
 print('12 original mode-cycle cases')
 c.r=[0]*16;c.r[4]=G;c.r[5]=0;c.r[7]=4096;c.r[8]=S+24;c.r[13]=S
 c.run(0xdfb8,0xe124,False,10000)
 fields=[0x178,0x18c]
 out=[signed(c.get(G+o)) for o in fields]+[signed(c.get(G+0xc8+i*4)) for i in range(16)]+[signed(c.get(G+0x108+i*4)) for i in range(16)]
 (root/'verification/camera-init-0.9.csv').write_text(','.join(map(str,out))+'\n')
 print('Original Cgfx constructor selected fields:',out)
if __name__=='__main__':main()
