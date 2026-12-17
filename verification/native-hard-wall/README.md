# Exhausted hard-wall retries

The normal native flat actor is active on L33 (Shrivel): the level DAT camera byte is 6. Its Java constructor's default camera is not the value used by Main.load. Replaying L33 with asset-seed 7/round-seed 268 and one turn at callback 172 reaches the blocked neighbor set at callback 194, head (22,56), face 1. Preview44 raises `IllegalStateException: native hard-wall retry exhaustion needs a separate witness` at that callback. This is a reproducible level route, not an identification of the user's particular photographed cell.

Original E32 ARM code at `430e0–43128` checks the six-retry limit, enters the ordinary death state and sets speed to 4096; it does not throw. The port uses its existing lethal-wall presentation and death sequence and keeps its reservation on the last legal cell, rather than collecting or traversing the blocked candidate. Opening and settlement keep their score and lives; bonus motion arms its existing immediate burst.

Compile the Android sources with Android SDK 35 stubs, compile `HardWallExhaustionTest.java` alongside the resulting classes, then run from the repository root:

```bash
java -cp "<android.jar>:<app classes>:<test classes>" io.monazite.snakes.HardWallExhaustionTest
```

The host test runs both L33 scoring modes through one life debit and a playable retry, plus closed-neighbor checks on an opening, a settlement, a square-board active round, and a native bonus round.
