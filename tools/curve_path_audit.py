"""Reproducible opcode and constants check for recovered steady curve/trail."""
from decode_game import payload
from hashlib import sha256
import struct
b=payload()
assert sha256(b).hexdigest()=='b9c9898ca0e4bbb8f5f9b513d5a59e8f304acb1f97d42848c4d5a5ea0a34fb02'
u=lambda a:struct.unpack_from('<I',b,a)[0]
assert [u(0x341dc+4*i)-0x8000 for i in (2,3,7)]==[0x34204,0x342c0,0x34c14]
assert u(0x34c2c)==0xe2451b01 and u(0x3591c)==0xe3a00a01
assert u(0x34fc0)==0xe3a00101
c=int(struct.unpack_from('<f',b,0x35104)[0]);assert c==25739
assert u(0x32008)==0xe3a0c008 and u(0x320cc)==0xe3822601 and u(0x320e4)==0xe3822602
assert u(0x321a4)==0xe2000007 and u(0x327ac)==0xfff and u(0x321d0)==0xe3a08902
assert u(0x6f09c)==0xe3a01a0f
for n in (32,64):
    divisor=(-1024*c)>>12
    r=(int(1073741824/divisor)*(n<<13))>>18
    print(f'n={n}, step={-1024//n}, signed radius Q12={r}, radius in cell units={-r/8192:.6f}')
print('RGB444 trail newest to oldest:',*[f'{((q:=15*(7-age)//8)<<8)|(q<<4)|min(15,8+q):03x}' for age in range(8)])
print('Binary hash and opcode constants verified.')
