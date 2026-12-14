package io.monazite.snakes;
final class OriginalGameOverPresentationTest {
  static void check(boolean b){if(!b)throw new AssertionError();}
  public static void main(String[] args) {
    OriginalGameOverPresentation s=new OriginalGameOverPresentation(4092);
    check(!s.hasTableau()&&!s.rendersSelectedSnakeWorld());
    s.dispatch();check(s.storedYaw==4&&s.framebufferLayerWrite==2);
    for(int i=1;i<16;i++)s.dispatch();
    check(s.phase==1&&s.tick==0&&s.storedYaw==124);
    for(int i=0;i<32;i++)s.dispatch();
    check(s.phase==3&&s.tick==0&&s.hasTableau());
    check(OriginalGameOverPresentation.titleY(320)==149);
    check(OriginalGameOverPresentation.tableauXQ12(240)==47*4096);
    check(OriginalGameOverPresentation.tableauYQ12(320)==98*4096);
    check(OriginalGameOverPresentation.tableauDistanceQ12()==65536);
    for(int i=0;i<16;i++)s.dispatch();
    check(s.phase==4&&s.framebufferLayerWrite==1&&s.storedYaw==124);
    for(int i=0;i<32;i++)s.dispatch();
    check(s.phase==6&&s.tick==0);
    for(int i=0;i<48;i++)s.dispatch();
    check(s.tick==48&&s.paletteWrite==3&&!s.scoreRoutingPoint);
    for(int i=48;i<63;i++)s.dispatch();
    check(s.tick==63&&s.scoreRoutingPoint);
    s.dispatch();check(!s.scoreRoutingPoint);
    System.out.println("Native game-over presentation timing and anchors passed");
  }
}
