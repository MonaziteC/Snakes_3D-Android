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
    if(name.equals("level-36_boss6")) {
      // Hex layout uses x - floor((z-48)/2) for these six groups. Authored
      // natural reading order goes z58→49. Check diagnostic strokes as
      // well as the first/last row dots: n's arch, A's cap, S's handed
      // bends, and E's three horizontals and continuous left stem.
      check(stroke(g,17,57)==63&&stroke(g,17,51)==51); // n
      check(stroke(g,24,57)==63&&stroke(g,24,53)==63&&stroke(g,24,51)==51); // A
      check(stroke(g,10,56)==3&&stroke(g,10,51)==48&&stroke(g,10,54)==30); // S
      check(stroke(g,38,57)==63&&stroke(g,38,54)==31&&stroke(g,38,49)==63);
      for(int row=49;row<=58;row++)check((stroke(g,38,row)&1)!=0);
      check(stroke(g,45,56)==3&&stroke(g,45,51)==48); // final S
      double[] top=new double[6],foot=new double[6];
      char[] letters={'S','N','A','K','E','S'};
      int[] topX={12,17,24,31,39,47}, footX={16,23,30,35,44,51};
      if(dump!=null)try(java.io.PrintWriter out=new java.io.PrintWriter(
          Files.newBufferedWriter(dump.resolve("word-pixels.tsv")))){
        for(int k=0;k<letters.length;k++){
          double[] p=wordPoint(sc,g,footX[k],57,0xffff00);
          double[] q=wordPoint(sc,g,topX[k],49,0x7700ff);
          top[k]=p[1];foot[k]=q[1];
          if(k>0)check(p[0]>wordPoint(sc,g,topX[k-1],49,0x7700ff)[0]);
          out.printf(java.util.Locale.ROOT,"%s %.3f %.3f %.3f %.3f%n",letters[k],p[0],p[1],q[0],q[1]);
        }
      }
      if(dump!=null) {
        for(int k=1;k<letters.length;k++){check(Math.abs(top[k]-top[0])<.002);check(Math.abs(foot[k]-foot[0])<.002);}
        check(foot[0]>top[0]+40);
        System.out.println("L36 SNAKES actual palette top "+top[0]+", lower "+foot[0]);
      }
    }
    if(dump!=null)try(DataOutputStream out=new DataOutputStream(Files.newOutputStream(dump.resolve(name+(entry?"-OLD":"")+".bin")))){
      out.writeInt(sc.count);for(float f:sc.vp)out.writeFloat(f);for(float f:sc.view)out.writeFloat(f);
      for(int i=0;i<sc.count;i++)out.writeFloat(sc.data[i]);
    }
  }
  static int stroke(Game g,int left,int z) {
    int mask=0,shift=(z-48)/2;
    for(int i=0;i<6;i++){
      int p=g.idx(left+shift+i,z,1),c=g.colors[p];
      if((c&255)>30||((c>>>8)&255)>220){check(!g.gap(p));mask|=1<<i;}
    }
    return mask;
  }
  static double[] wordPoint(Scene sc,Game g,int x,int z,int color) {
    int p=g.idx(x,z,1),o=g.idx(g.n/2,g.n/2,1);
    check(!g.gap(p)&&g.colors[p]==color);
    sc.drawFace=1;
    sc.project(TerrainChart.relativeX(g,p,o,false),0,TerrainChart.relativeZ(g,p,o,false));
    float[] m=sc.vp;
    float[] v=sc.projected;
    float cx=m[0]*v[0]+m[4]*v[1]+m[8]*v[2]+m[12],cy=m[1]*v[0]+m[5]*v[1]+m[9]*v[2]+m[13];
    return new double[]{(1+cx)*sc.width*.5,(1-cy)*sc.height*.5};
  }
  public static void main(String[]args)throws Exception{
    Path dump=args.length>0?Paths.get(args[0]):null;
    int changed=0;
    for(String n:Files.readAllLines(Paths.get("assets/order"))){
      Game g=game(n);int source=g.face(g.head),f=SelectionMapFace.choose(g,source);
      if(f!=source){check(n.equals("bonus_05")||n.equals("bonus_06"));changed++;}
    }
    check(changed==2);
    fixture("level-03",1,0,39,0,false,dump);
    fixture("level-26",0,979,199,0,false,dump);
    fixture("level-35",1,2435,224,169,false,dump);
    fixture("level-36_boss6",1,1754,359,0,false,dump);
    fixture("bonus_05",1,2827,325,325,false,dump);
    fixture("bonus_06",1,2833,237,237,false,dump);
    fixture("bonus_06",0,2833,0,0,true,dump);
    System.out.println("SELECT_SCENE_GEOMETRY_AND_EMPTY_FACE_PASS");
  }
}
