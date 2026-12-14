"""Trace SIS white-trigger ownership and lifetime without booting SIS.
Run from repo root: python3 tests/sis-energy/white_occupancy_fixture.py
The reference model covers the known branches only, not APK/UI or FX timings.
"""
from pathlib import Path
from dataclasses import dataclass
import re

ROOT=Path(__file__).resolve().parents[2]
A=ROOT/'assets'
PATH=0x300000
BLOCK_RANDOM=0x1f730000 # native literal at 391e4, also read by 389f0

@dataclass
class Object:
    kind: int
    age: int
    live: bool = True
    timer: int = -1
    scale: int = 512
    disposed_effect: bool = False

class Track:
    def __init__(self):
        self.k=0; self.step=1; self.active=True
        self.cells=[25,24,23,22]
        self.flags={}
        self.present={}
        self.effects=[]
    def route_stage(self):
        # CTimer world: movement before the 38d88 path sweep.
        if not self.active:return
        cell=self.cells[self.k]
        self.flags[cell]=0x100000 if self.k in (0,len(self.cells)-1) else 0x200000
        if cell not in self.present:
            self.present[cell]=Object(0x19000,0) # 31fc0 immediate first update.
        self.k+=self.step
        if self.k==len(self.cells):self.k=len(self.cells)-2;self.step=-1
        elif self.k==-1:self.k=1;self.step=1
    def drop_eligible(self,cell):
        f=self.flags.get(cell,0) | (0x10000 if cell in self.present else 0)
        return (f & BLOCK_RANDOM)==0
    def world_objects(self):
        # 3829c–38320. The tick reaching timer=0 still stores scale=0;
        # the next object scan sees zero and calls 37cb8 for final removal.
        for cell,obj in list(self.present.items()):
            if obj.timer==0:
                self.take(cell,expiry=True)
            elif obj.timer>0:
                obj.timer-=1;obj.scale=obj.timer*512
            elif obj.kind==0x19000:
                obj.age+=1;obj.scale=min(4096,512*(obj.age+1))
    def stop(self):
        self.active=False
        for cell in self.cells:
            self.flags.pop(cell,None)
            if cell in self.present:
                self.present[cell].timer=8 # found via the tile occupancy ID, any type.
    def take(self,cell,expiry=False):
        obj=self.present.pop(cell,None) # 37e44–37e4c clears tile occupancy.
        if obj is None:return None
        obj.live=False
        obj.disposed_effect=not expiry and obj.timer!=0
        if obj.disposed_effect:self.effects.append(obj) # +53 native fade/explosion path.
        return obj

def arrays(level):
    b=(A/'maps'/level).read_bytes();n=int.from_bytes(b[:2],'big')
    i=56+2*n*n;m=int.from_bytes(b[i:i+2],'big');i+=2
    rs=[]
    for j in range(m):
        k=int.from_bytes(b[i:i+2],'big');i+=2
        a=[int.from_bytes(b[c:c+2],'big') for c in range(i,i+2*k,2)];i+=2*k
        rs.append([(x%n,x//(n*n),x//n%n) for x in a])
    return rs

def main():
    r=arrays('bonus_01')[2]; assert r==[(x,1,4) for x in (25,24,23,22)]
    z=Track()
    assert z.drop_eligible(25) and z.drop_eligible(24)
    z.route_stage()
    assert z.present[25].scale==512 and not z.drop_eligible(25) and z.drop_eligible(24)
    occupant=Object(0x11000,4,scale=4096)
    z.present[24]=occupant
    z.world_objects(); z.route_stage()
    assert z.present[25].scale==1024 and z.present[24] is occupant
    for _ in range(2): z.world_objects(); z.route_stage()
    assert [z.present[x].scale for x in (25,24,23,22)]==[2048,4096,1024,512]
    old=z.take(23)
    assert old.disposed_effect and not old.live and not z.drop_eligible(23)
    z.route_stage() # native sweep next returns from terminal to x23
    assert z.present[23] is not old and z.present[23].scale==512 and old in z.effects
    z.stop()
    assert all(obj.timer==8 for obj in z.present.values()) and not z.flags
    for tick in range(1,9):
        z.world_objects()
        assert z.present[24] is occupant and occupant.scale==(8-tick)*512
    z.world_objects()
    assert not z.present and z.drop_eligible(24)
    # The only authored multiroute-to-other-point intersections on shipped maps.
    orig=A/'original'
    order=(A/'order').read_text().splitlines()
    intersections=[]
    for level in order:
        if not (A/'maps'/level).is_file():continue
        rr=arrays(level)
        for a,left in enumerate(rr):
            if len(left)<2:continue
            for b,right in enumerate(rr[a+1:],a+1):
                common=set(left)&set(right)
                if common:intersections.append((level,a,b,len(right),sorted(common)))
    assert intersections==[
        ('level-10',0,9,1,[(24,1,7)]),
        ('level-10',1,10,1,[(9,1,17)]),
    ],intersections
    l10=(orig/'level-10.lsc').read_text()
    seq={int(a):int(b) for a,b in re.findall(r'(?m)^(\d+),\s*\d+,\s*\d+,\s*(\d+),',l10)}
    assert [seq[i] for i in (104,105,106,305,107)]==[105,106,305,107,306]
    assert [seq[i] for i in (100,101,102,302,103)]==[101,102,302,103,303]
    l25=(orig/'level-25.lsc').read_text()
    assert re.search(r'^109,\s*3,\s*0,\s*304,\s*s,\s*0\b',l25,re.M)
    assert re.search(r'^304,\s*22,\s*0,\s*&110:305,\s*s,\s*0\b',l25,re.M)
    assert not re.search(r'^p:\s*22,',l25,re.M)
    print('SIS_WHITE_TERRAIN_OCCUPANCY_OWNERSHIP_PASS')
if __name__=='__main__':main()
