package io.monazite.snakes;
import java.nio.file.*;
import java.util.*;

/** Source-order witness for the ordinary flat color CLevel rim batches.
 * No wall, route, fog, face transitions, terrain clipping or full frame claim.
 */
final class TerrainSnakeAB {
 static final int[][] HEX={{-4096,0,-2364},{-4096,0,2364},{0,0,4729},{4096,0,2364},{4096,0,-2364},{0,0,-4729}};
 static final int[][] SQUARE={{-4096,0,-4096},{4096,0,-4096},{4096,0,4096},{-4096,0,4096}};
 static int[][] floor(RuntimeCamera v,Game g,int p,boolean bright){
   int[] at=LiveCornerRing.xyz(g,p);
   int[] col=v.terrain.localMatrix(at[0]);
   int one=4096,s=bright?2662:one;
   int[] f=OriginalView.compose(new int[]{s,0,0,0,0,s,0,0,0,0,s,0,0,0,0,one},col);
   f=OriginalView.compose(f,OriginalView.translation(0,0,v.terrain.zTranslation(at[2])));
   int[][] m=g.dirs==6?HEX:SQUARE,result=new int[m.length][3];
   for(int i=0;i<m.length;i++)for(int j=0;j<3;j++){
     int k=4*j;var a=m[i];
     result[i][j]=(int)((((long)f[k+3]<<12)+(long)f[k]*a[0]+(long)f[k+1]*a[1]+(long)f[k+2]*a[2])>>12);
   }
   return result;
 }
 static void yes(boolean b,String s){if(!b)throw new AssertionError(s);}
 static void subset(RuntimeCamera v,Game g,LiveCornerRing live,String name,int frame,int radius) {
   int face=g.face(g.head),x0=g.gridX(g.head),z0=g.gridZ(g.head);
   NativeSnakeWireQueue ground=new NativeSnakeWireQueue(v,0);
   for(int faceLayer=0;faceLayer<2;faceLayer++)for(int z=Math.max(0,z0-radius);z<Math.min(g.n,z0+radius+1);z++)
    for(int x=Math.max(0,x0-radius);x<Math.min(g.n,x0+radius+1);x++){
      int p=g.coordinate(x,z,face);
      if(g.tile(p)!=-1||g.gap(p)||g.wall(p)||g.pathAt(p)!=null)continue;
      boolean bright=faceLayer==0;
      ground.ground(ground.project(floor(v,g,p,bright)),p<<1|(bright?1:0),bright?0:-4096);
    }
   var sprite=NativeSnakeWhiteABTest.queue(v,live,g,0);
   var floorAlone=ground.paint(false);var snakeAlone=sprite.paint(false);
   int floorSize=ground.commands.size();ground.commands.addAll(sprite.commands);
   var together=ground.paint(false);
   int overlap=0,hidden=0,hiddenWhite=0,keptWhite=0,glyphOnTile=0,bodyOnTile=0,pixel=-1;
   for(int i=0;i<together.type().length;i++){
     if(snakeAlone.type()[i]==0||floorAlone.type()[i]!=5)continue;
     overlap++;
     if(together.type()[i]==5){hidden++;if(snakeAlone.type()[i]==4){hiddenWhite++;pixel=i;}}
     if(together.type()[i]==4)keptWhite++;
     if(together.type()[i]!=0&&together.type()[i]!=5)bodyOnTile++;
     if(snakeAlone.type()[i]==4)glyphOnTile++;
   }
   System.out.printf("%s face%d frame%d head=(%d,%d) ground=%d sprite=%d unsupported=%d/%d overlap=%d buried=%d white eligible=%d buried=%d retained=%d covered body+line=%d actual terrain redraw over earlier wire=%d example=%d,%d%n",
    name,face,frame,x0,z0,floorSize,sprite.commands.size(),ground.unsupported,sprite.unsupported,overlap,hidden,glyphOnTile,hiddenWhite,keptWhite,bodyOnTile,together.terrainWireErase(),
    pixel<0?-1:pixel%240,pixel<0?-1:pixel/240);
   yes(floorSize>0&&sprite.commands.size()>0,"wanted true sprites and terrain polygons");
   if(pixel>=0){
     var list=new ArrayList<>(ground.commands);NativeSnakeWireQueue.sortNative(list,0,list.size()-1);
     for(var c:list){
       var only=new NativeSnakeWireQueue(v,0);only.commands.add(c);
       byte own=only.paint(false).type()[pixel];
       if(own==0)continue;
       var k=c.tag();
       String from=c.inset()==5?String.format("cell=(%d,%d) bright=%s",g.gridX(k>>>1),g.gridZ(k>>>1),(k&1)!=0):"bridge/tag"+k;
       System.out.printf("  covering opcode=%d key=%d %s owner=%d P0=%s P1=%s%n",c.opcode(),c.key(),from,own,c.p()[0],c.p()[1]);
     }
   }
 }
 static void route(Path p,String name,int face,int witness)throws Exception{
   Game g=NativeSnakeWhiteABTest.instance(p,name),b=NativeSnakeWhiteABTest.instance(p,name);
   var r=NativeSnakeWhiteABTest.find(g,face);NativeSnakeWhiteABTest.setup(g,r);NativeSnakeWhiteABTest.setup(b,r);
   var live=new LiveCornerRing(g);g.ringAudit=live;
   var view=new RuntimeCamera(g,OriginalCamera.levelCameraByte(Files.readAllBytes(p.resolve("original/"+name+".dat"))),0);
   for(int k=0;k<134;k++)view.advanceWorldCamera(g,0);
   int ticks=0;boolean hit=false;
   for(int turn:r.steps()){
     int d=TouchControls.worldHeading(g.heading,turn,face,g.dirs),before=g.head,next=g.edgeProjectedNext(before,d,g.heading);
     if(turn!=0){g.turn(turn,11);b.turn(turn,11);}
     for(int k=0;k<18;k++){
       if(ticks==0){g.move();b.move();}
       g.stepRound(.046874f,0,false);b.stepRound(.046874f,0,false);ticks++;
       view.advanceWorldCamera(g,0);
       if(ticks==witness){subset(view,g,live,name,ticks,6);hit=true;}
       yes(g.head==b.head&&g.heading==b.heading&&g.frac==b.frac&&g.units==b.units&&g.currentQ==b.currentQ,"read-only simulation");
       if(g.head!=before)break;
     }
     yes(g.head==next,"real route");
   }
   yes(hit,"witness callback");
 }
 public static void main(String[] args)throws Exception{
   Path p=Path.of(args[0],"assets");
   route(p,"level-20",1,26); route(p,"level-20",0,18);
   route(p,"level-26",0,17); route(p,"level-26",1,17);
 }
}
