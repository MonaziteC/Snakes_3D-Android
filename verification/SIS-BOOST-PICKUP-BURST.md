# Boost Up pickup burst material
S60v3 CPickup type `0x13000` adds 10 boost fuel, capped at 100 (`0x433ec–0x43408`). The constructor jumps to `0x47b04`; the PC-relative load reads `0xF52` at `0x47b70`. Draw `0x47164` reads the same CPickup color before and after pickup. The model switches from `pickup.bix` to `pickup_explosion.bix`; there is not a second burst color. A targeted ARM instruction replay of the original constructor and both draw branches confirmed this material before rasterization.

Android style 2 previously took `0x88F` (the native style-1 CPickup field) in both of its burst triggers. Only the style-2 entry changes, from bluish `0x8080F0` to orange-red `0xF05020` under the existing RGB444 expansion. Spawn/rendering of intact pickups, other burst materials, effects timing and speed tiles are unchanged.

Run the real-map host regression from the source root:
```sh
mkdir -p build/boost-replay
java -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 -encoding UTF-8 \
  -sourcepath src -d build/boost-replay tests/sis-energy/BoostPickupBurstTest.java
java -ea -cp build/boost-replay io.monazite.snakes.BoostPickupBurstTest
```
The test moves into the authored L11/R303 pickup and a seeded L17 pool pickup, checks emitted effect color and fuel rules, and checks the L11/R300 green pickup and the other palette entries. Before the fix, L11/R303 emitted `0x8080F0`. No Android handset or framebuffer pixel comparison is implied.
