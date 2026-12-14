package io.monazite.snakes;
import java.io.*;
import java.nio.file.*;
import java.util.*;

final class OriginalCompletionClockTest {
  static void yes(boolean b){if(!b)throw new AssertionError();}
  static Game game(String name)throws Exception{
    Path a=Paths.get(System.getProperty("snakes.assets","assets"));
    try(InputStream board=Files.newInputStream(a.resolve("maps").resolve(name));
        InputStream script=Files.newInputStream(a.resolve("original").resolve(name+".lsc"))){
      return new Game(board,script,name,s->{},new Random(4));
    }
  }
  static int[] run(OriginalCompletionClock c,int hold) {
    int[] count=new int[6];
    while(c.state!=12) {
      count[c.phase]++;
      c.advance(c.updates<hold);
      yes(c.updates<400);
    }
    return count;
  }
  public static void main(String[] args)throws Exception{
    Game level=game("level-03");
    yes(!level.bonus);
    level.progress=level.target;level.time=19.75f;
    int old=level.score;level.checkCompletion();level.checkCompletion();
    yes(level.done&&level.score-old==200);
    OriginalCompletionClock c=new OriginalCompletionClock(false,0,level.limit,level.limit-20,false);
    yes(c.state==6&&c.timeAward==200);
    yes(Arrays.equals(run(c,0),new int[]{48,16,16,40,41,88}));
    yes(c.updates==249&&c.yawQ12==(4248&4095)&&c.paletteMode==3);
    c.advance(false);yes(c.updates==249);
    OriginalCompletionClock zr=new OriginalCompletionClock(false,0,level.limit,level.limit,true);
    yes(Arrays.equals(run(zr,0),new int[]{48,16,16,40,0,88}));
    yes(zr.updates==208&&zr.timeAward==0);
    Game bonus=game("bonus_01");yes(bonus.bonus);
    bonus.time=0;old=bonus.score;bonus.checkCompletion();bonus.checkCompletion();
    yes(bonus.done&&bonus.score==old);
    OriginalCompletionClock b=new OriginalCompletionClock(true,0,bonus.limit,bonus.limit,true);
    yes(b.state==15&&b.timeAward==0);
    yes(Arrays.equals(run(b,5),new int[]{6,16,16,40,0,88}));
    yes(b.updates==166);
    System.out.println("SIS_COMPLETION_CLOCK_L03_B01_PASS");
  }
}
