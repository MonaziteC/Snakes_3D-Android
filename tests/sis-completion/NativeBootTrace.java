package io.monazite.snakes;
import java.nio.file.*;import java.io.*;import java.util.*;
import java.util.function.Predicate;
public final class NativeBootTrace{
 static final String[] N={"03","20","21"};
 static final int[][] E={{9,1,0,1,9,1,9,2,9,3},{28,0,30,130,27,30,26,30,25,30},{4,1,15,130,5,15,6,15,7,15}};
 static void eq(int a,int b){if(a!=b)throw new AssertionError(a+" != "+b);}
 static void yes(boolean a){if(!a)throw new AssertionError();}
 static Game game(String n)throws Exception{
  return new Game(Files.newInputStream(Paths.get("assets/maps/level-"+n)),Files.newInputStream(Paths.get("assets/original/level-"+n+".lsc")),"level-"+n,s->{},new Random(19));
 }
 static int packedOpcode(String n)throws Exception{try(DataInputStream d=new DataInputStream(Files.newInputStream(Paths.get("assets/maps/level-"+n)))){d.skipBytes(12);return d.readUnsignedShort();}}
 // 5de4 reads bits least-significant first; 3b928..3b968 reads logical X,Y,Z.
 static int bits(byte[] a,int offset,int n){int v=0;for(int j=0;j<n;j++)v|=((a[(offset+j)>>3]>>>((offset+j)&7))&1)<<j;return v;}
 static final int[] SPAWN_PACKET_BIT={2121,8275,7179};
 static CompletionNativeBoot.NativeMapSeed datSeed(String n,int idx,Game g)throws Exception{
  byte[] a=Files.readAllBytes(Paths.get("assets/original/level-"+n+".dat"));
  int gridBit=40+24*bits(a,24,16); // 3afd8..3b110: 16-bit list length, entries each 3 bytes.
  int rawDirBit=gridBit+1+8+16+32+32+256; // 3b110 then 3b4d0..3b620
  int pos=SPAWN_PACKET_BIT[idx];eq(bits(a,pos,3),1); // section11 encoding 1+00; dispatch 3b9f8.
  eq(bits(a,0,8),g.n);eq(bits(a,8,8),2);eq(bits(a,16,8),g.n);
  return new CompletionNativeBoot.NativeMapSeed(g.n,g.rawMode,bits(a,gridBit,1)==1,
      p(bits(a,pos+3,8),bits(a,pos+19,8),bits(a,pos+11,8)),bits(a,rawDirBit,8));
 }
 static OriginalSignedEdgeStep.Pos p(int x,int z,int f){return new OriginalSignedEdgeStep.Pos(x,z,f);}
 static CompletionNativeBoot boot(Game g,int raw,OriginalSignedEdgeStep.Pos p){
  return new CompletionNativeBoot(new CompletionNativeBoot.NativeMapSeed(g.n,g.rawMode,g.dirs==6,p,raw));
 }
 static int cell(Game g,OriginalSignedEdgeStep.Pos p){return g.coordinate(p.x,p.z,p.face);}
 static boolean plain(Game g,OriginalSignedEdgeStep.Pos p){
  int c=cell(g,p);return g.tile(c)==-1&&!g.gap(c)&&!g.wall(c)&&g.active(c)==null;
 }
 static void rec(CompletionNativeBoot b,int i,OriginalSignedEdgeStep.Pos p,int flags){
  CompletionOccupancyEvents.Record r=b.occ.ring[0][i&63];
  eq(r.x,p.x*4096);eq(r.z,p.z*4096);eq(r.y,p.face*4096);eq(r.flags,flags);yes(r.coordinate&&r.flagsKnown);
 }
 static void run(String n,int idx,int[] e)throws Exception{
  Game g=game(n);CompletionNativeBoot.NativeMapSeed dat=datSeed(n,idx,g);
  int raw=dat.opcode;eq(raw,e[3]);eq(packedOpcode(n),raw);yes(dat.hex==(g.dirs==6));
  int fx=dat.spawn.x,fz=dat.spawn.z,face=dat.spawn.face;
  yes(dat.spawn.equals(p(g.gridX(g.spawn),g.gridZ(g.spawn),g.face(g.spawn))));
  eq(fx,e[0]);eq(fz,e[2]);eq(face,e[1]);
  for(int f=0;f<2;f++){
   OriginalSignedEdgeStep.Pos spawn=p(fx,fz,f);
   CompletionNativeBoot b;
   try{b=boot(g,raw,spawn);}catch(IllegalArgumentException e0){System.out.printf("%s opposite face=%d bootstrap edge rejected%n",n,f);continue;}
   eq(b.length,5);eq(b.occ.cursor[0],5);eq(b.accumulator,0);eq(b.quarters,0);
   for(int i=1;i<6;i++)rec(b,i,spawn,(i==1||i==5)?0x800:0);
   if(f==face){yes(b.bootFirst.equals(p(e[4],e[5],f)));yes(b.target.equals(p(e[6],e[7],f)));}
   else {yes(b.bootFirst.equals(p(2*fx-e[4],2*fz-e[5],f)));yes(b.target.equals(p(2*fx-e[6],2*fz-e[7],f)));}
   Predicate<OriginalSignedEdgeStep.Pos> fixtureCandidate=pos->true;
   // This validates decoded boot/writes, not actual game Q or map safety.
   CompletionNativeBoot m=boot(g,raw,spawn);
   for(int j=0;j<3;j++){yes(m.micro(16384,raw,false,fixtureCandidate));rec(m,6+j,spawn,0x8000);}
   OriginalSignedEdgeStep.Pos snap=m.target;
   yes(m.micro(16384,raw,false,fixtureCandidate));
   rec(m,9,snap,0x8800);eq(m.accumulator,0);eq(m.closedCells,1);
   eq(m.occ.occupant(0,cell(g,snap)),1);
   if(f==face)yes(m.target.equals(p(e[8],e[9],face)));
   for(int j=0;j<3;j++)yes(m.micro(16384,raw,true,fixtureCandidate));
   rec(m,12,snap,0x8000);
   // Real pinned geometry conservative mode: no outcome-affecting material or object admitted.
   int accepted=0;
   while(accepted<128&&b.micro(3840,raw,false,pos->plain(g,pos)))accepted++;
   System.out.printf("%s face=%d authored=%s knownPrefixMicros=%d quartersWritten=%d closed=%d planned=%d length=%d stopPending=%s%n",
      n,f,f==face,accepted,b.writes-5,b.closedCells,b.planned,b.length,b.target);
  }
 }
 static void wrap()throws Exception{
  Game g=game("21");CompletionNativeBoot b=boot(g,130,p(29,15,1));
  yes(b.bootFirst.equals(p(30,15,1)));yes(b.target.equals(p(31,15,1)));
  for(int i=0;i<16;i++)yes(b.micro(3840,130,false,q->true));
  yes(b.live.equals(p(29,15,1)));eq(b.quarters,3);eq(b.accumulator,15360);
  for(int i=0;i<2;i++)yes(b.micro(3840,130,false,q->true));
  yes(b.live.equals(p(31,15,1)));yes(b.target.equals(p(0,15,1)));
  eq(b.occ.occupant(0,cell(g,p(0,15,1))),1);rec(b,9,p(31,15,1),0x8800);
  for(int i=0;i<17;i++)yes(b.micro(3840,130,true,q->true));
  yes(b.live.equals(p(0,15,1)));rec(b,13,p(0,15,1),0x8800);
  eq(b.occ.occupant(0,cell(g,p(1,15,1))),0);
 }
 public static void main(String[] x)throws Exception{
  for(int i=0;i<N.length;i++)run(N[i],i,E[i]);wrap();
  System.out.println("SIS_BOOT_RAW_5_RING_RECORDS_QUARTERS_FORWARD_AND_PERIODIC_WRAP_PASS");
 }
}
