package io.monazite.snakes;
import java.nio.file.Path;

final class MirroredTurnPlayTest {
  static void need(boolean v,String why){if(!v)throw new AssertionError(why);}
  static Game game(String name)throws Exception{
    return OriginalTurnRouteTraceTest.load(Path.of("assets"),name);
  }
  static TouchControls.Action action(GameViewport p,float u,float v,int dirs) {
    float rawX=p.left+p.width*u*p.unit,rawY=p.top+(p.height-108)*v*p.unit;
    return TouchControls.gesture(p.x(rawX),p.y(rawY),p.width,p.height,p.height-108,dirs,false);
  }
  static int d(TouchControls.Action a){return a==TouchControls.Action.LEFT?1:a==TouchControls.Action.RIGHT?-1:0;}
  static void checkView(int w,int h,int l,int t,int r,int b) {
    GameViewport p=GameViewport.create(w,h,l,t,r,b);
    for(int dirs:new int[]{4,6})
      for(float x:new float[]{.03f,.17f,.34f,.40f,.419f})
        for(float y:new float[]{.241f,.46f,.62f,.799f}){
          need(d(action(p,x,y,dirs))==1&&d(action(p,1-x,y,dirs))==-1,"mirrored gameplay hit");
        }
    need(action(p,.17f,.81f,4)==TouchControls.Action.SLOW&&action(p,.83f,.81f,4)==TouchControls.Action.BOOST,"no steering leaked into speed band");
    need(action(p,.17f,.15f,4)==TouchControls.Action.LOOK_LEFT&&action(p,.83f,.15f,4)==TouchControls.Action.LOOK_RIGHT,"look band independent");
    need(action(p,.17f,1.001f,4)==null&&action(p,.83f,1.001f,4)==null,"lower HUD treated as playfield");
    for(float outside:new float[]{-.001f,1.001f})need(action(p,outside,.46f,4)==null,"unsafe x accepted");
    float px=GameViewport.pauseLeft(p.width)+GameViewport.PAUSE_WIDTH*.5f;
    float py=GameViewport.pauseTop(p.height)+GameViewport.PAUSE_HEIGHT*.5f;
    need(TouchControls.gesture(px,py,p.width,p.height,p.height-108,4,false)==null,"pause also steers");
  }
  static int target(Game g,int p,int h,int prior){return g.edgeMode()?g.edgeProjectedNext(p,h,prior):g.next(p,h);}
  static boolean usable(Game g,int p,int face){return g.onMap(p)&&g.face(p)==face&&!g.wall(p)&&!g.gap(p);}
  static void setup(Game g,int p,int h){
    OriginalTurnRouteTraceTest.setup(g,p,h);
    g.drops.clear();g.foes.clear();g.launching=false;g.invulnerable=3;g.clearTurns();
  }
  static int find(Game g,int f,int h,boolean fast){
    for(int z=2;z<g.n-2;z++)for(int x=2;x<g.n-2;x++){
      int p=g.idx(x,z,f), lp=target(g,p,TouchControls.worldHeading(h,1,f,g.dirs),h),
          rp=target(g,p,TouchControls.worldHeading(h,-1,f,g.dirs),h);
      if(!usable(g,p,f)||!usable(g,lp,f)||!usable(g,rp,f))continue;
      if(fast&&(!usable(g,target(g,lp,h,TouchControls.worldHeading(h,1,f,g.dirs)),f)
              ||!usable(g,target(g,rp,h,TouchControls.worldHeading(h,-1,f,g.dirs)),f)))continue;
      return p;
    }
    return -1;
  }
  static void mirroredWorld(String name,int f)throws Exception{
    Game init=game(name);int cases=0;
    for(int h=0;h<init.dirs;h++){
      int p=find(init,f,h,true);
      if(p<0)continue;
      for(int a:new int[]{1,-1}){
        Game g=game(name);setup(g,p,h);
        int h1=TouchControls.worldHeading(h,a,f,g.dirs),q=target(g,p,h1,h);
        // Single DOWN, simulated time holding then UP by ownership retention. Android is not replayed.
        g.turn(a,11);
        need(g.queue==a&&g.queueOwner==11,"DOWN lost");
        // 120ms virtual hold: callbacks consume the same queued token at most once.
        // No touch UP hook mutates turns in Main; apply actual Game.worldTick here.
        g.frac=.85f;g.currentQ=4096;g.targetQ=4096;
        for(int ms=46;ms<=120;ms+=47)g.worldTick(.046874f);
        need(g.head==q&&g.lastTurnHeading==h1&&g.turnEvents==1&&g.queue==0,"single turn");
        // Opposite finger in slot 2; its UP must not remove the already queued action.
        g=game(name);setup(g,p,h);
        g.turn(a,11);g.turn(-a,29);
        need(g.queueOwner==11&&g.secondOwner==29,"owners");
        g.move();need(g.head==q&&g.queue==-a&&g.queueOwner==29,"fast first");
        g.move();need(g.head==target(g,q,h,h1)&&g.heading==h&&g.turnEvents==2,"fast opposite or second pointer");
        g=game(name);setup(g,p,h);
        g.turn(a,11);g.turn(-a,29);g.turn(a,37);
        need(g.queueOwner==11&&g.secondOwner==37&&g.second==a,"two-slot replacement differs by sign");
        g.cancelTouchTurns();need(g.queue==0&&g.second==0,"cancel left/right leak");
        g.turn(a,11);g.clearTurns();need(g.queue==0&&g.second==0,"pause left/right leak");
        cases++;
      }
    }
    need(cases>=4,"not enough valid layouts "+name+"/"+f);
    System.out.printf("MIRROR_TURN_WORLD_PASS %s face%d %d next-cell checks%n",name,f,cases);
  }
  static void wallContrast(String name,int f)throws Exception{
    Game ref=game(name);
    int leftOnly=0,rightOnly=0, provenLeft=0,provenRight=0;
    for(int z=2;z<ref.n-2;z++)for(int x=2;x<ref.n-2;x++)for(int h=0;h<ref.dirs;h++){
      int p=ref.idx(x,z,f);if(!usable(ref,p,f))continue;
      int lh=TouchControls.worldHeading(h,1,f,ref.dirs),rh=TouchControls.worldHeading(h,-1,f,ref.dirs);
      int lp=target(ref,p,lh,h),rp=target(ref,p,rh,h);
      boolean L=ref.solid(lp)&&usable(ref,rp,f),R=ref.solid(rp)&&usable(ref,lp,f);
      if(!L&&!R)continue;
      if(L)leftOnly++;else rightOnly++;
      if(L&&provenLeft>0||R&&provenRight>0)continue;
      int expectedWall=L?lp:rp,selected=L?lh:rh;
      Game g=game(name);setup(g,p,h);g.turn(L?1:-1,41);g.move();
      need(g.turnEvents==1&&g.lastTurnHeading==selected&&g.head!=expectedWall,
          "wall route not distinguished from lost turn");
      if(L)provenLeft++;else provenRight++;
      System.out.printf("WALL_NOT_LOST %s face%d at%d,%d from%d request=%s appliedHeading=%d finalHeading=%d%n",
          name,f,x,z,h,L?"L":"R",g.lastTurnHeading,g.heading);
    }
    System.out.printf("STATIC_ASYMMETRIC_WALL_COUNTS %s f%d leftOnly=%d rightOnly=%d%n",name,f,leftOnly,rightOnly);
  }
  public static void main(String[] args)throws Exception{
    checkView(918,2048,0,45,0,38);checkView(360,640,0,24,0,26);
    checkView(2048,918,44,15,30,21);
    mirroredWorld("level-03",1);mirroredWorld("level-20",0);mirroredWorld("level-20",1);
   wallCases();
    for(int sign:new int[]{1,-1})forced(sign);
  }
  static void forced(int sign)throws Exception{
    Game hole=game("level-27");int from=-1,heading=-1;
    for(int h=0;h<hole.dirs&&from<0;h++)for(int z=0;z<hole.n&&from<0;z++)for(int x=0;x<hole.n&&from<0;x++){
      int q=hole.idx(x,z,1);
      if(!hole.gap(q)&&!hole.wall(q)&&hole.gap(hole.next(q,h))){from=q;heading=h;}
    }
    need(from>=0,"hole fixture unavailable");setup(hole,from,heading);
    hole.move();need(hole.gap(hole.head)&&hole.face(hole.head)==1,"hole arrival");
    hole.turn(sign,11);hole.move();
    need(hole.face(hole.head)==0&&hole.turnEvents==0&&hole.forcedTurnEvents==1
        &&hole.lastTurnSuppression==Game.TURN_HOLE&&hole.queue==0,"same-cell flip had a one-sided exception");
    Game edge=game("level-20");int ep=-1,ed=-1;
    for(int h=0;h<edge.dirs&&ep<0;h++)for(int z=-1;z<=edge.n&&ep<0;z++)for(int x=-1;x<=edge.n&&ep<0;x++){
      int q=edge.coordinate(x,z,1);
      if(edge.onMap(q))continue;
      int v=edge.edgeProjectedNext(q,h,h);
      if(edge.face(v)==0&&!edge.wall(v)){ep=q;ed=h;}
    }
    need(ep>=0,"edge fixture unavailable");setup(edge,ep,ed);
    edge.turn(sign,11);edge.move();
    need(edge.face(edge.head)==0&&edge.turnEvents==0&&edge.forcedTurnEvents==1
        &&edge.lastTurnSuppression==Game.TURN_OUTSIDE&&edge.queue==0,"apron flip had a one-sided exception");
    System.out.printf("FORCED_TURN_SYMMETRY_L27_L20 sign=%d%n",sign);
  }
  private static void wallCases()throws Exception{
    wallContrast("level-03",1); wallContrast("level-20",0); wallContrast("level-20",1);
  }
}
