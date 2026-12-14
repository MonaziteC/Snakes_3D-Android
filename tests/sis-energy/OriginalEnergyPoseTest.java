package io.monazite.snakes;
import java.nio.*;
import java.nio.file.*;

final class OriginalEnergyPoseTest {
  static void yes(boolean x){if(!x)throw new AssertionError();}
  static void near(float a,float b){if(Math.abs(a-b)>.00001f)throw new AssertionError(a+" != "+b);}
  static float[][] model(String file,int verts,int faces) throws Exception {
    Path assets=Paths.get(System.getProperty("snakes.assets","assets"),"original");
    ByteBuffer b=ByteBuffer.wrap(Files.readAllBytes(assets.resolve(file+".bix"))).order(ByteOrder.LITTLE_ENDIAN);
    b.getInt();yes(b.getInt()==1);yes(b.getInt()==verts);
    float[][] v=new float[verts][3];
    for(float[] point:v)for(int j=0;j<3;j++)point[j]=b.getFloat();
    yes(b.getInt()==faces);
    return v;
  }
  static float span(float[][] v,int coord,int tick){
    float min=Float.POSITIVE_INFINITY,max=Float.NEGATIVE_INFINITY;
    float[] point=new float[3];
    double angle=OriginalEnergyPose.angle(tick)*Math.PI/2048;
    for(float[] p:v){
      OriginalEnergyPose.rotate(p[0],p[1],p[2],.5f,(float)Math.cos(angle),(float)Math.sin(angle),point);
      min=Math.min(min,point[coord]);max=Math.max(max,point[coord]);
    }
    return max-min;
  }
  public static void main(String[] args) throws Exception {
    float[][] green=model("pickup",12,20), plate=model("trigger_pickup",8,12);
    yes(OriginalEnergyPose.angle(0)==0 && OriginalEnergyPose.angle(1)==128);
    yes(OriginalEnergyPose.angle(8)==1024 && OriginalEnergyPose.angle(32)==0);
    near(span(green,1,0),.14277f);near(span(green,1,8),.50364f);
    near(span(plate,1,0),.0482325f);near(span(plate,1,8),.35f);
    near(span(plate,2,8),.0482325f);
    near(span(plate,1,32),span(plate,1,0));
    yes(OriginalEnergyPose.revealed(0,0,0,9));
    yes(!OriginalEnergyPose.revealed(1,0,0,9));
    yes(OriginalEnergyPose.revealed(2,0,2,9));
    yes(!OriginalEnergyPose.revealed(0,1,9,9));
    yes(!OriginalEnergyPose.revealed(9,0,999,9));
    System.out.println("SIS_ENERGY_BIX_POSE_PASS");
  }
}
