# L07 periodic hex body Z wrap (isolated candidate)

This is a two-file patch only. It is not applied to a release or to main/develop and does not modify fog or L26. Apply against the Preview2 workspace with the Java tree under sources/ (if your archive uses src/, copy or rename it in an isolated staging tree).

Independent native-vs-Preview2 L07 replay holds heading, ring control, reserved cell and Q14 progression constant. At t217–221 the original executable reports Z [-237,-1037,-1784,-2476,-3279] Q12; Preview2 reports [-1408,-6171,-10615,-14734,-19513]. Preview2 wraps using N×4096 in Z, while the terrain's actual period is N×3547 for hex. The native movement patch restores all five states. Renderer-only control at t222 after head reconverged: station #5 offset 5.371338 vs 1.082275 tiles, independent of owner-pose error. Patch matches the native tile projection and preserves the 550+249 replay outcome (775 and one intro18 load).

Bounded L20 independent control: 828 host frames, 6 flips, 62,426 same-tile samples, zero relative horizontal difference between accepted and shipped builds in this fixture. No L20, camera or distant fog fix is claimed. GL host geometry and Android Java compilation, not phone rendering/cadence.
