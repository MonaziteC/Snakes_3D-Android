# SELECT chart only

Remove the extra preview-only Z mirroring of Face 0. The normal gameplay camera still mirrors its own basis when applicable; the SELECT map card has a single screen orientation for shared authored X/Z and paints the same face it did before. Face 1, fit, clipping, zoom, and the data of every map are unchanged. This is an Android chart convention, not proof that the original game presented an overhead map card or an absolute top direction.

SIS 35b80–35c24 copies X/Z and sets Y by face; hex staggering and row scale are independent of face. Original localized Select Level title at 630a4 and button draw at 57128–574b8 describe native UI geometry; unavailable direct evidence for a native terrain preview. No playable original was launched.

Actual original DAT point headers matched all packed route starts: L03 20/20, L26 30/30, L35 24/24, L36 49/49, Bonus06 15/15. The Java fixture drives the existing Game/RuntimeCamera geometry for the same anchor on either face. Before, L26 two-row y displacement was −3.280 vs +3.280 screen-down units; after +3.280 on both. Face 1 output is unchanged including L03, L35 and L36. Those last two have 232 and 387 path cells respectively all on Face 1, likewise the preview's chosen face; this does not fix their reported inversion. First anchors (x,z,face): 03 (3,2,1), 26 (18,4,0), 35 (22,5,1), 36 (31,0,1), B06 (39,7,1). L35/36 mode2 coverage is the full 64x64 chart, with all built geometry and chart border included in fit; no known axis swap in that import. B06 spawn Face 0 has only one non-default map cell, while 237/238 route entries are on Face 1: distinct face-selection issue, not addressed here.

Java 8 source compiled and real-map CPU chart fixture passed; no Android GL screenshot, APK or CI.
