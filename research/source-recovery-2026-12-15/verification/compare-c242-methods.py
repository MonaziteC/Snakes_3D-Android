from pathlib import Path
from hashlib import sha256
from json import dumps
from zipfile import ZipFile
import tempfile
tempfile.tempdir=str(Path.cwd())
from androguard.core.dex import DEX
from loguru import logger
logger.remove()
P=Path; NS="Lio/monazite/snakes/"
def h(x): return sha256(x).hexdigest()
def insnorm(ins,pc):
    ops=ins.get_operands(pc)
    vr=tuple((int(o[0]),*(o[2:] if int(o[0])>=256 and len(o)>2 else o[1:])) for o in (ops or ()))
    return ins.get_name(),vr,ins.get_output(pc) if ins.get_op_value()>=256 else ""
def index(f):
    with ZipFile(f) as zip:
        bins={i.filename:h(zip.read(i)) for i in zip.infolist() if not i.is_dir() and not i.filename.startswith("META-INF")}
        dex=DEX(zip.read('classes.dex'))
    methods={}
    for c in dex.get_classes():
        cl=c.get_name().removeprefix(NS).removesuffix(";")
        for m in c.get_methods():
            key=cl+'::'+m.get_name()+m.get_descriptor()
            ins=[insnorm(i,pc) for pc,i in m.get_instructions_idx()]
            z=(m.get_access_flags(),ins)
            methods[key]=(h(dumps(z,default=str,ensure_ascii=False).encode()),m)
    return bins,methods

import sys
accepted=Path(sys.argv[1]); reference=Path(sys.argv[2])
with ZipFile('reference-c242-dex-only.zip','w') as z:z.write(reference,'classes.dex')
_,a=index(accepted);_,b=index(P('reference-c242-dex-only.zip'))
watch={
'Game':{'refreshDrops','move','visitReservedAfterWhite','stepRound','activeWorldTick'},
'Main':{'onWindowFocusChanged','playPress','onCreate','onPause','onResume'},
'OriginalSegmentPresentation':{'eligible'},
'Scene':{'snake','render','onDrawFrame'},
'SisPages':{'build','toggle'},
'SisVectorLogo':{'read'},
'TouchProbe':{'exercise','send','point'},
'BoardGeometry':{'radiusQ12'},
'BoardGeometry$Curve':{'<init>'},
'RuntimeCamera':{'headX','headZ','matrices'},
'SisMenu':{'activate','layout'},
'OriginalClockPlacement':{'extentPx','snapPx'},
'OriginalSnakeRingStations':{'firstDistance'},
'OriginalTerrainMatrices':{'update'},
'OriginalDeathFlow':{'advance'},
}
for k in sorted(a):
 cl,name=k.split('::',1)
 if name.split('(')[0] in watch.get(cl,()):
  same=k in b and a[k][0]==b[k][0]
  print('EXACT' if same else ('DIFF' if k in b else 'MISSING'),k)
