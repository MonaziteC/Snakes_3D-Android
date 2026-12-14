package io.monazite.snakes;
import java.util.Arrays;
final class OriginalDeathLifeLayoutTest {
  static void expect(int phase,int tick,int after,int... want) {
    int[] xy=new int[6];
    int n=OriginalDeathLifeLayout.centers(phase,tick,after,240,320,xy);
    if(n!=want.length/2||!Arrays.equals(Arrays.copyOf(xy,2*n),want))
      throw new AssertionError(phase+":"+tick+":"+after+" "+Arrays.toString(xy));
  }
  public static void main(String[] args) {
    expect(1,0,2);
    expect(2,0,0,120,284);
    expect(2,15,1,76,284,164,284);
    expect(2,0,2,63,284,120,284,177,284);
    expect(3,0,2,63,284,120,284,177,284);
    expect(3,8,2,69,284,142,284,148,222);
    expect(3,15,1,117,284,122,167);
    expect(4,0,2,120,160);
    expect(5,0,2);
    if(OriginalDeathLifeLayout.centers(3,0,3,240,320,new int[6])!=-1) throw new AssertionError();
    System.out.println("Native death life sprite position fixtures passed");
  }
}
