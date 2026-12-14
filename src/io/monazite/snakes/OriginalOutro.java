package io.monazite.snakes;

/** Research transcription of the common state-6 branch at 2994c..29f58.
 * The caller provides original UI-active and timer-active conditions.
 * Each call represents one world update, not one display frame.
 * Runtime movement and framebuffer semantics are not integrated.
 */
final class OriginalOutro {
    private int phase, counter, offset, updates;
    private int framebufferWrite=-1, overlayWrite=-1;
    private boolean levelFlag, clearRepeat, finished;
    int phase(){return phase;}
    int counter(){return counter;}
    int offset(){return offset;}
    int updates(){return updates;}
    int framebufferModeWrite(){return framebufferWrite;}
    int overlayModeWrite(){return overlayWrite;}
    boolean levelFlag(){return levelFlag;}
    boolean clearRepeat(){return clearRepeat;}
    boolean active(){return !finished;}
    void advance(boolean scoreDisplayActive, boolean timerActive, Runnable world, Runnable camera){
        framebufferWrite=overlayWrite=-1;clearRepeat=false;
        if(finished)return;
        int p=phase;
        int delta=p==0?8:p==3||p==4?24:16;
        offset=(offset+delta)&4095;
        if(p==0){
            clearRepeat=true;
            if(counter==0)counter=1;
            else if(!scoreDisplayActive){counter=0;phase=1;}
        }else if(p==1){
            clearRepeat=true;
            if(counter==0)overlayWrite=1;
        }else if(p==2){
            if(counter==0){framebufferWrite=1;overlayWrite=2;}
            levelFlag=true;
        }
        world.run();camera.run();updates++;
        if(p==0)return;
        if(p==1||p==2){
            if(++counter==16){phase++;counter=0;}
            return;
        }
        if(p==3){
            if(counter<16)counter++;
            if(counter==16)clearRepeat=true;
            if(++counter>=48){phase=timerActive?4:5;counter=0;}
        }else if(p==4){
            if(counter<16)counter++;
            int old=counter++;
            if(old>=48){clearRepeat=true;phase=5;counter=0;}
        }else{
            if(counter==48)clearRepeat=true;
            if(counter==80)overlayWrite=3;
            if(counter<16)counter++;
            if(++counter>=96){clearRepeat=true;finished=true;phase=6;counter=0;}
        }
    }
}
