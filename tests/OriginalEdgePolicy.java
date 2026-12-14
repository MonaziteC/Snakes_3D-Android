package io.monazite.snakes;
/** CLevel 39174/391ec/38e80. Terrain apertures are a different trigger from an outer edge. */
final class OriginalEdgePolicy {
 static boolean boundsMode(int mode) {
   return mode==3 || mode==4 || mode==6 || mode==7 || mode==9;
 }
 static boolean outsideCurrent(int mode,int xQ12,int zQ12,int width,int depth) {
   return boundsMode(mode) && (xQ12<0 || zQ12<0 || xQ12>=width*4096 || zQ12>=depth*4096);
 }
 static boolean crossesOuterEdge(int mode,int prospectiveXQ12,int prospectiveZQ12,int width,int depth) {
   return boundsMode(mode) && (prospectiveXQ12< -4096 || prospectiveZQ12< -4096
       || prospectiveXQ12>width*4096 || prospectiveZQ12>depth*4096);
 }
 static boolean wrapsBothAxes(int mode) { return mode==1 || mode==2 || mode==8; }
}
