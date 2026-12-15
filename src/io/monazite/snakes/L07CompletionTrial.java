package io.monazite.snakes;

/** Explicit L07-only research scope; ordinary launcher leaves it disabled. */
final class L07CompletionTrial {
  private final L26HeldTrial tape = new L26HeldTrial(); // shared original 512-slot input history
  private int liveSpeed,armedSpeed;
  private boolean settled;
  void captureSpeed(int raw){liveSpeed=raw;}
  void record(int consumedPulse,int sourceFace){
    int raw=sourceFace==1?consumedPulse:-consumedPulse;
    tape.active(liveSpeed|(raw>0?1:raw<0?2:0));
  }
  int before(int phase,int sourceFace) {
    int flags=tape.before(phase);
    if(!settled){armedSpeed=tape.held&36;settled=true;}
    else armedSpeed=(armedSpeed&tape.held)|(flags&36);
    int pulse=(flags&2)!=0?-1:(flags&1)!=0?1:0;
    return sourceFace==1?pulse:-pulse;
  }
  void expireEmpty(float fuel,Game.Audio audio) {
    if(fuel<=0 && armedSpeed!=0){
      audio.play("boost_expired2_2");
      armedSpeed=0;
    }
  }
  boolean boost(){return (armedSpeed&4)!=0;}
  boolean brake(){return (armedSpeed&32)!=0;}
  int[] observe(){return new int[]{tape.held,tape.writer,tape.reader};}

}
