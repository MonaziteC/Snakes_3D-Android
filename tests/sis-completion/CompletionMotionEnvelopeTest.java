package io.monazite.snakes;

import java.io.InputStream;
import java.nio.file.*;
import java.util.*;

/** Observable phase-0/1 straight-leg envelope. No production state mutation. */
final class CompletionMotionEnvelopeTest {
 static final class Pose {
  final int[] body;
  final int face,heading,q;
  int head, cells, callbacks;
  float frac;
  boolean stop,historyUnresolved;
  Pose(Game g){
   body=Arrays.copyOf(g.body,g.length);
   head=g.head;face=g.face(head);heading=g.heading;q=g.currentQ;frac=g.frac;
  }
  boolean eligible(Game g,int p){
   if(!g.onMap(head)||!g.onMap(p)||g.face(p)!=face||g.gap(head)||g.gap(p)
       ||g.wall(p)||g.tile(p)==2||g.tile(p)==3||g.foes.contains(p))return false;
   if(Math.abs(g.gridX(p)-g.gridX(head))>1||Math.abs(g.gridZ(p)-g.gridZ(head))>1)return false;
   for(int i=1;i<body.length-1;i++)if(body[i]==p)return false;
   return true;
  }
  void step(Game g,int phase){
   if(phase>=2){historyUnresolved=true;return;}
   callbacks++;
   for(int i=0;i<4&&!stop;i++){
    frac+=(q>>2)/16384f;
    if(frac>=1){
      int next=g.edgeMode()?g.edgeProjectedNext(head,heading,heading):g.next(head,heading);
      if(!eligible(g,next)){frac=Math.nextDown(1f);stop=true;break;}
      frac-=1;System.arraycopy(body,0,body,1,body.length-1);body[0]=head=next;cells++;
    }
   }
  }
 }
 static void yes(boolean b){if(!b)throw new AssertionError();}
 static Game load(String name)throws Exception{
  try(InputStream a=Files.newInputStream(Paths.get("assets/maps",name));
      InputStream b=Files.newInputStream(Paths.get("assets/original",name+".lsc"))){
     return new Game(a,b,name,s->{},new Random(3));
  }
 }
 static void one(String name,int wantFace)throws Exception{
  Game g=load(name);int h=g.head,score=g.score,lives=g.lives;float wallTime=g.time;
  byte[] map=g.map.clone();int[] original=g.body.clone();
  Pose p=null;
  for(int z=1;z<g.n-1&&p==null;z++)for(int x=1;x<g.n-1&&p==null;x++)for(int d=0;d<g.dirs;d++){
   int a=g.coordinate(x,z,wantFace),b=g.next(a,d),c=g.next(b,d);
   if(g.tile(a)!=-1||g.tile(b)!=-1||g.tile(c)!=-1||g.gap(a)||g.gap(b)||g.gap(c)
      ||g.face(b)!=wantFace||g.face(c)!=wantFace)continue;
   int oldH=g.head,oldD=g.heading,oldL=g.length,oldQ=g.currentQ;float oldF=g.frac;
   g.head=a;g.heading=d;g.length=1;g.body[0]=a;g.currentQ=4096;g.frac=0;
   Pose q=new Pose(g);
   g.head=oldH;g.heading=oldD;g.length=oldL;g.currentQ=oldQ;g.frac=oldF;g.body[0]=original[0];
   if(q.eligible(g,b)){p=q;break;}
  }
  yes(p!=null);
  int start=p.head;
  for(int i=0;i<4;i++)p.step(g,0);yes(p.cells==1&&p.head!=start&&p.frac==0);
  for(int i=4;i<8;i++)p.step(g,1);yes(p.cells>=2);
  for(int i=8;i<64;i++)p.step(g,1);
  int positions=p.cells;float last=p.frac;
  for(int i=0;i<16;i++)p.step(g,2);
  yes(p.historyUnresolved&&p.cells==positions&&p.frac==last);
  yes(g.head==h&&Arrays.equals(map,g.map)&&Arrays.equals(original,g.body)
    &&g.score==score&&g.lives==lives&&g.time==wallTime);
  System.out.printf("%s face%d fixed-Q research: %d harmless cells in 64 callbacks, endpoint=%d, unsupported gate=%b%n",name,wantFace,p.cells,p.head,p.stop);
 }
 public static void main(String...args)throws Exception{
  for(String n:new String[]{"level-03","level-20","level-21"})for(int f:new int[]{0,1})one(n,f);
 }
}
