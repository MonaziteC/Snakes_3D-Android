"""Exercise production Main's campaign entry, world tick and save logic without a UI."""
import pathlib
import re
import subprocess
import tempfile

here=pathlib.Path(__file__).resolve().parent
root=here.parents[1]
src=root/'src/io/monazite/snakes'
source=(src/'Main.java').read_text()
menu=(src/'SisPages.java').read_text()
assert re.search(r'case\s+115:\s*leave\(\);\s*m\.retryAfterGameOver\(\);\s*break;',menu), 'wire the result menu Retry command'
def method(signature):
    start=source.index('\n    '+signature)+1
    end=source.index('\n    }', start)+6
    return source[start:end]

methods = [
    'private void tickWorldAndOpening(', 'private void reloadDeathAttempt(', 'void save(',
    'void begin(', 'private void configureCampaignOpening(', 'private boolean orderAt(',
    'static boolean supportsFlatNativeRound(', 'void open(', 'void next(', 'private int stageIndex(',
    'private int selectionWatermark(', 'private void rememberSelectionProgress(',
    'void collectSelectableStages(', 'void enterSelect(', 'void startSelectedStage(',
    'private void startFreshCampaign(', 'void choose(', 'private boolean isOrdinaryCampaign(',
    'private void finishGameOver(', 'void retryAfterGameOver(', 'void record(', 'private int writeRecord(', 'CampaignLeaderboard.Entry[] leaderboard(', 'void menu(',
]
harness = '''
package io.monazite.snakes;
import java.io.*;
import java.nio.file.*;
import java.util.*;
final class Main {
    static final int MENU=0,PLAY=1,INTRO=2,PAUSE=3,SELECT=4,OPTIONS=5,HELP=6,HIGH=7,COMPLETE=8,OVER=9,END=10;
    static final String CAMPAIGN_ELAPSED_KEY="campaignElapsedSeconds", SELECTION_REACHED_KEY="selectionReached";
    final SharedPreferences prefs;
    String[] order;
    int camera,screen,index,chapter,selection,page;
    int stageScore,stageLives,stageLetters,stageNokia,stageNokiaMask;
    boolean practice,unlockedSelectPreview,selectFromPracticeMenu;
    private int campaignElapsedSeconds=-1,campaignSelectAnchor=-1;
    ArrayList<Integer> levels=new ArrayList<>();
    final String[] tracks=new String[12];
    Game game;
    EpiloguePostlude epiloguePostlude;
    final Hud hud=new Hud();
    final TouchControls controls=new TouchControls();
    final CompletionScoreAudio completionScoreAudio=new CompletionScoreAudio();
    final CompletionScoreAudio.Streams completionScoreStreams = new CompletionScoreAudio.Streams() {
        public void pause(int id){} public void resume(int id){} public void stop(int id){}
    };
    static class Hud {long last;void expireSwipeSpeeds(int n){}}
    Main(SharedPreferences persistent) throws IOException {
        prefs=persistent;
        order=Files.readAllLines(Paths.get("assets/order")).toArray(new String[0]);
        Arrays.fill(tracks,"test");
    }
    void tick(){tickWorldAndOpening(.046874f);}
    Game load(String n){return load(n,new Random(7));}
    Game load(String n,Random r) {
        try(InputStream map=Files.newInputStream(Paths.get("assets/maps",n));
            InputStream script=Files.newInputStream(Paths.get("assets/original",n+".lsc"))){
            Game g=new Game(map,script,n,x->{},r);
            g.levelCamera=OriginalCamera.levelCameraByte(Files.readAllBytes(Paths.get("assets/original",n+".dat")));
            return g;
        }catch(IOException e){throw new AssertionError(e);}
    }
    void clearInput(){} void stopWorldClock(){} void tune(String s){} void sound(String s){}
    boolean showingSisEpilogue(){return screen==END;}
    void leaveEpiloguePostlude(){} String t(int n){return "";}
'''
prefs = '''
package io.monazite.snakes;
import java.util.*;
final class SharedPreferences {
    final Map<String,Object> data = new HashMap<>();
    int writes;
    boolean contains(String k) {return data.containsKey(k);}
    int getInt(String k,int fallback){return (int)data.getOrDefault(k,fallback);}
    boolean getBoolean(String k,boolean fallback){return (boolean)data.getOrDefault(k,fallback);}
    Editor edit(){return new Editor();}
    final class Editor {
        final Map<String,Object> changes=new HashMap<>();
        final Set<String> deletes=new HashSet<>();
        Editor putInt(String k,int v){deletes.remove(k);changes.put(k,v);return this;}
        Editor putBoolean(String k,boolean v){deletes.remove(k);changes.put(k,v);return this;}
        Editor remove(String k){deletes.add(k);changes.remove(k);return this;}
        void apply(){deletes.forEach(data::remove);data.putAll(changes);writes++;}
    }
}
'''
with tempfile.TemporaryDirectory(prefix='snakes-score-audit-') as temp:
    work=pathlib.Path(temp)
    (work/'Main.java').write_text(harness+'\n'.join(method(sig) for sig in methods)+'\n}')
    (work/'SharedPreferences.java').write_text(prefs)
    sources=[p for p in src.glob('*.java') if p.stem not in {'Main','SettlementFrames'}
             and not re.search(r'^import (?:static )?(?:android\.|javax\.microedition)',p.read_text(),re.M)]
    subprocess.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-d',temp,
                    *map(str,sources),str(work/'Main.java'),str(work/'SharedPreferences.java'),
                    str(here/'CampaignScoreTest.java'),str(here/'GameRetryScoreTest.java')],check=True,cwd=root)
    for test in ['GameRetryScoreTest','CampaignScoreTest']:
        subprocess.run(['java','-ea','-cp',temp,'io.monazite.snakes.'+test],check=True,cwd=root)
