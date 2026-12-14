package io.monazite.snakes;

/** Experimental SIS CLevel signed-grid step, independent of Android Game.idx. 
 * Outer margin 39174/391ec/394e4; wrapping 38e80; raw publication 4312c/42ba4. 
 * Validated paths: 2/3/7, plus 1/8 table alias. Mode 4/9 have separate axis 
 * normalization, deliberately rejected by this implementation.
 */
final class OriginalSignedEdgeStep {
 record Pos(int x,int z,int face) {}
 enum Kind { HORIZONTAL, PERIODIC, APERTURE, OUTER }
 record Step(Pos target,int rawHeading,Kind kind) {}
 static final int[] S_CANON={8,1,4,2}, H_CANON={130,132,131,129,133,134};
 private static boolean bounded(int mode) {return mode==3||mode==7;}
 private static boolean periodic(int mode) {return mode==1||mode==2||mode==8;}
 static boolean inBoard(Pos p,int width,int depth){
  return p.x>=0&&p.z>=0&&p.x<width&&p.z<depth;
 }
 static Step step(int mode,boolean hex,int width,int depth,Pos current,
    int previousFace,int committedRaw,int pendingRaw,boolean aperture) {
  if(!bounded(mode)&&!periodic(mode))throw new IllegalArgumentException("mode not admitted");
  if(width<1||depth<1||current.face<0||current.face>1)throw new IllegalArgumentException();
  if(periodic(mode)&&!inBoard(current,width,depth))throw new IllegalArgumentException();
  if(bounded(mode)&&(current.x< -1||current.x>width||current.z< -1||current.z>depth))throw new IllegalArgumentException();
  // 42c64 clears pending in a real aperture even if the prior face disallows vertical.
  // 42cb4 resets it while live position is outside the playable mask.
  int raw=aperture || (bounded(mode)&&!inBoard(current,width,depth)) ? committedRaw : pendingRaw;
  if(aperture&&previousFace==current.face)
    return new Step(new Pos(current.x,current.z,1-current.face),raw,Kind.APERTURE);
  int dx=0,dz=0;
  boolean odd=(current.z&1)!=0;
  if(!hex) switch(raw) {
   case 1 -> dz=1; case 2 -> dz=-1; case 4 -> dx=-1; case 8 -> dx=1;
   default -> throw new IllegalArgumentException("square raw heading");
  } else switch(raw) {
   case 129 -> dx=-1; case 130 -> dx=1;
   case 131 -> { dz=1; dx=odd?0:-1; } case 132 -> { dz=1; dx=odd?1:0; }
   case 133 -> { dz=-1; dx=odd?0:-1; } case 134 -> { dz=-1; dx=odd?1:0; }
   default -> throw new IllegalArgumentException("hex raw heading");
  }
  // 393b0 sec sign-negates vectors for face 0 AFTER computing row parity.
  if(current.face==0){dx=-dx;dz=-dz;}
  int x=current.x+dx,z=current.z+dz;
  if(bounded(mode)&&(x< -1||x>width||z< -1||z>depth))
   return new Step(new Pos(current.x,current.z,1-current.face),raw,Kind.OUTER);
  if(periodic(mode)&&!inBoard(new Pos(x,z,current.face),width,depth))
   return new Step(new Pos(Math.floorMod(x,width),Math.floorMod(z,depth),current.face),raw,Kind.PERIODIC);
  return new Step(new Pos(x,z,current.face),raw,Kind.HORIZONTAL);
 }
}
