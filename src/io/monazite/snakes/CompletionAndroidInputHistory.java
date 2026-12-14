package io.monazite.snakes;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Iterator;
import java.util.Map;

/** Read-only-to-game collector. Its frames describe Android controls, not a
 * reconstruction of old SIS physical key history. Nothing plays these frames. */
final class CompletionAndroidInputHistory {
  static final int LEFT=1,RIGHT=2,BOOST=4,ACTIVATE=8,HARD=16,SLOW=32,LOOK_LEFT=64,LOOK_RIGHT=128;
  static int mask(TouchControls.Action action){
    switch(action){
      case LEFT:return LEFT;case RIGHT:return RIGHT;
      case HARD_LEFT:return LEFT|HARD;case HARD_RIGHT:return RIGHT|HARD;
      case BOOST:return BOOST;case SLOW:return SLOW;case ACTIVATE:return ACTIVATE;case HARD:return HARD;
      case LOOK_LEFT:return LOOK_LEFT;case LOOK_RIGHT:return LOOK_RIGHT;
      default:return 0;
    }
  }
  static final class Owner {
    final int mask; boolean sampled;
    Owner(int mask){this.mask=mask;}
  }
  static final class Sample {
    final int levels,touchPulseBits,touchPulseCount,combined;
    final long index;
    Sample(int levels,int bits,int count,long index) {
      this.levels=levels;touchPulseBits=bits;touchPulseCount=count;
      combined=levels|bits;this.index=index;
    }
    boolean adapted(){return touchPulseCount>0;}
    boolean collapsed(){return touchPulseCount>1||(levels&touchPulseBits)!=0;}
  }
  static final class Snapshot {
    final int head,previous,heading,liveLength,goal;
    private final int[] wholeCells;
    final int write, size;
    private final int nativeBoardLength,apronSpan;
    private final Sample[] data;
    Snapshot(Game g,int prev,Sample[] history,int write,int size){
      head=g.head;previous=prev;heading=g.heading;liveLength=g.length;goal=g.goal;
      wholeCells=Arrays.copyOf(g.body,liveLength);this.write=write;this.size=size;
      data=history.clone();nativeBoardLength=2*g.area;
      apronSpan=g.edgeMode()?g.n+2:0;
    }
    Sample recorded(int slot){return slot>=0&&slot<512?data[slot]:null;}
    int[] orderedCells(){return wholeCells.clone();}
    boolean portOwnOccupancy(int cell){
      int n=liveLength-(liveLength>=goal?1:0);
      for(int i=0;i<n;i++)if(wholeCells[i]==cell)return true;
      return false;
    }
    int nativeOwnOccupancy(int cell){
      // 37f1c bounds reads plus 3a0e4 bounds writes. Playable positions
      // need native CLevel occupant bits, not inferred from Android body.
      int offset=cell-nativeBoardLength;
      if(apronSpan==0||offset<0||offset>=2*apronSpan*apronSpan)return -1;
      int x=offset%apronSpan,z=(offset/apronSpan)%apronSpan;
      return x==0||z==0||x==apronSpan-1||z==apronSpan-1?0:-1;
    }
  }
  private final LinkedHashMap<Integer,Owner> pressed=new LinkedHashMap<>();
  private final Sample[] samples=new Sample[512];
  private int write,size,pulseBits,pulseCount;
  private long count;
  private Snapshot finish;
  void press(int owner,TouchControls.Action a){
    int bits=mask(a);
    if(bits!=0&&finish==null&&!pressed.containsKey(owner))pressed.put(owner,new Owner(bits));
  }
  void release(int owner){
    Owner o=pressed.remove(owner);
    // Physical releases between world samples remain genuinely unsampled.
    // Android side-taps and touch turns are explicit command pulses.
    if(o!=null&&!o.sampled&&owner>=0&&finish==null&&(o.mask&(LEFT|RIGHT|ACTIVATE))!=0){
      pulseBits|=o.mask;
      if(pulseCount<Integer.MAX_VALUE)pulseCount++;
    }
  }
  void cancelTouches(){
    for(Iterator<Map.Entry<Integer,Owner>> it=pressed.entrySet().iterator();it.hasNext();)
      if(it.next().getKey()>=0)it.remove();
    // Completed touch pulses from an earlier UP belong to that completed stream.
  }
  void clearHeld(){pressed.clear();pulseBits=pulseCount=0;}
  void resetForNewBody(){
    clearHeld();Arrays.fill(samples,null);write=size=0;count=0;finish=null;
  }
  void step(){
    if(finish!=null)return;
    int levels=0;
    for(Owner o:pressed.values()){levels|=o.mask;o.sampled=true;}
    samples[write]=new Sample(levels,pulseBits,pulseCount,count++);
    write=(write+1)&511;size=Math.min(512,size+1);pulseBits=pulseCount=0;
  }
  Snapshot finish(Game g,int prev){
    if(finish==null)finish=new Snapshot(g,prev,samples,write,size);
    return finish;
  }
  long sampleCount(){return count;}
  Sample slot(int i){return samples[i&511];}
  Snapshot frozen(){return finish;}
}
