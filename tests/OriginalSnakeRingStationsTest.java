package io.monazite.snakes;
final class OriginalSnakeRingStationsTest {
  static void eq(float a,float b){if(Math.abs(a-b)>1e-5f)throw new AssertionError(a+" != "+b);}
  public static void main(String[] args) {
    for(float span:new float[]{1f,.99994f,1.25f}) {
      for(float fraction:new float[]{.01f,.25f,.49f,.5f,.625f,.9f,1f}) {
        float current=span*fraction;
        float interval=OriginalSnakeRingStations.interval(current,fraction,true,true);
        float first=OriginalSnakeRingStations.firstDistance(interval,fraction,true,true);
        eq(interval,span/4f);
        eq((current-first)/(span/4f), (float)Math.floor(fraction*4f-1e-6f));
      }
      eq(OriginalSnakeRingStations.interval(span,.6f,false,true),span/4f);
      eq(OriginalSnakeRingStations.firstDistance(span/4f,.6f,false,true),span/4f);
    }
    eq(OriginalSnakeRingStations.interval(.77f,.93f,true,false),.25f);
    System.out.println("Native quarter-ring stations preserve the fixed prior quarter lattice.");
  }
}
