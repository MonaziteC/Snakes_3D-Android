package android.content.res;
public class AssetManager {
 public String[] list(String path)throws java.io.IOException {
   java.io.File f=new java.io.File(System.getProperty("assets"),path);
   String[] a=f.list();if(a==null)return new String[0];java.util.Arrays.sort(a);return a;
 }
 public java.io.InputStream open(String path)throws java.io.IOException{
   return new java.io.FileInputStream(new java.io.File(System.getProperty("assets"),path));
 }
}
