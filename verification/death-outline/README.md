# Native death terrain outline timing

Decoded S60 E32 payload: state10 draw 2f074 begins by calling 2bad8 (submits CLevel via 2bb90 and bodies via 2bba4). In phase1 only, after that draw, 2f0d8–2f0e4 writes CLevel+0x1265c=1. CLevel reads this byte at 38488 and uses its independent outline route, as in the original opening. The first actually submitted phase1 frame therefore retains the ordinary map; subsequent frames use outline. If no eligible phase1 frame was submitted, later phases do not retroactively write the flag.

In the state10 update, renderer gfx+676 gets 1/2/3 entering P0/P1/P5; gfx+684=1 at 2a340 and +692=1 at 2a344 are separate whole-frame compositor state. The distinct body +0x1508 is not written by these paths. The port intentionally does not change any of those, the camera, or actor visibility. The latched map belongs to this death and CLevel instance, retained through pause and the last-life terminal view of the same map only; the separate existing opening state takes over on respawn. An actual paused/background draw does not arm a new latch.

Host check uses real L01 and L03 hard-wall deaths, the exact Scene method, and software GLES (actual vertex submissions and original app shader, not an Android screenshot). L01 survives and plays the real 133-update opening; L03 goes to terminal. The first phase1 frame, skipped P1, alive level, death shrink, explosion, state10-P0, opening and ordinary completion are identical against old at pixel level. Known differences are only the eight expected actual later frames. Existing port uses black background and gray outlines; native full RGB444 compositing and explosion are not reproduced here.

```bash
git show c275620:src/io/monazite/snakes/Scene.java > /tmp/Scene-before.java
BASE_SCENE=/tmp/Scene-before.java python3 verification/death-outline/verify_scene.py old /tmp/death-outline-before
python3 verification/death-outline/verify_scene.py new /tmp/death-outline-after
LIBGL_ALWAYS_SOFTWARE=1 python3 verification/pickup-effects/mesa_frames.py /tmp/death-outline-before
LIBGL_ALWAYS_SOFTWARE=1 python3 verification/pickup-effects/mesa_frames.py /tmp/death-outline-after
python3 verification/death-outline/compare_pixels.py /tmp/death-outline-before /tmp/death-outline-after
```
