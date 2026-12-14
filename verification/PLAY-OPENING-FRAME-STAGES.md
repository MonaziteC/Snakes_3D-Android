# Reference: whole-frame opening RGB444 ordering

Decoded E32 SHA256 b9c9898ca0e4bbb8f5f9b513d5a59e8f304acb1f97d42848c4d5a5ea0a34fb02. No production GL changes.

1. Normal state 5 initializes post palette mode 4 and factor 0 at 29618–29624. The jump-table entry 228e0 contains 2a8fc (subtract 0x8000 relocation bias), selecting the multiplicative table at gfx+620 via 228fc/22900.
2. The per-render frame function runs 1979c → 229bc before raster commands (clear or mode-2 previous-frame RGB444 decay, factor 14). Current world is queued before opening text in 2d220/2d5a0. Those write into the **same** bitmap, not two layers composited after presentation.
3. 1a014 → 228b4 applies the post palette after all queued draws, and 22998–229b0 advances factor each render call, clearing mode after 16. It is independent of world logic tick; a single game tick need not imply one presentation.
4. A reference test stamps disjoint and overlapping world/text pixels, verifies the initial Q12 fade (0..15 per submission) and mode-2 prior text/world retention. Opaque layer stamps model ordering only; glyph coverage, object fill, dithering, hardware quantization and optional error-buffer branches are outside this fixture.

Android currently keeps GL Scene history but draws the overlay in a separate Canvas. Reproducing the frame needs a shared GPU target for both layers, then a distinct destination for the post-palette/previous-frame ping-pong. Never read the active framebuffer as a texture while it is bound for drawing. No CPU readback in the hot path. Native rendering swap observation and actual Android GPU performance and pixels remain gates, not findings.
