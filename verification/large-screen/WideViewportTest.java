package io.monazite.snakes;
import java.util.*;

final class WideViewportTest {
    private static void check(boolean yes,String name) {
        if(!yes)throw new AssertionError(name);
    }
    private static void close(float a,float b,String name) {
        check(Math.abs(a-b)<.0003f,name+" ("+a+", "+b+")");
    }
    private static boolean overlap(RectF a,RectF b) {
        return a.l<b.r && a.r>b.l && a.t<b.b && a.b>b.t;
    }
    private static void physicalBounds(RectF a,GameViewport v) {
        check(a.l>=0&&a.t>=0&&a.r<=v.width+.0001f&&a.b<=v.height+.0001f,
                "escaped safe area");
    }
    private static void test(String name,int w,int h,int left,int top,int right,int bottom,
            float density,boolean wide) {
        GameViewport v=GameViewport.create(w,h,left,top,right,bottom,density);
        check(v!=null&&v.wideLayout==wide,name+" class");
        Main host=new Main();Main.Hud hud=host.hud;hud.viewport=v;hud.W=v.width;hud.H=v.height;Canvas canvas=new Canvas();
        hud.drawPad(canvas);
        Set<TouchControls.Action> unique=EnumSet.noneOf(TouchControls.Action.class);
        check(hud.bounds.size()==11&&canvas.rects.size()==22,name+" all buttons rendered");
        for(int i=0;i<hud.bounds.size();i++){
            RectF hit=hud.bounds.get(i);
            TouchControls.Action action=hud.playBindings.get(i);
            check(unique.add(action),name+" control duplicated");
            physicalBounds(hit,v);
            float[] ink=canvas.rects.get(i*2);
            close(ink[0],hit.l,"ink left"); close(ink[1],hit.t,"ink top");
            close(ink[2],hit.r,"ink right"); close(ink[3],hit.b,"ink bottom");
            for(int j=i+1;j<hud.bounds.size();j++)
                check(!overlap(hit,hud.bounds.get(j)),name+" intersecting hit boxes");
            float x=v.x(left+v.unit*(hit.l+hit.r)*.5f);
            float y=v.y(top+v.unit*(hit.t+hit.b)*.5f);
            check(hit.contains(x,y),name+" pixel transform");
            switch(action){
                case LEFT: case RIGHT: case SLOW: case BOOST: case LOOK_LEFT: case LOOK_RIGHT:
                    hud.startVirtualPadTouch(i,action,x,y,0,hit);
                    check(host.pressed==action,name+" mapped to wrong immediate action");break;
                case HARD_LEFT: case HARD_RIGHT:
                    hud.startVirtualPadTouch(i,action,x,y,0,hit);
                    check(host.swiped==action,name+" mapped to wrong fast action");break;
                default:
                    hud.startVirtualPadTouch(i,action,x,y,0,hit);
                    check(hud.playTouches.get(i).action==action
                            &&hud.playTouches.get(i).virtualBounds==hit,name+" release action hit");
            }
        }
        PlayHudLayout layout=v.playHud;
        for(PlayHudLayout.Key key:layout.pad) {
            check(layout.padStatusBottom<=key.y,name+" status overlaps control");
            if(wide)check(key.x+key.w<=v.width*.5f || key.x>=v.width*.5f,
                    name+" control hides game center");
        }
        PlayStatusPlacement status=layout.padStatus;
        check(status.clockLeft>=0&&status.boostLeft+46*status.barScale<=v.width,
               name+" clipped bottom HUD");
        OpeningHudPlacement opening=new OpeningHudPlacement(v.width,v.height,status,v.inkScaleLimit());
        check(opening.originalLeft>=0&&opening.originalTop>=0
                &&opening.originalTop+320*opening.scale<=v.height+.0003f,
                name+" clipped intro");
        if(wide) {
            check(opening.scale*v.unit/density<=2.1501f,name+" intro size cap");
            check(v.menuScale(99)*v.unit/density<=2.4001f,name+" menu size cap");
        } else {
            float span=Math.min(v.width,540f),leftPad=(v.width-span)*.5f+14f;
            float rightPad=leftPad+span-28f, base=v.height-14f-68f;
            float mid=base-10f-48f, topPad=mid-10f-48f;
            float midKey=(rightPad-leftPad-30f)*.25f, turn=(rightPad-leftPad-88f)*.5f;
            float[][] legacy={
                {leftPad,topPad,48,48},{leftPad+56,topPad,48,48},
                {rightPad-104,topPad,48,48},{rightPad-48,topPad,48,48},
                {leftPad,mid,midKey,48},{leftPad+(midKey+10),mid,midKey,48},
                {leftPad+2*(midKey+10),mid,midKey,48},{leftPad+3*(midKey+10),mid,midKey,48},
                {leftPad,base,turn,68},{v.width*.5f-32,base,64,68},{rightPad-turn,base,turn,68}};
            for(int i=0;i<legacy.length;i++){
                PlayHudLayout.Key key=layout.pad[i];
                float[] spec=legacy[i];
                close(key.x,spec[0],name+" legacy x "+i); close(key.y,spec[1],name+" legacy y "+i);
                close(key.w,spec[2],name+" legacy width "+i); close(key.h,spec[3],name+" legacy height "+i);
            }
            close(layout.padStatusBottom,v.height-203f,name+" legacy status");
            OpeningHudPlacement old=new OpeningHudPlacement(v.width,v.height,status);
            check(opening.scale==old.scale&&opening.originalLeft==old.originalLeft
                    &&opening.originalTop==old.originalTop,name+" legacy opening changed");
        }
        hud.bounds.clear();hud.drawPause(canvas,false);
        check(hud.bounds.isEmpty(),name+" native composited pause registered prematurely");
        float[] ink=canvas.rects.get(canvas.rects.size()-1);
        hud.drawPause(canvas,true);
        check(hud.bounds.size()==1,name+" live pause not registered");
        RectF pause=hud.bounds.get(0);
        physicalBounds(pause,v);
        close(ink[0],pause.l,name+" pause left differs"); close(ink[1],pause.t,name+" pause top differs");
        close(ink[2],pause.r,name+" pause right differs"); close(ink[3],pause.b,name+" pause bottom differs");
        bottomHud(host,v);
        System.out.printf("%s safe %dx%d: %s, pad height %.1fdp, intro %.2fdp/source unit%n",
                name,w-left-right,h-top-bottom,wide?"side clusters":"legacy",layout.pad[8].h*v.unit/density,
                opening.scale*v.unit/density);
    }

    private static void bottomHud(Main host,GameViewport v) {
        Main.Hud hud=host.hud;
        PlayHudLayout layout=v.playHud;
        Canvas live=new Canvas();
        hud.drawStatus(live,false);
        float[] dial=live.clocks.get(0), boost=live.bars.get(0);
        physicalBounds(new RectF(dial[0],dial[1],dial[0]+dial[2],dial[1]+dial[2]),v);
        physicalBounds(new RectF(boost[0],boost[1],boost[0]+boost[2],boost[1]+boost[3]),v);
        if(v.wideLayout){
            close(dial[0]+dial[2]*.5f,layout.camera.x+layout.camera.w*.5f,"camera over clock");
            close(boost[0]+boost[2]*.5f,layout.pause.x+layout.pause.w*.5f,"pause over boost");
            float minGap=12*layout.camera.scale-.0003f;
            check(dial[1]-layout.camera.y-layout.camera.h>=minGap,"camera/status gap");
            check(boost[1]-layout.pause.y-layout.pause.h>=minGap,"pause/status gap");
            Canvas pad=new Canvas();
            hud.drawStatus(pad,true);
            float[] pd=pad.clocks.get(0),pb=pad.bars.get(0);
            close(pd[0]+pd[2]*.5f,layout.pad[0].x+layout.pad[0].w*.5f,"pad camera over clock");
            close(pb[0]+pb[2]*.5f,layout.pad[5].x+layout.pad[5].w*.5f,"pad pause over boost");
            for(PlayHudLayout.Key k:layout.pad)
                check(k.y>=pd[1]+pd[2]&&k.y>=pb[1]+pb[3],"status overlaps pad");
        } else {
            close(dial[0],v.width/6f-44f,"legacy left clock");
            close(dial[1],v.height-40f,"legacy clock baseline");
            close(layout.camera.x,9f,"legacy camera left");
            close(layout.pause.x,v.width-51f,"legacy pause left");
        }
        OpeningHudPlacement opening=new OpeningHudPlacement(v.width,v.height,layout.status,v.inkScaleLimit());
        for(boolean bonus : new boolean[]{false,true}) {
            host.game.bonus=bonus;
            OrdinaryCompletionSequence scene=(bonus ? OrdinaryCompletionSequence.startBonus(45,650,250,0,60)
                                                    : OrdinaryCompletionSequence.start(45,650,250,0,60));
            host.game.completionScene=scene;
            scene.phase=3;
            Canvas c=new Canvas();
            hud.drawNativeTransitionInk(c,v,true);
            check(c.clocks.size()==1,"missing phase 3 clock");
            float[] from=c.clocks.get(0);
            close(from[0],v.left+dial[0]*v.unit,"settlement clock left");
            close(from[1],v.top+dial[1]*v.unit,"settlement clock bottom");
            close(from[2],dial[2]*v.unit,"settlement clock size");
            close(from[3],scene.preTransferClockFrame(),"settlement clock frame");
            float priorX=from[0],priorY=from[1];
            for(int ticks=0;ticks<=8;ticks++){
                scene.phase=4;scene.phaseTicks=ticks;
                c=new Canvas();
                hud.drawNativeTransitionInk(c,v,true);
                check(c.clocks.size()==1,"missing transfer clock");
                float[] clock=c.clocks.get(0);
                check(clock[0]>=priorX-.0003f&&clock[1]<=priorY+.0003f,"clock path backwards");
                priorX=clock[0];priorY=clock[1];
                close(clock[3],scene.clockFrame(),"transfer clock frame");
                if(ticks==8) {
                    close(clock[0],v.left+(opening.originalLeft+opening.scale*OpeningTextSlots.CLOCK_LEFT)*v.unit,"transfer x");
                    close(clock[1],v.top+(opening.originalTop+opening.scale*OpeningTextSlots.BONUS_TOP)*v.unit,"transfer y");
                    close(clock[2],opening.scale*22*v.unit,"transfer size");
                }
            }
        }
        host.game.respawn=new OriginalRespawnTimeline(2,0);
        Canvas death=new Canvas();
        hud.drawNativeTransitionInk(death,v,false);
        check(death.clocks.size()==1,"death stage 0 clock missing");
        close(death.clocks.get(0)[0],v.left+dial[0]*v.unit,"death clock left");
        close(death.clocks.get(0)[1],v.top+dial[1]*v.unit,"death clock bottom");
        host.game.respawn.phase=1;
        death=new Canvas();
        hud.drawNativeTransitionInk(death,v,false);
        check(death.clocks.isEmpty(),"death stage 1 clock leaked");
    }

    public static void main(String[] args) {
        test("19.5:9 phone",1080,2340,0,82,0,82,2.75f,false);
        test("16:9 compact",1080,1920,0,60,0,65,3f,false);
        test("fold cover",1080,2520,0,0,0,68,3f,false);
        test("fold inner portrait",1968,2184,0,72,0,99,2.75f,true);
        test("fold inner landscape",2184,1968,72,0,28,99,2.75f,true);
        test("16:10 tablet portrait",1600,2560,0,0,0,104,2f,true);
        test("16:10 tablet landscape",2560,1600,76,0,0,128,2f,true);
        test("4:3 tablet landscape",2048,1536,0,32,0,44,1.6f,true);
        test("small split",730,960,12,40,74,35,1.6f,true);
        test("freeform landscape",620,390,15,18,32,59,1.5f,true);
        test("density resize",1968,2184,0,72,0,99,3.25f,true);
        check(!GameViewport.canRotateLargeWindow(390,844),"phone rotation");
        check(!GameViewport.canRotateLargeWindow(412,734),"compact rotation");
        check(GameViewport.canRotateLargeWindow(725,831),"fold rotation");
        check(GameViewport.canRotateLargeWindow(800,1280)&&GameViewport.canRotateLargeWindow(1280,800),
                "tablet rotation policy oscillates");
        check(GameViewport.canRotateLargeWindow(800,1650),"large wide aspect tablet rotation");
        check(GameViewport.canRotateLargeWindow(590,979),"wide fold policy");
        check(GameViewport.create(100,80,0,40,0,40,1f)==null,"zero safe window");
        System.out.println("11 viewport and rotation policy scenarios passed");
    }
}
