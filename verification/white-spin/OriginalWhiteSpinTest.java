package io.monazite.snakes;

import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.util.Random;

final class OriginalWhiteSpinTest {
  static void yes(boolean b){if(!b)throw new AssertionError();}
  static void near(float a,float b){if(Math.abs(a-b)>.001f)throw new AssertionError(a+" "+b);}
  static Game level(String name)throws Exception{
    try(InputStream a=Files.newInputStream(Paths.get("assets/maps",name));
        InputStream b=Files.newInputStream(Paths.get("assets/original",name+".lsc"))){
      Game g=new Game(a,b,name,s->{},new Random(1));
      g.enableOriginalWhitePreview(name);
      return g;
    }
  }
  static Game.WhiteDraw find(Game g,int x,int z,int face,int type) {
    int cell=g.idx(x,z,face);
    for(Game.WhiteDraw d:g.whiteDrawSnapshot())if(d.cell==cell&&d.type==type)return d;
    return null;
  }
  static void tick(Game g){g.frac=0;g.currentQ=g.targetQ=2048;g.stepRound(.046874f,0,false);}
  static float[] pose(float x,float y,float z,int angle,int face) {
    float[] v=new float[3];
    OriginalEnergyPose.rotate(x,y,z,1,OriginalIntro.trig(angle,true)/4096f,
      OriginalIntro.trig(angle,false)/4096f,v);
    v[1]=RuntimeCamera.faceNormal(face)*OriginalWhitePlatePose.localY(v[1],face);
    return v;
  }
  static void shape()throws Exception {
    Path path=Paths.get("assets/original/trigger_pickup.bix");
    ByteBuffer b=ByteBuffer.wrap(Files.readAllBytes(path)).order(ByteOrder.LITTLE_ENDIAN);
    b.getInt();yes(b.getInt()==1&&b.getInt()==8);
    float minY0=9,maxY0=-9,minY90=9,maxY90=-9,maxZ90=0;
    for(int i=0;i<8;i++){
      float x=b.getFloat(),y=b.getFloat(),z=b.getFloat();
      float[] front=pose(x,y,z,1024,1),back=pose(x,y,z,1024,0),flat=pose(x,y,z,0,1);
      near(front[0],back[0]);near(front[2],back[2]);near(front[1]-back[1],1);
      near(flat[1]-.5f,y);near(front[0],x);near(front[1]-.5f,-z);near(front[2],y);
      minY0=Math.min(minY0,flat[1]);maxY0=Math.max(maxY0,flat[1]);
      minY90=Math.min(minY90,front[1]);maxY90=Math.max(maxY90,front[1]);
      maxZ90=Math.max(maxZ90,Math.abs(front[2]));
    }
    yes(b.getInt()==12);
    near(maxY0-minY0,.096465f);near(maxY90-minY90,.7f);near(maxZ90,.0482325f);
  }
  static void openingPauseAndMultiple()throws Exception {
    Game g=level("bonus_01");g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
    yes(g.wait&&g.runtimeCamera.opening()&&g.whiteDrawSnapshot().length==0);
    float time=g.time;int head=g.head;
    tick(g);
    Game.WhiteDraw first=find(g,25,4,1,0x19000);yes(first!=null&&first.angleQ12==128&&first.scaleQ12==512);
    tick(g);
    Game.WhiteDraw next=find(g,24,4,1,0x19000);
    Game.WhiteDraw advanced=find(g,25,4,1,0x19000);
    yes(next!=null&&next.angleQ12==128&&advanced.angleQ12==256&&first.angleQ12==128);
    for(int i=0;i<20;i++)g.advanceVisual(.016f);
    yes(find(g,25,4,1,0x19000).angleQ12==256&&g.time==time&&g.head==head);
    long[] now={0};
    OriginalWorldClock clock=new OriginalWorldClock(()->now[0]);
    long token=clock.resume();clock.pause();now[0]+=1_500_000_000L;
    yes(!clock.dispatch(token,()->tick(g)));
    yes(find(g,25,4,1,0x19000).angleQ12==256);
    long restart=clock.resume();now[0]+=OriginalWorldClock.PERIOD_NS;
    yes(clock.dispatch(restart,()->tick(g)));
    yes(find(g,25,4,1,0x19000).angleQ12==384&&g.time==time&&g.head==head);
  }
  static void singleSwitch()throws Exception {
    Game g=level("level-25");g.wait=false;g.launching=false;
    Game.Rule pre=null;for(Game.Rule r:g.rules)if(r.id==109)pre=r;
    yes(pre!=null);g.fire(pre,0);
    Game.WhiteDraw plate=find(g,31,23,0,0x1a000);yes(plate!=null&&plate.angleQ12==128);
    tick(g);yes(find(g,31,23,0,0x1a000).angleQ12==256);
    g.head=g.idx(30,23,0);g.body[0]=g.head;g.heading=0;g.move();
    yes(find(g,31,23,0,0x1a000)==null);
  }
  public static void main(String[]args)throws Exception{
    shape();openingPauseAndMultiple();singleSwitch();
    OriginalWhiteActivationTest.bonusWhole(26,-1);OriginalWhiteActivationTest.bonusWhole(21,1);
    System.out.println("SIS_WHITE_ROTATION_BIX_B01_OPEN_PAUSE_L25_INTERACTION_PASS");
  }
}
