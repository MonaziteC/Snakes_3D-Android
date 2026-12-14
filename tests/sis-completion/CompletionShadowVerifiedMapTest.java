package io.monazite.snakes;
import java.util.Arrays;
final class CompletionShadowVerifiedMapTest{
 static final int[] Q={4096,4096,4096,4096}; // exactly one cell from phaseQ12=12288
 static void eq(int n,int m){if(n!=m)throw new AssertionError(n+" expected "+m);}
 static void yes(boolean b){if(!b)throw new AssertionError();}
 static final class Obs implements CompletionShadowReference.NativeInputs{
  final int bit; final boolean known; final int blocked; int calls;
  Obs(int bit,boolean known,int blocked){this.bit=bit;this.known=known;this.blocked=blocked;}
  public int pendingDirection(int cb,int cell,int committed){return committed;}
  public int retryBit(int cell,int committed){calls++;return bit;}
  public int frozenOwnOccupancy(int cell){return known?(cell==blocked?1:0):-1;}
 }
 static CompletionShadowReference pose(Game g,int p,int h,int prev){
  return new CompletionShadowReference(g,p,h,prev,12288,new int[]{p});
 }
 static void hard()throws Exception {
  Game l3=CompletionMotionEnvelopeTest.load("level-03");
  int p=l3.idx(2,4,1),wall=l3.idx(3,4,1),a=l3.idx(2,5,1),b=l3.idx(2,3,1);
  yes(l3.solid(wall)&&!l3.wall(a)&&!l3.wall(b));
  int[] g={l3.score,l3.lives,l3.letters,l3.nokia,l3.head,l3.units};byte[] saved=l3.map.clone();
  for(int side=0;side<=1;side++){
   Obs o=new Obs(side,true,-1);CompletionShadowReference s=pose(l3,p,0,p);
   s.advance(2,Q,o);eq(s.head,side==1?a:b);eq(o.calls,1);
   eq(s.visibleTile(wall),1);yes(!s.clearedSoft.get(wall)&&s.isolatedFrom(g));
  }
  Obs o=new Obs(1,true,a);CompletionShadowReference s=pose(l3,p,0,p);
  s.advance(5,Q,o);eq(s.head,b);eq(o.calls,1);yes(s.isolatedFrom(g)&&Arrays.equals(l3.map,saved));
  CompletionShadowReference doomed=pose(l3,p,0,p);
  CompletionShadowReference.NativeInputs all=new CompletionShadowReference.NativeInputs(){
    public int pendingDirection(int cb,int cell,int heading){return heading;}
    public int retryBit(int cell,int heading){return 1;}
    public int frozenOwnOccupancy(int cell){return 1;}
  };
  doomed.advance(2,Q,all);
  yes(doomed.status==CompletionShadowReference.Status.NATIVE_DYING&&doomed.isolatedFrom(g));
  eq(doomed.head,p);doomed.advance(5,Q,all);eq(doomed.head,p);eq(doomed.callbacks,1);
  Obs missing=new Obs(-1,true,-1);s=pose(l3,p,0,p);s.advance(2,Q,missing);
  yes(s.status==CompletionShadowReference.Status.UNSUPPORTED);
  Obs maskMissing=new Obs(1,false,-1);s=pose(l3,p,0,p);s.advance(2,Q,maskMissing);
  yes(s.status==CompletionShadowReference.Status.UNSUPPORTED);
 }
 static void soft()throws Exception{
  Game g=CompletionMotionEnvelopeTest.load("level-20");
  int a=-1,b=-1,d=-1;
  outer:for(int z=1;z<g.n-1;z++)for(int x=1;x<g.n-1;x++)for(int k=0;k<6;k++){
   int u=g.coordinate(x,z,0),v=g.edgeProjectedNext(u,k,k);
   if(g.tile(u)<0&&!g.gap(u)&&g.tile(v)==0){a=u;b=v;d=k;break outer;}
  }
  yes(a>=0);eq(g.tile(b),0);byte[] saved=g.map.clone();
  CompletionShadowReference s=pose(g,a,d,a);Obs o=new Obs(-1,false,-1);
  System.out.println("L20 signed chart soft wall "+a+"→"+b+" heading="+d);
  s.advance(2,Q,o);eq(s.head,b);eq(s.visibleTile(b),-1);eq(g.tile(b),0);
  eq(o.calls,1);yes(Arrays.equals(g.map,saved)&&s.status==CompletionShadowReference.Status.RUNNING);
  int prior=s.moved;for(int i=0;i<4;i++)s.advance(2,Q,o);
  yes(s.moved>prior&&g.tile(b)==0&&Arrays.equals(g.map,saved));
 }
 static void transitions()throws Exception {
  Game l20=CompletionMotionEnvelopeTest.load("level-20");
  int d=0;while(d<6&&l20.edgeProjectedNext(1,d,d)!=2050)d++;
  yes(d<6);CompletionShadowReference s=pose(l20,1,d,1);
  Obs o=new Obs(-1,false,-1);
  s.advance(4,Q,o);eq(s.head,2050);for(int i=0;i<4;i++)s.advance(4,Q,o);eq(s.head,3206);eq(l20.face(s.head),1);eq(o.calls,2);
  Game l21=CompletionMotionEnvelopeTest.load("level-21");
  d=0;while(d<4&&l21.edgeProjectedNext(1288,d,d)!=1287)d++;
  yes(d<4);s=pose(l21,1288,d,1288);o=new Obs(-1,false,-1);
  s.advance(5,Q,o);eq(s.head,1287);for(int i=0;i<4;i++)s.advance(5,Q,o);eq(s.head,263);eq(l21.face(s.head),0);eq(o.calls,2);
 }
 public static void main(String[] args)throws Exception{
  hard();soft();transitions();
  for(int n:new int[]{4,6})for(int h=0;h<n;h++){
   eq(CompletionShadowReference.rejectTurn(n,CompletionShadowReference.rejectTurn(n,h,1),0),h);
  }
  System.out.println("SIS_COMPLETION_SHADOW_HARD_SOFT_APERTURE_EDGE_SOURCE_FIXTURES_PASS");
 }
}
