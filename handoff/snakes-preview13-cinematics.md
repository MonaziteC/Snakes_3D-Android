# Preview13 cinematic audit

Parent: a04ba93d546af314e17686a4df02cae016936039. Runtime baseline: Preview12 (afb21dcd1527961c70e03b14ae477f235fe54889), derived from Work 6372ed4. No demo entry. This is a preview, not a stable release.

The two normal-menu entry modes and all 42 playable maps are tracked separately, including each of the six bonus maps. The Preview12 overlay was visually reviewed on desktop EGL; this is not a phone rendering result. Fixture-forced ordinary wins first established basic visual coverage, then the combined Preview13 APK's DEX completed all 84 cases with generated game inputs, starting each stage from the normal menu (Continue uses a stage save fixture); no injected win. Matrix: [opening](../verification/preview13-cinematics/opening-coverage.md), [settlement](../verification/preview13-cinematics/normal-menu-settlement.tsv), [SIS tape subset](../verification/preview13-cinematics/sis-tape-settlement.tsv).

- L26 Select now drives the authored opening snake, without enabling campaign-only scoring or writing campaign saves. Isolated SIS input replay reaches the same first victory in both modes; combined menu matrix independently wins both modes.
- Bonus 01–06 use the SIS-specific two-line opening and signed, ramped clock. Opening uses the Android safe area for the final dial position.
- L02 uses its native timed settlement, including the late +60 pickup. Preserve existing active fuel and victory progression, and keep time bonus on the results card consistent with what was awarded. An Android acceleration regression case is covered; native accelerated parity was not established.
- L37 is selectable as a practice preview with its actual epilogue terrain. It does not write campaign data or grant completion. The SIS post-epilogue high-score animation is not implemented; the Android end screen is not its equivalent.
- The audit confirms animation presence and normal exit paths, not frame-perfect SIS parity for all cinematics or phone frame rate.

Cloud-local SDK/Build Tools 35, Java 8 source compatibility, min API 26. Build recipe: `SN_SRC=$PWD SN_ROOT=<local-sdk-and-signing-root> SN_OUT=<out> bash build-preview13-local.sh`. Use private signing credentials according to the local build setup, never commit them. Stamped manifest: AndroidManifest-preview13.xml (version 0.13-recovery-preview13 / 35).
- APK SHA-256: 1a1a4fb3abd9f660a5be8c5519125299a3fbf61946db1a1975c235aaf6cfd508
- DEX SHA-256: e128ad97a32c5a6c0401c2699096be5768707ab69ef8abc66a565575587c04a0
