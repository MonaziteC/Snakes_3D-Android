# Terminal fix/test handoff audit (source semantics, not device approval)

Baseline = archived P9 staged sources matching the first P10 assembly lane, plus all 6372ed4 Work patch additions/removals. At this stage this is representative function and call-site review, not claims of identical device results.

## 18 retained or newer implementation carries the specific feature
- fe13656 native terrain chart: Scene nativeTerrainPass + signed TerrainChart.relativeX/Z; Work adds same-chart culling/render phase changes.
- 81fee9c native face basis: RuntimeCamera face/precedingFace and mapped pose/charts; Work campaign SectionFrames owns new display path; don't reapply old class.
- 94ad263 rigid mode-7 column per ring: Scene.rigidSnakeColumns, beginCell/endCell, cached snakePartWorld/Basis; Work alters frame interpolation atop it.
- 707babf dark gutters/inset floor: OriginalFloorSurface REGULAR_PANEL_Q12=2662 and existing render calls; Work floor/culling changes build atop it.
- 196f152 safe-area panel scrim: Main.Hud.drawMenuHeaderShade + MenuBackdrop; briefing gets specific background layering.
- 748eaef repeated same-side taps and a6eba76 completed stream CANCEL: Game repeatOwner/repeatFinished and queueTouchFinished still implement both in the source lineage. Do not conflate with short-turn/jitter.
- a22d655 ordinary pickup birth/tint: OriginalEnergyPose green 65280 and 8-step scale, Scene energy mesh.
- 55d4352 giant-energy shape: PickupMesh isGiant, nativeGiantEnergy Scene. Preserve verified resource/render pipeline.
- 4586742 white plate per-object angle: OriginalWhiteOccupancy stores per-item angle and increments +128 on tick; Scene consumes WhiteDraw.angleQ12.
- 31246db opening dial sweep: Main calls OriginalOpeningOverlay.displayClockFrame. Not an admission switch for practice vs campaign.
- 2792040 death handshake: Game.death OriginalDeathFlow and guarded begin + respawn/death branches; don't resurrect old Game.
- 9c1df7c native HUD vectors: vectors and source + current Scene/Hud paths not older scripted UI.
- 3d63dd4 vector multiplier: Work horizon-hud explicitly clamps value to >=1 and retains scoreMultiplier; later HUD logic overrides old output.
- 4ff2c6b SIS opening colors: OriginalOpeningMaterial and Scene call sites survive; Work render mode integrates phases and outline policy. Don't apply old Scene.
- 10e52ae SELECT opposite face: SelectionMapFace.choose in Scene; 8129c00 SELECT row orientation: top view aim 194, hypot(36,67); 2927c0c SELECT complete board: Scene selectionGeometry/fit on a separate path. Work briefing source specifically says SELECT stays on its existing path; new size rule is briefing only.

## 3 fixture-only tip changes
- 5e2086f CombinedWallPresentationTest; preserve as candidate regression test for hard-wall impact.
- ee2d774 DeathInstrumentation capture tick metadata and README.
- 67a851a ScreenTurnTest optional screen-facing turn fixture. Don't reintroduce exported probe/preview entry in APK.

## 5 preserve independently; not demonstrated absorbed
- 552d5c6 main Game already auto-starts after an admitted opening. Old probe extras holdAtOpeningForProbe are intentionally removable. Does not prove campaign L16 opening admission; archived base Main.configureCampaignOpening admits audited square opening via this.practice branch; 6372ed4 delta does not change that admission. This is a focused new regression ticket; do not merge old probe code to address it.
- d150324 pause End Game vs title Quit: base SisMenu has independently routed QUIT and RESTART; need exact pause confirmation semantic test before declaring complete. Preserve old UI flow only as evidence, not apply it wholesale.
- b7a257f final retained convex-hex visible rim as tail-cap anchor: Work SectionFrames explicitly interpolates rings/outlines/taper. Unique old guard applies only mode7 hex, same face, occupied cells, no growth/impact. Need real rendered tail/last-visible-rim identity witness; method name absence in reconstructed source not proof of lost behavior.
- 4b40ec6 and 512729a both make Scene.submitFrame occur outside synchronized(host), and precompute deduplicated terrain points. Current base GL callback holds monitor, and Work adds conservative culling/horizon rather than moving submit outside lock. Keep renderer cost research pair, potentially compare no-buttons variant; NO performance claim or whole-file cherry-pick.

Exact pause audit: d150324's cancellation/confirmation before leaving Pause (resource 69) and high-score reset confirmation (resource 101) are not carried by the direct-return current SisPages path. Title Quit confirmation is a separate feature. Preserve legacy evidence for selective integration, not an entire Main.java merge.
