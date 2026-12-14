package io.monazite.snakes;
import java.nio.file.*;import java.io.*;import java.util.*;

final class SisGiantEnergyTest {
  static void need(boolean yes){if(!yes)throw new AssertionError();}
  static Game load(String n)throws Exception{
    try(InputStream map=Files.newInputStream(Paths.get("assets/maps",n));
        InputStream lsc=Files.newInputStream(Paths.get("assets/original",n+".lsc"))){
      return new Game(map,lsc,n,s->{},new Random(17));
    }
  }
  static void real(String n,int id,int point,int x,int z,int face,int mode)throws Exception{
    Game g=load(n);
    for(Game.Rule r:g.rules)if(r.id==id){
      need(r.on&&r.point==point&&PickupMesh.isGiant(g.style[point])&&g.style[point]==1);
      need(g.routes[point].length==1&&g.routes[point][0]==g.idx(x,z,face)&&g.rawMode==mode);
      need(g.pickupVisualAge(r)==1&&PickupMesh.giantBirth(g.pickupVisualAge(r))==.125f);
      g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);
      int head=g.head,score=g.score;float time=g.time;
      for(int i=0;i<7;i++)g.stepRound(.046874f,0,true);
      need(g.head==head&&g.score==score&&g.time==time);
      need(g.pickupVisualAge(r)==8&&PickupMesh.giantBirth(g.pickupVisualAge(r))==1);
      return;
    }
    throw new AssertionError(n+": missing original rule");
  }
  public static void main(String[] args)throws Exception{
    for(int style=0;style<=8;style++)need(PickupMesh.isGiant(style)==(style==1||style==3));
    need(PickupMesh.VERTICES.length==14*3&&PickupMesh.FACES.length==24*3);
    Map<Integer,Integer> edges=new HashMap<>();
    for(int t=0;t<72;t+=3)for(int k=0;k<3;k++){
      int u=PickupMesh.FACES[t+k],v=PickupMesh.FACES[t+(k+1)%3];
      need(u!=v&&Math.min(u,v)>=0&&Math.max(u,v)<14);
      int edge=Math.min(u,v)*14+Math.max(u,v);
      edges.put(edge,edges.getOrDefault(edge,0)+1);
      need(PickupMesh.giantVertexColor(u)==((u&1)==0?0xffffff:0x0000ff));
    }
    need(edges.size()==36);
    for(int incidence:edges.values())need(incidence==2);
    real("level-01",400,5,14,12,1,2);
    real("bonus_03",300,26,10,4,1,7);
    real("bonus_05",300,27,38,58,0,2);
    System.out.println("SIS_GIANT_TOPOLOGY_STYLE_AND_L01_B03_B05_LIFETIME_PASS");
  }
}
