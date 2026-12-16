"""Generate ranking witnesses by running only the two ARM insertion blocks.

Pass the exact S60v3 decompressed E32 body (E32 code offset stripped,
SHA-256 b9c9898ca0e4bbb8f5f9b513d5a59e8f304acb1f97d42848c4d5a5ea0a34fb02).
Unicorn is required. No platform or game executable is launched.
"""
from hashlib import sha256
from pathlib import Path
from random import Random
from struct import pack, unpack
import sys

from unicorn import Uc, UC_ARCH_ARM, UC_MODE_ARM, UC_HOOK_CODE
from unicorn.arm_const import (UC_ARM_REG_LR, UC_ARM_REG_PC, UC_ARM_REG_SP,
    UC_ARM_REG_R0, UC_ARM_REG_R1, UC_ARM_REG_R4, UC_ARM_REG_R8, UC_ARM_REG_R10,
    UC_ARM_REG_R11)

ARM = Path(sys.argv[1]).read_bytes()
assert sha256(ARM).hexdigest() == 'b9c9898ca0e4bbb8f5f9b513d5a59e8f304acb1f97d42848c4d5a5ea0a34fb02'
BASE = 0x100000
STRIDE = 0x2cc
FIELDS = (0x69a4, 0x859c, 0xa194)

def write(u, offset, value):
    u.mem_write(BASE + offset, pack('<I', value))

def read(u, offset):
    return unpack('<I', u.mem_read(BASE + offset, 4))[0]

def run(board, candidate, game_over):
    u = Uc(UC_ARCH_ARM, UC_MODE_ARM)
    u.mem_map(0, 0x80000)
    u.mem_write(0, ARM)
    u.mem_map(BASE, 0x60000)
    u.reg_write(UC_ARM_REG_SP, BASE + 0x50000)
    u.reg_write(UC_ARM_REG_LR, 0x800)
    u.reg_write(UC_ARM_REG_R0, BASE)
    write(u, 0x3b4, 0)
    write(u, 0x6990, candidate[0])
    write(u, 0x3c4, candidate[1])
    write(u, 0x6994, candidate[2])
    for i, entry in enumerate(board):
        for field, value in zip(FIELDS, entry):
            write(u, field + i * STRIDE, value)

    def stub(mu, addr, size, data):
        # Only skip persistence and the descriptors carried after each integer.
        if addr in (0x26f08, 0x6dc74):
            mu.reg_write(UC_ARM_REG_PC, mu.reg_read(UC_ARM_REG_LR))
    u.hook_add(UC_HOOK_CODE, stub)
    if game_over:
        u.reg_write(UC_ARM_REG_R4, BASE)
        u.reg_write(UC_ARM_REG_R8, BASE + 0x6000)
        u.reg_write(UC_ARM_REG_R10, 0xb3)
        u.reg_write(UC_ARM_REG_R11, 0)
        start, end = 0x2a710, 0x2a894
    else:
        start, end = 0x27140, 0x800
    u.emu_start(start, end, count=8000)
    assert u.reg_read(UC_ARM_REG_PC) == end, hex(u.reg_read(UC_ARM_REG_PC))
    accepted = u.mem_read(BASE + 0x2e4, 1)[0]
    return accepted, tuple(tuple(read(u, f + i * STRIDE) for f in FIELDS) for i in range(10))

def csv(entry):
    return ','.join(str(v) for v in entry)

rng = Random(1947)
board = ((0, 0, 0),) * 10
vectors = []
# Build a reachable table and exercise repeated fields including all-zero empty slots.
for i in range(72):
    candidate = (rng.randrange(8), rng.randrange(5), rng.randrange(6))
    vectors.append((board, candidate))
    _, board = run(board, candidate, True)
# Include scrambled persisted rows, duplicate tuples and uint32 comparisons.
for i in range(40):
    vals = range(7) if i % 2 else (0, 4, 0x7fffffff, 0x80000000, 0xffffffff)
    candidate = tuple(rng.choice(vals) for _ in range(3))
    source = tuple(tuple(rng.choice(vals) for _ in range(3)) for _ in range(10))
    vectors.append((source, candidate))
for board, candidate in vectors:
    primary = run(board, candidate, False)
    assert primary == run(board, candidate, True), (board, candidate)
    print(csv(candidate), '|'.join(map(csv, board)), primary[0], '|'.join(map(csv, primary[1])))
