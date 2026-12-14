package io.monazite.snakes;
import java.nio.file.*;
import java.util.*;
class ProjectionTest {
    public static void main(String[] args)throws Exception{
        int n=0;for(String line:Files.readAllLines(Paths.get("verification/projection-0.10.csv"))){
            int[] a=Arrays.stream(line.split(",")).mapToInt(Integer::parseInt).toArray();OriginalProjection.Bounds b=new OriginalProjection.Bounds();b.maxX=a[3];b.maxY=a[4];b.minX=a[5];b.minY=a[6];b.minW=a[7];b.maxW=a[8];
            OriginalProjection.Vertex v=OriginalProjection.project(Arrays.copyOfRange(a,9,13),Arrays.copyOfRange(a,13,29),Arrays.copyOfRange(a,29,45),Arrays.copyOfRange(a,45,61),b,a[0]!=0,a[1]!=0,a[2]);
            CameraChainTest.check(v.v,Arrays.copyOfRange(a,61,65),n,"projected vertex");assert v.flags==a[65]:"flags "+n+" "+v.flags+" vs "+a[65];n++;
        }System.out.println("Projection: "+n+" original ARM cases, "+n*5+" vertex/clip words passed.");
    }
}
