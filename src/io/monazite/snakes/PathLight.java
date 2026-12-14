package io.monazite.snakes;
/** Recovered RGB444 trail ramp (TLevelPath 0x32184..0x322d0).
 * Route cursor timing and trigger-object placement remain port approximations. */
final class PathLight {
  static int rgb444(int c){return ((c>>8)&15)*0x110000+((c>>4)&15)*0x1100+(c&15)*0x11;}
  static int cursor(int length,int tick){if(length<=1)return 0;int p=Math.floorMod(tick,2*(length-1));return p<length?p:2*(length-1)-p;}
  static int trail444(int age){
    int white=(15*(7-age))/8; // Q12 white 0xfff, weight (7-age)/8, floor to 4 bits
    return (white<<8)|(white<<4)|Math.min(15,8+white);
  }
  static int color(int length,int index,int tick){
    for(int age=0;age<8;age++)if(cursor(length,tick-age)==index)return rgb444(trail444(age));
    return rgb444(8);
  }
}
