# 0.10 — All secondary camera dispatches, original screen projection, sequential intro

Source: the same S60v3 SIS E32 payload as 0.9, SHA256 b9c9898ca0e4bbb8f5f9b513d5a59e8f304acb1f97d42848c4d5a5ea0a34fb02. No video fitting. Android renderer remains 0.5; this is a research checkpoint, not a playable visual upgrade.

## New recovery
- `OriginalCameraSpecial`: full secondary dispatch table 0..8 at 256e0..261b4. 0 = no additional update, 1/6 selected body position, 2 selected body and angle follow, 4 alternate yaw delta (current yaw minus 327 before shortest angle calculation), 3 selected body versus level target, 5 selected body versus tail, 7/8 first level object with/without angle update. Dispatch 5 decrements roll by 2 and adds 2048 to distance when below 32768 (not clamped). In 3/5 sign choice for angle uses raw selected body Y, not difference Y. 39c84 scans 512 records in two passes, first prioritizing type 77824, then all eligible, with count retained. 449a8 reads tail ring (head index - length + 1)&63, record stride 88, with the original terrain transform. 4a0d0 uses literal object type -> yaw values, including original float truncation. For unknown object type, zero is correct because caller initializes the vector. Fixed-point sqrt uses two reciprocal/Newton updates (3fc8); 3d0c uses reciprocal and original inverse cosine lookup. Tested on valid fixture ranges, not all pathological integer inputs.
- `OriginalCameraTarget.completeView` overload includes all dispatches; runtime caller must supply the selected body, original terrain fields, and additional special inputs. `OriginalProjection` 6e79c: nonperspective model transform, two perspective branches (combined versus sequential Q12 products), reciprocal X/Y division, projection matrix 88 (54a4), six clipping bits and near-plane opposite-side bits. Nonperspective overwrites W with gfx+258 after classification. It does NOT implement polygon clipping/rasterization or claim original screen layout.
- `OriginalIntroCamera`: normal intro reset -> first view before initial rotation write; then 267dc updates world BEFORE the camera calls at 298fc and 294d4. Original rotation update precedes camera call. At last phase-two tick, rotation wraps to 1, camera generates its matrix, then field is reset to 0 (29538). The controller preserves that final computed matrix. Framebuffer mode writes at 100 and 133 tracked separately. It accepts externally supplied post-world-update state; original world producer is still missing. `fd` is an explicit input, not inferred. Skip-loop, full init/exit side effects and timing remain unresolved. `framebufferMode` initial 1 is the harness default, not proven by this replay.
- Fixed reverse-subtract flags (RSBS carry/overflow) in bounded ARM interpreter. Reran camera front, target, terrain, full normal chain and constructor/trig reference generators after this fix. No changes required to previous Java outputs in covered cases.

## Verification
360 special dispatch full calls across three actual terrain modes; 17640 field/matrix words. 96 level target scans (including two-pass/fallback). 480 screen projection calls across all three paths, 2400 vertex/clip words. 402 sequential camera calls across three normal intro sequences, 13266 field/matrix words. The last test executes actual rotation instructions and actual camera/matrix functions, but feeds synthetic world updates, uses fd=1 and extracts the normal rotation path, not the entire original game loop. All data use synthetic struct fixtures. Existing external ABI math imports are modeled. Prior camera/terrain/trig fixtures regenerated, Java regression passed (42 level completions; 60 maps; 1097 reachable targets). See logs and CSV. No Android SDK/build or real game rendering test. No GitHub push.

## Reproduce
```
python3 tools/camera_audit.py
python3 tools/camera_target_audit.py
python3 tools/terrain_matrix_audit.py
python3 tools/camera_chain_audit.py
python3 tools/camera_lifecycle_audit.py
python3 tools/camera_special_audit.py
python3 tools/level_camera_target_audit.py
python3 tools/projection_audit.py
python3 tools/intro_camera_chain_audit.py
bash test.sh
sha256sum -c verification/original.sha256
```

## Remaining integration gate
Actual 267dc world update chain: 2669c, 37fc4, 4184c (four body updates), 46460, 3880c, 426f8 and collision/interaction functions; recover body initialization and progression, event dispatch and flag lifecycle, deform trigger and timing. Original vertex pipeline is now available but polygon clipping, draw commands, wireframe selection/rasterization and framebuffer scheduling must be wired to game state. Current Scene.java still uses approximate 0.5 camera and terrain. Do not silently combine original math and incompatible float state or claim exact visible trajectories. No version bump of Android runtime until it actually changes.
