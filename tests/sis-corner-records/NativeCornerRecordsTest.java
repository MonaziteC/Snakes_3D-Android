package io.monazite.snakes;

import java.nio.file.Path;
import java.nio.file.Files;
import java.io.ByteArrayInputStream;
import java.util.*;

final class NativeCornerRecordsTest {
  static void eq(int[] a,int... e){if(!Arrays.equals(a,e))throw new AssertionError(Arrays.toString(a)+" expected "+Arrays.toString(e));}
  static void yes(boolean b,String s){if(!b)throw new AssertionError(s);}
  static int[] v(int x,int y,int z){return new int[]{x,y,z};}
  static NativeCornerRecords.Ring r(int[] p,int[] a,int[] s,int f){
    return new NativeCornerRecords.Ring(p,a,s,v(0,0,0),f);
  }
  static void fixture(){
    int[] angle=v(0,0,0),oldStep=v(1024,0,0);
    var p2=r(v(-2048,4096,0),angle,oldStep,11);var p1=r(v(-1024,4096,0),angle,oldStep,22);
    var live=r(v(0,4096,0),angle,v(0,0,0),33);
    var s=NativeCornerRecords.build(p2,p1,live,v(0,0,1024),v(0,256,0),32,32);
    var half=s.within(0,2048,live,p1);
    eq(half[0].position,-320,4096,320);eq(half[1].position,-1152,4096,128);
    eq(half[1].step,832,0,192);
    var q0=s.onQuarter(0,33,22,11);eq(q0[0].position,-640,4096,640);eq(q0[1].position,-1280,4096,256);
    yes(q0[0].flags==33&&q0[1].flags==22&&q0[2].flags==11,"overwrite native live visual flags");
    var q1=s.onQuarter(1,66,55,44);eq(q1[0].position,-256,4096,1280);eq(q1[0].angle,0,256,0);
    eq(s.within(1,2048,q1[0],q1[1])[0].position,-128,4096,1152);
    eq(s.within(1,2048,q1[0],q1[1])[1].position,-640,4096,640);
    yes(NativeCornerRecords.wrapDiff(16<<12,0,32)==16<<12,"positive tie");
    yes(NativeCornerRecords.wrapDiff(-17<<12,0,32)==15<<12,"negative wrap");
  }
  static boolean clear(Game g,int p,int f){return g.onMap(p)&&g.face(p)==f&&!g.gap(p)&&!g.wall(p);}
  record Route(int head,int heading,int[] steps){}
  static Route find(Game g,int f){
    int spawnX=g.gridX(g.spawn),spawnZ=g.gridZ(g.spawn);
    int[][] patterns={{0,1,0,-2,0,1,0},{0,1,0,-1,0,1,0},{0,1,0,-1,0,-1,0}};
    for(int r=0;r<g.n;r++)for(int z=Math.max(1,spawnZ-r);z<=Math.min(g.n-2,spawnZ+r);z++)
      for(int x=Math.max(1,spawnX-r);x<=Math.min(g.n-2,spawnX+r);x++)for(int d=0;d<g.dirs;d++)for(int[] steps:patterns){
        if(Math.max(Math.abs(x-spawnX),Math.abs(z-spawnZ))!=r)continue;
        int start=g.coordinate(x,z,f),q=start,heading=d;Set<Integer> seen=new HashSet<>();seen.add(q);
        boolean good=clear(g,q,f);
        for(int turn:steps){
          heading=TouchControls.worldHeading(heading,turn,f,g.dirs);
          int next=g.edgeProjectedNext(q,heading,heading);
          if(!clear(g,next,f)||!seen.add(next)){good=false;break;}
          q=next;
        }
        if(good)return new Route(start,d,steps);
      }
    throw new AssertionError("no true S bend");
  }
  static int[] pos(Game g,int p){
    int z=g.gridZ(p),x=g.gridX(p);return v((x<<12)+((z&1)<<11),g.face(p)==0?-4096:4096,z*3547);
  }
  static int[] sub(int[] a,int[] b){return v(a[0]-b[0],a[1]-b[1],a[2]-b[2]);}
  static int[] quarter(int[] a,int[] b){return v((b[0]-a[0])>>2,(b[1]-a[1])>>2,(b[2]-a[2])>>2);}
  static void map(Path path)throws Exception{
    for(int face=0;face<2;face++){
      Game g=new Game(new ByteArrayInputStream(Files.readAllBytes(path.resolve("maps/level-20"))),
          new ByteArrayInputStream(Files.readAllBytes(path.resolve("original/level-20.lsc"))),"level-20",cue->{},new Random(8));
      Route route=find(g,face);g.head=g.body[0]=route.head;
      g.wait=g.launching=g.fill=false;g.energy=g.units=29;g.goal=12;g.length=1;g.heading=route.heading;
      int priorPoint=g.head,priorYaw=0,corners=0,j=0;
      for(int turn:route.steps){
        int p=g.head,dir=TouchControls.worldHeading(g.heading,turn,face,g.dirs);
        int next=g.edgeProjectedNext(p,dir,g.heading);
        int[] yaws={-1024,-341,341,1024,1707,-1707};
        int yaw=yaws[Math.floorMod(dir+(face==0?3:0),6)];
        if(turn!=0)g.turn(turn,11);
        j++;
        if(j>1&&priorYaw!=yaw){
          int[] pivot=pos(g,p), old=quarter(pos(g,priorPoint),pivot), newer=quarter(pivot,pos(g,next));
          int pitch=RuntimeCamera.restingPitch(face),d=(yaw-priorYaw+2048&4095)-2048;
          var p2=r(v(pivot[0]-2*old[0],pivot[1],pivot[2]-2*old[2]),v(pitch,priorYaw,0),old,3);
          var p1=r(v(pivot[0]-old[0],pivot[1],pivot[2]-old[2]),v(pitch,priorYaw,0),old,7);
          var live=r(pivot,v(pitch,priorYaw,0),newer,9);
          var ref=NativeCornerRecords.build(p2,p1,live,newer,v(0,d>>2,0),g.n,g.n);
          var start=ref.within(0,0,live,p1);var mid=ref.within(0,2048,live,p1);var q0=ref.onQuarter(0,9,7,3);
          eq(start[0].position,pivot);
          yes(!Arrays.equals(start[0].position,mid[0].position),"curved center must not use original square corner");
          yes(!Arrays.equals(q0[0].position,pivot),"quarter committed original filtered center");
          System.out.printf("L20 face=%d corner=(%d,%d) old/newYaw=%d/%d half offset=%s quarter offset=%s%n",
             face,g.gridX(p),g.gridZ(p),priorYaw,yaw,Arrays.toString(sub(mid[0].position,pivot)),Arrays.toString(sub(q0[0].position,pivot)));
          corners++;
        }
        g.move();yes(g.head==next,"fixture diverged from actual path");
        priorPoint=p;priorYaw=yaw;
      }
      yes(corners>=3,"need real S-turns both sides");
    }
  }
  public static void main(String[] args)throws Exception{fixture();map(Path.of(args[0],"assets"));}
}