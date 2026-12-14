package io.monazite.snakes;
import java.io.*;
import java.nio.file.*;
final class ChannelFrames {
  static Main main;
  static void need(boolean x,String tag){if(!x)throw new AssertionError(tag);}
  static Game open(String name)throws Exception{
    int idx=java.util.Arrays.asList(main.order).indexOf(name);main.begin(idx,false,true);
    Game g=main.game;need(g.runtimeCamera!=null,name);
    for(int i=0;i<133;i++)g.stepRound(.046874f,0,true);
    need(!g.runtimeCamera.opening()&&!g.wait,name+" active");
    g.foes.clear();g.drops.clear();
    return g;
  }
  static Game.Rule rule(Game g,int id){for(Game.Rule r:g.rules)if(r.id==id)return r;throw new AssertionError(id);}
  static void place(Game g,int x,int z,int face,int dir){
    g.head=g.idx(x,z,face);g.body[0]=g.head;
    g.length=1;g.goal=1;g.units=5;g.heading=dir;g.angle=g.stepAngle()*dir;g.wait=false;g.frac=1;g.launching=false;
  }
  static int generic(Game g){
    int n=0;for(int i=0;i<g.fxTime.length;i++)if(g.fxTime[i]>0&&g.fxType[i]==0)n++;
    return n;
  }
  static void write(Scene s,String tag)throws Exception{
    try(DataOutputStream out=new DataOutputStream(Files.newOutputStream(Paths.get("build/channel-frames",tag+".bin")))){
      out.writeInt(s.count);out.writeInt(s.lineCount);out.writeInt(s.ribCount);
      out.writeInt(s.worldBeforeSnake);out.writeInt(s.original!=null&&s.original.chain.camera.mode==0?2:1);
      for(float f:s.vp)out.writeFloat(f);for(float f:s.view)out.writeFloat(f);
      for(int i=0;i<s.count;i++)out.writeFloat(s.data[i]);for(int i=0;i<s.lineCount;i++)out.writeFloat(s.lines[i]);
      for(int i=0;i<s.ribCount;i++)out.writeFloat(s.ribData[i]);
    }
  }

  static void sample(Game g,String tag)throws Exception{
    g.runtimeCamera.advanceWorldCamera(g,0);
    Scene s=new Scene(main);s.onSurfaceChanged(null,918,2048);s.ribStencil=true;
    s.onDrawFrame(null);write(s,tag);
    System.out.println(tag+" generic="+generic(g)+" score="+g.score+" progress="+g.progress);
    try {
      Object book=Game.class.getDeclaredField("pickupRetirements").get(g);
      Object list=book.getClass().getDeclaredField("active").get(book);
      need(((java.util.List<?>)list).isEmpty(),"white channel contributed a second burst");
    }catch(NoSuchFieldException old){}
  }
  public static void main(String[] a)throws Exception{
    Files.createDirectories(Paths.get("build/channel-frames"));
    main=new Main();
    Game g=open("bonus_01");Game.Rule route=rule(g,100);
    place(g,26,4,1,2);
    for(int x=25;x>=22;x--){
      int n=generic(g);
      g.move();need(g.head==g.idx(x,4,1)&&generic(g)==n+1,"one original-style route FX "+x);
      sample(g,"B01-"+x);
    }
    need(g.progress==25&&!route.on&&rule(g,108).on,"B01 score and script");
    g=open("level-10");Game.Rule shared=rule(g,306),track=rule(g,104);
    g.activate(shared,0);g.activate(track,0);
    for(int i=0;i<9;i++)g.worldTick(.046874f);
    int cell=g.idx(24,7,1);
    for(Game.WhiteDraw w:g.whiteDrawSnapshot())need(w.cell!=cell,"L10 owner");
    place(g,25,7,1,g.dirs/2);g.move();need(g.head==cell,"L10 shared cell");
    sample(g,"L10-shared");
    g=open("level-25");g.fire(rule(g,109),0);int n=generic(g);
    place(g,30,23,0,0);g.move();
    need(g.head==g.idx(31,23,0)&&generic(g)==n+1,"one L25 original-style switch FX");
    need(rule(g,110).on&&rule(g,305).on&&!rule(g,304).on,"L25 downstream flags");
    sample(g,"L25-switch");
  }
}
