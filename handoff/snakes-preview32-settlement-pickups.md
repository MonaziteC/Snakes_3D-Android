# Preview 32: Individual energy pickup retirement during settlement

Baseline: Preview 31 (`2af35b5c8f9247ba6ea8089362cf32005de07de6`).

## Original S60v3 evidence

Addresses are ARM code-relative. The controlled original L10 replay enters
`432a4 -> 3a060 -> 37cb8` on a head contact during ordinary state 6 at
world callback 168. This is not caused by camera movement or a global
scale change. Untouched, untimed pickups stay at Q12 4096. Ordinary phase
2 enters `29c4c` and sets Body+0x1508, which prevents new pickups via
`43280–43288`.

There are two independent visual lifecycles:

* An uncollected timed slot shrinks its intact visual during the final
  eight updates (`382dc–38320`); timer expiry does not start pickup debris.
* Actual contact sets the retirement flag. The retired model does not
  use the intact-model scale at `46dd4`. For the BIX branch (including
  L10 type `0x11000`), `47170–471ac` draws a pickup explosion and removes it
  on animation completion. The procedural branch (`0x12000`/`0x14000`)
  scales the detached triangles via `47310–47324`; the scale reduces by
  512 per world update after a hold, via `47750–47788`.

In the port, do not apply an all-model scale, affect an untouched
pickup, or change campaign scoring solely to reproduce the effect.

## Android scope and validation

An ordinary green authored pickup touched in phases 0–1 now submits the
original 10-frame pickup explosion and hides only that object's normal
visual. Rendering cannot collect it or advance the world clock, and the
replacement generation is not hidden. Existing score, rule transitions,
other pickup types, bonus and save logic are not modified by the visual.

An uncollected authored timed green pickup now visually counts down during
ordinary settlement, shrinking to zero in the final eight world updates.
This currently covers the matching authored pickups on L28 (10) and L33 (4).
Timed letters, extra lives, procedural chip variants and native-authored
replacement scripts are not expanded in this patch. The expiry check is
ordered before head contact, matching the original world callback.

Native timer witness: original L01 state6 controlled TTL, injected on one
intact green object without contact; 8→0 yielded 4096, 3584, 3072, 2560,
2048, 1536, 1024, 512, 0. This is not a natural L01 timer or a proof that
every level has that animation. Android tests enter Select and Continue
through Main, using controlled finish thresholds and object state, not
a physical phone. See the pinned tests in `verification/preview32`.
