package io.monazite.snakes;

import java.util.Arrays;

final class OpeningFramebufferStagesTest {
  static int rgb(int[] p,int n){return OriginalFrameBuffer.unpack444(p[n]);}
  static void eq(int a,int b){if(a!=b)throw new AssertionError(String.format("%04x != %04x",a,b));}
  static int[] blank(){int[] r=new int[8];Arrays.fill(r,-1);return r;}
  public static void main(String[] args){
    OpeningFramebufferStages stages=new OpeningFramebufferStages();
    int[] p=new int[8],world=blank(),text=blank();
    world[0]=0xfff;world[1]=0x888; text[1]=0xfff; text[2]=0x888;
    int[] gray={0,0,1,2,3,4,5,6,7,8,9,10,11,12,13,15};
    for(int frame=0;frame<16;frame++){
      eq(stages.nextFadeFactor(),frame);
      // Deliberately submit multiple frames at one unchanged opening state:
      // a renderer that derived its fade factor from the logic tick fails.
      stages.submit(p,1,world,text);
      eq(rgb(p,0),gray[frame]*0x111);
      eq(rgb(p,1),rgb(p,0)); // same post palette for text-on-world and world
      eq(rgb(p,2),OriginalFrameBuffer.multiply444(0x888,frame));
    }
    eq(stages.commits(),16);
    world=blank();text=blank();world[0]=0x888;
    stages.submit(p,2,world,text);
    eq(rgb(p,0),0x888); // current painter writes after decay
    eq(rgb(p,1),0xddd); // previous text goes through the same decay as prior world
    eq(rgb(p,2),0x777);
    world=blank();text=blank();text[2]=0xfff;
    stages.submit(p,2,world,text);
    eq(rgb(p,0),0x777); eq(rgb(p,1),0xccc); eq(rgb(p,2),0xfff);
    stages.submit(p,1,blank(),blank());
    for(int c:p)eq(c,0);
    System.out.println("SIS_OPENING_RGB444_FRAME_STAGES_PASS");
  }
}
