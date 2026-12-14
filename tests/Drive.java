package io.monazite.snakes;

import java.io.*;
import java.util.*;

/** Drive the normal game loop by discrete turn events. No direct changes to the score or body. */
public class Drive {
  static int turn(Game g, int policy) {
    final int n = 2 * g.area * g.dirs;
    int[] queue = new int[n], first = new int[n];
    boolean[] seen = new boolean[n],
        target = new boolean[2 * g.area],
        blocked = new boolean[2 * g.area];
    for (int j = 1; j < g.length - 1; j++) blocked[g.body[j]] = true;
    boolean following = false;
    for (Game.Rule r : g.rules) if (r.on && r.progress > 0) following = true;
    for (Game.Rule r : g.rules)
      if (r.on && r.point >= 0 && (!following || r.progress > 0)) {
        if (!following && (policy & 16) != 0 && r.mode == 't') continue;
        int p = g.routes[r.point][r.progress];
        if ((policy & 1) != 0 && g.tile(p) >= 24 && g.tile(p) <= 34) continue;
        int[] path = g.routes[r.point];
        if (r.progress == 0 && path.length > 1 && (policy & 8) != 0)
          target[path[path.length - 1]] = true;
        if (g.tile(p) != 8 && g.tile(p) != 9) target[p] = true;
      }
    int start = g.head * g.dirs + g.heading, end = 1;
    queue[0] = start;
    seen[start] = true;
    int candidate = 0;
    int[] dirs = g.dirs == 4 ? new int[] {0, 1, -1} : new int[] {0, 1, -1, 2, -2};
    if ((policy & 2) != 0) for (int k = 0; k < dirs.length; k++) dirs[k] = -dirs[k];
    for (int i = 0; i < end; i++) {
      int cur = queue[i], p = cur / g.dirs;
      if (i > 0 && target[p]) return first[cur];
      for (int t : dirs) {
        int d = (cur % g.dirs + g.dirs + (p >= g.area ? t : -t)) % g.dirs;
        int next = g.next(p, d);
        if (g.solid(next) || ((policy & 4) != 0 && g.wall(next))) continue;
        next = g.landing(p, next);
        int k = next * g.dirs + d;
        if (seen[k] || blocked[next]) continue;
        queue[end++] = k;
        seen[k] = true;
        first[k] = i == 0 ? t : first[cur];
        if (i == 0 && !g.wall(next)) candidate = t;
      }
    }
    return candidate;
  }

  public static void main(String[] args) throws Exception {
    List<String> failed = new ArrayList<>();
    for (String name : java.nio.file.Files.readAllLines(java.nio.file.Paths.get("assets/order"))) {
      if (args.length > 0 && !Arrays.asList(args).contains(name)) continue;
      if (name.startsWith("intro") || name.equals("level-37")) continue;
      boolean passed = false;
      for (int policy = 0; policy < 32; policy++) {
        Game g =
            new Game(
                new FileInputStream("assets/maps/" + name),
                new FileInputStream("assets/original/" + name + ".lsc"),
                name,
                id -> {},
                new Random(1));
        int moves = 0, turns = 0;

        while (!g.over && !g.done && moves < (5000)) {
          if (g.power == 1) g.use();
          g.boost = g.boost || g.fuel >= 12;
          int d = turn(g, policy);
          if (d == 0) g.wait = false;
          else {
            g.turn(d);
            turns++;
          }
          int before = g.head;
          for (int i = 0; i < 220 && before == g.head && !g.done && !g.over && !g.wait; i++)
            g.worldTick(.046874f);
          moves++;
          if (args.length > 0 && moves % 300 == 0)
            System.out.println(
                "step " + moves + " " + g.progress + " head=" + g.head + " heading=" + g.heading);
        }
        if (!g.done && policy == 0)
          System.out.printf(
              "try %s moves=%d progress=%d/%d t=%.2f%n", name, moves, g.progress, g.target, g.time);
        if (g.done) {
          System.out.printf(
              "%s done=%s moves=%d turns=%d lives=%d score=%d progress=%d/%d strategy=%d%n",
              name, g.done, moves, turns, g.lives, g.score, g.progress, g.target, policy);
          passed = true;
          break;
        }
      }
      if (!passed) failed.add(name);
    }
    if (!failed.isEmpty()) throw new AssertionError("FAILED " + failed);
  }
}
