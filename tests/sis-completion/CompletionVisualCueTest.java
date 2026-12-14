package io.monazite.snakes;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

final class CompletionVisualCueTest {
  static void eq(int x,int y){if(x!=y)throw new AssertionError(x+" != "+y);}
  static void yes(boolean x){if(!x)throw new AssertionError();}
  static void near(Game g,int target){while(g.completionScene.updates<target)g.stepRound(.046874f,0,true);}
  static void finish(String name, float remaining) throws Exception {
    Game g=OrdinaryCompletionSceneTest.stage(name);
    g.time=remaining;g.progress=g.target;g.score=1000;g.checkCompletion();
    int award=((int)Math.ceil(remaining))*10,score=g.score;
    eq(score,1000+award);
    near(g,64);yes(!g.completionScene.fieldFilter()&&!OriginalOpeningMaterial.snakeOutline(g)&&!OriginalOpeningMaterial.terrainOutline(g,false));
    near(g,65);yes(g.completionScene.fieldFilter()&&OriginalOpeningMaterial.snakeOutline(g)&&OriginalOpeningMaterial.terrainOutline(g,false));
    OrdinaryCompletionSequence s=g.completionScene;
    eq(OriginalOpeningMaterial.edgeColor(s.fieldFilter()),0x888888);
    near(g,120); eq(s.phase,remaining==0?5:4);
    if(remaining>0){
      eq(s.clockX(),3);eq(s.clockY(),294);
      near(g,127);eq(s.transferQ(),14);eq(s.clockX(),69);eq(s.clockY(),199);
      near(g,128);eq(s.transferQ(),16);eq(s.clockX(),79);eq(s.clockY(),186);
      near(g,136);eq(s.transferQ(),24);eq(s.displaySeconds(),10);
      near(g,144);eq(s.transferQ(),32);eq(s.displaySeconds(),20);
      near(g,152);eq(s.transferQ(),40);eq(s.displaySeconds(),10);eq(s.displayScore(),1100);
      near(g,160);eq(s.transferQ(),48);eq(s.displaySeconds(),0);eq(s.displayScore(),1200);eq(s.clockFrame(),8);
    }
    near(g,remaining>0?249:208);
    eq(g.score,score);yes(g.time==remaining&&!s.fieldFilter());
  }
  public static void main(String[] args)throws Exception {
    finish("level-03",19.75f);finish("level-03",0);finish("level-20",19.75f);
    Game b=OrdinaryCompletionSceneTest.stage("bonus_01");
    b.time=0;b.checkCompletion();yes(b.done&&!b.completionActive());
    yes(!OriginalOpeningMaterial.snakeOutline(b));
    yes(!OriginalOpeningMaterial.terrainOutline(b,false));
    BufferedImage clock=ImageIO.read(new File("assets/sprites/clock.png"));
    eq(clock.getWidth(),22);eq(clock.getHeight(),198);
    // Same original 22x22 asset GL/HUD consumes: dial changes pixel ink, not just a label.
    int difference=0;for(int y=0;y<22;y++)for(int x=0;x<22;x++)
      if(clock.getRGB(x,y)!=clock.getRGB(x,y+8*22))difference++;
    yes(difference>0);
    System.out.println("SIS_ORDINARY_COMPLETION_MAP_MATERIAL_AND_CLOCK_TRANSFER "+difference+" sprite pixels differ");
  }
}
