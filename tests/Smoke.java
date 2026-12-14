package io.monazite.snakes;

import java.io.*;

public class Smoke {
  public static void main(String[] args) throws Exception {
    int count = 0, points = 0, paths = 0, steps = 0;
    for (File f : new File("assets/maps").listFiles()) {
      String name = f.getName();
      Game g =
          new Game(
              new FileInputStream(f),
              new FileInputStream("assets/original/" + name + ".lsc"),
              name,
              s -> {},
              new java.util.Random(42));
      count++;
      points += g.routes.length;
      for (int[] path : g.routes) if (path.length > 1) paths++;
      for (int i = 0; i < g.area * 2; i++)
        for (int j = 0; j < g.dirs; j++)
          if (g.next(g.next(i, j), j + g.dirs / 2) != i) throw new AssertionError();
      if (!g.training && !g.ending) {
        for (int i = 0; i < 5000 && !g.done; i++) {
          Game.Rule best = null;
          for (Game.Rule r : g.rules)
            if (r.on
                && r.point >= 0
                && g.tile(g.routes[r.point][0]) != 8
                && g.tile(g.routes[r.point][0]) != 9) {
              best = r;
              break;
            }
          if (best == null) {
            throw new AssertionError("stuck " + name + " " + g.progress + "/" + g.target);
          }
          g.collect(best);
          steps++;
          g.checkCompletion();
          if (g.bonus && i >= 100) break;
        }
      }
      if (name.startsWith("level-") && !g.ending && !g.done) throw new AssertionError(name);
      if (g.bonus) {
        g.time = 0;
        g.checkCompletion();
        assert g.done;
      }
      g.done = false;
      g.lives = 400;
      for (int i = 0; i < 3000; i++) {
        g.wait = false;
        if (i % 14 == 0) g.turn(i % 28 == 0 ? 1 : -1);
        g.worldTick(.046874f);
      }
    }
    if (count != 60 || points != 1140 || paths != 611)
      throw new AssertionError("Missing game data");
    System.out.printf(
        "%d boards, %d points, %d paths, %d simulated collections%n", count, points, paths, steps);
  }
}
