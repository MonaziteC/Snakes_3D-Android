package io.monazite.snakes;
import java.nio.file.*;
import java.util.*;
class CameraChainTest {
    static void set(OriginalView.Fields f,int[] a,int i){f.f168=a[i++];f.f16c=a[i++];f.f170=a[i++];f.f178=a[i++];f.f17c=a[i++];f.f180=a[i++];f.f184=a[i++];f.f190=a[i++];f.f194=a[i++];f.f198=a[i++];f.f1a0=a[i++];f.f1a4=a[i++];f.f1a8=a[i++];f.f1b0=a[i++];f.f1b4=a[i++];f.f1b8=a[i++];f.f1c0=a[i];}
    static int[] get(OriginalView.Fields f){return new int[]{f.f168,f.f16c,f.f170,f.f178,f.f17c,f.f180,f.f184,f.f190,f.f194,f.f198,f.f1a0,f.f1a4,f.f1a8,f.f1b0,f.f1b4,f.f1b8,f.f1c0};}
    static void check(int[] a,int[] exp,int n,String field){assert Arrays.equals(a,exp):"case "+n+" "+field+" actual "+Arrays.toString(a)+" expected "+Arrays.toString(exp);}
    public static void main(String[] args)throws Exception{
        int n=0;
        for(String line:Files.readAllLines(Paths.get("verification/camera-chain-0.9.csv"))){
            int[] a=Arrays.stream(line.split(",")).mapToInt(Integer::parseInt).toArray();
            OriginalTerrainMatrices.State ts=new OriginalTerrainMatrices.State();ts.mode=a[0];ts.width=a[4];ts.centerX=a[6];ts.bend=a[12];ts.increment=a[13];ts.remaining=a[14];ts.deforming=a[11]!=0;OriginalTerrainMatrices.update(ts);
            OriginalCameraTarget.Terrain t=new OriginalCameraTarget.Terrain();t.mode=a[0];t.width=a[4];t.height=a[5];t.centerX=a[6];t.centerZ=a[7];t.header=a[8];t.originX=a[9];t.originZ=a[10];t.deforming=ts.deforming;t.bend=ts.bend;t.columns=ts.columns;
            OriginalCameraTarget.Body b=new OriginalCameraTarget.Body();b.weight=a[15];b.yawOffset=a[16];System.arraycopy(a,19,b.position,0,3);System.arraycopy(a,22,b.positionDelta,0,3);System.arraycopy(a,25,b.angles,0,3);System.arraycopy(a,28,b.angleDelta,0,3);
            OriginalCamera.State s=new OriginalCamera.State();s.mode=a[1];s.dispatch=a[1]==0?1:a[1]==10?2:0;set(s.view,a,31);
            int[] c=Arrays.copyOfRange(a,48,64);if(a[17]!=0)OriginalCameraTarget.reset(s,true,a[1]);
            int[] result=OriginalCameraTarget.completeView(s,true,a[1],a[17]!=0||a[18]!=0,a[2],a[3],b,t,c);
            check(get(s.view),Arrays.copyOfRange(a,64,81),n,"fields");check(c,Arrays.copyOfRange(a,81,97),n,"C8");check(OriginalView.view108(s.view),Arrays.copyOfRange(a,97,113),n,"view108");check(result,Arrays.copyOfRange(a,113,129),n,"final48");n++;
        }
        System.out.println("Camera chain: "+n+" full ARM executions including all four normal camera modes; "+(n*65)+" field/matrix words passed.");
    }
}
