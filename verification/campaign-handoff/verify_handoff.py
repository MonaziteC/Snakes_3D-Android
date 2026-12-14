import pathlib,os,sys,json,subprocess
HERE=pathlib.Path(__file__).resolve().parent
os.chdir(HERE.parent.parent)
P=pathlib.Path('.'); files={p.stem:p.read_text() for p in (P/'src/io/monazite/snakes').glob('*.java')}
launch=(HERE.parent/'completion-look'/'MemLaunch.java').read_text()
test=(HERE/'CampaignHandoffTest.java').read_text()
actual=files['Main']
def run(files,entry,extra_cp):
 ids=[]
 def fd(s):
  d=os.memfd_create('java');os.write(d,s.encode());ids.append(d);return '/proc/self/fd/'+str(d)
 cp=['-cp',extra_cp] if extra_cp else []
 a=['java','-Xmx256m']+cp+['-m','jdk.compiler/com.sun.tools.javac.launcher.Main',fd(launch),'io.monazite.snakes.'+entry,extra_cp]
 for n,s in files.items():a+=['io.monazite.snakes.'+n,fd(s)]
 subprocess.run(a,pass_fds=ids,check=True)
 for d in ids:os.close(d)
jar=os.path.join(os.environ.get('ANDROID_HOME','../sdk'),'platforms/android-35/android.jar')
files['Main']=actual
files['Verify']= 'package io.monazite.snakes; public class Verify{public static void main(String...s){System.out.println("Actual patched Android Main compiled");}}'
run(files,'Verify',jar)
def method(sig):
 a=actual.index(sig); j=actual.index('{',a); d=1
 for k in range(j+1,len(actual)):
  d+=(actual[k]=='{')-(actual[k]=='}')
  if d==0:return actual[a:k+1]
m='''package io.monazite.snakes;
import java.nio.file.*;
final class Main{
 static final int PLAY=1,PAUSE=2,INTRO=3,SELECT=4,END=5;
 final String[] order=Files.readAllLines(Paths.get("assets/order")).toArray(new String[0]);
 Main()throws Exception{}
 int index,screen,opens,stageScore,stageLives=3,stageLetters,stageNokia,stageNokiaMask,selection;
 boolean running=true,practice,renderProbe;
 Game game;
 void choose(int i){screen=SELECT;}
 void open(int i){
   index=i;opens++;
   try{game=CampaignHandoffTest.map(order[i]);}catch(Exception e){throw new RuntimeException(e);}
   game.score=stageScore;game.lives=stageLives;game.letters=stageLetters;game.nokia=stageNokia;game.wordHud.nokia.collected=stageNokiaMask;
   screen=game.training?INTRO:game.ending?END:PLAY;
   game.ordinaryCompletionEnabled=OrdinaryCompletionSequence.hasFollowingOrdinary(order,index);
 }
 boolean tryAdvance(){return advanceOrdinaryCampaign();}
'''+method('private boolean advanceOrdinaryCampaign()')+'\n'+method('  void next()')+'\n}'
files['Main']=m
files['CampaignHandoffTest']=test
for k in ('Scene','TouchProbe','OriginalHudVectors','HdHudAtlas','HudHanWeights','OriginalSnakeRibConfig'):files.pop(k,None)
run(files,'CampaignHandoffTest','')
