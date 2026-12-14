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
  boolean renderProbe;
  String probeName="";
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
  final Map<String, Picture> vectorFrames = new HashMap<>();
  Game game;
  GLSurfaceView gl;
  Hud hud;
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

  Picture vectorFrame(String key, int frame) {
    String asset=key+"/"+String.format(Locale.ROOT,"%02d.svg",frame);
    Picture picture=vectorFrames.get(asset);
    if(picture!=null)return picture;
    try {
      com.caverock.androidsvg.SVG svg=com.caverock.androidsvg.SVG.getFromAsset(getAssets(),asset);
      picture=svg.renderToPicture();
      if(picture.getWidth()<=0||picture.getHeight()<=0)throw new IllegalStateException("Empty vector: "+asset);
      vectorFrames.put(asset,picture);
      return picture;
    } catch(IOException | com.caverock.androidsvg.SVGParseException ex){
      throw new IllegalStateException("Missing or invalid vector: "+asset,ex);
    }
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

  public void onWindowFocusChanged(boolean focus) {
    super.onWindowFocusChanged(focus);
    if (focus) immersive();
  }

  public void onCreate(Bundle state) {
    super.onCreate(state);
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
    root.addView(gl);
    root.addView(hud);
    setContentView(root);
    applyRenderProbe(getIntent());
  }

  // Debug-only probes share a single Activity and EGL surface. Cold restarts
  // between screenshots can invalidate emulator compositor color buffers.
  @Override protected void onNewIntent(Intent intent){
    super.onNewIntent(intent);
    setIntent(intent);
    applyRenderProbe(intent);
  }

  private synchronized void applyRenderProbe(Intent intent){
    if((getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)==0)return;
    String probe=intent.getStringExtra("probe_level");
    if(probe==null)return;
    for(int i=0;i<order.length;i++){
      if(!order[i].equals(probe)||probe.startsWith("intro")||probe.equals("level-37"))continue;
      camera=Math.max(0,Math.min(4,intent.getIntExtra("probe_camera",0)));
      int ticks=intent.getIntExtra("probe_ticks",-1);
      probeName=intent.getStringExtra("probe_name");
      if(probeName==null)probeName=probe;
      practice=true;stageScore=0;stageLives=3;stageLetters=stageNokia=0;
      renderProbe=false;
      open(i);
      if(ticks>=0&&game.runtimeCamera!=null)
        for(int k=0;k<Math.min(133,ticks);k++)game.runtimeCamera.update(game,1.001f/Game.HZ,camera);
      renderProbe=ticks>=0;
      hud.invalidate();
      gl.requestRender();
      break;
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
      if (screen == PLAY) pauseGame();
    }
    tune(track);
    gl.onPause();
    super.onPause();
  }

  protected void onDestroy() {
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
    index = i;
    String name = order[i];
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
    game.brake = game.boost = false;
    game.peek = 0;
    screen = PAUSE;
  }

  void camera() {
    camera = (camera + 1) % 5;
    prefs.edit().putInt("cam", camera).apply();
  }

  public synchronized void onBackPressed() {
    hud.invalidate();
    if (screen == PLAY) pauseGame();
    else if (screen == MENU) finish();
    else if (screen == PAUSE) screen = PLAY;
    else if (screen == LANG) screen = OPTIONS;
    else if (screen == OPTIONS || screen == HELP) screen = returnTo;
    else menu();
  }

  public synchronized boolean onKeyDown(int k, KeyEvent e) {
    hud.invalidate();
    if (screen == PLAY) {
      int dir =
          k == 21 || k == KeyEvent.KEYCODE_A ? -1 : k == 22 || k == KeyEvent.KEYCODE_D ? 1 : 0;
      if (dir != 0) {
        if (e.getRepeatCount() == 0)
          game.turn(dir * (e.isShiftPressed() && game.dirs == 6 ? 2 : 1));
        return true;
      }
      if (k == 19 || k == 20) {
        game.wait = false;
        game.boost = k == 19;
        game.brake = k == 20;
        return true;
      }
      if (k == 23 || k == 62) {
        game.wait = false;
        game.use();
        return true;
      }
      if (k == KeyEvent.KEYCODE_C) {
        camera();
        return true;
      }
      if (k == KeyEvent.KEYCODE_Q || k == KeyEvent.KEYCODE_E) {
        game.peek = k == KeyEvent.KEYCODE_Q ? -1.15f : 1.15f;
        return true;
      }
    }
    if (k == 66 || k == 23) {
      if (screen == MENU) begin(0, false, false);
      else if (screen == INTRO) open(index + 1);
      else if (screen == PLAY) game.wait = false;
      else if (screen == PAUSE) screen = PLAY;
      else if (screen == COMPLETE) next();
      return true;
    }
    return super.onKeyDown(k, e);
  }

  public synchronized boolean onKeyUp(int k, KeyEvent e) {
    if (k == 19) game.boost = false;
    if (k == 20) game.brake = false;
    if (k == KeyEvent.KEYCODE_Q || k == KeyEvent.KEYCODE_E) game.peek = 0;
    return super.onKeyUp(k, e);
  }

  final class Hud extends View {
    final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final RectF dst = new RectF();
    final ArrayList<RectF> bounds = new ArrayList<>();
    final ArrayList<Runnable> actions = new ArrayList<>();
    final int cyan = 0xff53edff, white = 0xfff6fbff, muted = 0xffb4cedb, dark = 0xe5081321;
    float W, H, C, unit;
    int boostId = -1, brakeId = -1, peekId = -1;
    long last;
    final Typeface bold = Typeface.create("sans-serif-medium", Typeface.BOLD);

    Hud() {
      super(Main.this);
      setFocusable(true);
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
      Picture picture=vectorFrame(key,max(0,min(total-1,i)));
      dst.set(x,y,x+w,y+h);
      c.drawPicture(picture,dst);
    }

    void bind(float x, float y, float w, float h, Runnable action) {
      bounds.add(new RectF(x, y, x + w, y + h));
      actions.add(action);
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
      rect(c, x, y, w, h, 8, primary ? cyan : 0xaf658799);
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

    void numbers(Canvas c, int n, float left, float top, int digits, float w) {
      for (int i = digits - 1; i >= 0; i--) {
        sprite(c, "bigfatnumbers", n % 10, 10, left + i * w, top, w, w * .94f);
        n /= 10;
      }
    }

    void play(Canvas c) {
      if (game.hitTint > 0) rect(c,0,0,W,H,0,((int)(69*VisualMotion.clamp(game.hitTint*60/8))<<24)|0xff1414);
      float top=H-259;
      rect(c, 0, top, W, 89, 0, 0xb0000814);
      text(c, (game.bonus ? t(206) : t(216)) + " " + pad(chapter), 37, top+31, 14, white, 65);
      numbers(c, game.score, C - 59, top+19, 7, 17);
      text(c, "×" + game.multi, W - 82, top+30, 17, cyan, 38);
      button(c, "Ⅱ", W - 51, top+10, 42, 41, false, Main.this::pauseGame);
      sprite(c, "evolver_bar-empty", 0, 1, 18, top+58, W - 36, 7);
      float f =
          game.bonus ? game.time / game.limit : max(0, 1 - game.progress / (float) game.target);
      if(f>0){c.save();c.clipRect(18,top+58,18+(W-36)*VisualMotion.clamp(f),top+65);sprite(c,"evolver_bar-full",0,1,18,top+58,W-36,7);c.restore();}
      sprite(c, "life", 0, 1, 16, top+69, 40, 13);
      text(c, "×" + game.lives, 70, top+76, 13, white, 32);
      text(c, "NOKIA".substring(0, game.nokia), 112, top+76, 12, cyan, 47);
      if (game.letters != 0)
        for (int j = 0; j < 6; j++)
          text(
              c,
              "SNAKES".substring(j, j + 1),
              C - 25 + j * 10,
              top+76,
              11,
              (game.letters & (1 << j)) != 0 ? cyan : 0xff58617c,
              10);
      text(
          c,
          ((int) ceil(game.time) / 60) + ":" + pad((int) ceil(game.time) % 60),
          W - 43,
          top+76,
          14,
          game.time < 10 ? 0xffff7451 : white,
          55);
      sprite(c, "clock", min(8, (int) (9 * (1 - game.time / game.limit))), 9, W - 89, top+67, 18, 18);
      if (game.wait) {
        rect(c, C - 146, (H-154), 292, 101, 12, 0xe2091625);
        label(c, pad(chapter) + "    " + t(game.nameId), (H-154) + 27, 22, white);
        label(
            c,
            tr("点左右半屏转向，长按加速或减速", "Tap sides to turn · Hold + / − for speed"),
            (H-154) + 55,
            13,
            muted);
        label(
            c,
            (game.bonus ? "" : game.target + tr(" 分  ·  ", " PTS  ·  "))
                + tr("轻触出发", "TAP TO START"),
            (H-154) + 80,
            15,
            cyan);
        bind(C-146,H-154,292,101,()->{game.wait=false;last=0;});
        return;
      }
      float y = H - 150;
      rect(c, 0, y - 20, W, 170, 0, 0x93000914);
      sprite(c, "health_normal", max(0, min(64, game.units)), 65, 16, y - 11, 96, 20);
      sprite(c, "boost", min(51, (int) (game.fuel * .51f)), 52, W - 111, y - 19, 96, 29);
      button(
          c,
          tr("视角", "CAM") + " " + (camera==0?"AUTO":Integer.toString(camera)),
          C - 36,
          y - 15,
          72,
          33,
          false,
          Main.this::camera);
      if (game.dirs == 6) {
        button(c, "«", 14, y + 20, 70, 41, false, () -> game.turn(-2));
        button(c, "»", W - 84, y + 20, 70, 41, false, () -> game.turn(2));
      }
      button(c, "◀", 14, y + 68, 80, 61, false, () -> game.turn(-1));
      button(c, "▶", W - 94, y + 68, 80, 61, false, () -> game.turn(1));
      button(c, tr("减速", "−"), C - 76, y + 78, 70, 49, game.brake, () -> {});
      button(c, tr("加速", "+"), C + 6, y + 78, 70, 49, game.boost, () -> {});
      if (game.power != 0) {
        button(
            c,
            t(game.power == 1 ? 385 : game.power == 2 ? 387 : 388),
            C - 65,
            y + 26,
            130,
            42,
            true,
            () -> game.use());
        sprite(
            c,
            game.power == 1 ? "shield" : game.power == 2 ? "tunnel" : "tele",
            ((int) (game.visualClock * 10)) % 12,
            12,
            C - 59,
            y + 37,
            18,
            18);
      }
      if (game.shield > 0) label(c, t(385) + "  " + (int) ceil(game.shield), top-13, 16, cyan);
      if (game.toast > 0 && game.shield == 0) {
        float alpha=VisualMotion.noticeAlpha(game.toast);
        label(c,t(game.notice),top-17-5*(1-alpha),18,((int)(255*alpha)<<24)|(white&0xffffff));
      }
    }

    void menuUI(Canvas c) {
      boolean cont = prefs.contains("at");
      float y = H * .325f;
      paint.setShader(
          new LinearGradient(0, 0, 0, y + 8, 0xff000000, 0x00000000, Shader.TileMode.CLAMP));
      c.drawRect(0, 0, W, y + 8, paint);
      paint.setShader(null);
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

    void panels(Canvas c) {
      float y = H * .29f;
      switch (screen) {
        case MENU:
          menuUI(c);
          break;
        case INTRO:
          rect(c, 0, 0, W, PresentationMath.previewTop(), 0, 0xff000611);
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
          row(c, t(112), y, true, () -> screen = PLAY);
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
                      "轻触屏幕左半边或右半边转向",
                      "长按加速或减速，双箭头可急转",
                      "点击视角可切换三种镜头",
                      "收集道具后，点中央按钮使用",
                      "沿白色通道连续前进获得倍数",
                      "清空蓝条即可晋级，倒计时影响奖励",
                      "自动保存至当前关卡起点"
                    }
                    : new String[] {
                      "Tap left or right to steer",
                      "Hold + or − to control speed",
                      "Use « or » for a sharp hex turn",
                      "Tap CAM to change the view",
                      "Tap a stored power to use it",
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
        unit = min(getWidth() / 360f, getHeight() / 610f);
        W = getWidth() / unit;
        H = getHeight() / unit;
        C = W / 2;
        c.scale(unit, unit);
        bounds.clear();
        actions.clear();
        if (screen == PLAY) {
          if(renderProbe) {
            // Freeze at the requested deterministic frame for screenshot audit.
          } else if(game.runtimeCamera!=null && game.runtimeCamera.opening()) {
            game.visualClock+=dt;
            game.runtimeCamera.update(game,dt,camera);
          } else {
            game.advance(dt);
            if(game.runtimeCamera!=null)game.runtimeCamera.update(game,dt,camera);
          }
          if (game.over) {
            screen = OVER;
            record();
            tune("game_end_1");
          }
          if (game.done) {
            screen = COMPLETE;
          }
        } else if (screen == MENU || screen == INTRO || screen == SELECT) {
          game.clock += dt;
          game.visualClock += dt;
          if (screen == INTRO) {
            for (Game.Rule r : game.rules)
              if (r.on && r.mode == 't' && game.clock >= r.deadline) game.fire(r, 0);
          }
        }
        if (screen == PLAY) {
          if(game.runtimeCamera==null || !game.runtimeCamera.opening())play(c);
        }
        else {
          rect(
              c,
              0,
              0,
              W,
              H,
              0,
              screen == MENU
                  ? 0x92040711
                  : screen == INTRO ? 0x00000000 : screen == SELECT ? 0x53000816 : 0xe3050c18);
          panels(c);
        }
        gl.requestRender();
        if (running) {
          if (screen == PLAY || screen == MENU || screen == INTRO || screen == SELECT) postInvalidateOnAnimation();
        }
      }
    }

    public boolean onTouchEvent(MotionEvent e) {
      synchronized (Main.this) {
        int a = e.getActionMasked(), i = e.getActionIndex(), id = e.getPointerId(i);
        float x = e.getX(i) / unit, y = e.getY(i) / unit;
        if (a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_POINTER_DOWN) {
          if (screen == PLAY) {
            if (y > H - 72 && y < H - 20 && abs(x - C) < 77) {
              game.wait = false;
              invalidate();
              if (x > C) {
                boostId = id;
                game.boost = true;
                sound("boost2_2");
              } else {
                brakeId = id;
                game.brake = true;
              }
              return true;
            }
            if (game.wait && y < H - 259) {
              game.wait = false;
              last = 0;
              invalidate();
              return true;
            }
          }
          for (int j = 0; j < bounds.size(); j++)
            if (bounds.get(j).contains(x, y)) {
              if (screen != PLAY) sound("select2_1");
              actions.get(j).run();
              bounds.clear();
              invalidate();
              return true;
            }
          if (screen == PLAY) {
            if (y < 90) {
              peekId = id;
              game.peek = x < C ? -1.12f : 1.12f;
            } else game.turn(x < C ? -1 : 1);
          }
        } else if (a == MotionEvent.ACTION_UP
            || a == MotionEvent.ACTION_POINTER_UP
            || a == MotionEvent.ACTION_CANCEL) {
          if (id == brakeId || a == 3) {
            brakeId = -1;
            game.brake = false;
          }
          if (id == boostId || a == 3) {
            boostId = -1;
            game.boost = false;
          }
          if (id == peekId || a == 3) {
            peekId = -1;
            game.peek = 0;
          }
        }
        invalidate();
        return true;
      }
    }
  }
}
