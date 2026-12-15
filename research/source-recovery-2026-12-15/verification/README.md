# Preserved host verification

These are reproducible engineering checks and synthetic/test replay vectors, not an Android-device sign-off. They run against explicit source preimages; do not interpret a nonmatching/new source as passing or run this archive as the release.

- `compare-c242-methods.py ACCEPTED.apk REFERENCE.dex`: normalized resolved-symbol DEX comparison. Build the exact c242f29 source with API35 + AOSP 35.0.0/JDK21 Java8, then pass its D8 classes.dex. Use the original accepted 13c7806 APK with SHA in the parent handoff. Python dependencies: Androguard, Loguru. Comparison concerns code instruction/access flags, not exact Java text or complete exception metadata.
- `recover-typed-helpers.py JADX_SOURCES`: prints selective Java repairs against default JADX 1.5.2 accepted readback; `--apply` modifies only the supplied copy. The remaining decompiler stubs and compile errors require separate work. Not the complete accepted sources.
- `python3 root-l07-merged-gate.py TREE astra3-l07-native-active.json astra3-l07-native-state6a.json astra3-l07-native-state6b.json astra3-l07-native-extra.json` executed against private research source `566b3669ebc0363deb69633de2fad1b2e5396c9d`. Requires real untouched game assets already in the checkout. Expected 550/550 active and 249/249 completion rows; final775 once, intro18 once.
- `python3 root-l07l26-check.py TREE` uses adjacent L26 tape, ledger, and Java runner. Pins 566b366-era Game/owner and tested L26 scope. Expected 1562 active / seven flips / 249 settlement, final164305 once, L27 once, L1/3/20 host gate and menu dispatch.
- `python3 root-merged-terrain-check.py TREE` builds in memory from the recorded research Git preimage `9026f0c55d8ac2eea37d3be630a1fe7d58fc58f1` inside TREE, overlays the audited terrain change, pairs exact same-camera fill/wire output, checks non-PLAY equality and actual intro/P2 outline gates. Requires the research Git object and baseline fixture launcher.

Host excerpts/stubs and neutral/same-input tapes do not verify audio playback, actual Android Activity navigation or device rasterization. No emitted or original APK, Symbian executable, raw asset, signing key, private player log, or browser data is in these files.

## Exact stored bytes

- `compare-c242-methods.py`: `cfc0e3297044fc00d4b4f46ac48bf3e115e5087c92ebeae2091102f961a24fea`
- `recover-typed-helpers.py`: `7826bc01d062e559aaee4baf10a818e9b3755af80cae7828d6037c103e51466e`
- `root-l07-merged-gate.py`: `fc324ad3d382e57ef232d2facb785297c779cc67e843a079d195b20a5cbd3b8a`
- `root-l07l26-check.py`: `b4f92efd7a8469034198e28ca0183cc847503a7d030fda2f63ef51b5d9d735fb`
- `root-merged-terrain-check.py`: `8bb0b5445ddde56bfddd00f438750d1d8664717c174c95af8de8efcf2148f2f2`
- `astra3-l07-native-active.json`: `879defaa12a5706a503a1bc169f4821f1e5e8b4fe71532fe562df40ed5c060be`
- `astra3-l07-native-state6a.json`: `c85ca37a76caf93fa8ee5eb663317a49c1f63d7161381e19d14b4e80ad4defea`
- `astra3-l07-native-state6b.json`: `12e35ee44500732eb02b83732aef306737077d0f6fe83a4e84d8f42916c182d6`
- `astra3-l07-native-extra.json`: `8c55b328f3542b4dae60e809f811c0e028b5db17f45acdd455cac75ac4f444b3`
- `astra2-L26-final-compact-ledger.txt`: `cc74d11f04ac5ea25d9ff6a99280f1abcf51f18bd654c161abf1626499b4b611`
- `astra2-L26-native-natural-tape-base64.1.txt`: `5616d07357a98526458532fc833fa0d311d26d580a80987a586d05e765eb3f61`
- `astra2-L26-native-natural-tape-base64.2.txt`: `25732dd207fa063012f528d330ee84051be11e7557f56b2cb1e807ac051f6a3a`
- `astra2-L26-campaign-entry-full-replay.java`: `408fa737b764297e7540b4fb52941976613b41d60a09c1c5517986811ca95ea3`
