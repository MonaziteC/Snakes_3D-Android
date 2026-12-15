package io.monazite.snakes;
final class L26HeldTrial {
 final int[] history=new int[512];
 int writer,reader,held,debounced;
 private void push(){history[writer]=held;writer=(writer+1)&511;}
 void active(int m){if((m&~39)!=0)throw new IllegalArgumentException("unknown L26 held key");held=debounced=m;push();}
 int before(int phase){
   if(phase<2){push();return 0;}
   if(phase==2)reader=0;
   int next=history[reader];
   debounced&=~(held^next);
   held=next;
   reader=(reader+1)&511;
   if(reader>=writer)reader-=writer;
   int armed=held&~debounced;
   debounced|=armed;
   return armed;
 }
}
