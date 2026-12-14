package io.monazite.snakes;
import java.nio.file.*;
import java.util.*;
class CameraSpecialTest {
    public static void main(String[] args)throws Exception{
        int n=0;
        for(String line:Files.readAllLines(Paths.get("verification/camera-special-0.10.csv"))){
            int[] a=Arrays.stream(line.split(",")).mapToInt(Integer::parseInt).toArray();
            OriginalTerrainMatrices.State ts=new OriginalTerrainMatrices.State();ts.mode=a[0];ts.width=a[2];ts.centerX=a[4];ts.bend=a[7];ts.remaining=4;ts.deforming=true;OriginalTerrainMatrices.update(ts);
            OriginalCameraTarget.Terrain t=new OriginalCameraTarget.Terrain();t.mode=a[0];t.width=a[2];t.height=a[3];t.centerX=a[4];t.centerZ=a[5];t.header=a[6];t.originX=t.centerX<<12;t.originZ=t.centerZ<<12;t.deforming=ts.deforming;t.bend=ts.bend;t.columns=ts.columns;
            OriginalCameraTarget.Body b=new OriginalCameraTarget.Body();b.weight=a[8];b.yawOffset=a[9];System.arraycopy(a,13,b.position,0,3);System.arraycopy(a,16,b.positionDelta,0,3);System.arraycopy(a,19,b.angles,0,3);System.arraycopy(a,22,b.angleDelta,0,3);
            OriginalCameraSpecial.Inputs in=new OriginalCameraSpecial.Inputs();in.objectType=a[10];in.objectPosition=Arrays.copyOfRange(a,25,29);in.tailPosition=Arrays.copyOfRange(a,29,32);in.tailAngles=Arrays.copyOfRange(a,32,34);in.levelTarget=Arrays.copyOfRange(a,34,38);
            OriginalCamera.State s=new OriginalCamera.State();s.mode=99;s.dispatch=a[1];OriginalView.Fields f=s.view;CameraChainTest.set(f,a,38);int[] c=Arrays.copyOfRange(a,55,71);
            int[] result=OriginalCameraTarget.completeView(s,false,6,false,240,320,b,t,c,in);
            CameraChainTest.check(CameraChainTest.get(f),Arrays.copyOfRange(a,71,88),n,"dispatch "+a[1]+" fields");CameraChainTest.check(OriginalView.view108(f),Arrays.copyOfRange(a,88,104),n,"view108");CameraChainTest.check(result,Arrays.copyOfRange(a,104,120),n,"final48");n++;
        }
        int k=0;for(String line:Files.readAllLines(Paths.get("verification/level-camera-target-0.10.csv"))){
            int[] a=Arrays.stream(line.split(",")).mapToInt(Integer::parseInt).toArray();OriginalCameraSpecial.LevelRecord[] records=new OriginalCameraSpecial.LevelRecord[512];
            for(int i=2;i<106;i+=13){OriginalCameraSpecial.LevelRecord r=new OriginalCameraSpecial.LevelRecord();r.active=a[i+1]!=0;r.flag52=a[i+2]!=0;r.flag53=a[i+3]!=0;r.type=a[i+4];r.position=Arrays.copyOfRange(a,i+5,i+9);r.alternate=Arrays.copyOfRange(a,i+9,i+13);records[a[i]]=r;}
            CameraChainTest.check(OriginalCameraSpecial.levelTarget(records,a[0],a[1]!=0),Arrays.copyOfRange(a,106,110),k++,"level target");
        }
        System.out.println("Level target: "+k+" original ARM selections passed.");
        System.out.println("Special camera: "+n+" original ARM dispatches; "+(n*49)+" fields and matrix words passed.");
    }
}
