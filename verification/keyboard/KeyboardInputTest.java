package io.monazite.snakes;

import android.view.KeyEvent;
import java.nio.file.Path;

/** Desktop regression for Android key mapping, live turn FIFO, and the tap-down route. */
public final class KeyboardInputTest {
    private static void expect(boolean result, String method) {
        if (!result) throw new AssertionError(method);
    }

    private static void bind(int key, boolean shift, TouchControls.Action expected) {
        expect(ExternalKeyboard.playAction(key,shift)==expected, "binding: "+key);
    }

    private static Game staged(String level, int face, int first) throws Exception {
        Game g=OriginalTurnRouteTraceTest.load(Path.of("assets"), level);
        int[] route=RapidSecondTurnTest.path(g,face,first);
        OriginalTurnRouteTraceTest.setup(g,route[0],route[3]);
        return g;
    }

    public static void main(String[] args) throws Exception {
        bind(KeyEvent.KEYCODE_W,false,TouchControls.Action.BOOST);
        bind(KeyEvent.KEYCODE_S,false,TouchControls.Action.SLOW);
        bind(KeyEvent.KEYCODE_DPAD_UP,false,TouchControls.Action.BOOST);
        bind(KeyEvent.KEYCODE_DPAD_DOWN,false,TouchControls.Action.SLOW);
        bind(KeyEvent.KEYCODE_A,false,TouchControls.Action.LEFT);
        bind(KeyEvent.KEYCODE_D,false,TouchControls.Action.RIGHT);
        bind(KeyEvent.KEYCODE_DPAD_LEFT,true,TouchControls.Action.HARD_LEFT);
        bind(KeyEvent.KEYCODE_D,true,TouchControls.Action.HARD_RIGHT);
        bind(KeyEvent.KEYCODE_SPACE,false,TouchControls.Action.ACTIVATE);
        bind(KeyEvent.KEYCODE_C,false,TouchControls.Action.CAMERA);
        bind(KeyEvent.KEYCODE_Q,false,TouchControls.Action.LOOK_LEFT);
        bind(KeyEvent.KEYCODE_E,false,TouchControls.Action.LOOK_RIGHT);
        bind(KeyEvent.KEYCODE_ENTER,false,TouchControls.Action.START);
        bind(KeyEvent.KEYCODE_NUMPAD_ENTER,false,TouchControls.Action.START);
        bind(KeyEvent.KEYCODE_P,false,TouchControls.Action.PAUSE);
        bind(KeyEvent.KEYCODE_ESCAPE,false,TouchControls.Action.PAUSE);
        bind(KeyEvent.KEYCODE_X,false,null);

        int tapCases=0;
        for (String level : new String[]{"level-03","level-20","level-26"}) {
            for (int face=0;face<=1;face++) {
                for (int dir : new int[]{-1,1}) {
                    Game g=staged(level,face,dir);
                    int[] route=RapidSecondTurnTest.path(g,face,dir);
                    float x=dir==1?55f:345f;
                    SwipeTouch detector=new SwipeTouch();
                    detector.down(7,x,300f,100L,true,false);
                    TouchControls.Action action=SwipeTouch.fastTap(x,400f);
                    expect(action==(dir==1?TouchControls.Action.LEFT:TouchControls.Action.RIGHT),"tap zone");
                    detector.fastTapAttempted(7,g.turnFromControls(dir,7));
                    expect(g.queue==dir,"tap was not queued on down");
                    // Still held, not a second tap or ACTION_UP: first legal step must apply.
                    g.move();
                    expect(g.heading==route[4] && g.turnEvents==1 && g.queue==0,"first legal step");
                    expect(detector.up(7,x,300,400,740,102L)==null,"duplicate tap on release");
                    tapCases++;
                }
            }
        }

        Game fifo=staged("level-03",1,1);
        expect(fifo.turnFromKeyboard(1,1),"L down");
        expect(fifo.turnFromKeyboard(-1,1),"R down");
        expect(fifo.turnFromKeyboard(1,1),"second L down");
        expect(fifo.turnFromKeyboard(-1,1),"second R down");
        fifo.cancelTouchTurns();
        for (int pulse : new int[]{1,-1,1,-1}) {
            expect(fifo.queue==pulse,"keyboard FIFO lost or reordered an input");
            fifo.move();
        }
        expect(fifo.queue==0 && fifo.turnEvents==4,"keyboard FIFO did not drain");
        expect(fifo.turnFromKeyboard(1,2) && fifo.queue==1 && fifo.second==1,"square sharp turn not atomic");

        Game gap=OriginalTurnRouteTraceTest.load(Path.of("assets"),"level-27");
        int from=-1, dir=-1;
        for (int d=0;d<gap.dirs&&from<0;d++) for (int z=0;z<gap.n&&from<0;z++) for (int x=0;x<gap.n&&from<0;x++) {
            int q=gap.coordinate(x,z,1), r=gap.next(q,d);
            if (!gap.gap(q) && !gap.wall(q) && gap.gap(r)) { from=q; dir=d; }
        }
        expect(from>=0,"forced flip route");
        OriginalTurnRouteTraceTest.setup(gap,from,dir);
        gap.move();
        gap.turnFromKeyboard(1,1);
        gap.move();
        expect(gap.face(gap.head)==0 && gap.turnEvents==0 && gap.queue==1,"forced flip consumed hardware key");
        for (int i=0;i<12 && gap.forcedTurnReason()!=0;i++) {
            gap.move();
            expect(gap.turnEvents==0 && gap.queue==1,"follow-on forced step consumed hardware key");
        }
        expect(gap.forcedTurnReason()==0,"fixture never reached a steerable cell");
        gap.move();
        expect(gap.turnEvents==1 && gap.queue==0,"next steerable step lost hardware key");
        System.out.println("Keyboard bindings, four-pulse FIFO, shift turn, forced flip and tap-down routes passed. Tap cases: "+tapCases);
    }
}
