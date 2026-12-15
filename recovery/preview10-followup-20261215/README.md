# Preview10 turn fixes

Build the current candidate in a new directory from the repository root. Use Bash, GNU patch, unzip, JDK 21, and Android platform 35. The script verifies eleven source manifests, copies the matching assets and resources, and keeps host tests separate from Android classes.

```sh
export ANDROID_HOME=/path/to/android-sdk
bash recovery/preview10-followup-20261215/assemble-turns.sh ../snakes-turns --test
```

Use the resulting `src/`, `assets/`, `res/`, and `AndroidManifest.xml` together for packaging. The version remains Preview10 (24) pending release. The repository root still contains the older app. For a working tree already built from 046c781, apply only [briefing.patch](briefing.patch) with `patch -p1`. For earlier trees use the assembly script in a new directory. The baseline patches below are retained for reproducibility.

## Before-level instructions

* The SIS parser at 3c938–3ca40 reads T1 through T9 from the level script. At 2cbbc the renderer submits the world, then 2cbc0–2cc28 scans nine UTF-16 slots at offset 11d34 with stride 100 hex. It skips empty strings and draws white text across the screen from y=5 with a 15-unit advance. Each of the 15 campaign scripts uses seven resource IDs. Preserve the authored breaks and explicit space lines for each locale.
* Reuse the main menu tile positions, movement, theme, opacity and vector art. The GL pass draws the tiles before the world so the logos stay behind the 3D map. The Android adaptation fits the projected vertices to at most 84% of the safe width and 90% of the map area. A single full-screen release advances the campaign. The level selector and playable opening clock/lives use their existing paths.
* BriefingTest verifies all 15 level scripts and projected bounds across five viewports and 72 angles per viewport.

## Settlement frames and HUD

* Keep each snake joint in the chart nearest its predecessor. Head-relative wrapping alone connected opposite sides of small maps when a body exceeded half the map width. Draw the occupied rim and tint only on the local copy of a repeated tile.
* Preserve play draw distance and fade during the orbit and wireframe phases. Sample consecutive projections, snake vertices and ribs at display time. Flat worlds require equal and opposite adjustments for the relative ground origin and the actor. Reset on paused clocks, missed updates or camera changes. Reuse the transition texture while only the pause icon or the final static total is visible. Simulation and scoring keep their original cadence. Host samples cannot measure device frame rate.
* SIS 2b744–2b870 bypasses the objective bar for flag 1 (295a0–295d4). The Android bonus timer fraction has been removed in play and opening. 2b8a8–2b940 and da2c–dac4 show six digits minimum and a separate multiplier. Fit the score to the 93-unit bar, including longer scores. Keep the Android safe area and use the supplied capture for the white multiplier scale.
* 2dc08–2dfec and the position table at payload 76148 show 1–3 icons staggered by eight ticks from tick 64. For more lives draw one icon and count up from tick 72 to 80. This row belongs to the opening.
* Pickup 433b4–433cc requests slot 4. Resource, slot and RGB444 tables at payload 762dc, 76308 and 76334 map it to Chinese resource 389 and color 5f1. 24e68–24eb0, 22008–220ac and 2b4f0–2b5a4 give the 20-tick hold, fade and vertical centre at 5/16 of the screen. Android approximates the fade with alpha.
* ResultsTest checks half-width crossings on levels 01–04, repeat filtering, presentation endpoints on flat and curved maps, life timings, score layout, bonus bar suppression and pickup notices.

## Play sounds, shield floor, bonus HUD and completion motion

* SIS payload offsets refer to the SHA-256 below. UTF-16 names at 5109c and 511d4 load into slots 2 and 4 via 50df0–50e08 and 50f10–50f28. The shield path checks slot 2 at 418dc–418fc, uses the repeat branch at 40c10–40c40 and stops at 414d0–414e0. The low time warning compares remaining whole seconds with 5 and requests slot 4 with count 255 at 2692c–26970 and 26b08–26b4c. See 26b78–26b90 for its stop. Android keeps one SoundPool loop per active effect, stops both on pause and re-evaluates them on resume. It uses the game timer with the same whole-second threshold.
* Exclude pickup 5 from the black tile overlay in both authored and dropped item passes. Bonus play uses the regular clock, shield slot, score alignment and opening layout with its own title and time-based bar. Options now contains Skip intro directly. Remove the FPS recorder, export action, file callback and frame instrumentation.
* When no existing settlement controller owns the actor, the world clock now advances the existing reservation or bounded-board leg and replays recorded turns. These extra movement updates do not award pickups or deal damage. The original four campaign controllers and bonus controller retain their own scoring. The last boss now settles before routing to the optional bonus or ending.
* `FinishTest` loads the real launcher configuration, forces the objective at the start of play and checks actor and camera progression through all six phases on 36 levels in campaign and practice. It also checks all six bonus HUD states, the shield shadow and simulated sound handles. A separate local geometry check inserted a shield on each map and verified that the original vertices were unchanged apart from the 216 shield vertices. Phone playback and frame timing remain unverified.

## Perspective horizon, section orientation and play HUD

* Flat repeating boards retain the old X/Z fade rectangle’s maximum reach at every yaw. The forward fade ends at `(radius - 2.5) * hypot(1, rowSpacing)`, about 15.21 physical tile widths on level 07. Intersect each staggered row with the padded viewport and the far plane. Wrap the tile lookup while leaving its projection unwrapped. Use the visible copy for distant channel pieces, drops and hunters. Curved and bounded terrain, overhead views and wire fog keep their previous behavior.
* The 688×1536 level 07 software GLES check used a straight frame, a turn and the new heading. All three RGB buffers matched a wider reference sweep without row clipping. The last sample submitted 22,410 pre-snake vertices versus 40,158 on 109527c. These counts describe one view, not device performance.
* The 2–3–4 rib at SIS offset 3f828 must follow the exposed ridge. Use the same local ring axes for the raw and interpolated poses of the head, sleeves and tail. The extra half-turn in the interpolated path put that ridge behind the lit surface and depth bias made it visible through the band. Align the native fallback too. The local height is converted to the active face during projection.
* In the payload identified below, the regular HUD at 2b8e8–2b940 calls 462e4 then d248. The formatter writes ASCII x and converts 0 to 1 at 46300–4630c. Keep the multiplier visible at 1. This affects only the readout.
* The ordinary HUD at 2b468–2bab4 has no persistent center row for the level number, life count or letter collections. Keep the opening title, death life display (2dcxx–2dfxx), and temporary word rows (2bef4–2c134, 272bc, 27408). Neither inventory nor scoring changes.

`HorizonTest` checks 4,096 headings at two viewport widths on square and hex grids, wrapped pickup placement, section orientation on levels 07, 15, 16, 20, 25 and 26 (including the underside), and six multiplier cases. Host replay and software GLES checks do not measure Android device performance.

## SIS visual and transition fixes

The reference is the decoded game payload with SHA-256 `b9c9898ca0e4bbb8f5f9b513d5a59e8f304acb1f97d42848c4d5a5ea0a34fb02`. Addresses below are hexadecimal payload offsets.

* **Hunters.** 23a0c/23a18 load the two materials. 23af8–23b6c assigns 0xf00 to model IDs 9–11 and 23c08–23c48 assigns 0x80d7 to IDs 12–13. The pickup and snake bots select these families at 4a2cc and 4b650. 1d0cc forwards the material and 6eb94–6ebb0 separates the low 12 color bits from the high flags. Android uses red and green RGB bases with its own mesh lighting.
* **Cell edges.** 40a44 calls 407c0 before drawing the snake. 40860–40a20 walks distinct positions in the 64-entry trail and draws up to five outlines via 0x121. The table at 767f4 is FFFF, FAAA, F888, F666, F444. The inset comes from 3db04–3df68. Use the native reservation and quarter stations where available, otherwise use the body cells. GLES line thickness scales with render width.
* **Floor and walls.** 35d18, 35f3c–35f7c and 36d5c–36d94 switch the three floor batches between polygons and outlines. Wall triangles use separate color tables at 76360/763b4, indexed buffers set up at 35dd4–35de8 and submissions at 37a28/37a34. Preserve the port's solid wall materials on both faces. The Android outline pass omits dynamic colored objects and debris. Effects keep aging during the initial moving, full-color part of completion.
* **Clock.** 2da28–2dc04 places the opening icon and digits at virtual y=114, then draws the localized unit in a full-width box at y=130. The coordinate conversion at 22c20/22c38 adds (32,56) on 240×320. The time award at 2ecbc–2eda4 uses three digits and a separate heading. Android centers the combined icon and digit row, retains the opening unit underneath and keeps the outgoing bonus digits next to the icon. The view selector uses a vector camera and the existing touch target.
* **Timing.** Sample the 16-step palette from the current intro, completion or respawn phase. Repeated renders do not consume extra steps. The post-process expands RGB444 to the full display range. The first wireframe is covered by white. The final fade closes to black.

`VisualTest` runs with the assembly command. It checks timing with repeated draws, ordinary and bonus settlement, death with and without lives, HUD placement, effect expiry, five distinct rim shades and the wall/floor geometry split. These are host checks. Device rendering and frame pacing require separate validation.

## Campaign-wide frame presentation

The old straight section used the direction of motion as seen on the current face. The signed turn and edge renderers used the raw heading with a separate pitch. On the underside, the extra half turn swapped left and right at the seam. SectionFrames now caches each native section once per tick in the same head-relative coordinates. It interpolates the raw angles and centers before projecting the rings, outlines and taper. Flat squares, flat hexagons, bounded maps and curved maps keep adjacent camera samples during crossings. A dedicated audited mode-3 actor continues to own its own display. Ordinary floor tiles can be skipped only when a conservative bound lies completely outside one clip plane.

Run the assembly command above with `--test`. CampaignFrames follows the order asset for 36 campaign and six bonus maps. Intro cards and the ending are excluded. It uses two scripted AUTO routes at 60 Hz and two repeated underside turn routes on level 20 in all five camera selections at 120 Hz. Each input runs to its time limit or an earlier loss, respawn or completion. The 94 world-state signatures match 5f44e92.

| Host probe | 5f44e92 | Current |
| --- | ---: | ---: |
| Identical consecutive view-projection matrices during 93 face crossings in 84 AUTO runs | 573/1022 | 0/1022 |
| Reversed adjacent cross-sections across the two L20 AUTO underside turn runs | 595 | 0 |
| Reversed adjacent cross-sections across all ten L20 underside turn runs | 3098 | 0 |

The reversal counter counts pairs per rendered sample with a normalized horizontal dot product below -0.96. Only eligible native body sections are tested. The floor probe checks actual rim vertices of 134,927 rejected tiles on a synthetic grid of 246,477 positions. These are host-side geometry and motion checks. The probes do not measure GPU time, phone frame pacing or complete playthroughs.

## Previous curved exterior crossing candidate

Already assembled 9200796 sources need only the curved-edge patch. The camera now keeps its previous world anchor across a continuous exterior crossing. Both signed legs use the same elapsed time as the head and body sections. Apply one native pitch step per world update and ease back to the HUD camera over six updates. New actors, discontinuities and hard impacts invalidate the history.

FlipReplay covers two level 20 face crossings at 60 and 120 Hz, camera selections 2 and 3, regular and delayed HUD. In the 120 Hz selection 2 replay, the camera forward axis previously held for 48/58 samples. It now holds for 0/58. Peak angular change drops from 38.31 to 7.06 degrees and peak projected snout movement from 49.32 to 10.08 px. All eight simulation hashes remain 699ed73c. These are scripted host measurements, not physical frame rates.

## Previous flat hex movement candidate

On ordinary same-face hex travel with native terrain mode 2 and camera mode 6 or 7, the ground had sub-tick translation while the snout tangent and camera yaw still stepped. Cache the two committed, head-relative mesh samples and rotate each cross-section as a unit. Interpolate the native camera sine/cosine pairs using the HUD phase, clamping at the committed endpoint if a HUD sample is late. Shortest periodic offsets use the actual hex row pitch. Soft hits keep presentation active. Hard-wall freezes, alternate presentation owners, and cutscenes retain their existing gates.

Each cached section is computed once per continuous world tick. Skip ordinary flat floor tiles only when a conservative box is completely outside one clip plane. Walls, items, wireframes and curved surfaces keep their existing drawing paths.

## Host replay

The supplied recording shows level 08 in camera selection 2. TurnReplay drives the real game and mesh projection with scripted opposite inputs at steps 16 and 43, 48 ms world callbacks and a 1080 × 2410 viewport. The baseline is c192226 with both follow-up patches applied. These are reproducible simulated display samples. They do not measure handset FPS or GPU time.

| Level 08, selection 2, regular HUD | Baseline | Patched |
| --- | ---: | ---: |
| 120 Hz, unchanged yaw samples in the two turn windows | 71/86 | 0/86 |
| 120 Hz, largest yaw step | 12.67° | 2.27° |
| 120 Hz, peak horizontal snout displacement | 32.04 px | 4.02 px |
| 60 Hz, peak horizontal snout displacement | 32.04 px | 8.04 px |
| 120 Hz, reverse route including soft impact | 143.57 px | 44.14 px |

The soft impact still produces a fast rebound. For level 08 the replay tests both directions, selections 2 and 3, 60 and 120 Hz, and regular or deliberately delayed HUD samples. Levels 13, 20 and 21 have two additional runs each. Across all 22 runs the baseline and patched hashes of head cell, heading, units, score, tick, speed and progress match. The two level 21 peaks fall from 36.50/36.36 px to 2.97/2.83 px. Levels 13 and 20 retain the earlier results, including existing jumps. For a separate conservative culling test, 223,645 of 434,644 synthetic tile positions were rejected. All six vertices of each rejected tile shared an outside clip plane. This ratio is specific to the test grid.

## Earlier standalone curved roll experiment

Candidate only, not shipped. Base exact Preview10. Endpoint-preserving render-only roll interpolation during steady same-face mode7 on ordinary game path; SIP/SIS fixed-step coordinates and phase stay unchanged. L20 straight stationary-tile peak 47.85→9.56 at 120 Hz and 63.54→18.07 at 60 Hz software EGL. Signed seams and actual turn unchanged. A deliberately delayed HUD 60 Hz pre-turn sample still worsens peak 40.90→44.19, even with improved p90. Do not claim a complete or physical FPS fix. Patch SHA256 400f0e8b130bfe4c0e80041132969d7221ad0565014443603354c5128429e2fc; candidate DEX 1be279d1c4ab9fd86048d4aad8a5f44a4a19b0c6834f229ac79ad0348911ecb1.
