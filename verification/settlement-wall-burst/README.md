# Soft wall bursts during line-mode victory

S60v3 ARM code offsets (uncompressed E32 from the original SIS):

* Ordinary settlement at `29c44–29c5c` writes the impact-sound suppression flags before calling the normal world update `267dc`. The existing `26bf8→46528` no-length-loss gate does not disable wall effects.
* A soft-wall hit `42e0c–42e68` tests that sound flag but calls `3a7c0` even when silent. The callee clears the hit cell's `0x20000` wall bit (`3a858–3a864`) and activates an effect-pool entry for resource 15 (`3a8dc–3a948`).
* Later ordinary settlement render checkpoints call `2bad8` (`2cc5c`, `2cdbc`, `2d240`). Its world draw `37af8` enters the terrain pass with line mode enabled (`37b34`), then submits active pooled effects after terrain (`37c5c–37ca0`). The wall model is not disabled by line mode. This verifies continuation of the animation in the original program, not pixel-perfect native material or timing.

The Android game already clears the wall and queues the effect; this change restores only its filtered-out drawing. It uses the existing wall model/material and port animation clock, keeps other world objects suppressed in the outline pass and leaves collision, scoring and audio untouched.

Run with a JDK and Android 35 framework stubs (or pass `ANDROID_JAR=/path/to/android.jar`):

```bash
verification/settlement-wall-burst/run.sh
```

Host test only: drives natural target collection and settlement on L13, L21 and L28 with Continue and Select scoring modes; invokes the actual outline-pass dispatcher at the impact and inspects the generated mesh before GLES submission. Checks same-face placement, animation, expiry, non-wall effect filtering, wall removal, no length/life loss and no sound. It does not measure GPU screenshots or phone rendering.
