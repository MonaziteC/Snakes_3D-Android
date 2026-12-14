package io.monazite.snakes;

import java.util.function.Consumer;

final class SaveSlots {
  private SaveSlots() {}

  /** Only the five score-table entries; no chapter, checkpoint, or preference keys. */
  static void resetHighScores(Consumer<String> remove) {
    for (int i = 0; i < 5; i++) {
      remove.accept("top" + i);
      remove.accept("lv" + i);
    }
  }
}
