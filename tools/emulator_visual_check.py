"""Coarse screenshot gate, not a reference-image/pixel-exact comparison."""
from pathlib import Path
from PIL import Image
import json
root=Path("build/emulator-frames")
metrics={}
for f in sorted(root.glob("*.png")):
    im=Image.open(f).convert("RGB")
    w,h=im.size
    region=im.crop((0,int(.025*h),w,int(.66*h)))
    pixels=list(region.getdata())
    n=len(pixels)
    lit=sum(max(p)>35 for p in pixels)/n
    sat=sum(max(p)-min(p)>40 and max(p)>70 for p in pixels)/n
    white=sum(min(p)>100 and max(p)-min(p)<35 for p in pixels)/n
    metrics[f.name]=dict(width=w,height=h,lit=lit,saturated=sat,white=white)
    if f.name.startswith("opening-wireframe"):
        assert white>.0001, (f.name,"wireframe absent",white)
    elif f.name.startswith("opening-transition"):
        assert lit>.002, (f.name,"blank transition",lit)
    elif f.name not in ("live-level03.png",):
        assert sat>.005, (f.name,"no colored game geometry",sat)
    print(f.name,metrics[f.name])
assert len(metrics)==10, metrics.keys()
(root/"metrics.json").write_text(json.dumps(metrics,indent=2))
