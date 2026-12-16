# SNAKES letter-pickup animation clipping

Baseline e7ff15ff34c4a16f324b372ea17d7328178fabd2. The SIS animation intentionally grows and rotates the SNAKES word during its last eight callbacks. The Android-only 78-unit row clip cut off its top and bottom. Draw the SNAKES animation with the existing game viewport clip, not the static word-row band. Keep NOKIA's separate treatment, all timing, contours, colors and letter/bonus progression.

Desktop raster gate from ordinary campaign and level-select pickups: 468 SNAKES raster cases across six authored letters (including both S slots) and three viewport sizes; 180 sampled frames through age 40 or at removal byte-identical. All 36 final-zoom frames visibly extend above and below the former clip. 10 NOKIA samples unchanged. This is not physical-device validation.
