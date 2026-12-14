from camera_target_audit import *
R=0x240000
with (root/'verification/level-camera-target-0.10.csv').open('w') as f:
 w=csv.writer(f)
 for trial in range(96):
  c=CPU(6,0,0,6,0,240,320,[0]*3,[0]*3,[0]*3);c.put(L+0x34,R)
  records=[]
  for i in range(8):
   slot=(i*71+trial)%512;r=R+slot*1884;active=rng.randrange(2);f52=rng.randrange(2);f53=rng.randrange(2);typ=rng.choice([77824,77824,1234]);p=[rng.randrange(-20000,20001) for _ in range(4)];q=[rng.randrange(-20000,20001) for _ in range(4)]
   for off,val in [(55,active),(52,f52),(53,f53),(712,typ)]:c.put(r+off,val)
   for off,vec in [(20,p),(4,q)]:
    for j,val in enumerate(vec):c.put(r+off+j*4,val)
   records+=[slot,active,f52,f53,typ]+p+q
  ordinal=trial%6;alt=trial%2;run(c,0x39c84,O,L,ordinal,alt)
  w.writerow([ordinal,alt]+records+[signed(c.get(O+i*4)) for i in range(4)])
print('96 direct level camera target selections, both passes/fallback')
