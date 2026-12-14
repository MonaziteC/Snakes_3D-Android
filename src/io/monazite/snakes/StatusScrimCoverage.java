package io.monazite.snakes;

/** Physical decoration fill only. This geometry deliberately has no input mapping. */
final class StatusScrimCoverage {
  final float width,height,left,right,top,bottom;
  StatusScrimCoverage(GameViewport v){
    width=v.pixelWidth;height=v.pixelHeight;
    left=v.left;right=Math.round(v.left+v.width*v.unit);
    bottom=Math.round(v.top+v.height*v.unit);
    top=bottom-108*v.unit;
  }
  boolean hasExtension(){return left>0||right<width||bottom<height;}
}
