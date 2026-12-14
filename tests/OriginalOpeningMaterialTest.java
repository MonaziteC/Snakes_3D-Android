package io.monazite.snakes;

final class OriginalOpeningMaterialTest {
  static final float DT=.046874f;
  static void eq(int v,int want){if(v!=want)throw new AssertionError(v+" != "+want);}
  static void check(boolean value){if(!value)throw new AssertionError();}
  static void stage(Game g) {
    RuntimeCamera c=g.runtimeCamera;
    for(int t=0;t<133;t++){
      check(OriginalOpeningMaterial.active(g)&&c.introTerrainFlag()&&g.wait);
      eq(c.introTick(),t);
      eq(OriginalOpeningMaterial.faceColor(OriginalOpeningMaterial.active(g),g.shield>0),0);
      eq(OriginalOpeningMaterial.edgeColor(OriginalOpeningMaterial.active(g)),0x888888);
      // 80 only clears the native repeat gate; 100 switches framebuffer prepass, not material.
      eq(c.introFramebufferMode(),t<100?1:2);
      g.stepRound(DT,0,true);
    }
    check(!OriginalOpeningMaterial.active(g)&&!c.introTerrainFlag()&&!g.wait);
    eq(c.introFramebufferMode(),1);
    eq(OriginalOpeningMaterial.faceColor(false,false),0xff130d);
    eq(OriginalOpeningMaterial.faceColor(false,true),0x37efff);
    eq(OriginalOpeningMaterial.edgeColor(false),0xffffff);
  }
  static void referenceCompositor() {
    // Model native ordering, including an old text-only texel absent from Android Scene history.
    int[] pixels=new int[8];
    pixels[0]=OriginalFrameBuffer.pack444(0x888);  // prior terrain edge
    pixels[1]=OriginalFrameBuffer.pack444(0xfff);  // prior letters
    pixels[2]=OriginalFrameBuffer.pack444(0x38f);  // saturated, mixed color
    OriginalFrameBuffer.beforeDraw(pixels,32,2,false);
    eq(OriginalFrameBuffer.unpack444(pixels[0]),0x777);
    eq(OriginalFrameBuffer.unpack444(pixels[1]),0xddd);
    eq(OriginalFrameBuffer.unpack444(pixels[2]),0x27d);
    // Then native current frame commands replace these pixels; uncovered prior text remains.
    pixels[0]=OriginalFrameBuffer.pack444(0x888);
    pixels[2]=OriginalFrameBuffer.pack444(0x108);
    OriginalFrameBuffer.beforeDraw(pixels,32,2,false);
    eq(OriginalFrameBuffer.unpack444(pixels[0]),0x777);
    eq(OriginalFrameBuffer.unpack444(pixels[1]),0xccc);
    eq(OriginalFrameBuffer.unpack444(pixels[2]),0x007);
    OriginalFrameBuffer.beforeDraw(pixels,32,1,false);
    for(int word:pixels)eq(word,0);
  }
  public static void main(String[] args) throws Exception {
    stage(OriginalOpeningOverlayTest.level("level-01"));
    Game g=OriginalOpeningOverlayTest.level("level-03");
    stage(g); RuntimeCamera prior=g.runtimeCamera;g.lives=2;g.die();
    for(int t=0;t<300&&g.runtimeCamera==prior;t++)g.stepRound(DT,0,true);
    check(g.runtimeCamera!=prior&&g.lives==1);
    stage(g);
    check(!OriginalOpeningMaterial.active(OriginalOpeningOverlayTest.level("bonus_01")));
    referenceCompositor();
    System.out.println("SIS_OPENING_MATERIAL_STAGE_PASS / RGB444 reference only");
  }
}
