package io.monazite.snakes;

import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import javax.imageio.ImageIO;

final class OpeningClockDialSweepTest {
  static final float DT=.046874f;
  static void need(boolean b,String why){if(!b)throw new AssertionError(why);}
  static void stages(Game g,BufferedImage sprite){
    RuntimeCamera c=g.runtimeCamera;
    int last=-1,changedPixels=0;
    Set<Integer> seen=new HashSet<>();
    float live=g.time;
    for(int observed=0;observed<133;observed++){
      int t=c.introTick(),p=t<100?1:2,k=t<100?t:t-100;
      need(observed==t&&g.wait&&g.time==live,"changed actual countdown before start");
      int frame=OriginalOpeningOverlay.displayClockFrame(p,k);
      if(t<48)need(frame<0,"clock unexpectedly visible");
      else{
        need(frame==Math.max(0,8-((t-48)/4)),"clock sweep not tied to actual opening step");
        if(last!=frame){
          int[] px=sprite.getRGB(0,frame*22,22,22,null,0,22);
          seen.add(Arrays.hashCode(px));
          if(last>=0){
            int[] before=sprite.getRGB(0,last*22,22,22,null,0,22);
            int delta=0;
            for(int i=0;i<px.length;i++)if(before[i]!=px[i])delta++;
            need(delta>=29,"selected frame would be visually identical");
            changedPixels+=delta;
          }
          last=frame;
        }
        if(t==64){
          AtomicLong now=new AtomicLong();
          OriginalWorldClock scheduler=new OriginalWorldClock(now::get);
          scheduler.resume();long ticket=scheduler.generation();
          scheduler.pause();now.addAndGet(200*OriginalWorldClock.PERIOD_NS);
          need(!scheduler.dispatch(ticket,()->g.stepRound(DT,0,true))&&c.introTick()==64
              &&OriginalOpeningOverlay.displayClockFrame(1,64)==4,"paused clock advanced");
        }
      }
      g.stepRound(DT,0,true);
    }
    need(seen.size()==9&&changedPixels==252,"did not display all nine distinct SIS images in order");
    need(!g.wait&&!c.opening()&&g.time==live,"automatic start moved");
    System.out.printf("SIS_CLOCK_SOURCE_NINE_VISIBLE_FRAMES_PASS levelNameId=%d limit=%d changedTexels=%d%n",
        g.nameId,g.limit,changedPixels);
  }
  public static void main(String[] args)throws Exception{
    BufferedImage sprite=ImageIO.read(Path.of("assets/sprites/clock.png").toFile());
    need(sprite.getWidth()==22&&sprite.getHeight()==198,"original clock source was replaced");
    stages(OriginalOpeningOverlayTest.level("level-01"),sprite);
    Game l3=OriginalOpeningOverlayTest.level("level-03");
    stages(l3,sprite);
    stages(OriginalOpeningOverlayTest.level("level-36_boss6"),sprite);
    l3.lives=2;l3.die();RuntimeCamera prior=l3.runtimeCamera;
    for(int i=0;i<300&&prior==l3.runtimeCamera;i++)l3.stepRound(DT,0,true);
    need(prior!=l3.runtimeCamera&&l3.lives==1,"missing ordinary respawn");
    stages(l3,sprite);
  }
}
