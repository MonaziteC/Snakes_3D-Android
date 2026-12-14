"""Extract the real Android gameplay host entry methods for a local Java fixture."""
from pathlib import Path
import os,subprocess
here=Path(__file__).resolve().parent
os.chdir(here.parent.parent)
template=here.parent/'pickup-effects/verify_scene.py'
env={'__file__':str(template)}
exec(compile(template.read_text().split('host+=method',1)[0],str(template),'exec'),env)
host=env['host'].replace(' Game load(String n){',''' int multiTouchProbe,reloadLoads;
 void dispatch(){tickWorldAndOpening(.046874f);}
 Game load(String n){return load(n,new Random(7));}
 Game load(String n,Random rng){
 reloadLoads++;
''').replace('x->{},new Random(7)','x->{},rng')
extract=env['method']
for text in ('  void begin(','  void open(','  private void tickWorldAndOpening(','  private void reloadDeathAttempt('):
 if text in env['actual']:host+=extract(text)+'\n'
env['env']['java']('io.monazite.snakes.Main',host+'\n}')
src=env['src'];work=env['work'];out=work/'classes';out.mkdir()
files=[str(p) for p in work.rglob('*.java')]+[str(p) for p in src.glob('*.java') if p.stem not in {'Main','OriginalSnakeRibConfig','TouchProbe','HdHudAtlas','OriginalHudVectors','HudHanWeights'}]
subprocess.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-source','8','-target','8','-d',str(out),*files,str(here/'RespawnReload.java')],check=True)
subprocess.run(['java','-ea','-cp',str(out),'io.monazite.snakes.RespawnReload'],check=True)
