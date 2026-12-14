package io.monazite.snakes;
/** Visual interpolation only. Parameters not recovered from SIS are port calibration. */
final class VisualMotion {
  static float clamp(float x){return Math.max(0,Math.min(1,x));}
  static float ease(float x){x=clamp(x);return x*x*(3-2*x);}
  static float mix(float a,float b,float t){return a+(b-a)*t;}
  static float approach(float a,float b,float dt,float rate){return mix(a,b,1-(float)Math.exp(-Math.max(0,dt)*rate));}
  static float angle(float a,float b,float dt,float rate){return a+(float)Math.atan2(Math.sin(b-a),Math.cos(b-a))*(1-(float)Math.exp(-Math.max(0,dt)*rate));}
  // BIX animation coordinate: looping clips wrap, one-shot clips retain final pose.
  static float frame(float phase,int frames,boolean loop){
    if(frames<=1)return 0;
    return loop?(phase-(float)Math.floor(phase))*frames:clamp(phase)*(frames-1);
  }
  static int nextFrame(int i,int frames,boolean loop){return loop?(i+1)%frames:Math.min(i+1,frames-1);}
  static float flipAngle(float remaining){return (float)Math.PI*ease(remaining/.45f);}
  static float noticeAlpha(float remaining){return ease((1.25f-remaining)/.12f)*ease(remaining/.25f);}
}
