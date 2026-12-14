package io.monazite.snakes;
import java.io.*;import java.nio.file.*;import java.util.*;

final class SisRouteGroundTest {
  static void yes(boolean b,String label){if(!b)throw new AssertionError(label);}
  static Game game(String n)throws Exception {
    try(InputStream m=Files.newInputStream(Paths.get("assets/maps",n));
        InputStream p=Files.newInputStream(Paths.get("assets/original",n+".lsc"))){
      Game g=new Game(m,p,n,s->{},new Random(17));
      g.enableOriginalWhitePreview(n);g.wait=false;g.launching=false;
      g.length=g.goal=1;g.currentQ=g.targetQ=2048;Arrays.fill(g.pools,0);
      g.drops.clear();g.foes.clear();return g;
    }
  }
  static Game.Rule rule(Game g,int id){for(Game.Rule q:g.rules)if(q.id==id)return q;throw new AssertionError(id);}
  static int[] path(Game g,Game.Rule r){return g.routes[r.point];}
  static void world(Game g){g.frac=0;g.worldTick(.046874f);}
  static void empty(Game g,int[] cells){for(int p:cells)yes(g.nativeRouteFloorColor(p)==-1,"restored "+p);}
  static void base(Game g,int p,int want){yes(g.colors[p]==want,"SPT base "+p);}
  static void active(Game g,int p,int want){yes(g.nativeRouteFloorColor(p)==want,"current ground "+p);}
  static void levels()throws Exception {
    Game ten=game("level-10");Game.Rule start=rule(ten,300),r=rule(ten,100);int[] a=path(ten,r);
    yes(!r.on&&start.on&&a.length==10,"L10 rule");empty(ten,a);
    base(ten,a[0],0x559966);base(ten,a[9],0x77cc33);
    ten.collect(start);yes(r.on,"L10 native-style chain opens");empty(ten,a);
    world(ten);
    active(ten,a[0],0xddddff);yes(ten.nativeRouteFloorColor(a[9])==-1,"no advance paint");
    world(ten);active(ten,a[1],0xddddff);active(ten,a[0],0xbbbbff);
    ten.fire(r,0);world(ten);empty(ten,a);base(ten,a[0],0x559966);
    yes(rule(ten,101).on,"post-close rule progression unchanged");
    ten.activate(r,0);world(ten);
    active(ten,a[0],0xddddff);yes(ten.nativeRouteFloorColor(a[9])==-1,"retrigger not future paint");
    Game eleven=game("level-11");Game.Rule l=rule(eleven,100),later=rule(eleven,101);
    yes(l.on&&!later.on,"L11 authored initially active and dormant rules");
    base(eleven,path(eleven,later)[0],0x88ff00);empty(eleven,path(eleven,l));
    world(eleven);active(eleven,path(eleven,l)[0],0xddddff);empty(eleven,path(eleven,later));
    Game level25=game("level-25");Game.Rule switchRule=rule(level25,304),future=rule(level25,110);
    int point=path(level25,switchRule)[0];base(level25,point,0xffcc00);
    yes(level25.nativeWhiteSwitch(switchRule)&&!switchRule.on,"L25 native switch separate");
    level25.activate(switchRule,0);world(level25);
    yes(Arrays.stream(level25.whiteDrawSnapshot()).anyMatch(s->s.cell==point),"switch plate rendered");
    yes(level25.nativeRouteFloorColor(point)==-1,"switch does not paint floor");
    yes(!future.on,"future route stayed off");empty(level25,path(level25,future));
  }
  static void occupiedRouteCell()throws Exception {
    Game g=game("level-10");Game.Rule r=rule(g,104),other=rule(g,306);
    int cell=g.idx(24,7,1);
    yes(path(g,other)[0]==cell&&g.tile(cell)==15,"DAT [4,15] shared cell");
    g.activate(other,0);g.activate(r,0);
    for(int k=0;k<path(g,r).length;k++)world(g);
    yes(g.nativeRouteFloorColor(cell)>=0,"live route ground under non-white pickup");
    yes(!Arrays.stream(g.whiteDrawSnapshot()).anyMatch(s->s.cell==cell),"ordinary object owns shared cell");
    g.fire(r,0);world(g);
    yes(g.nativeRouteFloorColor(cell)==-1&&other.on,"floor restore not owner removal");
  }
  static void bonus(boolean reverse)throws Exception{
    Game g=game("bonus_01");Game.Rule r=rule(g,100);int[] a=path(g,r).clone();
    yes(a.length==4&&r.on,"B01 native rule");base(g,a[0],0x550077);empty(g,a);
    for(int i=0;i<4;i++)world(g);
    if(reverse){yes(g.pathAt(a[3])==r,"reverse end");}
    int score=g.score,progress=g.progress,multi=g.multi;
    for(int i=0;i<4;i++)g.collect(r);
    yes(!r.on&&g.score-score==25*multi&&g.progress-progress==25,"same scoring both directions");
    yes(rule(g,108).on,"U108 follows");
    world(g);empty(g,a);base(g,a[0],0x550077);
    yes(Arrays.stream(g.whiteDrawSnapshot()).anyMatch(s->s.type==OriginalWhiteOccupancy.PATH&&
         Arrays.stream(a).anyMatch(c->c==s.cell)),"plate can fade after ground cleaned");
  }
  public static void main(String[] args)throws Exception{
    levels();occupiedRouteCell();bonus(false);bonus(true);
    System.out.println("SIS_ROUTE_GROUND_L10_L11_L25_B01_SCORING_RESTORE_PASS");
  }
}
