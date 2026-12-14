"""Coarse screenshot gate, not a reference-image/pixel-exact comparison.
Always report every capture, including failures, before raising.
"""
from pathlib import Path
from PIL import Image
import json
root=Path("build/emulator-frames")
metrics={}
failures=[]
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
        if not white>.0001: failures.append((f.name,"wireframe absent",white))
    elif f.name.startswith("opening-transition"):
        if not lit>.002: failures.append((f.name,"blank transition",lit))
    elif f.name not in ("live-level03.png",):
        if not sat>.005: failures.append((f.name,"no colored game geometry",sat))
    print(f.name,metrics[f.name],flush=True)
if len(metrics)!=10: failures.append(("capture count",len(metrics),10))
(root/"metrics.json").write_text(json.dumps(dict(frames=metrics,failures=failures),indent=2))
assert not failures,failures
