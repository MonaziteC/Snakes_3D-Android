package io.monazite.snakes;
import java.nio.file.*;
import java.util.*;
class CameraLifecycleTest {
    public static void main(String[] args)throws Exception{
        int n=0;
        for(String line:Files.readAllLines(Paths.get("verification/camera-lifecycle-0.9.csv"))){
            int[] a=Arrays.stream(line.split(",")).mapToInt(Integer::parseInt).toArray();
            assert OriginalCameraTarget.cycleMode(a[0])==a[1];assert a[2]==0&&a[3]==1;n++;
        }
        OriginalCamera.State s=new OriginalCamera.State();int[] c=OriginalCameraTarget.initialize(s);
        int[] a=Arrays.stream(Files.readString(Paths.get("verification/camera-init-0.9.csv")).trim().split(",")).mapToInt(Integer::parseInt).toArray();
        assert s.view.f178==a[0]&&s.g18c==a[1];
        assert Arrays.equals(c,Arrays.copyOfRange(a,2,18));
        assert Arrays.equals(OriginalView.identity(),Arrays.copyOfRange(a,18,34));
        System.out.println("Camera lifecycle: "+n+" mode cycles and 34 constructor field/matrix words match ARM.");
    }
}
