package io.monazite.snakes;

import static java.lang.Math.*;

import android.app.Activity;
import android.content.*;
import android.content.res.AssetFileDescriptor;
import android.graphics.*;
import android.media.*;
import android.opengl.GLSurfaceView;
import android.os.*;
import android.view.*;
import android.widget.FrameLayout;
import java.io.*;
import java.util.*;

public class Main extends Activity {
  static final int MENU = 0,
      PLAY = 1,
      INTRO = 2,
      PAUSE = 3,
      SELECT = 4,
      OPTIONS = 5,
      HELP = 6,
      HIGH = 7,
      COMPLETE = 8,
      OVER = 9,
      END = 10,
      CREDITS = 11,
      LANG = 12;
  volatile int screen, camera;
  private boolean playTouchStream;
  private final int[] hudScreenOrigin=new int[2];
  boolean renderProbe;
  private final OriginalWorldClock worldClock = new OriginalWorldClock(System::nanoTime);
  private final android.os.Handler worldHandler = new android.os.Handler(android.os.Looper.getMainLooper());
  private Runnable pendingWorldTick;
  private long previousWorldNs;
  private long presentationWorldStamp;
  private Game presentationGame;
  private RuntimeCamera presentationCamera;

  long presentationElapsed(Game g){
    if(screen!=PLAY||!running||renderProbe||g!=presentationGame||g.runtimeCamera!=presentationCamera
        ||presentationWorldStamp==0)return -1;
    return Math.max(0,System.nanoTime()-presentationWorldStamp);
  }

  private boolean worldActive() {
    return running && screen == PLAY && game != null && !renderProbe
        && !game.over
        && (game.completionActive() || !game.done
            && (!game.wait || game.dying() || (game.runtimeCamera!=null&&game.runtimeCamera.opening())));
  }

  private void stopWorldClock() {
    if (pendingWorldTick != null) worldHandler.removeCallbacks(pendingWorldTick);
    pendingWorldTick = null;
    worldClock.pause();
    presentationWorldStamp=0;
  }

  private void syncWorldClock() {
    if (!worldActive()) { if (pendingWorldTick != null) stopWorldClock(); return; }
    if (pendingWorldTick == null) {
      previousWorldNs = System.nanoTime();
      worldClock.resume();
      postWorldTick();
    }
  }

  private void postWorldTick() {
    long ticket = worldClock.generation();
    long left = worldClock.deadline() - System.nanoTime();
    pendingWorldTick = () -> {
      synchronized (this) {
        if (worldClock.generation() != ticket) return;
        pendingWorldTick = null;
        if (!worldActive()) { stopWorldClock(); return; }
        if (!worldClock.dispatch(ticket, () -> {
          long dispatchNs = worldClock.deadline() - OriginalWorldClock.PERIOD_NS;
          // Retain the port's 90ms elapsed cap for unresolved timer/AI effects.
          float dt = Math.min(.09f, (dispatchNs - previousWorldNs) * 1e-9f);
          previousWorldNs = dispatchNs;
          postWorldTick(); // the native callback re-arms before world update
          tickWorldAndOpening(dt);
          presentationWorldStamp=dispatchNs;
          presentationGame=game;presentationCamera=game.runtimeCamera;
          if (advanceOrdinaryCampaign()) syncWorldClock();
          else if (!worldActive()) stopWorldClock();
          hud.invalidate();
        })) postWorldTick();
      }
    };
    worldHandler.postDelayed(pendingWorldTick, Math.max(1L, (left + 999_999L) / 1_000_000L));
  }

  private void tickWorldAndOpening(float dt) {
    boolean alreadyDying=game.dying(),alreadyDone=game.done;
    game.stepRound(dt,camera,multiTouchProbe==0);
    if((!alreadyDying&&game.dying())||(!alreadyDone&&game.done))clearInput();
  }

  private boolean advanceOrdinaryCampaign() {
    Game g=game;
    // State 6 ends at 29f20..29f4c and enters state 12 without reading input.
    // Keep the authored state-13 tutorial / optional bonus policy in next().
    // Pause, practice and the unported bonus/final flows never consume this gate.
    if(screen!=PLAY||!running||practice||renderProbe||g==null||g.over||g.dying()
       ||!g.done||g.bonus||g.training||g.ending||g.completionScene==null
       ||g.completionScene.state!=OrdinaryCompletionSequence.NEXT||index+1>=order.length)return false;
    next();
    return true;
  }

  // Set only on a debuggable, explicitly selected emulator game.
  int frameProbeCase, multiTouchProbe;
  volatile Game frameProbeGame;
  int index,
      selection,
      chapter,
      page,
      returnTo,
      volume,
      stageScore,
      stageLives,
      stageLetters,
      stageNokia;
  boolean music, sfx, running, practice;
  String language, track = "";
  String[] strings, english, order, languages;
  ArrayList<Integer> levels = new ArrayList<>();
  SharedPreferences prefs;
  MediaPlayer player;
  SoundPool sound;
  Map<String, Integer> samples = new HashMap<>();
  Map<String, Bitmap> images = new HashMap<>();
  Game game;
  GLSurfaceView gl;
  Hud hud;
  final TouchControls controls = new TouchControls();
  final String[] tracks = {
    "ambient_1",
    "ambient_extras_2",
    "ambient_melody_3",
    "ambient_melody_beat_4",
    "light_beat_5",
    "med_beat_6",
    "full_beat_seq_7"
  };

  String[] read(String path) {
    ArrayList<String> lines = new ArrayList<>();
    try (BufferedReader in =
        new BufferedReader(new InputStreamReader(getAssets().open(path), "UTF-8"))) {
      for (String l; (l = in.readLine()) != null; ) lines.add(l);
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
    return lines.toArray(new String[0]);
  }

  String t(int n) {
    String v = n < strings.length ? strings[n] : "";
    return v.isEmpty() && n < english.length && !chinese() ? english[n] : v;
  }

  boolean chinese() {
    return language.equals("31") || language.equals("29") || language.equals("30");
  }

  String tr(String cn, String en) {
    return chinese() ? cn : en;
  }

  String pad(int v) {
    return v < 10 ? "0" + v : "" + v;
  }

  Bitmap image(String key) {
    if (!images.containsKey(key))
      try (InputStream in = getAssets().open("sprites/" + key + ".png")) {
        Bitmap decoded = BitmapFactory.decodeStream(in);
        if (key.endsWith("logo")) {
          Bitmap copy = decoded.copy(Bitmap.Config.ARGB_8888, true);
          for (int x = 0; x < copy.getWidth(); x++)
            for (int y = 0; y < copy.getHeight(); y++)
              if (copy.getPixel(x, y) == Color.BLACK) copy.setPixel(x, y, Color.TRANSPARENT);
          decoded = copy;
        }
        images.put(key, decoded);
      } catch (IOException ignored) {
      }
    return images.get(key);
  }

  void sound(String key) {
    Integer id = samples.get(key);
    float vol = volume * .09f;
    if (sfx && id != null && running) sound.play(id, vol, vol, 1, 0, 1);
  }

  void tune(String name) {
    if (!name.equals(track)) {
      if (player != null) player.release();
      player = null;
      track = name;
    }
    if (!music || !running) {
      if (player != null && player.isPlaying()) player.pause();
      return;
    }
    if (player == null)
      try (AssetFileDescriptor fd = getAssets().openFd("sound/" + name + ".wav")) {
        player = new MediaPlayer();
        player.setDataSource(fd.getFileDescriptor(), fd.getStartOffset(), fd.getLength());
        player.setLooping(true);
        player.prepare();
      } catch (IOException e) {
        if (player != null) player.release();
        player = null;
        return;
      }
    player.setVolume(volume * .055f, volume * .055f);
    player.start();
  }

  void immersive() {
    getWindow().getDecorView().setSystemUiVisibility(5894);
  }

  public synchronized void onWindowFocusChanged(boolean focus) {
    if(!focus) clearInput();
    super.onWindowFocusChanged(focus);
    if (focus) immersive();
  }

  public void onCreate(Bundle state) {
    super.onCreate(state);
    if(android.os.Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);
    if(android.os.Build.VERSION.SDK_INT>=28){
      WindowManager.LayoutParams attributes=getWindow().getAttributes();
      attributes.layoutInDisplayCutoutMode=WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
      getWindow().setAttributes(attributes);
    }
    immersive();
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    prefs = getSharedPreferences("snakes", 0);
    language = prefs.getString("language", "31");
    english = read("lang/01");
    strings = read("lang/" + language);
    music = prefs.getBoolean("music", true);
    sfx = prefs.getBoolean("fx", true);
    volume = prefs.getInt("vol", 7);
    camera = prefs.getInt("cam", 0);
    order = read("order");
    for (int i = 0; i < order.length; i++)
      if (!order[i].startsWith("intro") && !order[i].equals("level-37")) levels.add(i);
    sound =
        new SoundPool.Builder()
            .setAudioAttributes(
                new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build())
            .setMaxStreams(8)
            .build();
    try {
      languages = getAssets().list("lang");
      for (String s : getAssets().list("sound"))
        if (!s.startsWith("ambient")
            && !s.startsWith("menu")
            && !s.contains("beat")
            && !s.startsWith("final")
            && !s.startsWith("game_end")) {
          try (AssetFileDescriptor fd = getAssets().openFd("sound/" + s)) {
            samples.put(s.substring(0, s.length() - 4), sound.load(fd, 1));
          }
        }
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
    game = load("level-01");
    track = "menu_1";
    gl = new GLSurfaceView(this);
    gl.setEGLContextClientVersion(2);
    gl.setEGLConfigChooser(8, 8, 8, 8, 16, 0);
    gl.setPreserveEGLContextOnPause(true);
    gl.setRenderer(new Scene(this));
    gl.setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
    hud = new Hud();
    FrameLayout root = new FrameLayout(this);
    gl.setClickable(false);
    gl.setFocusable(false);
    root.addView(gl,new FrameLayout.LayoutParams(-1,-1));
    root.addView(hud,new FrameLayout.LayoutParams(-1,-1));
    root.setOnApplyWindowInsetsListener((v,insets)->{
      int l=insets.getSystemWindowInsetLeft(),t=insets.getSystemWindowInsetTop();
      int r=insets.getSystemWindowInsetRight(),b=insets.getSystemWindowInsetBottom();
      if(android.os.Build.VERSION.SDK_INT>=30){
        android.graphics.Insets p=insets.getInsets(android.view.WindowInsets.Type.systemBars()
            | android.view.WindowInsets.Type.displayCutout()
            | android.view.WindowInsets.Type.mandatorySystemGestures());
        l=p.left;t=p.top;r=p.right;b=p.bottom;
      } else if(android.os.Build.VERSION.SDK_INT>=28&&insets.getDisplayCutout()!=null){
        android.view.DisplayCutout p=insets.getDisplayCutout();
        l=max(l,p.getSafeInsetLeft());t=max(t,p.getSafeInsetTop());
        r=max(r,p.getSafeInsetRight());b=max(b,p.getSafeInsetBottom());
      }
      synchronized(Main.this){hud.updateSafeInsets(l,t,r,b);}
      return insets;
    });
    setContentView(root);
    root.requestApplyInsets();
    // Debug-signed test builds expose a deterministic frame selector for the
    // emulator only. Normal launches and release builds ignore these extras.
    if((getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)!=0){
      String probe=getIntent().getStringExtra("probe_level");
      if(probe!=null){
        for(int i=0;i<order.length;i++)if(order[i].equals(probe)&&!probe.startsWith("intro")&&!probe.equals("level-37")){
          camera=Math.max(0,Math.min(4,getIntent().getIntExtra("probe_camera",0)));
          boolean preview=getIntent().getBooleanExtra("probe_select",false);
          if(preview)choose(levels.indexOf(i));else open(i);
          frameProbeCase=Math.max(0,getIntent().getIntExtra("probe_case",0));
          multiTouchProbe=Math.max(0,Math.min(6,getIntent().getIntExtra("probe_multitouch",0)));
          int ticks=getIntent().getIntExtra("probe_ticks",-1);
          renderProbe=ticks>=0||preview;
          if(renderProbe&&game.runtimeCamera!=null)for(int k=0;k<Math.min(133,ticks);k++)game.runtimeCamera.update(game,1.001f/Game.HZ,camera);
          if(frameProbeCase!=0)frameProbeGame=game;
          break;
        }
      }
    }
  }

  Game load(String name) {
    try {
      Game g = new Game(
          getAssets().open("maps/" + name),
          getAssets().open("original/" + name + ".lsc"),
          name,
          this::sound);
      try (InputStream in=getAssets().open("original/"+name+".dat")) {
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        byte[] bytes=new byte[4096];int n;
        while((n=in.read(bytes))!=-1)out.write(bytes,0,n);
        g.levelCamera=OriginalCamera.levelCameraByte(out.toByteArray());
      } catch (IOException | IllegalArgumentException missing) {
        android.util.Log.w("Snakes","DAT camera unavailable for "+name,missing);
      }
      return g;
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }

  protected void onResume() {
    super.onResume();
    running = true;
    gl.onResume();
    hud.last = 0;
    hud.invalidate();
    tune(track);
  }

  protected void onPause() {
    synchronized (this) {
      running = false;
      stopWorldClock();
      if (screen == PLAY) pauseGame();
    }
    tune(track);
    gl.onPause();
    super.onPause();
  }

  protected void onDestroy() {
    stopWorldClock();
    sound.release();
    if (player != null) player.release();
    super.onDestroy();
  }

  void save() {
    if (!practice)
      prefs
          .edit()
          .putInt("at", index)
          .putInt("chapter", chapter)
          .putInt("score", stageScore)
          .putInt("lives", stageLives)
          .putInt("letters", stageLetters)
          .putInt("nokia", stageNokia)
          .apply();
  }

  void begin(int i, boolean resume, boolean single) {
    practice = single;
    stageScore = resume ? prefs.getInt("score", 0) : 0;
    stageLives = resume ? prefs.getInt("lives", 3) : 3;
    stageLetters = resume ? prefs.getInt("letters", 0) : 0;
    stageNokia = resume ? prefs.getInt("nokia", 0) : 0;
    open(i);
  }

  void open(int i) {
    clearInput();
    index = i;
    String name = order[i];
    stopWorldClock();
    game = load(name);
    hud.last = 0;
    game.score = stageScore;
    game.lives = stageLives;
    game.letters = stageLetters;
    game.nokia = stageNokia;
    if (game.ending) {
      screen = END;
      record();
      prefs.edit().remove("at").putBoolean("master", true).apply();
      tune("game_end_1");
      return;
    }
    if (game.training) {
      screen = INTRO;
      game.wait = false;
      tune("menu_1");
      return;
    }
    chapter = Integer.parseInt(name.substring(6, 8));
    screen = PLAY;
    game.ordinaryCompletionEnabled=OrdinaryCompletionSequence.hasFollowingOrdinary(order,index);
    game.enableOriginalWhitePreview(name);
    game.runtimeCamera=new RuntimeCamera(game,game.levelCamera,camera);
    save();
    tune(game.bonus ? "final_seq_8" : tracks[(chapter - 1) % 6 + (chapter > 6 ? 1 : 0)]);
    sound("spawn2_1");
  }

  void next() {
    if (practice) {
      choose(selection);
      return;
    }
    stageScore = game.score;
    stageLives = game.lives;
    stageLetters = game.letters;
    stageNokia = game.gotNokia ? game.nokia : 0;
    int i = index + 1;
    if (order[i].startsWith("bonus")) {
      if (stageLetters != 63) i++;
      stageLetters = 0;
    }
    open(i);
  }

  void choose(int s) {
    selection = (s + levels.size()) % levels.size();
    screen = SELECT;
    int i = levels.get(selection);
    game = load(order[i]);
    chapter = Integer.parseInt(order[i].substring(6, 8));
  }

  void menu() {
    screen = MENU;
    game = load("level-01");
    tune("menu_1");
  }

  void record() {
    if (practice) return;
    int score = game.score, l = chapter;
    SharedPreferences.Editor edit = prefs.edit();
    for (int i = 0; i < 5; i++) {
      int old = prefs.getInt("top" + i, 0), lv = prefs.getInt("lv" + i, 0);
      if (score > old) {
        edit.putInt("top" + i, score).putInt("lv" + i, l);
        score = old;
        l = lv;
      }
    }
    edit.apply();
  }

  void pauseGame() {
    stopWorldClock();
    clearInput();
    game.brake = game.boost = false;
    game.peek = 0;
    screen = PAUSE;
  }

  void camera() {
    camera = (camera + 1) % 5;  // Android preference also exposes level/AUTO.
    prefs.edit().putInt("cam", camera).apply();
  }
  
  private void cyclePlayCamera() {
    int current=game.runtimeCamera==null?RuntimeCamera.MODES[Math.max(0,camera-1)]
        :game.runtimeCamera.mode(camera);
    camera=TouchControls.nextCameraSelection(current);
    prefs.edit().putInt("cam",camera).apply();
  }


  public synchronized void onBackPressed() {
    hud.invalidate();
    if (screen == PLAY) pauseGame();
    else if (screen == MENU) finish();
    else if (screen == PAUSE) { screen = PLAY; syncWorldClock(); }
    else if (screen == LANG) screen = OPTIONS;
    else if (screen == OPTIONS || screen == HELP) screen = returnTo;
    else menu();
  }

  // Route PLAY at the Activity window entry. Preserve the owner until last UP or CANCEL.
  @Override public boolean dispatchTouchEvent(MotionEvent event) {
    int kind=event.getActionMasked();
    if(kind==MotionEvent.ACTION_DOWN)
      playTouchStream=screen==PLAY&&hud!=null&&hud.isShown()&&hud.getWidth()>0;
    if(!playTouchStream) return super.dispatchTouchEvent(event);
    MotionEvent local=MotionEvent.obtain(event);
    try {
      hud.getLocationOnScreen(hudScreenOrigin);
      local.offsetLocation(event.getRawX()-event.getX()-hudScreenOrigin[0],
                           event.getRawY()-event.getY()-hudScreenOrigin[1]);
      if(kind==MotionEvent.ACTION_DOWN)
        hud.probeRoute("window",event.getPointerId(0),null,local.getX(),local.getY());
      return hud.dispatchTouchEvent(local);
    } finally {
      local.recycle();
      if(kind==MotionEvent.ACTION_UP||kind==MotionEvent.ACTION_CANCEL)playTouchStream=false;
    }
  }

  private void clearInput() {
    controls.clear();
    if (hud != null) { hud.menuTouches.clear(); hud.playTouches.clear(); }
    if (game != null) { game.completionInput.clearHeld(); game.boost=false; game.brake=false; game.peek=0; game.clearTurns(); }
  }

  private void applyHolds(TouchControls.Action oldSpeed,TouchControls.Action oldLook) {
    TouchControls.Action speed = controls.speed();
    TouchControls.Action look = controls.look();
    if(speed!=oldSpeed){
      game.boost=speed==TouchControls.Action.BOOST;
      game.brake=speed==TouchControls.Action.SLOW;
      if(game.boost) sound("boost2_2");
    }
    if(look!=oldLook) game.peek=look==TouchControls.Action.LOOK_LEFT?-1.15f
        :look==TouchControls.Action.LOOK_RIGHT?1.15f:0;
  }

  private void playPress(int owner, TouchControls.Action action) {
    if (screen != PLAY || game == null || renderProbe
        || (game.done && action!=TouchControls.Action.PAUSE)
        || (game.dying() && action!=TouchControls.Action.PAUSE)
        || (game.runtimeCamera != null && game.runtimeCamera.opening())) return;
    game.completionInput.press(owner,action);
    TouchControls.Action oldSpeed=controls.speed(),oldLook=controls.look();
    boolean accepted=false;
    switch (action) {
      case BOOST: case SLOW:
        game.wait = false;
        // Hold arbitration is event-driven; do not re-arm after Game exhausts fuel.
        if (controls.press(owner, action)) {
          applyHolds(oldSpeed,oldLook);
          accepted=(game.bonus||game.fuel>0)&&oldSpeed!=controls.speed();
        }
        break;
      case HARD: case LOOK_LEFT: case LOOK_RIGHT: {
        boolean oldHard=controls.hard();
        if (controls.press(owner, action)) {
          applyHolds(oldSpeed,oldLook);
          accepted=action==TouchControls.Action.HARD ? !oldHard : oldLook!=controls.look();
        }
        break;
      }
      case LEFT: case RIGHT: case HARD_LEFT: case HARD_RIGHT: {
        int magnitude=game.dirs==6&&(action==TouchControls.Action.HARD_LEFT
            ||action==TouchControls.Action.HARD_RIGHT)?2:1;
        int relative=action==TouchControls.Action.LEFT||action==TouchControls.Action.HARD_LEFT
            ?magnitude:-magnitude;
        // Both input ownership and consumption stay unchanged; don't buzz for
        // a first-slot turn the next native vertical step is forced to ignore.
        boolean nextForced=game.queue==0&&game.forcedTurnReason()!=Game.TURN_NONE;
        accepted=game.turn(relative,owner)&&!nextForced;
        break;
      }
      case ACTIVATE: accepted=game.power!=0; game.wait = false; game.use(); break;
      case CAMERA: cyclePlayCamera(); accepted=true; break;
      case START: accepted=game.wait; game.wait = false; hud.last=0; break;
      case PAUSE: pauseGame(); accepted=true; break;
    }
    if(accepted && owner>=0 && !game.over && !game.done)
      hud.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
    syncWorldClock();
    hud.invalidate();
  }

  private void releaseInput(int owner) {
    if(game!=null)game.completionInput.release(owner);
    TouchControls.Action oldSpeed=controls.speed(),oldLook=controls.look();
    if (controls.release(owner) && game != null) applyHolds(oldSpeed,oldLook);
  }

  public synchronized boolean onKeyDown(int k, KeyEvent e) {
    hud.invalidate();
    if (screen == PLAY) {
      TouchControls.Action action = null;
      switch (k) {
        case KeyEvent.KEYCODE_DPAD_LEFT: case KeyEvent.KEYCODE_A:
          action=controls.snapshotTurn(TouchControls.Action.LEFT,game.dirs,e.isShiftPressed()); break;
        case KeyEvent.KEYCODE_DPAD_RIGHT: case KeyEvent.KEYCODE_D:
          action=controls.snapshotTurn(TouchControls.Action.RIGHT,game.dirs,e.isShiftPressed()); break;
        case KeyEvent.KEYCODE_DPAD_UP: action=TouchControls.Action.BOOST; break;
        case KeyEvent.KEYCODE_DPAD_DOWN: action=TouchControls.Action.SLOW; break;
        case KeyEvent.KEYCODE_DPAD_CENTER: case KeyEvent.KEYCODE_SPACE:
          action=TouchControls.Action.ACTIVATE; break;
        case KeyEvent.KEYCODE_C: action=TouchControls.Action.CAMERA; break;
        case KeyEvent.KEYCODE_Q: action=TouchControls.Action.LOOK_LEFT; break;
        case KeyEvent.KEYCODE_E: action=TouchControls.Action.LOOK_RIGHT; break;
        case KeyEvent.KEYCODE_ENTER: action=TouchControls.Action.START; break;
      }
      if (action!=null) {
        if (e.getRepeatCount()==0) playPress(TouchControls.keyOwner(k),action);
        return true;
      }
    } else {
      switch(k) {
        case KeyEvent.KEYCODE_DPAD_UP: hud.moveFocus(0,-1); return true;
        case KeyEvent.KEYCODE_DPAD_DOWN: hud.moveFocus(0,1); return true;
        case KeyEvent.KEYCODE_DPAD_LEFT: hud.moveFocus(-1,0); return true;
        case KeyEvent.KEYCODE_DPAD_RIGHT: hud.moveFocus(1,0); return true;
        case KeyEvent.KEYCODE_ENTER: case KeyEvent.KEYCODE_DPAD_CENTER:
          if(e.getRepeatCount()==0) hud.confirmFocus();
          return true;
      }
    }
    return super.onKeyDown(k, e);
  }

  public synchronized boolean onKeyUp(int k, KeyEvent e) {
    releaseInput(TouchControls.keyOwner(k));
    return super.onKeyUp(k, e);
  }

  final class Hud extends View {
    final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Rect src = new Rect();
    final RectF dst = new RectF();
    final ArrayList<RectF> bounds = new ArrayList<>();
    final ArrayList<Runnable> actions = new ArrayList<>();
    final int cyan = 0xff53edff, white = 0xfff6fbff, muted = 0xffb4cedb, dark = 0xe5081321;
    float W, H, C, unit;
    final ArrayList<TouchControls.Action> playBindings = new ArrayList<>();
    final HashMap<Integer, MenuTouch> menuTouches = new HashMap<>();
    final HashMap<Integer, PlayTouch> playTouches = new HashMap<>();
    final class PlayTouch {
      final Game target;
      final TouchControls.Action action;
      final float x,y;
      final long downMs;
      final TouchControls.Action tapTurn;
      boolean dragged,heldStarted;
      PlayTouch(TouchControls.Action action,float x,float y,long eventMs,TouchControls.Action tapTurn){
        this.target=game;this.action=action;this.x=x;this.y=y;this.downMs=eventMs;this.tapTurn=tapTurn;
      }
      void track(float nx,float ny){dragged|=(nx-x)*(nx-x)+(ny-y)*(ny-y)>36*36;}
    }
    void activateSideHold(int id,PlayTouch touch){
      synchronized(Main.this){
        if(touch==null||playTouches.get(id)!=touch||touch.heldStarted||!TouchControls.delayedSideHold(touch.action)
            ||screen!=PLAY||game!=touch.target||game.dying()||renderProbe
            ||(game.runtimeCamera!=null&&game.runtimeCamera.opening()))return;
        touch.heldStarted=true;
        playPress(id,touch.action);
      }
    }
    void startPlayTouch(int id,TouchControls.Action action,float x,float y,long eventMs){
      TouchControls.Action tap=TouchControls.sideTap(action);
      if(TouchControls.delayedSideHold(action)){
        if(game.dying()||renderProbe||(game.runtimeCamera!=null&&game.runtimeCamera.opening()))return;
        PlayTouch touch=new PlayTouch(action,x,y,eventMs,tap==null?null:controls.snapshotTurn(tap,game.dirs,false));
        playTouches.put(id,touch);
        postDelayed(()->activateSideHold(id,touch),TouchControls.SIDE_HOLD_MS);
      }else if(TouchControls.heldAction(action)||action==TouchControls.Action.LEFT||action==TouchControls.Action.RIGHT)
        playPress(id,controls.snapshotTurn(action,game.dirs,false));
      else playTouches.put(id,new PlayTouch(action,x,y,eventMs,null));
    }
    int layoutScreen=-1, focus=-1, focusScreen=-1;
    boolean keyFocus;
    String lastProbePoints;
    int safeLeft,safeTop,safeRight,safeBottom;
    GameViewport viewport;
    private void updateSafeInsets(int left,int top,int right,int bottom){
      if(safeLeft==left&&safeTop==top&&safeRight==right&&safeBottom==bottom)return;
      safeLeft=left;safeTop=top;safeRight=right;safeBottom=bottom;
      clearInput();
      viewport=null;
      invalidate();
    }
    private void probePoints(){
      if(frameProbeGame!=game||screen!=PLAY||!hasWindowFocus())return;
      TouchControls.Field area=TouchControls.field(W,H,H-108);
      if(area==null)return;
      int[] origin=new int[2];
      getLocationOnScreen(origin);
      String points="POINTS case="+frameProbeCase
          +" left="+coord(area,.17f,.46f,origin)
          +" right="+coord(area,.83f,.46f,origin)
          +" camera="+coord(area,.50f,.09f,origin)
          +" origin="+origin[0]+","+origin[1]+" size="+getWidth()+","+getHeight();
      if(!points.equals(lastProbePoints)){
        lastProbePoints=points;
        android.util.Log.i("SnakesProbeInput",points);
      }
    }

    private String coord(TouchControls.Field area,float x,float y,int[] origin){
      return (origin[0]+viewport.left+Math.round((area.x+area.w*x)*unit))
          +","+(origin[1]+viewport.top+Math.round((area.y+area.h*y)*unit));
    }

    private void probeRoute(String phase,int pointer,TouchControls.Action action,float x,float y){
      if(frameProbeGame!=game)return;
      android.util.Log.i("SnakesProbeInput","ROUTE case="+frameProbeCase+" "+phase
          +" id="+pointer+" action="+action+" x="+x+" y="+y
          +" screen="+screen+" layout="+layoutScreen+" frozen="+renderProbe);
    }
    final class MenuTouch {
      final RectF bounds;
      final int screen;
      final Runnable action;
      MenuTouch(RectF bounds, int screen, Runnable action) {
        this.bounds=new RectF(bounds);this.screen=screen;this.action=action;
      }
    }
    long last;
    final Typeface bold = Typeface.create("sans-serif-medium", Typeface.BOLD);

    Hud() {
      super(Main.this);
      setFocusable(true);
      setClickable(true);
    }

    void rect(Canvas c, float x, float y, float w, float h, float radius, int color) {
      paint.setStyle(Paint.Style.FILL);
      paint.setColor(color);
      dst.set(x, y, x + w, y + h);
      c.drawRoundRect(dst, radius, radius, paint);
    }

    void text(Canvas c, String s, float x, float y, float size, int color, float maxWidth) {
      paint.setColor(color);
      paint.setTextAlign(Paint.Align.CENTER);
      paint.setTextSize(size);
      paint.setTypeface(bold);
      float len = paint.measureText(s);
      if (len > maxWidth) paint.setTextSize(size * maxWidth / len);
      paint.setShadowLayer(2, 0, 1, 0xb0000000);
      c.drawText(s, x, y - (paint.ascent() + paint.descent()) / 2, paint);
      paint.clearShadowLayer();
    }

    void label(Canvas c, String s, float y, float size, int color) {
      text(c, s, C, y, size, color, 316);
    }

    void sprite(Canvas c, String key, int i, int total, float x, float y, float w, float h) {
      Bitmap b = image(key);
      if (b == null) return;
      int dy = b.getHeight() / total;
      src.set(0, i * dy, b.getWidth(), (i + 1) * dy);
      dst.set(x, y, x + w, y + h);
      paint.setColor(white);
      paint.setFilterBitmap(false);

      c.drawBitmap(b, src, dst, paint);
      paint.setXfermode(null);
    }

    void bind(float x, float y, float w, float h, Runnable action) {
      bounds.add(new RectF(x, y, x + w, y + h));
      actions.add(action);
      playBindings.add(null);
    }

    void control(Canvas c,String label,float x,float y,float w,float h,boolean active,
                 TouchControls.Action action) {
      button(c,label,x,y,w,h,active,()->{});
      playBindings.set(playBindings.size()-1,action);
    }

    void moveFocus(int dx,int dy) {
      if(layoutScreen!=screen || bounds.isEmpty())return;
      float[] x=new float[bounds.size()],y=new float[bounds.size()];
      for(int i=0;i<bounds.size();i++){
        x[i]=bounds.get(i).centerX();y[i]=bounds.get(i).centerY();
      }
      int from=focusScreen==screen?focus:-1;
      focus=TouchControls.moveFocus(x,y,from,dx,dy);
      focusScreen=screen;keyFocus=true;invalidate();
    }

    void confirmFocus() {
      if(layoutScreen!=screen || bounds.isEmpty()) return;
      int selected=focusScreen==screen&&focus>=0&&focus<actions.size()?focus:0;
      sound("select2_1");
      Runnable action=actions.get(selected);
      action.run();
      invalidate();
    }

    void button(
        Canvas c,
        String label,
        float x,
        float y,
        float w,
        float h,
        boolean primary,
        Runnable action) {
      boolean focused=screen!=PLAY && keyFocus&&focusScreen==screen&&focus==actions.size();
      rect(c, x, y, w, h, 8, primary||focused ? cyan : 0xaf658799);
      rect(c, x + 1, y + 1, w - 2, h - 2, 7, primary ? 0xff006f85 : 0xf00b2031);
      text(c, label, x + w / 2, y + h / 2, primary ? 17 : 15, primary ? white : 0xffd8f6ff, w - 12);
      bind(x, y, w, h, action);
    }

    void row(Canvas c, String s, float y, boolean main, Runnable action) {
      button(c, s, C - 122, y, 244, 41, main, action);
    }

    void header(Canvas c, String title) {
      label(c, title, H * .16f, 24, white);
      rect(c, C - 24, H * .16f + 22, 48, 2, 1, cyan);
    }

    void back(Canvas c) {
      row(c, t(202), H - 78, false, Main.this::onBackPressed);
    }

    void list(Canvas c, int start, int end, float y, float size, float line) {
      for (int i = start; i <= end; i++) label(c, t(i), y + (i - start) * line, size, white);
    }

    private final OriginalHudVectors hudVectors=new OriginalHudVectors();

    void numbers(Canvas c, int n, float left, float top, int digits, float w) {
      for (int i = digits - 1; i >= 0; i--) {
        hudVectors.digit(c,n%10,left+i*w,top,w,w*.94f,0,15);
        n /= 10;
      }
    }

    final int[] deathLifeCenters=new int[6];
    private Bitmap deathLifeScatter;
    private int[] deathLifeSource, deathLifeLayer;
    private int deathLifeScatterTick=-1;

    private void drawNativeDeathLives(Canvas c) {
      OriginalRespawnTimeline r=game.respawn;
      if(r==null||r.state!=10||(r.phase!=3&&r.phase!=4))return;
      RuntimeCamera.CanvasFit fit=RuntimeCamera.canvasFit(W/H);
      float l=(1-fit.sx)*W*.5f,top=(1-fit.sy-fit.shiftY)*H*.5f;
      float sizeX=fit.sx*W,sizeY=fit.sy*H;
      if(r.phase==4){
        drawNativeDeathScatter(c,r.tickInPhase,l,top,sizeX,sizeY);
        return;
      }
      int count=OriginalDeathLifeLayout.centers(r.phase,r.tickInPhase,r.livesAfterDebit,240,320,deathLifeCenters);
      if(count<=0)return;
      float scaleX=sizeX/240,scaleY=sizeY/320;
      for(int k=0;k<count;k++){
        float x=l+(deathLifeCenters[2*k]-OriginalDeathLifeLayout.AX)*scaleX;
        float y=top+(deathLifeCenters[2*k+1]-OriginalDeathLifeLayout.AY)*scaleY;
        sprite(c,"life",0,1,x,y,OriginalDeathLifeLayout.SPRITE_W*scaleX,OriginalDeathLifeLayout.SPRITE_H*scaleY);
      }
    }

    private void drawNativeDeathScatter(Canvas c,int tick,float x,float y,float w,float h){
      if(deathLifeScatter==null){
        Bitmap source=image("life");
        if(source==null||source.getWidth()!=OriginalDeathLifeLayout.SPRITE_W
            ||source.getHeight()!=OriginalDeathLifeLayout.SPRITE_H)return;
        deathLifeSource=new int[OriginalDeathLifeLayout.SPRITE_W*OriginalDeathLifeLayout.SPRITE_H];
        source.getPixels(deathLifeSource,0,source.getWidth(),0,0,source.getWidth(),source.getHeight());
        deathLifeLayer=new int[240*320];
        deathLifeScatter=Bitmap.createBitmap(240,320,Bitmap.Config.ARGB_8888);
      }
      if(tick!=deathLifeScatterTick){
        OriginalDeathLifePixels.scatterArgb(deathLifeSource,deathLifeLayer,240,320,tick);
        deathLifeScatter.setPixels(deathLifeLayer,0,240,0,0,240,320);
        deathLifeScatterTick=tick;
      }
      paint.setColor(Color.WHITE);
      paint.setFilterBitmap(false);
      paint.setXfermode(null);
      dst.set(x,y,x+w,y+h);
      c.drawBitmap(deathLifeScatter,null,dst,paint);
    }

    final android.graphics.LightingColorFilter[] openingShades = new android.graphics.LightingColorFilter[16];

    private void openingSprite(Canvas c,String id,int frame,int frames,float x,float y,
        float w,float h,int shade){
      if(shade<0)return;
      if(shade<15){
        if(openingShades[shade]==null)
          openingShades[shade]=new android.graphics.LightingColorFilter(shade*0x111111,0);
        paint.setColorFilter(openingShades[shade]);
      }
      try{sprite(c,id,frame,frames,x,y,w,h);}
      finally{paint.setColorFilter(null);}
    }

    private void originalClock(Canvas c,int frame,float x,float y,float size,int shade){
      if(viewport==null||shade<0)return;
      // Keep source texels aligned to physical pixels. Tint is still the native
      // opening shade; frame index and the 22×22 source never change.
      float extent=OriginalClockPlacement.extentPx(size*viewport.unit);
      float used=extent/viewport.unit;
      float sx=(OriginalClockPlacement.snapPx(viewport.left+x*viewport.unit,size*viewport.unit,extent)-viewport.left)/viewport.unit;
      float sy=(OriginalClockPlacement.snapPx(viewport.top+y*viewport.unit,size*viewport.unit,extent)-viewport.top)/viewport.unit;
      boolean aa=paint.isAntiAlias();paint.setAntiAlias(false);
      try{openingSprite(c,"clock",Math.max(0,Math.min(8,frame)),9,sx,sy,used,used,shade);}
      finally{paint.setAntiAlias(aa);}
    }

    private OpeningHudPlacement cachedOpeningPlacement;
    private OpeningHudPlacement openingPlacement(){
      if(cachedOpeningPlacement==null||cachedOpeningPlacement.width!=W||cachedOpeningPlacement.height!=H)
        cachedOpeningPlacement=new OpeningHudPlacement(W,H);
      return cachedOpeningPlacement;
    }

    private void drawOpeningOverlay(Canvas c) {
      if(game.bonus || game.training || game.ending)return;
      OriginalIntro intro=game.runtimeCamera.chain.intro;
      int phase=intro.phase(), tick=intro.counter();
      int title=OriginalOpeningOverlay.titleShade(phase,tick);
      int guide=OriginalOpeningOverlay.hintShade(phase,tick);
      int seconds=OriginalOpeningOverlay.secondsShade(phase,tick);
      OpeningHudPlacement p=openingPlacement();
      if(OriginalOpeningOverlay.evolverVisible(phase,tick)){
        float x=p.barX,y=p.barY(phase,tick);
        openingSprite(c,"evolver_bar-empty",0,1,x,y,p.barWidth(),p.barHeight(),15);
        if(OriginalOpeningOverlay.evolverFull(phase,tick))
          openingSprite(c,"evolver_bar-full",0,1,x,y,p.barWidth(),p.barHeight(),15);
      }
      if(OriginalOpeningOverlay.clockVisible(phase,tick)){
        int shade=phase==1?seconds:15;
        originalClock(c,OriginalOpeningOverlay.displayClockFrame(phase,tick),
            p.clockX(phase,tick),p.clockY(phase,tick),p.clockSize(),shade);
      }
      c.save();
      c.translate(p.originalLeft,p.originalTop);
      c.scale(p.scale,p.scale);
      c.clipRect(0,0,240,320);
      try {
        if(title>=0){
          String name=t(game.nameId);
          openingLabel(c,t(OriginalOpeningOverlay.TITLE).replace("%U",Integer.toString(chapter)),
              OpeningTextSlots.TITLE,title);
          if(!name.isEmpty())openingLabel(c,"\""+name+"\"",OpeningTextSlots.NAME,title);
        }
        if(guide>=0){
          openingLabel(c,t(OriginalOpeningOverlay.HINT1),OpeningTextSlots.HINT1,guide);
          openingLabel(c,t(OriginalOpeningOverlay.HINT2),OpeningTextSlots.HINT2,guide);
        }
        if(seconds>=0){
          int value=OriginalOpeningOverlay.displaySeconds(phase,tick,game.limit);
          for(int n=2;n>=0;n--){
            hudVectors.digit(c,value%10,102+n*15,OpeningTextSlots.DIGITS_TOP,15,OpeningTextSlots.DIGITS_HEIGHT,0,seconds);
            value/=10;
          }
          openingLabel(c,t(OriginalOpeningOverlay.SECONDS),OpeningTextSlots.SECONDS,seconds);
        }
      }finally{c.restore();}
    }

    private final android.graphics.Rect openingInk=new android.graphics.Rect();
    private void openingLabel(Canvas c,String value,int slot,int shade) {
      if(value.isEmpty())return;
      paint.setStyle(Paint.Style.FILL);
      paint.setColor(0xff000000|shade*0x111111);
      paint.setTextAlign(Paint.Align.LEFT);
      paint.setTypeface(bold);
      paint.setTextSize(OpeningTextSlots.nominal(slot));
      // Fit actual ink, not baseline/advance alone: fallback CJK glyphs may
      // protrude above the baseline and differ from the primary font metrics.
      for(int attempt=0;attempt<3;attempt++){
        paint.getTextBounds(value,0,value.length(),openingInk);
        float fit=OpeningTextSlots.fit(slot,openingInk.width(),openingInk.height(),
            paint.measureText(value));
        if(fit>=1)break;
        paint.setTextSize(paint.getTextSize()*fit*.97f);
      }
      paint.getTextBounds(value,0,value.length(),openingInk);
      float width=paint.measureText(value);
      if(OpeningTextSlots.fit(slot,openingInk.width(),openingInk.height(),width)<1)return;
      float x=OpeningTextSlots.x(openingInk.left,openingInk.right);
      float y=OpeningTextSlots.baseline(slot,openingInk.top,openingInk.bottom);
      c.drawText(value,x,y,paint);
    }

    float shadeHeight=-1;
    LinearGradient cachedStatusShade;
    private LinearGradient bottomStatusShade(float height){
      if(height!=shadeHeight||cachedStatusShade==null){
        cachedStatusShade=new LinearGradient(0,height-108,0,height,0x00000816,0xbe000816,Shader.TileMode.CLAMP);
        shadeHeight=height;
      }
      return cachedStatusShade;
    }

    private final Paint insetScrimPaint=new Paint();
    private LinearGradient insetScrimGradient;
    private float insetScrimTop=-1,insetScrimBottom=-1;
    private GameViewport insetScrimViewport;
    private StatusScrimCoverage insetScrimCoverage;
    private void drawStatusScrimBeyondSafe(Canvas c){
      if(insetScrimViewport!=viewport){
        insetScrimViewport=viewport;
        insetScrimCoverage=new StatusScrimCoverage(viewport);
      }
      StatusScrimCoverage r=insetScrimCoverage;
      if(!r.hasExtension())return;
      if(r.top!=insetScrimTop||r.bottom!=insetScrimBottom){
        insetScrimTop=r.top;insetScrimBottom=r.bottom;
        insetScrimGradient=new LinearGradient(0,r.top,0,r.bottom,0x00000816,0xbe000816,Shader.TileMode.CLAMP);
      }
      insetScrimPaint.setShader(insetScrimGradient);
      // Only areas the safe HUD clip excludes. Draw the bottom strip once, so
      // corner overlap cannot darken twice and the live HUD is unchanged.
      if(r.left>0)c.drawRect(0,r.top,r.left,r.bottom,insetScrimPaint);
      if(r.right<r.width)c.drawRect(r.right,r.top,r.width,r.bottom,insetScrimPaint);
      if(r.bottom<r.height)c.drawRect(0,r.bottom,r.width,r.height,insetScrimPaint);
    }

    void play(Canvas c) {
      if (game.hitTint > 0) rect(c,0,0,W,H,0,((int)(69*VisualMotion.clamp(game.hitTint*60/8))<<24)|0xff1414);
      float top=H-108;
      // Keep the world visible beneath the bottom status, without a hard panel edge.
      paint.setColor(Color.WHITE);
      paint.setShader(bottomStatusShade(H));
      c.drawRect(0,top,W,H,paint);
      paint.setShader(null);
      text(c, (game.bonus ? t(206) : t(216)) + " " + pad(chapter), 37, top+31, 14, white, 65);
      drawPlayPause(c);
      OpeningHudPlacement p=openingPlacement();
      float barY=p.playBarY,barW=p.barWidth(),barH=p.barHeight();
      PlayScorePlacement score=new PlayScorePlacement(W,barY+barH);
      numbers(c, game.score, score.digitsX, score.top, 7, PlayScorePlacement.DIGIT_W);
      hudVectors.multiplier(c, game.multi, score.multiX-PlayScorePlacement.MULTI_W*.5f,
          score.top, PlayScorePlacement.MULTI_W, cyan);
      sprite(c, "evolver_bar-empty", 0, 1, p.barX, barY, barW, barH);
      float f =
          game.bonus ? game.time / game.limit : max(0, 1 - game.progress / (float) game.target);
      if(f>0){c.save();c.clipRect(p.barX,barY,p.barX+barW*VisualMotion.clamp(f),barY+barH);
        sprite(c,"evolver_bar-full",0,1,p.barX,barY,barW,barH);c.restore();}
      sprite(c, "life", 0, 1, 104, top+64, 37,12);
      text(c, "×" + game.lives, 154, top+71, 13, white, 25);
      text(c, "NOKIA".substring(0, game.nokia), W - 124, top+71, 12, cyan, 47);
      if (game.letters != 0)
        for (int j = 0; j < 6; j++)
          text(
              c,
              "SNAKES".substring(j, j + 1),
              W - 88 + j * 10,
              top+71,
              11,
              (game.letters & (1 << j)) != 0 ? cyan : 0xff58617c,
              10);
      hudVectors.remainingLabel(c,(int)ceil(game.time),p.playClockX+p.clockSize()+2,
          p.playClockY+p.clockSize()*.5f,46,game.time<10?0xffff7451:white);
      originalClock(c,min(8,(int)(9*(1-game.time/game.limit))),
          p.playClockX,p.playClockY,p.clockSize(),15);
      if(game.wait){
        float y=H*.48f;
        rect(c,C-146,y-28,292,58,12,0xb0091625);
        label(c,pad(chapter)+"    "+t(game.nameId),y-5,19,white);
        label(c,tr("点此出发 · 中段左右转向","Tap here to start · Touch a side to steer"),y+17,12,cyan);
        bind(C-100,y-28,200,58,()->{});
        playBindings.set(playBindings.size()-1,TouchControls.Action.START);
      }
      sprite(c,"health_normal",max(0,min(64,game.units)),65,106,top+86,77,16);
      sprite(c,"boost",min(51,(int)(game.fuel*.51f)),52,W-91,top+85,77,20);
      text(c,tr("视角","CAM")+" "+(camera==0?"AUTO":camera),W-119,top+96,11,muted,57);
      if(game.power!=0) sprite(c,game.power==1?"shield":game.power==2?"tunnel":"tele",
          ((int)(game.visualClock*10))%12,12,W-166,top+85,18,18);
      if (game.shield > 0) label(c, t(385) + "  " + (int) ceil(game.shield), top-13, 16, cyan);
      if (game.toast > 0 && game.shield == 0) {
        float alpha=VisualMotion.noticeAlpha(game.toast);
        label(c,t(game.notice),top-17-5*(1-alpha),18,((int)(255*alpha)<<24)|(white&0xffffff));
      }
      drawNativeDeathLives(c);
    }

    private final Paint menuBackdropPaint=new Paint();
    private GameViewport menuBackdropViewport;
    private LinearGradient menuHeaderShade;
    private float menuHeaderBottom;
    void drawMenuHeaderShade(Canvas c) {
      // Screen decoration, not content: the map is rendered on the full
      // surface, so neither shade may stop at a gesture/cutout safe inset.

      if(menuBackdropViewport!=viewport){
        menuBackdropViewport=viewport;
        menuHeaderBottom=MenuBackdrop.headerFadeEnd(viewport);
        menuHeaderShade=new LinearGradient(0,viewport.top,0,menuHeaderBottom,
            Color.BLACK,Color.TRANSPARENT,Shader.TileMode.CLAMP);
        menuBackdropPaint.setShader(menuHeaderShade);
      }
      c.drawRect(0,0,viewport.pixelWidth,menuHeaderBottom,menuBackdropPaint);
    }

    void menuUI(Canvas c) {
      boolean cont = prefs.contains("at");
      float y = H * MenuBackdrop.HEADER_FRACTION;
      sprite(
          c,
          prefs.getBoolean("master", false) ? "mastlogo" : "mainlogo",
          0,
          1,
          C - 144,
          y - 143,
          288,
          112);
      if (cont) {
        row(
            c,
            t(68) + "   ·   " + t(216) + " " + prefs.getInt("chapter", 1),
            y,
            true,
            () -> begin(prefs.getInt("at", 0), true, false));
        y += 49;
      }
      row(c, cont ? t(60) : t(59), y, !cont, () -> begin(0, false, false));
      row(c, t(195), y + 49, false, () -> choose(selection));
      row(
          c,
          t(119),
          y + 98,
          false,
          () -> {
            screen = HELP;
            page = 0;
            returnTo = MENU;
          });
      row(c, t(63), y + 147, false, () -> screen = HIGH);
      row(
          c,
          t(62),
          y + 196,
          false,
          () -> {
            screen = OPTIONS;
            returnTo = MENU;
          });
      button(
          c,
          t(219),
          C - 122,
          y + 245,
          118,
          39,
          false,
          () -> {
            page = 0;
            screen = CREDITS;
          });
      button(c, t(64), C + 4, y + 245, 118, 39, false, Main.this::finish);
      label(c, "© 2006 Nokia   ·   IOMO Studio", H - 25, 11, muted);
    }

    void pager(Canvas c, int pages) {
      float y = H - 137;
      button(c, "‹", C - 122, y, 65, 42, false, () -> page = (page + pages - 1) % pages);
      button(c, "›", C + 57, y, 65, 42, false, () -> page = (page + 1) % pages);
      label(c, (page + 1) + " / " + pages, y + 21, 15, cyan);
      back(c);
    }

    private void drawPlayPause(Canvas c) {
      control(c, "Ⅱ", GameViewport.pauseLeft(W), GameViewport.pauseTop(H),
          GameViewport.PAUSE_WIDTH, GameViewport.PAUSE_HEIGHT, false, TouchControls.Action.PAUSE);
    }

    void drawCompletionOverlay(Canvas c) {
      drawPlayPause(c);
      OrdinaryCompletionSequence s=game.completionScene;
      // The original score overlays start in state6 phase3 (2e730).
      // Fixed Android text placement is a display adapter, not native projection.
      if(s.phase==3) {
        label(c,t(211),H*.40f,26,white);
        label(c,Integer.toString(s.scoreBeforeTimeBonus),H*.46f,22,white);
      } else if(s.phase==4) {
        label(c,t(211),H*.40f,26,white);
        // 2ead8..2ed44: draw the real nine-frame clock asset and
        // transfer time to display-only score. Android fixed text layout is retained.
        OpeningHudPlacement p=openingPlacement();
        float clockX=p.originalLeft+s.clockX()*p.scale,clockY=p.originalTop+s.clockY()*p.scale;
        originalClock(c,s.clockFrame(),clockX,clockY,p.clockSize(),15);
        int seconds=s.displaySeconds(),converted=s.displayScore()-s.scoreBeforeTimeBonus;
        if(s.transferQ()>=16)
          hudVectors.remainingLabel(c,seconds,clockX+p.clockSize()+2,clockY+p.clockSize()*.5f,46,white);
        label(c,t(213)+"  +"+converted,H*.46f,20,muted);
        label(c,Integer.toString(s.displayScore()),H*.51f,20,white);
      } else if(s.phase==5) {
        label(c,t(214)+"  "+s.totalScore,H*.44f,24,white);
      }
    }

    void panels(Canvas c) {
      float y = H * .29f;
      switch (screen) {
        case MENU:
          menuUI(c);
          break;
        case INTRO:
          rect(c, 0, 0, W, 215, 0, 0xdd000611);
          label(c, t(119), 39, 19, cyan);
          list(c, game.hint, game.hint + 6, 73, 15, 20);
          row(c, t(68), H - 90, true, () -> open(index + 1));
          break;
        case SELECT:
          header(c, t(195));
          label(
              c,
              (game.bonus ? t(206) : t(216)) + "  " + pad(chapter) + "    " + t(game.nameId),
              H * .255f,
              19,
              white);
          label(
              c,
              game.n
                  + " × "
                  + game.n
                  + "    /    "
                  + (game.dirs == 6 ? tr("六边形", "HEX") : tr("方格", "SQUARE")),
              H * .31f,
              14,
              cyan);
          button(c, "‹", C - 153, H - 142, 53, 47, false, () -> choose(selection - 1));
          button(
              c,
              t(59),
              C - 93,
              H - 142,
              186,
              47,
              true,
              () -> begin(levels.get(selection), false, true));
          button(c, "›", C + 100, H - 142, 53, 47, false, () -> choose(selection + 1));
          back(c);
          break;
        case PAUSE:
          header(c, t(111));
          row(c, t(112), y, true, () -> { screen = PLAY; syncWorldClock(); });
          row(
              c,
              t(119),
              y + 50,
              false,
              () -> {
                page = 0;
                screen = HELP;
                returnTo = PAUSE;
              });
          row(
              c,
              t(62),
              y + 100,
              false,
              () -> {
                screen = OPTIONS;
                returnTo = PAUSE;
              });
          row(c, t(114), y + 150, false, Main.this::menu);
          break;
        case COMPLETE:
        case OVER:
          header(c, t(screen == OVER ? 115 : game.bonus ? 212 : 211));
          label(c, t(game.nameId), y, 21, cyan);
          if (screen == COMPLETE)
            label(c, t(213) + "    +" + (int) ceil(game.time) * 10, y + 44, 18, muted);
          label(c, t(214) + "    " + game.score, y + 86, 22, white);
          row(
              c,
              screen == COMPLETE ? (practice ? t(195) : t(68)) : tr("重试", "Retry"),
              H - 143,
              true,
              () -> {
                if (screen == COMPLETE) next();
                else open(index);
              });
          row(c, t(118), H - 85, false, Main.this::menu);
          break;
        case END:
          sprite(c, "mastlogo", 0, 1, C - 130, 50, 260, 100);
          list(c, 231, 238, y + 22, 17, 26);
          row(c, t(118), H - 86, true, Main.this::menu);
          break;
        case OPTIONS:
          header(c, t(62));
          row(
              c,
              t(74) + "    " + langName(language),
              y,
              false,
              () -> {
                page = 0;
                screen = LANG;
              });
          row(
              c,
              t(92) + "    " + (sfx ? "ON" : "OFF"),
              y + 50,
              false,
              () -> {
                sfx = !sfx;
                prefs.edit().putBoolean("fx", sfx).apply();
              });
          row(
              c,
              t(93) + "    " + (music ? "ON" : "OFF"),
              y + 100,
              false,
              () -> {
                music = !music;
                prefs.edit().putBoolean("music", music).apply();
                tune(track);
              });
          row(
              c,
              t(94) + "    " + volume + " / 10",
              y + 150,
              false,
              () -> {
                volume = (volume + 1) % 11;
                prefs.edit().putInt("vol", volume).apply();
                tune(track);
              });
          row(c, tr("视角", "Camera") + "     " + (camera==0?"AUTO":Integer.toString(camera)), y + 200, false, Main.this::camera);
          back(c);
          break;
        case LANG:
          header(c, t(74));
          for (int i = 0; i < 6 && page * 6 + i < languages.length; i++) {
            String key = languages[page * 6 + i];
            row(
                c,
                langName(key),
                H * .23f + i * 46,
                language.equals(key),
                () -> {
                  language = key;
                  strings = read("lang/" + language);
                  prefs.edit().putString("language", language).apply();
                  screen = OPTIONS;
                });
          }
          pager(c, (languages.length + 5) / 6);
          break;
        case HIGH:
          header(c, t(63));
          for (int i = 0; i < 5; i++) {
            int s = prefs.getInt("top" + i, 0);
            label(
                c,
                pad(i + 1)
                    + "       "
                    + (s == 0 ? "—" : t(216) + " " + pad(prefs.getInt("lv" + i, 0)))
                    + "       "
                    + s,
                y + i * 50,
                19,
                i == 0 ? cyan : white);
          }
          back(c);
          break;
        case HELP:
          header(c, t(119));
          if (page == 0) {
            String[] how =
                chinese()
                    ? new String[] {
                      "中部点左右转向；待命点中间出发",
                      "下部左右按住减速／加速，点中间用道具",
                      "上部左右按住查看，点上中切换视角",
                      "六边格：中部按住中央，另一指点左右急转",
                      "沿白色通道连续前进获得倍数",
                      "清空蓝条即可晋级，倒计时影响奖励",
                      "自动保存至当前关卡起点"
                    }
                    : new String[] {
                      "Middle: tap left/right to steer; starts after the opening",
                      "Lower: hold left/right to slow/boost; tap center for power",
                      "Upper: hold sides to look; tap center to change view",
                      "Hex: hold middle center and tap a side to turn sharply",
                      "Pause with the II control; Back resumes from pause",
                      "Follow white paths to raise your multiplier",
                      "Progress saves at each level start"
                    };
            for (int i = 0; i < how.length; i++) label(c, how[i], y + i * 30, 15, white);
          } else if (page <= 5) list(c, 121 + (page - 1) * 10, 129 + (page - 1) * 10, y, 16, 25);
          else list(c, 242 + (page - 6) * 7, 248 + (page - 6) * 7, y, 16, 27);
          pager(c, 21);
          break;
        case CREDITS:
          header(c, t(219));
          if (page == 0) list(c, 397, 409, H * .245f, 14, 21);
          else list(c, 12 + (page - 1) * 10, 21 + (page - 1) * 10, H * .25f, 16, 26);
          pager(c, 5);
          break;
      }
    }

    String langName(String key) {
      int num = Integer.parseInt(key);
      if (num == 31) return "简体中文";
      if (num == 29 || num == 30) return "繁體中文 " + key;
      if (num == 1) return "English";
      return num + 410 < english.length ? english[num + 410] : "S60 · " + key;
    }

    protected void onDraw(Canvas c) {
      synchronized (Main.this) {
        long now = System.nanoTime();
        float dt = last == 0 ? 0 : min(.09f, (now - last) * 1e-9f);
        last = now;
        if(viewport==null||viewport.pixelWidth!=getWidth()||viewport.pixelHeight!=getHeight()){
          if(viewport!=null)clearInput();
          viewport=GameViewport.create(getWidth(),getHeight(),safeLeft,safeTop,safeRight,safeBottom);
        }
        if(viewport==null)return;
        unit=viewport.unit;
        W=viewport.width;
        H=viewport.height;
        C=W/2;
        if (screen == PLAY) {
          if(renderProbe) {
            // Freeze at the requested deterministic frame for screenshot audit.
          } else if(game.completionActive() || game.runtimeCamera!=null && game.runtimeCamera.opening()) {
            // These camera phases use fixed world callbacks, never render-frame time.
            game.visualClock+=dt;
          } else {
            game.advanceVisual(dt);
            if(game.runtimeCamera!=null)game.runtimeCamera.update(game,dt,camera,presentationElapsed(game)>=0);
          }
          if (game.over) {
            clearInput();
            screen = OVER;
            record();
            tune("game_end_1");
          }
          if (game.done&&!game.completionActive()) {
            clearInput();
            screen = COMPLETE;
          }
        } else if (!renderProbe && (screen == MENU || screen == INTRO || screen == SELECT)) {
          game.clock += dt;
          game.visualClock += dt;
          if (screen == INTRO) {
            for (Game.Rule r : game.rules)
              if (r.on && r.mode == 't' && game.clock >= r.deadline) game.fire(r, 0);
          }
        }
        // The state above chooses the page, and the physical surface shade
        // isn't part of the safe-area text, buttons or input geometry.
        if(screen==PLAY) {
          if(game!=null&&!game.done&&!game.over
             &&(game.runtimeCamera==null||!game.runtimeCamera.opening()))
            drawStatusScrimBeyondSafe(c);
        }else{
          c.drawColor(MenuBackdrop.panelTint(screen==MENU,screen==INTRO||screen==SELECT));
          if(screen==MENU)drawMenuHeaderShade(c);
        }
        c.translate(viewport.left,viewport.top);
        c.scale(unit,unit);
        c.clipRect(0,0,W,H);
        bounds.clear();
        actions.clear();
        playBindings.clear();
        layoutScreen=screen;
        if (screen == PLAY) {
          if(game.completionActive())drawCompletionOverlay(c);
          else if(game.runtimeCamera!=null && game.runtimeCamera.opening())drawOpeningOverlay(c);
          else{
            play(c);
            probePoints();
            if(multiTouchProbe!=0&&game.wait&&!renderProbe){
              int scenario=multiTouchProbe;
              multiTouchProbe=0;
              Game target=game;
              post(()->TouchProbe.exercise(Main.this,target,scenario));
            }
          }
        }
        else panels(c);
        syncWorldClock();
        gl.requestRender();
        if (running) {
          if (screen == PLAY || screen == MENU || screen == INTRO || screen == SELECT) postInvalidateOnAnimation();
        }
      }
    }

    public boolean onTouchEvent(MotionEvent e) {
      synchronized (Main.this) {
        int kind=e.getActionMasked();
        if(kind==MotionEvent.ACTION_CANCEL){
          // Cancel only the touchscreen stream. Physical keys are separate owners.
          TouchControls.Action oldSpeed=controls.speed(),oldLook=controls.look();
          controls.releaseTouch();
          menuTouches.clear();playTouches.clear();
          if(game!=null){game.completionInput.cancelTouches();game.cancelTouchTurns();applyHolds(oldSpeed,oldLook);}
          invalidate();return true;
        }
        int i=e.getActionIndex(),id=e.getPointerId(i);
        if(viewport==null) return true;
        float x=viewport.x(e.getX(i)),y=viewport.y(e.getY(i));
        if(kind==MotionEvent.ACTION_DOWN||kind==MotionEvent.ACTION_POINTER_DOWN){
          if (layoutScreen!=screen&&screen!=PLAY){
            probeRoute("stale-layout",id,null,x,y);
            return true;
          }
          for(int j=layoutScreen==screen?bounds.size()-1:-1;j>=0;j--){
            RectF rect=bounds.get(j);
            if(!rect.contains(x,y))continue;
            if(screen==PLAY){
              TouchControls.Action action=playBindings.get(j);
              probeRoute("down-control",id,action,x,y);
              if(action!=null)startPlayTouch(id,action,x,y,e.getEventTime());
            }else if(kind==MotionEvent.ACTION_DOWN){
              keyFocus=false;
              menuTouches.put(id,new MenuTouch(rect,screen,actions.get(j)));
            }
            invalidate();return true;
          }
          if(screen==PLAY){
            TouchControls.Action action=TouchControls.gesture(x,y,W,H,H-108,game.dirs,game.wait);
            probeRoute("down-playfield",id,action,x,y);
            if(action!=null)startPlayTouch(id,action,x,y,e.getEventTime());
          }
        }else if(kind==MotionEvent.ACTION_MOVE){
          for(int j=0;j<e.getPointerCount();j++){
            PlayTouch touch=playTouches.get(e.getPointerId(j));
            if(touch!=null)touch.track(viewport.x(e.getX(j)),viewport.y(e.getY(j)));
          }
        }else if(kind==MotionEvent.ACTION_UP||kind==MotionEvent.ACTION_POINTER_UP){
          releaseInput(id);
          PlayTouch touch=playTouches.remove(id);
          probeRoute("up",id,touch==null?null:touch.action,x,y);
          if(touch!=null&&screen==PLAY&&touch.target==game){
            touch.track(x,y);
            if(touch.tapTurn!=null){
              boolean inside=x>=0&&x<W&&y>=0&&y<Math.min(H,H-108);
              if(TouchControls.shortSideRelease(e.getEventTime()-touch.downMs,touch.dragged,touch.heldStarted,inside))
                playPress(id,touch.tapTurn);
            }else if(!TouchControls.delayedSideHold(touch.action)&&!touch.dragged)playPress(id,touch.action);
          }
          // One-shot actions may be dispatched on UP, after the earlier releaseInput.
          // Close only the observational owner here; gameplay gesture state is unchanged.
          if(game!=null)game.completionInput.release(id);
          if(playTouchStream&&screen==PLAY&&game!=null){
            if(kind==MotionEvent.ACTION_UP)game.finishTouchTurns();
            else game.finishTouchPointer(id);
          }
          MenuTouch click=menuTouches.remove(id);
          if(click!=null&&screen==click.screen&&click.bounds.contains(x,y)){
            sound("select2_1");click.action.run();performClick();
          }
        }
        invalidate();return true;
      }
    }

    @Override public boolean performClick(){return super.performClick();}
  }
}
