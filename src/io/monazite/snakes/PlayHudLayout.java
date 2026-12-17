package io.monazite.snakes;

import static io.monazite.snakes.TouchControls.Action.*;

/** Safe logical coordinates shared by the renderer and the actual hit areas. */
final class PlayHudLayout {
    private static final float LEGACY_PAD_HEIGHT=198f;
    final Key camera, pause;
    final Key[] pad;
    final float padStatusBottom;
    final PlayStatusPlacement status, padStatus;
    final float padNoticeY;

    static final class Key {
        final float x,y,w,h,scale;
        final TouchControls.Action action;
        Key(TouchControls.Action action,float x,float y,float w,float h,float scale) {
            this.action=action; this.x=x; this.y=y; this.w=w; this.h=h; this.scale=scale;
        }
    }

    PlayHudLayout(GameViewport view) {
        float w=view.width, h=view.height;
        if (!view.wideLayout) {
            camera=new Key(CAMERA,9f,GameViewport.pauseTop(h),42f,41f,1f);
            pause=new Key(PAUSE,GameViewport.pauseLeft(w),GameViewport.pauseTop(h),42f,41f,1f);
            pad=legacyPad(w,h);
            padStatusBottom=h-LEGACY_PAD_HEIGHT-5f;
            padNoticeY=h-LEGACY_PAD_HEIGHT-36f;
            status=new PlayStatusPlacement(w,h);
            padStatus=new PlayStatusPlacement(w,padStatusBottom);
            return;
        }
        // Keep buttons thumb-sized even on a physically large tablet. The
        // height/width bounds prioritize reach and a clear center in a tiny window.
        float s=Math.min(view.dp(1.2f),Math.min(w/444f,h/430f));
        float left=16f*s, right=w-left;
        float base=h-14f*s, lower=base-58f*s, upper=lower-58f*s;
        // Anchor each live button to the same column as the indicator below it.
        // Both rows share the same density scale, with a 12-unit clear gap.
        status=PlayStatusPlacement.wide(w,h-26f*s,52f*s,s,1.65f);
        float systemTop=status.clockTop-56f*s;
        camera=key(CAMERA,status.timerCenter-22f*s,systemTop,44f,44f,s);
        pause=key(PAUSE,status.statusCenter-22f*s,systemTop,44f,44f,s);
        pad=new Key[]{
            key(CAMERA,left,upper,48,50,s),
            key(LOOK_LEFT,left+54*s,upper,48,50,s),
            key(HARD_LEFT,left+108*s,upper,48,50,s),
            key(HARD_RIGHT,right-156*s,upper,48,50,s),
            key(LOOK_RIGHT,right-102*s,upper,48,50,s),
            key(PAUSE,right-48*s,upper,48,50,s),
            key(LEFT,left,lower,82,58,s),
            key(SLOW,left+90*s,lower,48,58,s),
            key(ACTIVATE,right-194*s,lower,48,58,s),
            key(BOOST,right-138*s,lower,48,58,s),
            key(RIGHT,right-82*s,lower,82,58,s),
        };
        padStatusBottom=upper-10f*s;
        padStatus=PlayStatusPlacement.wide(w,padStatusBottom-14f*s,left+24f*s,s,1.45f);
        padNoticeY=upper-55f*s;
    }

    private static Key key(TouchControls.Action a,float x,float y,float w,float h,float s) {
        return new Key(a,x,y,w*s,h*s,s);
    }

    private static Key[] legacyPad(float w,float h) {
        float span=Math.min(w,540f), left=(w-span)*.5f+14f, right=left+span-28f;
        float bottom=h-14f-68f, mid=bottom-10f-48f, top=mid-10f-48f;
        float middle=(right-left-30f)/4f;
        float turn=(right-left-64f-24f)*.5f;
        return new Key[]{
            key(CAMERA,left,top,48,48,1),
            key(LOOK_LEFT,left+56f,top,48,48,1),
            key(LOOK_RIGHT,right-104f,top,48,48,1),
            key(PAUSE,right-48f,top,48,48,1),
            key(HARD_LEFT,left,mid,middle,48,1),
            key(SLOW,left+(middle+10f),mid,middle,48,1),
            key(BOOST,left+2*(middle+10f),mid,middle,48,1),
            key(HARD_RIGHT,left+3*(middle+10f),mid,middle,48,1),
            key(LEFT,left,bottom,turn,68,1),
            key(ACTIVATE,w*.5f-32f,bottom,64,68,1),
            key(RIGHT,right-turn,bottom,turn,68,1),
        };
    }
}
