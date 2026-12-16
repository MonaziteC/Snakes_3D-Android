# Preview30 — Snake Seeker body bite

SIS code-relative 45ca8 checks head contact first; the seeker vtable slot +0x20 distinguishes Snake Seeker (6edb8 returns true) from Pick-up Seeker (6edfc returns false), before 45bac scans body stations. The matcher visits newest to oldest, excludes the departing last station, checks signed face/position and wrapped chart distance, and compares the shifted squared distance with 250.88. 44c38 cuts to the contact age with minimum four units or begins death at minimum; sound slot 9 matches the soft-wall impact. Shield removes the seeker and adds 200 instead.

Android keeps pre-existing head collision, AI and food stealing. The native mover checks the quarter ring within its ordinary movement loop, and the legacy mover samples its stored committed legs at quarter spacing. The detached tail debris/pickup spawning is not ported in this change, and continuous enemy movement and the coarse head-collision port are out of scope.

Signed-DEX controlled contacts: L20 normal Continue/Select including live native movement callbacks, L23 forced legacy fallback in both entry routes. Covers threshold, ordered cut, minimum-length death, protection, Food Seeker, far side, last sample and head exclusion. 10 standard cinematic skip/settlement checks. No physical-device test.

APK SHA-256: d472f48330d46705abaaafa70c7dca4d170d396c4e1e92d6b09492c02564f361; same Preview signer. Build with the existing build.sh and Android SDK 35.
