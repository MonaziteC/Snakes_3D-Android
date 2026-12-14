package io.monazite.snakes;

final class OriginalInputTraceTest {
 public static void main(String[] args){
  OriginalInputTrace trace=new OriginalInputTrace();
  for(int i=0;i<OriginalInputTrace.COUNT+12;i++)trace.mark(OriginalInputTrace.ANDROID_DOWN,11,i,7,3);
  String[] rows=trace.snapshot().split("\\n");
  if(rows.length!=OriginalInputTrace.COUNT||!rows[0].endsWith(",1,11,12,7,3")
      ||!rows[rows.length-1].endsWith(",1,11,4107,7,3"))throw new AssertionError();
  long previous=Long.MIN_VALUE;
  for(String row:rows){long now=Long.parseLong(row.substring(0,row.indexOf(',')));if(now<previous)throw new AssertionError();previous=now;}
  System.out.println("bounded private input timing capture:" + rows.length);
 }
}