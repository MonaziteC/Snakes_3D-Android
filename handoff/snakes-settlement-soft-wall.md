# Ordinary settlement: non-damaging soft-wall collision

Baseline: f2f2becbb264eafb0c349009ac9fa6241c4ef32b.

S60v3 ARM: the victory path at 0x26bf8 invokes 0x46520 and clears the snake's +0x1520 length-loss gate. At 0x42da4–0x42f8c a soft-wall hit still calls CLevel 0x3a7c0, which clears only the impacted face's wall bit and queues the wall model and sound. A controlled replay covered both faces with and without protection: length preserved, model 15 and sound ID 9 queued once, same-face tile remains walkable, opposite face unchanged. Before the wireframe stage, the unprotected impact sets native speed to Q=2048; remaining protection prevents the slowdown. Starting with phase 2 the original still shatters the wall, but suppresses the sound and slowdown.

Both Android movement paths share a new soft-wall handler during ordinary settlement, independent of pickup collection. It clears the wall, queues existing fracture graphics and break sound, and retains the unshielded reaction without damage. Opening, active play, hard walls, and bonus expiry are intentionally unchanged.

Desktop Android DEX route regression: 42 playable maps, both Continue and Select (84 natural wins), all retained victory, scoring/payouts, phase counts, exits and save isolation. SIS input tapes separately checked L02, L06, L07, and L26 settlement. Focused soft-wall contacts include L01 (both entries) and L26 (both entries); L26 Continue still exits to L27. No physical Android device validation.
