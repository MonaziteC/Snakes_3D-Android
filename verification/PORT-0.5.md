# 0.5 visual calibration / animation update

Implementation authority: the original S60v3 SIS. The user-supplied 14m15s N-Gage video is a visual reference only, not a game-rule or HUD-layout authority. The original resource files remain byte-identical. Representative video observations: 04:10–04:12 square-cell black gutters and magenta walls; 07:40 luminous route cells; 08:15–09:27 hex grid and segmented snake; 10:00 path lighting. The reference does not establish original numeric renderer constants for the S60v3 build.

Changes from 0.4:
- Scene: vivid single inset square or hex surface, black gaps/background, same decoded DAT cell colors and recovered RGB444 trail ramp; raised walls match the board's polygon type. Low raised route cells and static original trigger_pickup mesh on endpoints. The inset radius .405, raised channel .045 and wall heights are visual approximations, not recovered constants. The exact S60 floor/path cross-section is unresolved.
- CPickup: original 14 vertices / 24 faces preserved; normals computed from actual transformed triangle vertices rather than face index. Color/size/bob/spin and lighting coefficients are calibrated approximations. Snake original generated mesh and edge pairs retained; angle interpolation made frame-rate independent.
- BIX: interpolate between stored animation frames, looping only for continuous assets; explosion clips clamp to terminal frame, fade near end; correct seeker_explode, wall_explosion, pickup_explosion, snake_explosion selection. Connect original sheild_explosion, tunnel_explosion, teleport_explosion assets to their gameplay events. All event timing and presentation scales remain port estimates (0.55 s FX duration retained); original particle and transparency renderer is not reconstructed.
- Camera: interpolate distance/back/lookahead and blend orthographic/perspective projection with consistent focus-plane scale; smoothly release peek, smooth half-turn face flip, continuous up vector. Fog now uses eye-space depth, not homogeneous projection W. Camera coefficients are approximations; original camera routine is not recovered.
- HUD: all existing gameplay controls and indicators remain at bottom; progress sprite clipped instead of squeezed, notices fade/translate, damage tint decays in elapsed seconds. Wait/preview render at vsync; separate visual clock prevents waiting from consuming logical gameplay time. S60 pixel-exact HUD and original text effect are not recovered.
- No fabricated terrain-deformation trigger: retain recovered Mode 7 steady projection. Mode 7 intermediate transforms, activation conditions, original material/light parameters and exact snake/camera movement need further SIS investigation. No N-Gage gameplay/UI substitutions.

## Verification
- `bash test.sh`: Java simulation and VisualMotion unit tests pass. 60 boards, 1097/1097 reachable objectives, 42/42 main and bonus simulated completions. The test does not run Scene or Main on Android, nor compare pixels with original hardware.
- `sha256sum -c verification/original.sha256`: original assets pass.
- `python3 tools/curve_path_audit.py`: original E32 hash and selected opcode constants pass.
- Android SDK unavailable in current environment; no Android build, GLES runtime check, emulator or physical-device screenshots. No APK or GitHub submission. Build files and workflow now target 0.5.
