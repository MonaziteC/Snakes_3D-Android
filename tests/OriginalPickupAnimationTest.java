package io.monazite.snakes;

import java.util.Arrays;

public final class OriginalPickupAnimationTest {
  public static void main(String[] args) {
    int[] spawn={0,512,1024,1536,2048,2560,3072,3584,4096,4096};
    for(int i=0;i<spawn.length;i++)assert OriginalPickupAnimation.spawnScale(i)==spawn[i];
    int tri=0;
    assert OriginalPickupAnimation.pivotComponent(tri,0)==0;
    assert OriginalPickupAnimation.pivotComponent(tri,1)==682;
    assert OriginalPickupAnimation.pivotComponent(tri,2)==2047;
    OriginalPickupAnimation.Fragment f=new OriginalPickupAnimation.Fragment(4096);
    for(int j=0;j<24;j++)for(int k=0;k<3;k++){
      int idx=3*PickupMesh.FACES[j*3+k];
      assert Arrays.equals(f.localVertex(j,k),Arrays.copyOfRange(PickupMesh.VERTICES,idx,idx+3));
    }
    for(int i=1;i<=16;i++){
      f.advance();
      assert f.visible() && f.count()==i && f.angle()==128*i;
      assert f.scale()==4096-512*Math.max(0,i-8);
      if(i==8)assert Arrays.equals(f.localVertex(0,0),new int[]{342,-5114,-17400});
    }
    f.advance();
    assert !f.visible() && f.count()==16 && f.angle()==2176;
    f.advance();
    assert f.angle()==2176 : "hidden records no longer advance";
    System.out.println("CPickup: eight scale updates; 24 triangles and staged seventeen-update native fragment lifecycle.");
  }
}
