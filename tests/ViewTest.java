package io.monazite.snakes;
import java.nio.file.*;
import java.util.*;
class ViewTest {
    public static void main(String[] args)throws Exception{
        byte[] table=Files.readAllBytes(Paths.get("verification/framebuffer-lut-0.7.bin"));
        assert table.length==262144;
        for(int i=0;i<65536;i++){
            int mul=(table[2*i]&255)|((table[2*i+1]&255)<<8);
            int add=(table[131072+2*i]&255)|((table[131073+2*i]&255)<<8);
            assert OriginalFrameBuffer.multiply444(i&4095,i>>>12)==mul:i;
            assert OriginalFrameBuffer.add444(i&4095,i>>>12)==add:i;
        }
        int[] words=new int[4096];for(int i=0;i<4096;i++)words[i]=OriginalFrameBuffer.pack444(i)|0xff000000;
        OriginalFrameBuffer.beforeDraw(words,words.length*4,2,false);
        for(int i=0;i<4096;i++)assert words[i]==OriginalFrameBuffer.pack444(OriginalFrameBuffer.multiply444(i,14)):i;
        for(int n=0;n<14;n++)OriginalFrameBuffer.beforeDraw(words,words.length*4,2,false);
        for(int i:words)assert i==0;
        Arrays.fill(words,-1);OriginalFrameBuffer.beforeDraw(words,36,1,false);for(int i=0;i<8;i++)assert words[i]==0;assert words[8]==-1;
        int count=0;for(String line:Files.readAllLines(Paths.get("verification/view-matrix-0.7.csv"))){
            String[] s=line.split(",");int[] a=Arrays.stream(s).mapToInt(Integer::parseInt).toArray();
            OriginalView.Fields f=new OriginalView.Fields();f.f168=a[0];f.f16c=a[1];f.f170=a[2];f.f178=a[3];f.f17c=a[4];f.f180=a[5];f.f184=a[6];f.f190=a[7];f.f194=a[8];f.f198=a[9];f.f1a0=a[10];f.f1a4=a[11];f.f1a8=a[12];f.f1b0=a[13];f.f1b4=a[14];f.f1b8=a[15];f.f1c0=a[16];
            assert Arrays.equals(OriginalView.view108(f),Arrays.copyOfRange(a,17,33)):line;
            assert Arrays.equals(OriginalView.final48(f,Arrays.copyOfRange(a,33,49)),Arrays.copyOfRange(a,49,65)):line;count++;
        }
        assert count==512;
        assert OriginalView.angleDelta(4090,6)==12;assert OriginalView.angleDelta(0,2048)==2048;assert OriginalView.angleDelta(2048,0)==-2048;
        System.out.println("Framebuffer: 131072 LUT entries, 4096 mode-2 pixels, decay/clear checks passed; view: 512 pairs of Q12 matrix outputs.");
    }
}
