"""Original gfx vertex transform 6e79c, including matrix composition, reciprocal projection and clip flags."""
from camera_target_audit import *
P=0x210000; OUT=0x211000; FLAGS=0x212000; TMP=0x213000; COUNT=0x214000

def main():
 n=0
 with (root/'verification/projection-0.10.csv').open('w') as f:
  w=csv.writer(f)
  for perspective,split in [(0,0),(1,0),(1,1)]:
   for trial in range(160):
    c=CPU(6,0,0,6,0,240,320,[0]*3,[0]*3,[0]*3)
    model=[rng.randrange(-4096,4097) for _ in range(16)];view=[rng.randrange(-4096,4097) for _ in range(16)];pr=[rng.randrange(-5000,5001) for _ in range(16)]
    point=[rng.randrange(-40000,40001) for _ in range(3)]+[4096]
    bounds=[rng.randrange(0,20000),rng.randrange(0,20000),rng.randrange(-20000,1),rng.randrange(-20000,1),rng.randrange(-8192,8193),rng.randrange(8193,32769)];depth=rng.randrange(-8192,8193)
    for addr,value in [(G+0x290,perspective),(G+0x204,split),(G+0x258,depth),(G+0x230,OUT),(G+0x234,TMP),(G+0x238,FLAGS),(COUNT,1)]:c.put(addr,value)
    for i,v in enumerate(bounds):c.put(G+0x150+i*4,v)
    for off,m in [(8,model),(0x48,view),(0x88,pr)]:
     for i,v in enumerate(m):c.put(G+off+i*4,v)
    for i,v in enumerate(point):c.put(P+i*4,v)
    run(c,0x6e79c,G,P,COUNT)
    w.writerow([perspective,split,depth]+bounds+point+model+view+pr+[signed(c.get(OUT+i*4)) for i in range(4)]+[signed(c.get(FLAGS))]);n+=1
 print(n,'original vertex processing cases, three branches')
if __name__=='__main__':main()
