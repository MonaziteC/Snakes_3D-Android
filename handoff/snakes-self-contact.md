# Ordinary play: self-contact in the native-style mover

S60v3 0x267dc calls 0x454e8 for body contact each movement microstep. The self case compares the reserved signed tile address to retained ring stations and requires midpoint-to-station distance strictly inside the original Q12 radius. It does not test the retiring tail station. Victory disables contact. Shielded contact cuts away the intersecting tail without taking a life.

Preview18's legacy mover had a cell check, but its native-style mover never checked self-contact. Preview19 restores the distance-based check in that mover during active ordinary play, not opening, victory, legacy movement, or bonus-specific expiry/death logic. The bonus path has a separate death lifecycle and was not changed by this fix. No rendering/controls change here.

Evidence: ARM contact fixture includes curved underside, wrapped flat chart, opposite side, strict radius, retiring tail, shield and victory cases. Desktop signed DEX, with deterministic retained-length fixture and real directional inputs, reproduces unshielded loss of life and shielded shortening without life loss in both normal-menu entry modes of L01, L09 and L20. No physical phone test.
