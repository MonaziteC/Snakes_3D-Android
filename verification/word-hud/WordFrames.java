package io.monazite.snakes;
import android.graphics.Canvas;
import java.nio.file.*;
import java.util.Arrays;

final class WordFrames {
  static void need(boolean x,String s){if(!x)throw new AssertionError(s);}
  static boolean ink(Canvas frame){return frame.painted()!=0;}
  static Canvas draw(Main m,String file)throws Exception{
    Canvas c=new Canvas(918,2048);
    m.hud.wordTest(c,918,2048);
    if(file!=null)c.write(Paths.get("build/word-frames",file+".png"));
    return c;
  }
  public static void main(String[] args)throws Exception{
    Files.createDirectories(Paths.get("build/word-frames"));
    Main m=new Main();
    RetirementFrames.main=m;
    Game g=RetirementFrames.open("level-06_boss1");
    g.letters=62; // five carry-in campaign letters, then actual authored missing S.
    RetirementFrames.single(g,400,25,16,1,0,OriginalPickupRetirement.WORD);
    OriginalWordHud.Row s=g.wordHud.snakes;
    need(s.collected==63&&s.highlight==1&&s.age==0,"real L06 complete-word S pickup");
    need(!ink(draw(m,"L06-start")),"native first zero scale");
    for(int t=1;t<=49;t++){
      g.frac=0; g.worldTick(.046874f);
      need(s.age==(t<=48?t:-1),"real world callback "+t);
      if(t==2||t==8||t==32||t==36||t==40||t==48||t==49){
        Canvas a=draw(m,"L06-t"+t),b=draw(m,null);
        need(a.painted()==b.painted()&&s.age==(t<=48?t:-1),"draw doesn't advance during held display");
        need(ink(a)==(t<49),"visibility at "+t);
      }
    }
    g=RetirementFrames.open("level-06_boss1");
    for(int i=0;i<6;i++){
      Game.Rule r=RetirementFrames.rule(g,400+i);
      int target=g.routes[r.point][0], x=g.gridX(target), z=g.gridZ(target), face=g.face(target);
      RetirementFrames.single(g,400+i,x-1,z,face,0,OriginalPickupRetirement.WORD);
      need(g.wordHud.snakes.highlight==((1<<(i+1))-1),"true L06 sequential repeated highlights");
    }
    need(g.letters==63,"all six authored L06 contacts");
    for(int i=0;i<8;i++)g.wordHud.advance();
    need(ink(draw(m,"L06-six-authored-contacts")),"full authored SNAKES row");

    g=RetirementFrames.open("level-01");
    g.wordHud.nokia.collected=30; // carried historical mask: actual N completes all visual bits
    RetirementFrames.single(g,500,6,16,1,0,OriginalPickupRetirement.NOKIA);
    OriginalWordHud.Row n=g.wordHud.nokia;
    need(n.collected==31&&n.highlight==1&&g.nokia==1,"separate visual vs scorer mask");
    draw(m,"L01-N-start");
    for(int t=1;t<=49;t++){
      g.frac=0;g.worldTick(.046874f);
      if(t==8||t==32||t==36||t==40||t==48||t==49){
        Canvas c=draw(m,"L01-t"+t);
        need(t==48||ink(c)==(t<49),"NOKIA slide/visibility "+t);
      }
    }
    need(!n.active()&&n.collected==31&&n.highlight==0,"NOKIA completion does not touch gameplay");
    // Overlap/retrigger is a fixture: retain both words from real pickup event states.
    n.hit(2);n.advance();n.advance();
    n.hit(8);
    need(n.age==0&&n.highlight==10,"carry accumulated highlights, reset age");
    s.hit(4);s.advance();
    g.wordHud.snakes.hit(4);g.wordHud.snakes.advance();
    for(int i=0;i<7;i++)g.wordHud.advance();
    Canvas combo=draw(m,"two-active-rows");
    need(ink(combo),"dual rows");
    need(g.wordHud.snakes.active()&&g.wordHud.nokia.active(),"independent");
    need(g.wordHud.snakes.angle==0&&g.wordHud.nokia.angle==0,"no intro rotation drift");
    need(s.zoom==1536,"SNAKES first delta");
    for(int i=0;i<47;i++)s.advance();
    need(s.angle==4096&&s.zoom==390588,"SNAKES exact grow recurrence "+s.zoom);
    System.out.println("ORIGINAL_WORD_HUD_PASS");
  }
}
