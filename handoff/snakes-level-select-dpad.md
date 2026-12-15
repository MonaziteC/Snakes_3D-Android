# Level Select keyboard and controller focus

Native menu 1018 has one combined left-right-start control and Back. Left/right on the combined selector changes map while focus stays on that selector; up/down moves between the two controls. Left/right on Back does not change level.

Preserve the Android four touch zones, the existing list and wrap behavior, epilogue preview, and unlocking policy. Route the D-pad left/right through the same action as touch to activate the correct green direction flash, without giving either arrow a separate focus. Verified genuine Preview15 menu runtime with the isolated palette and keyboard changes at 240×320 and 1088×2432. Old DEX fails the right-changes-preview gate; combined candidate passes right/left color and maps, Back focus semantics, four touch zones, wrap and epilogue start.
