package io.monazite.snakes;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.InputStream;
import java.io.IOException;
import java.util.HashMap;

/** Optional individually cropped 4x HUD cells. Original assets remain the fallback. */
final class HdHudAtlas {
  static final int FACTOR=4;
  private static final String[] NAMES={"life","health_normal","boost","clock",
      "evolver_bar-empty","evolver_bar-full","shield","tunnel","tele","bigfatnumbers","mainlogo","mastlogo"};
  private static final int[][] SPECS={
      {56,17,1},{43,9,65},{46,14,52},{22,22,9},{93,4,1},{93,4,1},
      {18,18,12},{18,18,12},{18,18,12},{15,14,10},{167,65,1},{167,65,1}};
  private final AssetManager assets;
  private final HashMap<String,Strip> optional=new HashMap<>();
  HdHudAtlas(AssetManager assets){this.assets=assets;}
  private static final class Strip {
    final Bitmap full;
    final Bitmap[] frames;
    final int height;
    Strip(Bitmap image,int count){full=image;frames=new Bitmap[count];height=image.getHeight()/count;}
    Bitmap frame(int i){
      if(frames[i]==null)frames[i]=Bitmap.createBitmap(full,0,i*height,full.getWidth(),height);
      return frames[i];
    }
  }
  Bitmap frame(String key,int index,int count){
    int slot=0;
    while(slot<NAMES.length&&!NAMES[slot].equals(key))slot++;
    if(slot==NAMES.length||count!=SPECS[slot][2]||index<0||index>=count)return null;
    if(!optional.containsKey(key)){
      Strip candidate=null;
      try(InputStream in=assets.open("sprites-hd/"+key+".png")){
        Bitmap full=BitmapFactory.decodeStream(in);
        if(full!=null&&full.getWidth()==SPECS[slot][0]*FACTOR
            &&full.getHeight()==SPECS[slot][1]*count*FACTOR&&full.hasAlpha()){
          candidate=new Strip(full,count);
        }
      }catch(IOException ignored){ }
      optional.put(key,candidate);
    }
    Strip strip=optional.get(key);
    return strip==null?null:strip.frame(index);
  }
}
