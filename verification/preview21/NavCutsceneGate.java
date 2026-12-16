package io.monazite.snakes;

import java.awt.image.BufferedImage;
import java.lang.reflect.*;
import java.nio.file.*;
import android.graphics.Canvas;
import io.monazite.snakes.ActualFlatCampaignGate.Host;
import static io.monazite.snakes.RootMenuMotionLifecycleGate.*;

final class EndingsAudit {
  static int alpha(Canvas c, int x, int y) throws Exception {
    Object b = c.raster();
    Field f = b.getClass().getDeclaredField("img");
    f.setAccessible(true);
    return ((BufferedImage) f.get(b)).getRGB(x,y) >>> 24;
  }
  static boolean extension(Canvas c,int bottom) { for(String s:c.commands) if(s.startsWith("rect:")&&s.endsWith(":0.0,"+(2048-bottom)+".0,918.0,2048.0"))return true;return false; }
  public static void main(String[] args) throws Exception {
    AllOpeningVisibility.assets=Paths.get(args[0]);
    System.setProperty("assets",args[0]);
    boolean old=args[1].equals("before");
    for (int bottom : new int[]{72,126}) for (boolean select : new boolean[]{false,true}) {
      Host h=host(select?"level-01":null,918,2048,true);
      if (!select) h.prefs.edit().putInt("at",ActualFlatCampaignGate.stage(h,"level-01")).putInt("lives",3).apply();
      stable(h); tap(h,0); ticks(h,10);
      P7NormalEntryGate.pressMenu(h,select?195:68);
      if(select){ticks(h,10);P7NormalEntryGate.pressPage(h,196);}
      ck(h.screen==Main.PLAY,"ordinary menu route");
      h.hud.updateSafeInsets(0,0,0,bottom);
      Game g=h.game;
      for (int i=0;i<133;i++) RealMainRespawnGate.step(h);
      int play=extension(frame(h,0),bottom)?1:0;
      ck(play>0,"ordinary HUD scrim went away");
      g.die();
      for(int i=0;i<140&&!SisTransitionPalette.deathActive(g);i++)RealMainRespawnGate.step(h);
      ck(SisTransitionPalette.deathActive(g)&&g.respawn.phase==0,"real Main death");
      for(int i=0;i<14;i++) RealMainRespawnGate.step(h);
      ck(g.respawn!=null&&g.respawn.phase==0,"flash sample outside phase");
      Canvas first=frame(h,0);
      int flash=extension(first,bottom)?1:0, seam=flash;
      ck(old?flash>0&&seam>0:flash==0&&seam==0,"death scrim "+flash+"/"+seam);
      int t=0;
      for(;h.game==g&&t<160;t++)RealMainRespawnGate.step(h);
      ck(h.game!=g&&h.game.runtimeCamera.opening(),"retry sequence");
      int reentry=extension(frame(h,0),bottom)?1:0;
      ck(reentry==0,"opening has scrim");
      for(int i=0;i<140&&h.game.runtimeCamera.opening();i++)RealMainRespawnGate.step(h);
      int retry=extension(frame(h,0),bottom)?1:0;
      ck(retry==play,"ordinary scrim not restored "+retry+"/"+play+" "+h.game.runtimeCamera.introTick()+" "+h.hud.safeBottom+" "+h.hud.viewport.top+" "+h.hud.viewport.height+" "+h.hud.viewport.unit);
      System.out.printf("DEATH_NAV_INSET %s bottom=%d active=%d flash=%d seam=%d opening=%d retry=%d PASS%n",
        select?"select":"continue",bottom,play,flash,seam,reentry,retry);
    }
  }
}
