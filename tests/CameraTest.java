package io.monazite.snakes;
import java.nio.file.*;
import java.util.*;
class CameraTest {
    public static void main(String[] args)throws Exception{
        int n=0;
        for(String line:Files.readAllLines(Paths.get("verification/camera-front-0.8.csv"))){
            int[] a=Arrays.stream(line.split(",")).mapToInt(Integer::parseInt).toArray();
            OriginalCamera.State s=new OriginalCamera.State();s.mode=a[0];s.dispatch=a[1];s.view.f17c=a[13];s.view.f180=a[14];s.view.f184=a[15];
            OriginalCamera.front(s,a[2]!=0,a[3],a[4]!=0,a[5],a[6],Arrays.copyOfRange(a,7,10),Arrays.copyOfRange(a,10,13));
            OriginalView.Fields f=s.view;
            int[] actual={s.mode,s.dispatch,s.e254,s.e258,s.g18c,s.g100,s.g29c,s.g94,s.ga4,s.gdc,s.gf0,f.f168,f.f16c,f.f170,f.f178,f.f17c,f.f180,f.f184,f.f190,f.f1a0,f.f1a4,f.f1a8,f.f1b0};
            for(int i=0;i<actual.length;i++)assert actual[i]==a[16+i]:"case "+n+" field "+i+" actual "+actual[i]+" expected "+a[16+i]+" input "+line;
            assert Arrays.equals(s.projection88,Arrays.copyOfRange(a,16+actual.length,a.length)):"projection case "+n;
            n++;
        }
        int count=0;for(String line:Files.readAllLines(Paths.get("verification/camera-levels-0.8.csv")).subList(1,61)){
            String[] a=line.split(",");int mode=OriginalCamera.levelCameraByte(Files.readAllBytes(Paths.get("assets/original",a[0]+".dat")));
            assert mode==Integer.parseInt(a[2]):line;assert OriginalCamera.selectMode(0,true,mode)==Integer.parseInt(a[3]):line;count++;
        }
        System.out.println("Camera: "+n+" ARM front-end reference cases, "+count+" DAT camera fields passed.");
    }
}
