package io.monazite.snakes;

/** Continuous rendering helpers. Visual calibration, not recovered SIS constants. */
final class PresentationMath {
    static float clamp(float v){return Math.max(0,Math.min(1,v));}
    static float visibility(float x,float z,float row,float radius){
        float d=Math.max(Math.abs(x),Math.abs(z)/row);
        float t=clamp((radius-d)/3f);
        return t*t*(3-2*t);
    }
    static int inversePathColor(int rgb){
        int level=Math.max(0,Math.min(13,((rgb>>>16)&255)/17));
        int inverse=13-level;
        return inverse*17*0x10100+Math.min(15,8+inverse)*17;
    }
    static float previewTop(){return 215f;}
    static float previewBottom(float h){return Math.max(previewTop()+1,h-105f);}
}
