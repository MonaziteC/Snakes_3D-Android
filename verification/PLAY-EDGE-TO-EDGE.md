# Edge-to-edge Android adaptation

The original S60 rendering remains a 240×320 logical projection. Android no longer clips its scene to that 4:3 rectangle: the limiting axis retains the same field of view and the longer axis reveals extra world, with the same pixels per projected unit in X and Y. Existing source projection for SELECT and original native reference fixtures is unchanged. Camera zoom, world update, mesh shape, and input signs are not modified. History is now the size of the actual render target; it still omits Canvas UI and is not a claim of native RGB444 final compositing.

The window draws behind system bars, but HUD and gestures share one subtract-insets, translate and uniformly scale transform. Modern safe insets include cutout, visible bars, and mandatory system gestures; older devices get the system/cutout fallback. Rotation or inset changes cancel pending input owners, not the game's pause/resume state. The bottom statuses use a translucent gradient instead of a rectangle.

CPU tests cover 918×2048 portrait, a second tablet shape, wide resize math, safe-inset left/right tap regions, and non-stretched camera projection factors. Real system bar and touch behavior on Android hardware still require verification.
