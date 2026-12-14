"""Check source archive and exact inclusion in the signed Android build."""
from pathlib import Path
from zipfile import ZipFile
from hashlib import sha256
import sys
from dat import decode

root=Path(__file__).resolve().parents[1]
apk=Path(sys.argv[1]) if len(sys.argv)>1 else root/'build'/'Snakes-0.5.apk'
original=root/'assets'/'original'
counts={'dat':60,'lsc':60,'spt':101,'bix':27,'adp':39,'txt':13}
for ext,count in counts.items():
    assert len(list(original.glob('*.'+ext)))==count
for data in sorted(original.glob('*.dat')):
    layers=decode(data)
    assert len(layers[11])==1
    assert data.with_suffix('.lsc').exists()
    assert (root/'assets'/'maps'/data.stem).is_file()
with ZipFile(apk) as z:
    assert not z.testzip()
    names=set(z.namelist())
    assert 'classes.dex' in names
    files=[p for p in (root/'assets').rglob('*') if p.is_file()]
    for f in files:
        assert z.read(f.relative_to(root).as_posix())==f.read_bytes(),f
print('All',len(files),'asset files verified, including',sum(counts.values()),'game files.')
print('SHA-256',sha256(apk.read_bytes()).hexdigest())
