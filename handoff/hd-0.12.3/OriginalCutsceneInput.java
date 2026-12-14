package io.monazite.snakes;

/** Research-only transcription of the input record/replay prefix 0x40e14..0x40ef0.
 * Not yet connected to the game. ARM offsets are relative to the E32 payload.
 * Nine raw input flags; semantic key mapping and the rest of 0x40e14 are separate.
 */
final class OriginalCutsceneInput {
    static final int CAPACITY=512, MASK=0x1ff;
    final int[] words=new int[CAPACITY]; // body+0xd00
    int write, read; // body+0x1500, +0x1504
    boolean special, playback; // body+0x1508, +0x1509
    int input, consumed; // pack body+0xcc4..0xccc and +0xccd..0xcd5

    /** 0x296fc..0x29704 and 0x29c4c..0x29c54. No buffer reset here. */
    void enterReplay(){special=playback=true;read=0;}
    /** 0x29514..0x29520: the normal intro exit does not clear buffer words here. */
    void exitOpening(){special=playback=false;read=write=0;}
    /** 0x3e920..0x3e938; 0x446a0..0x446b0 when its clear argument is set. */
    void clearHistory(){java.util.Arrays.fill(words,0);read=write=0;}
    /** Live inputs are provided by the caller; this records or replays raw flags. */
    void advance(){
        if(playback){
            // Each changed flag clears its corresponding edge-consumed latch.
            int next=words[read]&MASK;
            consumed &= ~(input^next);
            input=next;
            // Preserve original wrap order, including write==0.
            if(++read>=CAPACITY)read=0;
            if(read>=write)read-=write;
        }else{
            words[write]=(words[write]&~MASK)|(input&MASK);
            write=(write+1)&(CAPACITY-1);
        }
    }
}
