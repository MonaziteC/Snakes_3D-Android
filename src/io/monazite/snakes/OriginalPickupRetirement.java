package io.monazite.snakes;

import java.util.ArrayList;

/** Presentation-only retained CPickup(+53) slot. This list owns no collectible or score state. */
final class OriginalPickupRetirement {
  static final int WORD=0x20000000, NOKIA=0x40000000, FRAMES=10;
  // 47524,47750: update sees old age >=16 and sets +52 (hidden) as a fallback.
  static final int MAX_UPDATES=17;
  static final class Burst {
    final int cell, type, yaw, pitch, rgb444;
    final long plateGeneration;
    int frame, updates, presented=-1;
    long drawTicket=Long.MIN_VALUE;
    Burst(int cell,int type,int angle,int face,long generation,int tint444) {
      this.cell=cell;this.type=type;plateGeneration=generation;
      yaw=angle&4095;
      pitch=(type==WORD||type==NOKIA)?(face==0?1024:3072):yaw;
      rgb444=tint444;
    }
  }
  final ArrayList<Burst> active=new ArrayList<>();
  void addPlate(OriginalWhiteOccupancy.Item item,int face) {
    if(item==null||!item.plate())return;
    for(Burst b:active)if(b.plateGeneration==item.generation)return;
    active.add(new Burst(item.cell,item.type,item.angleQ12,face,item.generation,item.rgb444));
  }
  void addLetter(int cell,int tileType,int angle,int face) {
    if(tileType<24||tileType>34)return;
    boolean word=tileType<=29;
    active.add(new Burst(cell,word?WORD:NOKIA,angle,face,-1,word?0x8f8:0xc8f));
  }
  private long worldTicket;
  int visibleFrame(Burst b,boolean advancing) {
    if(b.plateGeneration<0)return b.frame;
    if(!advancing||b.drawTicket==worldTicket)return b.presented;
    return b.frame<FRAMES?b.frame:-1;
  }
  void worldUpdate() {
    ++worldTicket;
    for(int i=active.size()-1;i>=0;i--) if(++active.get(i).updates>=MAX_UPDATES||active.get(i).frame>=FRAMES)active.remove(i);
  }
  // Called after actually submitting this object's frame to GL, under Scene's
  // existing synchronized(host). Paused/hidden frames don't consume the burst.
  void submitted(Burst b) {
    if(b.plateGeneration<0) {
      if(++b.frame==FRAMES)active.remove(b);
      return;
    }
    if(b.drawTicket!=worldTicket&&b.frame<FRAMES) {
      b.drawTicket=worldTicket;
      b.presented=b.frame++;
    }
  }
  void reset(){active.clear();}
  static void rotate(float x,float y,float z,Burst b,float[] out){
    float c=OriginalIntro.trig(b.yaw,true)/4096f,s=OriginalIntro.trig(b.yaw,false)/4096f,
      cx=OriginalIntro.trig(b.pitch,true)/4096f,sx=OriginalIntro.trig(b.pitch,false)/4096f;
    float a=c*x-s*y,e=s*x+c*y;
    float f=cx*e-sx*z,g=sx*e+cx*z;
    // BIX authoring units -> raw world units at Q12 scale 4096. The
    // scene's grid-unit .5 is converted back to its native world at the pivot.
    out[0]=c*a+s*g;out[1]=f;out[2]=-s*a+c*g;
  }
}
