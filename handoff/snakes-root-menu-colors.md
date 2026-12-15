# SIS root menu focus colors

Scope: root menu only. Retain safe-area layout, dark violet button base #106 (RGB444), and the actual Android menu destinations. The original paints a white-on-focus flash with RGB444 sequence FFF DDD BBC 99B 87A 659 438 217 106. Nonfocused labels use 669, focused steady labels AAF; a triangular pulse runs on the side rails, not the whole button. Root menu width/spacing is not being redesigned.

An ARM CButton trace matched 82 sample rows at the primitive draw interface; sampling 1, 3, or 6 display frames per game callback gives the same output at each callback. API 35 compilation and Android desktop menu interaction confirmed New, Continue, Select→launch and Options→Back at 240×320 and 1088×2432. The fixed timebase avoids refresh-rate-dependent animation.

Separate, not implemented here: original push/return compress/expand of four updates each, moving tiled background, and submenus. The 15-update original helper is a different transition, not root entry.
