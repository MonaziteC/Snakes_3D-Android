package io.monazite.snakes;

import java.util.Arrays;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;

public final class OriginalPickupAnimationTest {
  public static void main(String[] args) throws Exception {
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
    try(InputStream m=Files.newInputStream(Paths.get("assets/maps/level-01"));InputStream l=Files.newInputStream(Paths.get("assets/original/level-01.lsc"))){
      Game g=new Game(m,l,"level-01",id->{});
      assert g.wait;
      Game.Rule plain=null,huge=null;
      for(Game.Rule rule:g.rules)if(rule.on&&g.scriptedEnergy(rule)){
        if(g.style[rule.point]==0)plain=rule;else huge=rule;
      }
      assert plain!=null&&huge!=null : "original scripted level01 has both energy types";
      assert plain.pickupSpawnUpdates==1&&huge.pickupSpawnUpdates==1;
      int head=g.head,ticks=g.ticks;
      float half=.501f/Game.HZ;
      g.advance(half);
      assert huge.pickupSpawnUpdates==1 : "don't advance on a half update";
      g.advance(half);
      assert huge.pickupSpawnUpdates==2 && plain.pickupSpawnUpdates==2;
      g.activate(plain,0);
      assert plain.pickupSpawnUpdates==2 : "do not restart a live pickup";
      g.advance(6.01f/Game.HZ);
      assert huge.pickupSpawnUpdates==8&&plain.pickupSpawnUpdates==8;
      assert g.head==head&&g.ticks==ticks;
      plain.on=false;
      g.activate(plain,0);
      assert plain.pickupSpawnUpdates==1&&huge.pickupSpawnUpdates==8;
    }
    System.out.println("CPickup: exact spawn scale, waiting clock, rearm, and native fragment lifecycle.");
  }
}
