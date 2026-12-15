package io.monazite.snakes;

/** S60 state7 phases3–6 and state16; one update per fixed-world callback. */
final class EpiloguePostlude {
    private static final int RECAP_END=111;
    // E32 table at 0x7df70-0x8000: (locale id, 1=20px row; 2=30px row).
    static final int[] CREDITS_IDS={
      220,10,10,221,14,10,10,222,15,10,10,223,16,19,17,18,39,22,20,21,
      23,26,24,25,50,10,10,224,225,27,28,42,49,10,226,29,10,227,30,10,
      228,43,31,32,33,40,44,41,34,10,10,229,230,10,38,46,47,48,51
    };
    // Keep the sizes pinned to the native row table, not inferred from English names.
    private static final int[] CREDITS_ROWS={
      1,1,1,1,2,1,1,1,2,1,1,1,2,2,2,2,2,2,2,2,
      2,2,2,2,2,1,1,1,1,2,2,2,2,2,1,2,1,1,2,1,
      1,2,2,2,2,2,2,2,2,1,1,1,1,1,2,2,2,2,2
    };
    int ticks;
    final int score;
    final int elapsedSeconds; // -1: existing save has no measured historical data.
    final int creditsEnd;
    EpiloguePostlude(int score,int elapsedSeconds,java.util.function.IntFunction<String> strings) {
        this.score=score;this.elapsedSeconds=elapsedSeconds;
        int end=320;
        for (int i=0;i<CREDITS_IDS.length;i++) {
            if (hasCreditRow(i,strings.apply(CREDITS_IDS[i]))) end+=rowHeight(i);
        }
        creditsEnd=(end+30)/2+1;
    }
    static int rowHeight(int i) { return CREDITS_ROWS[i]==1 ? 20 : 30; }
    static boolean hasCreditRow(int i,String s) { return CREDITS_IDS[i]==10 || (!s.isEmpty() && !s.startsWith("qtn_")); }
    boolean credits() { return ticks>=RECAP_END; }
    int creditsTick() { return ticks-RECAP_END; }
    boolean advance() { return ++ticks>=RECAP_END+creditsEnd; }
    int shadeAt(int start) { return Math.max(0,Math.min(15,ticks-start)); }
    static int ramp(int n,int tick) { return (int)((long)n*Math.max(0,Math.min(16,tick))/16); }
    int elapsedDisplay() { return ramp(elapsedSeconds,ticks-16); }
    int scoreDisplay() { return ramp(score,ticks-32); }
    float fill() { return Math.max(0,Math.min(16,ticks-16))/16f; }
    int backdropShade() { return ticks<96 ? 15 : Math.max(0,15-(ticks-96)); }
}
