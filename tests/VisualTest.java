package io.monazite.snakes;
class VisualTest {
 public static void main(String[] args) {
  assert VisualMotion.frame(1,10,false)==9;
  assert VisualMotion.frame(2,10,false)==9;
  assert VisualMotion.nextFrame(9,10,false)==9;
  assert VisualMotion.frame(1,10,true)==0;
  assert VisualMotion.nextFrame(9,10,true)==0;
  assert VisualMotion.frame(-.1f,10,true)>=0;
  assert VisualMotion.flipAngle(0)==0;
  assert Math.abs(VisualMotion.flipAngle(.45f)-Math.PI)<1e-6;
  assert Math.abs(VisualMotion.flipAngle(.225f)-Math.PI/2)<1e-6;
  assert VisualMotion.noticeAlpha(0)==0&&VisualMotion.noticeAlpha(1.25f)==0;
  assert VisualMotion.noticeAlpha(.5f)==1;
  float one=VisualMotion.approach(0,1,.2f,12),two=VisualMotion.approach(VisualMotion.approach(0,1,.1f,12),1,.1f,12);
  assert Math.abs(one-two)<1e-6;
  float a=VisualMotion.angle((float)Math.PI-.01f,-(float)Math.PI+.01f,.1f,15);
  assert a>3.13f&&a<3.17f;
  System.out.println("VisualMotion: one-shot/loop frame bounds, wrap, flip, notice, rate independence and shortest angle OK");
 }
}
