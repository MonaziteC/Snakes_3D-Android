package io.monazite.snakes;

import java.nio.*;
import java.nio.file.*;

final class OriginalWhitePlateSnapshotTest {
  static void yes(boolean b){if(!b)throw new AssertionError();}
  static Game.WhiteDraw at(Game.WhiteDraw[] a,int cell,int type) {
    Game.WhiteDraw result=null;
    for(Game.WhiteDraw i:a)if(i!=null&&i.cell==cell&&i.type==type){yes(result==null);result=i;}
    return result;
  }
  public static void main(String[] args)throws Exception{
    yes(OriginalWhitePlatePose.chartZAxis(0)==-1&&OriginalWhitePlatePose.chartZAxis(1)==1);
    yes(OriginalWhitePlatePose.HEIGHT==.5f);
    yes(OriginalWhitePlatePose.modelScale(512)==.0625f);
    yes(OriginalWhitePlatePose.modelScale(4096)==.5f);
    int[] colors={0xddf,0xbbf,0x99f,0x77f,0x55d,0x33b,0x119,0x008};
    for(int i=0;i<8;i++)yes(OriginalWhitePlatePose.pathTint(i)==colors[i]);
    yes(OriginalWhitePlatePose.rgb24(0x0f0)==0x00ff00);
    Path p=Paths.get(System.getProperty("snakes.assets","assets"),"original","trigger_pickup.bix");
    ByteBuffer b=ByteBuffer.wrap(Files.readAllBytes(p)).order(ByteOrder.LITTLE_ENDIAN);
    b.getInt();yes(b.getInt()==1&&b.getInt()==8);
    float maxY=0,maxZ=0;
    for(int i=0;i<8;i++){b.getFloat();maxY=Math.max(maxY,Math.abs(b.getFloat()));maxZ=Math.max(maxZ,Math.abs(b.getFloat()));}
    yes(Math.abs(maxY-.0482325f)<.00001f&&Math.abs(maxZ-.35f)<.00001f);
    yes(b.getInt()==12);
    Game g=SharedWhiteSlotInteractionTest.game("bonus_01");
    yes(g.whiteDrawSnapshot()==null);
    SharedWhiteSlotExperiment live=new SharedWhiteSlotExperiment(g);
    g.setPickupObserverForTest(live);
    yes(g.whiteDrawSnapshot().length==0);
    SharedWhiteSlotInteractionTest.quietWorld(g);
    Game.WhiteDraw first=at(g.whiteDrawSnapshot(),g.idx(25,4,1),0x19000);
    g.whiteDrawSnapshot()[0]=null;
    yes(first!=null&&first.scaleQ12==512);
    yes(first.rgb444==0xbbf); // initial native duplicate history entry
    SharedWhiteSlotInteractionTest.quietWorld(g);
    yes(at(g.whiteDrawSnapshot(),g.idx(24,4,1),0x19000)!=null);
    yes(first.scaleQ12==512); // renderer gets copied data, not a rewriting view
    SharedWhiteSlotInteractionTest.place(g,26,1,4);g.heading=2;g.move();
    for(Game.WhiteDraw slot:g.whiteDrawSnapshot())yes(slot.generation!=first.generation);
    yes(live.removed.size()==1&&!live.release(live.removed.get(0),false));
    Game l25=SharedWhiteSlotInteractionTest.game("level-25");
    Game.Rule white=SharedWhiteSlotInteractionTest.rule(l25,304);
    SharedWhiteSlotExperiment sw=new SharedWhiteSlotExperiment(l25,r->r==white);
    l25.setPickupObserverForTest(sw);yes(l25.whiteDrawSnapshot().length==0);
    l25.fire(SharedWhiteSlotInteractionTest.rule(l25,109),0);
    Game.WhiteDraw[] drawn=l25.whiteDrawSnapshot();
    yes(drawn.length==1&&drawn[0].type==0x1a000&&drawn[0].rgb444==0x0f0);
    yes(drawn[0].cell==l25.idx(31,23,0)&&l25.nativeWhiteSwitch(white));
    System.out.println("SIS_WHITE_PLATE_POSE_SNAPSHOT_PASS");
  }
}
