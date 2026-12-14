package io.monazite.snakes;
import java.io.*;
import java.nio.file.*;
final class RetirementFrames {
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
  static OriginalPickupRetirement.Burst find(Game g,int cell,int type) {
    OriginalPickupRetirement.Burst found=null;
    for(OriginalPickupRetirement.Burst b:g.pickupRetirements.active)if(b.cell==cell&&b.type==type){need(found==null,"duplicate");found=b;}
    need(found!=null,"missing type "+type+" in "+cell);return found;
  }
  static OriginalPickupRetirement.Burst single(Game g,int ruleId,int fromX,int fromZ,int face,int heading,int type) {
    Game.Rule r=rule(g,ruleId);need(r.on,"rule must be live");
    place(g,fromX,fromZ,face,heading);int gt=generic(g),cell=g.routes[r.point][0];g.move();
    need(g.head==cell,"doesn't contact authored pickup");
    need(generic(g)==gt,"generic explosion overlap");
    return find(g,cell,type);
  }
  static void write(Scene s,String tag)throws Exception{
    try(DataOutputStream out=new DataOutputStream(Files.newOutputStream(Paths.get("build/frames",tag+".bin")))){
      out.writeInt(s.count);out.writeInt(s.lineCount);out.writeInt(s.ribCount);
      out.writeInt(s.worldBeforeSnake);out.writeInt(s.original!=null&&s.original.chain.camera.mode==0?2:1);
      for(float f:s.vp)out.writeFloat(f);for(float f:s.view)out.writeFloat(f);
      for(int i=0;i<s.count;i++)out.writeFloat(s.data[i]);for(int i=0;i<s.lineCount;i++)out.writeFloat(s.lines[i]);
      for(int i=0;i<s.ribCount;i++)out.writeFloat(s.ribData[i]);
    }
  }
  static void frames(Game g,OriginalPickupRetirement.Burst b,String tag,int rgb)throws Exception{
    need(b.frame==0&&b.rgb444==rgb,tag+" initial frame or actor color");
    g.runtimeCamera.advanceWorldCamera(g,0);Scene s=new Scene(main);s.onSurfaceChanged(null,918,2048);s.ribStencil=true;
    Scene.Mesh model=s.models.get("pickup_explosion");need(model.frames==10&&model.verts==60&&model.face.length==60,tag+" expected BIX");
    main.running=false;for(int j=0;j<2;j++)s.onDrawFrame(null);
    need(b.frame==0,tag+" inactive");
    main.running=true;main.screen=Main.PAUSE;
    s.onDrawFrame(null);need(b.frame==0,tag+" paused");main.screen=Main.PLAY;
    for(int i=0;i<10;i++){
      need(b.frame==i,tag+" contiguous BIX progression");
      s.onDrawFrame(null);
      need(s.submittedBursts.contains(b),tag+" not on display list");
      need(b.frame==i+1,tag+" must advance once");
      if(i==0||i==4||i==9)write(s,tag+"-"+i);
      // 60, 120 Hz cadence, plus uneven display intervals (duplicates coalesce).
      int draws=tag.contains("switch")?5:2+(i%4);
      for(int j=0;j<draws;j++)s.onDrawFrame(null);
      need(b.frame==i+1,tag+" duplicate GL must not advance");
      if(i==4) {
        main.running=false; for(int j=0;j<12;j++)s.onDrawFrame(null); main.running=true;
        need(b.frame==i+1,tag+" paused no advance");
      }
      g.pickupRetirements.worldUpdate();
      if(i==1||i==6)g.pickupRetirements.worldUpdate(); // skipped native request; no BIX catch-up
    }
    need(!g.pickupRetirements.active.contains(b),tag+" expired after frame ten and next request");
    s.onDrawFrame(null);write(s,tag+"-retired");
    System.out.println(tag+" native-ticket BIX frames 1/5/10, RGB444="+Integer.toHexString(rgb));
  }
  static void letterFrames(Game g,OriginalPickupRetirement.Burst b,String tag,int rgb)throws Exception{
    need(b.frame==0&&b.rgb444==rgb,tag+" initial frame or actor color");
    g.runtimeCamera.advanceWorldCamera(g,0);Scene s=new Scene(main);s.onSurfaceChanged(null,918,2048);s.ribStencil=true;
    Scene.Mesh model=s.models.get("pickup_explosion");need(model.frames==10&&model.verts==60&&model.face.length==60,tag+" expected BIX");
    main.running=false;for(int j=0;j<2;j++)s.onDrawFrame(null);
    need(b.frame==0,tag+" inactive");
    main.running=true;main.screen=Main.PAUSE;
    s.onDrawFrame(null);need(b.frame==0,tag+" paused");main.screen=Main.PLAY;
    for(int i=0;i<10;i++){
      need(b.frame==i,tag+" contiguous BIX progression");
      s.onDrawFrame(null);
      need(s.submittedBursts.contains(b),tag+" not on display list");
      if(i==0||i==9)write(s,tag+"-"+i);
    }
    need(!g.pickupRetirements.active.contains(b),tag+" expired by draw exactly after #10");
    s.onDrawFrame(null);write(s,tag+"-retired");
    System.out.println(tag+" ten actual Scene submissions, paused no advance, rgb444="+Integer.toHexString(rgb));
  }
  public static void main(String[] a)throws Exception{
    main=new Main();
    Game g=open("bonus_01");Game.Rule route=rule(g,100);
    place(g,26,4,1,2);int generic=generic(g);
    for(int x=25;x>=22;x--){
      int p=g.idx(x,4,1);int tint=-1;
      for(Game.WhiteDraw w:g.whiteDrawSnapshot())if(w.cell==p)tint=w.rgb444;
      need(tint>=0,"physical B01 plate");
      g.move();need(g.head==p&&generic(g)==generic,"real B01 move with no duplicate");
      OriginalPickupRetirement.Burst b=find(g,p,OriginalWhiteOccupancy.PATH);
      need(b.rgb444==tint&&b.plateGeneration>=0,"freeze dynamic sweep tint");
      if(x==25)frames(g,b,"B01-entry",tint);
      if(x==24)frames(g,b,"B01-middle",tint);
      if(x==23)frames(g,b,"B01-middle2",tint);
      if(x==22)frames(g,b,"B01-end",tint);
    }
    need(g.progress==25&&!route.on&&rule(g,108).on,"B01 score and downstream rule untouched");
    g=open("level-10");Game.Rule shared=rule(g,306), track=rule(g,104);
    g.activate(shared,0);g.activate(track,0);
    for(int k=0;k<9;k++)g.worldTick(.046874f);
    int sharedCell=g.idx(24,7,1);
    for(Game.WhiteDraw w:g.whiteDrawSnapshot())need(w.cell!=sharedCell,"overlap has ordinary owner");
    place(g,25,7,1,g.dirs/2);g.move();need(g.head==sharedCell,"L10 overlap step");
    for(OriginalPickupRetirement.Burst fx:g.pickupRetirements.active)
      need(fx.cell!=sharedCell||fx.type!=OriginalWhiteOccupancy.PATH,"no phantom overlap burst");
    g=open("level-25");g.fire(rule(g,109),0);
    OriginalPickupRetirement.Burst b=single(g,304,30,23,0,0,OriginalWhiteOccupancy.SWITCH);
    need(rule(g,110).on&&rule(g,305).on&&!rule(g,304).on,"L25 untouched switch transition");
    frames(g,b,"L25-switch",0x0f0);
    g=open("level-25");g.fire(rule(g,109),0);
    b=single(g,304,30,23,0,0,OriginalWhiteOccupancy.SWITCH);
    for(int i=0;i<16;i++)g.pickupRetirements.worldUpdate();
    need(g.pickupRetirements.active.contains(b)&&b.frame==0,"sixteen missed world requests without a draw");
    g.pickupRetirements.worldUpdate();need(g.pickupRetirements.active.isEmpty(),"prior age16 terminal update");
    g=open("level-06_boss1");b=single(g,400,25,16,1,0,OriginalPickupRetirement.WORD);
    need((g.letters&1)!=0&&b.pitch==3072,"S collected and actual face pitch");
    letterFrames(g,b,"L06-S",0x8f8);
    g=open("level-01");b=single(g,500,6,16,1,0,OriginalPickupRetirement.NOKIA);
    need(g.nokia==1,"N collected");
    letterFrames(g,b,"L01-N",0xc8f);
    g=open("level-06_boss1");b=single(g,400,25,16,1,0,OriginalPickupRetirement.WORD);
    for(int i=0;i<16;i++)g.pickupRetirements.worldUpdate();
    need(g.pickupRetirements.active.contains(b),"old update<16 still visible");
    g.pickupRetirements.worldUpdate();need(g.pickupRetirements.active.isEmpty(),"17th update fallback");
    System.out.println("CHANNEL_TICKET_PASS");
  }
}
