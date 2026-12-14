import os,sys,json,re,subprocess
from pathlib import Path
HERE=Path(__file__).resolve().parent
os.chdir(HERE.parent.parent)
launcher=(HERE.parent/'completion-look'/'MemLaunch.java').read_text()
overlay={'CompletionAndroidInputHistoryTest':(HERE/'CompletionAndroidInputHistoryTest.java').read_text()}
S={p.stem:p.read_text() for p in Path('src/io/monazite/snakes').glob('*.java')}
for n,v in overlay.items():
 if not isinstance(v,str):
  old=S[n].split('\n');v='\n'.join(y for x in v for y in ([x] if isinstance(x,str) else old[x[0]:x[0]+x[1]]))
 S[n]=v
def run(*,target,j8):
 fds=[]
 def fd(s):
  f=os.memfd_create('java');os.write(f,s.encode());fds.append(f);return '/proc/self/fd/'+str(f)
 jar=os.path.join(os.environ.get('ANDROID_HOME','../sdk'),'platforms/android-35/android.jar')
 compiler=launcher if j8 else launcher.replace('Arrays.asList("-source","8","-target","8","-proc:none")','Arrays.asList("-proc:none")')
 cmd=['java','-Xmx256m','-cp',jar,'-m','jdk.compiler/com.sun.tools.javac.launcher.Main',fd(compiler),'io.monazite.snakes.'+target,jar]
 for n,v in S.items(): cmd += ['io.monazite.snakes.'+n,fd(v)]
 subprocess.run(cmd,check=True,pass_fds=fds)
 for f in fds:os.close(f)
T=S.pop('CompletionAndroidInputHistoryTest')
S['Verify']='package io.monazite.snakes; public class Verify {public static void main(String[] a){System.out.println("Actual handoff and observer sources compiled");}}'
run(target='Verify',j8=True)
s=S['Main']
r=Path('verification/input-corners/run.py').read_text()
exec(r[r.index('def part('):r.index('with tempfile.')],globals())
S['Main']=src
for k in ('Scene','TouchProbe','OriginalHudVectors'): S.pop(k,None)
for n,p in [('WindowSerialTest','verification/input-corners/WindowSerialTest.java'),('RepeatedSideTest','verification/input-corners/RepeatedSideTest.java'),('OriginalTurnRouteTraceTest','tests/OriginalTurnRouteTraceTest.java')]:S[n]=Path(p).read_text()
S['Verify']='package io.monazite.snakes; public class Verify {public static void main(String[] a)throws Exception{CompletionAndroidInputHistoryTest.main(a);WindowSerialTest.main(a);RepeatedSideTest.main(a);}}'
S['CompletionAndroidInputHistoryTest']=T
run(target='Verify',j8=False)
