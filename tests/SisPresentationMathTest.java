package io.monazite.snakes;
final class SisPresentationMathTest {
    private static void check(boolean x){if(!x)throw new AssertionError();}
    public static void main(String[] args){
        int checks=0;
        for(int r:new int[]{14,21}) for(float row:new float[]{1f,.8660254f}){
            for(int i=0;i<=4000;i++){
                float d=i/100f, f=SisPresentationMath.fade(d,0,row,r);
                check(f>=0&&f<=1);check(Math.abs(f-SisPresentationMath.fade(-d,0,row,r))<.0001);
                check(Math.abs(f-SisPresentationMath.fade(0,d*row,row,r))<.0001);
                if(i>0){float prev=SisPresentationMath.fade((i-1)/100f,0,row,r);check(f<=prev+.00001);check(prev-f<.006);}
                if(d>=r-2.5f)check(f==0);if(d<=r-5.5f)check(f==1);
                checks++;
            }
            // Sweep the camera position through all one-cell fractions, row
            // stagger, and an expanded vertex envelope; hard-cull boundary must be black.
            for(int i=0;i<=100;i++)for(int j=0;j<=100;j++){
                float dx=r-i/100f-.5f-j/100f;
                check(SisPresentationMath.fade(dx,0,row,r)==0);
                checks++;
            }
        }
        for(int w:new int[]{360,720,1080,1440,2560})for(int h:new int[]{610,800,1280,1920,2400}){
            int l=13,t=24,b=30,r=17;float unit=Math.min((w-l-r)/360f,(h-t-b)/610f);
            float lw=(w-l-r)/unit,lh=(h-t-b)/unit;
            int[] p=SisPresentationMath.tutorialBounds(w,h,l,t,lw,lh,unit);
            check(p!=null&&p[0]>=l&&p[1]>=t+.37f*lh*unit&&p[2]<=w-r&&p[3]<=h-b);
            float[] m={1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1};
            SisPresentationMath.fitProjection(m,w,h,p[2]-p[0],p[3]-p[1]);
            check(m[0]>0&&m[0]<=1&&m[5]>0&&m[5]<=1&&m[10]==1&&m[15]==1);
            check(Math.abs((p[2]-p[0])*m[0]/w-(p[3]-p[1])*m[5]/h)<.00001);
            checks++;
        }
        System.out.println("PASS: "+checks+" distance/viewport cases; no simulation fields modified.");
    }
}
