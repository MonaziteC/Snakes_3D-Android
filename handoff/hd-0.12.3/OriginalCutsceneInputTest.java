package io.monazite.snakes;

import java.util.Random;
class OriginalCutsceneInputTest {
    public static void main(String[] args){
        Random rng=new Random(0x40e14);
        int cases=0;
        // Independent bitwise reference of the ARM loop, including cursor boundary.
        for(int w=0;w<512;w++){
            OriginalCutsceneInput p=new OriginalCutsceneInput();
            for(int j=0;j<512;j++)p.words[j]=rng.nextInt();
            p.write=w;p.enterReplay();p.input=rng.nextInt(512);p.consumed=rng.nextInt(512);
            int rd=0,mask=p.input,latch=p.consumed;
            for(int i=0;i<1025;i++){
                int word=p.words[rd];
                for(int bit=0;bit<9;bit++){
                    int k=1<<bit;
                    if((word&k)!=(mask&k)){mask=(mask&~k)|(word&k);latch&=~k;}
                }
                rd++;if(rd>=512)rd=0;if(rd>=w)rd-=w;
                p.advance();
                assert p.read==rd&&p.input==mask&&p.consumed==latch;
                cases++;
            }
        }
        OriginalCutsceneInput p=new OriginalCutsceneInput();
        for(int i=0;i<1024;i++){
            int idx=i&511,upper=rng.nextInt()&~511;
            p.words[idx]=upper;p.input=rng.nextInt(512);p.advance();
            assert p.words[idx]==(upper|p.input)&&p.write==((i+1)&511);
            cases++;
        }
        p.clearHistory();p.enterReplay();
        for(int i=0;i<133;i++){p.advance();assert p.input==0;}
        p.exitOpening();assert !p.special&&!p.playback&&p.read==0&&p.write==0;
        System.out.println("Input prefix: "+cases+" record/replay reference checks, 133 neutral intro updates, and exit reset passed.");
    }
}
