#!/usr/bin/env python3
"""Private L26 source gate: real Game and RuntimeCamera, exact Main and SisMenu method excerpts.
Requires already-applied L26 patch on root commit 3524375. No Android SDK, APK, or writes.
"""
import os,pathlib,re,subprocess,sys,json,hashlib
if len(sys.argv) not in (2,6):
 raise SystemExit("TREE [COMPACT_LEDGER B64.1 B64.2 REPLAY.java]")
ROOT=pathlib.Path(sys.argv[1]).resolve()
J="src/io/monazite/snakes/"
P=pathlib.Path(__file__).resolve().parent
if len(sys.argv)==6:
 logs,p1,p2,play=map(pathlib.Path,sys.argv[2:])
else:
 logs,p1,p2,play=(P/n for n in ("astra2-L26-final-compact-ledger.txt",
  "astra2-L26-native-natural-tape-base64.1.txt","astra2-L26-native-natural-tape-base64.2.txt",
  "astra2-L26-campaign-entry-full-replay.java"))
ledger=logs.read_text(encoding="utf-8").splitlines()
tape=p1.read_text().strip()+p2.read_text().strip()
replay=play.read_text()
pins={"src/io/monazite/snakes/Game.java":"91b2d445429451d4ba2e5b9b0d22e0994a0284cf8e8387d10f5e6a2bc0d8b2a7","src/io/monazite/snakes/L26CampaignPreview.java":"8d01b5095ec9bbaecd5c4e1f55dd08d0440bc7408c8361be77291b2e4c11e99b","src/io/monazite/snakes/L26HeldTrial.java":"4cac5c14b5c93efa5f5cbfdd8cbcdebfe8a8083efe8ed094947b9f9145a418ee","src/io/monazite/snakes/Main.java":"ef8988567b7dc1efb41292b4e51f92035fb0bf60abc3ac5fe92f88804d67ec3f","src/io/monazite/snakes/OrdinaryCompletionSequence.java":"2ab3ca012e7bb0f64a1d024e41061221eaac92fb880e5190c1f2d550a0dd9c3c","src/io/monazite/snakes/OriginalLiveOpeningBody.java":"7477c555bf2398d99a4f2d7ece24c48bd904cd7c205ff6e37b02aaca94060b93","src/io/monazite/snakes/SisMenu.java":"b0d61ddc7d6c1aeca2e7624a6458de7366d80092cf30b1389388c6618c479162"}
pins["src/io/monazite/snakes/OriginalMode3RenderRing.java"]="d7ed4d2c19329ea4d4247dfcf6f448ad59e7ef71a99cf3612ee01bcb11f89da3"
for path,sha in pins.items():
 actual=hashlib.sha256((ROOT/path).read_bytes()).hexdigest()
 if actual!=sha:raise SystemExit("source differs: "+path+" "+actual)
if hashlib.sha256((ROOT/"assets/order").read_bytes()).hexdigest()!="7493cacfe263781606c58c25f542ad69d7e66cdb41be5c864b5040ecfa83cc41":
 raise SystemExit("unexpected authored campaign order")
merged={J+p.name:p.read_text() for p in (ROOT/J).glob("*.java")}
merged["tests/RecoveredPreviewHostGate.java"]=(ROOT/"tests/RecoveredPreviewHostGate.java").read_text()
src={p.removeprefix(J).removesuffix(".java"):code for p,code in merged.items() if p.startswith(J)
     and not re.search(r"^import (android|javax.microedition)|\bMain\.",code,re.M) and not p.endswith("/Main.java")}
src["L07CompletionTrial"]=merged[J+"L07CompletionTrial.java"]
actual=merged[J+"Main.java"]
def method(s,signature):
 a=s.index(signature);p0=s.index("{",a);depth=1
 for k in range(p0+1,len(s)):
  depth+=(s[k]=='{')-(s[k]=='}')
  if not depth:return s[a:k+1]
 assert False,signature
defs="""
package io.monazite.snakes;
import java.nio.file.*;
import java.io.*;
import java.util.*;
import static java.lang.Math.*;
final class __CLASS__ {
 static final int PLAY=1,INTRO=2,SELECT=3,END=4;
 private static final boolean NATIVE_OPENING_PREVIEW_BUILD=true;
 private static final boolean NATIVE_L26_COMPLETION_PREVIEW_BUILD=__SWITCH__;
 private boolean explicitNativeOpeningPreview,l26CampaignPreview;
 String saveNamespace="snakes";
 final String[] order=Files.readAllLines(Paths.get("assets/order")).toArray(new String[0]);
 boolean running=true,practice,renderProbe;
 int screen=PLAY,index,selection,stageScore,stageLives=3,stageLetters,stageNokia,stageNokiaMask,loads,chapter;
 int camera,multiTouchProbe;
 Game game,frameProbeGame;
 final TouchControls controls=new TouchControls();
 static final class Hud {
   int last;
   final java.util.Map<Integer,Object> menuTouches=new java.util.HashMap<>();
   final java.util.Map<Integer,Object> playTouches=new java.util.HashMap<>();
   void invalidate(){}
   void performHapticFeedback(int x){}
 }
 final Hud hud=new Hud();
 final String[] tracks=new String[7];
 static final class AppInfo {int flags=2;}
 final AppInfo info=new AppInfo();
 AppInfo getApplicationInfo(){return info;}
 __CLASS__() throws IOException {}
 void sound(String key){}
 void tune(String name){}
 void syncWorldClock(){}
 void stopWorldClock(){}
 void cyclePlayCamera(){}
 void pauseGame(){}
 void record(){}
 static final class Edit {
   Edit remove(String key){return this;}
   Edit putBoolean(String key,boolean b){return this;}
   void apply(){}
 }
 static final class Prefs {
   Edit edit(){return new Edit();}
   // Fill stale old save with sentinel values: clean preview launch must not read them.
   int getInt(String k,int d){return 777;}
 }
 final Prefs prefs=new Prefs();
 Map<String,Integer> savedAt=new HashMap<>();
 Map<String,Integer> savedScore=new HashMap<>();
 void save(){loads++;if(!practice){savedAt.put(saveNamespace,index);savedScore.put(saveNamespace,stageScore);}}
 boolean requestedEntry(String pkg,boolean debug,String action){
   int i=selectL26CampaignEntry(pkg,debug,action);
   saveNamespace=L26CampaignPreview.prefsName(i);
   return startL26Campaign(i);
 }
 void choose(int index){throw new AssertionError("practice fallback");}
 Game load(String n){return load(n,new Random(0){public int nextInt(int b){return 0;}});}
 Game load(String n,Random rng) {
   try(InputStream map=Files.newInputStream(Paths.get("assets/maps",n));
       InputStream script=Files.newInputStream(Paths.get("assets/original",n+".lsc"))){
    Game result=new Game(map,script,n,id->{},rng);
    result.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(Paths.get("assets/original",n+".dat")));
    return result;
   }catch(IOException ex){throw new RuntimeException(ex);}
 }
 void tick(float dt){tickWorldAndOpening(dt);}
 boolean tryNext(){return advanceOrdinaryCampaign();}
 void press(int owner,TouchControls.Action a){playPress(owner,a);}
 void release(int owner){releaseInput(owner);}
"""
sigs=("private void configureNativePreview(",
 "private void tickWorldAndOpening(float dt)","private void reloadDeathAttempt(Game previous)",
 "private boolean advanceOrdinaryCampaign()","void open(int i)","void begin(int i, boolean resume, boolean single)",
 "private int selectL26CampaignEntry(","private boolean startL26Campaign(int start)","void next()","private void clearInput()",
 "private void applyHolds(", "private void playPress(", "private void releaseInput(")
for cls,flag in (("L26MainHost","false"),("L26DefaultMainHost","false")):
 src[cls]=defs.replace("__CLASS__",cls).replace("__SWITCH__",flag)+"\n".join(method(actual,f).replace("android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE","2").replace("android.view.HapticFeedbackConstants.CLOCK_TICK","4") for f in sigs)+"\n}"


replay=replay.replace("String pkg=L26CampaignPreview.PACKAGE,action=L26CampaignPreview.ACTION;","String pkg=L26CampaignPreview.PACKAGE,previewAction=L26CampaignPreview.ACTION;").replace("true,action)","true,previewAction)").replace("false,action)","false,previewAction)")
assert len(tape)==51992 and len(ledger)==249
replay=replay.replace("__BASE64__",",\n".join(json.dumps(tape[i:i+1000]) for i in range(0,len(tape),1000)))
replay=replay.replace("__COUNT__","1562").replace("__END_ROWS__",",\n".join(map(json.dumps,ledger)))
src["L26TapeReplay"]=replay
launch=(ROOT/"verification/completion-look/MemLaunch.java").read_text()
def run(files,entry):
  fds=[]
  def fd(s):
    d=os.memfd_create("java");os.write(d,s.encode());fds.append(d)
    return f"/proc/self/fd/{d}"
  try:
     cmd=["java","-Xmx320m","-ea","-m","jdk.compiler/com.sun.tools.javac.launcher.Main",fd(launch),"io.monazite.snakes."+entry,""]
     for n,s in files.items():cmd+=["io.monazite.snakes."+n,fd(s)]
     subprocess.run(cmd,cwd=ROOT,pass_fds=fds,check=True)
  finally:
     for d in fds:os.close(d)
run(src,"L26TapeReplay")
src["RecoveredPreviewHostGate"]=merged["tests/RecoveredPreviewHostGate.java"]
run(src,"RecoveredPreviewHostGate")

m=merged[J+'SisMenu.java']
def method(s,signature):
    a=s.index(signature);start=s.index("{",a);depth=0
    for k in range(start,len(s)):
        depth+=(s[k]=='{')-(s[k]=='}')
        if depth==0:return s[a:k+1]
    raise AssertionError(signature)
const=[]
for name in ("L26_CAMPAIGN_PREVIEW","ROOT","ROOT_PREVIEW","START","RESUME","RESTART","QUIT"):
    line=next(l for l in m.splitlines() if " "+name+"=" in l or " "+name+"={" in l)
    if line not in const:const.append(line)
defs="""package io.monazite.snakes;
import java.util.*;
final class L26MenuHost {
 final Main m=new Main();
 final Main.Hud h=m.hud;
 int rootFocus;
 static final class Main {
   static final int MENU=0,HIGH=1,OPTIONS=2,HELP=3,CREDITS=4;
   int screen=MENU,returnTo,page,selection,previewRequests,ordinaryStarts,ordinarySelects;
   boolean offer;
   boolean canOfferL26CampaignPreview(){return offer;}
   boolean launchL26CampaignPreview(){if(!offer)throw new AssertionError();previewRequests++;return true;}
   void finish(){}
   void begin(int i,boolean resume,boolean single){ordinaryStarts++;}
   void choose(int i){ordinarySelects++;}
   final Hud hud=new Hud();
   final Map<String,Integer> prefs=new HashMap<String,Integer>() {
      public int getInt(String key,int d){return containsKey(key)?get(key):d;}
      public boolean contains(String key){return containsKey(key);}
   };
   static final class Hud {
      int focusScreen,focus,layoutScreen;
      final Map<Integer,Integer> menuTouches=new HashMap<>();
      void invalidate(){}
   }
 }
 void show(int[] to,int focus){list=to;h.focus=focus;}
 void exitConfirm(){list=QUIT;}
 void back(Main absent){}
 int[] list;
"""
# The production activate uses SharedPreferences.contains/getInt; preserve their signatures.
defs=defs.replace("final Map<String,Integer> prefs=new HashMap<String,Integer>() {","static class Prefs extends HashMap<String,Integer> {")
defs=defs.replace("   };\n   static final class Hud","   };\n   final Prefs prefs=new Prefs();\n   static final class Hud")
code=defs+"\n".join(const)+"\n".join(method(m,n) for n in
    ("private int[] rootList()", "private boolean isRootList()", "private void activate(int[] owner,int i)"))
code+="""
 private static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  L26MenuHost s=new L26MenuHost();
  s.list=s.rootList();
  check(s.list.length==6&&s.isRootList());
  int[] normal=s.list;
  s.m.offer=true;s.list=s.rootList();
  check(s.isRootList()&&s.list.length==7);
  check(Arrays.equals(normal,Arrays.copyOf(s.list,6)));
  s.activate(normal,0); // Stale owner must be inert.
  check(s.list==ROOT_PREVIEW&&s.m.previewRequests==0);
  s.activate(s.list,6);
  check(s.m.previewRequests==1&&s.m.ordinaryStarts==0&&s.m.ordinarySelects==0);
  s.list=START;s.activate(s.list,1);
  check(s.m.ordinarySelects==1&&s.m.previewRequests==1);
  System.out.println("PASS preview seventh row, six original labels, actual activate dispatch, unchanged practice menu dispatch");
 }
}
"""

run({'L26MenuHost':code},'L26MenuHost')
