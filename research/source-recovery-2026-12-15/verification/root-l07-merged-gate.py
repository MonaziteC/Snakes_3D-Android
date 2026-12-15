import os,re,subprocess,struct,base64,sys,difflib
from pathlib import Path
root=Path(sys.argv[1]).resolve()
def replace(s,old,new):
 assert s.count(old)==1,old[:140]
 return s.replace(old,new,1)
def l07_game(s):
 s=replace(s,"    void play(String id);","    void play(String id);\n    default void stop(String id) {}")
 s=replace(s,"  private L26HeldTrial l26HeldTrial;", """  private L26HeldTrial l26HeldTrial;
  private L07CompletionTrial l07CompletionTrial;
  void enableL07CompletionTrial() {
    if(nativeOpeningTrial!=null || !"level-07".equals(levelName) || n!=32 || rawMode!=2 || dirs!=6
        || doubleSided || bonus || training || ending || runtimeCamera!=null || ticks!=0
        || !wait || !ordinaryCompletionEnabled)
      throw new IllegalStateException("controlled L07 research only");
    l07CompletionTrial=new L07CompletionTrial();
    nativeOpeningTrial=new OriginalLiveOpeningBody(this);
    launching=false;
  }
  boolean nativeL07PreviewEnabled(){return l07CompletionTrial!=null;}
  void l07CaptureSpeed(TouchControls.Action speed) {
    if(l07CompletionTrial!=null&&!done)
      l07CompletionTrial.captureSpeed(speed==TouchControls.Action.BOOST?4:speed==TouchControls.Action.SLOW?32:0);
  }
  int[] l07HeldObservation() {
    return l07CompletionTrial==null?null:l07CompletionTrial.observe();
  }""")
 s=replace(s,"        previous.nativeOpeningTrial!=null && levelName.equals(previous.levelName);",
             "        previous.nativeOpeningTrial!=null && !previous.nativeL07PreviewEnabled()\n            && levelName.equals(previous.levelName);")
 s=replace(s,"    hit(hard ? 16 : 2);",
"""    if(l07CompletionTrial!=null && completionActive()) {
      // Original victory 26bf8 -> 46528 clears body+0x1520. State 6
      // still breaks a soft wall and caps speed; 42e90 skips length loss.
      currentQ=2048;
      flash=8;hitTint=8f/60;
    } else hit(hard ? 16 : 2);""")
 s=replace(s,"      if(l26HeldTrial==null) score+=timeBonus;", """      boolean deferred=l26HeldTrial!=null||l07CompletionTrial!=null;
      if(!deferred) score+=timeBonus;""")
 s=replace(s,"completionScene=new OrdinaryCompletionSequence(time,l26HeldTrial==null?score:score+timeBonus,\n            runtimeCamera.chain.camera.view.f1b4,limit,l26HeldTrial==null?0:completionCampaignEntryScore);","completionScene=new OrdinaryCompletionSequence(time,deferred?score+timeBonus:score,\n            runtimeCamera.chain.camera.view.f1b4,limit,deferred?completionCampaignEntryScore:0);")
 s=replace(s,"  void tick() {","  void tick() {tick(false);}\n\n  private void tick(boolean deferSpeedExpiry) {")
 s=replace(s,"    if (fuel == 0 && (boost || brake)) {","    if (!deferSpeedExpiry && fuel == 0 && (boost || brake)) {")
 s=replace(s,"    if(l26HeldTrial!=null)nativeOpeningTrial.advanceFuelCadence();","    if(l26HeldTrial!=null||l07CompletionTrial!=null)nativeOpeningTrial.advanceFuelCadence();")
 s=replace(s,"""      }
      completionScene.advance();
      if(l26HeldTrial!=null&&!completionScene.active())score=completionScene.totalScore;""","""      } else if(l07CompletionTrial!=null) {
        int phase=completionScene.phase;
        if(phase==2&&completionScene.phaseTicks==0)completionScene.l26RefreshEarned(score);
        if(phase==0)time=max(0,time-dt);
        int pulse=l07CompletionTrial.before(phase,nativeOpeningTrial.sourceFace());
        pickupWorldUpdates++;
        if(white!=null)white.beginWorld();
        boolean savedBoost=boost,savedBrake=brake;
        try {
          // The physical held bits can outlive the active speed latch.
          // When spent, a refill alone does not restart the boost.
          l07CompletionTrial.expireEmpty(fuel,sound);
          boost=l07CompletionTrial.boost();
          brake=l07CompletionTrial.brake();
          tick(true);
        } finally {
          boost=savedBoost;brake=savedBrake;
        }
        nativeOpeningTrial.l26Settlement(phase<2,pulse);
        wordHud.advance();
        if(white!=null)white.endWorld();
        l07CompletionTrial.audio(completionScene,sound);
      }
      completionScene.advance();
      if((l26HeldTrial!=null||l07CompletionTrial!=null)&&!completionScene.active())score=completionScene.totalScore;""")
 s=replace(s,"""        l26HeldTrial.active(l26LiveSpeed|(handed>0?1:handed<0?2:0));
      }
      nativeOpeningTrial.playWorld();""","""        l26HeldTrial.active(l26LiveSpeed|(handed>0?1:handed<0?2:0));
      }else if(l07CompletionTrial!=null) {
        l07CompletionTrial.record(playedPulse,nativeOpeningTrial.sourceFace());
      }
      nativeOpeningTrial.playWorld();""")
 return s
def l07_body(s):
 s=replace(s,"g.rawMode==2&&g.dirs==4","g.rawMode==2&&(g.dirs==4||g.nativeL07PreviewEnabled()&&g.dirs==6)")
 s=replace(s,"if(game.nativeL26PreviewEnabled())advanceFuelCadence();","if(game.nativeL26PreviewEnabled()||game.nativeL07PreviewEnabled())advanceFuelCadence();")
 return s

one=next(i for i in (root/'test.sh').read_text().splitlines() if 'com.sun.tools.javac.Main' in i)
names=re.findall(r'\bsrc/io/monazite/snakes/[A-Za-z0-9_]+\.java\b',one)
names+=['src/io/monazite/snakes/OriginalLiveOpeningBody.java','src/io/monazite/snakes/OriginalHardWallRetry.java','src/io/monazite/snakes/L26HeldTrial.java']
names=list(dict.fromkeys(names))
inputs={}
for n in names:
 v=(root/n).read_text()
 inputs[n[4:]]=v
inputs['io/monazite/snakes/L07CompletionTrial.java']="package io.monazite.snakes;\n\n/** Explicit L07-only research scope; never selected by Main. */\nfinal class L07CompletionTrial {\n  static final String COUNT_CUE=\"score1_2\";\n  private final L26HeldTrial tape = new L26HeldTrial(); // same 512-byte CBody input history\n  private int liveSpeed,armedSpeed;\n  private boolean settled;\n  private boolean counting;\n  void captureSpeed(int raw){liveSpeed=raw;}\n  void record(int consumedPulse,int sourceFace){\n    int raw=sourceFace==1?consumedPulse:-consumedPulse;\n    tape.active(liveSpeed|(raw>0?1:raw<0?2:0));\n  }\n  int before(int phase,int sourceFace) {\n    int flags=tape.before(phase);\n    if(!settled){armedSpeed=tape.held&36;settled=true;}\n    else armedSpeed=(armedSpeed&tape.held)|(flags&36);\n    int pulse=(flags&2)!=0?-1:(flags&1)!=0?1:0;\n    return sourceFace==1?pulse:-pulse;\n  }\n  void expireEmpty(float fuel,Game.Audio audio) {\n    if(fuel<=0 && armedSpeed!=0){\n      audio.play(\"boost_expired2_2\");\n      armedSpeed=0;\n    }\n  }\n  boolean boost(){return (armedSpeed&4)!=0;}\n  boolean brake(){return (armedSpeed&32)!=0;}\n  int[] observe(){return new int[]{tape.held,tape.writer,tape.reader};}\n  void audio(OrdinaryCompletionSequence s,Game.Audio audio) {\n    int phase=s.phase,counter=s.transferQ();\n    if((phase==4||phase==5)&&counter==16&&!counting){\n      audio.play(COUNT_CUE);\n      counting=true;\n    }else if(counting&&((phase==4&&counter>=48)||(phase==5&&counter>=32))){\n      audio.stop(COUNT_CUE);\n      counting=false;\n    }\n  }\n}\n"
assert inputs['io/monazite/snakes/L07CompletionTrial.java'].strip() == (root/'src/io/monazite/snakes/L07CompletionTrial.java').read_text().strip()
inputs['io/monazite/snakes/RecoveredPreviewHostGate.java']="package io.monazite.snakes;\nimport java.io.*;import java.nio.file.*;import java.util.*;\npublic final class RecoveredPreviewHostGate {\n  static final String[] vectors=__VECTORS__;\n  static final float DT=1f/Game.HZ;\n  static final ArrayList<String> sounds=new ArrayList<>();\n  static int step;\n  static class Flow extends Random { @Override public int nextInt(int n){return 0;} }\n  static final Game.Audio audio=new Game.Audio() {\n    public void play(String id){sounds.add(step+\":\"+id+\":start\");}\n    public void stop(String id){sounds.add(step+\":\"+id+\":stop\");}\n  };\n  static Game load(String name,Random rng)throws IOException {\n    try(InputStream m=Files.newInputStream(Paths.get(\"assets/maps/\"+name));\n        InputStream s=Files.newInputStream(Paths.get(\"assets/original/\"+name+\".lsc\"))) {\n      Game g=new Game(m,s,name,audio,rng);\n      g.enableOriginalWhitePreview(name);\n      g.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(Paths.get(\"assets/original/\"+name+\".dat\")));\n      return g;\n    }\n  }\n  static int[] a(String s){return Arrays.stream(s.split(\",\")).mapToInt(Integer::parseInt).toArray();}\n  static void check(boolean truth,String s){if(!truth)throw new AssertionError(s);}\n  static int[] snapshot(Game g,OriginalLiveOpeningBody body) {\n    return new int[]{step,body.committedCell(),body.reservedCell(),body.headingRaw(),body.pendingRaw(),g.currentQ,\n        body.progressQ14(),body.ringCursor(),g.progress,g.score,\n        g.completionScene!=null?g.completionScene.state:2};\n  }\n  static final class NativeCampaign {\n    static final int PLAY=1,INTRO=2;\n    final String[] order=Files.readAllLines(Paths.get(\"assets/order\")).toArray(new String[0]);\n    Game game;\n    int screen=PLAY,index,stageScore,stageLives,stageLetters,stageNokia,stageNokiaMask,selection,loads;\n    boolean running=true,practice,renderProbe;\n    NativeCampaign(Game g)throws IOException {game=g;index=Arrays.asList(order).indexOf(\"level-07\");}\n    void choose(int s){throw new AssertionError(\"practice path in natural campaign\");}\n    void open(int idx){\n      try{game=load(order[idx],new Flow());}catch(IOException e){throw new UncheckedIOException(e);}\n      loads++;\n      index=idx;\n      screen=game.training?INTRO:PLAY;\n      game.score=game.completionCampaignEntryScore=stageScore;\n      game.lives=stageLives;\n      game.letters=stageLetters;\n      game.nokia=stageNokia;\n      game.wordHud.nokia.collected=stageNokiaMask;\n    }\n    __MAIN_ADVANCE__\n    __MAIN_NEXT__\n  }\n  public static void main(String[] args)throws Exception {\n    Game g=load(\"level-07\",new Flow());\n    g.ordinaryCompletionEnabled=true;\n    g.enableL07CompletionTrial();\n    OriginalLiveOpeningBody body=g.nativeOpeningBody();\n    g.runtimeCamera=new RuntimeCamera(g,g.levelCamera,0);\n    int[][] active=Arrays.stream(vectors[0].split(\"/\")).map(RecoveredPreviewHostGate::a).toArray(int[][]::new);\n    Map<Integer,List<int[]>> tape=new TreeMap<>();\n    if(!vectors[1].isEmpty())for(String s:vectors[1].split(\"/\")){\n      int[] item=a(s);tape.computeIfAbsent(item[0],ignored->new ArrayList<>()).add(item);\n    }\n    int[][] settle=Arrays.stream(vectors[2].split(\"/\")).map(RecoveredPreviewHostGate::a).toArray(int[][]::new);\n    int[][] radix=Arrays.stream(vectors[3].split(\"/\")).map(RecoveredPreviewHostGate::a).toArray(int[][]::new);\n    int[][] postExtras=Arrays.stream(vectors[4].split(\"/\")).map(RecoveredPreviewHostGate::a).toArray(int[][]::new);\n    int[][] activeExtras=Arrays.stream(vectors[5].split(\"/\")).map(RecoveredPreviewHostGate::a).toArray(int[][]::new);\n    int firstDiff=-1,activeEq=0,stateEq=0,heldEq=0,checks=0,extraEq=0,extraActive=0,exFuel=0,exTarget=0,exWrite=0,exRead=0,exTail=0,exTime=0;\n    int last=active[active.length-1][0], aix=0;\n    for(step=1;step<=last;step++){\n      for(int[] k:tape.getOrDefault(step,Collections.emptyList())){\n        if(k[1]<=1&&k[2]!=0)g.turn(k[1]==0?1:-1);\n        else if(k[1]==2){g.boost=k[2]!=0;g.l07CaptureSpeed(g.boost?TouchControls.Action.BOOST:null);}\n      }\n      g.stepRound(DT,0,true);\n      if(step!=active[aix][0]) continue;\n      int[] ex=activeExtras[aix], exp=active[aix++],seen=snapshot(g,body);\n      // P0 does not run an active-world input capture. All earlier fields are observable.\n      int[] liveHeld=g.l07HeldObservation();\n      int elapsed=Math.round((g.limit-g.time)*64);\n      if((int)g.fuel==ex[1]&&g.targetQ==ex[2]&&liveHeld[1]==ex[3]&&liveHeld[2]==ex[4]\n          &&body.retained()==ex[5]&&elapsed==ex[6])extraActive++;\n      else if(aix==1||aix==active.length)System.out.println(\"ACTIVE_META_DIFF \"+step+\" expected=\"+Arrays.toString(ex)+\" actual=\"+g.fuel+\",\"+g.targetQ+\",\"+Arrays.toString(liveHeld)+\",\"+body.retained()+\",\"+elapsed);\n      if(Arrays.equals(exp,seen))activeEq++;\n      else if(firstDiff<0){firstDiff=step;System.out.println(\"ACTIVE_DIFF \"+step+\" expected=\"+Arrays.toString(exp)+\" actual=\"+Arrays.toString(seen));}\n      if(g.done&&step!=last)break;\n    }\n    check(g.done&&g.completionScene!=null,\"victory absent before cutoff\");\n    // Main clears external controls at done; the private native held ring must survive.\n    g.boost=false;g.brake=false;g.clearTurns();g.l07CaptureSpeed(null);\n    step=last;\n    int entered=g.score;\n    NativeCampaign campaign=new NativeCampaign(g);\n    int firstC=-1,firstHeld=-1,firstQ=-1,firstBounds=-1;\n    for(int i=0;i<settle.length;i++){\n      ++step;\n      int[] exp=settle[i];\n      int[] meta=radix[i],ex=postExtras[i];\n      final int c=i+1;\n      int phase=g.completionScene.phase;\n\n      g.stepRound(DT,0,true);\n      check(g.nativeOpeningBody()==body,\"movement owner replaced \"+c);\n      int[] seen=snapshot(g,body); \n      if(c==249)exp[9]=775; // actor ledger325 is native field; Game.score is campaign total at terminal edge.\n      if(Arrays.equals(exp,seen))stateEq++;\n      else if(firstC<0){\n        firstC=c;\n        System.out.println(\"STATE6_FIRST_DIFF \"+c+\" expected=\"+Arrays.toString(exp)+\" actual=\"+Arrays.toString(seen)+\" held=\"+Arrays.toString(g.l07HeldObservation())+\" fuel=\"+g.fuel);\n      }\n      if(firstQ<0&&seen[5]!=exp[5]){firstQ=c;System.out.println(\"STATE6_FIRST_Q \"+c+\" \"+exp[5]+\"/\"+seen[5]+\" fuel \"+g.fuel+\" held=\"+Arrays.toString(g.l07HeldObservation()));}\n      if(firstBounds<0&&!Arrays.equals(Arrays.copyOfRange(exp,1,5),Arrays.copyOfRange(seen,1,5))){\n        firstBounds=c;System.out.println(\"STATE6_FIRST_RESERVE \"+c+\" \"+Arrays.toString(exp)+\" \"+Arrays.toString(seen));}\n      int[] after=g.l07HeldObservation();\n      if(after[0]==meta[1])heldEq++;\n      else if(firstHeld<0){firstHeld=c;System.out.println(\"STATE6_FIRST_HELD \"+c+\" expected=\"+meta[1]+\" actual=\"+Arrays.toString(after));}\n      int elapsed=Math.round((g.limit-g.time)*64);\n      boolean fuelEqual=(int)g.fuel==ex[1], targetEqual=g.targetQ==ex[2], writeEqual=after[1]==ex[3],\n          readEqual=after[2]==ex[4], tailEqual=body.retained()==ex[5], timeEqual=elapsed==ex[6];\n      if(fuelEqual)exFuel++;if(targetEqual)exTarget++;if(writeEqual)exWrite++;\n      if(readEqual)exRead++;if(tailEqual)exTail++;if(timeEqual)exTime++;\n      if(fuelEqual&&targetEqual&&writeEqual&&readEqual&&tailEqual&&timeEqual)extraEq++;\n      else if(c<=61||c==249)\n        System.out.println(\"STATE6_META_DIFF \"+c+\" expected=\"+Arrays.toString(ex)\n          +\" actual=\"+g.fuel+\",\"+g.targetQ+\",\"+Arrays.toString(after)+\",\"+body.retained()+\",\"+elapsed);\n      if(c<249)check(!campaign.advanceOrdinaryCampaign(),\"early campaign load \"+c);\n      if(g.score==(c==249?775:325)&&phase==meta[0]&&g.completionScene.timeBonus==450)checks++;\n      if(c==249||c==1||c==65)System.out.println(\"STATE6_CHECK \"+c+\" phase=\"+phase+\" speed=\"+g.currentQ+\" fuel=\"+g.fuel+\" ledger=\"+g.score+\" ring=\"+body.ringCursor()+\" held=\"+Arrays.toString(after));\n    }\n    final int sealed=g.score;\n    g.stepRound(DT,0,true);check(g.score==sealed,\"duplicate terminal score\");\n    System.out.println(\"PORT_RESULT active=\"+activeEq+\"/\"+aix+\" activeDiff=\"+firstDiff+\" settlement=\"+stateEq+\"/\"+settle.length+\" firstC=\"+firstC+\" firstQ=\"+firstQ+\" firstReserve=\"+firstBounds+\" held=\"+heldEq+\" firstHeld=\"+firstHeld+\" ledgerChecks=\"+checks+\" entry=\"+entered+\" final=\"+g.score+\" sounds=\"+sounds);\n    check(activeEq==550&&stateEq==249&&heldEq==249&&checks==249,\"first original diff\");\n    System.out.println(\"PORT_TYPED_RESULT fuel=\"+exFuel+\" target=\"+exTarget+\" writer=\"+exWrite+\" reader=\"+exRead+\" retained=\"+exTail+\" elapsed=\"+exTime);\n    check(extraActive==550&&extraEq==249,\"timer/fuel/retained/cursor first diff \"+extraActive+\"/\"+extraEq);\n    String[] cueExpected={\"811:score1_2:start\",\"843:score1_2:stop\",\"852:score1_2:start\",\"868:score1_2:stop\"};\n    String[] expiryExpected={\"851:boost_expired2_2:start\",\"903:boost_expired2_2:start\"};\n    check(Arrays.equals(cueExpected,sounds.stream().filter(x->x.contains(\":score1_2:\")).toArray(String[]::new)),\"ID15 cue boundaries\");\n    check(Arrays.equals(expiryExpected,sounds.stream().filter(x->x.contains(\":boost_expired2_2:\")).toArray(String[]::new)),\"ID7 expiry boundaries\");\n    check(campaign.advanceOrdinaryCampaign()&&campaign.loads==1&&campaign.game.training\n        &&campaign.game.levelName.equals(\"intro18\")&&campaign.game.score==775\n        &&campaign.game.completionCampaignEntryScore==775&&!campaign.advanceOrdinaryCampaign(),\n        \"one actual loader into intro18\");\n    String[] order=Files.readAllLines(Paths.get(\"assets/order\")).toArray(new String[0]);\n    int level=Arrays.asList(order).indexOf(\"level-07\");\n    check(level>=0&&order[level+1].equals(\"intro18\")&&order[level+2].equals(\"level-08\"),\"authored transition order\");\n    check(load(order[level+1],new Flow()).training,\"real intro18 map\");\n    Game def=load(\"level-07\",new Flow());\n    check(def.nativeOpeningBody()==null&&!def.nativeL07PreviewEnabled(),\"ordinary default off\");\n    Game l26=load(\"level-26\",new Flow());l26.ordinaryCompletionEnabled=true;\n    boolean refused=false;try{l26.enableL07CompletionTrial();}catch(IllegalStateException e){refused=true;}\n    check(refused&&l26.nativeOpeningBody()==null&&!l26.nativeL07PreviewEnabled(),\"L07 path misadmitted L26\");\n    l26.enableL26HeldTrial();\n    check(!l26.nativeL07PreviewEnabled()&&l26.nativeL26PreviewEnabled(),\"existing L26 path displaced\");\n    System.out.println(\"PORT_EXTRA_PASS native state, writer/read cursors, fuel, timer and retained \"\n        +extraActive+\"+\"+extraEq+\"; Main one load \"+campaign.game.levelName+\"; controls default off and L26 separate\");\n    System.out.println(\"PORT_COMPARISON_DONE\");\n  }\n}\n"
if '--patch' in sys.argv[2:]:
 for path in ('src/io/monazite/snakes/Game.java','src/io/monazite/snakes/OriginalLiveOpeningBody.java',
              'src/io/monazite/snakes/L07CompletionTrial.java','test.sh'):
  old=(root/path).read_text() if (root/path).exists() else ''
  new=old.replace('src/io/monazite/snakes/L26HeldTrial.java','src/io/monazite/snakes/L26HeldTrial.java src/io/monazite/snakes/L07CompletionTrial.java',1) if path=='test.sh' else inputs[path[4:]]
  sys.stdout.writelines(difflib.unified_diff(old.splitlines(keepends=True),new.splitlines(keepends=True),fromfile=('a/'+path if old else '/dev/null'),tofile='b/'+path))
 sys.exit(0)
compiler="class InMemoryCompile {\n static final java.util.Map<String,byte[]> generated=new java.util.HashMap<>();\n static class Input extends javax.tools.SimpleJavaFileObject {\n  final String data;\n  Input(String path,String data){super(java.net.URI.create(\"string:///\"+path),javax.tools.JavaFileObject.Kind.SOURCE);this.data=data;}\n  @Override public CharSequence getCharContent(boolean errors){return data;}\n }\n static class Output extends javax.tools.SimpleJavaFileObject {\n  final java.io.ByteArrayOutputStream stream=new java.io.ByteArrayOutputStream();\n  final String className;\n  Output(String n,Kind k){super(java.net.URI.create(\"mem:///\"+n.replace('.','/')+k.extension),k);className=n;}\n  @Override public java.io.OutputStream openOutputStream(){return new java.io.FilterOutputStream(stream){\n   @Override public void close()throws java.io.IOException {super.close();generated.put(className,stream.toByteArray());}\n  };}\n }\n public static void test(String input)throws Exception{\n  java.util.List<javax.tools.JavaFileObject> sources=new java.util.ArrayList<>();\n  byte[] b=java.util.Base64.getDecoder().decode(input);\n  java.io.DataInputStream d=new java.io.DataInputStream(new java.io.ByteArrayInputStream(b));\n  while(d.available()>0){\n   String n=new String(d.readNBytes(d.readInt()),java.nio.charset.StandardCharsets.UTF_8);\n   String v=new String(d.readNBytes(d.readInt()),java.nio.charset.StandardCharsets.UTF_8);\n   sources.add(new Input(n,v));\n  }\n  javax.tools.JavaCompiler compiler=javax.tools.ToolProvider.getSystemJavaCompiler();\n  try(javax.tools.JavaFileManager manager=new javax.tools.ForwardingJavaFileManager<javax.tools.JavaFileManager>(compiler.getStandardFileManager(null,null,null)){\n    @Override public javax.tools.JavaFileObject getJavaFileForOutput(Location p,String n,javax.tools.JavaFileObject.Kind k,javax.tools.FileObject sib){return new Output(n,k);}\n  }){\n   var pass=compiler.getTask(null,manager,null,java.util.List.of(\"-source\",\"8\",\"-target\",\"8\",\"-proc:none\",\"-Xlint:-options\"),null,sources).call();\n   if(!pass)throw new AssertionError(\"host javac failed\");\n  }\n  var loader=new ClassLoader(InMemoryCompile.class.getClassLoader()){\n    @Override protected Class<?> findClass(String n)throws ClassNotFoundException{\n      byte[] data=generated.get(n);if(data==null)throw new ClassNotFoundException(n);return defineClass(n,data,0,data.length);\n    }\n  };\n  loader.loadClass(\"io.monazite.snakes.RecoveredPreviewHostGate\").getMethod(\"main\",String[].class).invoke(null,(Object)new String[0]);\n }\n}\n"
import json
active=json.loads(Path(sys.argv[2]).read_text())
native=json.loads(Path(sys.argv[3]).read_text())+json.loads(Path(sys.argv[4]).read_text())
ext=json.loads(Path(sys.argv[5]).read_text())
assert len(active['active'])==550 and len(native)==249 and len(ext['completion_extra'])==249
def grab(s,needle):
 start=s.index(needle);d=0
 for i in range(s.index('{',start),len(s)):
  d+=(s[i]=='{')-(s[i]=='}')
  if d==0:return s[start:i+1]
 raise ValueError(needle)
main=(root/'src/io/monazite/snakes/Main.java').read_text()
tag='io/monazite/snakes/RecoveredPreviewHostGate.java'
inputs[tag]=inputs[tag].replace('__MAIN_ADVANCE__',grab(main,'private boolean advanceOrdinaryCampaign()')).replace('__MAIN_NEXT__',grab(main,'void next()')) 
enc=lambda a:'/'.join(','.join(map(str,row)) for row in a)
def held(s):return sum((1<<i) for i,x in enumerate(bytes.fromhex(s)) if x) & 39
vals=[enc(active['active']),enc(active['tape']),enc([r[4] for r in native]),enc([(r[1],held(r[6])) for r in native]),enc(ext['completion_extra']),enc(ext['active_extra'])]
inputs['io/monazite/snakes/RecoveredPreviewHostGate.java']=inputs['io/monazite/snakes/RecoveredPreviewHostGate.java'].replace('__VECTORS__','{'+','.join(json.dumps(s) for s in vals)+'}')
parts=[]
for k,v in inputs.items():
 for z in (k,v):
  b=z.encode();parts.extend([struct.pack('>I',len(b)),b])
B=base64.b64encode(b''.join(parts)).decode()
# A literal in Java classfiles has a 65KiB cap. Build the payload from separately parsed chunks.
q='/set feedback silent\n'+compiler+'\nStringBuilder srcs=new StringBuilder();\n'
for i in range(0,len(B),20000): q+='srcs.append("'+B[i:i+20000]+'");\n'
q+='try { InMemoryCompile.test(srcs.toString()); } catch(Throwable ex){ex.printStackTrace(); System.exit(2);} System.exit(0);\n'
r=subprocess.run(['java','-m','jdk.jshell/jdk.internal.jshell.tool.JShellToolProvider','--execution','local','--no-startup'], input=q,text=True,cwd=root, stdout=subprocess.PIPE,stderr=subprocess.STDOUT,timeout=45)
print(r.stdout)
assert "PORT_COMPARISON_DONE" in r.stdout, r.returncode
