package io.monazite.snakes;
import java.nio.file.*;
class OriginalCutsceneSteeringTest {
    public static void main(String[] args) throws Exception {
        int count=0;
        for(String row:Files.readAllLines(Paths.get(args[0]))) {
            if(row.startsWith("current"))continue;
            String[] a=row.split(",");int[] v=new int[a.length];
            for(int i=0;i<a.length;i++)v[i]=Integer.parseInt(a[i]);
            OriginalCutsceneSteering.Retry r=new OriginalCutsceneSteering.Retry(v[0],v[1],v[2]);
            r.attempts=v[3];
            assert r.next()==v[4]:row;
            assert r.side==v[5] && r.attempts==v[6]:row;
            count++;
        }
        assert count==1200;
        int gates=0;
        for(int f=0;f<16;f++)for(int face=0;face<2;face++)for(int contact=0;contact<2;contact++){
            int flags=((f&1)!=0?0x200:0)|((f&2)!=0?0x20000:0)|((f&4)!=0?0x1000000:0)|((f&8)!=0?0x2000000:0);
            boolean expected=((f&3)==3)||(contact!=0&&(f&(4<<face))!=0);
            assert OriginalCutsceneSteering.retryGate(flags,face,contact!=0)==expected;
            gates++;
        }
        OriginalCutsceneSteering.Retry r=new OriginalCutsceneSteering.Retry(0x82,0x82,0);
        int[] sequence={0x85,0x83,0x82,0x85,0x83,0x82};
        for(int d:sequence)assert r.next()==d;
        assert r.exhausted();
        System.out.println("OriginalCutsceneSteering: "+count+" original ARM block cases, "+gates+" retry-gate combinations, exhaustion OK");
    }
}
