import java.net.*;
import java.nio.file.*;
import java.io.*;
import java.util.*;
import javax.tools.*;
public class MemLaunch {
 static class Code extends SimpleJavaFileObject {
  String src; ByteArrayOutputStream bytes=new ByteArrayOutputStream();
  Code(String name,String src,Kind kind){super(URI.create("mem:///"+name.replace('.','/')+kind.extension),kind);this.src=src;}
  public CharSequence getCharContent(boolean b){return src;}
  public OutputStream openOutputStream(){return bytes;}
 }
 public static void main(String[] a) throws Exception {
  JavaCompiler javac=ToolProvider.getSystemJavaCompiler();
  StandardJavaFileManager file=javac.getStandardFileManager(null,null,null);
  Map<String,Code> out=new HashMap<>(); List<JavaFileObject> src=new ArrayList<>();
  for(int j=2;j<a.length;j+=2)src.add(new Code(a[j],new String(Files.readAllBytes(Paths.get(a[j+1])),"UTF-8"),JavaFileObject.Kind.SOURCE));
  JavaFileManager mem=new ForwardingJavaFileManager<StandardJavaFileManager>(file){
   public JavaFileObject getJavaFileForOutput(Location l,String n,JavaFileObject.Kind k,FileObject s){
    Code c=new Code(n,null,k);out.put(n,c);return c;
   }};
  List<String> opts=new ArrayList<>(Arrays.asList("-source","8","-target","8","-proc:none"));
  if(!a[1].isEmpty())opts.addAll(Arrays.asList("-classpath",a[1]));
  if(!javac.getTask(null,mem,null,opts,null,src).call())System.exit(2);
  ClassLoader cl=new ClassLoader(MemLaunch.class.getClassLoader()){
   protected Class<?> findClass(String n) throws ClassNotFoundException{
    Code c=out.get(n);if(c==null)throw new ClassNotFoundException(n);
    byte[] b=c.bytes.toByteArray();return defineClass(n,b,0,b.length);
   }};
  System.err.println("Java8 compile classes="+out.size());
  java.lang.reflect.Method m=cl.loadClass(a[0]).getDeclaredMethod("main",String[].class);
  m.setAccessible(true);m.invoke(null,(Object)new String[0]);
 }
}