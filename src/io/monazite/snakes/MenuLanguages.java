package io.monazite.snakes;

import java.util.ArrayList;

/** Keep SIS data-only/variant files accessible to old saves but out of the picker. */
final class MenuLanguages {
    private MenuLanguages() {}

    static String[] named(String[] assets,String[] catalog) {
        ArrayList<String> result=new ArrayList<>();
        for(String key:assets){
            try{
                int id=Integer.parseInt(key);
                if(id<=0 || id>=catalog.length-410)continue;
                String name=catalog[id+410].trim();
                if(!name.isEmpty() && !name.startsWith("qtn_") && !name.startsWith("S60 ·"))result.add(key);
            }catch(NumberFormatException ignored){}
        }
        return result.toArray(new String[0]);
    }
}
