package io.monazite.snakes;

import java.io.*;
import java.util.*;

/** Drive the normal game loop by discrete turn events. No direct changes to the score or body. */
public class DriveOrdinaryCompletion {
  static int turn(Game g,int policy) {
    if((policy&64)!=0){
      int safer=turnToTarget(g,policy|4,true);
      if(safer!=Integer.MIN_VALUE)return safer;
    }
    return turnToTarget(g,policy,false);
  }
  static int turnToTarget(Game g, int policy, boolean requireTarget) {
    final boolean finite = g.edgeMode();
    final boolean originals=!g.training&&g.doubleSided;
    final int positions=2*g.area+(finite?2*(g.n+2)*(g.n+2):0);
    final int states=originals?2:1;  // same-coordinate cross suppresses immediately flipping back
    final int n = positions * g.dirs * states;
    int[] queue = new int[n], first = new int[n];
    boolean[] seen = new boolean[n],
        target = new boolean[positions],
        blocked = new boolean[positions];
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
    int crossed=originals&&g.length>1&&g.face(g.body[1])!=g.face(g.head)?1:0;
    int start = (g.head * g.dirs + g.heading) * states + crossed, end = 1;
    queue[0] = start;
    seen[start] = true;
    int candidate = 0;
    int[] dirs = g.dirs == 4 ? new int[] {0, 1, -1} : new int[] {0, 1, -1, 2, -2};
    if ((policy & 2) != 0) for (int k = 0; k < dirs.length; k++) dirs[k] = -dirs[k];
    for (int i = 0; i < end; i++) {
      int cur = queue[i], p = cur / states / g.dirs;
      int heading=cur / states % g.dirs;
      boolean aperture=originals&&g.gap(p);
      if (i > 0 && target[p]) return first[cur];
      for (int t : dirs) {
        if((aperture||(finite&&!g.onMap(p)))&&t!=0)continue;
        int d = (heading + g.dirs + (g.face(p)==1 ? t : -t)) % g.dirs;
        int next = finite?g.edgeProjectedNext(p,d,heading):g.next(p,d);
        if(aperture&&cur%states==0)next=g.coordinate(g.gridX(p),g.gridZ(p),1-g.face(p));
        if (g.solid(next) || ((policy & 4) != 0 && g.wall(next))) continue;
        int flip=0;
        if(originals){
          if(g.face(next)!=g.face(p)){
            d=OriginalHoleStep.onDestinationFace(d,g.face(p),g.face(next),g.dirs);
            flip=1;
          }
        }else next = g.landing(p, next);
        int k = (next * g.dirs + d) * states + flip;
        if (seen[k] || blocked[next]) continue;
        queue[end++] = k;
        seen[k] = true;
        first[k] = i == 0 ? t : first[cur];
        if (i == 0 && !g.wall(next)) candidate = t;
      }
    }
    return requireTarget?Integer.MIN_VALUE:candidate;
  }

  public static void main(String[] args) throws Exception {
    List<String> failed = new ArrayList<>();
    String[] order=java.nio.file.Files.readAllLines(java.nio.file.Paths.get("assets/order")).toArray(new String[0]);
    for (String name : order) {
      if (args.length > 0 && !Arrays.asList(args).contains(name)) continue;
      if (name.startsWith("intro") || name.equals("level-37")) continue;
      boolean passed = false;
      int best=0;
      for (int attempt=0;attempt<64;attempt++) {
        // Reuse old integral policies first; if none work, plan around fragile walls.
        int policy=attempt<32?attempt:attempt+32;
        Game g =
            new Game(
                new FileInputStream("assets/maps/" + name),
                new FileInputStream("assets/original/" + name + ".lsc"),
                name,
                id -> {},
                new Random(1));
        g.ordinaryCompletionEnabled=OrdinaryCompletionSequence.hasFollowingOrdinary(order,Arrays.asList(order).indexOf(name));
        g.enableOriginalWhitePreview(name);
        g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
        int moves = 0, turns = 0;

        while (!g.over && !g.done && moves < (5000)) {
          if(g.dying() || (g.runtimeCamera!=null&&g.runtimeCamera.opening())){
            // Render is intentionally absent in this fixture; world dispatch still advances
            // dying, post-death, and the automatic opening even when wait is set during reset.
            for(int callback=0;callback<400&&!g.over&&(g.dying()||
                (g.runtimeCamera!=null&&g.runtimeCamera.opening()));callback++)
              g.stepRound(.046874f,0,true);
            if(g.over)break;
            if(g.dying()||(g.runtimeCamera!=null&&g.runtimeCamera.opening()))
              throw new AssertionError("round lifecycle stalled at "+name);
          }
          if (g.power == 1) g.use();
          g.boost = (policy & 32) == 0 && (g.boost || g.fuel >= 12);
          int d = turn(g, policy);
          if (d == 0) g.wait = false;
          else {
            g.turn(d);
            turns++;
          }
          int before = g.head;
          for (int i = 0; i < 220 && before == g.head && !g.done && !g.over && !g.wait; i++)
            g.stepRound(.046874f,0,true);
          moves++;
          best=Math.max(best,g.progress);
          if (args.length > 0 && moves % 300 == 0)
            System.out.println(
                "step " + moves + " " + g.progress + " head=" + g.head + " heading=" + g.heading);
        }
        if (!g.done && policy == 0)
          System.out.printf(
              "try %s moves=%d progress=%d/%d t=%.2f%n", name, moves, g.progress, g.target, g.time);
        if (g.done) {
          int loops=0,oldScore=g.score,oldHead=g.head;float oldTime=g.time;
          while(g.completionActive()&&loops<260){g.stepRound(.046874f,0,true);loops++;}
          if(g.completionActive()||oldScore!=g.score||oldTime!=g.time||oldHead!=g.head)
            throw new AssertionError("bad completion gate "+name);
          System.out.println("COMPLETION_DRIVE "+name+" callbacks="+loops);
          System.out.printf(
              "%s done=%s moves=%d turns=%d lives=%d score=%d progress=%d/%d strategy=%d%n",
              name, g.done, moves, turns, g.lives, g.score, g.progress, g.target, policy);
          passed = true;
          break;
        }
      }
      if (!passed) { failed.add(name); System.out.println("Drive best "+name+" "+best); }
    }
    if (!failed.isEmpty()) throw new AssertionError("FAILED " + failed);
  }
}
