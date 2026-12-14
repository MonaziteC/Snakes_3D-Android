from pathlib import Path
from PIL import Image, ImageChops
p=Path("build/frames")
for stem in ("B01-entry","B01-middle","B01-middle2","B01-end","L25-switch","L06-S","L01-N"):
 first,last,retired=(Image.open(p/f"{stem}-{tag}.png") for tag in ("0","9","retired"))
 for label,x,y in (("first versus retired",first,retired),("last versus retired",last,retired),("first versus last",first,last)):
    box=ImageChops.difference(x,y).getbbox()
    assert box is not None, (stem,label)
    n=sum(v!=w for v,w in zip(x.crop(box).get_flattened_data(),y.crop(box).get_flattened_data()))
    assert n>=100, (stem,label,n)
    print(stem,label,n,box)
