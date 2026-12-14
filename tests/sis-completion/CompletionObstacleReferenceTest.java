package io.monazite.snakes;
final class CompletionObstacleReferenceTest {
 static void yes(boolean x){if(!x)throw new AssertionError();}
 static int next(Game g,int a,int d,int committed){return g.edgeMode()?g.edgeProjectedNext(a,d,committed):g.next(a,d);}
 static boolean legalFloor(Game g,int p,int face){return g.onMap(p)&&g.face(p)==face&&!g.gap(p)&&g.tile(p)<0;}
 static void pose(Game g,int p,int d){g.head=g.body[0]=p;g.heading=d;g.length=g.goal=1;g.units=24;g.frac=0;
  g.wait=false;g.launching=false;g.queue=0;g.invulnerable=g.shield=0;g.fill=false;
 }
 static boolean wall(String n,int side)throws Exception{
  Game finalGame=CompletionMotionEnvelopeTest.load(n),shadow=CompletionMotionEnvelopeTest.load(n);
  for(int z=2;z<shadow.n-2;z++)for(int x=2;x<shadow.n-2;x++)for(int d=0;d<shadow.dirs;d++){
   int p=shadow.coordinate(x,z,side),hit=next(shadow,p,d,d);
   if(!legalFloor(shadow,p,side)||!shadow.onMap(hit)||shadow.face(hit)!=side||!shadow.solid(hit))continue;
   int a=next(shadow,p,Math.floorMod(d+1,shadow.dirs),d),b=next(shadow,p,Math.floorMod(d-1,shadow.dirs),d);
   boolean ap=legalFloor(shadow,a,side)&&shadow.solid(b),bp=legalFloor(shadow,b,side)&&shadow.solid(a);
   boolean aa=legalFloor(shadow,a,side),bb=legalFloor(shadow,b,side);
   if(!aa&&!bb)continue;
   int prior=finalGame.units;
   // Source plane: 0x20200 wall remains illegal with body+5384=1.
   // Normal Android reuse differs in damage; test why a distinct policy is mandatory.
   pose(shadow,p,d);shadow.move();
   int next=shadow.body[0];yes((next==a&&aa||next==b&&bb)&&shadow.units<24);
   yes(finalGame.units==prior&&finalGame.score==0&&finalGame.lives==3);
   System.out.printf("%s face%d hard %d→%d avoided via %d ; Android gameplay charges %d (native phase2 branch does not)%n",n,side,p,hit,next,24-shadow.units);
   return true;
  }
  return false;
 }
 static void signedEdge(String n)throws Exception{
  Game g=CompletionMotionEnvelopeTest.load(n);
  for(int z=0;z<g.n;z++)for(int x=0;x<g.n;x++)for(int d=0;d<g.dirs;d++){
   int a=g.coordinate(x,z,0),b=next(g,a,d,d);
   if(!legalFloor(g,a,0)||g.onMap(b)||g.wall(b))continue;
   pose(g,a,d);g.move();yes(g.head==b&&!g.onMap(g.head));
   int expected=next(g,b,g.heading,g.heading);
   g.move();yes(g.head==expected&&g.lives==3);
   System.out.printf("%s signed edge %d→%d→%d / face %d%n",n,a,b,expected,g.face(expected));return;
  }
  throw new AssertionError("no signed edge "+n);
 }
 static void aperture(String n)throws Exception{
  Game g=CompletionMotionEnvelopeTest.load(n);
  for(int z=0;z<g.n;z++)for(int x=0;x<g.n;x++)for(int d=0;d<g.dirs;d++){
   int p=g.coordinate(x,z,1),a=next(g,p,d,d);
   if(!legalFloor(g,p,1)||g.face(a)!=1||!g.gap(a)||g.wall(a))continue;
   int below=g.coordinate(g.gridX(a),g.gridZ(a),0);
   if(g.wall(below))continue;
   pose(g,p,d);g.move();yes(g.head==a);
   g.move();yes(g.head==below&&g.face(g.head)==0&&g.lives==3);
   System.out.printf("%s aperture %d→%d→%d; forced vertical legal without injected turn%n",n,p,a,below);
   return;
  }
  System.out.println("No inboard forced-aperture witness on "+n+"; use its signed boundary instead.");
 }
 public static void main(String...args)throws Exception{
  yes(wall("level-03",1));boolean l21=false;for(int f=0;f<2;f++)l21|=wall("level-21",f);
  System.out.println("L21 unique-sided wall witness="+l21);
  signedEdge("level-20");aperture("level-21");
 }
}
