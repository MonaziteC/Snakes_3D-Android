package io.monazite.snakes;

import java.nio.file.*;
import java.util.*;

public class BriefingTest {
    static void check(boolean value,String message) {
        if(!value)throw new AssertionError(message);
    }
    static void scripts()throws Exception {
        Path assets=Path.of("assets");
        int pages=0;
        List<String> zh=Files.readAllLines(assets.resolve("lang/31"));
        List<String> en=Files.readAllLines(assets.resolve("lang/01"));
        for(String name:Files.readAllLines(assets.resolve("order"))) {
            if(!name.startsWith("intro"))continue;
            pages++;
            Path script=assets.resolve("original/"+name+".lsc");
            Game g;
            try(var board=Files.newInputStream(assets.resolve("maps/"+name));var lsc=Files.newInputStream(script)) {
                g=new Game(board,lsc,name,id->{},new Random(2));
            }
            int n=0;
            for(String raw:Files.readAllLines(script)) {
                if(!raw.startsWith("T"))continue;
                int slot=raw.charAt(1)-'1';
                int id=Integer.decode(raw.split(":")[1].trim())&4095;
                check(g.hintIds[slot]==id && id<zh.size() && id<en.size(),name+" text");
                n++;
            }
            check(g.training && n==7 && g.hintIds[7]==0 && g.hintIds[8]==0,name+" slots");
            if(name.equals("intro3"))check(en.get(g.hintIds[0]).startsWith("Follow the power"),"power path");
            if(name.equals("intro6"))check(zh.get(g.hintIds[0]).contains("裂缝"),"gap");
        }
        check(pages==15,"campaign order");
    }
    static void fit(int width,int height,int inset) {
        GameViewport v=GameViewport.create(width,height,0,inset,0,inset);
        int[] rect=SisPresentationMath.tutorialBounds(width,height,0,inset,v.width,v.height,v.unit);
        float linesEnd=BriefingLayout.textTop(v.width,v.height)+9*15*BriefingLayout.scale(v.width,v.height);
        check(linesEnd*v.unit+inset<rect[1] && rect[3]<=height-inset,"text overlap");
        int w=rect[2]-rect[0],h=rect[3]-rect[1];
        for(int angle=0;angle<360;angle+=5) {
            float[] vp=new float[16],data=new float[24];
            float s=(float)Math.sin(Math.toRadians(angle)),c=(float)Math.cos(Math.toRadians(angle));
            vp[0]=c*height/width; vp[4]=s*height/width;
            vp[1]=-.65f*s; vp[5]=.65f*c;
            vp[3]=s*.3f;vp[7]=-c*.3f;vp[15]=4;vp[13]=-.42f;
            for(int j=0;j<4;j++){
                data[j*6]=(j&1)==0?-1:1;
                data[j*6+1]=j<2?-1:1;
            }
            BriefingLayout.fit(vp,data,data.length,width,height,w,h);
            float minX=1,maxX=-1,minY=1,maxY=-1;
            for(int j=0;j<24;j+=6) {
                float x=data[j],y=data[j+1],d=x*vp[3]+y*vp[7]+vp[15];
                float px=(x*vp[0]+y*vp[4]+vp[12])/d,py=(x*vp[1]+y*vp[5]+vp[13])/d;
                minX=Math.min(minX,px);maxX=Math.max(maxX,px);
                minY=Math.min(minY,py);maxY=Math.max(maxY,py);
            }
            check(Math.abs(maxX+minX)<.001f && Math.abs(maxY+minY)<.001f,"map centre");
            check(maxX<=.8401f && maxY<=.9001f,"clip");
            check(maxX>.839f || maxY>.899f,"unused map space");
            if(height>=width*1.8f)check(maxX>.8f,"small map");
        }
    }
    public static void main(String[] args)throws Exception {
        scripts();
        fit(709,1536,64);fit(1080,2400,95);fit(240,320,0);fit(1600,2560,72);fit(1440,1440,48);
        System.out.println("BriefingTest passed: 15 scripts and 360 viewport/angle cases");
    }
}
