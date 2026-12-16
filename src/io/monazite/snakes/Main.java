package io.monazite.snakes;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Insets;
import android.graphics.LightingColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Picture;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.opengl.GLSurfaceView;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.DisplayCutout;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.FrameLayout;
import io.monazite.snakes.CompletionScoreAudio;
import io.monazite.snakes.Game;
import io.monazite.snakes.Main;
import io.monazite.snakes.OriginalWordHud;
import io.monazite.snakes.RuntimeCamera;
import io.monazite.snakes.TouchControls;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.function.LongSupplier;
import android.graphics.Color;
import static java.lang.Math.*;
import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLDisplay;

/* loaded from: classes.dex */
public class Main extends Activity {
    static final int COMPLETE = 8;
    static final int CREDITS = 11;
    static final int END = 10;
    static final int HELP = 6;
    static final int HIGH = 7;
    static final int INTRO = 2;
    static final int LANG = 12;
    static final int MENU = 0;
    private static final boolean NATIVE_OPENING_PREVIEW_BUILD = true;
    static final int OPTIONS = 5;
    static final int OVER = 9;
    static final int PAUSE = 3;
    static final int PLAY = 1;
    static final int SELECT = 4;
    volatile int camera;
    int chapter;
    String[] english;
    // Scene retains legacy private diagnostic readers, but shipping has no writer or entry.
    Game game;
    GLSurfaceView gl;
    Hud hud;
    int index;
    String language;
    String[] languages;
    boolean music;
    String[] order;
    int page;
    private Runnable pendingWorldTick;
    private boolean playTouchStream;
    MediaPlayer player;
    boolean practice;
    SharedPreferences prefs;
    private RuntimeCamera presentationCamera;
    private Game presentationGame;
    private long presentationWorldStamp;
    private long previousWorldNs;
    int returnTo;
    boolean running;
    Scene scene;
    volatile int screen;
    int selection;
    static final String SELECTION_REACHED_KEY="selectionReached";
    private boolean unlockedSelectPreview;
    private boolean selectFromPracticeMenu;
    private int campaignSelectAnchor=-1;
    boolean sfx;
    SoundPool sound;
    int stageLetters;
    int stageLives;
    int stageNokia;
    int stageNokiaMask;
    int stageScore;
    static final String CAMPAIGN_ELAPSED_KEY="campaignElapsedSeconds";
    private int campaignElapsedSeconds=-1;
    String[] strings;
    int volume;
    TouchVibration touchVibration;
    private PlayHaptics playHaptics;
    private final int[] hudScreenOrigin = new int[INTRO];
    private final OriginalWorldClock worldClock = new OriginalWorldClock(new LongSupplier() { // from class: io.monazite.snakes.Main$$ExternalSyntheticLambda3
        @Override // java.util.function.LongSupplier
        public final long getAsLong() {
            return System.nanoTime();
        }
    });
    private final Handler worldHandler = new Handler(Looper.getMainLooper());
    String track = "";
    ArrayList<Integer> levels = new ArrayList<>();
    Map<String, Integer> samples = new HashMap();
    Map<String, Bitmap> images = new HashMap();
    final TouchControls controls = new TouchControls();
    final String[] tracks = {"ambient_1", "ambient_extras_2", "ambient_melody_3", "ambient_melody_beat_4", "light_beat_5", "med_beat_6", "full_beat_seq_7"};
    private final PlayLoops playLoops = new PlayLoops(new PlayLoops.Output() {
        public int start(String key) {
            Integer sample = samples.get(key);
            if (sample == null) return 0;
            float gain = volume * .09f;
            return sound.play(sample, gain, gain, 1, -1, 1f);
        }
        public void stop(int stream) { sound.stop(stream); }
    });
    private final ChannelPickupAudio channelPickupAudio = new ChannelPickupAudio();
    private final CompletionScoreAudio completionScoreAudio = new CompletionScoreAudio();
    private final CompletionScoreAudio.Streams completionScoreStreams = new CompletionScoreAudio.Streams() { // from class: io.monazite.snakes.Main.1
        @Override // io.monazite.snakes.CompletionScoreAudio.Streams
        public void pause(int i) {
            Main.this.sound.pause(i);
        }

        @Override // io.monazite.snakes.CompletionScoreAudio.Streams
        public void resume(int i) {
            Main.this.sound.resume(i);
        }

        @Override // io.monazite.snakes.CompletionScoreAudio.Streams
        public void stop(int i) {
            Main.this.sound.stop(i);
        }
    };
    private final Game.Audio gameSound = new Game.Audio() { // from class: io.monazite.snakes.Main.2
        @Override // io.monazite.snakes.Game.Audio
        public void play(String str) {
            Main.this.sound(str);
        }

        @Override // io.monazite.snakes.Game.Audio
        public void stop(String str) {
            if ("ppath_collect3_1".equals(str)) {
                Main.this.stopChannelPickupSound();
            } else if ("score1_2".equals(str)) {
                Main.this.completionScoreAudio.clear(Main.this.completionScoreStreams);
            }
        }
    };

    boolean ordinaryGameplayPresentation() {
        return true; // No demo or preview launch path in this APK.
    }

    long presentationElapsed(Game game) {
        if (this.screen != PLAY || !this.running || game != this.presentationGame || game.runtimeCamera != this.presentationCamera || this.presentationWorldStamp == 0) {
            return -1L;
        }
        return Math.max(0L, System.nanoTime() - this.presentationWorldStamp);
    }

    boolean showingSisEpilogue() {
        return this.screen==END && this.game!=null && this.game.epilogue!=null;
    }

    // Keep END for all input, saving and HUD; only Scene sees a world rendering request.
    boolean epilogueMapActive() { return showingSisEpilogue() && !this.game.epilogue.finished(); }
    int sceneScreen() { return epilogueMapActive() ? PLAY : this.screen; }
    EpiloguePostlude epiloguePostlude;

    private boolean worldActive() {
        if (showingSisEpilogue()) return this.running;
        if (this.running && this.screen == PLAY && this.game != null && !this.game.over) {
            if (this.game.completionActive()) {
                return NATIVE_OPENING_PREVIEW_BUILD;
            }
            if (!this.game.done) {
                if (!this.game.wait || this.game.dying()) {
                    return NATIVE_OPENING_PREVIEW_BUILD;
                }
                if (this.game.runtimeCamera != null && this.game.runtimeCamera.opening()) {
                    return NATIVE_OPENING_PREVIEW_BUILD;
                }
            }
        }
        return false;
    }

    private void stopWorldClock() {
        if (this.pendingWorldTick != null) {
            this.worldHandler.removeCallbacks(this.pendingWorldTick);
        }
        this.pendingWorldTick = null;
        this.worldClock.pause();
        playLoops.stop();
        this.presentationWorldStamp = 0L;
        stopChannelPickupSound();
        this.completionScoreAudio.sync(this.game, false, this.completionScoreStreams);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void syncWorldClock() {
        playLoops.sync(game, running && screen == PLAY && sfx);
        if (!worldActive()) {
            if (this.pendingWorldTick != null) {
                stopWorldClock();
            }
        } else if (this.pendingWorldTick == null) {
            if (this.game.channelPickupSoundActive()) {
                sound("ppath_collect3_1");
            }
            this.completionScoreAudio.sync(this.game, (this.sfx && this.game.completionActive() && this.game.completionScene.scoreCueActive()) ? NATIVE_OPENING_PREVIEW_BUILD : false, this.completionScoreStreams);
            this.previousWorldNs = System.nanoTime();
            this.worldClock.resume();
            postWorldTick();
        }
    }

    private void postWorldTick() {
        final long jGeneration = this.worldClock.generation();
        long jDeadline = this.worldClock.deadline() - System.nanoTime();
        this.pendingWorldTick = new Runnable() { // from class: io.monazite.snakes.Main$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                Main.this.m2lambda$postWorldTick$1$iomonazitesnakesMain(jGeneration);
            }
        };
        this.worldHandler.postDelayed(this.pendingWorldTick, Math.max(1L, (jDeadline + 999999) / 1000000));
    }

    /* renamed from: lambda$postWorldTick$1$io-monazite-snakes-Main, reason: not valid java name */
    /* synthetic */ void m2lambda$postWorldTick$1$iomonazitesnakesMain(long j) {
        synchronized (this) {
            if (this.worldClock.generation() != j) {
                return;
            }
            this.pendingWorldTick = null;
            if (!worldActive()) {
                stopWorldClock();
            } else {
                if (!this.worldClock.dispatch(j, new Runnable() { // from class: io.monazite.snakes.Main$$ExternalSyntheticLambda4
                    @Override // java.lang.Runnable
                    public final void run() {
                        Main.this.m1lambda$postWorldTick$0$iomonazitesnakesMain();
                    }
                })) {
                    postWorldTick();
                }
            }
        }
    }

    /* renamed from: lambda$postWorldTick$0$io-monazite-snakes-Main, reason: not valid java name */
    /* synthetic */ void m1lambda$postWorldTick$0$iomonazitesnakesMain() {
        long jDeadline = this.worldClock.deadline() - 46874000;
        float fMin = Math.min(0.09f, (jDeadline - this.previousWorldNs) * 1.0E-9f);
        this.previousWorldNs = jDeadline;
        postWorldTick();
        tickWorldAndOpening(fMin);
        playLoops.sync(game, running && screen == PLAY && sfx);
        this.presentationWorldStamp = jDeadline;
        this.presentationGame = this.game;
        this.presentationCamera = this.game.runtimeCamera;
        if (advanceOrdinaryCampaign()) {
            syncWorldClock();
        } else if (!worldActive()) {
            stopWorldClock();
        }
        this.hud.invalidate();
    }

    private void tickWorldAndOpening(float f) {
        Game game = this.game;
        if (this.epiloguePostlude != null && showingSisEpilogue()) {
            if (this.epiloguePostlude.advance()) leaveEpiloguePostlude();
            return;
        }
        boolean zDying = game.dying();
        int livesBefore = game.lives;
        boolean z = game.done;
        OriginalRespawnTimeline originalRespawnTimeline = game.respawn;
        boolean z3 = originalRespawnTimeline != null && game.respawn.state == PAUSE;
        int i = this.camera;
        if (!z && game.recordsLiveSettlementSpeed()) game.l26CaptureSpeed(this.controls.speed());
        game.stepRound(f, i, true);
        if (hud != null) hud.expireSwipeSpeeds(game.ticks);
        if (game.over && this.screen == PLAY) {
            finishGameOver();
            return;
        }
        if (game.lives < livesBefore && game.lives > 0 && isOrdinaryCampaign(game)) {
            // SIS writes the checkpoint after a life debit, not the failed
            // attempt's score. A restarted process must not restore that life.
            stageLives = game.lives;
            stageScore = game.completionCampaignEntryScore;
            stageLetters = 0;
            stageNokia = game.nokia;
            stageNokiaMask = game.wordHud.nokia.collected;
            save();
        }
        if (showingSisEpilogue() && game.epilogue.finished()) {
            if (!this.practice) {
                // SIS records completion after the epilogue, not upon opening it.
                record();
                SharedPreferences.Editor edit=this.prefs.edit().remove("at").remove(CAMPAIGN_ELAPSED_KEY)
                        .putBoolean("master",true);
                rememberSelectionProgress(edit,this.index);
                edit.apply();
            }
            this.epiloguePostlude=new EpiloguePostlude(game.score,
                    this.practice?-1:this.campaignElapsedSeconds,this::t);
            return;
        }
        if (z3 && game.respawn != null && game.respawn.state == OPTIONS && game.respawn.phase == 0) {
            reloadDeathAttempt(game);
        } else {
            if ((zDying || !game.dying()) && (z || !game.done)) {
                return;
            }
            if (game.nativeBonusSettlementEnabled() && game.dying() && !game.done) return;
            clearInput();
        }
    }

    private enum Cinematic { OPENING, DEATH, RETRY_OPENING, SETTLEMENT }

    private Cinematic cinematic() {
        if (!running || screen != PLAY || game == null || game.over || game.ending) return null;
        if (game.completionActive()) return Cinematic.SETTLEMENT;
        if (game.respawn != null && game.respawn.state == 5) return Cinematic.RETRY_OPENING;
        if (game.dying()) return game.nativeBonusSettlementEnabled() ? null : Cinematic.DEATH;
        if (!game.done && game.runtimeCamera != null && game.runtimeCamera.opening())
            return Cinematic.OPENING;
        return null;
    }

    private boolean skippingCinematic;

    private void skipCinematic(Game origin, Cinematic phase,
                               OrdinaryCompletionSequence.ConfirmWindow confirmWindow) {
        if (game != origin || cinematic() != phase) return;
        // A tap released after its checkpoint cannot consume the next one.
        if (phase == Cinematic.SETTLEMENT &&
                (confirmWindow == OrdinaryCompletionSequence.ConfirmWindow.NO_REPEAT ||
                        origin.completionScene.confirmWindow() != confirmWindow)) return;
        clearInput();
        stopWorldClock();
        // Advance original simulation callbacks, not presentation counters.
        // In particular, completion may still score and death must debit once,
        // then run the normal same-level load. Never enter the following phase.
        skippingCinematic = true;
        try {
            for (int remaining = 400; remaining > 0 && game == origin && cinematic() == phase; --remaining) {
                tickWorldAndOpening(0.046874f);
                if (phase == Cinematic.SETTLEMENT && origin.completionScene.confirmWindow() != confirmWindow)
                    break;
            }
        } finally {
            skippingCinematic = false;
        }
        if (phase == Cinematic.SETTLEMENT && game == origin) advanceOrdinaryCampaign();
        syncWorldClock();
        hud.invalidate();
        if (gl != null) gl.requestRender();
    }

    private void reloadDeathAttempt(Game game) {
        String str = this.order[this.index];
        Game gameLoad = load(str, game.rng);
        gameLoad.continueRespawnAfterLevelLoad(game);
        gameLoad.enableOriginalWhitePreview(str);
        gameLoad.runtimeCamera = new RuntimeCamera(gameLoad, gameLoad.levelCamera, this.camera);
        clearInput();
        this.game = gameLoad;
    }

    private boolean advanceOrdinaryCampaign() {
        Game game = this.game;
        if (this.screen != PLAY || !this.running || this.practice || game == null || game.over || game.dying() && !game.nativeBonusSettlementEnabled() || !game.done || game.training || game.ending || game.completionScene == null
                || game.bonus && !game.completionScene.bonusSettlement() || game.completionScene.state != LANG || this.index + PLAY >= this.order.length) {
            return false;
        }
        next();
        return NATIVE_OPENING_PREVIEW_BUILD;
    }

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

    String t(int i) {
        String str = i < this.strings.length ? this.strings[i] : "";
        return (!str.isEmpty() || i >= this.english.length || chinese()) ? str : this.english[i];
    }

    boolean chinese() {
        if (this.language.equals("31") || this.language.equals("29") || this.language.equals("30")) {
            return NATIVE_OPENING_PREVIEW_BUILD;
        }
        return false;
    }

    String tr(String str, String str2) {
        return chinese() ? str : str2;
    }

    String pad(int i) {
        StringBuilder sb;
        String str;
        if (i < END) {
            sb = new StringBuilder();
            str = "0";
        } else {
            sb = new StringBuilder();
            str = "";
        }
        return sb.append(str).append(i).toString();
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

    void sound(String str) {
        Integer num = this.samples.get(str);
        if (skippingCinematic || !this.sfx || num == null || !this.running) {
            return;
        }
        float f = this.volume * 0.09f;
        if ("ppath_collect3_1".equals(str)) {
            if (this.channelPickupAudio.ready()) {
                this.channelPickupAudio.accepted(this.sound.play(num.intValue(), f, f, PLAY, -1, 1.0f));
            }
        } else {
            if ("score1_2".equals(str)) {
                if (this.completionScoreAudio.ready(this.game)) {
                    this.completionScoreAudio.accepted(this.game, this.sound.play(num.intValue(), f, f, PLAY, -1, 1.0f));
                    return;
                }
                return;
            }
            this.sound.play(num.intValue(), f, f, PLAY, MENU, 1.0f);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopChannelPickupSound() {
        int iClear = this.channelPickupAudio.clear();
        if (iClear != 0) {
            this.sound.stop(iClear);
        }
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

    /* JADX WARN: Removed duplicated region for block: B:7:0x000b A[Catch: all -> 0x0010, TRY_LEAVE, TryCatch #0 {, blocks: (B:4:0x0003, B:5:0x0006, B:7:0x000b), top: B:13:0x0003 }] */
    @Override // android.app.Activity, android.view.Window.Callback
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public synchronized void onWindowFocusChanged(boolean focus) {
      if(!focus) clearInput();
      super.onWindowFocusChanged(focus);
      if (focus) immersive();
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        int i = Build.VERSION.SDK_INT;
        // Draw the GL palette flash under the system navigation area too.
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        if (i >= 29) getWindow().setNavigationBarContrastEnforced(false);
        if (i >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
        }
        int i2 = Build.VERSION.SDK_INT;
        if (i2 >= 28) {
            WindowManager.LayoutParams attributes = getWindow().getAttributes();
            attributes.layoutInDisplayCutoutMode = PLAY;
            getWindow().setAttributes(attributes);
        }
        immersive();
        getWindow().addFlags(128);
        this.prefs = getSharedPreferences("snakes", MODE_PRIVATE);
        this.language = this.prefs.getString("language", "31");
        this.english = read("lang/01");
        this.strings = read("lang/" + this.language);
        this.music = this.prefs.getBoolean("music", NATIVE_OPENING_PREVIEW_BUILD);
        this.sfx = this.prefs.getBoolean("fx", NATIVE_OPENING_PREVIEW_BUILD);
        this.volume = this.prefs.getInt("vol", HIGH);
        this.touchVibration = TouchVibration.fromStored(this.prefs.getInt(
                TouchVibration.KEY, TouchVibration.NORMAL.stored));
        this.playHaptics = new PlayHaptics(this);
        this.camera = this.prefs.getInt("cam", MENU);
        this.order = read("order");
        collectSelectableStages();
        this.sound = new SoundPool.Builder().setAudioAttributes(new AudioAttributes.Builder().setUsage(14).build()).setMaxStreams(COMPLETE).build();
        try {
            this.languages = getAssets().list("lang");
            String[] list = getAssets().list("sound");
            int length = list.length;
            for (int i4 = MENU; i4 < length; i4 += PLAY) {
                String str = list[i4];
                if (!str.startsWith("ambient") && !str.startsWith("menu") && !str.contains("beat") && !str.startsWith("final") && !str.startsWith("game_end")) {
                    AssetFileDescriptor assetFileDescriptorOpenFd = getAssets().openFd("sound/" + str);
                    try {
                        this.samples.put(str.substring(MENU, str.length() - SELECT), Integer.valueOf(this.sound.load(assetFileDescriptorOpenFd, PLAY)));
                        if (assetFileDescriptorOpenFd != null) {
                            assetFileDescriptorOpenFd.close();
                        }
                    } catch (Throwable th) {
                        if (assetFileDescriptorOpenFd != null) {
                            try {
                                assetFileDescriptorOpenFd.close();
                            } catch (Throwable th2) {
                                th.addSuppressed(th2);
                            }
                        }
                        throw th;
                    }
                }
            }
            this.game = load("level-01");
            this.track = "menu_1";
            this.gl = new GLSurfaceView(this);
            this.gl.setEGLContextClientVersion(INTRO);
            this.gl.setEGLConfigChooser(new GLSurfaceView.EGLConfigChooser() { // from class: io.monazite.snakes.Main$$ExternalSyntheticLambda1
                @Override // android.opengl.GLSurfaceView.EGLConfigChooser
                public final EGLConfig chooseConfig(EGL10 egl10, EGLDisplay eGLDisplay) {
                    return OriginalSnakeRibConfig.choose(egl10, eGLDisplay);
                }
            });
            this.gl.setPreserveEGLContextOnPause(NATIVE_OPENING_PREVIEW_BUILD);
            this.scene = new Scene(this);
            this.gl.setRenderer(this.scene);
            this.gl.setRenderMode(MENU);
            this.hud = new Hud();
            FrameLayout frameLayout = new FrameLayout(this);
            this.gl.setClickable(false);
            this.gl.setFocusable(false);
            frameLayout.addView(this.gl, new FrameLayout.LayoutParams(-1, -1));
            frameLayout.addView(this.hud, new FrameLayout.LayoutParams(-1, -1));
            frameLayout.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: io.monazite.snakes.Main$$ExternalSyntheticLambda2
                @Override // android.view.View.OnApplyWindowInsetsListener
                public final WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                    return Main.this.m0lambda$onCreate$2$iomonazitesnakesMain(view, windowInsets);
                }
            });
            setContentView(frameLayout);
            frameLayout.requestApplyInsets();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /* renamed from: lambda$onCreate$2$io-monazite-snakes-Main, reason: not valid java name */
    /* synthetic */ WindowInsets m0lambda$onCreate$2$iomonazitesnakesMain(View view, WindowInsets windowInsets) {
        int systemWindowInsetLeft = windowInsets.getSystemWindowInsetLeft();
        int systemWindowInsetTop = windowInsets.getSystemWindowInsetTop();
        int systemWindowInsetRight = windowInsets.getSystemWindowInsetRight();
        int systemWindowInsetBottom = windowInsets.getSystemWindowInsetBottom();
        if (Build.VERSION.SDK_INT >= 30) {
            Insets insets = windowInsets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.mandatorySystemGestures());
            int i = insets.left;
            int i2 = insets.top;
            int i3 = insets.right;
            systemWindowInsetBottom = insets.bottom;
            systemWindowInsetLeft = i;
            systemWindowInsetTop = i2;
            systemWindowInsetRight = i3;
        } else if (Build.VERSION.SDK_INT >= 28 && windowInsets.getDisplayCutout() != null) {
            DisplayCutout displayCutout = windowInsets.getDisplayCutout();
            systemWindowInsetLeft = Math.max(systemWindowInsetLeft, displayCutout.getSafeInsetLeft());
            systemWindowInsetTop = Math.max(systemWindowInsetTop, displayCutout.getSafeInsetTop());
            systemWindowInsetRight = Math.max(systemWindowInsetRight, displayCutout.getSafeInsetRight());
            systemWindowInsetBottom = Math.max(systemWindowInsetBottom, displayCutout.getSafeInsetBottom());
        }
        synchronized (this) {
            this.hud.updateSafeInsets(systemWindowInsetLeft, systemWindowInsetTop, systemWindowInsetRight, systemWindowInsetBottom);
        }
        return windowInsets;
    }

    Game load(String str) {
        return load(str, new Random());
    }

    Game load(String str, Random random) {
        return load(str, random, this.gameSound);
    }

    private Game load(String str, Random random, Game.Audio audio) {
        try {
            Game game = new Game(getAssets().open("maps/" + str), getAssets().open("original/" + str + ".lsc"), str, audio, random);
            try {
                InputStream inputStreamOpen = getAssets().open("original/" + str + ".dat");
                try {
                    ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                    byte[] bArr = new byte[4096];
                    while (true) {
                        int i = inputStreamOpen.read(bArr);
                        if (i == -1) {
                            break;
                        }
                        byteArrayOutputStream.write(bArr, MENU, i);
                    }
                    game.levelCamera = OriginalCamera.levelCameraByte(byteArrayOutputStream.toByteArray());
                    if (inputStreamOpen != null) {
                        inputStreamOpen.close();
                    }
                } catch (Throwable th) {
                    if (inputStreamOpen != null) {
                        try {
                            inputStreamOpen.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            } catch (IOException | IllegalArgumentException e) {
                Log.w("Snakes", "DAT camera unavailable for " + str, e);
            }
            return game;
        } catch (IOException e2) {
            throw new IllegalStateException(e2);
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
      super.onResume();
      running = true;
      gl.onResume();
      hud.last = 0;
      hud.invalidate();
      tune(track);
    }

    @Override // android.app.Activity
    protected void onPause() {
      synchronized (this) {
        running = false;
        SisMenu.pauseRootMotion(this);
        if (this.hud!=null) this.hud.cancelSelectTitlePress();
        stopWorldClock();
        if (screen == PLAY) pauseGame();
      }
      tune(track);
      gl.onPause();
      super.onPause();
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        stopWorldClock();
        this.completionScoreAudio.clear(this.completionScoreStreams);
        this.sound.release();
        if (this.player != null) {
            this.player.release();
        }
        super.onDestroy();
    }

    void save() {
        if (!this.practice) {
            SharedPreferences.Editor edit = this.prefs.edit().putInt("at", this.index).putInt("chapter", this.chapter)
                    .putInt("score", this.stageScore).putInt("lives", this.stageLives).putInt("letters", this.stageLetters)
                    .putInt("nokia", this.stageNokia).putInt("nokiaVisualMask", this.stageNokiaMask)
                    .putInt(CAMPAIGN_ELAPSED_KEY,this.campaignElapsedSeconds);
            rememberSelectionProgress(edit,this.index);
            edit.apply();
        }
    }

    void begin(int i, boolean z, boolean z2) {
        this.practice = z2;
        if (!z2) this.unlockedSelectPreview=false;
        this.campaignElapsedSeconds=z2 ? -1 : z ? this.prefs.getInt(CAMPAIGN_ELAPSED_KEY,-1) : 0;
        int i2 = MENU;
        this.stageScore = z ? this.prefs.getInt("score", MENU) : MENU;
        int i3 = PAUSE;
        if (z) {
            i3 = this.prefs.getInt("lives", PAUSE);
        }
        this.stageLives = i3;
        this.stageLetters = z ? this.prefs.getInt("letters", MENU) : MENU;
        this.stageNokia = z ? this.prefs.getInt("nokia", MENU) : MENU;
        if (z) {
            i2 = this.prefs.getInt("nokiaVisualMask", (PLAY << Math.min(OPTIONS, Math.max(MENU, this.stageNokia))) - PLAY) & 31;
        }
        this.stageNokiaMask = i2;
        open(i);
    }

    private void configureCampaignOpening(Game attempt, String level) {
        if (attempt.bonus) {
            if (attempt.supportsNativeBonusSettlement()) attempt.enableAuditedBonusSettlement();
            return;
        }
        if (attempt.training || attempt.ending) return;
        if (!this.practice && attempt.ordinaryCompletionEnabled
                && "level-07".equals(level) && orderAt(1, "intro18") && orderAt(2, "level-08")) {
            attempt.enableL07CompletionTrial();
        } else if (!this.practice && attempt.ordinaryCompletionEnabled
                && "level-26".equals(level) && orderAt(1, "level-27")) {
            attempt.enableL26HeldTrial();
        } else if (this.practice && OriginalLiveOpeningBody.supportsAuthoredL26Opening(attempt)) {
            // Practice uses the witnessed moving actor, not the campaign finish ledger.
            attempt.enableNativeOpeningBodyTrial();
        } else if (attempt.supportsAuditedMode3Settlement()) {
            // The same witnessed actor and input ledger also apply when selected
            // for practice. Save, advancement and return still use Main.practice.
            attempt.enableAuditedTimedMode3Settlement();
        } else if (OriginalLiveOpeningBody.supportsAuditedSquareOpening(attempt)) {
            // Authored opening support is shared by Select, Continue and Next.
            // Only the earlier settlement checks may enable timed score handling.
            attempt.enableAuditedSquareOpeningTrial();
        } else if (attempt.ordinaryCompletionEnabled && supportsFlatNativeRound(attempt)
                && ("level-02".equals(level) && attempt.n==16 && attempt.dirs==4
                    || !this.practice && "level-01".equals(level))) {
            attempt.enableAuditedTimedSquareSettlement();
        } else if (supportsFlatNativeRound(attempt) || (attempt.levelCamera == 6
                && attempt.rawMode == 7 && attempt.doubleSided && attempt.dirs == 6
                && "level-20".equals(level))) {
            // Retain the independently witnessed curved-hex opening, without a debug Intent.
            attempt.enableNativeOpeningBodyTrial();
        }
    }

    private boolean orderAt(int offset, String name) {
        int following = this.index + offset;
        return following >= 0 && following < this.order.length && name.equals(this.order[following]);
    }

    static boolean supportsFlatNativeRound(Game stage) {
        return OriginalLiveOpeningBody.supportsAuthoredFlatOpening(stage);
    }

    void open(int i) {
        String str;
        clearInput();
        this.index = i;
        String str2 = this.order[i];
        stopWorldClock();
        this.completionScoreAudio.clear(this.completionScoreStreams);
        this.game = load(str2);
        this.game.campaignScoring = !this.practice;
        this.epiloguePostlude = null;
        this.hud.last = 0L;
        this.game.score = this.stageScore;
        this.game.completionCampaignEntryScore = this.stageScore;
        this.game.lives = this.stageLives;
        this.game.letters = this.stageLetters;
        this.game.nokia = this.stageNokia;
        this.game.wordHud.nokia.collected = this.stageNokiaMask;
        boolean z = this.game.ending;
        int i2 = PLAY;
        if (z) {
            this.game.beginSisEpilogue();
            this.screen = END;
            if (!this.practice) {
                // An interrupted epilogue is still resumable and has been reached.
                // Record its campaign score against the last playable campaign stage.
                this.chapter=Integer.parseInt(this.order[i].substring(HELP,COMPLETE))-1;
                this.campaignSelectAnchor=i;
                save();
            }
            tune("game_end_1");
            return;
        }
        if (this.game.training) {
            this.screen = INTRO;
            this.game.wait = false;
            tune("menu_1");
            return;
        }
        this.chapter = Integer.parseInt(str2.substring(HELP, COMPLETE));
        if (!this.practice && !this.game.bonus) this.campaignSelectAnchor=i;
        this.screen = PLAY;
        this.game.ordinaryCompletionEnabled = OrdinaryCompletionSequence.hasFollowingStage(this.order, this.index);
        this.game.enableOriginalWhitePreview(str2);
        configureCampaignOpening(this.game, str2);
        this.game.runtimeCamera = new RuntimeCamera(this.game, this.game.levelCamera, this.camera);
        save();
        if (this.game.bonus) {
            str = "final_seq_8";
        } else {
            String[] strArr = this.tracks;
            int i3 = (this.chapter - PLAY) % HELP;
            if (this.chapter <= HELP) {
                i2 = MENU;
            }
            str = strArr[i3 + i2];
        }
        tune(str);
        sound("spawn2_1");
    }

    void next() {
        if (this.practice) {
            choose(this.selection);
            return;
        }
        int measured=this.game.recapCompletedAttemptSeconds;
        if (this.campaignElapsedSeconds>=0 && measured>=0)
            this.campaignElapsedSeconds=(int)Math.min(Integer.MAX_VALUE,(long)this.campaignElapsedSeconds+measured);
        else
            this.campaignElapsedSeconds=-1;
        this.stageScore = this.game.score;
        this.stageLives = this.game.lives;
        this.stageLetters = this.game.letters;
        this.stageNokia = this.game.gotNokia ? this.game.nokia : MENU;
        this.stageNokiaMask = this.game.wordHud.nokia.collected;
        int i = this.index + PLAY;
        if (this.order[i].startsWith("bonus")) {
            if (this.stageLetters != 63) {
                i += PLAY;
            }
            this.stageLetters = MENU;
        }
        open(i);
    }

    private int stageIndex(int index) {
        return index>=0 && index<this.order.length ? index : -1;
    }

    private int selectionWatermark() {
        if (this.prefs.getBoolean("master",false)) return this.order.length-1;
        return Math.max(stageIndex(this.prefs.getInt(SELECTION_REACHED_KEY,-1)),
                stageIndex(this.prefs.getInt("at",-1)));
    }

    private void rememberSelectionProgress(SharedPreferences.Editor edit,int index) {
        // Persist old-save progress before begin() replaces at; never use practice.
        int reached=selectionWatermark();
        if (stageIndex(index)>=0 && this.order[index].startsWith("level-")) reached=Math.max(reached,index);
        if (reached>=0) edit.putInt(SELECTION_REACHED_KEY,reached);
    }

    void collectSelectableStages() {
        int selected=this.selection>=0 && this.selection<this.levels.size() ? this.levels.get(this.selection) : -1;
        this.levels.clear();
        int cap=this.unlockedSelectPreview ? this.order.length-1 : selectionWatermark();
        for (int i=0;i<=cap;i++) {
            String name=this.order[i];
            if (name.startsWith("level-") || this.unlockedSelectPreview && name.startsWith("bonus_"))
                this.levels.add(i);
        }
        this.selection=Math.max(0,this.levels.indexOf(selected));
    }

    void enterSelect() {
        this.selectFromPracticeMenu=false;
        this.unlockedSelectPreview=false;
        collectSelectableStages();
        if (this.levels.isEmpty()) { startFreshCampaign(0); return; }
        int current=this.levels.indexOf(this.campaignSelectAnchor);
        this.campaignSelectAnchor=-1;
        choose(current>=0?current:this.selection);
    }

    void enterPracticeSelect() {
        this.selectFromPracticeMenu=true;
        this.unlockedSelectPreview=false;
        collectSelectableStages();
        // Keep the explicit browser accessible even before the first proper
        // campaign stage has been reached. This never writes the watermark.
        if (this.levels.isEmpty()) {
            for (int i=0;i<this.order.length;i++) {
                if (this.order[i].startsWith("level-")) {
                    this.levels.add(i);
                    break;
                }
            }
        }
        choose(this.selection);
    }

    boolean selectFromPracticeMenu() {
        return this.selectFromPracticeMenu;
    }

    void startSelectedStage() {
        if (this.screen!=SELECT || this.levels.isEmpty()) return;
        int selected=this.levels.get(this.selection);
        if (this.selectFromPracticeMenu || this.unlockedSelectPreview) {
            begin(selected,false,true);
        } else {
            // SIS 51f18: enter the selected chapter through its adjoining briefing.
            while (selected>0 && this.order[selected-1].startsWith("intro")) --selected;
            startFreshCampaign(selected);
        }
    }

    private void startFreshCampaign(int index) {
        if (this.prefs.contains("at")) {
            SharedPreferences.Editor edit=this.prefs.edit();
            rememberSelectionProgress(edit,-1);
            edit.remove("at").remove(CAMPAIGN_ELAPSED_KEY).apply();
        }
        begin(index,false,false);
    }

    boolean selectionPreviewUnlocked() {
        return this.screen==SELECT && this.unlockedSelectPreview;
    }

    private void unlockSelectionPreview() {
        if (this.screen!=SELECT || this.unlockedSelectPreview) return;
        this.unlockedSelectPreview=true;
        collectSelectableStages();
        this.hud.layoutScreen=-1;
        this.hud.menuTouches.clear();
        this.hud.sisMenu.selectionChanged();
        this.hud.invalidate();
        if (this.gl!=null) this.gl.requestRender();
    }

    private boolean leaveEpiloguePostlude() {
        if (this.epiloguePostlude==null || !this.epiloguePostlude.credits()) return false;
        if (leaveEpiloguePreview()) return true;
        stopWorldClock();
        clearInput();
        this.epiloguePostlude=null;
        menu();
        this.hud.invalidate();
        return true;
    }

    boolean leaveEpiloguePreview() {
        if (!this.practice || !showingSisEpilogue()) return false;
        this.epiloguePostlude=null;
        stopWorldClock();
        clearInput();
        choose(this.selection);
        tune("menu_1");
        return true;
    }

    void choose(int i) {
        this.completionScoreAudio.clear(this.completionScoreStreams);
        if (this.levels.isEmpty()) return;
        this.selection = Math.floorMod(i,this.levels.size());
        this.screen = SELECT;
        int iIntValue = this.levels.get(this.selection).intValue();
        this.game = load(this.order[iIntValue]);
        this.chapter = Integer.parseInt(this.order[iIntValue].substring(HELP, COMPLETE));
    }

    void menu() {
        this.completionScoreAudio.clear(this.completionScoreStreams);
        this.unlockedSelectPreview=false;
        this.selectFromPracticeMenu=false;
        this.screen = MENU;
        this.game = load("level-01");
        tune("menu_1");
    }

    void retryAfterGameOver() {
        if (this.screen != OVER || this.game == null || !this.game.over) return;
        if (isOrdinaryCampaign(this.game)) {
            // The result's Retry button starts a new run, just like New Game
            // from the chapter selector. Do not reuse the old in-memory ledger.
            startFreshCampaign(this.index);
        } else {
            open(this.index);
        }
    }

    private boolean isOrdinaryCampaign(Game attempt) {
        return !this.practice && attempt.campaignScoring
                && !attempt.bonus && !attempt.training && !attempt.ending;
    }

    private void finishGameOver() {
        if (this.screen != PLAY || this.game == null || !this.game.over) return;
        clearInput();
        this.screen = OVER;
        if (isOrdinaryCampaign(this.game)) {
            SharedPreferences.Editor edit = this.prefs.edit();
            // The final life stays in the result; retire only the current
            // run's Continue checkpoint, not unlocked stages or the records.
            int placement = writeRecord(edit, true);
            rememberSelectionProgress(edit, this.index);
            edit.remove("at").remove("chapter").remove("score").remove("lives")
                    .remove("letters").remove("nokia").remove("nokiaVisualMask")
                    .remove(CAMPAIGN_ELAPSED_KEY);
            edit.apply();
            // SIS returns an unranked run to root and opens the very same
            // High Scores page from root if the new score entered the ten slots.
            menu();
            if (placement >= 0) this.screen = HIGH;
            return;
        }
        record();
        tune("game_end_1");
    }

    void record() {
        if (this.practice) return;
        SharedPreferences.Editor edit = this.prefs.edit();
        writeRecord(edit, false);
        edit.apply();
    }

    CampaignLeaderboard.Entry[] leaderboard() {
        CampaignLeaderboard.Entry[] board = CampaignLeaderboard.emptyBoard();
        for (int i = 0; i < board.length; i++) {
            // Keep the existing one-based level keys. The SIS display and
            // rank tiebreak both use the zero-based ordinary chapter code.
            int score = prefs.getInt("top" + i, 0);
            int level = Math.max(0, prefs.getInt("lv" + i, 0) - 1);
            int time = prefs.getInt("rankTime" + i, 0);
            board[i] = new CampaignLeaderboard.Entry(score, level, time);
        }
        return board;
    }

    private int writeRecord(SharedPreferences.Editor edit, boolean finalDeath) {
        CampaignLeaderboard.Entry[] board = leaderboard();
        // Old saves didn't measure elapsed time; the SIS empty/default field
        // is zero. Do not invent a historical time for those runs.
        int elapsed = this.campaignElapsedSeconds < 0 ? 0 : (int)Math.min(Integer.MAX_VALUE,
                (long)this.campaignElapsedSeconds + (finalDeath ? this.game.campaignAttemptSeconds() : 0));
        int rank = CampaignLeaderboard.insert(board,
                new CampaignLeaderboard.Entry(this.game.score, Math.max(0, this.chapter - 1), elapsed));
        if (rank < 0) return -1;
        for (int i = rank; i < board.length; i++) {
            CampaignLeaderboard.Entry row = board[i];
            if (row.score == 0 && row.level == 0 && row.elapsedSeconds == 0)
                edit.remove("top" + i).remove("lv" + i).remove("rankTime" + i);
            else edit.putInt("top" + i, row.score).putInt("lv" + i, row.level + 1)
                    .putInt("rankTime" + i, row.elapsedSeconds);
        }
        return rank;
    }

    void pauseGame() {
        stopWorldClock();
        clearInput();
        Game game = this.game;
        this.game.boost = false;
        game.brake = false;
        this.game.peek = 0.0f;
        this.screen = PAUSE;
    }

    void camera() {
        this.camera = (this.camera + PLAY) % OPTIONS;
        this.prefs.edit().putInt("cam", this.camera).apply();
    }

    private void cyclePlayCamera() {
        this.camera = TouchControls.nextCameraSelection(this.game.runtimeCamera == null ? RuntimeCamera.MODES[Math.max(MENU, this.camera - 1)] : this.game.runtimeCamera.mode(this.camera));
        this.prefs.edit().putInt("cam", this.camera).apply();
    }

    @Override // android.app.Activity
    public synchronized void onBackPressed() {
        if (this.hud == null) {
            super.onBackPressed();
            return;
        }
        this.hud.invalidate();
        if (leaveEpiloguePreview() || leaveEpiloguePostlude() || showingSisEpilogue() || SisMenu.back(this)) {
            return;
        }
        if (this.screen == PLAY) {
            pauseGame();
        } else if (this.screen == 0) {
            finish();
        } else if (this.screen == PAUSE) {
            this.screen = PLAY;
            syncWorldClock();
        } else if (this.screen == LANG) {
            this.screen = OPTIONS;
        } else if (this.screen == OPTIONS || this.screen == HELP) {
            this.screen = this.returnTo;
        } else {
            menu();
        }
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            this.playTouchStream = this.screen == PLAY && this.hud != null && this.hud.isShown() && this.hud.getWidth() > 0;
        }
        if (!this.playTouchStream) {
            return super.dispatchTouchEvent(motionEvent);
        }
        MotionEvent motionEventObtain = MotionEvent.obtain(motionEvent);
        try {
            this.hud.getLocationOnScreen(this.hudScreenOrigin);
            motionEventObtain.offsetLocation((motionEvent.getRawX() - motionEvent.getX()) - this.hudScreenOrigin[MENU], (motionEvent.getRawY() - motionEvent.getY()) - this.hudScreenOrigin[PLAY]);
            return this.hud.dispatchTouchEvent(motionEventObtain);
        } finally {
            motionEventObtain.recycle();
            if (actionMasked == PLAY || actionMasked == PAUSE) {
                this.playTouchStream = false;
            }
        }
    }

    TouchMode touchMode() {
        return prefs == null ? TouchMode.TAP : TouchMode.fromStored(prefs.getInt(TouchMode.KEY, 0));
    }

    void cycleTouchVibration() {
        touchVibration = touchVibration.next();
        prefs.edit().putInt(TouchVibration.KEY, touchVibration.stored).apply();
        tickTouchVibration();
    }

    private void tickTouchVibration() {
        if (hud != null && playHaptics != null) playHaptics.tick(hud, touchVibration);
    }

    void setTouchMode(TouchMode mode) {
        if (prefs == null || touchMode() == mode) return;
        clearInput();
        prefs.edit().putInt(TouchMode.KEY,mode.stored).apply();
        if (hud != null) {
            hud.layoutScreen=-1;
            hud.invalidate();
        }
    }

    public void clearInput() {
        this.controls.clear();
        if (this.hud != null) {
            this.hud.cinematicTarget = null; // Keep swallowing any release from the old stream.
            this.hud.menuTouches.clear();
            this.hud.cancelSelectTitlePress();
            this.hud.playTouches.clear();
            this.hud.swipeTouch.clear();
            this.hud.swipeSpeedRelease.clear();
        }
        if (this.game != null) {
            this.game.boost = false;
            this.game.brake = false;
            this.game.peek = 0.0f;
            this.game.clearTurns();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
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

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Removed duplicated region for block: B:79:0x0105  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void playSwipeRelease(int owner, TouchControls.Action action) {
        if (screen==PLAY && game!=null && game.dirs==4
                && (action==TouchControls.Action.HARD_LEFT || action==TouchControls.Action.HARD_RIGHT)) {
            if (game.over || game.done || game.dying() || game.wait
                    || (game.runtimeCamera!=null && game.runtimeCamera.opening())) return;
            if (game.largeSwipeTurn(action==TouchControls.Action.HARD_LEFT?1:-1,owner))
                tickTouchVibration();
            syncWorldClock();
            hud.invalidate();
        } else playPress(owner,action);
    }

    private boolean playPress(int owner, TouchControls.Action action) {
      if (screen != PLAY || game == null
          || (game.done && action!=TouchControls.Action.PAUSE)
          || (game.dying() && action!=TouchControls.Action.PAUSE)
          || (game.runtimeCamera != null && game.runtimeCamera.opening())) return false;
      TouchControls.Action oldSpeed=controls.speed(),oldLook=controls.look();
      boolean accepted=false, enqueued=false;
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
          // Ordinary touch turns accepted just before a forced step are buffered.
          boolean nextForced=game.queue==0&&game.forcedTurnReason()!=0
              && (owner<0 || game.training || game.bonus);
          enqueued=game.turnFromControls(relative,owner);
          accepted=enqueued&&!nextForced;
          break;
        }
        case ACTIVATE: accepted=game.power!=0; game.wait = false; game.use(); break;
        case CAMERA: cyclePlayCamera(); accepted=true; break;
        case START: accepted=game.wait; game.wait = false; hud.last=0; break;
        case PAUSE: pauseGame(); accepted=true; break;
      }
      if(accepted && owner>=0 && !game.over && !game.done)
        tickTouchVibration();
      syncWorldClock();
      hud.invalidate();
      return accepted||enqueued;
    }

    /* renamed from: io.monazite.snakes.Main$3, reason: invalid class name */


    /* JADX INFO: Access modifiers changed from: private */
    public void releaseInput(int i) {
        TouchControls.Action actionSpeed = this.controls.speed();
        TouchControls.Action actionLook = this.controls.look();
        if (!this.controls.release(i) || this.game == null) {
            return;
        }
        applyHolds(actionSpeed, actionLook);
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public synchronized boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (showingSisEpilogue() && (i==KeyEvent.KEYCODE_DPAD_CENTER ||
                i==KeyEvent.KEYCODE_ENTER || i==KeyEvent.KEYCODE_NUMPAD_ENTER ||
                i==KeyEvent.KEYCODE_BUTTON_A)) {
            leaveEpiloguePostlude();
            return true;
        }
        TouchControls.Action actionSnapshotTurn;
        this.hud.invalidate();
        if (this.screen == PLAY) {
            switch (i) {
                case 19:
                    actionSnapshotTurn = TouchControls.Action.BOOST;
                    break;
                case 20:
                    actionSnapshotTurn = TouchControls.Action.SLOW;
                    break;
                case 21:
                case 29:
                    actionSnapshotTurn = this.controls.snapshotTurn(TouchControls.Action.LEFT, this.game.dirs, keyEvent.isShiftPressed());
                    break;
                case 22:
                case 32:
                    actionSnapshotTurn = this.controls.snapshotTurn(TouchControls.Action.RIGHT, this.game.dirs, keyEvent.isShiftPressed());
                    break;
                case 23:
                case 62:
                    actionSnapshotTurn = TouchControls.Action.ACTIVATE;
                    break;
                case 31:
                    actionSnapshotTurn = TouchControls.Action.CAMERA;
                    break;
                case 33:
                    actionSnapshotTurn = TouchControls.Action.LOOK_RIGHT;
                    break;
                case 45:
                    actionSnapshotTurn = TouchControls.Action.LOOK_LEFT;
                    break;
                case 66:
                    actionSnapshotTurn = TouchControls.Action.START;
                    break;
                default:
                    actionSnapshotTurn = null;
                    break;
            }
            if (actionSnapshotTurn != null) {
                if (keyEvent.getRepeatCount() == 0) {
                    playPress(TouchControls.keyOwner(i), actionSnapshotTurn);
                }
                return NATIVE_OPENING_PREVIEW_BUILD;
            }
        } else {
            switch (i) {
                case 19:
                    this.hud.moveFocus(MENU, -1);
                    return NATIVE_OPENING_PREVIEW_BUILD;
                case 20:
                    this.hud.moveFocus(MENU, PLAY);
                    return NATIVE_OPENING_PREVIEW_BUILD;
                case 21:
                    this.hud.moveFocus(-1, MENU);
                    return NATIVE_OPENING_PREVIEW_BUILD;
                case 22:
                    this.hud.moveFocus(PLAY, MENU);
                    return NATIVE_OPENING_PREVIEW_BUILD;
                case 23:
                case 66:
                    if (keyEvent.getRepeatCount() == 0) {
                        this.hud.confirmFocus();
                    }
                    return NATIVE_OPENING_PREVIEW_BUILD;
            }
        }
        return super.onKeyDown(i, keyEvent);
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public synchronized boolean onKeyUp(int i, KeyEvent keyEvent) {
        releaseInput(TouchControls.keyOwner(i));
        return super.onKeyUp(i, keyEvent);
    }

    final class Hud extends View {
        float C;
        float H;
        float W;
        final Typeface actionFace;
        final ArrayList<Runnable> actions;
        final Typeface bodyFace;
        final ArrayList<RectF> bounds;
        private OpeningHudPlacement cachedOpeningPlacement;
        private PlayStatusPlacement cachedPlayStatus;
        LinearGradient cachedStatusShade;
        final int cyan;
        final int dark;
        final int[] deathLifeCenters;
        private int[] deathLifeLayer;
        private Bitmap deathLifeScatter;
        private int deathLifeScatterTick;
        private int[] deathLifeSource;
        final RectF dst;
        int focus;
        int focusScreen;
        private final HdHudAtlas hdSprites;
        private final OriginalHudVectors hudVectors;
        private float insetScrimBottom;
        private StatusScrimCoverage insetScrimCoverage;
        private LinearGradient insetScrimGradient;
        private final Paint insetScrimPaint;
        private float insetScrimTop;
        private GameViewport insetScrimViewport;
        boolean keyFocus;
        long last;
        int layoutScreen;
        final HashMap<Integer, MenuTouch> menuTouches;
        final int muted;
        private final Rect openingInk;
        final LightingColorFilter[] openingShades;
        final Paint paint;
        final ArrayList<TouchControls.Action> playBindings;
        final HashMap<Integer, PlayTouch> playTouches;
        final SwipeTouch swipeTouch = new SwipeTouch();
        final HashMap<Integer,Integer> swipeSpeedRelease = new HashMap<>();
        private static final int MIN_SWIPE_SPEED_TICKS=3;

        void expireSwipeSpeeds(int tick) {
            if (swipeSpeedRelease.isEmpty()) return;
            java.util.Iterator<java.util.Map.Entry<Integer,Integer>> it=swipeSpeedRelease.entrySet().iterator();
            while (it.hasNext()) {
                java.util.Map.Entry<Integer,Integer> release=it.next();
                if (tick>=release.getValue()) {
                    Main.this.releaseInput(release.getKey());
                    it.remove();
                }
            }
        }

        private boolean isSwipeSpeed(TouchControls.Action action) {
            return action==TouchControls.Action.BOOST || action==TouchControls.Action.SLOW;
        }
        final SisEffectsRender recoveredEffects;
        int safeBottom;
        int safeLeft;
        int safeRight;
        int safeTop;
        float shadeHeight;
        SisMenu sisMenu;
        final Rect src;
        final Typeface titleFace;
        float unit;
        private final Paint vectorTint;
        GameViewport viewport;
        final int white;
        private final Paint wordInk;
        private final Path wordOutline;
        private final Path[] wordShapes;
        private final Matrix wordTransform;

        final class PlayTouch {
            final TouchControls.Action action;
            final long downMs;
            boolean dragged;
            boolean heldStarted;
            final TouchControls.Action tapTurn;
            final Game target;
            final float x;
            final float y;
            RectF virtualBounds;

            PlayTouch(TouchControls.Action action, float f, float f2, long j, TouchControls.Action action2) {
                this.target = Main.this.game;
                this.action = action;
                this.x = f;
                this.y = f2;
                this.downMs = j;
                this.tapTurn = action2;
            }

            void track(float f, float f2) {
                this.dragged = (((f - this.x) * (f - this.x)) + ((f2 - this.y) * (f2 - this.y)) > 1296.0f ? Main.NATIVE_OPENING_PREVIEW_BUILD : false) | this.dragged;
            }
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        /* renamed from: activateSideHold, reason: merged with bridge method [inline-methods] */
        public void activateSideHold(int i, PlayTouch playTouch) {
            synchronized (Main.this) {
                if (playTouch != null) {
                    if (this.playTouches.get(Integer.valueOf(i)) == playTouch && !playTouch.heldStarted && TouchControls.delayedSideHold(playTouch.action) && Main.this.screen == Main.PLAY && Main.this.game == playTouch.target && !Main.this.game.dying() && (Main.this.game.runtimeCamera == null || !Main.this.game.runtimeCamera.opening())) {
                        playTouch.heldStarted = Main.NATIVE_OPENING_PREVIEW_BUILD;
                        Main.this.playPress(i, playTouch.action);
                    }
                }
            }
        }

        void startVirtualPadTouch(int pointer, TouchControls.Action action, float x, float y,
                long now, RectF hit) {
            switch (action) {
                case HARD_LEFT: case HARD_RIGHT:
                    Main.this.playSwipeRelease(pointer,action);
                    break;
                case LEFT: case RIGHT: case SLOW: case BOOST: case LOOK_LEFT: case LOOK_RIGHT:
                    Main.this.playPress(pointer,action);
                    break;
                default:
                    PlayTouch touch = new PlayTouch(action,x,y,now,null);
                    touch.virtualBounds = hit;
                    this.playTouches.put(pointer,touch);
            }
        }

        void startPlayTouch(final int i, TouchControls.Action action, float f, float f2, long j) {
            TouchControls.Action actionSideTap = TouchControls.sideTap(action);
            if (TouchControls.delayedSideHold(action)) {
                if (!Main.this.game.dying()) {
                    if (Main.this.game.runtimeCamera != null && Main.this.game.runtimeCamera.opening()) {
                        return;
                    }
                    final PlayTouch playTouch = new PlayTouch(action, f, f2, j, actionSideTap == null ? null : Main.this.controls.snapshotTurn(actionSideTap, Main.this.game.dirs, false));
                    this.playTouches.put(Integer.valueOf(i), playTouch);
                    postDelayed(new Runnable() { // from class: io.monazite.snakes.Main$Hud$$ExternalSyntheticLambda4
                        @Override // java.lang.Runnable
                        public final void run() {
                            Hud.this.activateSideHold(i, playTouch);
                        }
                    }, 160L);
                    return;
                }
                return;
            }
            if (TouchControls.heldAction(action) || action == TouchControls.Action.LEFT || action == TouchControls.Action.RIGHT) {
                Main.this.playPress(i, Main.this.controls.snapshotTurn(action, Main.this.game.dirs, false));
            } else {
                this.playTouches.put(Integer.valueOf(i), new PlayTouch(action, f, f2, j, null));
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void updateSafeInsets(int i, int i2, int i3, int i4) {
            if (this.safeLeft == i && this.safeTop == i2 && this.safeRight == i3 && this.safeBottom == i4) {
                return;
            }
            this.safeLeft = i;
            this.safeTop = i2;
            this.safeRight = i3;
            this.safeBottom = i4;
            Main.this.clearInput();
            this.viewport = null;
            invalidate();
        }

        final class MenuTouch {
            final Runnable action;
            final RectF bounds;
            final int screen;

            MenuTouch(RectF rectF, int i, Runnable runnable) {
                this.bounds = new RectF(rectF);
                this.screen = i;
                this.action = runnable;
            }
        }

        private Typeface weight(int i, Typeface typeface) {
            if (Build.VERSION.SDK_INT < 28) {
                return typeface;
            }
            return Typeface.create(Typeface.SANS_SERIF, i, false);
        }

        Hud() {
            super(Main.this);
            this.paint = new Paint(Main.PLAY);
            this.src = new Rect();
            this.dst = new RectF();
            this.bounds = new ArrayList<>();
            this.actions = new ArrayList<>();
            this.cyan = -11276801;
            this.white = -590849;
            this.muted = -4927781;
            this.dark = -452455647;
            this.playBindings = new ArrayList<>();
            this.menuTouches = new HashMap<>();
            this.playTouches = new HashMap<>();
            this.layoutScreen = -1;
            this.focus = -1;
            this.focusScreen = -1;
            this.titleFace = weight(650, Typeface.create("sans-serif-medium", Main.PLAY));
            this.actionFace = weight(600, Typeface.create("sans-serif-medium", Main.MENU));
            this.bodyFace = weight(400, Typeface.create("sans-serif", Main.MENU));
            this.hdSprites = new HdHudAtlas(Main.this.getAssets());
            this.vectorTint = new Paint();
            this.hudVectors = new OriginalHudVectors(this.hdSprites);
            this.deathLifeCenters = new int[Main.HELP];
            this.recoveredEffects = new SisEffectsRender();
            this.deathLifeScatterTick = -1;
            this.openingShades = new LightingColorFilter[16];
            this.openingInk = new Rect();
            this.shadeHeight = -1.0f;
            this.insetScrimPaint = new Paint();
            this.insetScrimTop = -1.0f;
            this.insetScrimBottom = -1.0f;
            this.wordInk = new Paint(Main.PLAY);
            this.wordTransform = new Matrix();
            this.wordOutline = new Path();
            this.wordShapes = new Path[128];
            setFocusable(Main.NATIVE_OPENING_PREVIEW_BUILD);
            setClickable(Main.NATIVE_OPENING_PREVIEW_BUILD);
        }

        void rect(Canvas canvas, float f, float f2, float f3, float f4, float f5, int i) {
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(i);
            this.dst.set(f, f2, f3 + f, f4 + f2);
            canvas.drawRoundRect(this.dst, f5, f5, this.paint);
        }

        void text(Canvas canvas, String str, float f, float f2, float f3, int i, float f4) {
            weightedText(canvas, str, f, f2, f3, i, f4, this.bodyFace);
        }

        private void weightedText(Canvas canvas, String str, float f, float f2, float f3, int i, float f4, Typeface typeface) {
            this.paint.setColor(i);
            this.paint.setTextAlign(Paint.Align.CENTER);
            this.paint.setTextSize(f3);
            this.paint.setTypeface(typeface);
            float fMeasureText = this.paint.measureText(str);
            if (fMeasureText > f4) {
                this.paint.setTextSize((f3 * f4) / fMeasureText);
            }
            this.paint.setShadowLayer(2.0f, 0.0f, 1.0f, -1342177280);
            canvas.drawText(str, f, f2 - ((this.paint.ascent() + this.paint.descent()) / 2.0f), this.paint);
            this.paint.clearShadowLayer();
        }

        void label(Canvas canvas, String str, float f, float f2, int i) {
            text(canvas, str, this.C, f, f2, i, 316.0f);
        }

        private void title(Canvas canvas, String str, float f, float f2, int i) {
            weightedText(canvas, str, this.C, f, f2, i, 316.0f, this.titleFace);
        }

        void sprite(Canvas canvas, String str, int i, int i2, float f, float f2, float f3, float f4) {
            Picture pictureFrame = SisVectorHud.frame(str, i, i2);
            if (pictureFrame != null) {
                this.dst.set(f, f2, f3 + f, f4 + f2);
                this.vectorTint.setColorFilter(this.paint.getColorFilter());
                try {
                    SisVectorHud.drawPicture(canvas, pictureFrame, this.dst, this.vectorTint);
                    return;
                } finally {
                    this.vectorTint.setColorFilter(null);
                }
            }
            Bitmap bitmapFrame = this.hdSprites.frame(str, i, i2);
            if (bitmapFrame != null) {
                this.dst.set(f, f2, f3 + f, f4 + f2);
                this.paint.setColor(-590849);
                this.paint.setFilterBitmap(Main.NATIVE_OPENING_PREVIEW_BUILD);
                try {
                    canvas.drawBitmap(bitmapFrame, (Rect) null, this.dst, this.paint);
                    return;
                } finally {
                    this.paint.setFilterBitmap(false);
                    this.paint.setXfermode(null);
                }
            }
            originalSprite(canvas, str, i, i2, f, f2, f3, f4);
        }

        private void originalSprite(Canvas canvas, String str, int i, int i2, float f, float f2, float f3, float f4) {
            Bitmap bitmapImage = Main.this.image(str);
            if (bitmapImage == null) {
                return;
            }
            int height = bitmapImage.getHeight() / i2;
            this.src.set(Main.MENU, i * height, bitmapImage.getWidth(), (i + Main.PLAY) * height);
            this.dst.set(f, f2, f3 + f, f4 + f2);
            this.paint.setColor(-590849);
            this.paint.setFilterBitmap(false);
            canvas.drawBitmap(bitmapImage, this.src, this.dst, this.paint);
            this.paint.setXfermode(null);
        }

        void bind(float f, float f2, float f3, float f4, Runnable runnable) {
            this.bounds.add(new RectF(f, f2, f3 + f, f4 + f2));
            this.actions.add(runnable);
            this.playBindings.add(null);
        }

        void control(Canvas canvas, String str, float f, float f2, float f3, float f4, boolean z, TouchControls.Action action) {
            button(canvas, str, f, f2, f3, f4, z, new Runnable() { // from class: io.monazite.snakes.Main$Hud$$ExternalSyntheticLambda7
                @Override // java.lang.Runnable
                public final void run() {
                    // This is a touch binding; its menu action is intentionally empty.
                }
            });
            this.playBindings.set(this.playBindings.size() - 1, action);
        }

        void moveFocus(int i, int i2) {
            if(SisMenu.blocksMenuInput(Main.this))return;
            if (this.layoutScreen != Main.this.screen || this.bounds.isEmpty()) {
                return;
            }
            if (Main.this.screen == Main.SELECT && this.sisMenu != null
                    && this.sisMenu.moveSelectFocus(i, i2)) return;
            if (this.sisMenu!=null && this.sisMenu.adjustSoundFocus(i,i2))return;
            if (this.sisMenu!=null && this.sisMenu.moveLanguageFocus(i2))return;
            float[] fArr = new float[this.bounds.size()];
            float[] fArr2 = new float[this.bounds.size()];
            for (int i3 = Main.MENU; i3 < this.bounds.size(); i3 += Main.PLAY) {
                fArr[i3] = this.bounds.get(i3).centerX();
                fArr2[i3] = this.bounds.get(i3).centerY();
            }
            this.focus = TouchControls.moveFocus(fArr, fArr2, this.focusScreen == Main.this.screen ? this.focus : -1, i, i2);
            this.focusScreen = Main.this.screen;
            this.keyFocus = Main.NATIVE_OPENING_PREVIEW_BUILD;
            invalidate();
        }

        void confirmFocus() {
            if(SisMenu.blocksMenuInput(Main.this))return;
            if (this.layoutScreen != Main.this.screen || this.bounds.isEmpty()) {
                return;
            }
            int i = (this.focusScreen != Main.this.screen || this.focus < 0 || this.focus >= this.actions.size()) ? Main.MENU : this.focus;
            Main.this.sound("select2_1");
            this.actions.get(i).run();
            invalidate();
        }

        void button(Canvas canvas, String str, float f, float f2, float f3, float f4, boolean z, Runnable runnable) {
            buttonInk(canvas, str, f, f2, f3, f4, z, Main.this.screen != Main.PLAY && this.keyFocus && this.focusScreen == Main.this.screen && this.focus == this.actions.size());
            bind(f, f2, f3, f4, runnable);
        }

        private void buttonInk(Canvas canvas, String str, float f, float f2, float f3, float f4, boolean z, boolean z2) {
            rect(canvas, f, f2, f3, f4, 8.0f, (z || z2) ? -11276801 : -1352300647);
            rect(canvas, f + 1.0f, f2 + 1.0f, f3 - 2.0f, f4 - 2.0f, 7.0f, z ? -16748667 : -267706319);
            weightedText(canvas, str, f + (f3 / 2.0f), f2 + (f4 / 2.0f), z ? 17.0f : 15.0f, z ? -590849 : -2558209, f3 - 12.0f, this.actionFace);
        }

        void row(Canvas canvas, String str, float f, boolean z, Runnable runnable) {
            button(canvas, str, this.C - 122.0f, f, 244.0f, 41.0f, z, runnable);
        }

        void header(Canvas canvas, String str) {
            title(canvas, str, this.H * 0.16f, 24.0f, -590849);
            rect(canvas, this.C - 24.0f, (this.H * 0.16f) + 22.0f, 48.0f, 2.0f, 1.0f, -11276801);
        }

        void back(Canvas canvas) {
            String strT = Main.this.t(202);
            float f = this.H - 78.0f;
            final Main main = Main.this;
            row(canvas, strT, f, false, new Runnable() { // from class: io.monazite.snakes.Main$Hud$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    main.onBackPressed();
                }
            });
        }

        void list(Canvas canvas, int i, int i2, float f, float f2, float f3) {
            for (int i3 = i; i3 <= i2; i3 += Main.PLAY) {
                label(canvas, Main.this.t(i3), f + ((i3 - i) * f3), f2, -590849);
            }
        }

        void numbers(Canvas canvas, int i, float f, float f2, int i2, float f3) {
            for (int i3 = i2 - 1; i3 >= 0; i3--) {
                this.hudVectors.digit(canvas, i % Main.END, f + (i3 * f3), f2, f3, f3 * 0.94f, Main.MENU, 15);
                i /= Main.END;
            }
        }

        private void drawNativeDeathLives(Canvas canvas) {
            OriginalRespawnTimeline originalRespawnTimeline = Main.this.game.respawn;
            if (originalRespawnTimeline == null || originalRespawnTimeline.state != Main.END) {
                return;
            }
            if (originalRespawnTimeline.phase == Main.PAUSE || originalRespawnTimeline.phase == Main.SELECT) {
                RuntimeCamera.CanvasFit canvasFit = RuntimeCamera.canvasFit(this.W / this.H);
                float f = (1.0f - canvasFit.sx) * this.W * 0.5f;
                float f2 = ((1.0f - canvasFit.sy) - canvasFit.shiftY) * this.H * 0.5f;
                float f3 = canvasFit.sx * this.W;
                float f4 = canvasFit.sy * this.H;
                if (originalRespawnTimeline.phase != Main.SELECT) {
                    int iCenters = OriginalDeathLifeLayout.centers(originalRespawnTimeline.phase, originalRespawnTimeline.tickInPhase, originalRespawnTimeline.livesAfterDebit, 240, 320, this.deathLifeCenters);
                    if (iCenters <= 0) {
                        return;
                    }
                    float f5 = f3 / 240.0f;
                    float f6 = f4 / 320.0f;
                    for (int i = Main.MENU; i < iCenters; i += Main.PLAY) {
                        int[] iArr = this.deathLifeCenters;
                        int i2 = i * Main.INTRO;
                        sprite(canvas, "life", Main.MENU, Main.PLAY, f + ((iArr[i2] - 28) * f5), f2 + ((this.deathLifeCenters[i2 + Main.PLAY] - 8) * f6), f5 * 56.0f, f6 * 17.0f);
                    }
                    return;
                }
                drawNativeDeathScatter(canvas, originalRespawnTimeline.tickInPhase, f, f2, f3, f4);
            }
        }

        private void drawNativeDeathScatter(Canvas canvas, int i, float f, float f2, float f3, float f4) {
            if (this.deathLifeScatter == null) {
                Bitmap bitmapImage = Main.this.image("life");
                if (bitmapImage != null && bitmapImage.getWidth() == 56 && bitmapImage.getHeight() == 17) {
                    this.deathLifeSource = new int[952];
                    bitmapImage.getPixels(this.deathLifeSource, Main.MENU, bitmapImage.getWidth(), Main.MENU, Main.MENU, bitmapImage.getWidth(), bitmapImage.getHeight());
                    this.deathLifeLayer = new int[76800];
                    this.deathLifeScatter = Bitmap.createBitmap(240, 320, Bitmap.Config.ARGB_8888);
                } else {
                    return;
                }
            }
            if (i != this.deathLifeScatterTick) {
                OriginalDeathLifePixels.scatterArgb(this.deathLifeSource, this.deathLifeLayer, 240, 320, i);
                this.deathLifeScatter.setPixels(this.deathLifeLayer, Main.MENU, 240, Main.MENU, Main.MENU, 240, 320);
                this.deathLifeScatterTick = i;
            }
            this.paint.setColor(-1);
            this.paint.setFilterBitmap(false);
            this.paint.setXfermode(null);
            this.dst.set(f, f2, f + f3, f2 + f4);
            canvas.drawBitmap(this.deathLifeScatter, (Rect) null, this.dst, this.paint);
        }

        private void openingSprite(Canvas canvas, String str, int i, int i2, float f, float f2, float f3, float f4, int i3) {
            if (i3 < 0) {
                return;
            }
            if (i3 < 15) {
                if (this.openingShades[i3] == null) {
                    this.openingShades[i3] = new LightingColorFilter(1118481 * i3, Main.MENU);
                }
                this.paint.setColorFilter(this.openingShades[i3]);
            }
            try {
                sprite(canvas, str, i, i2, f, f2, f3, f4);
            } finally {
                this.paint.setColorFilter(null);
            }
        }

        private void originalClock(Canvas canvas, int i, float f, float f2, float f3, int i2) {
            if (this.viewport == null || i2 < 0) {
                return;
            }
            // Vector frames can use the entire box. Integer pixel scaling is for bitmap fallback only.
            if (SisVectorHud.frame("clock", i, 9) != null) {
                openingSprite(canvas, "clock", i, 9, f, f2, f3, f3, i2);
                return;
            }
            float fExtentPx = OriginalClockPlacement.extentPx(this.viewport.unit * f3);
            float f4 = fExtentPx / this.viewport.unit;
            float fSnapPx = (OriginalClockPlacement.snapPx(this.viewport.left + (this.viewport.unit * f), this.viewport.unit * f3, fExtentPx) - this.viewport.left) / this.viewport.unit;
            float fSnapPx2 = (OriginalClockPlacement.snapPx(this.viewport.top + (this.viewport.unit * f2), this.viewport.unit * f3, fExtentPx) - this.viewport.top) / this.viewport.unit;
            boolean zIsAntiAlias = this.paint.isAntiAlias();
            this.paint.setAntiAlias(false);
            try {
                openingSprite(canvas, "clock", Math.max(Main.MENU, Math.min(Main.COMPLETE, i)), Main.OVER, fSnapPx, fSnapPx2, f4, f4, i2);
            } finally {
                this.paint.setAntiAlias(zIsAntiAlias);
            }
        }

        private OpeningHudPlacement openingPlacement() {
            if (this.cachedOpeningPlacement == null || this.cachedOpeningPlacement.width != this.W || this.cachedOpeningPlacement.height != this.H) {
                this.cachedOpeningPlacement = new OpeningHudPlacement(this.W, this.H);
            }
            return this.cachedOpeningPlacement;
        }

        private void drawEvolver(Canvas canvas, float f, float f2, float f3, float f4, float f5) {
            sprite(canvas, "evolver_bar-empty", Main.MENU, Main.PLAY, f, f2, f3, f4);
            if (f5 <= 0.0f) {
                return;
            }
            int iSave = canvas.save();
            try {
                canvas.clipRect(f, f2, (VisualMotion.clamp(f5) * f3) + f, f2 + f4);
                sprite(canvas, "evolver_bar-full", Main.MENU, Main.PLAY, f, f2, f3, f4);
            } finally {
                canvas.restoreToCount(iSave);
            }
        }

        private void drawOpeningOverlay(Canvas c) {
          if(game.training || game.ending)return;
          OriginalIntro intro=game.runtimeCamera.chain.intro;
          int phase=intro.phase(), tick=intro.counter();
          if(game.bonus) {
            drawBonusOpeningOverlay(c,openingPlacement(),phase,tick);
            return;
          }
          int title=OriginalOpeningOverlay.titleShade(phase,tick);
          int guide=OriginalOpeningOverlay.hintShade(phase,tick);
          int seconds=OriginalOpeningOverlay.secondsShade(phase,tick);
          OpeningHudPlacement p=openingPlacement();
          if(OriginalOpeningOverlay.hasBar(game) && OriginalOpeningOverlay.evolverVisible(phase,tick))
            drawEvolver(c,p.barX,p.barY(phase,tick),p.barWidth(),p.barHeight(),
                OriginalOpeningOverlay.displayEvolverFill(phase,tick));
          if(OriginalOpeningOverlay.clockVisible(phase,tick)){
            int shade=phase==1?seconds:15;
            originalClock(c,OriginalOpeningOverlay.displayClockFrame(phase,tick),
                p.clockX(phase,tick),p.clockY(phase,tick),p.clockSize(phase,tick),shade);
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
                hudVectors.digit(c,value%10,OpeningTextSlots.DIGITS_LEFT+n*15,OpeningTextSlots.DIGITS_TOP,15,OpeningTextSlots.DIGITS_HEIGHT,0,seconds);
                value/=10;
              }
              openingLabel(c,t(OriginalOpeningOverlay.SECONDS),OpeningTextSlots.SECONDS,seconds);
              drawOpeningLives(c,phase,tick,game.lives);
            }
          }finally{c.restore();}
        }

        private void drawBonusOpeningOverlay(Canvas c, OpeningHudPlacement p, int phase, int tick) {
            int limit=Main.this.game.limit;
            if (BonusOpeningOverlay.clockVisible(phase,tick)) {
                originalClock(c,BonusOpeningOverlay.clockFrame(phase,tick,limit),
                        p.clockX(phase,tick),p.clockY(phase,tick),p.clockSize(phase,tick),
                        BonusOpeningOverlay.clockShade(phase,tick));
            }
            int title=BonusOpeningOverlay.titleShade(phase,tick);
            int time=BonusOpeningOverlay.timeShade(phase,tick);
            if (title<0 && time<0) return;
            int save=c.save();
            try {
                c.translate(p.originalLeft,p.originalTop);
                c.scale(p.scale,p.scale);
                c.clipRect(0,0,240,320);
                if (title>=0) {
                    int top=BonusOpeningOverlay.titleTop(phase);
                    bonusOpeningLabel(c,t(206),top,title,true);
                    bonusOpeningLabel(c,t(207),top+20,title,true);
                }
                if (time>=0) {
                    int value=BonusOpeningOverlay.seconds(phase,tick,limit);
                    int left=BonusOpeningOverlay.digitsLeft(phase);
                    int top=BonusOpeningOverlay.digitsTop(phase,tick);
                    for(int n=2;n>=0;n--,value/=10) {
                        hudVectors.digit(c,value%10,left+n*15,top+OpeningTextSlots.DIGIT_OFFSET,
                                15,OpeningTextSlots.DIGITS_HEIGHT,0,time);
                    }
                    bonusOpeningLabel(c,t(210),BonusOpeningOverlay.secondsTop(phase),time,false);
                }
            } finally { c.restoreToCount(save); }
        }

        private void bonusOpeningLabel(Canvas c,String value,int top,int shade,boolean title) {
            if (value.isEmpty()) return;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xff000000|(shade*0x111111));
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(title?titleFace:bodyFace);
            float size=title?11f:10f;
            paint.setTextSize(size);
            paint.setTextSize(size*Math.min(1f,216f/Math.max(1f,paint.measureText(value))));
            c.drawText(value,120f,top-paint.ascent(),paint);
        }

        private void drawOpeningLives(Canvas c,int phase,int tick,int lives) {
          if(lives<=0 || OriginalOpeningOverlay.lifeShade(phase,tick,0)<0) return;
          if(lives<=3){
            int count=OriginalDeathLifeLayout.centers(2,0,lives-1,240,320,deathLifeCenters);
            for(int i=0;i<count;i++){
              int shade=OriginalOpeningOverlay.lifeShade(phase,tick,i);
              if(shade>=0) openingSprite(c,"life",0,1,deathLifeCenters[2*i]-28,220,56,17,shade);
            }
            return;
          }
          int shade=OriginalOpeningOverlay.lifeShade(phase,tick,0);
          openingSprite(c,"life",0,1,75,220,56,17,shade);
          int number=OriginalOpeningOverlay.lifeNumber(phase,tick,lives);
          if(number>=0){
            int tint=0xff000000 | (shade*0x111111);
            int save=c.save();
            c.translate(134,220);
            c.scale(1.2f,1.2f);
            hudVectors.scoreMultiplier(c,number,0,0,MultiplierReadout.sourceWidth(
                MultiplierReadout.value(number).length()),tint);
            c.restoreToCount(save);
          }
        }

        private void openingLabel(Canvas canvas, String str, int i, int i2) {
            if (str.isEmpty()) {
                return;
            }
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor((i2 * 1118481) | (-16777216));
            this.paint.setTextAlign(Paint.Align.LEFT);
            this.paint.setTypeface(i <= Main.PLAY ? this.titleFace : this.bodyFace);
            this.paint.setTextSize(OpeningTextSlots.nominal(i));
            for (int i3 = Main.MENU; i3 < Main.PAUSE; i3 += Main.PLAY) {
                this.paint.getTextBounds(str, Main.MENU, str.length(), this.openingInk);
                float fFit = OpeningTextSlots.fit(i, this.openingInk.width(), this.openingInk.height(), this.paint.measureText(str));
                if (fFit >= 1.0f) {
                    break;
                }
                this.paint.setTextSize(this.paint.getTextSize() * fFit * 0.97f);
            }
            this.paint.getTextBounds(str, Main.MENU, str.length(), this.openingInk);
            if (OpeningTextSlots.fit(i, this.openingInk.width(), this.openingInk.height(), this.paint.measureText(str)) < 1.0f) {
                return;
            }
            canvas.drawText(str, OpeningTextSlots.x(this.openingInk.left, this.openingInk.right), OpeningTextSlots.baseline(i, this.openingInk.top, this.openingInk.bottom), this.paint);
        }

        private LinearGradient bottomStatusShade(float f) {
            if (f != this.shadeHeight || this.cachedStatusShade == null) {
                this.cachedStatusShade = new LinearGradient(0.0f, f - 108.0f, 0.0f, f, 2070, -1107294186, Shader.TileMode.CLAMP);
                this.shadeHeight = f;
            }
            return this.cachedStatusShade;
        }

        private void drawStatusScrimBeyondSafe(Canvas canvas) {
            if (this.insetScrimViewport != this.viewport) {
                this.insetScrimViewport = this.viewport;
                this.insetScrimCoverage = new StatusScrimCoverage(this.viewport);
            }
            StatusScrimCoverage statusScrimCoverage = this.insetScrimCoverage;
            if (statusScrimCoverage.hasExtension()) {
                if (statusScrimCoverage.top != this.insetScrimTop || statusScrimCoverage.bottom != this.insetScrimBottom) {
                    this.insetScrimTop = statusScrimCoverage.top;
                    this.insetScrimBottom = statusScrimCoverage.bottom;
                    this.insetScrimGradient = new LinearGradient(0.0f, statusScrimCoverage.top, 0.0f, statusScrimCoverage.bottom, 2070, -1107294186, Shader.TileMode.CLAMP);
                }
                this.insetScrimPaint.setShader(this.insetScrimGradient);
                if (statusScrimCoverage.left > 0.0f) {
                    canvas.drawRect(0.0f, statusScrimCoverage.top, statusScrimCoverage.left, statusScrimCoverage.bottom, this.insetScrimPaint);
                }
                if (statusScrimCoverage.right < statusScrimCoverage.width) {
                    canvas.drawRect(statusScrimCoverage.right, statusScrimCoverage.top, statusScrimCoverage.width, statusScrimCoverage.bottom, this.insetScrimPaint);
                }
                if (statusScrimCoverage.bottom < statusScrimCoverage.height) {
                    canvas.drawRect(0.0f, statusScrimCoverage.bottom, statusScrimCoverage.width, statusScrimCoverage.height, this.insetScrimPaint);
                }
            }
        }

        private Path wordShape(char c) {
            Path path = this.wordShapes[c];
            if (path != null) {
                return path;
            }
            Path path2 = new Path();
            path2.setFillType(Path.FillType.EVEN_ODD);
            String[] strArrSplit = OriginalWordHud.contours(c).split("/");
            int length = strArrSplit.length;
            for (int i = Main.MENU; i < length; i += Main.PLAY) {
                String str = strArrSplit[i];
                for (int i2 = Main.MENU; i2 < str.length(); i2 += Main.INTRO) {
                    float fCharAt = str.charAt(i2) - 'E';
                    float fCharAt2 = str.charAt(i2 + Main.PLAY) - 'E';
                    if (i2 == 0) {
                        path2.moveTo(fCharAt, fCharAt2);
                    } else {
                        path2.lineTo(fCharAt, fCharAt2);
                    }
                }
                path2.close();
            }
            this.wordShapes[c] = path2;
            return path2;
        }

        private void drawLetterWords(Canvas canvas) {
            float fMin = Math.min(this.W / 240.0f, (this.H - 210.0f) / 210.0f);
            if (fMin <= 0.0f) {
                return;
            }
            OriginalWordHud originalWordHud = Main.this.game.wordHud;
            float f = this.H * 0.47f;
            float f2 = fMin * 40.0f;
            drawLetterRow(canvas, originalWordHud.snakes, "snakes", f - f2, fMin);
            drawLetterRow(canvas, originalWordHud.nokia, "nokia", f + f2, fMin);
        }

        private void drawLetterRow(Canvas canvas, OriginalWordHud.Row row, String str, float f, float f2) {
            if (row.active()) {
                canvas.save();
                // The SIS SNAKES exit rotates and grows out of the row. Let
                // the play viewport clip it, not the static word-row band.
                if (row.nokia) {
                    float band = 39.0f * f2;
                    canvas.clipRect(4.0f, f - band, this.W - 4.0f, f + band);
                }
                float f4 = row.nokia ? 30.0f : 28.0f;
                float length = this.C - ((((str.length() - Main.PLAY) * f4) * f2) * 0.5f);
                for (int i = Main.MENU; i < str.length(); i += Main.PLAY) {
                    float fScale = (row.scale(i) * f2) / 4096.0f;
                    if (fScale != 0.0f) {
                        this.wordTransform.setScale(((float) row.widthFactor()) * fScale, fScale);
                        this.wordTransform.postRotate((((row.nokia ? Main.PLAY : -1) * row.angle) * 360.0f) / 4096.0f);
                        this.wordTransform.postTranslate((((i * f4) - row.shift()) * f2) + length, f);
                        wordShape(str.charAt(i)).transform(this.wordTransform, this.wordOutline);
                        this.wordInk.setStyle(Paint.Style.STROKE);
                        this.wordInk.setStrokeWidth(f2);
                        this.wordInk.setColor(row.tint(i));
                        canvas.drawPath(this.wordOutline, this.wordInk);
                    }
                }
                canvas.restore();
            }
        }

        private PlayStatusPlacement playStatus(float bottom) {
            if (this.cachedPlayStatus == null || this.cachedPlayStatus.columnWidth != this.W / 3.0f || this.cachedPlayStatus.centerY != bottom - 26.0f) {
                this.cachedPlayStatus = new PlayStatusPlacement(this.W, bottom);
            }
            return this.cachedPlayStatus;
        }

        private boolean livePlayStatus() {
            return game.livePlayStatus();
        }

        private boolean showLegacyPowerBadge() {
            return game.power != 0 && (game.power != Main.PLAY ||
                    (!livePlayStatus() && !game.dying() && game.respawn == null
                            && !game.done && !game.over));
        }

        private void drawPlayClock(Canvas c,PlayStatusPlacement p,float size) {
          originalClock(c,min(8,(int)(9*(1-game.time/game.limit))),
              p.clockLeft,p.clockTop,size,15);
        }

        private void drawPlayStatus(Canvas c,PlayStatusPlacement p){
          float clockSize=28;
          boolean live=livePlayStatus();
          drawPlayClock(c,p,clockSize);
          // The native live HUD (also used during the death flash) draws a
          // clock sprite, not the old Android fallback countdown digits.
          if (!live && !game.dying() && game.respawn==null) {
            hudVectors.remainingLabel(c,(int)ceil(game.time),p.clockLeft+clockSize+4,
                p.centerY,56,game.time<10?0xffff7451:white);
          } else if (live && game.power==Main.PLAY) {
            // Original SIS draws shield/window 32 pixels to the right of the 22-pixel clock's left edge.
            float nativeScale=clockSize/22f;
            float badgeX=p.clockLeft+32*nativeScale;
            float inset=2*nativeScale;
            sprite(c,"shield",((int)(game.visualClock*10f))%Main.LANG,Main.LANG,
                badgeX+inset,p.clockTop+inset,18*nativeScale,18*nativeScale);
            hudVectors.shieldWindow(c,badgeX,p.clockTop,nativeScale);
          }

          float scale=p.barScale;
          sprite(c,"health_normal",max(0,min(64,game.units)),65,
              p.healthLeft(),p.healthTop(),43*scale,9*scale);
          sprite(c,"boost",min(51,(int)(game.fuel*.51f)),52,
              p.boostLeft,p.boostTop,46*scale,14*scale);
        }

        private final Path cameraLens = new Path();
        private final Paint cameraInk = new Paint(Paint.ANTI_ALIAS_FLAG);
        {
            cameraInk.setColor(0xffe2f5ff);
            cameraLens.moveTo(5f,-3f);
            cameraLens.lineTo(11f,-6.5f);
            cameraLens.lineTo(11f,6.5f);
            cameraLens.lineTo(5f,3f);
            cameraLens.close();
        }

        private void drawPlayCamera(Canvas canvas) {
            float fPauseTop = GameViewport.pauseTop(this.H);
            control(canvas, "", 9.0f, fPauseTop, 42.0f, 41.0f, false, TouchControls.Action.CAMERA);
            int saved = canvas.save();
            canvas.translate(30f, fPauseTop + 20.5f);
            canvas.drawRoundRect(-11f, -7f, 3.5f, 7f, 2.5f, 2.5f, cameraInk);
            canvas.drawPath(cameraLens, cameraInk);
            canvas.restoreToCount(saved);
        }

        private static final float PAD_BOTTOM_MARGIN = 14f;
        private static final float PAD_AUX_HEIGHT = 48f, PAD_TURN_HEIGHT = 68f, PAD_GAP = 10f;
        private static final float PAD_HEIGHT = PAD_BOTTOM_MARGIN + 2*PAD_AUX_HEIGHT+PAD_TURN_HEIGHT+2*PAD_GAP;
        private final TouchControls.Action[] PAD_MIDDLE = {
                TouchControls.Action.HARD_LEFT, TouchControls.Action.SLOW,
                TouchControls.Action.BOOST, TouchControls.Action.HARD_RIGHT
        };
        private final Paint virtualPadInk = new Paint(Paint.ANTI_ALIAS_FLAG);

        private Path padPath(float... xy) {
            Path path=new Path();
            for(int i=0;i<xy.length;i+=2) {
                if (Float.isNaN(xy[i])) { path.moveTo(xy[i+2],xy[i+3]); i+=2; }
                else if(i==0) path.moveTo(xy[0],xy[1]);
                else path.lineTo(xy[i],xy[i+1]);
            }
            return path;
        }
        private final float penUp=Float.NaN;
        private final Path padTurn=padPath(-16,0,16,0,penUp,penUp,7,-9,16,0,7,9);
        private final Path padHard=padPath(-10,9,-10,-4,10,-4,penUp,penUp,3,-11,10,-4,3,3);
        private final Path padSpeed=padPath(-8,0,0,-7,8,0,penUp,penUp,-8,8,0,1,8,8);
        private final Path padEye=padPath(-12,0,-7,-5,0,-7,7,-5,12,0,7,5,0,7,-7,5,-12,0);
        private final Path padItem=padPath(0,-10,10,0,0,10,-10,0,0,-10,penUp,penUp,0,-4,0,4,penUp,penUp,-4,0,4,0);

        private void drawVirtualPadIcon(Canvas canvas, float cx, float cy, TouchControls.Action action, Paint ink) {
            int saved=canvas.save();
            canvas.translate(cx,cy);
            if (action==TouchControls.Action.CAMERA) {
                canvas.drawRoundRect(-11f,-7f,3.5f,7f,2.5f,2.5f,cameraInk);
                canvas.drawPath(cameraLens,cameraInk);
            } else if (action==TouchControls.Action.PAUSE) {
                canvas.drawRoundRect(-6f,-7f,-2f,7f,1f,1f,ink);
                canvas.drawRoundRect(2f,-7f,6f,7f,1f,1f,ink);
            } else {
                Path icon;
                switch(action) {
                    case LEFT: case RIGHT: icon=padTurn; break;
                    case HARD_LEFT: case HARD_RIGHT: icon=padHard; break;
                    case LOOK_LEFT: case LOOK_RIGHT: icon=padEye; break;
                    case BOOST: case SLOW: icon=padSpeed; break;
                    default: icon=padItem;
                }
                if (action==TouchControls.Action.LEFT || action==TouchControls.Action.HARD_LEFT
                        || action==TouchControls.Action.LOOK_LEFT)
                    canvas.scale(-1f,1f);
                if (action==TouchControls.Action.SLOW) canvas.scale(1f,-1f);
                ink.setStyle(Paint.Style.STROKE);
                ink.setStrokeWidth(icon==padTurn?3f:2f);
                canvas.drawPath(icon,ink);
                ink.setStyle(Paint.Style.FILL);
                if (icon==padEye) canvas.drawRoundRect(1f,-2.5f,6f,2.5f,2.5f,2.5f,ink);
            }
            canvas.restoreToCount(saved);
        }

        private void drawVirtualPadKey(Canvas canvas, float x, float y, float w, float h, TouchControls.Action action) {
            boolean primary=action==TouchControls.Action.LEFT || action==TouchControls.Action.RIGHT;
            boolean active=action==controls.speed() || action==controls.look()
                    || action==TouchControls.Action.ACTIVATE && game.power!=0;
            Paint ink=virtualPadInk;
            ink.setTypeface(titleFace);
            ink.setTextAlign(Paint.Align.CENTER);
            ink.setStyle(Paint.Style.FILL);
            ink.setColor(active?0xc237737f:primary?0xc0154852:0xa81b2f40);
            float radius=primary?12f:9f;
            canvas.drawRoundRect(x,y,x+w,y+h,radius,radius,ink);
            ink.setStyle(Paint.Style.STROKE);
            ink.setStrokeWidth(1.1f);
            ink.setColor(primary?0xdc73d1d9:0x998eadc0);
            canvas.drawRoundRect(x+.55f,y+.55f,x+w-.55f,y+h-.55f,radius,radius,ink);
            ink.setStyle(Paint.Style.FILL);
            ink.setColor(0xffe2f5ff);
            drawVirtualPadIcon(canvas,x+w*.5f,y+h*.5f,action,ink);
            bind(x,y,w,h,() -> {});
            playBindings.set(playBindings.size()-1,action);
        }

        private void drawVirtualPad(Canvas canvas) {
            float span=Math.min(W,540f), left=(W-span)*.5f+14f, right=left+span-28f;
            float bottom=H-PAD_BOTTOM_MARGIN-PAD_TURN_HEIGHT, mid=bottom-PAD_GAP-PAD_AUX_HEIGHT;
            float top=mid-PAD_GAP-PAD_AUX_HEIGHT;
            drawVirtualPadKey(canvas,left,top,48f,PAD_AUX_HEIGHT,TouchControls.Action.CAMERA);
            drawVirtualPadKey(canvas,left+56f,top,48f,PAD_AUX_HEIGHT,TouchControls.Action.LOOK_LEFT);
            drawVirtualPadKey(canvas,right-104f,top,48f,PAD_AUX_HEIGHT,TouchControls.Action.LOOK_RIGHT);
            drawVirtualPadKey(canvas,right-48f,top,48f,PAD_AUX_HEIGHT,TouchControls.Action.PAUSE);
            TouchControls.Action[] row=PAD_MIDDLE;
            float gap=10f;
            float middleKey=(right-left-(row.length-1)*gap)/row.length;
            for (int i=0;i<row.length;i++)
                drawVirtualPadKey(canvas,left+i*(middleKey+gap),mid,middleKey,PAD_AUX_HEIGHT,row[i]);
            float turn=(right-left-64f-24f)*.5f;
            drawVirtualPadKey(canvas,left,bottom,turn,PAD_TURN_HEIGHT,TouchControls.Action.LEFT);
            drawVirtualPadKey(canvas,W*.5f-32f,bottom,64f,PAD_TURN_HEIGHT,TouchControls.Action.ACTIVATE);
            drawVirtualPadKey(canvas,right-turn,bottom,turn,PAD_TURN_HEIGHT,TouchControls.Action.RIGHT);
        }

        void play(Canvas canvas) {
            String str;
            if (Main.this.game.hitTint > 0.0f) {
                rect(canvas, 0.0f, 0.0f, this.W, this.H, 0.0f, (((int) (VisualMotion.clamp((Main.this.game.hitTint * 60.0f) / 8.0f) * 69.0f)) << 24) | 16716820);
            }
            float f = this.H - 108.0f;
            this.paint.setColor(-1);
            this.paint.setShader(bottomStatusShade(this.H));
            canvas.drawRect(0.0f, f, this.W, this.H, this.paint);
            this.paint.setShader(null);
            boolean pad = Main.this.touchMode() == TouchMode.BUTTONS
                    && !game.wait && !game.done && !game.over && !game.dying() && game.respawn==null;
            if (pad) {
                drawVirtualPad(canvas);
            } else {
                drawPlayCamera(canvas);
                drawPlayPause(canvas);
            }
            OpeningHudPlacement openingHudPlacementOpeningPlacement = openingPlacement();
            float f2 = openingHudPlacementOpeningPlacement.playBarY;
            float fBarWidth = openingHudPlacementOpeningPlacement.barWidth();
            float fBarHeight = openingHudPlacementOpeningPlacement.barHeight();
            PlayScorePlacement score = new PlayScorePlacement(openingHudPlacementOpeningPlacement,game.score);
            numbers(canvas,game.score,score.digitsX,score.top,score.count,score.digitWidth);
            int multiplier=PlayScorePlacement.multiplier(game.multi);
            int saved=canvas.save();
            canvas.translate(score.multiX,score.multiTop);
            canvas.scale(score.multiScale,score.multiScale);
            hudVectors.scoreMultiplier(canvas,multiplier,0,0,
                    MultiplierReadout.sourceWidth(MultiplierReadout.value(multiplier).length()),0xffffffff);
            canvas.restoreToCount(saved);
            boolean hasBar=OriginalOpeningOverlay.hasBar(game);
            if (!game.dying() && game.respawn == null) {
                float scoreBaseline=livePlayStatus() ? score.top+OriginalHudVectors.digitInkBaseline(
                        score.digitWidth,score.digitWidth*.94f) : Float.NaN;
                this.recoveredEffects.overlay(game,canvas,this.hudVectors,this.W,this.H,
                        hasBar ? f2+fBarHeight : score.top+score.digitWidth*.94f,scoreBaseline);
            }
            if(hasBar) drawEvolver(canvas,openingHudPlacementOpeningPlacement.barX,f2,fBarWidth,fBarHeight,
                    Math.max(0f,1f-(float)game.progress/game.target));
            drawPlayStatus(canvas, playStatus(pad ? H-PAD_HEIGHT-5f : H));
            if (pad) f=H-PAD_HEIGHT-36f;
            if (Main.this.game.wait) {
                float f3 = this.H * 0.48f;
                float f4 = f3 - 28.0f;
                rect(canvas, this.C - 146.0f, f4, 292.0f, 58.0f, 12.0f, -1341581787);
                title(canvas, Main.this.pad(Main.this.chapter) + "    " + Main.this.t(Main.this.game.nameId), f3 - 5.0f, 19.0f, -590849);
                label(canvas, Main.this.tr("点此出发 · 中段左右转向", "Tap here to start · Touch a side to steer"), f3 + 17.0f, 12.0f, -11276801);
                bind(this.C - 100.0f, f4, 200.0f, 58.0f, new Runnable() { // from class: io.monazite.snakes.Main$Hud$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        // This is a touch binding; its menu action is intentionally empty.
                    }
                });
                this.playBindings.set(this.playBindings.size() - Main.PLAY, TouchControls.Action.START);
            }
            if (showLegacyPowerBadge()) {
                if (Main.this.game.power == Main.PLAY) {
                    str = "shield";
                } else {
                    str = Main.this.game.power == Main.INTRO ? "tunnel" : "tele";
                }
                sprite(canvas, str, ((int) (Main.this.game.visualClock * 10.0f)) % Main.LANG, Main.LANG, this.C + 82.0f, f + 18.0f, 18.0f, 18.0f);
            }
            if (Main.this.game.shield > 0.0f) {
                label(canvas, Main.this.t(385) + "  " + ((int) Math.ceil(Main.this.game.shield)), f - 13.0f, 16.0f, -11276801);
            }
            if (Main.this.game.toast > 0.0f && Main.this.game.shield == 0.0f) {
                if(game.notice==389) {
                    // SIS slot 4, RGB444 0x5f1. The notice stack is centred at H/4 + H/16.
                    float alpha=Math.min(1f,game.toast*Game.HZ/16f);
                    label(canvas,t(389),H*5f/16f,10f*openingHudPlacementOpeningPlacement.scale,
                            (Math.round(alpha*255f)<<24) | 0x55ff11);
                } else {
                    float fNoticeAlpha = VisualMotion.noticeAlpha(game.toast);
                    label(canvas,t(game.notice),(f-17f)-((1f-fNoticeAlpha)*5f),18f,
                            (((int)(fNoticeAlpha*255f))<<24) | 16186367);
                }
            }
            if (!Main.this.game.wait && !Main.this.game.dying()) {
                drawLetterWords(canvas);
            }
            drawNativeDeathLives(canvas);
        }

        void drawMenuHeaderShade(Canvas canvas) {
            SisMenu.background(Main.this, canvas);
        }

        void menuUI(Canvas canvas) {
            SisMenu.draw(Main.this, canvas);
        }

        void pager(Canvas canvas, final int i) {
            float f = this.H - 137.0f;
            button(canvas, "‹", this.C - 122.0f, f, 65.0f, 42.0f, false, new Runnable() { // from class: io.monazite.snakes.Main$Hud$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    Hud.this.m4lambda$pager$3$iomonazitesnakesMain$Hud(i);
                }
            });
            button(canvas, "›", this.C + 57.0f, f, 65.0f, 42.0f, false, new Runnable() { // from class: io.monazite.snakes.Main$Hud$$ExternalSyntheticLambda6
                @Override // java.lang.Runnable
                public final void run() {
                    Hud.this.m5lambda$pager$4$iomonazitesnakesMain$Hud(i);
                }
            });
            label(canvas, (Main.this.page + Main.PLAY) + " / " + i, f + 21.0f, 15.0f, -11276801);
            back(canvas);
        }

        /* renamed from: lambda$pager$3$io-monazite-snakes-Main$Hud, reason: not valid java name */
        /* synthetic */ void m4lambda$pager$3$iomonazitesnakesMain$Hud(int i) {
            Main.this.page = ((Main.this.page + i) - 1) % i;
        }

        /* renamed from: lambda$pager$4$io-monazite-snakes-Main$Hud, reason: not valid java name */
        /* synthetic */ void m5lambda$pager$4$iomonazitesnakesMain$Hud(int i) {
            Main.this.page = (Main.this.page + Main.PLAY) % i;
        }

        private void drawPlayPause(Canvas canvas) {
            control(canvas, "Ⅱ", GameViewport.pauseLeft(this.W), GameViewport.pauseTop(this.H), 42.0f, 41.0f, false, TouchControls.Action.PAUSE);
        }

        void drawCompletionOverlay(Canvas canvas) {
            drawCompletionOverlay(canvas, Main.NATIVE_OPENING_PREVIEW_BUILD);
        }

        private void drawCompletionOverlay(Canvas canvas, boolean z) {
            if (z) {
                drawPlayPause(canvas);
            } else {
                buttonInk(canvas, "Ⅱ", GameViewport.pauseLeft(this.W), GameViewport.pauseTop(this.H), 42.0f, 41.0f, false, false);
            }
            OrdinaryCompletionSequence ordinaryCompletionSequence = Main.this.game.completionScene;
            this.recoveredEffects.drawMultiplier(Main.this.game, canvas, this.W, this.H);
            if (ordinaryCompletionSequence.phase < Main.PAUSE) {
                return;
            }
            OpeningHudPlacement openingHudPlacementOpeningPlacement = openingPlacement();
            int iSave = canvas.save();
            try {
                canvas.translate(openingHudPlacementOpeningPlacement.originalLeft, openingHudPlacementOpeningPlacement.originalTop);
                canvas.scale(openingHudPlacementOpeningPlacement.scale, openingHudPlacementOpeningPlacement.scale);
                if (ordinaryCompletionSequence.phase == Main.PAUSE) {
                    completionTitle(canvas, Main.this.t(game.bonus ? 212 : 211), 84, ordinaryCompletionSequence.headerShade());
                    openingSprite(canvas, "clock", ordinaryCompletionSequence.preTransferClockFrame(), Main.OVER, 3.0f, 294.0f, 22.0f, 22.0f, 15);
                } else if (ordinaryCompletionSequence.phase == Main.SELECT) {
                    completionTitle(canvas, Main.this.t(213), 84, ordinaryCompletionSequence.headerShade());
                    openingSprite(canvas, "clock", ordinaryCompletionSequence.clockFrame(), Main.OVER, ordinaryCompletionSequence.clockX(), ordinaryCompletionSequence.clockY(), 22.0f, 22.0f, 15);
                    if (ordinaryCompletionSequence.transferQ() >= 16)
                        timeDigits(canvas, ordinaryCompletionSequence.displaySeconds(), ordinaryCompletionSequence.headerShade());
                } else {
                    completionTitle(canvas, Main.this.t(214), 84, ordinaryCompletionSequence.headerShade());
                    if (ordinaryCompletionSequence.transferQ() < 16) {
                        int iTransferQ = 15 - ordinaryCompletionSequence.transferQ();
                        if (ordinaryCompletionSequence.showTimeBonus) {
                            completionTitle(canvas, Main.this.t(213), 28, iTransferQ);
                            timeDigits(canvas, 0, iTransferQ);
                            openingSprite(canvas, "clock", 8, 9, OpeningTextSlots.CLOCK_LEFT,
                                    OpeningTextSlots.BONUS_TOP, 22f, 22f, iTransferQ);
                        }
                    }
                }
                if (ordinaryCompletionSequence.stageVisible()) {
                    completionDigits(canvas, ordinaryCompletionSequence.stageDisplay(), ordinaryCompletionSequence.stageX(), ordinaryCompletionSequence.stageY(), Main.HELP, ordinaryCompletionSequence.stageDigitWidth(), ordinaryCompletionSequence.stageShade());
                }
                if (ordinaryCompletionSequence.phase == Main.OPTIONS) {
                    completionDigits(canvas, ordinaryCompletionSequence.totalDisplay(), ordinaryCompletionSequence.totalX(), 153.0f, ordinaryCompletionSequence.totalDigits(), 25.0f, ordinaryCompletionSequence.totalShade());
                }
            } finally {
                canvas.restoreToCount(iSave);
            }
        }

        private void timeDigits(Canvas c, int seconds, int shade) {
            for (int n=2; n>=0; --n, seconds/=10)
                hudVectors.digit(c,seconds%10,OpeningTextSlots.DIGITS_LEFT+n*15,
                        OpeningTextSlots.BONUS_TOP+OpeningTextSlots.DIGIT_OFFSET,
                        15,OpeningTextSlots.DIGITS_HEIGHT,0,shade);
        }

        private void completionTitle(Canvas canvas, String str, int i, int i2) {
            if (str.isEmpty() || i2 <= 0) {
                return;
            }
            this.paint.setColor((i2 * 1118481) | (-16777216));
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setTypeface(this.titleFace);
            this.paint.setTextAlign(Paint.Align.CENTER);
            this.paint.setTextSize(20.0f);
            canvas.drawText(str, 120.0f, i, this.paint);
        }

        private void completionDigits(Canvas canvas, int i, float f, float f2, int i2, float f3, int i3) {
            int i4 = i;
            for (int i5 = i2 - 1; i5 >= 0; i5--) {
                this.hudVectors.digit(canvas, i4 % Main.END, f + (i5 * f3), f2, f3, f3 * 0.94f, Main.MENU, i3);
                i4 /= Main.END;
            }
        }

        private void drawDeathOverlay(Canvas canvas,boolean withBinding) {
            OriginalRespawnTimeline death=game.respawn;
            // SIS state 10 phase 0 keeps the clock sprite under the white flash.
            // Subsequent phases draw the lives effect instead of the live timer.
            if (death.state==10 && death.phase==0)
                drawPlayClock(canvas,playStatus(H),28f);
            drawNativeDeathLives(canvas);
            if (withBinding) drawPlayPause(canvas);
            else buttonInk(canvas,"Ⅱ",GameViewport.pauseLeft(W),GameViewport.pauseTop(H),
                    42f,41f,false,false);
        }

        void drawNativeTransitionInk(Canvas canvas, GameViewport gameViewport, boolean z) {
            int iSave = canvas.save();
            try {
                canvas.translate(gameViewport.left, gameViewport.top);
                canvas.scale(gameViewport.unit, gameViewport.unit);
                canvas.clipRect(0.0f, 0.0f, this.W, this.H);
                if (z) {
                    drawCompletionOverlay(canvas, false);
                } else if (SisTransitionPalette.deathActive(Main.this.game)) {
                    drawDeathOverlay(canvas,false);
                } else {
                    drawOpeningOverlay(canvas);
                }
            } finally {
                canvas.restoreToCount(iSave);
            }
        }

        private void drawEpiloguePostlude(Canvas c) {
            EpiloguePostlude p=Main.this.epiloguePostlude;
            float scale=Math.min(W/240f,H/320f);
            int save=c.save();
            c.translate((W-240f*scale)*.5f,(H-320f*scale)*.5f);
            c.scale(scale,scale);
            c.clipRect(0f,0f,240f,320f);
            if (p.credits()) {
                float y=320f-2f*p.creditsTick();
                for (int i=0;i<EpiloguePostlude.CREDITS_IDS.length;i++) {
                    String str=t(EpiloguePostlude.CREDITS_IDS[i]);
                    if (!EpiloguePostlude.hasCreditRow(i,str)) continue;
                    int row=EpiloguePostlude.rowHeight(i);
                    if (EpiloguePostlude.CREDITS_IDS[i]!=10 && y>=-row && y<320f)
                        text(c,str,120f,y,20f,Color.WHITE,226f);
                    y+=row;
                }
            } else {
                int levelShade=p.shadeAt(0),timeShade=p.shadeAt(16),scoreShade=p.shadeAt(32),fade=p.backdropShade();
                completionTitle(c,t(216),68,Math.min(levelShade,fade));
                drawEpilogueProgress(c,p.fill(),Math.min(levelShade,fade));
                if (timeShade>0) {
                    completionTitle(c,t(217),137,Math.min(timeShade,fade));
                    if (p.elapsedSeconds>=0)
                        completionDigits(c,p.elapsedDisplay(),49f,157f,7,20f,Math.min(timeShade,fade));
                    else completionTitle(c,"—",177,Math.min(timeShade,fade));
                }
                if (scoreShade>0) {
                    completionTitle(c,t(218),206,Math.min(scoreShade,fade));
                    completionDigits(c,p.scoreDisplay(),49f,226f,7,20f,Math.min(scoreShade,fade));
                }
            }
            c.restoreToCount(save);
        }

        private void drawEpilogueProgress(Canvas c,float fill,int shade) {
            if (shade<=0) return;
            android.graphics.Path outline=new android.graphics.Path();
            outline.moveTo(47,98);
            outline.lineTo(63,94);
            outline.lineTo(175,94);
            outline.lineTo(181,90);
            outline.lineTo(191,98);
            outline.lineTo(181,106);
            outline.lineTo(175,102);
            outline.lineTo(63,102);
            outline.close();
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xff000000|shade*0x090909);
            c.drawPath(outline,paint);
            if (fill>0f) {
                int save=c.save();
                c.clipRect(47f,90f,47f+144f*fill,107f);
                paint.setColor(0xff000000|shade*0x110000);
                c.drawPath(outline,paint);
                c.restoreToCount(save);
            }
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1f);
            paint.setColor(0xff000000|shade*0x111111);
            c.drawPath(outline,paint);
            paint.setStyle(Paint.Style.FILL);
        }

        private void drawSisEpilogue(Canvas canvas) {
            SisEpilogue end=Main.this.game.epilogue;
            RuntimeCamera.CanvasFit fit=RuntimeCamera.worldCanvas((float)getWidth()/getHeight());
            float sy=fit.sy*getHeight()/320f;
            float x=viewport.x(getWidth()*0.5f), top=(1f-fit.sy)*getHeight()*0.5f;
            if (end.phase==SisEpilogue.OPENING) {
                OriginalIntro intro=Main.this.game.runtimeCamera.chain.intro;
                int shade=SisEpilogue.openingInk(intro.phase(),intro.counter())*17;
                if (shade>0) {
                    int color=0xff000000|shade*0x010101;
                    String stage=Main.this.t(205).replace("%U","37");
                    String name=Main.this.t(Main.this.game.nameId);
                    text(canvas,stage,x,viewport.y(top+sy*10),13f*sy/unit,color,fit.sx*getWidth()/unit);
                    text(canvas,name,x,viewport.y(top+sy*29),13f*sy/unit,color,fit.sx*getWidth()/unit);
                }
                return;
            }
            int shade=end.ink()*17;
            if (shade>0) {
                int color=0xff000000|shade*0x010101;
                for(int j=0;j<end.lineCount();j++) {
                    String value=Main.this.t(end.lineId(j));
                    if (!value.startsWith("qtn_"))
                        text(canvas,value,x,viewport.y(top+sy*end.lineY(j)),13f*sy/unit,color,fit.sx*getWidth()/unit);
                }
            }
        }

        void panels(Canvas canvas) {
            SisMenu.draw(Main.this, canvas);
        }

        String langName(String str) throws NumberFormatException {
            int i = Integer.parseInt(str);
            if (i == 31) {
                return "简体中文";
            }
            if (i == 29 || i == 30) {
                return "繁體中文 " + str;
            }
            if (i == Main.PLAY) {
                return "English";
            }
            int i2 = i + 410;
            return i2 < Main.this.english.length ? Main.this.english[i2] : "S60 · " + str;
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            synchronized (Main.this) {
                long jNanoTime = System.nanoTime();
                float fMin = this.last == 0 ? Main.MENU : Math.min(0.09f, (jNanoTime - this.last) * 1.0E-9f);
                this.last = jNanoTime;
                if (this.viewport == null || this.viewport.pixelWidth != getWidth() || this.viewport.pixelHeight != getHeight()) {
                    if (this.viewport != null) {
                        Main.this.clearInput();
                    }
                    this.viewport = GameViewport.create(getWidth(), getHeight(), this.safeLeft, this.safeTop, this.safeRight, this.safeBottom);
                }
                if (this.viewport == null) {
                    return;
                }
                this.unit = this.viewport.unit;
                this.W = this.viewport.width;
                this.H = this.viewport.height;
                this.C = this.W / 2.0f;
                if (Main.this.screen == Main.PLAY) {
                    if (Main.this.game.completionActive() || (Main.this.game.runtimeCamera != null && Main.this.game.runtimeCamera.opening())) {
                        Main.this.game.advanceEffectClock(fMin);
                    } else {
                        Main.this.game.advanceVisual(fMin);
                        if (Main.this.game.runtimeCamera != null) {
                            Main.this.game.runtimeCamera.update(Main.this.game, fMin, Main.this.camera, Main.this.presentationElapsed(Main.this.game) >= 0);
                        }
                    }
                    if (Main.this.game.over) {
                        Main.this.finishGameOver();
                    }
                    if (Main.this.screen == Main.PLAY && Main.this.game.done && !Main.this.game.completionActive()) {
                        Main.this.clearInput();
                        Main.this.screen = Main.COMPLETE;
                    }
                } else if ((Main.this.screen == 0 || Main.this.screen == Main.INTRO || Main.this.screen == Main.SELECT)) {
                    Main.this.game.clock += fMin;
                    Main.this.game.visualClock += fMin;
                    if (Main.this.screen == Main.INTRO) {
                        Iterator<Game.Rule> it = Main.this.game.rules.iterator();
                        while (it.hasNext()) {
                            Game.Rule next = it.next();
                            if (next.on && next.mode == 't' && Main.this.game.clock >= next.deadline) {
                                Main.this.game.fire(next, Main.MENU);
                            }
                        }
                    }
                }
                if (Main.this.screen == Main.PLAY) {
                    Game playing = Main.this.game;
                    // Native palette composites already cover the entire surface. Do not
                    // paint the normal HUD's inset extension over a cutscene afterwards.
                    if (playing != null && !playing.done && !playing.over
                            && !playing.completionActive() && !SisTransitionPalette.deathActive(playing)
                            && (playing.runtimeCamera == null || !playing.runtimeCamera.opening())) {
                        drawStatusScrimBeyondSafe(canvas);
                    }
                } else if (Main.this.epiloguePostlude!=null) {
                    canvas.drawColor(Color.BLACK);
                    if (Main.this.epiloguePostlude.credits()) drawMenuHeaderShade(canvas);
                } else {
                    if (!Main.this.showingSisEpilogue()) drawMenuHeaderShade(canvas);
                }
                canvas.translate(this.viewport.left, this.viewport.top);
                canvas.scale(this.unit, this.unit);
                canvas.clipRect(0.0f, 0.0f, this.W, this.H);
                this.bounds.clear();
                this.actions.clear();
                this.playBindings.clear();
                this.layoutScreen = Main.this.screen;
                if (Main.this.screen == Main.PLAY) {
                    if (Main.this.scene != null && Main.this.scene.nativeTransition(Main.this.game)) {
                        if (Main.this.game.completionActive() || SisTransitionPalette.deathActive(Main.this.game)) {
                            bind(GameViewport.pauseLeft(this.W), GameViewport.pauseTop(this.H), 42.0f, 41.0f, new Runnable() { // from class: io.monazite.snakes.Main$Hud$$ExternalSyntheticLambda2
                                @Override // java.lang.Runnable
                                public final void run() {
                                    // This is a touch binding; its menu action is intentionally empty.
                                }
                            });
                            this.playBindings.set(this.playBindings.size() - Main.PLAY, TouchControls.Action.PAUSE);
                        }
                    } else if (Main.this.game.completionActive()) {
                        drawCompletionOverlay(canvas);
                    } else if (SisTransitionPalette.deathActive(Main.this.game)) {
                        drawDeathOverlay(canvas,true);
                    } else if (Main.this.game.runtimeCamera == null || !Main.this.game.runtimeCamera.opening()) {
                        play(canvas);
                    } else {
                        drawOpeningOverlay(canvas);
                    }
                } else {
                    if (Main.this.epiloguePostlude!=null) drawEpiloguePostlude(canvas);
                    else if (Main.this.epilogueMapActive()) drawSisEpilogue(canvas);
                    else panels(canvas);
                }
                Main.this.syncWorldClock();
                if (SisMenu.world(Main.this)) Main.this.gl.requestRender();
                if (Main.this.running && (Main.this.screen == Main.PLAY || Main.this.screen == 0 || Main.this.screen == Main.INTRO || Main.this.screen == Main.SELECT || Main.this.showingSisEpilogue())) {
                    postInvalidateOnAnimation();
                }
            }
        }

        private boolean cinematicTouchStream;
        private Game cinematicTarget;
        private Cinematic cinematicPhase;
        private OrdinaryCompletionSequence.ConfirmWindow cinematicConfirmWindow;
        private int cinematicPointer;
        private long cinematicDownMs;
        private float cinematicX, cinematicY;

        private boolean cinematicTouch(MotionEvent event, int action) {
            if (action == MotionEvent.ACTION_DOWN) {
                cinematicTouchStream = false;
                cinematicTarget = null;
                Cinematic phase = Main.this.cinematic();
                if (phase == null || viewport == null) return false;
                float x = viewport.x(event.getX(0)), y = viewport.y(event.getY(0));
                if (x < 0 || y < 0 || x >= W || y >= H) return false;
                // A visible pause button remains a button, not a skip zone.
                if (layoutScreen == PLAY) {
                    for (int i = playBindings.size()-1; i >= 0; --i) {
                        if (playBindings.get(i) == TouchControls.Action.PAUSE && bounds.get(i).contains(x,y))
                            return false;
                    }
                }
                cinematicTouchStream = true;
                cinematicTarget = Main.this.game;
                cinematicPhase = phase;
                cinematicConfirmWindow = phase == Cinematic.SETTLEMENT
                        ? cinematicTarget.completionScene.confirmWindow() : null;
                cinematicPointer = event.getPointerId(0);
                cinematicDownMs = event.getEventTime();
                cinematicX = x;
                cinematicY = y;
                return true;
            }
            if (!cinematicTouchStream) return false;
            if (action == MotionEvent.ACTION_CANCEL) {
                cinematicTarget = null;
                cinematicTouchStream = false;
            } else if (action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_POINTER_UP) {
                cinematicTarget = null;
            } else if (action == MotionEvent.ACTION_MOVE || action == MotionEvent.ACTION_UP) {
                int index = event.findPointerIndex(cinematicPointer);
                if (cinematicTarget != null && (index < 0 || viewport == null
                        || Math.abs(viewport.x(event.getX(index))-cinematicX) > 12f
                        || Math.abs(viewport.y(event.getY(index))-cinematicY) > 12f)) cinematicTarget = null;
                if (action == MotionEvent.ACTION_UP) {
                    Game target = cinematicTarget;
                    cinematicTarget = null;
                    cinematicTouchStream = false;
                    if (target != null && event.getEventTime()-cinematicDownMs <= 300L) {
                        Main.this.skipCinematic(target,cinematicPhase,cinematicConfirmWindow);
                    }
                }
            }
            return true;
        }

        private void dispatchSwipe(int owner, TouchControls.Action action, boolean provisional) {
            if (provisional && isSwipeSpeed(action)) Main.this.game.editUnfinishedTouchTurn(owner,0);
            Main.this.playSwipeRelease(owner,action);
        }

        private static final long SELECT_TITLE_HOLD_MS=600L;
        private boolean selectTitleStream;
        private Game selectTitleTarget;
        private int selectTitlePointer;
        private long selectTitleDownMs;
        private float selectTitleX,selectTitleY;
        private final Runnable selectTitleHold=()->{
            synchronized (Main.this) { finishSelectTitlePress(); }
        };

        private void cancelSelectTitlePress() {
            if (this.selectTitleTarget==null) return;
            this.selectTitleTarget=null;
            Main.this.worldHandler.removeCallbacks(this.selectTitleHold);
        }

        private void finishSelectTitlePress() {
            Game target=this.selectTitleTarget;
            cancelSelectTitlePress();
            if (target!=null && target==Main.this.game && Main.this.running && Main.this.screen==Main.SELECT
                    && !SisMenu.blocksMenuInput(Main.this)) Main.this.unlockSelectionPreview();
        }

        private boolean selectTitleTouch(MotionEvent event,int action) {
            if (action==MotionEvent.ACTION_DOWN) {
                cancelSelectTitlePress();
                this.selectTitleStream=false;
                if (Main.this.screen!=Main.SELECT || Main.this.selectionPreviewUnlocked()
                        || this.viewport==null || this.layoutScreen!=Main.SELECT || this.sisMenu==null
                        || !Main.this.running) return false;
                float x=this.viewport.x(event.getX(0)),y=this.viewport.y(event.getY(0));
                if (!this.sisMenu.selectTitleHit(x,y)) return false;
                this.selectTitleStream=true;
                this.selectTitleTarget=Main.this.game;
                this.selectTitlePointer=event.getPointerId(0);
                this.selectTitleX=x;
                this.selectTitleY=y;
                this.selectTitleDownMs=event.getEventTime();
                Main.this.worldHandler.postDelayed(this.selectTitleHold,SELECT_TITLE_HOLD_MS);
            } else if (this.selectTitleStream) {
                if (action==MotionEvent.ACTION_CANCEL || action==MotionEvent.ACTION_POINTER_DOWN
                        || this.selectTitleTarget!=Main.this.game || Main.this.screen!=Main.SELECT) {
                    cancelSelectTitlePress();
                }
                if (this.selectTitleTarget!=null) {
                    int at=event.findPointerIndex(this.selectTitlePointer);
                    if (at<0 || this.viewport==null || movedOffSelectTitle(event,at)) cancelSelectTitlePress();
                }
                if (action==MotionEvent.ACTION_UP) {
                    if (event.getEventTime()-this.selectTitleDownMs>=SELECT_TITLE_HOLD_MS) finishSelectTitlePress();
                    else cancelSelectTitlePress();
                }
                if (action==MotionEvent.ACTION_UP || action==MotionEvent.ACTION_CANCEL) this.selectTitleStream=false;
                return true;
            }
            return this.selectTitleStream;
        }

        private boolean movedOffSelectTitle(MotionEvent event,int at) {
            for (int j=0;j<=event.getHistorySize();j++) {
                float x=this.viewport.x(j==event.getHistorySize()?event.getX(at):event.getHistoricalX(at,j));
                float y=this.viewport.y(j==event.getHistorySize()?event.getY(at):event.getHistoricalY(at,j));
                float dx=x-this.selectTitleX,dy=y-this.selectTitleY;
                if (dx*dx+dy*dy>64f) return true;
            }
            return false;
        }

        private boolean languageDragCandidate,languageDragging;
        private float languageDragY;

        private boolean languageDrag(MotionEvent e,int action) {
            if (action==MotionEvent.ACTION_DOWN) {
                languageDragging=false;
                languageDragCandidate=Main.this.screen==Main.LANG && sisMenu!=null && viewport!=null
                        && sisMenu.languageListContains(viewport.x(e.getX()),viewport.y(e.getY()));
                if (languageDragCandidate)languageDragY=viewport.y(e.getY());
                return false; // keep normal tap activation for language items
            }
            if(!languageDragCandidate || viewport==null || sisMenu==null || Main.this.screen!=Main.LANG)return false;
            if(action==MotionEvent.ACTION_MOVE){
                float y=viewport.y(e.getY()),height=sisMenu.languageRowHeight();
                int rows=(int)((languageDragY-y)/height);
                if(rows!=0){
                    languageDragging=true;
                    menuTouches.clear();
                    sisMenu.shiftLanguage(rows);
                    languageDragY-=rows*height;
                }
            }
            boolean consume=languageDragging;
            if(action==MotionEvent.ACTION_UP || action==MotionEvent.ACTION_CANCEL) {
                languageDragCandidate=false;
                languageDragging=false;
            }
            return consume;
        }

        @Override // android.view.View
        public boolean onTouchEvent(MotionEvent motionEvent) {
            synchronized (Main.this) {
                int actionMasked = motionEvent.getActionMasked();
                if (SisMenu.blocksMenuInput(Main.this)) {
                    cancelSelectTitlePress();
                    this.selectTitleStream=false;
                    return true;
                }
                if (selectTitleTouch(motionEvent,actionMasked)) return true;
                if (languageDrag(motionEvent,actionMasked)) return true;
                if (cinematicTouch(motionEvent,actionMasked)) return true;
                if (Main.this.epiloguePostlude!=null && Main.this.showingSisEpilogue()) {
                    if (actionMasked==android.view.MotionEvent.ACTION_UP) Main.this.leaveEpiloguePostlude();
                    return true;
                }
                if (actionMasked == Main.PAUSE) {
                    TouchControls.Action actionSpeed = Main.this.controls.speed();
                    TouchControls.Action actionLook = Main.this.controls.look();
                    Main.this.controls.releaseTouch();
                    this.menuTouches.clear();
                    this.playTouches.clear();
                    this.swipeTouch.clear();
                    this.swipeSpeedRelease.clear();
                    if (Main.this.game != null) {
                        Main.this.game.cancelTouchTurns();
                        Main.this.applyHolds(actionSpeed, actionLook);
                    }
                    invalidate();
                    return Main.NATIVE_OPENING_PREVIEW_BUILD;
                }
                int actionIndex = motionEvent.getActionIndex();
                int pointerId = motionEvent.getPointerId(actionIndex);
                if (this.viewport == null) {
                    return Main.NATIVE_OPENING_PREVIEW_BUILD;
                }
                float fX = this.viewport.x(motionEvent.getX(actionIndex));
                float fY = this.viewport.y(motionEvent.getY(actionIndex));
                TouchMode touchMode = Main.this.touchMode();
                boolean useSwipe = Main.this.screen == Main.PLAY && touchMode != TouchMode.BUTTONS;
                if (actionMasked == 0 || actionMasked == Main.OPTIONS) {
                    if (useSwipe && actionMasked == Main.OPTIONS) this.swipeTouch.multitouch();
                    if (this.swipeSpeedRelease.remove(pointerId)!=null) Main.this.releaseInput(pointerId);
                    if (this.layoutScreen == Main.this.screen || Main.this.screen == Main.PLAY) {
                        for (int size = this.layoutScreen == Main.this.screen ? this.bounds.size() - Main.PLAY : -1; size >= 0; size--) {
                            RectF rectF = this.bounds.get(size);
                            if (rectF.contains(fX, fY)) {
                                if (Main.this.screen == Main.PLAY) {
                                    if (useSwipe) this.swipeTouch.cancelTapsForButton();
                                    TouchControls.Action action = this.playBindings.get(size);
                                    if (action != null) {
                                        if (Main.this.touchMode() == TouchMode.BUTTONS)
                                            startVirtualPadTouch(pointerId, action, fX, fY, motionEvent.getEventTime(), rectF);
                                        else startPlayTouch(pointerId, action, fX, fY, motionEvent.getEventTime());
                                    }
                                } else if (actionMasked == 0) {
                                    this.keyFocus = false;
                                    this.menuTouches.put(Integer.valueOf(pointerId), new MenuTouch(rectF, Main.this.screen, this.actions.get(size)));
                                }
                                invalidate();
                                return Main.NATIVE_OPENING_PREVIEW_BUILD;
                            }
                        }
                        if (useSwipe) {
                            Game stage=Main.this.game;
                            if (stage!=null && !stage.done && !stage.over && !stage.dying()
                                    && (stage.runtimeCamera==null || !stage.runtimeCamera.opening())
                                    && fX>=0 && fX<this.W && fY>=0 && fY<this.H) {
                                TouchControls.Action fast=touchMode==TouchMode.TAP
                                        ?SwipeTouch.fastTap(fX,this.W):null;
                                if (stage.wait && fast==null) Main.this.playPress(pointerId, TouchControls.Action.START);
                                else {
                                    this.swipeTouch.down(pointerId,fX,fY,motionEvent.getEventTime(),
                                            motionEvent.getPointerCount()==1,touchMode==TouchMode.SWIPE);
                                    if (fast!=null)
                                        this.swipeTouch.fastTapAttempted(pointerId,Main.this.playPress(pointerId,fast));
                                }
                            }
                            invalidate();
                            return Main.NATIVE_OPENING_PREVIEW_BUILD;
                        }
                    } else {
                        return Main.NATIVE_OPENING_PREVIEW_BUILD;
                    }
                } else if (actionMasked == Main.INTRO) {
                    for (int i = Main.MENU; i < motionEvent.getPointerCount(); i += Main.PLAY) {
                        int id=motionEvent.getPointerId(i);
                        if (useSwipe) {
                            TouchControls.Action swipe=this.swipeTouch.move(id,this.viewport.x(motionEvent.getX(i)),this.viewport.y(motionEvent.getY(i)));
                            if (swipe!=null) {
                                dispatchSwipe(id,swipe,this.swipeTouch.provisionalTurn(id));
                                if (isSwipeSpeed(swipe)) this.swipeTouch.speedStarted(id,Main.this.game.ticks);
                            }
                        }
                        PlayTouch playTouch = this.playTouches.get(Integer.valueOf(id));
                        if (playTouch != null) {
                            playTouch.track(this.viewport.x(motionEvent.getX(i)), this.viewport.y(motionEvent.getY(i)));
                        }
                    }
                } else if (actionMasked == Main.PLAY || actionMasked == Main.HELP) {
                    int speedTick=useSwipe?this.swipeTouch.speedTick(pointerId):-1;
                    boolean provisional=useSwipe && this.swipeTouch.provisionalTurn(pointerId);
                    TouchControls.Action swipe=useSwipe?this.swipeTouch.up(pointerId,fX,fY,this.W,this.H,motionEvent.getEventTime()):null;
                    if (isSwipeSpeed(swipe)) {
                        dispatchSwipe(pointerId,swipe,provisional);
                        speedTick=Main.this.game.ticks;
                    }
                    if (speedTick>=0 && Main.this.game.ticks<speedTick+MIN_SWIPE_SPEED_TICKS)
                        this.swipeSpeedRelease.put(pointerId,speedTick+MIN_SWIPE_SPEED_TICKS);
                    else Main.this.releaseInput(pointerId);
                    if (swipe!=null && !isSwipeSpeed(swipe)) dispatchSwipe(pointerId,swipe,provisional);
                    PlayTouch playTouchRemove = this.playTouches.remove(Integer.valueOf(pointerId));
                    if (playTouchRemove != null && Main.this.screen == Main.PLAY && playTouchRemove.target == Main.this.game) {
                        playTouchRemove.track(fX, fY);
                        if (playTouchRemove.virtualBounds != null) {
                            if (playTouchRemove.virtualBounds.contains(fX,fY) && !playTouchRemove.dragged)
                                Main.this.playPress(pointerId,playTouchRemove.action);
                        } else if (playTouchRemove.tapTurn != null) {
                            if (TouchControls.shortSideRelease(motionEvent.getEventTime() - playTouchRemove.downMs, playTouchRemove.dragged, playTouchRemove.heldStarted, !(fX < 0.0f || fX >= this.W || fY < 0.0f || fY >= Math.min(this.H, this.H - 108.0f)))) {
                                Main.this.playPress(pointerId, playTouchRemove.tapTurn);
                            }
                        } else if (!TouchControls.delayedSideHold(playTouchRemove.action) && !playTouchRemove.dragged) {
                            Main.this.playPress(pointerId, playTouchRemove.action);
                        }
                    }
                    if (Main.this.playTouchStream && Main.this.screen == Main.PLAY && Main.this.game != null) {
                        if (actionMasked == Main.PLAY) {
                            Main.this.game.finishTouchTurns();
                        } else {
                            Main.this.game.finishTouchPointer(pointerId);
                        }
                    }
                    MenuTouch menuTouchRemove = this.menuTouches.remove(Integer.valueOf(pointerId));
                    if (menuTouchRemove != null && Main.this.screen == menuTouchRemove.screen && menuTouchRemove.bounds.contains(fX, fY)) {
                        Main.this.sound("select2_1");
                        if(this.sisMenu==null || !this.sisMenu.adjustSoundTouch(menuTouchRemove.action,fX))
                            menuTouchRemove.action.run();
                        performClick();
                    }
                }
                invalidate();
                return Main.NATIVE_OPENING_PREVIEW_BUILD;
            }
        }

        @Override // android.view.View
        public boolean performClick() {
            return super.performClick();
        }
    }
}
