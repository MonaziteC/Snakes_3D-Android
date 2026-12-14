package io.monazite.snakes;
import java.nio.file.*;
import java.util.*;
class IntroCameraChainTest {
    public static void main(String[] args)throws Exception{
        int n=0;OriginalIntroCamera c=null;OriginalCameraTarget.Terrain t=null;
        for(String line:Files.readAllLines(Paths.get("verification/intro-camera-chain-0.10.csv"))){
            int[] a=Arrays.stream(line.split(",")).mapToInt(Integer::parseInt).toArray();
            if(a[1]==0){c=new OriginalIntroCamera();OriginalTerrainMatrices.State ts=new OriginalTerrainMatrices.State();ts.mode=a[0];ts.width=a[2];ts.centerX=a[4];ts.bend=a[7];ts.remaining=4;ts.deforming=true;OriginalTerrainMatrices.update(ts);
                t=new OriginalCameraTarget.Terrain();t.mode=a[0];t.width=a[2];t.height=a[3];t.centerX=a[4];t.centerZ=a[5];t.header=a[6];t.originX=t.centerX<<12;t.originZ=t.centerZ<<12;t.deforming=ts.deforming;t.bend=ts.bend;t.columns=ts.columns;}
            OriginalCameraTarget.Body b=new OriginalCameraTarget.Body();b.weight=a[8];b.yawOffset=a[9];System.arraycopy(a,10,b.position,0,3);System.arraycopy(a,13,b.positionDelta,0,3);System.arraycopy(a,16,b.angles,0,3);System.arraycopy(a,19,b.angleDelta,0,3);
            if(a[1]==0)c.begin(6,240,320,b,t);else c.advance(6,true,240,320,b,t);
            CameraChainTest.check(CameraChainTest.get(c.camera.view),Arrays.copyOfRange(a,22,39),n,"intro fields");CameraChainTest.check(c.final48,Arrays.copyOfRange(a,39,55),n,"intro matrix");
            if(a[1]==133){assert c.camera.view.f1b4==0;assert c.intro.lastCameraOffset()==1;assert c.framebufferMode==1;}
            if(a[1]==100)assert c.framebufferMode==2;n++;
        }
        System.out.println("Intro camera chain: "+n+" consecutive ARM calls across 3 terrain modes, "+(n*33)+" words passed.");
    }
}
