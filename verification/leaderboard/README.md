# Original S60v3 local ranking

Static references to the exact user-provided SIS (SHA-256
`0611ef2c851294028dfc85f9e6c07a9c1022d77d0b51095ff57dd358dfdafb7d`).
Addresses here are relative to the decompressed E32 code start, not to the
SIS archive.

- `26fc0–27014` saves ten records. Each one provides three unsigned values at
  engine offsets `0x69a4` (score), `0x859c` (raw level), and `0xa194`
  (elapsed seconds), with row stride 0x2cc. The visible local Records page
  (`52984–52d90`) binds only the first five records, three fields per row. It
  right-aligns the score to exactly seven digits with leading zeros and uses
  ordinary unsigned decimal for level/time.
- The descriptor reader starts the regular level counter at zero
  (`245d8`) and stores it with increment afterward (`2477c–24790`).
  The level selector explicitly adds one (`53080`); Records displays the
  stored raw value (`52b44`). The authored final `level-37.dat` is raw 36.
- `27140–272b8` and `2a710–2a890` implement the same unsigned insertion
  search. Score wins high-to-low. On a tie, elapsed seconds and then level
  use higher values, but each inner loop walks the remaining suffix of the
  board without rechecking the outer keys. A later elapsed comparison may
  replace an earlier proposed slot. There is no blanket duplicate rejection;
  the bottom row is dropped on insert and an unqualified entry changes nothing.
- Ordinary last-life state 7 first adds current attempt points and whole
  elapsed seconds to completed-attempt totals (`2a5a4–2a5d8`), with zero
  time bonus. Finishing the epilogue jumps into state 7 at phase 3
  (`2a268–2a290`) so it qualifies from the already-settled total without
  adding that final-life computation again. The leaderboard uses `sno.bin`,
  separate from the campaign resume `sts.bin`.

The host test compares the production Java table on 112 native witnesses,
including nontrivial suffix ties, duplicate tuples and unsigned bounds.
The optional Python oracle generates those rows from both native ARM ranking
blocks, replacing only file persistence and descriptor copies; it verifies
that all three numeric fields and the qualification flag are identical.
No phone/emulator UI screenshot is implied by this test.

```sh
d=$(mktemp -d)
java -m jdk.compiler/com.sun.tools.javac.Main -d "$d" \
    src/io/monazite/snakes/CampaignLeaderboard.java \
    verification/leaderboard/CampaignLeaderboardTest.java
java -ea -cp "$d" io.monazite.snakes.CampaignLeaderboardTest \
    verification/leaderboard/sis_rank_cases.txt
```
