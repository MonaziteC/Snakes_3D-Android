package io.monazite.snakes;

import java.io.*;
import java.util.*;

/** Test map connectivity without the body, enemies, timers or script dependencies. */
public class Reach {
  public static void main(String[] args) throws Exception {
    int total = 0, missed = 0;
    for (File f : new File("assets/maps").listFiles()) {
      String name = f.getName();
      if (!name.startsWith("level-") && !name.startsWith("bonus")) continue;
      Game g =
          new Game(
              new FileInputStream(f),
              new FileInputStream("assets/original/" + name + ".lsc"),
              name,
              s -> {});
      int[] seen = new int[2 * g.area];
      int[] q = new int[2 * g.area];
      int end = 1;
      q[0] = g.spawn;
      seen[g.spawn] = 1;
      for (int i = 0; i < end; i++) {
        int loc = q[i];
        for (int d = 0; d < g.dirs; d++) {
          int next = g.next(loc, d);
          if (g.solid(next)) continue;
          next = g.landing(loc, next);
          if (seen[next] == 0) {
            q[end++] = next;
            seen[next] = 1;
          }
        }
      }
      int misses = 0;
      for (int[] path : g.routes) {
        if (seen[path[0]] == 0) {
          misses++;
          System.out.println("missed " + path[0] + " tile " + g.tile(path[0]));
        }
        total++;
        for (int j = 1; j < path.length; j++) {
          boolean found = false;
          for (int d = 0; d < g.dirs; d++) if (g.next(path[j - 1], d) == path[j]) found = true;
          if (!found) throw new AssertionError(name);
        }
      }
      if (misses > 0) System.out.println(name + " unreachable " + misses + "/" + g.routes.length);
      missed += misses;
    }
    if (missed != 0 || total != 1097) throw new AssertionError("Connectivity regression");
    System.out.println("Reachable points " + (total - missed) + " / " + total);
  }
}
