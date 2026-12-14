package io.monazite.snakes;
import java.nio.file.*;
import java.io.*;
import java.util.*;

final class CampaignHandoffTest {
 static void yes(boolean x){if(!x)throw new AssertionError();}
 static void eq(int x,int y){if(x!=y)throw new AssertionError(x+" != "+y);}
 static Game map(String name)throws Exception{
  try(InputStream a=Files.newInputStream(Paths.get("assets/maps",name));
      InputStream b=Files.newInputStream(Paths.get("assets/original",name+".lsc"))){
   Game g=new Game(a,b,name,s->{},new Random(19));
   g.enableOriginalWhitePreview(name);
   if(!g.training&&!g.ending)g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
   return g;
  }
 }
 static void ticks(Game g,int n){for(int i=0;i<n;i++)g.stepRound(.046874f,0,true);}
 static void finishing(Main h,String name,boolean useTime)throws Exception{
  h.open(Arrays.asList(h.order).indexOf(name));Game g=h.game;
  ticks(g,133);yes(!g.wait);
  g.time=useTime?19.75f:0;g.progress=g.target;g.lives=2;g.score=1000;g.letters=23;g.gotNokia=true;g.nokia=4;
  g.checkCompletion();g.checkCompletion();yes(g.done&&g.completionActive());
  int count=useTime?249:208;
  ticks(g,count-1);yes(!h.tryAdvance());eq(g.completionScene.updates,count-1);
  ticks(g,1);eq(g.completionScene.updates,count);
  yes(g.completionScene.state==12&&!g.completionActive());
 }
 static void automaticOrdinary()throws Exception{
  Main h=new Main();finishing(h,"level-21",true);
  Game from=h.game;int calls=h.opens;
  h.screen=Main.PAUSE;yes(!h.tryAdvance()&&from==h.game);
  h.screen=Main.PLAY;h.running=false;yes(!h.tryAdvance());
  h.running=true;yes(h.tryAdvance());
  eq(h.opens,calls+1);
  yes(h.order[h.index].equals("level-22")&&h.game.wait);
  eq(h.game.score,1200);eq(h.game.lives,2);eq(h.game.letters,23);eq(h.game.nokia,4);
  yes(!h.tryAdvance());ticks(h.game,132);yes(h.game.wait);
  ticks(h.game,1);yes(!h.game.wait);eq(h.game.ticks,0);
  ticks(h.game,1);eq(h.game.ticks,1);eq(h.opens,calls+1);
 }
 static void keepRealTutorial(String from,String intro,String to) throws Exception {
  Main h=new Main();finishing(h,from,false);yes(h.tryAdvance());
  yes(h.order[h.index].equals(intro)&&h.screen==Main.INTRO);
  yes(!h.tryAdvance()); // native state13 phase1 requires an explicit confirm
  h.open(h.index+1);yes(h.order[h.index].equals(to));
  ticks(h.game,132);yes(h.game.wait);
  ticks(h.game,1);yes(!h.game.wait);eq(h.game.score,1000);
 }
 static void optionalBonus()throws Exception{
  Main full=new Main(); finishing(full,"level-06_boss1",false);
  full.game.letters=63; yes(full.tryAdvance());
  yes(full.order[full.index].equals("bonus_01")&&full.game.bonus);
  eq(full.game.letters,0); yes(!full.tryAdvance());
  Main partial=new Main(); finishing(partial,"level-06_boss1",false);
  partial.game.letters=23; yes(partial.tryAdvance());
  yes(partial.order[partial.index].equals("intro17")&&partial.game.training);
  eq(partial.game.letters,0); yes(!partial.tryAdvance());
 }
 static void exclusions()throws Exception{
  Main h=new Main();finishing(h,"level-20",false);
  h.practice=true;yes(!h.tryAdvance());h.practice=false;h.renderProbe=true;yes(!h.tryAdvance());
  h.renderProbe=false;h.game.over=true;yes(!h.tryAdvance());h.game.over=false;
  for(String name:new String[]{"bonus_01","level-36_boss6","level-37","intro5"}){
   h.open(Arrays.asList(h.order).indexOf(name));yes(!h.tryAdvance());
  }
  h.open(Arrays.asList(h.order).indexOf("level-03")); h.game.lives=1;
  h.game.die();yes(!h.tryAdvance());ticks(h.game,300);yes(h.game.over&&!h.tryAdvance());
 }
 public static void main(String[] a)throws Exception {
  automaticOrdinary();keepRealTutorial("level-03","intro5","level-04");keepRealTutorial("level-20","intro13","level-21");optionalBonus();exclusions();
  System.out.println("SIS_STATE6_HANDOFF_L21_L22_L03_INTRO5_L04_L20_INTRO13_L21_PASS");
 }
}
