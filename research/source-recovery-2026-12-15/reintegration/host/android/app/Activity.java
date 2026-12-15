package android.app;
public class Activity extends android.content.ContextWrapper {
 public Activity(){super(null);}
 public android.content.res.AssetManager getAssets(){return new android.content.res.AssetManager();}
}
