#!/usr/bin/env python3
"""Compile original POLAR HIVE H01 concept geometry to Android map assets."""
from pathlib import Path
from struct import pack
import sys, math
N,R=48,20
def axial(p):
    xx,yy=p
    z=round((yy-225.5)/27.72)
    k=round((xx-810-16*(z&1))/32)
    return (k-z//2+10,z-20)
def xy(a):
    q,b=a
    r=b+20
    return (q+r//2-10+24,r+4)
def dist(a,b=(0,0)):
    q,r=a[0]-b[0],a[1]-b[1]
    return max(abs(q),abs(r),abs(q+r))
def segment(a,b):
    n=dist(a,b)
    if not n: return [a]
    d=(b[0]-a[0],b[1]-a[1])
    assert d[0]%n==d[1]%n==0,(a,b)
    return [(a[0]+i*d[0]//n,a[1]+i*d[1]//n) for i in range(n+1)]
CHANNELS=[
 [(682,281),(874,281)], [(1178,419),(1274,586)], [(1306,918),(1210,1085)],
 [(938,1279),(746,1279)], [(442,1140),(346,974)], [(314,641),(410,475)],
 [(682,447),(938,447)], [(1034,503),(1162,724)], [(1162,835),(1034,1057)],
 [(938,1113),(682,1113)], [(586,1057),(458,835)], [(458,724),(586,503)],
 [(1322,780),(1066,780)], [(1066,1224),(938,1002)], [(298,780),(554,780)], [(554,336),(682,558)],
 [(746,669),(874,669),(938,780),(874,891)],
 [(650,724),(618,780),(714,946),(906,946),(938,891)],
]
WALLS=[
 [(666,364),(730,364)],[(858,364),(954,364)],[(522,447),(474,530)],[(1098,447),(1130,502)],
 [(1194,613),(1242,697)],[(1242,863),(1210,919)],[(1146,1029),(1098,1113)],[(970,1196),(874,1196)],
 [(762,1196),(666,1196)],[(522,1113),(490,1057)],[(426,946),(378,863)],[(378,697),(410,641)],
 [(858,530)],[(1050,697)],[(1002,946)],[(762,1029)],[(570,863)],[(618,613)],
]
POINTS=[(874,1002),(1130,558),(810,780),(570,308),(426,891)] # shield fuel bonus two hunter seeds
SPAWN=(1114,1307)
def poly(pts):
    a=[axial(p) for p in pts]
    route=[a[0]]
    for i,b in enumerate(a[1:]): route+=segment(a[i],b)[1:]
    return route
def main(out):
    out=Path(out)
    (out/'maps').mkdir(parents=True,exist_ok=True);(out/'original').mkdir(exist_ok=True)
    area=N*N;t=bytearray(area)+bytearray([8])*area;c=bytearray(6*area)
    def idx(p):
        x,z=xy(p);assert 0<=x<N and 0<=z<N
        return area+z*N+x
    permanent=set(p for w in WALLS for p in poly(w))
    # Short removable gates adjacent to, not occupying, the core paths.
    gates=[axial(p) for p in [(714,614),(970,725),(1018,808),(690,1002)]]
    def tint(p):
        radius=dist(p); u,v=p; corner=(u-v)%6
        if radius==20:return (118,142,163)
        if radius<=7:return (91+corner*3,97+corner*2,154+corner*3)
        if radius<=13:return (53+corner*2,112+corner*3,134+corner*2)
        return (66+corner*2,123+corner*2,153+corner*3)
    for q in range(-R,R+1):
        for z in range(-R,R+1):
            p=(q,z);radius=dist(p)
            if radius>R:continue
            i=idx(p)
            t[i]=2 if radius==R or p in permanent or p in gates else 0
            c[3*i:3*i+3]=bytes(tint(p))
    routes=[]
    seen=set()
    for points in CHANNELS:
        ps=poly(points);ix=[idx(p) for p in ps]
        assert not seen.intersection(ix) and all(t[i]==0 for i in ix),(points,ps,[(i,t[i]) for i in ix]);seen.update(ix)
        for j,i in enumerate(ix):t[i]=6 if j==0 else 7 if j==len(ix)-1 else 5
        routes.append(ix)
    for j,p in enumerate(POINTS):
        i=idx(axial(p));assert t[i]==0,(p,i,t[i])
        t[i]=16 if j<3 else 10
        routes.append([i])
    routes.extend([[idx(p)] for p in gates])
    spawn=idx(axial(SPAWN))
    assert t[spawn]==0
    for k in range(1,7):assert t[spawn-k]==0
    header=pack('>12H',N,spawn,3,150,22000,50,135,5,10,20,40,450)+bytes(32)
    b=header+t+pack('>H',len(routes))+b''.join(pack('>'+str(len(r)+1)+'H',len(r),*r) for r in routes)+c+bytes([2,0])
    (out/'maps/level-38').write_bytes(b)
    # Camera-only DAT compatibility header (camera byte 6).
    dat=bytearray(54);dat[0]=N;dat[1]=2;dat[2]=N;dat[52]=12
    (out/'original/level-38.dat').write_bytes(dat)
    print('route lengths',list(map(len,routes))); print('spawn',xy(axial(SPAWN)),'objects',list(map(lambda p:xy(axial(p)),POINTS)),'gates',[xy(p) for p in gates])
if __name__=='__main__':main(sys.argv[1])
