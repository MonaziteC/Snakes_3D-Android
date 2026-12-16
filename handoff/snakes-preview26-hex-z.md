# Preview26 — hexagonal Z turn
- Base: Preview25, 51145f12bf57dd1a86dd64897bd6cbba43fd21a0.
- A Z is a lane change: two consecutive relative turns (+1,-1 or -1,+1). In unobstructed same-face play the second turn restores the original heading. The terrain rules still take priority. This is a new control, not a claim of an original SIS binding.
- Tap: hold a stationary center contact, then touch one side. A normal solo side press does not wait; center double tap remains the item action. Swipe: diagonally down in the band between ordinary turn and brake; initial screen half chooses the side. Square maps and the virtual pad keep their old actions.
- Build: existing build.sh, Android SDK 35, Preview signer. Signed APK SHA-256: 870d245e1751b02497e1e3e00f9a91089872f637bc948b0c8d4a4ed858888cf0.
- Signed-DEX host verification: Continue and Select on L01/L09/L20; checks gesture recognition, two-leg admission, capacity rejection, cancellation, item, normal turn and brake. Actual L09 runtime steps consume the two turns in separate cells on both routes. Phone touch ergonomics were not tested.
