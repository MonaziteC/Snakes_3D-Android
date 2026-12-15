# Native root menu tiled scroll

Original ARM backdrop draw: X and Y each move by 2 native pixels per callback, wrap only after crossing the full output width and height, and alternate vertical tile stagger after passing the full height. In the 240×320 capture the X boundary is -240 on callback 120, then -2 on 121. Y is -320 at 160 with phase A, then -2 at 161 with phase B. Also checked at 176×208.

Only Android root uses the new placement and fixed-time cadence; retains current high-definition tile raster, safe-area sizing and alpha, and does not track actual display refresh. Verified native offset transitions, two Android Canvas output sizes, input and root focus, and pixel-identical non-root briefing on six routes, 24 GLES frames at two sizes. This is an adapted tile layout, not a replacement of Options, Select, or page transition time.
