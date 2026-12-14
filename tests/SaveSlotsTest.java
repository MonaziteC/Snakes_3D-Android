package io.monazite.snakes;

import java.util.HashMap;
import java.util.Map;

public class SaveSlotsTest {
  public static void main(String[] args) {
    Map<String,Object> protectedKeys = Map.of("at", 9, "chapter", 5, "score", 321,
        "lives", 2, "letters", 32, "nokia", 4, "master", true, "music", false, "language", "31");
    Map<String,Object> fixture = new HashMap<>(protectedKeys);
    for (int n = 0; n < 5; n++) {
      fixture.put("top" + n, 123 - n);
      fixture.put("lv" + n, n + 1);
    }
    // A cancel only dismisses the dialog and never supplies its destructive callback.
    if (fixture.size() != protectedKeys.size() + 10) throw new AssertionError("fixture");
    SaveSlots.resetHighScores(fixture::remove);
    if (!fixture.equals(protectedKeys)) throw new AssertionError("reset scope: " + fixture);
    SaveSlots.resetHighScores(fixture::remove);
    if (!fixture.equals(protectedKeys)) throw new AssertionError("reset should be idempotent");
  }
}
