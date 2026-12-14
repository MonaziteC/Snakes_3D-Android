package io.monazite.snakes;
import java.nio.*;
import java.nio.file.*;

final class OriginalWhiteGeometryTest {
  static void yes(boolean b){if(!b)throw new AssertionError();}
  public static void main(String[] args)throws Exception {
    yes(OriginalWhitePlatePose.localY(.125f,0)==.375f&&OriginalWhitePlatePose.localY(.125f,1)==.625f);
    yes(OriginalWhitePlatePose.HEIGHT==.5f);
    yes(OriginalWhitePlatePose.modelScale(512)==.0625f&&OriginalWhitePlatePose.modelScale(4096)==.5f);
    int[] colors={0xddf,0xbbf,0x99f,0x77f,0x55d,0x33b,0x119,0x008};
    for(int i=0;i<8;i++)yes(OriginalWhitePlatePose.pathTint(i)==colors[i]);
    ByteBuffer b=ByteBuffer.wrap(Files.readAllBytes(Paths.get("assets/original/trigger_pickup.bix"))).order(ByteOrder.LITTLE_ENDIAN);
    b.getInt();yes(b.getInt()==1&&b.getInt()==8);
    float maxY=0,maxZ=0;
    for(int i=0;i<8;i++){b.getFloat();maxY=Math.max(maxY,Math.abs(b.getFloat()));maxZ=Math.max(maxZ,Math.abs(b.getFloat()));}
    yes(Math.abs(maxY-.0482325f)<.00001f&&Math.abs(maxZ-.35f)<.00001f&&b.getInt()==12);
    Game g=null;
    String curved=null;
    for(String level:new String[]{"level-15","level-17","level-20","level-27","level-25"}) {
      Game candidate=OriginalWhiteActivationTest.game(level);
      if(candidate.rawMode==7){g=candidate;curved=level;break;}
    }
    yes(g!=null);
    RuntimeCamera camera=new RuntimeCamera(g,g.levelCamera,0);
    camera.beginGeometryAt(g.n/2f+2,2);
    camera.beginCell(0,0);
    float[] ground=new float[3],front=new float[3],back=new float[3];
    camera.world(g,0,0,0,ground);
    camera.world(g,0,OriginalWhitePlatePose.HEIGHT,.35f*.5f,front);
    camera.world(g,0,-OriginalWhitePlatePose.HEIGHT,.35f*.5f,back);
    camera.endCell();
    // Native +Z is shared by both faces; the face transform only moves their pivots.
    for(int i=0;i<2;i++)yes(Math.abs((front[i]+back[i])*.5f-ground[i])<.001f);
    yes(front[2]>ground[2]&&Math.abs(front[2]-back[2])<.001f);
    System.out.println("SIS_WHITE_NATIVE_BIX_TWO_FACE_CURVE_PASS "+curved);
  }
}
