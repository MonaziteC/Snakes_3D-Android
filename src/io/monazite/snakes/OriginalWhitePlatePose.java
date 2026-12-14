package io.monazite.snakes;

/** Native 0x19000/1a000 pivot and 46e18..470f0 live rotation. */
final class OriginalWhitePlatePose {
  private OriginalWhitePlatePose(){}
  // CLevel 35b80 anchors at ±4096; Scene native ground is around zero
  // and the existing face-normal transform supplies the signed Y.
  static final float HEIGHT=.5f;
  // Scene maps local outward Y to signed world Y. Native uses the same
  // rotation on both faces and only translates the pivot to ±4096.
  static float localY(float signedVertexOffset,int face) {
    return HEIGHT+RuntimeCamera.faceNormal(face)*signedVertexOffset;
  }
  static float modelScale(int q12){return q12/8192f;}
  static int rgb24(int rgb444){
    return (((rgb444>>8)&15)*17<<16)|(((rgb444>>4)&15)*17<<8)|((rgb444&15)*17);
  }
  static int pathTint(int historyAge){
    int a=(15*(7-Math.max(0,Math.min(7,historyAge))))>>3;
    return (a<<8)|(a<<4)|Math.min(15,8+a);
  }
}

