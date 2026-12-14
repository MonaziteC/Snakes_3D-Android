package io.monazite.snakes;
import java.nio.file.*;
import java.io.*;
import java.util.*;
class GeometryTest {
 public static void main(String[] args) throws Exception {
  assert BoardGeometry.y(.25f,1,1)==.25f;
  assert BoardGeometry.y(.25f,0,1)==-1.25f;
  assert BoardGeometry.y(.25f,1,0)==-1.25f;
  int[] f=PickupMesh.FACES;assert PickupMesh.VERTICES.length==42 && f.length==72;
  Map<Integer,Integer> e=new HashMap<>();
  for(int j=0;j<f.length;j+=3)for(int i=0;i<3;i++){int a=f[j+i],b=f[j+(i+1)%3];assert a!=b && a>=0 && a<14 && b>=0 && b<14;e.merge(Math.min(a,b)*14+Math.max(a,b),1,Integer::sum);}
  assert e.size()==36 && e.values().stream().allMatch(x->x==2);
  assert PathLight.rgb444(8)==0x88;
  assert PathLight.cursor(4,0)==0 && PathLight.cursor(4,3)==3 && PathLight.cursor(4,4)==2;
  assert PathLight.color(4,2,2)==0xddddff && PathLight.trail444(7)==8;
  float[] v=new float[3],u=new float[3];
  for(int n:new int[]{32,64}) {
    BoardGeometry.Curve top=new BoardGeometry.Curve(7,n,1,1024), bottom=new BoardGeometry.Curve(7,n,0,1024);
    assert Math.abs(top.step*n-Math.PI/2)<1e-6;
    assert Math.abs(bottom.step*n+Math.PI/2)<1e-6;
    assert Math.abs(top.radius-.5f-2*n/Math.PI)<.01;
    top.project(n/2f,0,0,v); assert v[0]>0 && v[1]<0;
    top.project(n/2f,-1,0,u); assert Math.abs(Math.hypot(v[0]-u[0],v[1]-u[1])-1)<1e-5;
    bottom.project(n/2f,0,0,v); assert v[0]>0 && v[1]>0;
    bottom.project(0,0,3,v); assert v[0]==0 && v[1]==0 && v[2]==3;
    new BoardGeometry.Curve(7,n,1,0).project(2,3,4,v); assert v[0]==2&&v[1]==3&&v[2]==4;
    new BoardGeometry.Curve(3,n,1,1024).project(2,3,4,v); assert v[0]==2&&v[1]==3&&v[2]==4;
  }
  int all=0,dual=0;Set<String> curved=new TreeSet<>();Map<Integer,Integer> modes=new TreeMap<>();
  try(java.util.stream.Stream<Path> paths=Files.list(Paths.get("assets/maps"))){for(Path p:(Iterable<Path>)paths::iterator){
   String n=p.getFileName().toString();Game g=new Game(Files.newInputStream(p),Files.newInputStream(Paths.get("assets/original/"+n+".lsc")),n,x->{});all++;if(g.rawMode==7)curved.add(n);if(g.doubleSided)dual++;modes.merge(g.rawMode,1,Integer::sum);
  }}assert all==60 && dual>0 && curved.size()==4;System.out.println("Curved boards: "+curved+"; Q12 radius, tangent projection, opposite surface distance and path lighting tests OK");System.out.println("Geometry: "+all+" boards, "+dual+" reverse-face candidates; modes="+modes+"; closed 14-vertex pickup mesh OK");
 }
}
