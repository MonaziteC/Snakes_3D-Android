# Active terrain and shared cell chart

Native CLevel `35d28..35d88` swaps the primary map/palette by selected face
into stack604/596 and the opposite map into stack600. Hex `36074..36110` and
square `36e8c..36f1c` emit terrain using the primary cell. The opposite
cell is read separately only for its object bit 0x10000. Right before draw,
`2bb6c..2bb84` chooses side from the selected physical body Y +128 (negative
→0, nonnegative→1), not from queued destination. Android uses its existing
face-position interpolation and the same sign boundary, not the original full
ring timing. The Android Scene
instead emitted two entire double-sided floor/wall sheets simultaneously,
which overlap in perspective. Keep one terrain sheet for the selected face,
but do not remove opposite-face single pickup/Drop candidates or fill true
holes. Multi-cell route tiles are material, not opposite-face pickup slots;
foes/effects keep their independent actor pass pending native ownership audit.

Mode2 renders a single periodic chart. Its terrain loop chose the nearest
*integer cell* before applying hex stagger, while the old object helper
wrapped X after adding half-column stagger. Exactly at the periodic
half-width those conventions could select opposite representatives for
one cell. Both now use the same integer chart, followed by row parity.
Modes 3/7 keep nonwrapped render coordinates. The Game movement/collision/
hole rules are not modified by this render patch; any disagreement for a
bounded movement or sustained occupation of a true void is separately open.

Fixtures check square/hex and terrain modes 2/3/7 across six actual maps;
level27 has 2471 real holes out of 4096, not missing faces caused by the fix.
