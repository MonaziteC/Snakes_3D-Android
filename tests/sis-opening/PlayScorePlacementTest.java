package io.monazite.snakes;
final class PlayScorePlacementTest {
  static void check(boolean v){if(!v)throw new AssertionError();}
  static void sample(int w,int h,int l,int t,int r,int b){
    GameViewport vp=GameViewport.create(w,h,l,t,r,b);
    OpeningHudPlacement p=new OpeningHudPlacement(vp.width,vp.height);
    PlayScorePlacement box=new PlayScorePlacement(vp.width,p.playBarY+p.barHeight());
    check(box.digitsX>=0&&box.multiX+PlayScorePlacement.MULTI_W*.5f<=vp.width);
    check(box.top>p.playBarY+p.barHeight()&&box.top+20<vp.height-108);
    check(vp.top+box.top*vp.unit>t&&vp.left+box.digitsX*vp.unit>l);
    check(box.multiX-box.digitsX>7*PlayScorePlacement.DIGIT_W);
  }
  public static void main(String[] args){
    sample(918,2048,0,45,0,38);sample(360,640,0,24,0,26);
    sample(1600,2560,12,0,32,40);sample(2048,918,44,15,30,21);
    System.out.println("SAFE_PLAY_SCORE_GROUP_PASS");
  }
}
