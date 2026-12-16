# S60v3 menu parity audit

Historical audit: the experimental menu layouts below are not the shipping UI. The port restored the earlier menu renderer while retaining the ranking logic.

Reference: the S60v3 SIS E32 executable, SHA-256
`b9c9898ca0e4bbb8f5f9b513d5a59e8f304acb1f97d42848c4d5a5ea0a34fb02`.
The table separates verified original behavior from Android adaptations. It is
not a physical-device screenshot or animation timing comparison.

| Page | Native evidence and port status |
| --- | --- |
| Main, Play, Quit | Native page graph 1000/1007/1020; existing SIS menu renderer and navigation retained. Android keeps its distinct Practice entry and New Game confirmation. |
| Select, briefing | Native 1018 navigation and existing stage gates retained. Long-press unlock, preview and sandbox entries are intentional Android extensions. |
| Settings and paused settings | Native 1002/1016 entries and centered 24px row pitch; Skip Logo remains in title-screen settings only. |
| Controls | Native hardware reassignment screen 1003 has no direct touch equivalent. Android retains control modes, haptic intensity and camera settings. |
| Sound | Native 1005 slider drawing (0x59ae0–0x5a0d8), text at left and a blue gauge at right. Android volume increments and touch input are retained. |
| Language | Native 1004 five visible rows in a continuous 140×100 list (0x62008–0x62164); Android supports scrolling and applies the chosen language without a native process reload. |
| Game Data, reset confirmations | Native 1021/1015/1022 actions and text IDs; default focus on No to avoid accidental loss. |
| Pause, End Game | Native 1006 and 1008 navigation; separate Yes/No confirmation. Exact original pause layout and motion have not been measured. |
| Rules | Native 1009–1013, five authored pages, fixed text slots and original Previous/Next flow. |
| Copyright | Native 1025, separate static centered page, not part of the rules or the credits. |
| Staff | Native scroll state 16 (0x30520–0x305bc); separate credits screen, with Android Back support. |
| High Scores | Native 1019, first five of ten stored records, seven score digits, chapter and elapsed time. The qualifying last-life route opens the same list. See [oracle and layout tests](../leaderboard/README.md). |
| In-game results, bonus, epilogue | Not merged into the menu pager. Existing gameplay cutscenes remain separate. |

Android uses system glyphs and safe-area scaling. Exact font rasterization and
the transitions for Rules, Staff, Data, Pause and Game Over still need
side-by-side visual validation. Code-level layout and rank-oracle checks do
not establish 1:1 visuals.
