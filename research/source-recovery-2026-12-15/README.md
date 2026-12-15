# Cutscene source recovery — archive only

This text archive is not the original source for the accepted preview `13c7806` or `d0359e2`, and the branch is not a release or integration candidate. Existing application files from the `c242f29` parent are unchanged. Do not build the archive branch as an upgrade.

- `after-e2278a3-to-71218d9.patch` preserves the verified Java/test changes between `e2278a3c3175df40f2a2f5ed4fdb76ad2975a2d1` and `71218d9dd2eba9539bf9aa4194f4398104e458f2`. SHA-256: `cef56f592922d387bc7592de93ea7adab046b38ebd65969fa201c1359d818a0a`.
- Contains scoped L26 campaign playback, L07 settlement, L15–17 opening work, partial L1/L3/L20 opening/respawn reconstruction and shared terrain fade. These were host-verified in isolated checkouts; not a device or accepted-version equivalence claim. No APK, signing keys, user recordings, external binaries, or new original game assets were added.
- Apply to its documented preimage only for reproduction. Port selected hunks to the restored newer baseline under review; never replace the accepted HUD, effects, camera, controls, or renderer with that preimage.
- Continue using accepted APK `13c7806`, SHA-256 `b9b6a0f6bb09344ae758d919dfb0cc2fc3da6b1e3b4849e6678f2586fba49c0d`, as the regression oracle. Restore a source-backed baseline and verify the visible Android entry before any further release.
