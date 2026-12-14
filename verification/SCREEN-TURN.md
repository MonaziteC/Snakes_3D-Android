# Screen-turn facing acceptance

Run after the runtime camera and terrain adapter fix: bash test.sh (compiles test classes), then java -ea -cp build/tests io.monazite.snakes.ScreenTurnTest.

This opt-in regression intentionally fails on 1ac6. It checks original body-relative actions through actual Game.move on four shipped maps, two grids, both faces, all four camera modes, and hex hard-turn. Screen cross product uses the pre-turn camera and actual destination, so an incorrect face will fail even if the input request logs correctly. It does not alter input, cameras, game data or CI, and is not a substitute for adb input through a running Activity.
