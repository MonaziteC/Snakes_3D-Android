# HD 0.12.3 handoff — prior fixes, not the recovered Java baseline

The actual Work delivery is Snakes-HD-0.12.3.apk (SHA-256 0241a4b4857fcb2cf1ce1e166b7eb9f882b1f082fc73485abbab9d75d0e862df). Its native game base is 48d16ec (APK SHA-256 1317d6b2b1405b5d98c602a418f98e6d1ab2bd8e3d5884c7002852c9518e2fd1). The complete original Java tree for 48d16ec was not available to this chat. Dots and the original agents should recover that source/commit first. This branch deliberately retains the OLD main history for reference only. Do not merge its runtime wholesale over the HD baseline.

## Prior fixes to review against the recovered source

| Commit | Purpose | Files |
| --- | --- | --- |
| 6127d171c8f8387934f4f579cfe3f0c76e75a2ca | SVG art assets | design/snakes-vector |
| 56f20127e895c97339a8231c852679e4f6a62124 | Minimum-length head history; camera and terrain step | Game, RuntimeCamera, Scene, RuntimeCameraTest |
| e739ec067419fa2d57772516c8455880333ce8fa | Stable arc-length body sampling | SnakeTrail, Game, Scene, SnakeTrailTest |
| 31dd04458fad637c0641d29637686dc64395f8e6 | Camera rebase/interpolation at render cadence | RuntimeCamera, Scene, RuntimeCameraTest |
| 0fe71714b37f156004c9e67bdfaa5b9b5621de34 | Direct SVG HUD, preview separation, route styling, distance attenuation, wire edges, draft outro | Main, Scene, PresentationMath, OriginalOutro, PresentationDraftTest |
| f7cec5b06751f58d28d2004c7e7943d8d1a0a532 | Single EGL surface probes and GL readback | Main, Scene, tools/emulator_visual*, workflow |

The final OLD main CI passed (run 49353824482). This does not validate any of these changes on HD 0.12.3. Retain newer native ring stations, ribs, segment presentation, camera, HUD vectors, eight-level channel palette, menu and SisEffects instead of replacing with older implementations. No evidence that all video artifacts are resolved on the HD engine.

## SIS cutscene research

Research-only source in this directory, not part of the runtime build. The independent input and steering transcriptions are unchanged. OriginalOutro and PresentationDraftTest are already in the referenced old main. See REVERSE_ENGINEERING.md for the original instruction offsets and unresolved integration. Reproduce the narrow ARM direction reference and standalone tests with bash test.sh.

## Files delivered separately in ChatGPT file library

- Snakes-0.12-48d16ec-preview.apk: native agent base.
- Snakes-HD-0.12.2-Menu.zip and Snakes-HD-0.12.3-Effects.zip: Work incremental Java/DEX sources.
- Snakes-HD-0.12.3-Recovered.zip and Snakes-HD-0.12.3-Recovered.git.bundle: local Java + Smali reconstruction; commits 901c9f9 and 78aece3, NOT pushed to GitHub. No Android reassembly or emulator verification.
  - src/io/monazite/snakes/SisVectorHud*.java, SisVectorLogo.java, SisVectorMenuFrames.java, SisVectorPaint.java: native Canvas Path/Picture candidate (177 HUD frames + 3 logos).
  - SisPresentation.java, SisPresentationMath.java, SisPages.java: distance attenuation and rules viewport candidate.
  - smali-merged/io/monazite/snakes/Main$Hud.smali and Scene.smali: four host methods modified; original engine kept in smali-original.
  - tools/merge_scene.py, generate_vectors.py, verification/: generation and audits.
- Snakes3D_31dd044_review_draft.zip, Snakes3D_cutscene_input_research.zip, Snakes3D_cutscene_steering_research.zip: earlier standalone source and evidence.

## Integration acceptance

Recover actual 48d16ec original Java baseline and apply Work overlays. Review the prior commits semantically, not via blanket cherry-pick. Port only missing improvements. Keep all existing HD behavior, app ID, save data and signature. Reproduce the exact native cutscene flags, movement, collision and camera timing on the recovered shared engine before enabling. Verify all maps, opening/ending motion (including line mode), wall/min-length movement, curved terrain, UI and rule preview. Build and emulator gate before claiming a new APK. The work here is not a replacement for the native source recovery.
