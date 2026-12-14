package io.monazite.snakes;
class PresentationDraftTest {
    public static void main(String[] args){
        for(boolean timer:new boolean[]{false,true}){
            OriginalOutro o=new OriginalOutro();int[] n={0,0};
            Runnable w=()->n[0]++,c=()->{assert n[0]==n[1]+1;n[1]++;};
            o.advance(true,timer,w,c);
            assert o.phase()==0&&o.counter()==1;
            for(int i=0;i<4;i++)o.advance(true,timer,w,c);
            o.advance(false,timer,w,c);
            assert o.phase()==1&&o.counter()==0;
            for(int i=0;i<16;i++)o.advance(false,timer,w,c);
            assert o.phase()==2&&o.counter()==0;
            o.advance(false,timer,w,c);
            assert o.levelFlag()&&o.framebufferModeWrite()==1;
            for(int i=1;i<16;i++)o.advance(false,timer,w,c);
            assert o.phase()==3;
            int guard=0;boolean saw4=false;
            while(o.active()&&guard++<200){o.advance(false,timer,w,c);saw4|=o.phase()==4;}
            assert !o.active()&&saw4==timer&&n[0]==n[1]&&n[0]==o.updates();
        }
        for(float row:new float[]{1,.8660254f}){
            assert PresentationMath.visibility(0,0,row,14)==1;
            assert PresentationMath.visibility(14,0,row,14)==0;
            assert PresentationMath.visibility(0,14*row,row,14)<1e-6f;
            float prev=1;
            for(int i=0;i<=300;i++){
                float v=PresentationMath.visibility(11+i*.01f,0,row,14);
                assert v<=prev+1e-6&&prev-v<.006f;prev=v;
            }
        }
        for(int i=0;i<=13;i++){
            int c=i*17*0x10100+Math.min(15,8+i)*17;
            assert PresentationMath.inversePathColor(PresentationMath.inversePathColor(c))==c;
        }
        for(float h:new float[]{610,800,1200})assert PresentationMath.previewBottom(h)>PresentationMath.previewTop();
        System.out.println("Draft: six-phase callback continuity, optional timer phase, smooth distance attenuation, complementary path colors and preview layout passed.");
    }
}
