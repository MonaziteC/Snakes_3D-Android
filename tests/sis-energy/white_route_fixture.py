"""Static-enforced SIS route facts only; does not claim Android collision/tint parity.
Run from repository: python3 tests/sis-energy/white_route_fixture.py
"""
from pathlib import Path
import re, sys
repo = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(repo / 'tools'))
from dat import decode
assets = repo / 'assets'
raw = assets / 'original'

def entries(level):
    b=(raw/(level+'.dat')).read_bytes()
    return [tuple(b[5+3*j:8+3*j]) for j in range(int.from_bytes(b[3:5],'little'))]

def route_in_port(level, j):
    b=(assets/'maps'/level).read_bytes()
    n=int.from_bytes(b[:2],'big'); off=56+2*n*n+2
    for i in range(j+1):
        m=int.from_bytes(b[off:off+2],'big'); off+=2
        cells=[int.from_bytes(b[p:p+2],'big') for p in range(off,off+m*2,2)]
        off+=2*m
    return [(p%n,p//(n*n),p//n%n) for p in cells]

def sweep(n, ticks):
    # 31da8..c0 index reset; 324ac direction +1; 32158..32198 bounce.
    k,step=0,1
    for _ in range(ticks):
        yield k
        k+=step
        if k>=n: k,step=n-2,-1
        if k<0: k,step=1,1

def q12_on_render_after_birth(age):
    # 477d4 +56=0; 31fc0 immediate update; 4757c..98 adds 512/saturates.
    return min(4096,(age+1)*512)

def path_accepts_node(route, node, other):
    # 327f4..32830 only. Membership is necessary, not sufficient for reward.
    return other==0 and node in route

def endpoint_tracking(kind, first=None, armed=False):
    # Only boolean states from 43758..43a14. Native value accounting is separate.
    if kind == 'outside':
        return None, False, None
    if kind == 'middle':
        return ('middle' if first is None else first), armed, None
    if first is None:
        return 'endpoint', True, None
    return None, False, ('candidate-completion' if armed else 'discard-partial')

def default_pickup_award(type_):
    # 37cb8 accepts a trigger override if its vtable+32 returns != -1.
    # These defaults apply only when that override does not supply a value.
    return {0x19000:0,0x1a000:5}[type_]

def route_event_score(board, touches, length, completed):
    # 436a4 chooses length>>4; 43780,438f4,43974 pass tier into 3d934
    # and 437d4 separately passes +724 only after endpoint-origin gate.
    # Score accumulated by the native score-event object, not HUD grouping.
    tier=board[7+(length>>4)]
    return len(touches)*tier + (board[11] if completed else 0)

def four_node_trace():
    # See the 32110 occupancy gate. Assumes no other object occupies the
    # four route cells and no cancellation before we step the terminal cell.
    born={}
    counts=[]
    for tick,node in enumerate(sweep(4,8)):
        # Player movement/collection precedes the path's 38d88 trigger pass.
        if tick>=4:
            touched=tick-4
            assert touched in born
            del born[touched] # 37e44..4c immediately clears board occupancy.
        if tick<7: # Once completion is signalled, do not assume its clear frame.
            born.setdefault(node,tick)
        counts.append(tuple(sorted(born)))
    return counts

def main():
    # Origin gate, not completion correctness: CLevel 3ab84 must still match
    # both endpoint positions on one native trigger and pass its own gates.
    first,armed,mark=endpoint_tracking('endpoint')
    first,armed,mark=endpoint_tracking('middle',first,armed)
    assert endpoint_tracking('endpoint',first,armed)[2]=='candidate-completion'
    first,armed,mark=endpoint_tracking('middle')
    assert endpoint_tracking('endpoint',first,armed)[2]=='discard-partial'
    first,armed,_=endpoint_tracking('endpoint')
    first,armed,_=endpoint_tracking('outside',first,armed)
    assert endpoint_tracking('endpoint',first,armed)[2] is None
    route=[(25,1,4),(24,1,4),(23,1,4),(22,1,4)]
    assert entries('bonus_01')[2]==route[0]
    assert route_in_port('bonus_01',2)==route
    board=decode(raw/'bonus_01.dat')
    from struct import unpack_from
    config=unpack_from('>12H',(assets/'maps'/'bonus_01').read_bytes())
    assert config[7:12]==(5,10,15,20,5)
    assert four_node_trace()[:7]==[(0,),(0,1),(0,1,2),(0,1,2,3),(1,2,3),(1,2,3),(0,1,3)]
    assert default_pickup_award(0x19000)==0 and default_pickup_award(0x1a000)==5
    assert route_event_score(config,route,5,True)==25
    assert route_event_score(config,route[::-1],5,True)==25
    assert route_event_score(config,route[1:],5,False)==15
    assert route_event_score(config,route,20,True)==45
    assert route[0] in board[5] and route[-1] in board[6]
    assert all(p in board[4] for p in route[1:-1])
    assert re.search(r'^100,\s*2,\s*1,\s*108,\s*s,\s*0\b',(raw/'bonus_01.lsc').read_text(),re.M)
    assert list(sweep(4,10))==[0,1,2,3,2,1,0,1,2,3]
    assert [q12_on_render_after_birth(i) for i in range(10)]==[512,1024,1536,2048,2560,3072,3584,4096,4096,4096]
    assert all(path_accepts_node(route,p,0) for p in route)
    assert not path_accepts_node(route,route[0],1)
    assert not path_accepts_node(route,(25,0,4),0)
    p=entries('level-25')[22]
    assert p==(31,0,23) and p in decode(raw/'level-25.dat')[15]
    s=(raw/'level-25.lsc').read_text()
    assert re.search(r'^304,\s*22,\s*0,\s*&110:305,\s*s,\s*0\b',s,re.M)
    assert re.search(r'^109,\s*3,\s*0,\s*304,\s*s,\s*0\b',s,re.M)
    assert not re.search(r'^p:\s*22,',s,re.M)
    print('SIS_WHITE_ROUTE_EVIDENCE_PASS')
if __name__=='__main__': main()
