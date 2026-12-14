package io.monazite.snakes;

/** SIS CVFont shapes and per-world-dispatch word collection timelines. */
final class OriginalWordHud {
  static final String SNAKES="snakes", NOKIA="nokia";
  static String contours(char c) {
    switch(c) {
      case 's': return "CAIAICCCCDGDIFIGGIAIAGGGGFCFADACCA";
      case 'n': return "CADAFCFGGGGGGAIAIGGIFIDGDGDCCCCIAIACCA";
      case 'a': return "CAGAICIIGIGGCGCIAIACCA/CCGCGECECC";
      case 'k': return "AACACEEEEAGAGEIGIIGIGGCGCIAIAA";
      case 'e': return "CAGAICCCCDGDGDGFCFCGIGHICIAGACCA";
      case 'o': return "CAGAICIGGICIAGACCA/CCGCGGCGCC";
      case 'i': return "FADADIFIFA";
      default: throw new IllegalArgumentException(Character.toString(c));
    }
  }

  static final class Row {
    final boolean nokia;
    int collected, highlight, age=-1, zoom, angle;
    Row(boolean nokia){this.nokia=nokia;}
    void hit(int bit){collected|=bit;highlight|=bit;age=0;zoom=angle=0;}
    void clearAnimation(){highlight=0;age=-1;zoom=angle=0;}
    boolean active(){return age>=0;}
    void advance(){
      if(age<0)return;
      if(++age==49){clearAnimation();return;}
      if(age<=8)zoom+=nokia?512:1536;
      if(age>=33)angle+=256;
      if(!nokia&&age>=41){zoom+=1024;zoom+=zoom>>1;}
    }
    int tint(int index){return (collected&(1<<index))!=0?0xffffffff:0xff888888;}
    boolean pulse(int index){return (highlight&(1<<index))!=0&&(phaseCounter()&2)!=0;}
    private int phaseCounter(){return age<=8?age%8:age<=32?(age-8)%24:(age-32)%8;}
    int scale(int index){
      boolean picked=(highlight&(1<<index))!=0;
      int q=nokia?12288:4096;
      if(picked)q+=pulse(index)?(nokia?4096:2048):(nokia?3072:1024);
      return nokia?q:(int)(((long)zoom*q)>>12);
    }
    double angleRadians(){return angle*Math.PI/2048;}
    double widthFactor(){return nokia?Math.cos(((4096-zoom)>>2)*Math.PI/2048):1;}
    int shift(){return nokia?150*angle/4096:0;}
  }

  final Row snakes=new Row(false),nokia=new Row(true);
  void hit(int type,int campaignSnakes){
    if(type>=24&&type<=29){snakes.collected|=campaignSnakes;snakes.hit(1<<(type-24));}
    else if(type>=30&&type<=34)nokia.hit(1<<(type-30));
  }
  void advance(){snakes.advance();nokia.advance();}
  void clearAnimation(){snakes.clearAnimation();nokia.clearAnimation();}
}
