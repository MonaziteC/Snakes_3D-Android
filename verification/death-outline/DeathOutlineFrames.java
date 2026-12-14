package io.monazite.snakes;
import java.io.*;
import java.nio.file.*;
import java.util.*;

final class DeathOutlineFrames {
  static final float ROUND=.046874f;
  static Main host;
  static Scene scene;
  static boolean patched;
  static Path output;
  static void need(boolean b,String s){if(!b)throw new AssertionError(s);}
  static Game load(String name)throws Exception{
    host.begin(Arrays.asList(host.order).indexOf(name),false,true);
    Game g=host.game;
    g.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(Paths.get("assets/original",name+".dat")));
    g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
    return g;
  }
  static void draw(String n,boolean wire)throws Exception{
    scene.onDrawFrame(null);
    need((scene.lineCount>0)==wire,n+" expected outline="+wire+" got "+scene.lineCount);
    if(n.isEmpty())return;
    try(DataOutputStream o=new DataOutputStream(Files.newOutputStream(output.resolve(n+".bin")))){
      o.writeInt(scene.count);o.writeInt(scene.lineCount);o.writeInt(scene.ribCount);
      o.writeInt(scene.worldBeforeSnake);o.writeInt(scene.original.chain.camera.mode==0?2:1);
      for(float f:scene.vp)o.writeFloat(f);for(float f:scene.view)o.writeFloat(f);
      for(int i=0;i<scene.count;i++)o.writeFloat(scene.data[i]);
      for(int i=0;i<scene.lineCount;i++)o.writeFloat(scene.lines[i]);
      for(int i=0;i<scene.ribCount;i++)o.writeFloat(scene.ribData[i]);
    }
  }
  static void tick(Game g){g.stepRound(ROUND,0,true);}
  static void kill(Game g,String level,int lives)throws Exception{
    int x=level.equals("level-01")?4:2,z=level.equals("level-01")?16:4;
    g.head=g.body[0]=g.idx(x,z,1);g.length=g.goal=1;g.heading=0;g.angle=0;g.units=4;
    g.launchingGrowth=g.fill=g.launching=g.wait=false;g.shield=g.invulnerable=0;
    g.frac=.875f;g.currentQ=g.targetQ=4096;g.lives=lives;
    need(g.solid(g.next(g.head,0)),"real hard wall");tick(g);
    need(g.dying()&&g.respawn==null&&g.lives==lives,"contact must be an actual lethal hit");
  }
  static Game toPhase1(String level,int lives,boolean capture)throws Exception{
    Game g=load(level);
    if(capture)draw(level+"-opening",true);
    for(int t=0;t<133;t++)tick(g);
    need(!g.wait&&!g.runtimeCamera.opening(),"ordinary play");
    if(capture)draw(level+"-play",false);
    kill(g,level,lives);
    if(capture)draw(level+"-shrink",false);
    tick(g);
    if(capture)draw(level+"-explode",false);
    for(int i=1;i<42;i++)tick(g);
    need(g.respawn!=null&&g.respawn.state==10&&g.respawn.phase==0,"canonical debit");
    if(capture)draw(level+"-phase0",false);
    for(int t=0;t<16;t++)tick(g);
    need(g.respawn.phase==1&&g.respawn.tickInPhase==0,"phase1 start");
    return g;
  }
  static void checkDeath(String level,int lives)throws Exception{
    Game g=toPhase1(level,lives,true);
    int[] mat=g.runtimeCamera.chain.final48.clone();
    int yaw=g.runtimeCamera.chain.camera.view.f1b4;
    host.screen=Main.PAUSE;draw("",false);draw("",false);
    host.screen=Main.PLAY;host.running=false;draw("",false);
    host.running=true;
    draw(level+"-first-phase1",false);
    draw(level+"-next-phase1",patched);
    need(Arrays.equals(mat,g.runtimeCamera.chain.final48)&&g.respawn.tickInPhase==0,"a draw advanced death camera or world");
    host.screen=Main.PAUSE;
    draw(level+"-pause-after",patched);
    need(g.respawn.tickInPhase==0,"pause advanced native stage");
    host.screen=Main.PLAY;
    for(int t=0;t<16;t++)tick(g);
    need(g.respawn.phase==2&&g.runtimeCamera.chain.camera.view.f1b4==((yaw+16*17)&4095),"fixed-cadence death camera lost");
    draw(level+"-phase2",patched);
    for(int t=0;t<64;t++)tick(g);
    if(lives==1) {
      need(g.over&&g.lives==0&&g.respawn==null,"last life must end without spawning");
      host.screen=Main.OVER;draw(level+"-terminal",patched);
      drawAfterReload();
    }else{
      need(g.respawn!=null&&g.respawn.state==3,"state3 between death and next intro");
      draw(level+"-state3",patched);
      for(int t=0;t<5;t++)tick(g);
      need(g.runtimeCamera.opening()&&g.wait,"real respawn opening initialized");
      draw(level+"-respawn-opening",true);
      for(int i=0;i<133;i++)tick(g);
      need(!g.wait&&g.respawn==null&&g.time==g.limit,"automatic new active round");
      draw(level+"-after-respawn",false);
    }
  }
  static void drawAfterReload()throws Exception{
    Game n=load("level-01");
    for(int t=0;t<133;t++)tick(n);
    draw("fresh-after-terminal",false);
  }
  static void noPhase1Draw()throws Exception{
    Game g=toPhase1("level-03",3,false);
    for(int t=0;t<16;t++)tick(g);
    need(g.respawn.phase==2,"no P1 buffers");
    draw("skipped-phase1",false);draw("",false);
  }
  static void completion()throws Exception{
    Game g=load("level-01");for(int t=0;t<133;t++)tick(g);
    g.ordinaryCompletionEnabled=true;g.progress=g.target;g.checkCompletion();
    need(g.completionScene!=null,"game enters actual completion");
    for(int t=0;t<249&&!g.completionScene.fieldFilter();t++)tick(g);
    need(g.completionScene.fieldFilter(),"native completion outline");
    draw("ordinary-completion",true);
  }
  public static void main(String[]args)throws Exception{
    patched=args[0].equals("new");output=Paths.get(args[1]);Files.createDirectories(output);
    host=new Main();scene=new Scene(host);scene.onSurfaceChanged(null,918,2048);scene.ribStencil=true;
    checkDeath("level-01",3);checkDeath("level-03",1);noPhase1Draw();completion();
    System.out.println("DEATH_TERRAIN_ACTUAL_DRAW_GATES_PASS "+args[0]);
  }
}
