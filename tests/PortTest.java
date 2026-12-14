package io.monazite.snakes;

import java.io.*;
import java.util.*;

public class PortTest {
  static Game game(String name) throws IOException {
    return new Game(
        new FileInputStream("assets/maps/" + name),
        new FileInputStream("assets/original/" + name + ".lsc"),
        name,
        id -> {},
        new Random(1));
  }

  public static void main(String[] args) throws Exception {
    int samples = 0;
    try (BufferedReader input =
        new BufferedReader(new FileReader("verification/arm-first-step.csv"))) {
      input.readLine();
      for (String line; (line = input.readLine()) != null; ) {
        String[] row = line.split(",");
        Game board = game(row[0]);
        assert board.spawn == Integer.parseInt(row[1]) : row[0];
        assert board.next(board.spawn, board.startDir) == Integer.parseInt(row[2]) : row[0];
        samples++;
      }
    }
    assert samples == 60;
    System.out.println(
        "60 initial neighbor cells matched ARM grid direction results before terrain interaction.");
    Game g = game("level-01");
    assert g.limit == 60 && g.target == 240 && g.startDir == 1 && g.dirs == 4;
    assert Arrays.equals(g.tier, new int[] {5, 10, 20, 40});
    assert Arrays.equals(Game.VALUE, new int[] {5, 200, 5, 200, 5, 100, 100, 100, 0, 5, 0, 0, 5});
    for (int factor : new int[] {1, 2, 9, 12})
      for (int points : new int[] {5, 50, 500, 8000}) {
        g.score = g.progress = 0;
        g.multi = factor;
        g.reward(points);
        assert g.progress == points && g.score == points * factor;
      }
    g = game("level-01");
    g.multi = 12;
    g.reward(20);
    g.checkCompletion();
    assert !g.done && g.score == 240;
    g.reward(220);
    g.time = 1.1f;
    g.checkCompletion();
    assert g.done && g.score == 2900;
    g = game("level-01");
    for (int i = 0; i < 24; i++) g.segment();
    assert g.units == 15;
    g.invulnerable = 0;
    g.hit(2);
    assert g.units == 13;
    g.invulnerable = 0;
    g.hit(16);
    assert g.units == 4 && g.lives == 3;
    g.invulnerable = 0;
    g.hit(2);
    assert g.dying() && g.lives == 3;
    for(int step=0;g.dying()&&step<160;step++)g.advance(1.001f/Game.HZ);
    assert g.lives == 2 && g.wait;
    g.pickup(1, 200);
    for (int i = 0; i < 70; i++) g.segment();
    assert g.units == 63 && !g.fill;
    g.pickup(5, 100);
    g.use();
    assert Math.abs(g.shield * Game.HZ - 160) < .01;
    for (int i : new int[] {0, 4096, 10000, 12288}) {
      g.currentQ = i;
      g.boost = true;
      g.fuel = 40;
      g.ticks = 0;
      g.tick();
      assert g.currentQ == Math.min(i + 512, 12288) && g.fuel == 39;
    }
    g.boost = false;
    g.brake = true;
    g.tick();
    assert g.fuel == 37 && g.targetQ == 2048;
    g = game("level-02");
    assert g.target == 125 && g.limit == 50;
    Game.Rule line = null;
    for (Game.Rule r : g.rules)
      if (r.point >= 0 && g.routes[r.point].length > 1) {
        line = r;
        break;
      }
    assert line != null;
    line.on = true;
    int[] path = g.routes[line.point];
    int last = path[path.length - 1];
    assert g.pathAt(last) == line && path[0] == last;
    g.multi = 11;
    for (int i = 0; i < path.length; i++) g.collect(line);
    assert g.multi == 12 && g.progress == path.length * 5 + 50 && g.score == g.progress * 11;
    g = game("level-34");
    assert g.override[21] == 8000;
    for (Game.Rule r : g.rules)
      if (r.point == 21) {
        g.collect(r);
        break;
      }
    assert g.progress == 8000;
    g = game("level-36_boss6");
    assert g.dirs == 6 && g.limit == 315 && g.target == 38000;
    System.out.println(
        "Java port tests passed: headers, scores, multipliers, expiry bonus, body damage, growth,"
            + " shield, fuel, reverse paths, script override.");
  }
}
