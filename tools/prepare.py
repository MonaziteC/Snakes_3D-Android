from dat import *
from strings_s60 import texts
import re,struct,sys
from collections import Counter
from PIL import Image
import cairosvg
out=Path('assets')
cairosvg.svg2png(bytestring=Path('archive/raw/6r45_1b.mif').read_bytes()[64:].rstrip(b'\0'),write_to='res/drawable-nodpi/icon.png',output_width=192,output_height=192)
for f in Path('archive/raw').glob('*b.r*'):
 l=list(texts(f))
 (out/'lang'/f.suffix[2:]).write_text('\n'.join(s.replace('\n',' ').replace('\r',' ') for s in ['']+l)+'\n')
order=[s.strip().split('.')[0] for s in Path('assets/original/leveldefs.txt').read_text().splitlines() if s and s[0] in 'ilb']
(out/'order').write_text('\n'.join(order))
from boards import generate
generate()
