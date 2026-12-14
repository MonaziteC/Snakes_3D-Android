# Original SIS evidence (research only)

Source archive/raw/6r45_1b.exe, decoded E32 payload 512984 bytes, original payload offsets below.

## Input record/replay
- 0x4184c calls 0x40e14 at 0x41998. 0x40e28..0x40e9c replays 9 raw flags from 512 32-bit words at body+0xd00; read +0x1504, write +0x1500, flags +0x1508/+0x1509. Changed input resets corresponding consumed latch. Preserve original cursor wrap order, including write==0.
- 0x40ea0..0x40ef0 records raw flags, preserving upper bits.
- 0x296fc..0x29704 and 0x29c4c..0x29c54 set replay/special and reset read. Opening exit 0x29514..0x29520 clears flags/indices. 0x3e920..0x3e938 clears history; 0x446a0..0x446b0 conditionally clears.
- Empty history gives neutral input, but write==0 need not mean empty after wrap.

## Wall direction and flags
- 0x42cd8..0x42cec random modulo 10 selects initial turn-side priority. 0x42cf4..0x42da0 queries native terrain.
- 0x42f8c..0x42fac tests prior contact plus face occupancy bit (1 << (24 + body+c5c)), or both bits of 0x20200. The mask literal at 0x43ec0. 0x42fb0..0x43060 first two retries turn from current direction and alternate side, subsequent retries from requested direction without alternating. Hex table is not exhaustive. 0x430e0..0x43128 caps attempts at six; exceptional state remains unresolved.
- Later DAT loader audit: jump table 0x3bc40..0x3bccc uses index at stack+0x714. Raw types 0 and 1 write 0x20100 (0x3bcd0..0x3bce0) and 0x20200 (0x3bce4..0x3bcf4); types 2/3/4 OR 0x40000/0x80000/0x200000 at 0x3bcf8..0x3bd24. Type 5 construction ends with 0x100000 OR at 0x3bf60; type 6 ORs 0x400000 at 0x3bf74 and neighboring locations. Getter 0x37f1c..0x37fc0 clears 0x20000 unless level field at +0x11b54 equals 3. Need distinguish this field from Android rawMode and validate on actual maps before implementing.
- Special flag skips occupancy updates 0x4314c..0x43180, interaction dispatch 0x43280 and early returns 0x45560,0x45d04. Not universal collision immunity.
- 0x2952c calls 0x461a4 local state reset, not full body reset 0x44078. Preserve motion history at handoff.

## Intro/outro
Opening normal state 5/14 has 100+33 world/camera updates. Completion state 6 jump table 0x299a4: six substates all call world 0x267dc before camera 0x24ee0 (world call sites 0x29b24, 0x29bb4, 0x29c5c, 0x29cb4, 0x29d80, 0x29e24). Angle increments 8,16,16,24,24,16 Q12 units. Phase 2 sets special replay flags each tick. Framebuffer/overlay color mapping and exact terminal interaction not fully recovered. OriginalOutro in old main is a draft, not the complete native state clock. Compare to existing newer OrdinaryCompletionSequence and SisEffects.

## Test boundaries
525824 independent Java input reference comparisons, 1200 executions of the narrow call-free original ARM direction block, 64 retry-predicate combinations passed in local research. No whole ARM game emulation or all-map trajectory equivalence. Do not claim runtime restoration until integrated and tested on recovered HD source.
