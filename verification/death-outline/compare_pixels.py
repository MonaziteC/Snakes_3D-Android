"""Compare prior/new actual Scene meshes rasterized with the same Mesa GLES shader."""
import pathlib,sys
from PIL import Image,ImageChops
old,new=map(pathlib.Path,sys.argv[1:3])
diffs=set()
changed_stages={'next-phase1','pause-after','phase2','terminal','state3'}
for out in sorted(new.glob('*.png')):
 inp=old/out.name
 a,b=Image.open(inp),Image.open(out)
 diff=ImageChops.difference(a,b)
 if diff.getbbox() is None:
  assert not (out.stem.startswith('level-') and any(out.stem.endswith('-'+s) for s in changed_stages)),out
  continue
 assert (out.stem.startswith('level-') and any(out.stem.endswith('-'+s) for s in changed_stages)),out
 diffs.add(out.stem)
 ca=dict((col,k) for k,col in a.getcolors(a.width*a.height))
 cb=dict((col,k) for k,col in b.getcolors(b.width*b.height))
 assert ca.get((0,0,0),0)<cb.get((0,0,0),0),out
 # Every terrain wire uses the original-look gray source; fog can dim its exact RGB.
 gray=lambda h:sum(v for c,v in h.items() if c[0]==c[1]==c[2] and 63<=c[0]<=136)
 assert gray(cb)>gray(ca),(out,gray(ca),gray(cb))
 print(out.stem,'black-pixel delta',cb[(0,0,0)]-ca[(0,0,0)],'wire gray',gray(ca),'→',gray(cb))
assert len(diffs)==8,diffs
assert {p.name for p in old.glob('*.png')}=={p.name for p in new.glob('*.png')}
for n in ['ordinary-completion','level-01-opening','level-03-opening','level-01-respawn-opening','fresh-after-terminal','skipped-phase1']:
 assert n not in diffs
print('DEATH_TERRAIN_GLES_PIXEL_PASS changed=8 invariants='+str(len(list(new.glob('*.png')))-8))
