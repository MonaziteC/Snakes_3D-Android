package io.monazite.snakes;
import java.nio.file.*;
import java.util.*;
class TerrainMatrixTest {
    public static void main(String[] args)throws Exception{
        int n=0,words=0;
        for(String line:Files.readAllLines(Paths.get("verification/terrain-matrix-0.9.csv"))){
            int[] a=Arrays.stream(line.split(",")).mapToInt(Integer::parseInt).toArray();
            OriginalTerrainMatrices.State s=new OriginalTerrainMatrices.State();s.mode=a[0];s.width=a[1];s.centerX=a[2];s.bend=a[3];s.increment=a[4];s.remaining=a[5];s.deforming=a[6]!=0;
            OriginalTerrainMatrices.update(s);
            assert s.bend==a[7]&&s.remaining==a[8]&&s.deforming==(a[9]!=0):"state case "+n;
            for(int i=0;i<s.columns.length;i++)assert s.columns[i]==a[i+10]:"case "+n+" mode "+s.mode+" bend "+s.bend+" word "+i+" actual "+s.columns[i]+" expected "+a[i+10];
            n++;words+=s.columns.length;
        }
        System.out.println("Terrain: "+n+" ARM matrix generation cases, "+words+" words passed.");
    }
}
