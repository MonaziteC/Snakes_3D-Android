package io.monazite.snakes;
final class MultiplierReadoutTest {
  static void check(boolean v){if(!v)throw new AssertionError();}
  public static void main(String[] args){
    for(int n:new int[]{1,10,99,217,9999,Integer.MAX_VALUE}){
      String value=MultiplierReadout.value(n);
      check(Integer.parseInt(value)==n);
      float size=MultiplierReadout.scale(value.length(),PlayScorePlacement.MULTI_W);
      check(size>0&&size<=1&&MultiplierReadout.sourceWidth(value.length())*size<=PlayScorePlacement.MULTI_W+.001f);
    }
    System.out.println("MULTIPLIER_VECTOR_WIDTH_AND_VALUE_PASS");
  }
}
