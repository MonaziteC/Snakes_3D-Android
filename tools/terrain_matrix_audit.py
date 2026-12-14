"""Replay 341c0 actual ARM for DAT terrain modes 2,3,7, including dynamic blend.
Original imported conversion, compare and integer division modeled by ABI."""
from camera_target_audit import *
def main():
 count=0;words=0
 with (root/'verification/terrain-matrix-0.9.csv').open('w') as f:
  w=csv.writer(f)
  for width in (8,17,32,64):
   for mode in (2,3,7):
    for bend,inc,remaining,flag in [(0,0,1,1),(1,0,5,1),(1,15,4,1),(128,25,8,1),(511,0,1,1),(511,1,2,1),(700,0,4,0),(1023,0,3,1),(1024,0,2,0),(4096,0,0,0),(650,-32,4,1)]:
     if mode!=7 and bend!=0:continue
     cx=width//2
     c=fixture(mode,width,width,cx,cx,0,cx<<12,cx<<12,flag,bend,[0]*3,[0]*3,[0]*3,[0]*3,0,0,[0]*((width+3)*16))
     c.put(L+0x304,inc);c.put(L+0x2f8,remaining)
     c.r=[0]*16;c.r[0]=L;c.r[13]=S;c.r[14]=END;c.run(0x341c0,END,False,250000)
     vals=[signed(c.get(A+i*4)) for i in range((width+3)*16)]
     w.writerow([mode,width,cx,bend,inc,remaining,flag,signed(c.get(L+0x300)),signed(c.get(L+0x2f8)),c.get(L+0x2fc)]+vals);count+=1;words+=len(vals)
 print(count,'ARM terrain matrix builder runs;',words,'matrix words')
if __name__=='__main__':main()
