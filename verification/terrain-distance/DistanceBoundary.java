package io.monazite.snakes;
final class DistanceBoundary {
    public static void main(String[] args){
        SisTerrainDistance s=new SisTerrainDistance();
        float[] buf=new float[36];
        float[] m=new float[16];m[3]=-0.5f;m[7]=0.25f;m[11]=1f;m[15]=2f;
        assert SisTerrainDistance.depth(m,2,3,4)==23552;
        int[][] nativeCases={{3072,15},{4096,15},{8192,13},{16384,10},{24576,7},
            {28672,5},{32768,4},{36864,2},{37376,2},{41000,0}};
        for(int[] v:nativeCases)assert SisTerrainDistance.fog(v[0])==v[1] : v[0];
        assert SisTerrainDistance.rgb(0xff00ff,15)==0xff00ff;
        assert SisTerrainDistance.rgb(0xff00ff,0)==0;
        for(int i=0;i<3;i++)s.triW[i]=37376;
        assert s.finishTriangle(buf,18)==18;
        s.triW[2]++;assert s.finishTriangle(buf,18)==0;
        for(int i=0;i<3;i++)s.triW[i]=3060;
        assert s.finishTriangle(buf,18)==0;
        s.triW[1]=4000;assert s.finishTriangle(buf,18)==18;
        s.triW[2]=4000;assert s.finishTriangle(buf,18)==36;
        assert s.finishLine(buf,6,37376)==6;assert s.finishLine(buf,12,37377)==0;
        assert s.finishLine(buf,6,3072)==6;assert s.finishLine(buf,12,37376)==12;
        assert s.finishLine(buf,6,3071)==6;assert s.finishLine(buf,12,3071)==0;
        int[][] aspects={{240,320,37376},{768,1024,37376},{1080,1920,42522},
            {1080,2340,45292},{1440,3120,45292},{1080,2400,45609},{1280,2856,45659},
            {1080,2520,46197},{1080,2880,46197},{1000,1600,40806},
            {1968,2184,37376},{1024,768,37376},{1600,1000,37376}};
        for(int[] v:aspects) {
            s.viewport(v[0],v[1]);
            int far=v[2];
            assert !s.clipsFar(far) && s.clipsFar(far+1):v[0]+"x"+v[1];
            assert s.fogAt(far)==SisTerrainDistance.fog(SisTerrainDistance.FAR);
            int fog=15;
            for(int d=SisTerrainDistance.NEAR;d<=far;d++){
                int next=s.fogAt(d); assert next<=fog; fog=next;
            }
            java.util.Arrays.fill(s.triW,far);
            assert s.finishTriangle(buf,18)==18;
            s.triW[2]++;
            assert s.finishTriangle(buf,18)==0;
            assert s.finishLine(buf,6,3072)==6;
            assert s.finishLine(buf,12,far)==12;
            assert s.finishLine(buf,6,far)==6;
            assert s.finishLine(buf,12,far+1)==0;
        }
        System.out.println("native fog, near/far primitive boundaries and 13 aspect/resolution cases passed");
    }
}
