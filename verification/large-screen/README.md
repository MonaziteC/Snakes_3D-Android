# Large-screen game HUD checks

The drawing layout uses the real **safe viewport** after status bars, system
gestures, display cutout and taskbar insets, not the phone model or native panel
resolution. A safe width-to-height ratio of at least 0.61 activates two thumb
clusters (previous layout on tall phones), with a density-based artwork cap and
bounds that still fit smaller windowed surfaces. All controls keep their live
actions; the rectangles used to render them are also the ones hit on touch.
Opening/score typography and menu control scale have a ceiling on wide windows.
The map renderer and the underlying game actions/logic are unchanged.

Main is resizeable and uses a portrait default; large full-screen windows
request the system's user orientation, including landscape, from maximum window
dimensions on API 30+ with a smallest-width fallback. The launcher doesn't force
an intermediate rotation. Split/freeform windows leave sizing/orientation to
Android. The existing surface resize path updates projection; HUD resize and
inset changes discard stale touch captures and reflow without generating a turn.

From the root of the checkout, with the Android 35 SDK installed:

    ANDROID_HOME=/path/to/sdk python verification/large-screen/check.py

Uses the Android SDK to compile all sources, then extracts actual play HUD draw,
bind, pause, and virtual action functions into a host harness with minimal View
and Canvas bindings. Checks virtual ink/hit agreement, no overlaps, positions
inside safe insets, unchanged compact-phone geometry, orientation math,
opening fits and menu sizing. Representative .61–1.8 ratios include Fold
cover/inner, tablet landscape/portrait, density change, split and narrow
freeform. Typical Fold/tablet primary targets measure 69.6dp in these fixtures;
a constrained freeform height can require smaller buttons to fit. No physical
touch latency, actual Android fold/rotation lifecycle or live menu screenshots
are claimed by this host test.

The bottom HUD regression also compares the wide clock/camera and boost/pause
column centers, verifies at least 12 scaled units of clearance below the
standalone keys, and checks no overlay or hit-box collision in virtual mode.
It replays real HUD transition methods with campaign and bonus score sequences:
the first black-and-white result frame stays in the safe left lower corner,
then the clock reaches the authored center slot at transfer quantum 16.
Death keeps the clock only in its original death phase 0. The harness observes
real draw arguments in its Canvas binding, not handset screenshots.
