package io.monazite.snakes;
import java.util.*;
public final class L33RetryScene {
 static void need(boolean cond,String s){if(!cond)throw new AssertionError(s);}
 public static void main(String[] arg)throws Exception{
  boolean fixed=arg.length==0;
  for(int camera=0;camera<=2;camera++){
   Main m=new Main();m.camera=camera;
   m.begin(Arrays.asList(m.order).indexOf("level-33"),false,false);
   Game initial=m.game;initial.rng.setSeed(268);
   need(initial.levelCamera==6&&initial.nativeOpeningBody()!=null,"native actor not launched");
   Scene s=new Scene(m); s.onSurfaceChanged(null,1080,2340);
   int deaths=0, attempts=0,tick=-1,draws=0,firstPlay=-1;
   for(int t=0;t<600&&!m.game.over;t++){
     Game before=m.game; boolean dying=before.dying();
     if(t==172)need(before.turnFromControls(-1,7),"real touch rejected");
     try{m.tick();}catch(IllegalStateException e){
        need(!fixed&&t==194&&e.getMessage().contains("hard-wall retry exhaustion"),
          "wrong failure tick or class "+t+":"+e);
        tick=t; break;
     }
     Game g=m.game;
     if(g.dying()&&!dying){deaths++;if(tick<0)tick=t;}
     if(before!=g) attempts++;
     if(g!=initial && g.respawn==null && !g.wait){
       if(firstPlay<0) firstPlay=t;
     }
     if(t==194){
       need(g.dying()&&g.lives==3,"normal death entry counts life too early");
       need(g.nativeOpeningBody().onFrozenHardWallPose(),"visible fatal wall anchor");
       need(g.currentQ==4096&&!g.solid(g.head),"blocked head / speed");
     }
     s.onDrawFrame(null);
     draws++;
     if(firstPlay>=0&&t>firstPlay+12)break;
   }
   if(fixed)need(tick==194&&deaths==1&&attempts==1&&firstPlay>tick&&m.game.lives==2,
                 "normal respawn: "+tick+","+deaths+","+attempts+","+firstPlay+","+m.game.lives);
   else need(tick==194&&draws==194,"baseline not failed on scheduler before draw");
   System.out.printf("camera=%d fixed=%s impact=%d deaths=%d reload=%d firstPlayable=%d finalLives=%d frames=%d%n",
     camera,fixed,tick,deaths,attempts,firstPlay,m.game.lives,draws);
  }
 }
}
