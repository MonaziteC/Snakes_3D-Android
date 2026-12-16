# Preview27 — hex hard-turn sequence and icon-only pad

S60v3 SIS references: intro17 and intro18 (briefings before levels 7 and 8) describe additional hex steps and the Hard Turn modifier. ARM offsets 0x40f90–0x412a4 select one heading per input and confirm a 60° ordinary turn versus a 120° hard turn on either face. There is no native 240° key or official Z action: Preview27 composes two same-direction 120° hard turns on separate cells. This replaces Preview26's mistaken side-step, leaving ordinary turns, the physical face sign, terrain priority and the input bindings intact.

The icon-only virtual pad uses 122 × 68 design units for each primary turn at width 360; the existing camera and pause icon treatments are retained. The center key is item, the paired two-corner arrows on the middle row submit Z only on hex maps. Input FIFO admission requires both free slots. No new strings or options.

Android SDK 35, existing build.sh and same Preview signer. APK SHA-256: fccd7fbeae82ca6cdfbaa0c76d4a4a21471cefd1fd273ba1dd8d2f4538f6bd39. Signed-DEX host checks: normal Select and Continue on L01/L09/L20, actual two same-direction hard turns across distinct cells on L09, pad hit regions/actions at two sizes. No physical phone test.
