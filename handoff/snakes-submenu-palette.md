# Options and level selector palette

Original ARM menu 1002 (Options) and 1005 (Sound) buttons use #106 face, #669 idle label, and #AAF focused rail (RGB444). The first four updated focus bodies match #DDD/#BBC/#99B/#87A. Native 1018 level selection left/right combined button uses the same ink, and only the used arrow flashes from #0F0 to #070 in eight callbacks.

Apply the authored RGB444 state machine to Android Options and Select with a separate per-page paint state from the root. Retain layout, touch targets, the Skip Logo toggle, level availability and gameplay routes. This commit does not change page transitions or focus navigation.

Checked the original sampled right-arrow trajectory at display sampling multiples 1/3/6, plus live Options toggle/back and level selector left/right/tap-to-start in Android desktop Canvas at 240×320 and 1088×2432.
