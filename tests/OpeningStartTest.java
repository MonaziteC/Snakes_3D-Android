package io.monazite.snakes;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;

final class OpeningStartTest {
  public static void main(String[] a)throws Exception {
    try(InputStream map=Files.newInputStream(Paths.get("assets/maps/level-03"));
        InputStream script=Files.newInputStream(Paths.get("assets/original/level-03.lsc"))) {
      Game g=new Game(map,script,"level-03",id->{});
      RuntimeCamera c=new RuntimeCamera(g,6,0);
      assert g.wait && !g.startAfterOpening(false);
      int initialHead=g.head,initialTicks=g.ticks;
      for(int i=1;i<133;i++){
        c.update(g,1.001f/Game.HZ,0);
        assert c.opening() && !g.startAfterOpening(!c.opening()) && g.wait;
      }
      c.update(g,1.001f/Game.HZ,0);
      assert c.introTick()==133 && !c.opening();
      assert g.startAfterOpening(true)&&!g.wait;
      assert g.head==initialHead && g.ticks==initialTicks;
      assert !g.startAfterOpening(true) : "resuming must not start again";
      g.reset();
      assert !g.startAfterOpening(false)&&g.wait;
      assert g.startAfterOpening(true)&&!g.wait;
      assert !g.startAfterOpening(true);
    }
    System.out.println("Opening start: complete 133-step opening and once per actual reset.");
  }
}
