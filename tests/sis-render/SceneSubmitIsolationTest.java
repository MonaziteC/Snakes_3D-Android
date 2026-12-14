package io.monazite.snakes;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicInteger;

final class SceneSubmitIsolationTest {
  static void need(boolean b,String why){if(!b)throw new AssertionError(why);}
  static void await(CountDownLatch l) throws InterruptedException{
    need(l.await(5,TimeUnit.SECONDS),"test rendezvous timeout");
  }
  static void caseOf(boolean split) throws Exception{
    final Object host=new Object();
    final CountDownLatch inSubmit=new CountDownLatch(1),release=new CountDownLatch(1),
        trying=new CountDownLatch(1),updated=new CountDownLatch(1);
    final AtomicLong t=new AtomicLong();
    final OriginalWorldClock clock=new OriginalWorldClock(t::get);
    final long ticket=clock.resume();
    final AtomicInteger next=new AtomicInteger(),world=new AtomicInteger();
    final int[] submitted={-1};
    final Runnable gpu=()->{
      inSubmit.countDown();
      try{await(release);}catch(InterruptedException e){throw new AssertionError(e);}
    };
    ExecutorService pool=Executors.newSingleThreadExecutor();
    try{
      // Fake driver blocks once. Capture one immutable frame before the boundary.
      Future<?> draw=pool.submit(()->{
        if(split){
          synchronized(host){submitted[0]=next.get();}
          gpu.run();
        }else synchronized(host){submitted[0]=next.get();gpu.run();}
      });
      await(inSubmit);
      // GPU call begins with a world callback already 5ms from deadline.
      t.set(clock.deadline()-5_000_000);
      t.addAndGet(40_000_000);
      Thread ui=new Thread(()->{
        trying.countDown();
        synchronized(host){next.incrementAndGet();clock.dispatch(ticket,world::incrementAndGet);}
        updated.countDown();
      },"scene-fixture-ui");
      ui.start();await(trying);
      if(split){
        await(updated);
        need(world.get()==1&&next.get()==1&&submitted[0]==0&&!draw.isDone(),
            "detached submit should not block a due callback or mutate prepared frame");
        need(clock.deadline()==t.get()+OriginalWorldClock.PERIOD_NS,"world callback catch-up changed");
      }else{
        final long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(5);
        while(ui.getState()!=Thread.State.BLOCKED&&System.nanoTime()<deadline)Thread.yield();
        need(ui.getState()==Thread.State.BLOCKED&&world.get()==0&&next.get()==0,
            "old submit must hold host monitor");
      }
      release.countDown();draw.get(5,TimeUnit.SECONDS);await(updated);
      need(submitted[0]==0&&world.get()==1,"number of submitted/callback frames changed");
      System.out.printf("SCENE_LOCK_ORDER_PASS split=%s virtualSubmitMs=40 beforeReleaseUpdates=%d%n",split,split?1:0);
    }finally{release.countDown();pool.shutdownNow();}
  }
  // Body below is extracted from A1 Scene to avoid testing a separately invented rule.
  static int historyForFrame(boolean sameCamera,boolean opening,int nextTick,int previousTick){
    return sameCamera&&opening&&nextTick>=previousTick?previousTick:-1;
  }
  public static void main(String[] args)throws Exception{
    caseOf(false);caseOf(true);
    need(historyForFrame(false,true,100,99)==-1,"camera replaced during submission");
    need(historyForFrame(true,false,133,132)==-1,"intro ended");
    need(historyForFrame(true,true,1,99)==-1,"same-camera rewind");
    need(historyForFrame(true,true,104,-1)==-1,"surface/context invalidates history");
    need(historyForFrame(true,true,103,103)==103,"pause/repeat on same camera");
    System.out.println("SCENE_HISTORY_BOUNDARY_PASS");
  }
}
