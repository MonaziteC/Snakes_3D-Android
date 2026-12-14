"""Run identical Game+Scene channel paths against the checkout selected in argv[1]."""
from pathlib import Path
import os,subprocess,sys
here=Path(__file__).resolve().parent
template=here.parent/'pickup-effects/verify_scene.py'
os.chdir(sys.argv[1])
s=template.read_text().split('host+=method',1)[0]
s=s.replace('here=P(__file__).resolve().parent','here=P.cwd()/"verification"/"pickup-effects"')
env={}
exec(compile(s,str(template),'exec'),env)
env['env']['java']('io.monazite.snakes.Main',env['host']+env['method']('  void begin(')+env['method']('  void open(')+'\n}')
src=env['src'];work=env['work'];out=work/'classes';out.mkdir()
files=[str(p) for p in work.rglob('*.java')]+[str(p) for p in src.glob('*.java') if p.stem not in {'Main','OriginalSnakeRibConfig','TouchProbe','HdHudAtlas','OriginalHudVectors','HudHanWeights'}]
subprocess.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-source','8','-target','8','-d',str(out),*files,str(here/'ChannelFrames.java')],check=True)
subprocess.run(['java','-ea','-cp',str(out),'io.monazite.snakes.ChannelFrames'],check=True)
