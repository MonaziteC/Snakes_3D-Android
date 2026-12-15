
import difflib,hashlib,json,os,pathlib,re,subprocess,sys
from pathlib import Path
B=Path('snakes-research-1215')
S=B/'accepted-13c-combined/sources/io/monazite/snakes'
EX=B/'exact-c242f29-source'

def sub(s,a,b):
    assert s.count(a)==1,(s.count(a),a)
    return s.replace(a,b,1)

def method(s,signature):
    a=s.index(signature); p0=s.index('{',a); depth=1
    for k in range(p0+1,len(s)):
        if s[k]=='{':depth+=1
        elif s[k]=='}':depth-=1
        if not depth:return s[a:k+1]
    raise AssertionError(signature)

ROUTE="""package io.monazite.snakes;

/** Internal routes for the separately installed cutscene preview. No generic level extras. */
final class ScenePreviewRoute {
    static final String PACKAGE = "io.monazite.snakes.scenepreview";
    static final String ACTION = PACKAGE + ".action.OPEN_PREVIEW";
    static final String EXTRA = PACKAGE + ".extra.PREVIEW";
    enum Entry {
        OPEN_01("opening-01", "level-01", "第 1 关 · 原版开场", 0x00a22601),
        OPEN_03("opening-03", "level-03", "第 3 关 · 原版开场", 0x00a22603),
        OPEN_20("opening-20", "level-20", "第 20 关 · 原版开场", 0x00a22620),
        CAMPAIGN_26("campaign-26", "level-26", "第 26 关 · 通关后进入第 27 关", 0x00a22626);

        final String token, level, title;
        final int buttonId;
        Entry(String token, String level, String title, int buttonId) {
            this.token = token;
            this.level = level;
            this.title = title;
            this.buttonId = buttonId;
        }
        boolean campaign() { return this == CAMPAIGN_26; }
        String prefsName() {
            return campaign() ? "scene-preview-l26-campaign-v1" : "scene-preview-opening-v1";
        }
        int findStart(String[] order) {
            if (order == null) return -1;
            int stage = findUnique(order, level);
            if (!campaign() || stage < 0) return stage;
            int next = findUnique(order, "level-27");
            return next == stage + 1 ? stage : -1;
        }
    }
    static Entry request(String appId, String action, String token) {
        if (!PACKAGE.equals(appId) || !ACTION.equals(action) || token == null) return null;
        for (Entry entry : Entry.values()) if (entry.token.equals(token)) return entry;
        return null;
    }
    private static int findUnique(String[] order, String level) {
        int stage = -1;
        for (int i = 0; i < order.length; i++) {
            if (level.equals(order[i])) {
                if (stage >= 0) return -1;
                stage = i;
            }
        }
        return stage;
    }
    private ScenePreviewRoute() {}
}
"""
ACTIVITY="""package io.monazite.snakes;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Launcher in the standalone preview manifest only. No engine, GL view or custom hit testing here. */
public final class ScenePreviewChooser extends Activity {
    private ScrollView scroll;
    private boolean launching;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (!ScenePreviewRoute.PACKAGE.equals(getPackageName())) {
            finish();
            return;
        }

        if (Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        float density = getResources().getDisplayMetrics().density;
        int pad = Math.round(20 * density);
        final LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(pad, pad, pad, pad);
        scroll.addView(list, new ScrollView.LayoutParams(-1, -2));
        if (Build.VERSION.SDK_INT >= 30) {
            scroll.setOnApplyWindowInsetsListener((view, insets) -> {
                Insets safe = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                list.setPadding(pad + safe.left, pad + safe.top, pad + safe.right, pad + safe.bottom);
                return insets;
            });
        }

        TextView title = new TextView(this);
        title.setText("Snakes 3D 预览");
        title.setTextSize(28f);
        if (Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
        list.addView(title, new LinearLayout.LayoutParams(-1, -2));
        TextView note = new TextView(this);
        note.setText("直接开始，不用等待游戏主菜单。预览存档与正式版分开。");
        note.setTextSize(16f);
        list.addView(note, new LinearLayout.LayoutParams(-1, -2));

        for (ScenePreviewRoute.Entry entry : ScenePreviewRoute.Entry.values()) {
            Button button = new Button(this);
            button.setId(entry.buttonId);
            button.setText(entry.title);
            button.setAllCaps(false);
            button.setTextSize(17f);
            button.setMinimumHeight(Math.round(52 * density));
            LinearLayout.LayoutParams row = new LinearLayout.LayoutParams(-1, -2);
            row.topMargin = Math.round(10 * density);
            list.addView(button, row);
            button.setOnClickListener(view -> launch(entry));
        }
        setContentView(scroll);
        scroll.requestApplyInsets();
    }

    private void launch(ScenePreviewRoute.Entry entry) {
        if (launching) return;
        launching = true;
        Intent intent = new Intent(this, Main.class);
        intent.setAction(ScenePreviewRoute.ACTION);
        intent.putExtra(ScenePreviewRoute.EXTRA, entry.token);
        startActivity(intent);
    }

    @Override protected void onResume() {
        super.onResume();
        launching = false;
    }
}
"""
HELD=(B/'root-host-candidate/src/io/monazite/snakes/L26HeldTrial.java').read_text()
assert len(HELD)<1300
MANIFEST="""<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="io.monazite.snakes.scenepreview">
    <uses-sdk android:minSdkVersion="26" android:targetSdkVersion="35"/>
    <uses-feature android:glEsVersion="0x00020000" android:required="true"/>
    <application android:label="Snakes 3D 预览" android:icon="@mipmap/launcher_icon" android:roundIcon="@mipmap/launcher_icon" android:theme="@android:style/Theme.Material.NoActionBar.Fullscreen" android:allowBackup="false" android:enableOnBackInvokedCallback="false">
        <activity android:name="io.monazite.snakes.ScenePreviewChooser" android:exported="true" android:screenOrientation="portrait" android:theme="@android:style/Theme.Material.NoActionBar">
            <intent-filter>
                <action android:name="android.intent.action.MAIN"/>
                <category android:name="android.intent.category.LAUNCHER"/>
            </intent-filter>
        </activity>
        <activity android:name="io.monazite.snakes.Main" android:exported="false" android:screenOrientation="portrait" android:configChanges="screenSize|orientation|keyboardHidden|smallestScreenSize"/>
    </application>
</manifest>
"""
def patch(files):
    a=files.copy()
    a["ScenePreviewRoute"]=ROUTE
    a["ScenePreviewChooser"]=ACTIVITY
    a["L26HeldTrial"]=HELD
    s=a["Main"]
    s=sub(s,'    private boolean explicitNativeOpeningPreview;',
      '''    private boolean explicitNativeOpeningPreview;
    private ScenePreviewRoute.Entry previewEntry;
    private boolean launchingPreviewEntry;''')
    s=sub(s,'        this.prefs = getSharedPreferences("snakes", MENU);','''        if (ScenePreviewRoute.PACKAGE.equals(getPackageName())) {
            this.previewEntry = ScenePreviewRoute.request(getPackageName(), getIntent().getAction(),
                    getIntent().getStringExtra(ScenePreviewRoute.EXTRA));
        }
        this.prefs = getSharedPreferences(this.previewEntry == null ? "snakes" : this.previewEntry.prefsName(), MENU);''')
    s=sub(s,'            frameLayout.requestApplyInsets();\\n'.replace('\\n','\n'),'''            frameLayout.requestApplyInsets();
            if (this.previewEntry != null) {
                if (!startScenePreview()) {
                    android.widget.Toast.makeText(this, "此预览的关卡数据不完整", android.widget.Toast.LENGTH_LONG).show();
                    finish();
                }
                return;
            }
''')
    s=sub(s,'    void open(int i) {','''    private boolean startScenePreview() {
        if (this.previewEntry == null) return false;
        int start = this.previewEntry.findStart(this.order);
        if (start < 0) return false;
        this.launchingPreviewEntry = true;
        try {
            begin(start, false, !this.previewEntry.campaign());
        } finally {
            this.launchingPreviewEntry = false;
        }
        return true;
    }

    private void configureStandalonePreview(Game attempt, String level, boolean legacyDebuggable) {
        if (attempt.bonus || attempt.training || attempt.ending) return;
        boolean explicit = this.launchingPreviewEntry && this.previewEntry != null
                && this.previewEntry.level.equals(level);
        if (explicit && this.previewEntry.campaign() && !this.practice && attempt.ordinaryCompletionEnabled) {
            attempt.enableL26HeldTrial();
        } else if ((legacyDebuggable || explicit) && nativeOpeningPreviewLevel(level)) {
            attempt.enableNativeOpeningBodyTrial();
            attempt.ordinaryCompletionEnabled = false;
        }
    }

    void open(int i) {''')
    s=sub(s,'''        if (nativeOpeningPreviewLevel(str2) && !this.game.bonus && !this.game.training && !this.game.ending && (getApplicationInfo().flags & INTRO) != 0) {
            this.game.enableNativeOpeningBodyTrial();
            this.game.ordinaryCompletionEnabled = false;
        }''','''        configureStandalonePreview(this.game, str2, (getApplicationInfo().flags & INTRO) != 0);''')
    s=sub(s,'        game.stepRound(f, i, z2);',
      '''        if (!z && game.nativeL26PreviewEnabled()) game.l26CaptureSpeed(this.controls.speed());
        game.stepRound(f, i, z2);''')
    a["Main"]=s
    s=a["Game"]
    s=sub(s,'    private OriginalLiveOpeningBody nativeOpeningTrial;',
      '''    private OriginalLiveOpeningBody nativeOpeningTrial;
    private L26HeldTrial l26HeldTrial;
    private int l26LiveSpeed;
    void enableL26HeldTrial() {
        if (!"level-26".equals(this.levelName) || this.rawMode != 7 || this.dirs != 4
                || this.n != 64 || !this.doubleSided || !this.ordinaryCompletionEnabled) {
            throw new IllegalStateException("authored L26 campaign only");
        }
        enableNativeOpeningBodyTrial();
        this.l26HeldTrial = new L26HeldTrial();
    }
    boolean nativeL26PreviewEnabled() { return this.l26HeldTrial != null; }
    void l26CaptureSpeed(TouchControls.Action speed) {
        if (this.l26HeldTrial != null && !this.done) {
            this.l26LiveSpeed = speed == TouchControls.Action.BOOST ? 4 : speed == TouchControls.Action.SLOW ? 32 : 0;
        }
    }''')
    # Keep true 13c active-frame semantics outside the explicitly admitted L26.
    s=sub(s,'        visitReservedCell();\\n    }\\n\\n    void nativeOpeningTrialCells'.replace('\\n','\n'),
      '''        visitReservedCell(this.l26HeldTrial == null);
    }

    void nativeOpeningTrialCells''')
    s=sub(s,'    private void visitReservedCell() throws NumberFormatException {','''    private void visitReservedCell() { visitReservedCell(true); }

    private void visitReservedCell(boolean allowCompletion) throws NumberFormatException {''')
    r=method(s,'private void visitReservedCell(boolean allowCompletion)')
    s=sub(s,r,sub(r,'        visitReservedAfterWhite();','        visitReservedAfterWhite(allowCompletion);'))
    s=sub(s,'    private void visitReservedAfterWhite() {','    private void visitReservedAfterWhite() { visitReservedAfterWhite(true); }\n\n    private void visitReservedAfterWhite(boolean allowCompletion) {')
    m=method(s,'private void visitReservedAfterWhite(boolean allowCompletion)')
    assert m.endswith('        checkCompletion();\n    }')
    s=sub(s,m,sub(m,'        checkCompletion();','        if (allowCompletion) checkCompletion();'))
    s=sub(s,'        this.respawn = originalRespawnTimeline;','''        if (this.nativeOpeningRespawnPending && game.l26HeldTrial != null)
            this.l26HeldTrial = new L26HeldTrial();
        this.respawn = originalRespawnTimeline;''')
    s=sub(s,'''        if ((i2 & 7) == 0) {
            this.fuel = Math.min(100.0f, this.fuel + 1.0f);
        }''','''        if (this.l26HeldTrial != null) this.nativeOpeningTrial.advanceFuelCadence();
        else if ((i2 & 7) == 0) this.fuel = Math.min(100.0f, this.fuel + 1.0f);''')
    s=sub(s,'            this.completionScene.advance(this.sound);',
      '''            if (this.l26HeldTrial != null) stepL26Settlement(delta);
            this.completionScene.advance(this.sound);''')
    s=sub(s,'    private void advanceOpeningCamera(RuntimeCamera runtimeCamera, int i) {','''    private void stepL26Settlement(float delta) {
        int phase = this.completionScene.phase;
        if (phase == 2 && this.completionScene.phaseTicks == 0) this.completionScene.l26RefreshEarned(this.score);
        if (phase == 0) this.time = Math.max(0.0f, this.time - delta);
        int newly = this.l26HeldTrial.before(phase);
        int pulse = (newly & 2) != 0 ? -1 : (newly & 1) != 0 ? 1 : 0;
        if (this.nativeOpeningTrial.sourceFace() == 0) pulse = -pulse;
        this.pickupWorldUpdates++;
        if (this.white != null) this.white.beginWorld();
        boolean controlBoost = this.boost, controlBrake = this.brake;
        try {
            this.boost = (this.l26HeldTrial.held & 4) != 0;
            this.brake = (this.l26HeldTrial.held & 32) != 0;
            tick();
        } finally {
            this.boost = controlBoost;
            this.brake = controlBrake;
        }
        this.nativeOpeningTrial.l26Settlement(phase < 2, pulse);
        this.wordHud.advance();
        if (this.white != null) this.white.endWorld();
    }

    private void advanceOpeningCamera(RuntimeCamera runtimeCamera, int i) {''')
    s=sub(s,'''            if (this.queue != 0 && !this.nativeOpeningTrial.inputPending()) {
                this.nativeOpeningTrial.latch(this.queue);
                shiftTurns();
            }
            this.nativeOpeningTrial.playWorld();''',
      '''            int playedPulse = 0;
            if (this.queue != 0 && !this.nativeOpeningTrial.inputPending()) {
                playedPulse = this.queue;
                this.nativeOpeningTrial.latch(playedPulse);
                shiftTurns();
            }
            if (this.l26HeldTrial != null) {
                int handed = this.nativeOpeningTrial.sourceFace() == 1 ? playedPulse : -playedPulse;
                this.l26HeldTrial.active(this.l26LiveSpeed | (handed > 0 ? 1 : handed < 0 ? 2 : 0));
            }
            this.nativeOpeningTrial.playWorld();''')
    a["Game"]=s
    s=a["OriginalLiveOpeningBody"]
    s=sub(s,'(game.rawMode == 7 && game.dirs == 6 && game.doubleSided)',
      '(game.rawMode == 7 && game.doubleSided && (game.dirs == 6 || (game.dirs == 4 && game.n == 64 && "level-26".equals(game.levelName))))')
    s=sub(s,'    void openingWorld() {','''    private int fuelCadence;
    void advanceFuelCadence() {
        this.fuelCadence = (this.fuelCadence + 1) & 7;
        if (this.fuelCadence == 0 && this.game.fuel < 100.0f) this.game.fuel++;
    }

    void openingWorld() {''')
    s=sub(s,'        advance(false);','        if (this.game.nativeL26PreviewEnabled()) advanceFuelCadence();\n        advance(false);')
    s=sub(s,'''    private void advance(boolean z) throws NumberFormatException {
        for (int i = 0; i < 4 && motionAllowed(z) && !this.game.done && !this.game.over; i++) {''',
      '''    void l26Settlement(boolean collect, int pulse) {
        if (pulse != 0) {
            this.input = pulse;
            this.targetRaw = rotated(this.raw, pulse);
        }
        advance(collect, true);
    }

    private void advance(boolean z) { advance(z, false); }

    private void advance(boolean z, boolean settlement) throws NumberFormatException {
        for (int i = 0; i < 4 && motionAllowed(z) && (!this.game.done || settlement) && !this.game.over; i++) {''')
    a["OriginalLiveOpeningBody"]=s
    s=a["OrdinaryCompletionSequence"]
    for f in ('scoreBeforeTimeBonus','stageTotal','totalScore'):
        s=sub(s,'    final int '+f+';','    int '+f+';')
    s=sub(s,'    private static int seconds(float f) {','''    void l26RefreshEarned(int cumulativeScore) {
        this.scoreBeforeTimeBonus = cumulativeScore - this.priorCampaignScore;
        this.stageTotal = this.scoreBeforeTimeBonus + this.timeBonus;
        this.totalScore = this.priorCampaignScore + this.stageTotal;
    }

    private static int seconds(float f) {''')
    a["OrdinaryCompletionSequence"]=s
    return a

def diff(before,after):
    result=""
    for n in sorted(after):
        if before.get(n)==after[n]:continue
        p="sources/io/monazite/snakes/"+n+".java"
        result+=''.join(difflib.unified_diff(before.get(n,"").splitlines(True),after[n].splitlines(True),("a/"+p if n in before else "/dev/null"),"b/"+p))
    return result+''.join(difflib.unified_diff([],MANIFEST.splitlines(True),"/dev/null","b/AndroidManifest.preview.xml"))

src_inputs={p.stem:p.read_text() for p in S.glob("*.java")}
out=patch(src_inputs)
if len(sys.argv)>1 and sys.argv[1]=="diff":
    sys.stdout.write(diff(src_inputs,out));raise SystemExit

import zipfile, xml.etree.ElementTree as ET
# The compiler must see the independently verified 13c neutral widening. The
# patch itself doesn't include it because the Game owner handles that repair.
g=out["Game"]
bad="this.neutral = (int) (((((this.base * 4096) * 26214) >> 18) * 52428) >> 18);"
good="this.neutral = (int) (((((long) this.base * 4096L * 26214L) >> 18) * 52428L) >> 18);"
if bad in g:
    out["Game"]=sub(g,bad,good)
else:
    assert good in g

# Validate exactly the assets fed to the deterministic native witness.
with zipfile.ZipFile('snake-a3-preview-readback/Snakes-0.12-13c7806-Opening-Respawn-Preview.apk') as z:
    aset=['assets/order']
    for level in ['01','03','20','26','27']:
        aset+=['assets/maps/level-'+level]+['assets/original/level-'+level+'.'+ext for ext in ('dat','lsc')]
    for asset in aset:
        assert (EX/asset).read_bytes()==z.read(asset),asset
print("ACCEPTED_ASSETS_BYTE_EQUAL",len(aset),flush=True)

# Manifest owns the launcher; Main's internal intent is not publicly exposed.
manifest=ET.fromstring(MANIFEST)
ns='{http://schemas.android.com/apk/res/android}'
assert manifest.get('package')=='io.monazite.snakes.scenepreview'
assert 'io.monazite.snakes.scenepreview' in ROUTE
activities={x.attrib[ns+'name']: x for x in manifest.findall('application/activity')}
assert set(activities)=={'io.monazite.snakes.Main','io.monazite.snakes.ScenePreviewChooser'}
assert activities['io.monazite.snakes.Main'].attrib[ns+'exported']=='false'
chooser=activities['io.monazite.snakes.ScenePreviewChooser']
assert chooser.attrib[ns+'exported']=='true'
assert chooser.find('intent-filter/action').attrib[ns+'name']=='android.intent.action.MAIN'
assert chooser.find('intent-filter/category').attrib[ns+'name']=='android.intent.category.LAUNCHER'
assert (len(re.findall(r'\bbutton\.setOnClickListener',ACTIVITY))==1 and
        "button.setId(entry.buttonId);" in ACTIVITY and
        "intent.putExtra(ScenePreviewRoute.EXTRA, entry.token);" in ACTIVITY)
print("STANDALONE_MANIFEST_AND_NATIVE_BUTTON_WIRING_PASS",flush=True)

launch=(B/'root-host-candidate/verification/completion-look/MemLaunch.java').read_text()
def run(files,entry,classpath=""):
    fds=[]
    def fd(s):
        d=os.memfd_create("java"); os.write(d,s.encode()); fds.append(d)
        return f"/proc/self/fd/{d}"
    try:
        cmd=["java","-Xmx400m","-ea","-m","jdk.compiler/com.sun.tools.javac.launcher.Main",fd(launch),"io.monazite.snakes."+entry,classpath]
        for n,s in files.items():cmd+=["io.monazite.snakes."+n,fd(s)]
        subprocess.run(cmd,cwd=EX,pass_fds=fds,check=True)
    finally:
        for d in fds: os.close(d)

if len(sys.argv)>1 and sys.argv[1]=="compile":
    out["RecoveryPreviewCompile"]="package io.monazite.snakes; public class RecoveryPreviewCompile {public static void main(String[] a){} }"
    run(out,"RecoveryPreviewCompile",str((B/'sdk-pinned/platforms/android-35/android.jar').resolve()))
    raise SystemExit

# Exact Main gameplay methods execute in the host; only Activity, audio sink,
# asset IO, menu rendering, and preferences have host delegates.
host_old=(B/"astra2-L26-3524375-host-check.py").read_text()
defs=host_old.split('defs="""',1)[1].split('"""',1)[0].replace("__SWITCH__","false")
defs=defs.replace("static final int PLAY=1,INTRO=2,SELECT=3,END=4;","static final int MENU=0,PLAY=1,INTRO=2,PAUSE=3,SELECT=4,OPTIONS=5,HELP=6,COMPLETE=8,END=10,LANG=12;")
defs=defs.replace("int last;","long last;")
defs=defs.replace("private boolean explicitNativeOpeningPreview,l26CampaignPreview;","private ScenePreviewRoute.Entry previewEntry;\n boolean launchingPreviewEntry;\n final CompletionScoreAudio completionScoreAudio=new CompletionScoreAudio();\n final CompletionScoreAudio.Streams completionScoreStreams=null;")
defs=sub(defs,"boolean requestedEntry(String pkg,boolean debug,String action){\n   int i=selectL26CampaignEntry(pkg,debug,action);\n   saveNamespace=L26CampaignPreview.prefsName(i);\n   return startL26Campaign(i);\n }",
  """boolean requestedEntry(String pkg,boolean debug,String action,String token){
   info.flags=debug?2:0;
   previewEntry=ScenePreviewRoute.request(pkg,action,token);
   saveNamespace=previewEntry==null?"snakes":previewEntry.prefsName();
   return startScenePreview();
 }""")
defs=defs.replace(" void sound(String key){}", " final List<String> audioEvents=new ArrayList<>();\n void sound(String key){}")
defs=defs.replace('new Game(map,script,n,id->{},rng)', 'new Game(map,script,n,new Game.Audio(){public void play(String id){audioEvents.add("+"+id);} public void stop(String id){audioEvents.add("-"+id);}},rng)')
sigs=("private void configureStandalonePreview(","private void tickWorldAndOpening(float f)",
     "private void reloadDeathAttempt(Game game)","private boolean advanceOrdinaryCampaign()",
     "private boolean startScenePreview()","void open(int i)","void begin(int i, boolean z, boolean z2)",
     "void next()","void clearInput()","private void applyHolds(","private void playPress(",
     "void releaseInput(","static boolean nativeOpeningPreviewLevel(")
src={n:c for n,c in out.items() if n!="Main" and not re.search(r"^import (android|javax.microedition)|\bMain\.",c,re.M)}
# 13c's Game is plain Java; the accepted CompletionScoreAudio delegate is also used.
assert "Game" in src and "CompletionScoreAudio" in src
actual=out["Main"]
for cls in ("L26MainHost","L26DefaultMainHost"):
    src[cls]=defs.replace("__CLASS__",cls)+"\n".join(method(actual,f)
         .replace("android.view.HapticFeedbackConstants.CLOCK_TICK","4") for f in sigs)+"\n}"

ledger=(B/"astra2-L26-final-compact-ledger.txt").read_text().splitlines()
tape="".join((B/("astra2-L26-native-natural-tape-base64."+i+".txt")).read_text().strip() for i in ("1","2"))
assert len(tape)==51992 and len(ledger)==249
replay=(B/"astra2-L26-campaign-entry-full-replay.java").read_text()
start=replay.index("  String pkg=L26CampaignPreview.PACKAGE")
end=replay.index("  Game g=main.game;",start)
replay=replay[:start]+'''  String pkg=ScenePreviewRoute.PACKAGE, previewAction=ScenePreviewRoute.ACTION;
  String token=ScenePreviewRoute.Entry.CAMPAIGN_26.token;
  check(!main.requestedEntry("io.monazite.snakes",true,previewAction,token),"ordinary package admitted");
  check(!main.requestedEntry(pkg,true,"android.intent.action.MAIN",token),"normal launch admitted");
  check(!main.requestedEntry(pkg,false,previewAction,"level-26"),"unsanitized level option admitted");
  check(main.requestedEntry(pkg,false,previewAction,token),"standalone preview action was not admitted");
  check(ScenePreviewRoute.Entry.CAMPAIGN_26.findStart(new String[]{"level-27","level-26"})<0,"incorrect next stage accepted");
  check(ScenePreviewRoute.Entry.CAMPAIGN_26.findStart(new String[]{"level-26","level-27","level-27"})<0,"duplicate next stage accepted");
  java.util.HashSet<Integer> ids=new java.util.HashSet<>();
  for(ScenePreviewRoute.Entry entry:ScenePreviewRoute.Entry.values()){
   check(ids.add(entry.buttonId),"duplicate chooser button ID");
   check(ScenePreviewRoute.request(pkg,previewAction,entry.token)==entry,"wrong button destination");
   if(!entry.campaign()){
    L26MainHost opening=new L26MainHost();
    check(opening.requestedEntry(pkg,false,previewAction,entry.token),"opening intent did not start");
    check(opening.practice&&opening.game.nativeOpeningBody()!=null&&!opening.game.nativeL26PreviewEnabled()
          &&opening.order[opening.index].equals(entry.level)&&opening.savedAt.isEmpty(),
          "opening route did not preserve the original isolated practice branch");
    L26DefaultMainHost oldDebug=new L26DefaultMainHost();
    oldDebug.open(opening.index);
    for(int tick=0;tick<=147;tick++){
     if(tick==134){ opening.press(-11,TouchControls.Action.LEFT); oldDebug.press(-11,TouchControls.Action.LEFT); }
     if(tick>0){ opening.tick(1f/Game.HZ);oldDebug.tick(1f/Game.HZ); }
     OriginalLiveOpeningBody newOwner=opening.game.nativeOpeningBody(),oldOwner=oldDebug.game.nativeOpeningBody();
     check(newOwner.committedCell()==oldOwner.committedCell()&&newOwner.reservedCell()==oldOwner.reservedCell()
           &&newOwner.progressQ14()==oldOwner.progressQ14()&&Arrays.equals(newOwner.poseQ12(),oldOwner.poseQ12())
           &&newOwner.pendingRaw()==oldOwner.pendingRaw()&&newOwner.ringCursor()==oldOwner.ringCursor(),
           "original opening route changed "+entry.level+" tick "+tick);
    }
   }
  }
  System.out.println("PREVIEW_ROUTING_PASS 4 distinct native button IDs, ordinary intent/unknown level blocked, L01/03/20 444 opening/first-input matches");
'''+replay[end:]

replay=sub(replay,'  check(!main.tryNext()&&main.loads==2,"second next map load");',
'''  check(!main.tryNext()&&main.loads==2,"second next map load");
  ArrayList<String> completionCue=new ArrayList<>();
  for(String event:main.audioEvents)if(event.endsWith("score1_2"))completionCue.add(event);
  check(completionCue.equals(Arrays.asList("+score1_2","-score1_2","+score1_2","-score1_2")),
        "original P4/P5 cue edges changed "+completionCue);
  check(Collections.frequency(main.audioEvents,"+level_complete2_1")==1,"duplicate/missing completion cue");
  System.out.println("L26_ACCEPTED_AUDIO_LOGIC_PASS two P4/P5 start/stop pairs and one completion cue (host sink only)");''')
replay=replay.replace("__BASE64__",",\n".join(json.dumps(tape[i:i+1000]) for i in range(0,len(tape),1000)))
replay=replay.replace("__COUNT__","1562").replace("__END_ROWS__",",\n".join(map(json.dumps,ledger)))
src["L26TapeReplay"]=replay
run(src,"L26TapeReplay")
