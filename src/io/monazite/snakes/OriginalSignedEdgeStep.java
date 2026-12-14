package io.monazite.snakes;

/** Experimental SIS CLevel signed-grid step, independent of Android Game.idx. 
 * Outer margin 39174/391ec/394e4; wrapping 38e80; raw publication 4312c/42ba4. 
 * Validated paths: 2/3/7, plus 1/8 table alias. Mode 4/9 have separate axis 
 * normalization, deliberately rejected by this implementation.
 */
final class OriginalSignedEdgeStep {
 static final class Pos {
  final int x,z,face;
  Pos(int x,int z,int face){this.x=x;this.z=z;this.face=face;}
  int x(){return x;} int z(){return z;} int face(){return face;}
  @Override public boolean equals(Object x){if(!(x instanceof Pos))return false;Pos p=(Pos)x;return this.x==p.x&&z==p.z&&face==p.face;}
  @Override public int hashCode(){return (x*31+z)*31+face;}
  @Override public String toString(){return x+","+z+"@"+face;}
 }
 enum Kind { HORIZONTAL, PERIODIC, APERTURE, OUTER }
 static final class Step {
  final Pos target;final int rawHeading;final Kind kind;
  Step(Pos target,int rawHeading,Kind kind){this.target=target;this.rawHeading=rawHeading;this.kind=kind;}
  Pos target(){return target;} int rawHeading(){return rawHeading;} Kind kind(){return kind;}
  @Override public boolean equals(Object x){if(!(x instanceof Step))return false;Step p=(Step)x;return target.equals(p.target)&&rawHeading==p.rawHeading&&kind==p.kind;}
  @Override public int hashCode(){return (target.hashCode()*31+rawHeading)*31+kind.hashCode();}
  @Override public String toString(){return target+":"+rawHeading+":"+kind;}
 }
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
  if(!hex) switch(raw){
   case 1:dz=1;break;case 2:dz=-1;break;case 4:dx=-1;break;case 8:dx=1;break;
   default:throw new IllegalArgumentException("square raw heading");
  } else switch(raw) {
   case 129:dx=-1;break;case 130:dx=1;break;
   case 131:dz=1;dx=odd?0:-1;break;case 132:dz=1;dx=odd?1:0;break;
   case 133:dz=-1;dx=odd?0:-1;break;case 134:dz=-1;dx=odd?1:0;break;
   default:throw new IllegalArgumentException("hex raw heading");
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
