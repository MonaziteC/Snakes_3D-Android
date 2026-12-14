// Draft GLES2 fragment body, not linked into APK. Applies to opaque RGBA8 world.
precision highp float;
uniform sampler2D worldRoi;           // Separate copy of current, finished world
uniform sampler2D spriteMask;        // Native alpha, binary 0/1, sampler NEAREST
uniform sampler2D lut16;             // RGBA8 16x16; red byte = (nibble*floor(factor*4096/15)) >> 12
uniform float factor;                // integer 0..15
varying vec2 worldUV;                 // normalized GL bottom-left ROI coordinates
varying vec2 lifeUV;                  // explicitly atlas-row coordinated by vertex stage
highp float q4(highp float raw) { return floor(floor(raw*255.0+0.5)/16.0); }
highp float lookup(highp float raw,highp float f){
  return floor(texture2D(lut16,(vec2(q4(raw),f)+0.5)/16.0).r*255.0+0.5);
}
void main(){
  vec4 art=texture2D(spriteMask,lifeUV);
  if(art.a==0.0) discard;
  vec3 dst=texture2D(worldRoi,worldUV).rgb;
  vec3 q=vec3(lookup(art.r,factor)+lookup(dst.r,15.0-factor),
              lookup(art.g,factor)+lookup(dst.g,15.0-factor),
              lookup(art.b,factor)+lookup(dst.b,15.0-factor));
  gl_FragColor=vec4(q/15.0,1.0);
}
