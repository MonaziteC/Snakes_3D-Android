package io.monazite.snakes;
final class WorldGameFixture {
 static final long P=46_874_000L;
 static Game game() throws Exception {
  String n="level-03";
  java.nio.file.Path p=java.nio.file.Path.of(System.getProperty("snakes.assets", "assets"));
  try(var a=java.nio.file.Files.newInputStream(p.resolve("maps").resolve(n));
      var b=java.nio.file.Files.newInputStream(p.resolve("original").resolve(n+".lsc"))) {
   Game g=new Game(a,b,n,s->{});
   g.wait=false;
   g.frac=0;
   return g;
  }
 }
 static void eq(long a,long b){if(a!=b)throw new AssertionError(a+" != "+b);}
 public static void main(String[] args) throws Exception {
  for(long ms:new long[]{100,150,300}) {
   Game g=game(); long[] ns={0};
   OriginalWorldClock c=new OriginalWorldClock(()->ns[0]); long id=c.resume();
   ns[0]=ms*1_000_000L;
   if(!c.dispatch(id,()->g.worldTick(.09f)))throw new AssertionError("not dispatched");
   eq(g.ticks,1); eq(g.base,40); eq(g.currentQ,3846); eq((long)(g.frac*16384),3844);
   eq(c.deadline(),ns[0]+P);
  }
  Game steady=game(), jitter=game();
  for(int i=0;i<15;i++){
   steady.advanceVisual(.016f);steady.advanceVisual(.016f);steady.advanceVisual(.014874f);
   jitter.advanceVisual(.09f);
   steady.worldTick(.046874f);jitter.worldTick(.046874f);
  }
  eq(steady.head,jitter.head); eq(steady.heading,jitter.heading);
  eq(steady.ticks,jitter.ticks); eq(Float.floatToIntBits(steady.frac),Float.floatToIntBits(jitter.frac));
  long[] ns={0};
  Game s=game();
  OriginalWorldClock c=new OriginalWorldClock(()->ns[0]);long id=c.resume();
  c.pause();ns[0]+=1_500_000_000L;
  c.dispatch(id,()->s.worldTick(.09f));eq(s.ticks,0);
  long resumed=c.resume();
  eq(c.deadline(),ns[0]+P);
  if(c.dispatch(resumed,()->s.worldTick(.046874f)))throw new AssertionError("catch-up after pause");
  eq(s.ticks,0);
  ns[0]+=P;
  if(!c.dispatch(resumed,()->s.worldTick(.046874f)))throw new AssertionError("resume not dispatched");
  eq(s.ticks,1);eq(s.currentQ,3846);eq((long)(s.frac*16384),3844);
  System.out.println("ASTRA2_WORLD_GAME_L03_PASS");
 }
}
