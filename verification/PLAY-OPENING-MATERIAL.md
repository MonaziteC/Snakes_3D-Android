# Normal opening snake material

Verified against decoded original E32 b9c9898c... b02, addresses are payload offsets.

- In normal state 5, 296f0 sets CLevel +0x1265c, and 296fc independently sets Body +0x1508. 29508 / 29514 clear both on P2's 33rd update (total 133), then 29544 starts the level timer and 29560 enters state 2.
- The engine +0xc09c write at 2990c (at 80) is a dispatch repeat/fast-forward gate. 2993c checks it and 29944 loops inside the dispatcher, unlike terrain or actor color. Original input code at 3084c–30850 can clear it. This does not toggle either visual material.
- Body +0x1508 is read at 3e9ec. In that branch 3ea00–3ea10 sets color operands [sp+960/964] to black and [sp+968] to RGB444 0x888 before the otherwise shared geometry path. 3f084/3f238/3f78c consume black in polygon submissions; 3f148/3f7ec consume 0x888 for command 0x121 at 3f16c/3f828/3f84c. That command dispatches to 8e54 and walks projected pairs starting at 8e78. CLevel independently applies its own gray tint at 3609c/36eb4 and retains the hole test at 360a4/36ebc.
- Integration changes color selection for the existing Android snake faces and ribbons only. No ordinary-play color, geometry, text, timing, touch or camera change. Android uses its existing fog and edge shapes; this is not pixel-identical native render. Bonus state 14 is not claimed.
- Original frame order is 1979c → 229bc before world/text command raster, then 1a014 → 228b4 post-palette fade. Mode 2 uses the LUT at (0xe000 | RGB444) per previous framebuffer texel; mode 1 clears at opening completion. Current Android Scene feedback doesn't include separate Canvas text or the original post-palette path; this candidate deliberately does not change that. The test exercises the native CPU compositor as an independent reference, not a GPU screenshot or a claim of identical Android output.

Follow-up visual-only variant: applies the same color gate after the later edge-to-edge and convex-body merge. It leaves every `snakeVertex` selected column, half-grid station, and visible-ring condition untouched; only the color parameter differs. It is not part of the prior preview.
