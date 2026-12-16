# Preview22: remove the single-tap wait
Baseline Preview21 `91d5827888f41af7bff2c006ebf13c13fa259d10` (same package and signer). On phone the former 161 ms single-tap decision delayed steering. The new single tap enqueues an ordinary turn directly on UP, with no timer. A short swipe still turns at threshold (or final UP-only coordinate); its release cannot also turn as a tap. Engine grid timing is unchanged.

Normalized safe viewport tap zones, from left: outer 14% double-tap sharp left; inner 26% immediate left; middle 20% double-tap item; inner 26% immediate right; outer 14% double-tap sharp right. Swipe input remains available in all five zones. First outer/center tap alone does not steer, candidate state clears on unrelated tap, swipe or cancel. No changes to cinematic, game logic, or HUD layout.

Release version 0.13-recovery-preview22, version code 44. SDK/Build Tools 35; `SN_SRC=/path/to/checkout SN_ROOT=/path/to/toolchain-and-key SN_OUT=/path/to/output bash build-preview22-local.sh`.
APK SHA-256 `d91f155ba67ffa6c153b4baa7c0a8ce88e263eb15961432d916b5f1e95d55ee3`; DEX SHA-256 `d13b613bd7b862f077e31074a4dfc83fe79576a4fdc96be55875a1ef010cd132`.

Signed DEX desktop gates: six entry paths (square, hex, curved hex × Continue/Select), same-zone single vs swipe, alternating and repeated ordinary taps, outer left/right doubles, center item, accelerate/brake and cancel. Cinematic taps retain expected gameplay/score/save. Desktop verification does not measure actual phone touch latency.
