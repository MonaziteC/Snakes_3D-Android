"""Rebuild the Snakes S60 class index and selected annotated ARM listings in build/."""
from pathlib import Path
import struct
import hashlib
from capstone import Cs, CS_ARCH_ARM, CS_MODE_ARM
from decode_game import payload

image = payload()
assert hashlib.sha256(image).hexdigest() == "b9c9898ca0e4bbb8f5f9b513d5a59e8f304acb1f97d42848c4d5a5ea0a34fb02"
out = Path(__file__).resolve().parents[1] / "build"
out.mkdir(exist_ok=True)
base = 0x8000

def word(p):
    return struct.unpack_from("<I", image, p)[0]

with (out / "class-index.txt").open("w") as f:
    for pos in range(0x78e58, 0x79d90, 4):
        info = word(pos) - base
        if not 0x78500 <= info < 0x78958:
            continue
        p = word(info + 4) - base
        if not 0 <= p < len(image):
            continue
        name = image[p:p+64].split(b"\0")[0].decode("ascii", "replace")
        methods = []
        for slot in range(pos + 4, pos + 104, 4):
            offset = word(slot) - base
            if not 0 <= offset < 0x72000:
                break
            methods.append(f"{offset:05x}")
        print(f"{pos+4:05x}", name, *methods, file=f)

# Offsets are relative to the decompressed payload. Constant pools and switch
# tables inside these ranges may also decode as instructions.
spans = [
    ("bit input", 0x5de4, 0x5e64),
    ("level complete", 0x26a90, 0x26c20),
    ("bonus", 0x29a50, 0x29b10),
    ("path end flags", 0x320a0, 0x32184),
    ("pickup values", 0x37e64, 0x37ed4),
    ("refill", 0x38de8, 0x38fb0),
    ("grid directions", 0x391ec, 0x39460),
    ("grid", 0x3b110, 0x3b168),
    ("board header", 0x3b4d0, 0x3b6e0),
    ("script", 0x3cb2c, 0x3cdb8),
    ("initial drops", 0x3d350, 0x3d440),
    ("score", 0x3d934, 0x3da34),
    ("CSnakeBody constructor", 0x3da34, 0x3e5d4),
    ("head mesh", 0x3f0b0, 0x3f18c),
    ("ring mesh", 0x3f680, 0x3f894),
    ("tail mesh", 0x3faa4, 0x3fb50),
    ("speed", 0x40d14, 0x40e14),
    ("wall", 0x42dd0, 0x42f90),
    ("pickup effects", 0x43380, 0x43660),
    ("path scoring", 0x43760, 0x439f8),
    ("spawn", 0x44130, 0x44264),
    ("seeker collision", 0x45298, 0x45360),
]
arm = Cs(CS_ARCH_ARM, CS_MODE_ARM)
arm.skipdata = True
with (out / "snakes-arm.s").open("w") as f:
    for title, begin, end in spans:
        print("\n@ " + title, file=f)
        for addr, size, op, args in arm.disasm_lite(image[begin:end], begin):
            print(f"{addr:05x}  {word(addr):08x}  {op:10s} {args}", file=f)
print("Created build/class-index.txt and build/snakes-arm.s")
