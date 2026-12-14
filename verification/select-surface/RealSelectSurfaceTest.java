package io.monazite.snakes;
import java.io.*;
import java.nio.file.*;
import java.util.Random;

public final class RealSelectSurfaceTest {
  static void check(boolean b){if(!b)throw new AssertionError();}
  static Game game(String n)throws Exception{
    try(InputStream a=Files.newInputStream(Paths.get("assets/maps",n));
        InputStream b=Files.newInputStream(Paths.get("assets/original",n+".lsc"))){
      return new Game(a,b,n,s->{},new Random(1));
    }
  }
  static void fixture(String name,int face,int holes,int allPath,int onPath,boolean entry,Path dump)throws Exception{
    Game g=game(name);int origin=g.head;
    Main host=new Main();host.game=host.frameProbeGame=g;host.forceEntry=entry;
    Scene sc=new Scene(host);sc.width=918;sc.height=2048;
    sc.render(g);
    check(g.head==origin&&sc.activeFace==face&&host.attempted.size()==g.area);
    check(host.emitted.size()==g.area-holes);
    int all=0,on=0,onDrawable=0,allDrawable=0;
    for(int[] route:g.routes)if(route.length>1)for(int p:route)if(g.face(p)==face){
      all++;if(host.emitted.contains(p))allDrawable++;
    }
    for(Game.Rule k:g.rules)if(k.on&&k.point>=0&&g.routes[k.point].length>1)
      for(int p:g.routes[k.point])if(g.face(p)==face){on++;if(host.emitted.contains(p))onDrawable++;}
    check(all==allPath&&on==onPath);
    float[] ndc={9,-9,9,-9,9,-9};
    for(int i=0;i<sc.count;i+=6)for(int y=0;y<3;y++){
      float r=sc.vp[y]*sc.data[i]+sc.vp[y+4]*sc.data[i+1]+sc.vp[y+8]*sc.data[i+2]+sc.vp[y+12];
      ndc[y*2]=Math.min(ndc[y*2],r);ndc[y*2+1]=Math.max(ndc[y*2+1],r);
      check(Math.abs(r)<1.00001f);
    }
    System.out.printf("%s%s face=%d cells=%d holes=%d routes_all=%d (%d drawn terrain), routes_active=%d (%d drawn terrain), NDC=%s%n",
      name,entry?" OLD":"",face,host.emitted.size(),holes,all,allDrawable,on,onDrawable,java.util.Arrays.toString(ndc));
    if(dump!=null)try(DataOutputStream out=new DataOutputStream(Files.newOutputStream(dump.resolve(name+(entry?"-OLD":"")+".bin")))){
      out.writeInt(sc.count);for(float f:sc.vp)out.writeFloat(f);for(float f:sc.view)out.writeFloat(f);
      for(int i=0;i<sc.count;i++)out.writeFloat(sc.data[i]);
    }
  }
  public static void main(String[]args)throws Exception{
    Path dump=args.length>0?Paths.get(args[0]):null;
    int changed=0;
    for(String n:Files.readAllLines(Paths.get("assets/order"))){
      Game g=game(n);int source=g.face(g.head),f=SelectionMapFace.choose(g,source);
      if(f!=source){check(n.equals("bonus_05")||n.equals("bonus_06"));changed++;}
    }
    check(changed==2);
    fixture("level-35",1,2435,224,169,false,dump);
    fixture("level-36_boss6",1,1754,359,0,false,dump);
    fixture("bonus_05",1,2827,325,325,false,dump);
    fixture("bonus_06",1,2833,237,237,false,dump);
    fixture("bonus_06",0,2833,0,0,true,dump);
    System.out.println("SELECT_SCENE_GEOMETRY_AND_EMPTY_FACE_PASS");
  }
}
