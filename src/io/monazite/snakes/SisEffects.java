package io.monazite.snakes;

/** Recovered Work effect state. No gameplay state writes or Android dependency. */
final class SisEffects {
    final int[] amounts=new int[16], born=new int[16];
    int cursor,subtotal,lastCell=-100,pulse=-100,multiple;
    private int[] marks;
    private int stamp;
    static void reset(Game g){g.sisFX=null;}
    static void award(Game g,int points){
        if(points<=0)return;
        if(g.sisFX==null)g.sisFX=new SisEffects();
        SisEffects e=g.sisFX;
        if(g.ticks-e.lastCell>32 || e.lastCell>g.ticks)e.subtotal=0;
        int slot=e.cursor++ & 15;
        e.amounts[slot]=points*g.multi;e.born[slot]=e.lastCell=g.ticks;
        e.subtotal+=e.amounts[slot];
    }
    static void finishPath(Game g){
        if(g.sisFX==null)g.sisFX=new SisEffects();
        SisEffects e=g.sisFX;e.multiple=g.multi;e.pulse=g.ticks;
    }
    // Rebuild the occupancy map once per GL frame, without scanning the body per tile.
    static void mark(Game g){
        if(g.sisFX==null)g.sisFX=new SisEffects();
        SisEffects e=g.sisFX;
        if(e.marks==null||e.marks.length!=g.colors.length)e.marks=new int[g.colors.length];
        if(++e.stamp==0){java.util.Arrays.fill(e.marks,0);e.stamp=1;}
        if(g.runtimeCamera==null||g.over)return;
        for(int i=0;i<g.length;i++){
            int cell=g.body[i];
            if(cell>=0&&cell<e.marks.length)e.marks[cell]=e.stamp;
        }
    }
    private static int boost(int n,boolean channel){
        n&=15;
        return 17*Math.min(15,n+(channel?n:n>>1));
    }
    static int tint(Game g,int cell,int rgb,int route){
        SisEffects e=g.sisFX;
        if(e==null||e.marks==null||cell<0||cell>=e.marks.length||e.marks[cell]!=e.stamp)return rgb;
        boolean path=route>=0;
        int t=g.tile(cell);
        if(!path && t>=0 && t<4)return rgb;
        return (boost(rgb>>>20,path)<<16)|(boost(rgb>>>12,path)<<8)|boost(rgb>>>4,path);
    }
    static int plate(int age){return OriginalWhitePlatePose.pathTint(7-age);}
    static int light(Game g){
        if(g==null||g.completionScene==null)return 0;
        OrdinaryCompletionSequence s=g.completionScene;
        int k=Math.max(0,Math.min(15,s.phaseTicks));
        return s.phase==1?k:s.phase==2?15-k:0;
    }
}
