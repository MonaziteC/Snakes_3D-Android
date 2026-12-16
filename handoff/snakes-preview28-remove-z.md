# Preview28 — remove Z shortcut

The yellow Z in the S60v3 tutorial before level 8 (intro18) is a route: two opposite 120° bends with a diagonal segment between them, not a separate input. Remove the Preview26/27 touch chord, diagonal Z gesture, virtual Z keys and queued Z action. Keep the enlarged icon-only virtual pad and dedicated single sharp turns. Keep the pre-Z tap/swipe behavior, including the existing swipe-mode side double tap. Collision rules are unchanged.

Build: existing build.sh, Android SDK 35, same Preview signer. APK SHA-256: 70bf9ddc525b9e63b895c231a7c111d874cd84bc4b8e0e335e3299268f3c1a1e. Signed-DEX host checks cover Continue/Select on L01/L09/L20, rejection of old Z gestures, and 11 icon pad actions at both viewport sizes. Physical touch feel was not tested.
