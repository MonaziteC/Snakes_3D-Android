package io.monazite.snakes;

import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class MenuRoutesTest {
    public static void main(String[] args)throws Exception{
        Path langs=Paths.get(args[0]);
        String[] names=Files.readAllLines(langs.resolve("01"),StandardCharsets.UTF_8).toArray(new String[0]);
        String[] assets;
        try(java.util.stream.Stream<Path> stream=Files.list(langs)){
            assets=stream.map(a->a.getFileName().toString()).sorted().toArray(String[]::new);
        }
        List<String> menu=Arrays.asList(MenuLanguages.named(assets,names));
        if(menu.size()!=44 || !menu.containsAll(Arrays.asList("01","15","16","29","30","31","94"))
                || !Collections.disjoint(menu,Arrays.asList("157","158","160","161")))throw new AssertionError(menu);
        long tick=OriginalWorldClock.PERIOD_NS;
        int[] pages={1002,1003,1004,1005,1006,1009,1015,1019,1021,1022,1100};
        for(int page:pages){
            SubmenuMotion m=new SubmenuMotion();
            AtomicInteger calls=new AtomicInteger();
            long now=3*tick;
            m.enter(page,now);
            if(!m.moving(page))throw new AssertionError("missing entry: "+page);
            m.leave(page,calls::incrementAndGet);
            m.leave(page,()->calls.addAndGet(100));
            if(!m.outgoing(page) || m.ready(page,true)!=null)throw new AssertionError(page);
            for(int j=1;j<=4;j++){
                m.tick(true,now+j*tick,page);
                if(m.ready(page,true)!=null)throw new AssertionError("early switch: "+j);
            }
            m.tick(true,now+5*tick,page);
            Runnable action=m.ready(page,true);
            if(action==null)throw new AssertionError("no switch");
            action.run();
            if(calls.get()!=1 || m.ready(page,true)!=null)throw new AssertionError(calls.get());
        }
        System.out.println("MENU_LANGUAGES_PASS 44 named, excludes 4 placeholders");
        System.out.println("MENU_MOTION_PASS 11 page IDs, 5-tick handoff and no double activation");
    }
}
