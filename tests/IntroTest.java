package io.monazite.snakes;
import java.nio.file.*;
class IntroTest {
    public static void main(String[] args)throws Exception{
        OriginalIntro intro=new OriginalIntro();int i=0;
        for(String l:Files.readAllLines(Paths.get("verification/intro-trace-0.6.csv")).subList(1,135)){
            String[] v=l.split(",");int[] n=new int[v.length];for(int j=0;j<n.length;j++)n[j]=Integer.parseInt(v[j]);
            assert intro.totalUpdates()==n[0] && intro.phase()==n[1] && intro.counter()==n[2] && intro.offset()==n[3]:l;
            assert intro.levelFlag()==(n[4]==1) && intro.framebufferModeWrite()==n[5]:l;
            int[] m=intro.rotationYQ12(0);assert m[2]==n[6] && m[0]==n[7] && m[8]==-n[6] && m[10]==n[7]:l;
            assert intro.clearEngineC09c()==(i==80);
            if(i++<133)intro.advanceOneUpdate();
        }
        assert !intro.active();intro.advanceOneUpdate();assert intro.totalUpdates()==133 && intro.framebufferModeWrite()==-1;
        int count=0;
        for(String l:Files.readAllLines(Paths.get("verification/intro-trig-0.6.csv")).subList(1,4097)){
            String[] v=l.split(",");int a=Integer.parseInt(v[0]);assert OriginalIntro.trig(a,false)==Integer.parseInt(v[1]):l;assert OriginalIntro.trig(a,true)==Integer.parseInt(v[2]):l;count++;
        }
        assert count==4096;System.out.println("Intro: 134 state snapshots, 4096 Q12 sine/cosine pairs match extracted-table reference. Runtime integration pending.");
    }
}
