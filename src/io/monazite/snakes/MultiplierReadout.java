package io.monazite.snakes;
final class MultiplierReadout {
  static final int PREFIX=10;
  static String value(int n){return Integer.toString(Math.max(0,n));}
  static float sourceWidth(int digits){return PREFIX+digits*15f;}
  static float scale(int digits,float width){return Math.min(1,width/sourceWidth(digits));}
  private MultiplierReadout(){}
}
