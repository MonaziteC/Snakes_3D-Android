# Victory orbit: continue energy-channel animation

P17's normal settlement stopped aging and advancing channel light and rotating plates, while the authored L07/L26 paths kept their updates. The native ordinary victory state still ticks the CLevel objects and route sweep (0x267dc → 0x37fc4, 0x3880c, 0x38d88). Bright path tiles can briefly saturate when the snake reserves them; a bright tile should not be stuck on its last color.

Restore one occupancy update around ordinary settlement movement. Do not change pickups, scores, completion timing, occupancy highlight, intentional whole-scene fade/flash or authored routines.

Normal menu natural victories: the longest white run for the reproduced tile in levels 09/10/20 (cells 1390/1772/1602) was 13/23/14 callbacks before the fix; each drops to at most 3 after it. The separate L26 channel trace is unchanged when testing this change alone. These are logical rendered-material tests, not physical phone screen measurements.
