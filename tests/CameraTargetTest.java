package io.monazite.snakes;
import java.nio.file.*;
import java.util.*;
class CameraTargetTest {
    public static void main(String[] args)throws Exception{
        int n=0;
        for(String line:Files.readAllLines(Paths.get("verification/camera-target-0.9.csv"))){
            int[] a=Arrays.stream(line.split(",")).mapToInt(Integer::parseInt).toArray();
            OriginalCameraTarget.Terrain t=new OriginalCameraTarget.Terrain();
            t.mode=a[0];t.width=a[1];t.height=a[2];t.centerX=a[3];t.centerZ=a[4];t.header=a[5];t.originX=a[6];t.originZ=a[7];t.deforming=a[8]!=0;t.bend=a[9];
            OriginalCameraTarget.Body b=new OriginalCameraTarget.Body();b.weight=a[10];b.yawOffset=a[11];
            System.arraycopy(a,12,b.position,0,3);System.arraycopy(a,15,b.positionDelta,0,3);System.arraycopy(a,18,b.angles,0,3);System.arraycopy(a,21,b.angleDelta,0,3);
            t.columns=Arrays.copyOfRange(a,24,a.length-7);
            int[] p=OriginalCameraTarget.position(b,t),r=OriginalCameraTarget.angles(b,t);
            assert Arrays.equals(p,Arrays.copyOfRange(a,a.length-7,a.length-3)):"case "+n+" mode "+t.mode+" pos "+Arrays.toString(p)+" expected "+Arrays.toString(Arrays.copyOfRange(a,a.length-7,a.length-3));
            assert Arrays.equals(r,Arrays.copyOfRange(a,a.length-3,a.length)):"case "+n+" mode "+t.mode+" angles "+Arrays.toString(r)+" expected "+Arrays.toString(Arrays.copyOfRange(a,a.length-3,a.length));
            n++;
        }
        System.out.println("Camera target: "+n+" ARM getter pairs passed.");
    }
}
