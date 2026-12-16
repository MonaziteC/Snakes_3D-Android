# Campaign select and practice browser

Stock S60v3 stores a separate highest reached campaign stage. A fresh
profile starts at intro1 rather than entering a stage list. Left/right in
the ordinary selector wraps within the reached range and skips tutorial
and secret bonus records. Reaching an ordinary stage unlocks it; clearing
it is not required. The reached ending can be selected without a separate
Master requirement. The ordinary selection screen shows its title and level
number/name over the menu background, not the stage map.

Android keeps story saves and practice separate. The optional long press
on the Select Level heading reveals the extended practice browser and its
map previews; this does not write, unlock, reset, or replace the story save.
Backing out of selection returns it to the original-style restricted view
on the next visit. The introductory scripts are not playable entries.

Compatibility: the last existing campaign checkpoint can seed the reached
watermark for older installs. The old completion marker provides a legacy
fallback for an install whose prior app already cleared its active checkpoint.
New story progress and the reached watermark are recorded independently.

## Starting and finishing a campaign

Start New Game enters the restricted selector once a stage has been
reached. Confirming a normal selection starts a new campaign through
its preceding introductory scene, if it has one, with zero score and
three lives. The extension uses isolated practice instead. The visible
extra practice row is no longer needed; only the hidden title hold
exposes it.

Entering the epilogue records that the last stage has been reached but
keeps its resume checkpoint. Completing the epilogue sets Master and
clears only the active campaign checkpoint, leaving all reached stages
available. It does not autostart another run. In the same session the
selector opens at the last reached campaign screen; after a cold launch
the default cursor is at the first available stage. Existing Android
confirmation before starting over with a live save is retained.

Native references: 51e54–51e6c fresh start, 51ecc–51f08 stage navigation,
51f18–51f7c selection and briefing, 28c74–28d2c new campaign state,
28e54–28e70 reached save, 2a228–2a23c final Master/checkpoint commit,
and 5302c–532b8 selection labels (metadata load, no stage rendering).
