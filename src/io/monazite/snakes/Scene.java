package io.monazite.snakes;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.util.Log;
import io.monazite.snakes.BoardGeometry;
import io.monazite.snakes.Game;
import io.monazite.snakes.OriginalFloorSurface;
import io.monazite.snakes.OriginalLiveOpeningBody;
import io.monazite.snakes.OriginalPickupRetirement;
import io.monazite.snakes.RuntimeCamera;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/* loaded from: classes.dex */
final class Scene implements GLSurfaceView.Renderer {
    int activeFace;
    private boolean cacheOrdinaryFloor;
    float cameraAhead;
    float cameraBack;
    float cameraDistance;
    Game cameraGame;
    float cameraOrtho;
    float cameraPeek;
    private int completionLightUniform;
    int count;
    private Game deathTerrainOwner;
    private OriginalRespawnTimeline deathTerrainSequence;
    private boolean deathTerrainWritten;
    int drawFace;
    int fog;
    int height;
    RuntimeCamera historyCamera;
    int historyDecay;
    int historyH;
    boolean historyNative;
    int historyPos;
    int historyProgram;
    int historySampler;
    int historyTex;
    int historyW;
    int historyX;
    int historyY;
    final Main host;
    float lastClock;
    int lineCount;
    int mat;
    int modelView;
    boolean nativeFaceWorld;
    boolean nativeTerrainPass;
    RuntimeCamera original;
    RuntimeCamera.CanvasFit originalCanvas;
    int program;
    Game renderedGame;
    int rgb;
    int ribBias;
    int ribCount;
    boolean ribStencil;
    boolean rigidSnakeColumns;
    int selectionFace;
    Game selectionGame;
    RuntimeCamera selectionGeometry;
    boolean selectionPreview;
    private float terrainFadeRadius;
    private float terrainFadeRow;
    private final SisPresentationMath.Horizon horizon = new SisPresentationMath.Horizon();
    private boolean useHorizon;
    private final SisTerrainDistance sisRange=new SisTerrainDistance();
    private boolean nativeGroundRange, inGroundCell, emissiveGround, actorHorizon;

    boolean localTile(Game game,int dx,int dz) {
        // The extended horizon repeats the floor, never the player's trail.
        int half=game.n/2;
        return !useHorizon || (dx>=-half && dx<game.n-half && dz>=-half && dz<game.n-half);
    }

    private void prepareHorizon() {
        useHorizon = terrainFadeRadius > 0f && original != null && !selectionPreview
                && original.terrain.mode == 2 && original.chain.camera.mode != 0
                && horizon.configure(vp, terrainFadeRow, terrainFadeRadius);
    }

    private boolean placeHorizonItem(long[] registers, int x, int z, int size) {
        if (!horizon.place(Float.intBitsToFloat((int)registers[x]),
                Float.intBitsToFloat((int)registers[z]),size)) return false;
        registers[x]=Float.floatToRawIntBits(horizon.itemX);
        registers[z]=Float.floatToRawIntBits(horizon.itemZ);
        return true;
    }

    private float terrainShade(float x, float z) {
        return useHorizon ? horizon.shade(x, z)
                : SisPresentationMath.fade(x+(original==null ? 0f : original.curvedFadeOffsetX),
                        z+(original==null ? 0f : original.curvedFadeOffsetZ), terrainFadeRow, terrainFadeRadius);
    }

    boolean terrainWire;
    Canvas transitionCanvas;
    Bitmap transitionHud;
    int transitionHudTex;
    private int briefingTex,briefingWidth,briefingHeight;
    private boolean briefingMaster;
    private final BriefingCamera briefingCamera = new BriefingCamera();
    Object transitionInkOwner;
    GameViewport transitionInkViewport;
    int transitionMode;
    int transitionPos;
    int transitionProgram;
    volatile boolean transitionReady;
    int transitionSampler;
    int transitionStep;
    int vertex;
    int width;
    int worldBeforeSnake;
    private static final FloorCorners SQUARE_FLOOR = new FloorCorners(false);
    private static final FloorCorners HEX_FLOOR = new FloorCorners(true);
    static final float[] X = {0.866f, 0.0f, -0.866f, -0.866f, 0.0f, 0.866f, 0.866f};
    static final float[] Z = {0.5f, 1.0f, 0.5f, -0.5f, -1.0f, -0.5f, 0.5f};
    static final int[] TAIL_EDGE = {2, 7, 4, 9};
    static final String[] FX_NAMES = {"pickup_explosion", "wall_explosion", "snake_explosion", "seeker_explode", "sheild_explosion", "tunnel_explosion", "teleport_explosion"};
    static final int[] FX_COLORS = {11206451, 14822334, 16726304, 16758816, 3272191, 16758835, 15958783};
    final float[] vp = new float[16];
    final float[] view = new float[16];
    final float[] proj = new float[16];
    float[] data = new float[1800000];
    FloatBuffer buf = ByteBuffer.allocateDirect(this.data.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
    final Map<String, Mesh> models = new HashMap();
    final float[] previewExtents = new float[4];
    int historyTick = -1;
    final SisTransitionPalette transitionPalette = new SisTransitionPalette();
    int transitionInkTick = -1;
    final int[] historyName = new int[1];
    final FloatBuffer historyQuad = ByteBuffer.allocateDirect(32).order(ByteOrder.nativeOrder()).asFloatBuffer();
    float[] lines = new float[65536];
    FloatBuffer lineBuf = ByteBuffer.allocateDirect(this.lines.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
    int previousScreen = -1;
    final float[] orthoProj = new float[16];
    int[] previewPathColors = new int[0];
    private final PreviewWhiteChannels previewWhite = new PreviewWhiteChannels();
    BoardGeometry.Curve curve = new BoardGeometry.Curve(2, 32, 1, 0);
    final float[] projected = new float[3];
    private final float[] floorProjection = new float[Math.max(SQUARE_FLOOR.xz.length, HEX_FLOOR.xz.length) * 2];
    final float[] tri = new float[9];
    private final float[] energyPoint = new float[3];
    private final float[] retiredTriangle = new float[9];
    final ArrayList<OriginalPickupRetirement.Burst> submittedBursts = new ArrayList<>();
    final float[] part = new float[45];
    float[] ribData = new float[768];
    FloatBuffer ribBuf = ByteBuffer.allocateDirect(this.ribData.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
    final float[] snakePartWorld = new float[45];
    final float[] snakePartBasis = new float[60];
    private final float[] faceVertexWorld = new float[45];
    private final OriginalSegmentPresentation segmentPresentation = new OriginalSegmentPresentation();
    private final OriginalSegmentPresentation curvedWallPresentation = new OriginalSegmentPresentation(true);

    static boolean edgeMapCellExists(Game game, int i, int i2) {
        return i >= 0 && i < game.n && i2 >= 0 && i2 < game.n;
    }

    boolean boundedBoard() {
        return (this.original == null || this.original.terrain.mode == 2) ? false : true;
    }

    float renderDx(Game game, int i, int i2) {
        if (this.original != null) {
            return TerrainChart.relativeX(game, i, i2, !this.selectionPreview && this.original.terrain.mode == 2);
        }
        return (this.selectionPreview || this.curve.curved()) ? game.x(i) - game.x(i2) : game.dx(i, i2);
    }

    float renderDz(Game game, int i, int i2) {
        if (this.original != null) {
            return TerrainChart.relativeZ(game, i, i2, !this.selectionPreview && this.original.terrain.mode == 2);
        }
        return this.selectionPreview ? game.z(i) - game.z(i2) : game.dz(i, i2);
    }

    static final class Mesh {
        final int[] face;
        final int frames;
        final float[] v;
        final int verts;

        Mesh(ByteBuffer byteBuffer) {
            byteBuffer.order(ByteOrder.LITTLE_ENDIAN);
            byteBuffer.getInt();
            this.frames = byteBuffer.getInt();
            this.verts = byteBuffer.getInt();
            this.v = new float[this.frames * this.verts * 3];
            for (int i = 0; i < this.v.length; i++) {
                this.v[i] = byteBuffer.getFloat();
            }
            this.face = new int[byteBuffer.getInt() * 3];
            for (int i2 = 0; i2 < this.face.length; i2++) {
                this.face[i2] = byteBuffer.getInt() * 3;
            }
        }
    }

    Scene(Main main) throws IOException {
        this.host = main;
        AssetManager assets = main.getAssets();
        try {
            for (String str : assets.list("original")) {
                if (str.endsWith(".bix")) {
                    DataInputStream dataInputStream = new DataInputStream(assets.open("original/" + str));
                    try {
                        byte[] bArr = new byte[dataInputStream.available()];
                        dataInputStream.readFully(bArr);
                        this.models.put(str.substring(0, str.length() - 4), new Mesh(ByteBuffer.wrap(bArr)));
                        dataInputStream.close();
                    } finally {
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    int shader(int i, String str) {
        int iGlCreateShader = GLES20.glCreateShader(i);
        GLES20.glShaderSource(iGlCreateShader, str);
        GLES20.glCompileShader(iGlCreateShader);
        int[] iArr = new int[1];
        GLES20.glGetShaderiv(iGlCreateShader, 35713, iArr, 0);
        if (iArr[0] == 0) {
            throw new IllegalStateException(GLES20.glGetShaderInfoLog(iGlCreateShader));
        }
        return iGlCreateShader;
    }

    @Override // android.opengl.GLSurfaceView.Renderer
    public void onSurfaceCreated(GL10 gl10, EGLConfig eGLConfig) {
        briefingTex=0;
        this.program = GLES20.glCreateProgram();
        GLES20.glAttachShader(this.program, shader(35633, "uniform mat4 m, mv; uniform float f,sisAdd; uniform int ribBias; attribute vec3 p,c; varying lowp vec3 shade; void main(){gl_Position=m*vec4(p,1.); if(ribBias==1 && gl_Position.w>.13) {float w=gl_Position.w; float nearW=max(.13,w-.999755859375);gl_Position.z-=.25*(w/nearW-1.);} if(ribBias==2)gl_Position.z-=.01041412; float fade=smoothstep(f*.5,f,-(mv*vec4(p,1.)).z);shade=mix(mix(c,vec3(0.),fade),vec3(1.),sisAdd);}"));
        GLES20.glAttachShader(this.program, shader(35632, "precision mediump float; varying lowp vec3 shade; void main(){gl_FragColor=vec4(shade,1.);}"));
        GLES20.glLinkProgram(this.program);
        int[] iArr = new int[1];
        GLES20.glGetProgramiv(this.program, 35714, iArr, 0);
        if (iArr[0] == 0) {
            throw new IllegalStateException(GLES20.glGetProgramInfoLog(this.program));
        }
        GLES20.glUseProgram(this.program);
        this.mat = GLES20.glGetUniformLocation(this.program, "m");
        this.fog = GLES20.glGetUniformLocation(this.program, "f");
        this.completionLightUniform = GLES20.glGetUniformLocation(this.program, "sisAdd");
        this.modelView = GLES20.glGetUniformLocation(this.program, "mv");
        this.ribBias = GLES20.glGetUniformLocation(this.program, "ribBias");
        int[] iArr2 = new int[1];
        GLES20.glGetIntegerv(3415, iArr2, 0);
        this.ribStencil = iArr2[0] > 0;
        this.modelView = GLES20.glGetUniformLocation(this.program, "mv");
        this.vertex = GLES20.glGetAttribLocation(this.program, "p");
        this.rgb = GLES20.glGetAttribLocation(this.program, "c");
        GLES20.glEnable(2929);
        GLES20.glDepthFunc(515);
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        this.historyTex = 0;
        this.historyTick = -1;
        this.historyCamera = null;
        ((Buffer) this.historyQuad).clear(); // context can be recreated on the same Scene
        this.historyQuad.put(new float[]{-1.0f, -1.0f, 1.0f, -1.0f, -1.0f, 1.0f, 1.0f, 1.0f});
        ((Buffer) this.historyQuad).position(0); // client-array pointers read from Buffer.position
        int[] range = new int[2], bits = new int[1];
        GLES20.glGetShaderPrecisionFormat(GLES20.GL_FRAGMENT_SHADER, GLES20.GL_HIGH_FLOAT,
                range, 0, bits, 0);
        // ES2 allows fragment highp to be absent. Preserve the old qualifier on
        // those devices, and always match the varying across the two stages.
        boolean preciseUv = bits[0] > 0;
        this.historyProgram = GLES20.glCreateProgram();
        GLES20.glAttachShader(this.historyProgram, shader(GLES20.GL_VERTEX_SHADER,
                SisTransitionPalette.vertexShader(preciseUv)));
        GLES20.glAttachShader(this.historyProgram, shader(GLES20.GL_FRAGMENT_SHADER,
                SisTransitionPalette.historyFragmentShader(preciseUv)));
        GLES20.glLinkProgram(this.historyProgram);
        int[] iArr3 = new int[1];
        GLES20.glGetProgramiv(this.historyProgram, 35714, iArr3, 0);
        if (iArr3[0] == 0) {
            throw new IllegalStateException(GLES20.glGetProgramInfoLog(this.historyProgram));
        }
        this.historyPos = GLES20.glGetAttribLocation(this.historyProgram, "p");
        this.historySampler = GLES20.glGetUniformLocation(this.historyProgram, "oldColor");
        this.historyDecay = GLES20.glGetUniformLocation(this.historyProgram, "decay");
        this.transitionReady = false;
        this.transitionHudTex = 0;
        this.transitionInkOwner = null;
        this.transitionPalette.reset();
        try {
            initTransitionProgram(preciseUv);
        } catch (RuntimeException e) {
            this.transitionProgram = 0;
            Log.w("Snakes", "Cutscene shader unavailable", e);
        }
    }

    private void initTransitionProgram(boolean preciseUv) {
        int iShader = shader(GLES20.GL_VERTEX_SHADER, SisTransitionPalette.vertexShader(preciseUv));
        int iShader2 = shader(GLES20.GL_FRAGMENT_SHADER, SisTransitionPalette.fragmentShader(preciseUv));
        int iGlCreateProgram = GLES20.glCreateProgram();
        GLES20.glAttachShader(iGlCreateProgram, iShader);
        GLES20.glAttachShader(iGlCreateProgram, iShader2);
        GLES20.glLinkProgram(iGlCreateProgram);
        GLES20.glDeleteShader(iShader);
        GLES20.glDeleteShader(iShader2);
        int[] iArr = new int[1];
        GLES20.glGetProgramiv(iGlCreateProgram, 35714, iArr, 0);
        if (iArr[0] == 0) {
            GLES20.glDeleteProgram(iGlCreateProgram);
            this.transitionProgram = 0;
            return;
        }
        this.transitionProgram = iGlCreateProgram;
        this.transitionPos = GLES20.glGetAttribLocation(iGlCreateProgram, "p");
        this.transitionSampler = GLES20.glGetUniformLocation(iGlCreateProgram, "source");
        this.transitionMode = GLES20.glGetUniformLocation(iGlCreateProgram, "mode");
        this.transitionStep = GLES20.glGetUniformLocation(iGlCreateProgram, "stepId");
    }

    @Override // android.opengl.GLSurfaceView.Renderer
    public void onSurfaceChanged(GL10 gl10, int i, int i2) {
        boolean z = false;
        this.transitionReady = false;
        if (this.transitionHudTex != 0) {
            this.historyName[0] = this.transitionHudTex;
            GLES20.glDeleteTextures(1, this.historyName, 0);
            this.transitionHudTex = 0;
        }
        if (this.transitionHud != null) {
            this.transitionHud.recycle();
            this.transitionHud = null;
            this.transitionCanvas = null;
        }
        this.transitionInkOwner = null;
        this.historyNative = false;
        this.width = i;
        this.height = i2;
        sisRange.viewport(i,i2);
        GLES20.glViewport(0, 0, i, i2);
        if (this.historyTex != 0) {
            this.historyName[0] = this.historyTex;
            GLES20.glDeleteTextures(1, this.historyName, 0);
        }
        this.historyTex = 0;
        this.historyTick = -1;
        this.historyCamera = null;
        if (i > 0 && i2 > 0) {
            this.originalCanvas = RuntimeCamera.worldCanvas((float) i / i2);
            this.historyX = 0;
            this.historyY = 0;
            this.historyW = i;
            this.historyH = i2;
            int[] iArr = new int[1];
            GLES20.glGetIntegerv(3379, iArr, 0);
            if (this.transitionProgram != 0 && i <= iArr[0] && i2 <= iArr[0]) {
                z = true;
            }
            this.transitionReady = z;
        }
    }

    boolean nativeTransition(Game game) {
        GameViewport gameViewport = this.host.hud == null ? null : this.host.hud.viewport;
        if (this.transitionReady && gameViewport != null && gameViewport.pixelWidth == this.width && gameViewport.pixelHeight == this.height && this.host.screen == 1 && game != null && !game.training && !game.ending) {
            if (game.completionActive() || SisTransitionPalette.deathActive(game)) {
                return true;
            }
            if (game.runtimeCamera != null && game.runtimeCamera.opening()) {
                return true;
            }
        }
        return false;
    }

    private boolean prepareTransitionInk(Game game, Object obj, int i) {
        GameViewport gameViewport = this.host.hud.viewport;
        if (this.transitionInkOwner == obj && this.transitionInkTick == i && this.transitionInkViewport == gameViewport) {
            return true;
        }
        try {
            if (this.transitionHud == null) {
                this.transitionHud = Bitmap.createBitmap(this.width, this.height, Bitmap.Config.ARGB_8888);
                this.transitionHud.setDensity(0);
                this.transitionCanvas = new Canvas(this.transitionHud);
            }
            this.transitionHud.eraseColor(0);
            this.host.hud.drawNativeTransitionInk(this.transitionCanvas, gameViewport, game.completionActive());
            boolean z = this.transitionHudTex == 0;
            if (z) {
                GLES20.glGenTextures(1, this.historyName, 0);
                this.transitionHudTex = this.historyName[0];
            }
            GLES20.glActiveTexture(33984);
            GLES20.glBindTexture(3553, this.transitionHudTex);
            if (!z) {
                GLUtils.texSubImage2D(3553, 0, 0, 0, this.transitionHud);
            } else {
                GLES20.glTexParameteri(3553, 10241, 9728);
                GLES20.glTexParameteri(3553, 10240, 9728);
                GLES20.glTexParameteri(3553, 10242, 33071);
                GLES20.glTexParameteri(3553, 10243, 33071);
                GLUtils.texImage2D(3553, 0, this.transitionHud, 0);
            }
            GLES20.glBindTexture(3553, 0);
            if (this.transitionHudTex != 0 && GLES20.glGetError() == 0) {
                this.transitionInkOwner = obj;
                this.transitionInkTick = i;
                this.transitionInkViewport = gameViewport;
                return true;
            }
        } catch (OutOfMemoryError | RuntimeException e) {
            Log.w("Snakes", "Cutscene composite unavailable", e);
        }
        this.transitionReady = false;
        this.host.hud.postInvalidate();
        return false;
    }

    private void releaseBriefingTile() {
        if(briefingTex==0)return;
        historyName[0]=briefingTex;
        GLES20.glDeleteTextures(1,historyName,0);
        briefingTex=0;
    }

    // Render one device-resolution copy of the menu vector on the GL thread.
    // During the orbit only the tile positions change.
    void prepareBriefingTile(SisMenu menu,boolean master,int w,int h) {
        if(briefingTex!=0 && briefingWidth==w && briefingHeight==h && briefingMaster==master)return;
        releaseBriefingTile();
        briefingWidth=w;
        briefingHeight=h;
        briefingMaster=master;
        Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        try {
            b.setDensity(Bitmap.DENSITY_NONE);
            menu.paintTile(new Canvas(b),w,h);
            GLES20.glGenTextures(1,historyName,0);
            briefingTex=historyName[0];
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,briefingTex);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_MAG_FILTER,GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_MIN_FILTER,GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_WRAP_S,GLES20.GL_CLAMP_TO_EDGE);
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_WRAP_T,GLES20.GL_CLAMP_TO_EDGE);
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D,0,b,0);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,0);
        } finally { b.recycle(); }
    }

    void drawBriefingTile(int left,int top) {
        GLES20.glViewport(left,height-top-briefingHeight,briefingWidth,briefingHeight);
        drawTransitionTexture(briefingTex,SisTransitionPalette.INK,0);
    }

    private void drawTransitionTexture(int i, int i2, int i3) {
        GLES20.glDisable(2929);
        if (i2 == 9) {
            GLES20.glEnable(3042);
            GLES20.glBlendFunc(1, 771);
        }
        GLES20.glUseProgram(this.transitionProgram);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, i);
        GLES20.glUniform1i(this.transitionSampler, 0);
        GLES20.glUniform1i(this.transitionMode, i2);
        GLES20.glUniform1i(this.transitionStep, i3);
        GLES20.glEnableVertexAttribArray(this.transitionPos);
        GLES20.glVertexAttribPointer(this.transitionPos, 2, 5126, false, 8, (Buffer) this.historyQuad);
        GLES20.glDrawArrays(5, 0, 4);
        GLES20.glDisableVertexAttribArray(this.transitionPos);
        GLES20.glBindTexture(3553, 0);
        if (i2 == 9) {
            GLES20.glDisable(3042);
        }
        GLES20.glEnable(2929);
        GLES20.glUseProgram(this.program);
    }

    void drawHistory(boolean z) {
        GLES20.glViewport(this.historyX, this.historyY, this.historyW, this.historyH);
        GLES20.glDisable(2929);
        GLES20.glUseProgram(this.historyProgram);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.historyTex);
        GLES20.glUniform1i(this.historySampler, 0);
        GLES20.glUniform1i(this.historyDecay, z ? 1 : 0);
        GLES20.glEnableVertexAttribArray(this.historyPos);
        GLES20.glVertexAttribPointer(this.historyPos, 2, 5126, false, 8, (Buffer) this.historyQuad);
        GLES20.glDrawArrays(5, 0, 4);
        GLES20.glDisableVertexAttribArray(this.historyPos);
        GLES20.glEnable(2929);
        GLES20.glViewport(0, 0, this.width, this.height);
        GLES20.glUseProgram(this.program);
    }

    void captureHistory(int i) {
        GLES20.glActiveTexture(33984);
        if (this.historyTex == 0) {
            GLES20.glGenTextures(1, this.historyName, 0);
            this.historyTex = this.historyName[0];
            GLES20.glBindTexture(3553, this.historyTex);
            GLES20.glTexParameteri(3553, 10241, 9728);
            GLES20.glTexParameteri(3553, 10240, 9728);
            GLES20.glTexParameteri(3553, 10242, 33071);
            GLES20.glTexParameteri(3553, 10243, 33071);
            GLES20.glTexImage2D(3553, 0, 6408, this.historyW, this.historyH, 0, 6408, 5121, null);
        } else {
            GLES20.glBindTexture(3553, this.historyTex);
        }
        GLES20.glCopyTexSubImage2D(3553, 0, 0, 0, this.historyX, this.historyY, this.historyW, this.historyH);
        GLES20.glBindTexture(3553, 0);
        this.historyTick = i;
    }

    private static final class FloorCorners {
        final int[] indirect;
        final int[] xz;

        final boolean[] outer;
        FloorCorners(boolean hex) {
            OriginalFloorSurface.Mesh mesh=OriginalFloorSurface.ordinary(hex);
            int[] iArr = new int[mesh.xz.length];
            this.indirect = new int[mesh.xz.length / 2];
            int i = 0;
            for (int i2 = 0; i2 < mesh.xz.length; i2 += 2) {
                int i3 = 0;
                while (i3 < i && (iArr[i3] != mesh.xz[i2] || iArr[i3 + 1] != mesh.xz[i2 + 1])) {
                    i3 += 2;
                }
                if (i3 == i) {
                    int i4 = i + 1;
                    iArr[i] = mesh.xz[i2];
                    i = i4 + 1;
                    iArr[i4] = mesh.xz[i2 + 1];
                }
                this.indirect[i2 / 2] = i3 * 2;
            }
            this.xz = Arrays.copyOf(iArr, i);
            outer=new boolean[i/2]; int[] rim=BoardGeometry.terrainRim(hex);
            for(int k=0;k<i;k+=2) for(int j=0;j<rim.length;j+=2)
                if(xz[k]==rim[j] && xz[k+1]==rim[j+1])outer[k/2]=true;
        }
    }

    void v(float f, float f2, float f3, int i, float f4) {
        if (!inGroundCell && this.terrainFadeRadius > 0.0f) {
            f4 *= terrainShade(f, f3);
        }
        project(f, f2, f3);
        emitWorld(this.projected[0], this.projected[1], this.projected[2], i, f4);
    }

    void emitWorld(float f, float f2, float f3, int i, float f4) {
        if(inGroundCell){
            int depth=SisTerrainDistance.depth(vp,f,f2,f3);
            sisRange.triW[sisRange.triN++]=depth;
            if(!emissiveGround)i=SisTerrainDistance.rgb(i,sisRange.fogAt(depth));
        }
        // A near-straddling triangle may be clipped into two triangles.
        if (this.count + (inGroundCell?24:6) > this.data.length) {
            this.data = Arrays.copyOf(this.data, this.data.length * 2);
            this.buf = ByteBuffer.allocateDirect(this.data.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        }
        float[] fArr = this.data;
        int i2 = this.count;
        this.count = i2 + 1;
        fArr[i2] = f;
        float[] fArr2 = this.data;
        int i3 = this.count;
        this.count = i3 + 1;
        fArr2[i3] = f2;
        float[] fArr3 = this.data;
        int i4 = this.count;
        this.count = i4 + 1;
        fArr3[i4] = f3;
        float[] fArr4 = this.data;
        int i5 = this.count;
        this.count = i5 + 1;
        float f5 = f4 / 255.0f;
        fArr4[i5] = Math.min(1.0f, ((i >> 16) & 255) * f5);
        float[] fArr5 = this.data;
        int i6 = this.count;
        this.count = i6 + 1;
        fArr5[i6] = Math.min(1.0f, ((i >> 8) & 255) * f5);
        float[] fArr6 = this.data;
        int i7 = this.count;
        this.count = i7 + 1;
        fArr6[i7] = Math.min(1.0f, (i & 255) * f5);
        if(inGroundCell && sisRange.triN==3){sisRange.triN=0;count=sisRange.finishTriangle(data,count);}
    }

    void project(float f, float f2, float f3) {
        float fY;
        if (this.nativeTerrainPass && !this.selectionPreview) {
            fY = f2 * BoardGeometry.normal(this.drawFace, this.activeFace);
        } else {
            fY = BoardGeometry.y(f2, this.drawFace, this.activeFace);
        }
        if (this.nativeFaceWorld) {
            fY *= RuntimeCamera.faceNormal(this.activeFace);
        }
        float f4 = fY;
        if (this.original == null) {
            this.curve.project(f, f4, f3, this.projected);
        } else {
            this.original.world(this.renderedGame, f, f4, f3, this.projected);
        }
    }

    // 3db04..3df68: 90% inset. 4082c disables fog for the five fixed grays.
    private boolean hasCellRims;

    void occupiedRim(float x, float z, boolean hex, int shade) {
        if (shade == 0) return;
        hasCellRims = true;
        int[] rim = BoardGeometry.terrainRim(hex);
        float scale = 0.9f / 8192f;
        for (int i=0; i<rim.length; i+=2) {
            int j=(i+2)%rim.length;
            lineV(x+rim[i]*scale,0,z+rim[i+1]*scale,shade);
            lineV(x+rim[j]*scale,0,z+rim[j+1]*scale,shade);
        }
    }

    void lineV(float f, float f2, float f3) {
        lineV(f, f2, f3, 0);
    }

    private void lineV(float f, float f2, float f3, int rimShade) {
        lineV(f, f2, f3, rimShade, 8);
    }

    private void lineV(float f, float f2, float f3, int rimShade, int wireGray) {
        if (this.lineCount + 6 > this.lines.length) {
            this.lines = Arrays.copyOf(this.lines, this.lines.length * 2);
            this.lineBuf = ByteBuffer.allocateDirect(this.lines.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        }
        project(f, f2 + (rimShade>0 ? 250f/8192f : 0.007f), f3);
        float[] fArr = this.lines;
        int i = this.lineCount;
        this.lineCount = i + 1;
        fArr[i] = this.projected[0];
        float[] fArr2 = this.lines;
        int i2 = this.lineCount;
        this.lineCount = i2 + 1;
        fArr2[i2] = this.projected[1];
        float[] fArr3 = this.lines;
        int i3 = this.lineCount;
        this.lineCount = i3 + 1;
        fArr3[i3] = this.projected[2];
        final float fFade;
        final int nativeDepth=inGroundCell?SisTerrainDistance.depth(vp,projected[0],projected[1],projected[2]):0;
        if(inGroundCell) {
            fFade=rimShade>0?rimShade/15f:emissiveGround?wireGray/15f:sisWireFogGray(sisRange.fogAt(nativeDepth),wireGray);
        } else if (rimShade > 0) {
            fFade = rimShade / 15f;
        } else if (this.original != null && !this.selectionPreview && this.original.chain.camera.mode != 0) {
            // SIS primitive 0x121 fogs each endpoint from projected W, not board-edge distance.
            // Use the same VP row already supplied to GL. RGB444 gray 0x888 is shaded before
            // raster interpolation, as in 0x8f3c/0x8fe0. Native orthographic uses a fixed W.
            float depth = vp[3] * projected[0] + vp[7] * projected[1] + vp[11] * projected[2] + vp[15];
            int depthQ12 = (int) Math.floor(depth * 4096.0);
            fFade = sisWireGray(depthQ12, wireGray) * (terrainFadeRadius>0f ? terrainShade(f,f3) : 1f);
        } else {
            fFade = SisPresentationMath.fade(f, f3, this.terrainFadeRow, this.terrainFadeRadius) * (wireGray / 15f);
        }
        float[] fArr4 = this.lines;
        int i4 = this.lineCount;
        this.lineCount = i4 + 1;
        fArr4[i4] = fFade;
        float[] fArr5 = this.lines;
        int i5 = this.lineCount;
        this.lineCount = i5 + 1;
        fArr5[i5] = fFade;
        float[] fArr6 = this.lines;
        int i6 = this.lineCount;
        this.lineCount = i6 + 1;
        fArr6[i6] = fFade;
        if(inGroundCell)lineCount=sisRange.finishLine(lines,lineCount,nativeDepth);
    }

    static float sisWireGray(int depthQ12) {
        return sisWireGray(depthQ12, 8);
    }

    private static float sisWireGray(int depthQ12, int wireGray) {
        // 0x24954: default distance 0x28000 / initial F178=16793, native fixed reciprocal.
        // 0x6920: near clip 0xc00; 0x6eb6c: clamp RGB444 lookup index to 0..15.
        return sisWireFogGray(SisTerrainDistance.fog(depthQ12),wireGray);
    }

    private static float sisWireFogGray(int fogNibble, int wireGray) {
        return (((fogNibble << 12) / 15) * wireGray >> 12) / 15.0f;
    }

    void edge(float f, float f2, float f3, float f4, float f5, float f6) {
        if (this.terrainWire) {
            lineV(f, f5, f2);
            lineV(f3, f6, f4);
        }
    }

    void quad(float f, float f2, float f3, float f4, float f5, int i, float f6) {
        v(f, f5, f2, i, f6);
        v(f3, f5, f2, i, f6);
        v(f3, f5, f4, i, f6);
        v(f, f5, f2, i, f6);
        v(f3, f5, f4, i, f6);
        v(f, f5, f4, i, f6);
    }

    void tile(float f, float f2, float f3, float f4, int i, float f5, boolean z) {
        if (!z) {
            float f6 = f - f4;
            float f7 = f2 - f4;
            float f8 = f + f4;
            edge(f6, f7, f8, f7, f3, f3);
            float f9 = f2 + f4;
            edge(f8, f7, f8, f9, f3, f3);
            edge(f8, f9, f6, f9, f3, f3);
            edge(f6, f9, f6, f7, f3, f3);
            if (!this.terrainWire) {
                quad(f6, f7, f8, f9, f3, i, f5);
                return;
            }
            return;
        }
        float f10 = f4 * 1.1547f;
        int i2 = 0;
        while (i2 < 6) {
            int i3 = i2 + 1;
            edge(f + (X[i2] * f10), f2 + (Z[i2] * f10), f + (X[i3] * f10), f2 + (Z[i3] * f10), f3, f3);
            if (!this.terrainWire) {
                v(f, f3, f2, i, f5);
                v(f + (X[i2] * f10), f3, f2 + (Z[i2] * f10), i, f5);
                v(f + (X[i3] * f10), f3, f2 + (Z[i3] * f10), i, f5);
            }
            i2 = i3;
        }
    }

    void side(float f, float f2, float f3, float f4, float f5, float f6, int i, float f7) {
        edge(f, f2, f, f2, f5, f6);
        edge(f, f2, f3, f4, f5, f5);
        if (this.terrainWire) {
            return;
        }
        float f8 = 0.55f * f7;
        v(f, f5, f2, i, f8);
        v(f3, f5, f4, i, f8);
        v(f3, f6, f4, i, f7);
        v(f, f5, f2, i, f8);
        v(f3, f6, f4, i, f7);
        v(f, f6, f2, i, f7);
    }

    void terrainRing(float f, float f2, float f3, int i, boolean z) {
        terrainRing(f, f2, f3, i, z, 4096);
    }

    private void terrainRing(float f, float f2, float f3, int i, boolean z, int i2) {
        int[] iArrTerrainRim = BoardGeometry.terrainRim(z);
        if(inGroundCell && emissiveGround && !terrainWire) {
            // 0x241/0x261 wire is clipped segment by segment. 0x41/0x61 solid is a whole face.
            for(int j=0;j<iArrTerrainRim.length;j+=2){
                project(f+OriginalSpeedTile.local(iArrTerrainRim[j],i2),f3,
                        f2+OriginalSpeedTile.local(iArrTerrainRim[j+1],i2));
                if(sisRange.clipsFar(SisTerrainDistance.depth(vp,projected[0],projected[1],projected[2])))return;
            }
        }
        int i3 = 0;
        while (i3 < iArrTerrainRim.length) {
            int i4 = i3 + 2;
            int length = i4 % iArrTerrainRim.length;
            edge(f + OriginalSpeedTile.local(iArrTerrainRim[i3], i2), f2 + OriginalSpeedTile.local(iArrTerrainRim[i3 + 1], i2), f + OriginalSpeedTile.local(iArrTerrainRim[length], i2), f2 + OriginalSpeedTile.local(iArrTerrainRim[length + 1], i2), f3, f3);
            i3 = i4;
        }
        if (this.terrainWire) {
            return;
        }
        int i5 = 2;
        while (true) {
            int i6 = i5 + 2;
            if (i6 < iArrTerrainRim.length) {
                v(f + OriginalSpeedTile.local(iArrTerrainRim[0], i2), f3, f2 + OriginalSpeedTile.local(iArrTerrainRim[1], i2), i, 1.0f);
                v(f + OriginalSpeedTile.local(iArrTerrainRim[i5], i2), f3, f2 + OriginalSpeedTile.local(iArrTerrainRim[i5 + 1], i2), i, 1.0f);
                v(f + OriginalSpeedTile.local(iArrTerrainRim[i6], i2), f3, f2 + OriginalSpeedTile.local(iArrTerrainRim[i5 + 3], i2), i, 1.0f);
                i5 = i6;
            } else {
                return;
            }
        }
    }

    private void ordinaryWireRing(float x, float z, int[] rim, int scale, int gray) {
        int last = rim.length - 2;
        for (int next = 0; next < rim.length; next += 2) {
            lineV(x + OriginalSpeedTile.local(rim[last], scale), 0,
                    z + OriginalSpeedTile.local(rim[last + 1], scale), 0, gray);
            lineV(x + OriginalSpeedTile.local(rim[next], scale), 0,
                    z + OriginalSpeedTile.local(rim[next + 1], scale), 0, gray);
            last = next;
        }
    }

    void ordinaryTerrainFloor(float f, float f2, int i, boolean z) {
        if (this.terrainWire) {
            // SIS 35f68/36d80 switches both ordinary batches to closed contours
            // (hex 0x261, square 0x241). Sorting bias on the outer batch is not height.
            int[] rim = BoardGeometry.terrainRim(z);
            ordinaryWireRing(f, f2, rim, 4096, 4);
            ordinaryWireRing(f, f2, rim, 2662, 8);
            return;
        }
        if(nativeTerrainPass && !selectionPreview && original!=null &&
                original.offscreenFloor(renderedGame,vp,f,f2))return;
        OriginalFloorSurface.Mesh meshOrdinary = OriginalFloorSurface.ordinary(z);
        int iDarkRgb = OriginalFloorSurface.darkRgb(i);
        int i2 = 0;
        if (!inGroundCell && !this.cacheOrdinaryFloor) {
            while (i2 < meshOrdinary.xz.length) {
                v(f + BoardGeometry.halfWorld(meshOrdinary.xz[i2]), 0.0f, f2 + BoardGeometry.halfWorld(meshOrdinary.xz[i2 + 1]), i2 < meshOrdinary.brightFrom ? iDarkRgb : i, 1.0f);
                i2 += 2;
            }
            return;
        }
        FloorCorners floorCorners = z ? HEX_FLOOR : SQUARE_FLOOR;
        boolean skipOuter=false,skipInner=false;
        for (int i3 = 0; i3 < floorCorners.xz.length; i3 += 2) {
            float fHalfWorld = BoardGeometry.halfWorld(floorCorners.xz[i3]) + f;
            float fHalfWorld2 = BoardGeometry.halfWorld(floorCorners.xz[i3 + 1]) + f2;
            float fFade = !inGroundCell && this.terrainFadeRadius > 0.0f ? terrainShade(fHalfWorld, fHalfWorld2) : 1.0f;
            project(fHalfWorld, 0.0f, fHalfWorld2);
            if(inGroundCell && sisRange.clipsFar(SisTerrainDistance.depth(vp,projected[0],projected[1],projected[2]))){
                // The SIS submits the outer and inset faces as individual 4/6-gons.
                if(floorCorners.outer[i3/2])skipOuter=true;
                else skipInner=true;
            }
            int i4 = i3 * 2;
            this.floorProjection[i4] = this.projected[0];
            this.floorProjection[i4 + 1] = this.projected[1];
            this.floorProjection[i4 + 2] = this.projected[2];
            this.floorProjection[i4 + 3] = fFade;
        }
        while (i2 < floorCorners.indirect.length) {
            if(i2*2 < meshOrdinary.brightFrom ? skipOuter : skipInner){i2++;continue;}
            int i5 = floorCorners.indirect[i2];
            emitWorld(this.floorProjection[i5], this.floorProjection[i5 + 1], this.floorProjection[i5 + 2], i2 * 2 < meshOrdinary.brightFrom ? iDarkRgb : i, this.floorProjection[i5 + 3]);
            i2++;
        }
    }

    private void continueWrappedFloor(Game board,int hx,int hz,float fx,float fz,int face) {
        if(!sisRange.prepareWrappedFloor(original,board,fz,vp))return;
        int half=board.n/2, last=board.n-half;
        float row=board.gridRowSpacing(), anchor=board.gridRowOffset(hz);
        inGroundCell=true;
        emissiveGround=false;
        try {
            for(int dz=sisRange.wrapLoZ;dz<=sisRange.wrapHiZ;dz++){
                float z=dz*row-fz;
                float shift=board.gridRowOffset(hz+dz)-anchor-fx;
                sisRange.wrappedSpan(z,shift);
                for(int dx=sisRange.wrapLoX;dx<=sisRange.wrapHiX;dx++){
                    if(dx>=-half&&dx<last&&dz>=-half&&dz<last)continue;
                    int tile=board.idx(hx+dx,hz+dz,face);
                    if(OriginalFloorSurface.paintsTerrain(board,tile))
                        ordinaryTerrainFloor(dx+shift,z,board.colors[tile],board.dirs==6);
                }
            }
        } finally {
            inGroundCell=false;
        }
    }

    void terrainWall(float f, float f2, int i, boolean z, boolean z2) {
        // SIS 37a28/37a34: both indexed wall batches retain their own materials.
        boolean floorLines = terrainWire;
        terrainWire = false;
        try {
            solidWallMesh(f, f2, i, z, z2);
        } finally {
            terrainWire = floorLines;
        }
    }

    private void solidWallMesh(float f, float f2, int i, boolean z, boolean z2) {
        float fWallHeight = BoardGeometry.wallHeight();
        int[] iArrTerrainRim = BoardGeometry.terrainRim(z);
        int i2 = 0;
        while (i2 < iArrTerrainRim.length) {
            int i3 = i2 + 2;
            int length = i3 % iArrTerrainRim.length;
            float fHalfWorld = f + BoardGeometry.halfWorld(iArrTerrainRim[i2]);
            float fHalfWorld2 = f2 + BoardGeometry.halfWorld(iArrTerrainRim[i2 + 1]);
            float fHalfWorld3 = f + BoardGeometry.halfWorld(iArrTerrainRim[length]);
            float fHalfWorld4 = f2 + BoardGeometry.halfWorld(iArrTerrainRim[length + 1]);
            if (z2) {
                side(fHalfWorld, fHalfWorld2, fHalfWorld3, fHalfWorld4, 0.0f, fWallHeight, i, 0.82f);
            } else {
                int iRgb = OriginalSoftWall.rgb(z, this.drawFace, i2 / 2);
                v(fHalfWorld, 0.0f, fHalfWorld2, iRgb, 1.0f);
                v(fHalfWorld3, 0.0f, fHalfWorld4, iRgb, 1.0f);
                v(f, fWallHeight, f2, iRgb, 1.0f);
            }
            i2 = i3;
        }
        if (z2) {
            terrainRing(f, f2, fWallHeight, i, z);
        }
    }

    static int seekerColor(String model) {
        // Model 12/13: material 0x80d7. Model 9/10/11: 0xf00. High bits are not RGB.
        return "snake_seeker".equals(model) ? 0x00dd77 : 0xff0000;
    }

    void mesh(String str, float f, float f2, float f3, float f4, float f5, int i, float f6) {
        mesh(str, f, f2, f3, f4, f5, i, f6, true, 1.0f);
    }

    void mesh(String str, float f, float f2, float f3, float f4, float f5, int i, float f6, boolean z, float f7) {
        mesh(str, f, f2, f3, f4, f5, i, f6, z, f7, false);
    }

    private void mesh(String str, float f, float f2, float f3, float f4, float f5, int i, float f6, boolean z, float f7, boolean z2) {
        int i2;
        Mesh mesh = this.models.get(str);
        if (mesh == null) {
            return;
        }
        float fFrame = VisualMotion.frame(f6, mesh.frames, z);
        int i3 = (int) fFrame;
        int iNextFrame = VisualMotion.nextFrame(i3, mesh.frames, z);
        int i4 = 3;
        int i5 = mesh.verts * i3 * 3;
        int i6 = iNextFrame * mesh.verts * 3;
        float f8 = fFrame - i3;
        double d = f4;
        float fCos = ((float) Math.cos(d)) * f5;
        float fSin = ((float) Math.sin(d)) * f5;
        boolean zStartsWith = str.startsWith("letter");
        int i7 = 0;
        while (i7 < mesh.face.length) {
            int i8 = 0;
            while (i8 < i4) {
                int i9 = mesh.face[i7 + i8];
                int i10 = i5 + i9;
                int i11 = i9 + i6;
                float fMix = VisualMotion.mix(mesh.v[i10], mesh.v[i11], f8);
                int i12 = 1;
                float fMix2 = VisualMotion.mix(mesh.v[i10 + (zStartsWith ? 2 : 1)], mesh.v[i11 + (zStartsWith ? 2 : 1)], f8);
                float f9 = mesh.v[i10 + (zStartsWith ? 1 : 2)];
                float[] fArr = mesh.v;
                if (!zStartsWith) {
                    i12 = 2;
                }
                float fMix3 = VisualMotion.mix(f9, fArr[i11 + i12], f8);
                int i13 = i8 * 3;
                this.tri[i13] = (f + (fMix * fCos)) - (fMix3 * fSin);
                this.tri[i13 + 1] = f2 + (fMix2 * f5);
                this.tri[i13 + 2] = f3 + (fMix * fSin) + (fMix3 * fCos);
                i8++;
                i4 = 3;
            }
            if (z2) {
                int i14 = 0;
                while (i14 < 9) {
                    v(this.tri[i14], this.tri[i14 + 1], this.tri[i14 + 2], i, f7);
                    i14 += 3;
                    i7 = i7;
                }
                i2 = i7;
            } else {
                i2 = i7;
                litTriangle(this.tri, i, f7);
            }
            i7 = i2 + 3;
            i4 = 3;
        }
    }

    private void outlineWallBursts(Game g, int anchorCell, float subX, float subZ) {
        // The SIS line-terrain draw still submits the wall explosion model from
        // the active effect pool. Keep the same material and playback as play.
        int type = Game.TURN_HOLE; // The existing wall-explosion slot.
        for (int slot = 0; slot < g.fx.length; slot++) {
            int cell = g.fx[slot];
            if (g.fxType[slot] != type || g.fxTime[slot] <= 0f || cell < 0
                    || g.face(cell) != drawFace) continue;
            float progress = VisualMotion.clamp(1f - g.fxTime[slot] / g.fxDuration[slot]);
            float brightness = 1f - VisualMotion.ease((progress - .82f) / .18f);
            float x = renderDx(g, cell, anchorCell) - subX;
            float z = renderDz(g, cell, anchorCell) - subZ;
            mesh(FX_NAMES[type], x, .5f, z, 0f, 1f, FX_COLORS[type], progress, false, brightness);
        }
    }

    private boolean nativeRetirement(OriginalPickupRetirement.Burst burst, int i, float f, float f2) {
        boolean z;
        Mesh mesh = this.models.get("pickup_explosion");
        if (i < 0 || this.original == null || mesh == null || mesh.frames != 10) {
            return false;
        }
        boolean z2 = this.nativeTerrainPass;
        this.nativeTerrainPass = true;
        this.original.beginCell(f, f2);
        project(f, 0.5f, f2);
        this.original.endCell();
        this.nativeTerrainPass = z2;
        float f3 = this.projected[0];
        float f4 = this.projected[1];
        float f5 = this.projected[2];
        int iRgb24 = OriginalWhitePlatePose.rgb24(burst.rgb444);
        int i2 = 3;
        int i3 = mesh.verts * i * 3;
        if (burst.type != 536870912 && burst.type != 1073741824) {
            z = false;
        } else {
            z = true;
        }
        int i4 = 0;
        while (i4 + 2 < mesh.face.length) {
            int i5 = 0;
            while (i5 < i2) {
                int i6 = i3 + mesh.face[i4 + i5];
                int i7 = i5 * 3;
                OriginalPickupRetirement.rotate(mesh.v[i6], mesh.v[i6 + 1], mesh.v[i6 + 2], burst, this.energyPoint);
                this.retiredTriangle[i7] = this.energyPoint[0] + f3;
                this.retiredTriangle[i7 + 1] = this.energyPoint[1] + f4;
                this.retiredTriangle[i7 + 2] = this.energyPoint[2] + f5;
                i5++;
                i2 = 3;
            }
            if (!z || OriginalPickupRetirement.letterTriangleVisible(this.vp, this.retiredTriangle)) {
                for (int i8 = 0; i8 < 9; i8 += 3) {
                    emitWorld(this.retiredTriangle[i8], this.retiredTriangle[i8 + 1], this.retiredTriangle[i8 + 2], iRgb24, 1.0f);
                }
            }
            i4 += 3;
            i2 = 3;
        }
        return true;
    }

    private boolean staticEnergyPreview() {
        return this.selectionPreview || this.host.screen == 0 || this.host.screen == 2;
    }

    private int energyPreviewPhase() {
        if (this.renderedGame == null || !(this.host.screen == 4 || this.host.screen == 2)) {
            return -1;
        }
        return OriginalEnergyPose.previewPhase(this.renderedGame.visualClock);
    }

    void energyMesh(String str, float f, float f2, float f3, int i, int i2) {
        energyMesh(str,f,f2,f3,i,i2,4096);
    }

    private void energyMesh(String str,float f,float f2,float f3,int i,int i2,int ttlScaleQ12) {
        int iMax = i;
        Mesh mesh = this.models.get(str);
        if (mesh == null) {
            return;
        }
        int previewPhase = energyPreviewPhase();
        double dDisplayAngle = OriginalEnergyPose.displayAngle(iMax, previewPhase) * 0.0015339807878856412d;
        float fPreviewLift = f2 + OriginalEnergyPose.previewLift(previewPhase);
        float fCos = (float) Math.cos(dDisplayAngle);
        float fSin = (float) Math.sin(dDisplayAngle);
        if (staticEnergyPreview()) {
            iMax = Math.max(iMax, 8);
        }
        float fScaleQ12 = Math.min(OriginalEnergyPose.scaleQ12(iMax),ttlScaleQ12) / 8192.0f;
        if (this.original != null) {
            this.original.beginCell(f, f3);
        }
        for (int i3 = 0; i3 < mesh.face.length; i3 += 3) {
            int i4 = 0;
            while (i4 < 3) {
                int i5 = mesh.face[i3 + i4];
                int i6 = i4;
                OriginalEnergyPose.rotate(mesh.v[i5], mesh.v[i5 + 1], mesh.v[i5 + 2], fScaleQ12, fCos, fSin, this.energyPoint);
                int i7 = i6 * 3;
                this.tri[i7] = this.energyPoint[0] + f;
                this.tri[i7 + 1] = this.energyPoint[1] + fPreviewLift;
                this.tri[i7 + 2] = this.energyPoint[2] + f3;
                i4 = i6 + 1;
            }
            litTriangle(this.tri, i2, 1.0f);
        }
        if (this.original != null) {
            this.original.endCell();
        }
    }

    private void nativeWhitePlate(Game.WhiteDraw whiteDraw, float f, float f2, int i) {
        Mesh mesh = this.models.get("trigger_pickup");
        if (mesh == null) {
            return;
        }
        int iRgb24 = OriginalWhitePlatePose.rgb24(whiteDraw.rgb444);
        float fModelScale = OriginalWhitePlatePose.modelScale(whiteDraw.scaleQ12);
        char c = 1;
        float fTrig = OriginalIntro.trig(whiteDraw.angleQ12, true) / 4096.0f;
        int i2 = 0;
        float fTrig2 = OriginalIntro.trig(whiteDraw.angleQ12, false) / 4096.0f;
        boolean z = this.nativeTerrainPass;
        this.nativeTerrainPass = this.original != null;
        if (this.original != null) {
            this.original.beginCell(f, f2);
        }
        int i3 = 0;
        while (i3 < mesh.face.length) {
            for (int i4 = i2; i4 < 3; i4++) {
                int i5 = mesh.face[i3 + i4];
                OriginalEnergyPose.rotate(mesh.v[i5], mesh.v[i5 + 1], mesh.v[i5 + 2], fModelScale, fTrig, fTrig2, this.energyPoint);
                int i6 = i4 * 3;
                this.tri[i6] = this.energyPoint[i2] + f;
                this.tri[i6 + 1] = OriginalWhitePlatePose.localY(this.energyPoint[c], i);
                this.tri[i6 + 2] = this.energyPoint[2] + f2;
            }
            int i7 = i2;
            while (i7 < 9) {
                v(this.tri[i7], this.tri[i7 + 1], this.tri[i7 + 2], iRgb24, 1.0f);
                i7 += 3;
                z = z;
                i2 = i2;
                i3 = i3;
                c = c;
            }
            i3 += 3;
        }
        boolean z2 = z;
        if (this.original != null) {
            this.original.endCell();
        }
        this.nativeTerrainPass = z2;
    }

    void litTriangle(float[] fArr, int i, float f) {
        float f2 = fArr[3] - fArr[0];
        float f3 = fArr[4] - fArr[1];
        float f4 = fArr[5] - fArr[2];
        float f5 = fArr[6] - fArr[0];
        float f6 = fArr[7] - fArr[1];
        float f7 = fArr[8] - fArr[2];
        float nx=(f3*f7)-(f4*f6), ny=(f4*f5)-(f7*f2), nz=(f2*f6)-(f3*f5);
        float fAbs = Math.abs((0.3f*nx+0.86f*ny)+0.4f*nz)*0.44f /
            (float)Math.sqrt(((nx*nx+ny*ny)+nz*nz)+1.0E-8f)+0.56f;
        for (int i2 = 0; i2 < 9; i2 += 3) {
            v(fArr[i2], fArr[i2 + 1], fArr[i2 + 2], i, fAbs * f);
        }
    }

    void snakeVertex(int i, float f, float f2, float f3, int i2, float f4) {
        if (!this.rigidSnakeColumns) {
            v(this.part[i] + f, this.part[i + 1] + f2, this.part[i + 2] + f3, i2, f4);
        } else {
            int i3 = (i / 3) * 4;
            emitWorld(this.snakePartWorld[i] + (this.snakePartBasis[i3] * f) + (this.snakePartBasis[i3 + 1] * f2), this.snakePartWorld[i + 1] + (this.snakePartBasis[i3 + 2] * f) + (this.snakePartBasis[i3 + 3] * f2), this.snakePartWorld[i + 2] + (f3 * 2.0f), i2, f4);
        }
    }

    void section(int[] iArr, int i, float f, float f2, float f3, float f4, float f5, float f6) {
        if (this.rigidSnakeColumns) {
            this.original.beginCell(f, f2);
        }
        int iFaceNormal = this.nativeFaceWorld ? RuntimeCamera.faceNormal(this.activeFace) : 1;
        double d = f6;
        float fCos = (float) Math.cos(d);
        float fSin = (float) Math.sin(d);
        for (int i2 = 0; i2 < iArr.length; i2 += 3) {
            // Match the native ring axes even without an opening-body pose.
            float f7 = (this.nativeFaceWorld ? -1f : 1f) * iArr[i2] / 32768.0f;
            float f8 = iArr[i2 + 2] / 32768.0f;
            float f9 = this.nativeFaceWorld ? iArr[i2 + 1] / 32768.0f : 0.165f - iArr[i2 + 1] / 32768.0f;
            float f10 = (f8 * fCos) + (f9 * fSin);
            int i3 = i + i2;
            this.part[i3] = (f + (f10 * f3)) - (f7 * f4);
            int i4 = i3 + 1;
            this.part[i4] = (f5 + (f9 * fCos)) - (f8 * fSin);
            int i5 = i3 + 2;
            this.part[i5] = (f10 * f4) + f2 + (f7 * f3);
            if (this.rigidSnakeColumns) {
                int i6 = (i3 / 3) * 4;
                project(this.part[i3], this.part[i4], this.part[i5]);
                this.snakePartWorld[i3] = this.projected[0];
                this.snakePartWorld[i4] = this.projected[1];
                this.snakePartWorld[i5] = this.projected[2];
                int[] iArr2 = this.original.cellMatrix;
                this.snakePartBasis[i6] = iArr2[0] / 2048.0f;
                this.snakePartBasis[i6 + 1] = (iArr2[1] * iFaceNormal) / 2048.0f;
                this.snakePartBasis[i6 + 2] = iArr2[4] / 2048.0f;
                this.snakePartBasis[i6 + 3] = (iArr2[5] * iFaceNormal) / 2048.0f;
            }
        }
        if (this.rigidSnakeColumns) {
            this.original.endCell();
        }
    }

    // Normal-player red mesh: 6e88c stores lit vertices before the
    // camera transform. Keep the shield, wireframe and nonnative views
    // on their previous material paths.
    private final int[] snakeLightWorldQ12 = new int[45];

    private void litRedSnakeFaces(int[] faces, int bright) {
        float[] world = this.rigidSnakeColumns ? this.snakePartWorld : this.faceVertexWorld;
        int valid=0;
        for (int index: faces) {
            int bit=1<<index;
            if ((valid & bit)==0) {
                valid|=bit;
                int o=index*3;
                if (!this.rigidSnakeColumns) {
                    project(this.part[o],this.part[o+1],this.part[o+2]);
                    System.arraycopy(this.projected,0,world,o,3);
                }
                this.snakeLightWorldQ12[o]=Math.round(world[o]*4096f);
                this.snakeLightWorldQ12[o+1]=Math.round(world[o+1]*4096f);
                this.snakeLightWorldQ12[o+2]=Math.round(world[o+2]*4096f);
            }
        }
        int red=bright>>>20;
        for (int v=0;v<faces.length;v+=3) {
            int a=faces[v]*3,b=faces[v+1]*3,c=faces[v+2]*3;
            int shade=OriginalSnakeLighting.red(this.snakeLightWorldQ12,a,b,c,red,faces==SnakeMesh.TAIL_F);
            for (int j=v;j<v+3;j++) {
                int o=faces[j]*3;
                float fade=!this.rigidSnakeColumns && this.terrainFadeRadius>0f
                        ? terrainShade(this.part[o],this.part[o+2])
                        : 1f;
                emitWorld(world[o],world[o+1],world[o+2],shade,fade);
            }
        }
    }

    void faceSet(int[] iArr, int i) {
        if (this.nativeFaceWorld && this.original!=null &&
                (i==0xff0000 || i==0xbb0000)){
            litRedSnakeFaces(iArr,i);
            return;
        }
        int i2;
        int i3;
        boolean z = !this.rigidSnakeColumns && this.terrainFadeRadius == 0.0f;
        int i4 = 0;
        int i5 = 0;
        while (i5 < iArr.length) {
            int i6 = iArr[i5] * 3;
            int i7 = iArr[i5 + 1] * 3;
            int i8 = iArr[i5 + 2] * 3;
            float f = this.part[i7] - this.part[i6];
            int i9 = i6 + 1;
            float f2 = this.part[i7 + 1] - this.part[i9];
            int i10 = i6 + 2;
            float f3 = this.part[i7 + 2] - this.part[i10];
            float f4 = this.part[i8] - this.part[i6];
            float f5 = this.part[i8 + 1] - this.part[i9];
            float f6 = this.part[i8 + 2] - this.part[i10];
            float nx=(f2*f6)-(f3*f5), ny=(f3*f4)-(f6*f), nz=(f*f5)-(f2*f4);
            float fAbs = Math.abs((0.32f*nx+0.86f*ny)+0.4f*nz)*0.61f /
                (float)Math.sqrt(((nx*nx+ny*ny)+nz*nz)+1.0E-8f)+0.52f;
            int i11 = i4;
            int i12 = i5;
            while (true) {
                i2 = i5 + 3;
                if (i12 < i2) {
                    int i13 = iArr[i12] * 3;
                    if (z) {
                        int i14 = 1 << (i13 / 3);
                        if ((i11 & i14) == 0) {
                            int i15 = i13 + 1;
                            int i16 = i13 + 2;
                            project(this.part[i13] + 0.0f, this.part[i15] + 0.0f, this.part[i16] + 0.0f);
                            this.faceVertexWorld[i13] = this.projected[0];
                            this.faceVertexWorld[i15] = this.projected[1];
                            this.faceVertexWorld[i16] = this.projected[2];
                            i11 |= i14;
                        }
                        emitWorld(this.faceVertexWorld[i13], this.faceVertexWorld[i13 + 1], this.faceVertexWorld[i13 + 2], i, fAbs);
                        i3 = i12;
                    } else {
                        i3 = i12;
                        snakeVertex(i13, 0.0f, 0.0f, 0.0f, i, fAbs);
                    }
                    i12 = i3 + 1;
                } else {
                    break; // accepted faceSet DEX: if vertex >= triangle end, jump to next face.
                }
            }
            i5 = i2;
            i4 = i11;
        }
    }

    private void duplicateEmittedVertex(int i) {
        if (this.count + 6 > this.data.length) {
            this.data = Arrays.copyOf(this.data, this.data.length * 2);
            this.buf = ByteBuffer.allocateDirect(this.data.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        }
        System.arraycopy(this.data, i, this.data, this.count, 6);
        this.count += 6;
    }

    void ridges(int[] iArr, int i) {
        for (int i2 = 0; i2 < iArr.length; i2 += 2) {
            int i3 = iArr[i2] * 3;
            int i4 = iArr[i2 + 1] * 3;
            float f = this.part[i3];
            float f2 = this.part[i3 + 2];
            float f3 = this.part[i4] - f;
            float f4 = this.part[i4 + 2] - f2;
            float fSqrt = 0.016f / ((float) Math.sqrt(((f3 * f3) + (f4 * f4)) + 1.0E-6f));
            float f5 = f4 * fSqrt;
            float f6 = (-f3) * fSqrt;
            int i5 = this.count;
            float f7 = -f5;
            float f8 = -f6;
            snakeVertex(i3, f7, 0.018f, f8, i, 1.0f);
            snakeVertex(i3, f5, 0.018f, f6, i, 1.0f);
            snakeVertex(i4, f5, 0.018f, f6, i, 1.0f);
            duplicateEmittedVertex(i5 + 12);
            snakeVertex(i4, f7, 0.018f, f8, i, 1.0f);
            duplicateEmittedVertex(i5);
        }
    }

    void snakeRibVertex(int i, int i2) {
        int i3 = i * 3;
        if (this.ribCount + 6 > this.ribData.length) {
            this.ribData = Arrays.copyOf(this.ribData, this.ribData.length * 2);
            this.ribBuf = ByteBuffer.allocateDirect(this.ribData.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        }
        if (this.rigidSnakeColumns) {
            System.arraycopy(this.snakePartWorld, i3, this.ribData, this.ribCount, 3);
        } else {
            project(this.part[i3], this.part[i3 + 1], this.part[i3 + 2]);
            System.arraycopy(this.projected, 0, this.ribData, this.ribCount, 3);
        }
        this.ribData[this.ribCount + 3] = ((i2 >> 16) & 255) / 255.0f;
        this.ribData[this.ribCount + 4] = ((i2 >> 8) & 255) / 255.0f;
        this.ribData[this.ribCount + 5] = (i2 & 255) / 255.0f;
        this.ribCount += 6;
    }

    void drawRibs() {
        // Restore the accepted 13c DEX attribute offsets. The upload
        // advances the buffer cursor; each pointer needs its own start.
        this.ribBuf.position(0);
        GLES20.glVertexAttribPointer(this.vertex, 3, 5126, false, 24, (Buffer) this.ribBuf);
        this.ribBuf.position(3);
        GLES20.glVertexAttribPointer(this.rgb, 3, 5126, false, 24, (Buffer) this.ribBuf);
        GLES20.glDrawArrays(1, 0, this.ribCount / 6);
    }

    void snake(Game game, float f, float f2) {
        snake(game, f, f2, game.frac);
    }

    static int retainedStraightTail(Game game, int i, int i2) {
        if (i >= game.length && i >= 2 && game.presentationBodyCell(i) >= 0 && game.head == game.presentationBodyCell(0) && game.presentationLegFrom == i2) {
            if (game.presentationBodyCell(1) == i2) {
                int i3 = game.head;
                int iPresentationBodyCell = game.presentationBodyCell(1);
                int iFace = game.face(i3);
                if (!game.onMap(i3) || game.gap(i3) || !game.onMap(iPresentationBodyCell) || game.gap(iPresentationBodyCell) || game.face(iPresentationBodyCell) != iFace) {
                    return -1;
                }
                int iGridX = game.gridX(i3) - game.gridX(iPresentationBodyCell);
                int iGridZ = game.gridZ(i3) - game.gridZ(iPresentationBodyCell);
                if (Math.abs(iGridX) + Math.abs(iGridZ) != 1) {
                    return -1;
                }
                for (int i4 = 1; i4 <= i; i4++) {
                    int iPresentationBodyCell2 = game.presentationBodyCell(i4);
                    if (!game.onMap(iPresentationBodyCell2) || game.face(iPresentationBodyCell2) != iFace || game.gap(iPresentationBodyCell2) || ((i4 < game.length && game.body[i4] != iPresentationBodyCell2) || game.gridX(iPresentationBodyCell2) != game.gridX(i3) - (i4 * iGridX) || game.gridZ(iPresentationBodyCell2) != game.gridZ(i3) - (i4 * iGridZ))) {
                        return -1;
                    }
                }
                return i;
            }
        }
        return -1;
    }

    static float liveChartOffset(Game game,int delta) {
        return chartDelta(game,delta,game.n<<12)/4096f;
    }

    private static int chartDelta(Game game,int i,int i2) {
        if (!game.edgeMode()) {
            int i3 = i2 / 2;
            i = Math.floorMod(i + i3, i2) - i3;
        }
        return i;
    }

    static float liveChartOffsetZ(Game game,int delta) {
        return chartDelta(game,delta,OriginalLiveOpeningBody.chartZPeriod(game))/4096f;
    }

    static int cellXQ12(Game game, int i) {
        return (game.gridX(i) << 12) + (game.dirs == 6 ? (game.gridZ(i) & 1) * 2048 : 0);
    }

    static int cellZQ12(Game game, int i) {
        return game.gridZ(i) * (game.dirs == 6 ? 3547 : 4096);
    }

    private void liveSection(Game game, OriginalLiveOpeningBody body, int[] mesh, int offset, int back) {
        SectionFrames pose=original.sections;
        pose.sample(game,body,back);
        chartSnakeSection(mesh,offset,game,body.pose(),pose.x,pose.y,pose.z,
                pose.pitch,pose.yaw,true);
    }

    private void advanceSnakeSection() {
        System.arraycopy(this.part, 15, this.part, 0, 15);
        if (this.rigidSnakeColumns) {
            System.arraycopy(this.snakePartWorld, 15, this.snakePartWorld, 0, 15);
            System.arraycopy(this.snakePartBasis, 20, this.snakePartBasis, 0, 20);
        }
    }

    // A native pose/ring supplies an authored, world-space cross-section.
    // Keep 2-3-4 on the exposed side for both yaw sources. The same
    // native local axes must build BOTH
    // ends of each sleeve: correcting the head alone twists its first band.
    private void auditedSquareSection(int[] mesh, int offset, Game game,
            OriginalLiveOpeningBody.Point head, OriginalLiveOpeningBody.Point point,
            OriginalLiveOpeningBody.Point euler) {
        chartSnakeSection(mesh,offset,game,head,point,euler,false);
    }
    private void chartSnakeSection(int[] mesh, int offset, Game game,
            OriginalLiveOpeningBody.Point head, OriginalLiveOpeningBody.Point point,
            OriginalLiveOpeningBody.Point euler, boolean interpolatedYaw) {
        chartSnakeSection(mesh,offset,game,head,point.x,point.y,point.z,euler.x,euler.y,interpolatedYaw);
    }

    private int sectionX, sectionZ;
    private void chartSnakeSection(int[] mesh,int offset,Game game,OriginalLiveOpeningBody.Point head,
            int px,int py,int pz,int pitch,int yaw,boolean interpolatedYaw) {
        chartSnakeSection(mesh,offset,game,head,px,py,pz,pitch,yaw,interpolatedYaw,4096);
    }

    private void chartSnakeSection(int[] mesh,int offset,Game game,OriginalLiveOpeningBody.Point head,
            int px,int py,int pz,int pitch,int yaw,boolean interpolatedYaw,int scaleQ12) {
        int sign = RuntimeCamera.faceNormal(this.activeFace);
        // Unwrap the chain one joint at a time. At half a board, wrapping
        // every joint to the head would connect opposite sides of the map.
        if(mesh==SnakeMesh.HEAD) sectionX=sectionZ=0;
        sectionX+=chartDelta(game,px-head.x-sectionX,game.n<<12);
        sectionZ+=chartDelta(game,pz-head.z-sectionZ,OriginalLiveOpeningBody.chartZPeriod(game));
        float x=sectionX/4096f, z=sectionZ/4096f;
        // 3ee84-3f0c0 / 3f67c-3f784: native Ry(-yaw) * Rx(-pitch) * 1/4.
        // Native trig masks to 4096, keeping signed-angle aliases identical.
        int cy=interpolatedYaw ? original.sections.cosYaw : OriginalIntro.trig(-yaw,true);
        int sy=interpolatedYaw ? original.sections.sinYaw : OriginalIntro.trig(-yaw,false);
        int cx=OriginalIntro.trig(-pitch,true), sx=OriginalIntro.trig(-pitch,false);
        int m00=cy>>2, m01=(sy*sx)>>14, m02=(sy*cx)>>14;
        int m11=cx>>2, m12=(-sx)>>2;
        int m20=(-sy)>>2, m21=(cy*sx)>>14, m22=(cy*cx)>>14;
        if (this.rigidSnakeColumns) this.original.beginCell(x,z);
        for (int i=0;i<mesh.length;i+=3) {
            int vx=mesh[i], vy=mesh[i+1], vz=mesh[i+2], o=offset+i;
            this.part[o]=x+((m00*vx+m01*vy+m02*vz)>>12)*(scaleQ12/33554432f);
            float ly=((m11*vy+m12*vz)>>12)*(scaleQ12/4096f);
            this.part[o+1]=(this.nativeFaceWorld?sign*(py+ly):py-ly)/8192f;
            this.part[o+2]=z+((m20*vx+m21*vy+m22*vz)>>12)*(scaleQ12/33554432f);
            if (this.rigidSnakeColumns) {
                project(this.part[o],this.part[o+1],this.part[o+2]);
                System.arraycopy(this.projected,0,this.snakePartWorld,o,3);
                int k=(o/3)*4;
                int[] col=this.original.cellMatrix;
                this.snakePartBasis[k]=col[0]/2048f;
                this.snakePartBasis[k+1]=(col[1]*sign)/2048f;
                this.snakePartBasis[k+2]=col[4]/2048f;
                this.snakePartBasis[k+3]=(col[5]*sign)/2048f;
            }
        }
        if (this.rigidSnakeColumns) this.original.endCell();
    }

    private static final int[] DETACHED_CAP={0,1,2,0,2,3,0,3,4};

    void detachedTail(Game g,float originX,float originZ) {
        DetachedSnakeTail tail=g.detachedSnakeTail();
        if(tail==null || (g.dying() || g.respawn!=null))return;
        int scale=tail.scaleQ12(g.ticks);
        if(this.original!=null) { originX=this.original.geometryX; originZ=this.original.geometryZ; }
        OriginalLiveOpeningBody.Point anchor=
                new OriginalLiveOpeningBody.Point(Math.round(originX*4096f),0,Math.round(originZ*4096f));
        boolean previousRigid=this.rigidSnakeColumns;
        int previousFace=this.drawFace;
        this.rigidSnakeColumns=this.original!=null && this.original.terrain.mode==7;
        boolean outline=OriginalOpeningMaterial.snakeOutline(g);
        int color=OriginalOpeningMaterial.faceColor(outline,false);
        int edge=OriginalOpeningMaterial.edgeColor(outline);
        if(!this.nativeFaceWorld) this.drawFace=tail.y[0]>=0?1:0;
        sectionX=sectionZ=0;
        try {
            detachedSection(SnakeMesh.RING,0,g,anchor,tail,0,scale);
            faceSet(DETACHED_CAP,color);
            for(int i=1;i<tail.count();i++){
                detachedSection(SnakeMesh.RING,15,g,anchor,tail,i,scale);
                faceSet(SnakeMesh.BODY_F,color);
                if (this.ribStencil) {
                    for(int v:OriginalSnakeRib.TRANSVERSE) snakeRibVertex(v,edge);
                    ridges(OriginalSnakeRib.LONGITUDINAL,edge);
                } else ridges(SnakeMesh.RING_EDGE,edge);
                advanceSnakeSection();
            }
            // Frozen tail tip uses its stored yaw/pitch and shrinks locally.
            detachedSection(SnakeMesh.TAIL,0,g,anchor,tail,tail.count()-1,scale);
            faceSet(SnakeMesh.TAIL_F,color);
            ridges(TAIL_EDGE,edge);
        } finally {
            this.rigidSnakeColumns=previousRigid;
            this.drawFace=previousFace;
        }
    }

    private void detachedSection(int[] mesh,int offset,Game g,OriginalLiveOpeningBody.Point anchor,
            DetachedSnakeTail tail,int i,int scale){
        int py=tail.y[i],pitch=tail.pitch[i],yaw=tail.yaw[i];
        if(!this.nativeFaceWorld){
            int resting=RuntimeCamera.restingPitch(py>=0?1:0);
            pitch-=resting;
            if(py<0) yaw+=2048;
            py=1352; // old renderer's 0.165 chart-height baseline in Q13
        }
        chartSnakeSection(mesh,offset,g,anchor,tail.x[i],py,tail.z[i],pitch,yaw,false,scale);
    }

    private final SettlementFrames settlementFrames=new SettlementFrames();
    private long worldPresentationNs;
    private boolean legacyCurvePresentation;
    private final OriginalLiveOpeningBody.DisplaySample auditedDisplay =
            new OriginalLiveOpeningBody.DisplaySample();

    private void auditedSquareSnake(Game game, OriginalLiveOpeningBody live) {
        this.rigidSnakeColumns = this.original.terrain.mode == 7;
        boolean outline = OriginalOpeningMaterial.snakeOutline(game);
        int color = OriginalOpeningMaterial.faceColor(outline, game.shield > 0f);
        int edge = OriginalOpeningMaterial.edgeColor(outline);
        boolean timed=this.auditedDisplay.owner==live;
        OriginalMode3RenderRing ring = timed?this.auditedDisplay.ring:live.auditedSquareRing();
        // Terrain still uses the committed chart origin. Body and camera
        // consume one frame sample, with that same chart as reference.
        OriginalLiveOpeningBody.Point anchor=live.pose();
        OriginalLiveOpeningBody.Point head = timed?this.auditedDisplay.pose:anchor;
        int residual = timed?this.auditedDisplay.residual:live.quarterResidualQ12(), last = live.retained() - 1;
        auditedSquareSection(SnakeMesh.HEAD, 0, game, anchor, head, ring.rawHeadAngles(residual));
        faceSet(SnakeMesh.HEAD_F, color);
        ridges(SnakeMesh.HEAD_EDGE, edge);
        for (int back = 2; back < last; back += 2) {
            auditedSquareSection(SnakeMesh.RING, 15, game, anchor, ring.center(back, residual), ring.visualAngles(back, residual));
            faceSet(SnakeMesh.BODY_F, OriginalOpeningMaterial.bodyBandColor(color, (back >> 1) - 1));
            if (this.ribStencil) {
                for (int vertex : OriginalSnakeRib.TRANSVERSE) snakeRibVertex(vertex, edge);
                ridges(OriginalSnakeRib.LONGITUDINAL, edge);
            } else ridges(SnakeMesh.RING_EDGE, edge);
            advanceSnakeSection();
        }
        // 3f65c saves the last *rendered* even ring matrix; 3f8ac and
        // 3fb04 reuse it for the terminal sleeve and taper. The terminal
        // mesh itself extends backwards, so the oldest retained sample is
        // not another rendered anchor. Before the first band the last
        // matrix is the head's (3f1c4).
        int tailBack = last > 2 ? ((last - 1) & ~1) : 0;
        OriginalLiveOpeningBody.Point tail = tailBack == 0 ? head : ring.center(tailBack, residual);
        OriginalLiveOpeningBody.Point tailAngle = tailBack == 0
                ? ring.rawHeadAngles(residual) : ring.visualAngles(tailBack, residual);
        if (last > 0) {
            auditedSquareSection(SnakeMesh.RING, 15, game, anchor, tail, tailAngle);
            faceSet(SnakeMesh.BODY_F, color);
        }
        auditedSquareSection(SnakeMesh.TAIL, 0, game, anchor, tail, tailAngle);
        faceSet(SnakeMesh.TAIL_F, color);
        ridges(TAIL_EDGE, edge);
    }
    private boolean terminalSleeveHasSpan() {
        for (int i = 0; i < OriginalSnakeRib.LONGITUDINAL.length; i += 2) {
            int front = 3 * OriginalSnakeRib.LONGITUDINAL[i];
            int back = 3 * OriginalSnakeRib.LONGITUDINAL[i + 1];
            // ridges() builds width in the local XZ plane.
            if (part[front] != part[back] || part[front + 2] != part[back + 2]) return true;
        }
        return false;
    }

    private void liveSnake(Game game, OriginalLiveOpeningBody originalLiveOpeningBody) {
        if (originalLiveOpeningBody.auditedSquareRing() != null) {
            auditedSquareSnake(game, originalLiveOpeningBody);
            return;
        }
        this.rigidSnakeColumns = this.original.terrain.mode == 7;
        boolean zSnakeOutline = OriginalOpeningMaterial.snakeOutline(game);
        int iFaceColor = OriginalOpeningMaterial.faceColor(zSnakeOutline, game.shield > 0.0f);
        int iEdgeColor = OriginalOpeningMaterial.edgeColor(zSnakeOutline);
        liveSection(game, originalLiveOpeningBody, SnakeMesh.HEAD, 0, 0);
        faceSet(SnakeMesh.HEAD_F, iFaceColor);
        ridges(SnakeMesh.HEAD_EDGE, iEdgeColor);
        int iRetained = originalLiveOpeningBody.retained() - 1;
        for (int i = 2; i <= iRetained; i += 2) {
            liveSection(game, originalLiveOpeningBody, SnakeMesh.RING, 15, i);
            faceSet(SnakeMesh.BODY_F, i < iRetained
                    ? OriginalOpeningMaterial.bodyBandColor(iFaceColor, (i >> 1) - 1) : iFaceColor);
            if (this.ribStencil) {
                for (int i2 : OriginalSnakeRib.TRANSVERSE) {
                    snakeRibVertex(i2, iEdgeColor);
                }
                ridges(OriginalSnakeRib.LONGITUDINAL, iEdgeColor);
            } else {
                ridges(SnakeMesh.RING_EDGE, iEdgeColor);
            }
            advanceSnakeSection();
        }
        if ((iRetained & 1) != 0) {
            liveSection(game, originalLiveOpeningBody, SnakeMesh.RING, 15, iRetained);
            faceSet(SnakeMesh.BODY_F, iFaceColor);
            // SIS 3fa1c submits the transverse rib before the taper. The
            // Android terminal sleeve can span distinct rings, so continue its
            // side outlines here using the same depth-tested ridges as the body.
            if (this.ribStencil) {
                for (int vertex : OriginalSnakeRib.TRANSVERSE) snakeRibVertex(vertex, iEdgeColor);
            } else {
                ridges(OriginalSnakeRib.TRANSVERSE, iEdgeColor);
            }
            if (terminalSleeveHasSpan()) {
                ridges(OriginalSnakeRib.LONGITUDINAL, iEdgeColor);
            }
            advanceSnakeSection();
        }
        liveSection(game, originalLiveOpeningBody, SnakeMesh.TAIL, 0, iRetained);
        faceSet(SnakeMesh.TAIL_F, iFaceColor);
        ridges(TAIL_EDGE, iEdgeColor);
        this.rigidSnakeColumns = false;
    }

    /* JADX WARN: Removed duplicated region for block: B:182:0x02af  */
    /* JADX WARN: Removed duplicated region for block: B:183:0x02b7  */
    /* JADX WARN: Removed duplicated region for block: B:260:0x0416  */
    /* JADX WARN: Removed duplicated region for block: B:263:0x041e  */
    /* JADX WARN: Removed duplicated region for block: B:374:0x062e  */
    /* JADX WARN: Removed duplicated region for block: B:378:0x0662  */
    /* JADX WARN: Removed duplicated region for block: B:380:0x0666  */
    /* JADX WARN: Removed duplicated region for block: B:388:0x0682  */
    /* JADX WARN: Removed duplicated region for block: B:391:0x0695  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    /* Accepted 13c DEX reference control flow, not performance qualified (snake). */
    void snake(Game g, float offsetX, float offsetZ, float presentationFraction) {
        SceneDexRegs state=new SceneDexRegs(65);
        state.bodyBandCount=Math.max(0, (g.units - 2) / 2);
        state.o[60]=this; state.o[61]=g;
        state.n[62]=Float.floatToRawIntBits(offsetX);
        state.n[63]=Float.floatToRawIntBits(offsetZ);
        state.n[64]=Float.floatToRawIntBits(presentationFraction);
        int pc2=0;
        while (pc2 >= 0) {
            switch (pc2 >>> 9) {
            case 0: pc2 = sceneDexsnake_0(state,pc2); break;
            case 1: pc2 = sceneDexsnake_1(state,pc2); break;
            case 2: pc2 = sceneDexsnake_2(state,pc2); break;
            case 3: pc2 = sceneDexsnake_3(state,pc2); break;
            case 4: pc2 = sceneDexsnake_4(state,pc2); break;
            case 5: pc2 = sceneDexsnake_5(state,pc2); break;
            case 6: pc2 = sceneDexsnake_6(state,pc2); break;
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
    }
    private int sceneDexsnake_0(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 0 && pc2 < 512) {
            switch(pc2) {
            case 0: {
                o[9]=o[60]; n[9]=0;
                o[10]=o[61]; n[10]=0;
                retO=((io.monazite.snakes.Game)o[61]).nativeOpeningBody();
                o[0]=retO; n[0]=0;
                n[1]=(((io.monazite.snakes.Scene)o[9]).nativeFaceWorld)?1:0; o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 36; continue; }
            }
            case 24: {
                if ((n[0]==0 && o[0]==null)) { pc2 = 36; continue; }
            }
            case 28: {
                ((io.monazite.snakes.Scene)o[9]).liveSnake(((io.monazite.snakes.Game)o[10]), ((io.monazite.snakes.OriginalLiveOpeningBody)o[0]));
                return -1;
            }
            case 36: {
                n[0]=(((io.monazite.snakes.Scene)o[9]).nativeFaceWorld)?1:0; o[0]=null;
                n[11]=(int)(7L); o[11]=null;
                n[13]=(int)(1L); o[13]=null;
                if ((n[0]==0 && o[0]==null)) { pc2 = 68; continue; }
            }
            case 48: {
                o[0]=((io.monazite.snakes.Scene)o[9]).original; n[0]=0;
                o[0]=((io.monazite.snakes.RuntimeCamera)o[0]).terrain; n[0]=0;
                n[0]=(int)(((io.monazite.snakes.OriginalCameraTarget.Terrain)o[0]).mode); o[0]=null;
                if ((!(n[0]==n[11] && o[0]==o[11]))) { pc2 = 68; continue; }
            }
            case 64: {
                n[0]=(int)(n[13]); o[0]=null;
                pc2=70; continue;
            }
            case 68: {
                n[0]=(int)(0L); o[0]=null;
                // Direct fall-through to 70
            }
            case 70: {
                ((io.monazite.snakes.Scene)o[9]).rigidSnakeColumns=n[0]!=0;
                n[0]=(((io.monazite.snakes.Scene)o[9]).nativeFaceWorld)?1:0; o[0]=null;
                if ((n[0]==0 && o[0]==null)) { pc2 = 98; continue; }
            }
            case 82: {
                retN=(io.monazite.snakes.OriginalOpeningMaterial.snakeOutline(((io.monazite.snakes.Game)o[61])))?1:0;
                n[0]=(int)(retN); o[0]=null;
                if ((n[0]==0 && o[0]==null)) { pc2 = 98; continue; }
            }
            case 94: {
                n[0]=(int)(n[13]); o[0]=null;
                pc2=100; continue;
            }
            case 98: {
                n[0]=(int)(0L); o[0]=null;
                // Direct fall-through to 100
            }
            case 100: {
                n[1]=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[10]).shield); o[1]=null;
                n[14]=(int)(0L); o[14]=null;
                n[1]=(int)((Float.intBitsToFloat((int)n[1])>Float.intBitsToFloat((int)n[14])?1:(Float.intBitsToFloat((int)n[1])==Float.intBitsToFloat((int)n[14])?0:-1))); o[1]=null;
                if (((int)n[1] <= 0)) { pc2 = 118; continue; }
            }
            case 114: {
                n[1]=(int)(n[13]); o[1]=null;
                pc2=120; continue;
            }
            case 118: {
                n[1]=(int)(0L); o[1]=null;
                // Direct fall-through to 120
            }
            case 120: {
                retN=io.monazite.snakes.OriginalOpeningMaterial.faceColor(n[0]!=0, n[1]!=0);
                n[15]=(int)(retN); o[15]=null;
                retN=io.monazite.snakes.OriginalOpeningMaterial.edgeColor(n[0]!=0);
                n[8]=(int)(retN); o[8]=null;
                n[0]=(int)(((io.monazite.snakes.Game)o[10]).head); o[0]=null;
                retN=((io.monazite.snakes.Game)o[10]).face((int)n[0]);
                n[7]=(int)(retN); o[7]=null;
                retN=io.monazite.snakes.RuntimeCamera.precedingFace(((io.monazite.snakes.Game)o[61]));
                n[0]=(int)(retN); o[0]=null;
                n[1]=(((io.monazite.snakes.Scene)o[9]).nativeFaceWorld)?1:0; o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 174; continue; }
            }
            case 164: {
                if ((n[7]==n[0] && o[7]==o[0])) { pc2 = 174; continue; }
            }
            case 168: {
                n[16]=(int)(n[13]); o[16]=null;
                pc2=178; continue;
            }
            case 174: {
                n[16]=(int)(0L); o[16]=null;
                // Direct fall-through to 178
            }
            case 178: {
                if ((n[16]==0 && o[16]==null)) { pc2 = 200; continue; }
            }
            case 182: {
                n[1]=(int)(((io.monazite.snakes.Game)o[10]).heading); o[1]=null;
                n[1]=Float.floatToRawIntBits((float)((int)n[1])); o[1]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[61]).stepAngle());
                n[2]=(int)(retN); o[2]=null;
                n[1]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) * (Float.intBitsToFloat((int)n[2]))); o[1]=null;
                pc2=204; continue;
            }
            case 200: {
                n[1]=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[10]).angle); o[1]=null;
                // Direct fall-through to 204
            }
            case 204: {
                n[1]=Double.doubleToRawLongBits((double)(Float.intBitsToFloat((int)n[1]))); o[1]=null;
                retN=Double.doubleToRawLongBits(java.lang.Math.cos(Double.longBitsToDouble(n[1])));
                n[3]=retN; o[3]=null;
                n[6]=Float.floatToRawIntBits((float)(Double.longBitsToDouble(n[3]))); o[6]=null;
                retN=Double.doubleToRawLongBits(java.lang.Math.sin(Double.longBitsToDouble(n[1])));
                n[1]=retN; o[1]=null;
                n[5]=Float.floatToRawIntBits((float)(Double.longBitsToDouble(n[1]))); o[5]=null;
                n[1]=(((io.monazite.snakes.Scene)o[9]).nativeFaceWorld)?1:0; o[1]=null;
                n[17]=(int)(1056964608L); o[17]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 244; continue; }
            }
            case 238: {
                n[18]=(int)(n[17]); o[18]=null;
                pc2=248; continue;
            }
            case 244: {
                n[18]=(int)(n[14]); o[18]=null;
                // Direct fall-through to 248
            }
            case 248: {
                n[1]=(((io.monazite.snakes.Scene)o[9]).nativeFaceWorld)?1:0; o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 270; continue; }
            }
            case 256: {
                retN=Float.floatToRawIntBits(io.monazite.snakes.RuntimeCamera.localHeadY(((io.monazite.snakes.Game)o[61])));
                n[1]=(int)(retN); o[1]=null;
                n[19]=(int)(n[1]); o[19]=null;
                pc2=274; continue;
            }
            case 270: {
                n[19]=(int)(n[14]); o[19]=null;
                // Direct fall-through to 274
            }
            case 274: {
                if ((n[16]==0 && o[16]==null)) { pc2 = 300; continue; }
            }
            case 278: {
                retN=io.monazite.snakes.RuntimeCamera.faceStepQ12(((io.monazite.snakes.Game)o[61]));
                n[1]=(int)(retN); o[1]=null;
                retN=Float.floatToRawIntBits(io.monazite.snakes.OriginalSnakeHeadPose.tilt((int)n[0], (int)n[7], (int)n[1]));
                n[0]=(int)(retN); o[0]=null;
                n[20]=(int)(n[0]); o[20]=null;
                pc2=304; continue;
            }
            case 300: {
                n[20]=(int)(n[14]); o[20]=null;
                // Direct fall-through to 304
            }
            case 304: {
                o[1]=io.monazite.snakes.SnakeMesh.HEAD; n[1]=0;
                n[3]=(int)(0L); o[3]=null;
                n[4]=(int)(0L); o[4]=null;
                n[2]=(int)(0L); o[2]=null;
                o[0]=o[60]; n[0]=0;
                n[21]=(int)(n[5]); o[21]=null;
                n[5]=(int)(n[6]); o[5]=null;
                n[22]=(int)(n[6]); o[22]=null;
                n[6]=(int)(n[21]); o[6]=null;
                n[12]=(int)(n[7]); o[12]=null;
                n[7]=(int)(n[19]); o[7]=null;
                n[11]=(int)(n[8]); o[11]=null;
                n[8]=(int)(n[20]); o[8]=null;
                ((io.monazite.snakes.Scene)o[0]).section(((int[])o[1]), (int)n[2], Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[4]), Float.intBitsToFloat((int)n[5]), Float.intBitsToFloat((int)n[6]), Float.intBitsToFloat((int)n[7]), Float.intBitsToFloat((int)n[8]));
                o[0]=io.monazite.snakes.SnakeMesh.HEAD_F; n[0]=0;
                ((io.monazite.snakes.Scene)o[9]).faceSet(((int[])o[0]), (int)n[15]);
                o[0]=io.monazite.snakes.SnakeMesh.HEAD_EDGE; n[0]=0;
                ((io.monazite.snakes.Scene)o[9]).ridges(((int[])o[0]), (int)n[11]);
                n[0]=(int)(((io.monazite.snakes.Game)o[10]).units); o[0]=null;
                n[0]=(int)(((int)n[0]) - ((int)n[13])); o[0]=null;
                n[0]=Float.floatToRawIntBits((float)((int)n[0])); o[0]=null;
                n[24]=(int)(1048576000L); o[24]=null;
                n[0]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[0])) * (Float.intBitsToFloat((int)n[24]))); o[0]=null;
                if ((n[16]==0 && o[16]==null)) { pc2 = 400; continue; }
            }
            case 390: {
                retN=Float.floatToRawIntBits(io.monazite.snakes.OriginalSnakeHeadPose.localBodyTilt(n[13]!=0));
                n[1]=(int)(retN); o[1]=null;
                pc2=406; continue;
            }
            case 400: {
                n[1]=(int)(1078530011L); o[1]=null;
                // Direct fall-through to 406
            }
            case 406: {
                n[25]=(int)(n[1]); o[25]=null;
                n[1]=(((io.monazite.snakes.Scene)o[9]).nativeFaceWorld)?1:0; o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 428; continue; }
            }
            case 418: {
                retN=Float.floatToRawIntBits(io.monazite.snakes.OriginalSnakeRingStations.firstDistance(Float.intBitsToFloat((int)n[64])));
                n[1]=(int)(retN); o[1]=null;
                pc2=432; continue;
            }
            case 428: {
                n[1]=(int)(n[17]); o[1]=null;
                // Direct fall-through to 432
            }
            case 432: {
                n[2]=(((io.monazite.snakes.Scene)o[9]).nativeFaceWorld)?1:0; o[2]=null;
                if ((n[2]==0 && o[2]==null)) { pc2 = 520; continue; }
            }
            case 440: {
                if ((!(n[16]==0 && o[16]==null))) { pc2 = 520; continue; }
            }
            case 444: {
                n[2]=(((io.monazite.snakes.Game)o[10]).training)?1:0; o[2]=null;
                if ((!(n[2]==0 && o[2]==null))) { pc2 = 520; continue; }
            }
            case 452: {
                n[2]=(((io.monazite.snakes.Game)o[10]).wait)?1:0; o[2]=null;
                if ((!(n[2]==0 && o[2]==null))) { pc2 = 520; continue; }
            }
            case 460: {
                n[2]=(((io.monazite.snakes.Game)o[10]).launching)?1:0; o[2]=null;
                if ((!(n[2]==0 && o[2]==null))) { pc2 = 520; continue; }
            }
            case 468: {
                retN=(((io.monazite.snakes.Game)o[61]).dying())?1:0;
                n[2]=(int)(retN); o[2]=null;
                if ((!(n[2]==0 && o[2]==null))) { pc2 = 520; continue; }
            }
            case 480: {
                o[2]=((io.monazite.snakes.Game)o[10]).respawn; n[2]=0;
                if ((!(n[2]==0 && o[2]==null))) { pc2 = 520; continue; }
            }
            case 488: {
                n[2]=(((io.monazite.snakes.Game)o[10]).done)?1:0; o[2]=null;
                if ((!(n[2]==0 && o[2]==null))) { pc2 = 520; continue; }
            }
            case 496: {
                n[2]=(((io.monazite.snakes.Game)o[10]).over)?1:0; o[2]=null;
                if ((!(n[2]==0 && o[2]==null))) { pc2 = 520; continue; }
            }
            case 504: {
                n[2]=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[10]).flip); o[2]=null;
                n[2]=(int)((Float.intBitsToFloat((int)n[2])>Float.intBitsToFloat((int)n[14])?1:(Float.intBitsToFloat((int)n[2])==Float.intBitsToFloat((int)n[14])?0:-1))); o[2]=null;
                pc2=(!(n[2]==0 && o[2]==null))?520:516; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexsnake_1(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 512 && pc2 < 1024) {
            switch(pc2) {
            case 516: {
                n[2]=(int)(n[13]); o[2]=null;
                pc2=522; continue;
            }
            case 520: {
                n[2]=(int)(0L); o[2]=null;
                // Direct fall-through to 522
            }
            case 522: {
                if ((n[2]==0 && o[2]==null)) { pc2 = 552; continue; }
            }
            case 526: {
                n[3]=(int)(((io.monazite.snakes.Game)o[10]).rawMode); o[3]=null;
                n[4]=(int)(2L); o[4]=null;
                if ((!(n[3]==n[4] && o[3]==o[4]))) { pc2 = 552; continue; }
            }
            case 536: {
                n[3]=(int)(((io.monazite.snakes.Game)o[10]).dirs); o[3]=null;
                n[4]=(int)(4L); o[4]=null;
                if ((!(n[3]==n[4] && o[3]==o[4]))) { pc2 = 552; continue; }
            }
            case 546: {
                n[16]=(int)(n[13]); o[16]=null;
                pc2=556; continue;
            }
            case 552: {
                n[16]=(int)(0L); o[16]=null;
                // Direct fall-through to 556
            }
            case 556: {
                if ((n[2]==0 && o[2]==null)) { pc2 = 588; continue; }
            }
            case 560: {
                n[2]=(((io.monazite.snakes.Game)o[10]).ending)?1:0; o[2]=null;
                if ((!(n[2]==0 && o[2]==null))) { pc2 = 588; continue; }
            }
            case 568: {
                o[2]=((io.monazite.snakes.Scene)o[9]).original; n[2]=0;
                retN=(((io.monazite.snakes.RuntimeCamera)o[2]).opening())?1:0;
                n[2]=(int)(retN); o[2]=null;
                if ((!(n[2]==0 && o[2]==null))) { pc2 = 588; continue; }
            }
            case 584: {
                n[2]=(int)(n[13]); o[2]=null;
                pc2=590; continue;
            }
            case 588: {
                n[2]=(int)(0L); o[2]=null;
                // Direct fall-through to 590
            }
            case 590: {
                if ((n[2]==0 && o[2]==null)) { pc2 = 606; continue; }
            }
            case 594: {
                retN=((io.monazite.snakes.Game)o[61]).curvedPresentationLength();
                n[3]=(int)(retN); o[3]=null;
                n[8]=(int)(n[3]); o[8]=null;
                pc2=608; continue;
            }
            case 606: {
                n[8]=(int)(0L); o[8]=null;
                // Direct fall-through to 608
            }
            case 608: {
                if ((n[2]==0 && o[2]==null)) { pc2 = 642; continue; }
            }
            case 612: {
                if ((!(n[16]==0 && o[16]==null))) { pc2 = 636; continue; }
            }
            case 616: {
                n[2]=(int)(((io.monazite.snakes.Game)o[10]).rawMode); o[2]=null;
                n[3]=(int)(7L); o[3]=null;
                if ((!(n[2]==n[3] && o[2]==o[3]))) { pc2 = 642; continue; }
            }
            case 626: {
                n[2]=(int)(((io.monazite.snakes.Game)o[10]).dirs); o[2]=null;
                n[3]=(int)(6L); o[3]=null;
                if ((!(n[2]==n[3] && o[2]==o[3]))) { pc2 = 642; continue; }
            }
            case 636: {
                n[23]=(int)(n[13]); o[23]=null;
                pc2=646; continue;
            }
            case 642: {
                n[23]=(int)(0L); o[23]=null;
                // Direct fall-through to 646
            }
            case 646: {
                if (((int)n[8] <= 0)) { pc2 = 654; continue; }
            }
            case 650: {
                n[1]=(int)(n[17]); o[1]=null;
                // Direct fall-through to 654
            }
            case 654: {
                if ((!(n[16]==0 && o[16]==null))) { pc2 = 670; continue; }
            }
            case 658: {
                if ((n[23]==0 && o[23]==null)) { pc2 = 664; continue; }
            }
            case 662: {
                pc2=670; continue;
            }
            case 664: {
                n[26]=(int)(n[14]); o[26]=null;
                pc2=678; continue;
            }
            case 670: {
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) - (Float.intBitsToFloat((int)n[17]))); o[2]=null;
                n[26]=(int)(n[2]); o[26]=null;
                // Direct fall-through to 678
            }
            case 678: {
                n[27]=(int)(1065353216L); o[27]=null;
                n[28]=(int)(-1L); o[28]=null;
                if ((n[16]==0 && o[16]==null)) { pc2 = 750; continue; }
            }
            case 690: {
                n[2]=(int)((Float.intBitsToFloat((int)n[64])>Float.intBitsToFloat((int)n[14])?1:(Float.intBitsToFloat((int)n[64])==Float.intBitsToFloat((int)n[14])?0:-1))); o[2]=null;
                if (((int)n[2] < 0)) { pc2 = 750; continue; }
            }
            case 698: {
                n[2]=(int)((Float.intBitsToFloat((int)n[64])<Float.intBitsToFloat((int)n[27])?-1:(Float.intBitsToFloat((int)n[64])==Float.intBitsToFloat((int)n[27])?0:1))); o[2]=null;
                if (((int)n[2] >= 0)) { pc2 = 750; continue; }
            }
            case 706: {
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[0])) - (Float.intBitsToFloat((int)n[64]))); o[2]=null;
                retN=Float.floatToRawIntBits(java.lang.Math.max(Float.intBitsToFloat((int)n[14]), Float.intBitsToFloat((int)n[2])));
                n[2]=(int)(retN); o[2]=null;
                n[2]=Double.doubleToRawLongBits((double)(Float.intBitsToFloat((int)n[2]))); o[2]=null;
                retN=Double.doubleToRawLongBits(java.lang.Math.ceil(Double.longBitsToDouble(n[2])));
                n[2]=retN; o[2]=null;
                n[2]=(int)((int)(Double.longBitsToDouble(n[2]))); o[2]=null;
                n[2]=(int)(((int)n[2]) + ((int)n[13])); o[2]=null;
                retN=io.monazite.snakes.RuntimeCamera.geometryPrevious(((io.monazite.snakes.Game)o[61]));
                n[3]=(int)(retN); o[3]=null;
                retN=io.monazite.snakes.Scene.retainedStraightTail(((io.monazite.snakes.Game)o[10]), (int)n[2], (int)n[3]);
                n[2]=(int)(retN); o[2]=null;
                pc2=754; continue;
            }
            case 750: {
                n[2]=(int)(n[28]); o[2]=null;
                // Direct fall-through to 754
            }
            case 754: {
                if (((int)n[8] <= 0)) { pc2 = 762; continue; }
            }
            case 758: {
                n[2]=(int)(((int)n[8]) + (-1)); o[2]=null;
                // Direct fall-through to 762
            }
            case 762: {
                n[29]=(int)(n[2]); o[29]=null;
                if (((int)n[29] < 0)) { pc2 = 776; continue; }
            }
            case 770: {
                n[2]=(int)(((int)n[29]) + (1)); o[2]=null;
                pc2=780; continue;
            }
            case 776: {
                n[2]=(int)(((io.monazite.snakes.Game)o[10]).length); o[2]=null;
                // Direct fall-through to 780
            }
            case 780: {
                n[7]=(int)(n[2]); o[7]=null;
                n[30]=(int)(925353388L); o[30]=null;
                if (((int)n[8] <= 0)) { pc2 = 798; continue; }
            }
            case 792: {
                n[31]=(int)(n[30]); o[31]=null;
                pc2=808; continue;
            }
            case 798: {
                n[2]=(int)(981668463L); o[2]=null;
                n[31]=(int)(n[2]); o[31]=null;
                // Direct fall-through to 808
            }
            case 808: {
                n[32]=(int)(953267991L); o[32]=null;
                if (((int)n[8] <= 0)) { pc2 = 824; continue; }
            }
            case 818: {
                n[33]=(int)(n[30]); o[33]=null;
                pc2=828; continue;
            }
            case 824: {
                n[33]=(int)(n[32]); o[33]=null;
                // Direct fall-through to 828
            }
            case 828: {
                n[6]=(int)(n[0]); o[6]=null;
                n[5]=(int)(n[1]); o[5]=null;
                n[2]=(int)(n[13]); o[2]=null;
                n[3]=(int)(n[14]); o[3]=null;
                n[4]=(int)(n[3]); o[4]=null;
                n[34]=(int)(n[19]); o[34]=null;
                n[35]=(int)(n[20]); o[35]=null;
                // Direct fall-through to 846
            }
            case 846: {
                n[0]=(int)((Float.intBitsToFloat((int)n[6])>Float.intBitsToFloat((int)n[31])?1:(Float.intBitsToFloat((int)n[6])==Float.intBitsToFloat((int)n[31])?0:-1))); o[0]=null;
                if (((int)n[0] <= 0)) { pc2 = 3536; continue; }
            }
            case 854: {
                if (((int)n[2] >= (int)n[7])) { pc2 = 864; continue; }
            }
            case 858: {
                n[36]=(int)(n[13]); o[36]=null;
                pc2=868; continue;
            }
            case 864: {
                n[36]=(int)(0L); o[36]=null;
                // Direct fall-through to 868
            }
            case 868: {
                if ((n[36]==0 && o[36]==null)) { pc2 = 906; continue; }
            }
            case 872: {
                if (((int)n[29] < 0)) { pc2 = 890; continue; }
            }
            case 876: {
                n[0]=(int)(((int)n[2]) + (-1)); o[0]=null;
                retN=((io.monazite.snakes.Game)o[10]).presentationBodyCell((int)n[0]);
                n[0]=(int)(retN); o[0]=null;
                pc2=902; continue;
            }
            case 890: {
                o[0]=((io.monazite.snakes.Game)o[10]).body; n[0]=0;
                n[1]=(int)(((int)n[2]) + (-1)); o[1]=null;
                n[0]=(int)((o[0] instanceof float[]?Float.floatToRawIntBits(((float[])o[0])[(int)n[1]]):((int[])o[0])[(int)n[1]])); o[0]=null;
                // Direct fall-through to 902
            }
            case 902: {
                n[1]=(int)(n[0]); o[1]=null;
                pc2=910; continue;
            }
            case 906: {
                n[1]=(int)(n[28]); o[1]=null;
                // Direct fall-through to 910
            }
            case 910: {
                if ((n[36]==0 && o[36]==null)) { pc2 = 938; continue; }
            }
            case 914: {
                if (((int)n[29] < 0)) { pc2 = 928; continue; }
            }
            case 918: {
                retN=((io.monazite.snakes.Game)o[10]).presentationBodyCell((int)n[2]);
                n[0]=(int)(retN); o[0]=null;
                pc2=942; continue;
            }
            case 928: {
                o[0]=((io.monazite.snakes.Game)o[10]).body; n[0]=0;
                n[0]=(int)((o[0] instanceof float[]?Float.floatToRawIntBits(((float[])o[0])[(int)n[2]]):((int[])o[0])[(int)n[2]])); o[0]=null;
                pc2=942; continue;
            }
            case 938: {
                n[0]=(int)(n[28]); o[0]=null;
                // Direct fall-through to 942
            }
            case 942: {
                if ((n[36]==0 && o[36]==null)) { pc2 = 974; continue; }
            }
            case 946: {
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[10]).dx((int)n[1], (int)n[0]));
                n[37]=(int)(retN); o[37]=null;
                if ((!(n[2]==n[13] && o[2]==o[13]))) { pc2 = 964; continue; }
            }
            case 958: {
                n[38]=(int)(n[62]); o[38]=null;
                pc2=968; continue;
            }
            case 964: {
                n[38]=(int)(n[14]); o[38]=null;
                // Direct fall-through to 968
            }
            case 968: {
                n[37]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[37])) + (Float.intBitsToFloat((int)n[38]))); o[37]=null;
                pc2=978; continue;
            }
            case 974: {
                n[37]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[22])) * (Float.intBitsToFloat((int)n[6]))); o[37]=null;
                // Direct fall-through to 978
            }
            case 978: {
                if ((n[36]==0 && o[36]==null)) { pc2 = 1010; continue; }
            }
            case 982: {
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[10]).dz((int)n[1], (int)n[0]));
                n[38]=(int)(retN); o[38]=null;
                if ((!(n[2]==n[13] && o[2]==o[13]))) { pc2 = 1000; continue; }
            }
            case 994: {
                n[39]=(int)(n[63]); o[39]=null;
                pc2=1004; continue;
            }
            case 1000: {
                n[39]=(int)(n[14]); o[39]=null;
                // Direct fall-through to 1004
            }
            case 1004: {
                n[38]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[38])) + (Float.intBitsToFloat((int)n[39]))); o[38]=null;
                pc2=1014; continue;
            }
            case 1010: {
                n[38]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[21])) * (Float.intBitsToFloat((int)n[6]))); o[38]=null;
                // Direct fall-through to 1014
            }
            case 1014: {
                if ((n[36]==0 && o[36]==null)) { pc2 = 1426; continue; }
            }
            case 1018: {
                retN=(((io.monazite.snakes.Scene)o[60]).boundedBoard())?1:0;
                n[39]=(int)(retN); o[39]=null;
                pc2=(!(n[39]==0 && o[39]==null))?1046:1030; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexsnake_2(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 1024 && pc2 < 1536) {
            switch(pc2) {
            case 1030: {
                o[14]=((io.monazite.snakes.Scene)o[9]).curve; n[14]=0;
                retN=(((io.monazite.snakes.BoardGeometry.Curve)o[14]).curved())?1:0;
                n[14]=(int)(retN); o[14]=null;
                if ((n[14]==0 && o[14]==null)) { pc2 = 1096; continue; }
            }
            case 1046: {
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[10]).x((int)n[1]));
                n[14]=(int)(retN); o[14]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[10]).x((int)n[0]));
                n[40]=(int)(retN); o[40]=null;
                n[14]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[14])) - (Float.intBitsToFloat((int)n[40]))); o[14]=null;
                retN=Float.floatToRawIntBits(java.lang.Math.abs(Float.intBitsToFloat((int)n[14])));
                n[14]=(int)(retN); o[14]=null;
                n[13]=(int)(((io.monazite.snakes.Game)o[10]).n); o[13]=null;
                n[13]=Float.floatToRawIntBits((float)((int)n[13])); o[13]=null;
                n[41]=(int)(1073741824L); o[41]=null;
                n[13]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[13])) / (Float.intBitsToFloat((int)n[41]))); o[13]=null;
                n[13]=(int)((Float.intBitsToFloat((int)n[14])>Float.intBitsToFloat((int)n[13])?1:(Float.intBitsToFloat((int)n[14])==Float.intBitsToFloat((int)n[13])?0:-1))); o[13]=null;
                if (((int)n[13] > 0)) { pc2 = 1174; continue; }
            }
            case 1096: {
                retN=(((io.monazite.snakes.Scene)o[60]).boundedBoard())?1:0;
                n[13]=(int)(retN); o[13]=null;
                if ((n[13]==0 && o[13]==null)) { pc2 = 1160; continue; }
            }
            case 1108: {
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[10]).z((int)n[1]));
                n[13]=(int)(retN); o[13]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[10]).z((int)n[0]));
                n[14]=(int)(retN); o[14]=null;
                n[13]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[13])) - (Float.intBitsToFloat((int)n[14]))); o[13]=null;
                retN=Float.floatToRawIntBits(java.lang.Math.abs(Float.intBitsToFloat((int)n[13])));
                n[13]=(int)(retN); o[13]=null;
                n[14]=(int)(((io.monazite.snakes.Game)o[10]).n); o[14]=null;
                n[14]=Float.floatToRawIntBits((float)((int)n[14])); o[14]=null;
                n[41]=(int)(1053609165L); o[41]=null;
                n[14]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[14])) * (Float.intBitsToFloat((int)n[41]))); o[14]=null;
                n[13]=(int)((Float.intBitsToFloat((int)n[13])>Float.intBitsToFloat((int)n[14])?1:(Float.intBitsToFloat((int)n[13])==Float.intBitsToFloat((int)n[14])?0:-1))); o[13]=null;
                if (((int)n[13] <= 0)) { pc2 = 1160; continue; }
            }
            case 1158: {
                pc2=1174; continue;
            }
            case 1160: {
                n[45]=(int)(n[7]); o[45]=null;
                n[13]=(int)(n[8]); o[13]=null;
                n[8]=(int)(n[2]); o[8]=null;
                n[2]=(int)(n[6]); o[2]=null;
                pc2=1436; continue;
            }
            case 1174: {
                n[1]=(int)(((io.monazite.snakes.Game)o[10]).head); o[1]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[9]).renderDx(((io.monazite.snakes.Game)o[10]), (int)n[0], (int)n[1]));
                n[1]=(int)(retN); o[1]=null;
                n[13]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) - (Float.intBitsToFloat((int)n[62]))); o[13]=null;
                n[1]=(int)(((io.monazite.snakes.Game)o[10]).head); o[1]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[9]).renderDz(((io.monazite.snakes.Game)o[10]), (int)n[0], (int)n[1]));
                n[1]=(int)(retN); o[1]=null;
                n[14]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) - (Float.intBitsToFloat((int)n[63]))); o[14]=null;
                retN=((io.monazite.snakes.Game)o[10]).face((int)n[0]);
                n[1]=(int)(retN); o[1]=null;
                n[3]=(int)(((io.monazite.snakes.Scene)o[9]).activeFace); o[3]=null;
                retN=Float.floatToRawIntBits(io.monazite.snakes.BoardGeometry.surface((int)n[1], (int)n[3]));
                n[1]=(int)(retN); o[1]=null;
                n[34]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[18])) + (Float.intBitsToFloat((int)n[1]))); o[34]=null;
                retN=((io.monazite.snakes.Game)o[10]).face((int)n[0]);
                n[0]=(int)(retN); o[0]=null;
                n[1]=(int)(((io.monazite.snakes.Scene)o[9]).activeFace); o[1]=null;
                if ((n[0]==n[1] && o[0]==o[1])) { pc2 = 1252; continue; }
            }
            case 1246: {
                n[35]=(int)(n[25]); o[35]=null;
                pc2=1256; continue;
            }
            case 1252: {
                n[35]=(int)(0L); o[35]=null;
                // Direct fall-through to 1256
            }
            case 1256: {
                o[1]=io.monazite.snakes.SnakeMesh.RING; n[1]=0;
                n[3]=(int)(0L); o[3]=null;
                o[0]=o[60]; n[0]=0;
                n[4]=(int)(n[2]); o[4]=null;
                n[2]=(int)(n[3]); o[2]=null;
                n[3]=(int)(n[13]); o[3]=null;
                n[42]=(int)(n[4]); o[42]=null;
                n[4]=(int)(n[14]); o[4]=null;
                n[43]=(int)(n[5]); o[43]=null;
                n[5]=(int)(n[22]); o[5]=null;
                n[44]=(int)(n[6]); o[44]=null;
                n[6]=(int)(n[21]); o[6]=null;
                n[45]=(int)(n[7]); o[45]=null;
                n[7]=(int)(n[34]); o[7]=null;
                n[36]=(int)(n[13]); o[36]=null;
                n[13]=(int)(n[8]); o[13]=null;
                n[8]=(int)(n[35]); o[8]=null;
                ((io.monazite.snakes.Scene)o[0]).section(((int[])o[1]), (int)n[2], Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[4]), Float.intBitsToFloat((int)n[5]), Float.intBitsToFloat((int)n[6]), Float.intBitsToFloat((int)n[7]), Float.intBitsToFloat((int)n[8]));
                n[0]=(((io.monazite.snakes.Scene)o[9]).nativeFaceWorld)?1:0; o[0]=null;
                if ((n[0]==0 && o[0]==null)) { pc2 = 1342; continue; }
            }
            case 1326: {
                n[8]=(int)(n[42]); o[8]=null;
                n[0]=(int)(1L); o[0]=null;
                if ((!(n[8]==n[0] && o[8]==o[0]))) { pc2 = 1346; continue; }
            }
            case 1336: {
                n[0]=(int)(n[64]); o[0]=null;
                pc2=1350; continue;
            }
            case 1342: {
                n[8]=(int)(n[42]); o[8]=null;
                // Direct fall-through to 1346
            }
            case 1346: {
                n[0]=(int)(n[27]); o[0]=null;
                // Direct fall-through to 1350
            }
            case 1350: {
                n[2]=(int)(n[44]); o[2]=null;
                retN=Float.floatToRawIntBits(java.lang.Math.min(Float.intBitsToFloat((int)n[2]), Float.intBitsToFloat((int)n[0])));
                n[0]=(int)(retN); o[0]=null;
                n[6]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) - (Float.intBitsToFloat((int)n[0]))); o[6]=null;
                n[1]=(((io.monazite.snakes.Scene)o[9]).nativeFaceWorld)?1:0; o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 1390; continue; }
            }
            case 1374: {
                n[5]=(int)(n[43]); o[5]=null;
                retN=Float.floatToRawIntBits(io.monazite.snakes.OriginalSnakeRingStations.skipGap(Float.intBitsToFloat((int)n[5]), Float.intBitsToFloat((int)n[0])));
                n[0]=(int)(retN); o[0]=null;
                n[5]=(int)(n[0]); o[5]=null;
                pc2=1394; continue;
            }
            case 1390: {
                n[5]=(int)(n[43]); o[5]=null;
                // Direct fall-through to 1394
            }
            case 1394: {
                n[57]=(int)(n[8]); o[57]=null;
                n[58]=(int)(n[12]); o[58]=null;
                n[4]=(int)(n[14]); o[4]=null;
                n[3]=(int)(n[36]); o[3]=null;
                n[53]=(int)(n[45]); o[53]=null;
                n[12]=(int)(1L); o[12]=null;
                n[52]=(int)(0L); o[52]=null;
                n[45]=(int)(n[13]); o[45]=null;
                pc2=3510; continue;
            }
            case 1426: {
                n[45]=(int)(n[7]); o[45]=null;
                n[13]=(int)(n[8]); o[13]=null;
                n[8]=(int)(n[2]); o[8]=null;
                n[2]=(int)(n[6]); o[2]=null;
                // Direct fall-through to 1436
            }
            case 1436: {
                if ((n[36]==0 && o[36]==null)) { pc2 = 1466; continue; }
            }
            case 1440: {
                retN=((io.monazite.snakes.Game)o[10]).face((int)n[0]);
                n[6]=(int)(retN); o[6]=null;
                n[7]=(int)(((io.monazite.snakes.Scene)o[9]).activeFace); o[7]=null;
                retN=Float.floatToRawIntBits(io.monazite.snakes.BoardGeometry.surface((int)n[6], (int)n[7]));
                n[6]=(int)(retN); o[6]=null;
                n[6]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[18])) + (Float.intBitsToFloat((int)n[6]))); o[6]=null;
                pc2=1470; continue;
            }
            case 1466: {
                n[6]=(int)(n[34]); o[6]=null;
                // Direct fall-through to 1470
            }
            case 1470: {
                if ((n[36]==0 && o[36]==null)) { pc2 = 1500; continue; }
            }
            case 1474: {
                retN=((io.monazite.snakes.Game)o[10]).face((int)n[0]);
                n[7]=(int)(retN); o[7]=null;
                n[14]=(int)(((io.monazite.snakes.Scene)o[9]).activeFace); o[14]=null;
                if ((n[7]==n[14] && o[7]==o[14])) { pc2 = 1496; continue; }
            }
            case 1490: {
                n[14]=(int)(n[25]); o[14]=null;
                pc2=1504; continue;
            }
            case 1496: {
                n[14]=(int)(0L); o[14]=null;
                pc2=1504; continue;
            }
            case 1500: {
                n[14]=(int)(n[35]); o[14]=null;
                // Direct fall-through to 1504
            }
            case 1504: {
                n[7]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[37])) * (Float.intBitsToFloat((int)n[37]))); o[7]=null;
                n[41]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[38])) * (Float.intBitsToFloat((int)n[38]))); o[41]=null;
                n[7]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[7])) + (Float.intBitsToFloat((int)n[41]))); o[7]=null;
                n[41]=(int)(n[4]); o[41]=null;
                n[43]=(int)(n[5]); o[43]=null;
                n[4]=Double.doubleToRawLongBits((double)(Float.intBitsToFloat((int)n[7]))); o[4]=null;
                retN=Double.doubleToRawLongBits(java.lang.Math.sqrt(Double.longBitsToDouble(n[4])));
                n[4]=retN; o[4]=null;
                n[7]=Float.floatToRawIntBits((float)(Double.longBitsToDouble(n[4]))); o[7]=null;
                n[42]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[6])) - (Float.intBitsToFloat((int)n[34]))); o[42]=null;
                retN=Float.floatToRawIntBits(java.lang.Math.abs(Float.intBitsToFloat((int)n[42])));
                n[4]=(int)(retN); o[4]=null;
                retN=Float.floatToRawIntBits(java.lang.Math.max(Float.intBitsToFloat((int)n[7]), Float.intBitsToFloat((int)n[4])));
                n[4]=(int)(retN); o[4]=null;
                n[5]=(int)((Float.intBitsToFloat((int)n[4])<Float.intBitsToFloat((int)n[33])?-1:(Float.intBitsToFloat((int)n[4])==Float.intBitsToFloat((int)n[33])?0:1))); o[5]=null;
                pc2=((int)n[5] >= 0)?1602:1566; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexsnake_3(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 1536 && pc2 < 2048) {
            switch(pc2) {
            case 1566: {
                n[6]=(int)(n[2]); o[6]=null;
                n[57]=(int)(n[8]); o[57]=null;
                n[58]=(int)(n[12]); o[58]=null;
                n[4]=(int)(n[41]); o[4]=null;
                n[5]=(int)(n[43]); o[5]=null;
                n[53]=(int)(n[45]); o[53]=null;
                n[12]=(int)(1L); o[12]=null;
                n[52]=(int)(0L); o[52]=null;
                n[45]=(int)(n[13]); o[45]=null;
                pc2=3510; continue;
            }
            case 1602: {
                n[5]=(int)((Float.intBitsToFloat((int)n[7])>Float.intBitsToFloat((int)n[33])?1:(Float.intBitsToFloat((int)n[7])==Float.intBitsToFloat((int)n[33])?0:-1))); o[5]=null;
                if (((int)n[5] <= 0)) { pc2 = 1618; continue; }
            }
            case 1610: {
                n[22]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[37])) / (Float.intBitsToFloat((int)n[7]))); o[22]=null;
                n[21]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[38])) / (Float.intBitsToFloat((int)n[7]))); o[21]=null;
                // Direct fall-through to 1618
            }
            case 1618: {
                n[5]=(((io.monazite.snakes.Scene)o[9]).nativeFaceWorld)?1:0; o[5]=null;
                if ((n[5]==0 && o[5]==null)) { pc2 = 1648; continue; }
            }
            case 1626: {
                if ((n[36]==0 && o[36]==null)) { pc2 = 1648; continue; }
            }
            case 1630: {
                n[4]=(int)(1L); o[4]=null;
                if ((!(n[8]==n[4] && o[8]==o[4]))) { pc2 = 1642; continue; }
            }
            case 1636: {
                n[6]=(int)(n[64]); o[6]=null;
                pc2=1650; continue;
            }
            case 1642: {
                n[6]=(int)(n[27]); o[6]=null;
                pc2=1650; continue;
            }
            case 1648: {
                n[6]=(int)(n[4]); o[6]=null;
                // Direct fall-through to 1650
            }
            case 1650: {
                n[4]=(int)((Float.intBitsToFloat((int)n[6])<Float.intBitsToFloat((int)n[33])?-1:(Float.intBitsToFloat((int)n[6])==Float.intBitsToFloat((int)n[33])?0:1))); o[4]=null;
                if (((int)n[4] >= 0)) { pc2 = 1694; continue; }
            }
            case 1658: {
                n[6]=(int)(n[2]); o[6]=null;
                n[57]=(int)(n[8]); o[57]=null;
                n[58]=(int)(n[12]); o[58]=null;
                n[4]=(int)(n[41]); o[4]=null;
                n[5]=(int)(n[43]); o[5]=null;
                n[53]=(int)(n[45]); o[53]=null;
                n[12]=(int)(1L); o[12]=null;
                n[52]=(int)(0L); o[52]=null;
                n[45]=(int)(n[13]); o[45]=null;
                pc2=3510; continue;
            }
            case 1694: {
                retN=Float.floatToRawIntBits(java.lang.Math.min(Float.intBitsToFloat((int)n[6]), Float.intBitsToFloat((int)n[2])));
                n[4]=(int)(retN); o[4]=null;
                n[5]=(((io.monazite.snakes.Scene)o[9]).nativeFaceWorld)?1:0; o[5]=null;
                if ((!(n[5]==0 && o[5]==null))) { pc2 = 1724; continue; }
            }
            case 1710: {
                n[5]=(int)(n[17]); o[5]=null;
                n[44]=(int)(n[34]); o[44]=null;
                n[46]=(int)(n[35]); o[46]=null;
                pc2=1736; continue;
            }
            case 1724: {
                n[44]=(int)(n[34]); o[44]=null;
                n[46]=(int)(n[35]); o[46]=null;
                n[5]=(int)(n[43]); o[5]=null;
                // Direct fall-through to 1736
            }
            case 1736: {
                n[43]=(int)(0L); o[43]=null;
                // Direct fall-through to 1740
            }
            case 1740: {
                n[47]=(int)((Float.intBitsToFloat((int)n[4])>Float.intBitsToFloat((int)n[33])?1:(Float.intBitsToFloat((int)n[4])==Float.intBitsToFloat((int)n[33])?0:-1))); o[47]=null;
                if (((int)n[47] <= 0)) { pc2 = 3474; continue; }
            }
            case 1748: {
                retN=Float.floatToRawIntBits(java.lang.Math.min(Float.intBitsToFloat((int)n[5]), Float.intBitsToFloat((int)n[4])));
                n[44]=(int)(retN); o[44]=null;
                n[46]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[37])) * (Float.intBitsToFloat((int)n[44]))); o[46]=null;
                n[46]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[46])) / (Float.intBitsToFloat((int)n[6]))); o[46]=null;
                n[46]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[3])) - (Float.intBitsToFloat((int)n[46]))); o[46]=null;
                n[3]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[38])) * (Float.intBitsToFloat((int)n[44]))); o[3]=null;
                n[3]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[3])) / (Float.intBitsToFloat((int)n[6]))); o[3]=null;
                n[41]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[41])) - (Float.intBitsToFloat((int)n[3]))); o[41]=null;
                n[43]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[43])) + (Float.intBitsToFloat((int)n[44]))); o[43]=null;
                n[3]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[42])) * (Float.intBitsToFloat((int)n[43]))); o[3]=null;
                n[3]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[3])) / (Float.intBitsToFloat((int)n[6]))); o[3]=null;
                n[47]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[34])) + (Float.intBitsToFloat((int)n[3]))); o[47]=null;
                n[3]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[14])) - (Float.intBitsToFloat((int)n[35]))); o[3]=null;
                n[3]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[3])) * (Float.intBitsToFloat((int)n[43]))); o[3]=null;
                n[3]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[3])) / (Float.intBitsToFloat((int)n[6]))); o[3]=null;
                n[48]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[35])) + (Float.intBitsToFloat((int)n[3]))); o[48]=null;
                n[49]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) - (Float.intBitsToFloat((int)n[44]))); o[49]=null;
                n[50]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[4])) - (Float.intBitsToFloat((int)n[44]))); o[50]=null;
                n[5]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[5])) - (Float.intBitsToFloat((int)n[44]))); o[5]=null;
                n[2]=(int)((Float.intBitsToFloat((int)n[5])<Float.intBitsToFloat((int)n[30])?-1:(Float.intBitsToFloat((int)n[5])==Float.intBitsToFloat((int)n[30])?0:1))); o[2]=null;
                if (((int)n[2] > 0)) { pc2 = 1832; continue; }
            }
            case 1826: {
                n[44]=(int)(1L); o[44]=null;
                pc2=1836; continue;
            }
            case 1832: {
                n[44]=(int)(0L); o[44]=null;
                // Direct fall-through to 1836
            }
            case 1836: {
                if ((n[44]==0 && o[44]==null)) { pc2 = 1846; continue; }
            }
            case 1840: {
                n[51]=(int)(n[17]); o[51]=null;
                pc2=1850; continue;
            }
            case 1846: {
                n[51]=(int)(n[5]); o[51]=null;
                // Direct fall-through to 1850
            }
            case 1850: {
                n[2]=(((io.monazite.snakes.Scene)o[9]).nativeFaceWorld)?1:0; o[2]=null;
                if ((n[2]==0 && o[2]==null)) { pc2 = 1896; continue; }
            }
            case 1858: {
                if ((!(n[44]==0 && o[44]==null))) { pc2 = 1896; continue; }
            }
            case 1862: {
                n[2]=(int)((Float.intBitsToFloat((int)n[49])>Float.intBitsToFloat((int)n[31])?1:(Float.intBitsToFloat((int)n[49])==Float.intBitsToFloat((int)n[31])?0:-1))); o[2]=null;
                if (((int)n[2] <= 0)) { pc2 = 1896; continue; }
            }
            case 1870: {
                n[3]=(int)(n[46]); o[3]=null;
                n[44]=(int)(n[47]); o[44]=null;
                n[46]=(int)(n[48]); o[46]=null;
                n[2]=(int)(n[49]); o[2]=null;
                n[4]=(int)(n[50]); o[4]=null;
                n[5]=(int)(n[51]); o[5]=null;
                pc2=1740; continue;
            }
            case 1896: {
                n[2]=(int)(1040187392L); o[2]=null;
                if (((int)n[13] <= 0)) { pc2 = 2150; continue; }
            }
            case 1906: {
                if ((n[36]==0 && o[36]==null)) { pc2 = 2150; continue; }
            }
            case 1910: {
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[6])) - (Float.intBitsToFloat((int)n[43]))); o[4]=null;
                n[5]=(int)((Float.intBitsToFloat((int)n[4])<Float.intBitsToFloat((int)n[43])?-1:(Float.intBitsToFloat((int)n[4])==Float.intBitsToFloat((int)n[43])?0:1))); o[5]=null;
                if (((int)n[5] >= 0)) { pc2 = 1926; continue; }
            }
            case 1922: {
                n[5]=(int)(1L); o[5]=null;
                pc2=1928; continue;
            }
            case 1926: {
                n[5]=(int)(0L); o[5]=null;
                // Direct fall-through to 1928
            }
            case 1928: {
                if ((n[5]==0 && o[5]==null)) { pc2 = 1934; continue; }
            }
            case 1932: {
                pc2=1938; continue;
            }
            case 1934: {
                n[4]=(int)(n[43]); o[4]=null;
                // Direct fall-through to 1938
            }
            case 1938: {
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) - (Float.intBitsToFloat((int)n[4]))); o[4]=null;
                if ((n[5]==0 && o[5]==null)) { pc2 = 1952; continue; }
            }
            case 1946: {
                n[52]=(int)(((int)n[8]) + (1)); o[52]=null;
                pc2=1956; continue;
            }
            case 1952: {
                n[52]=(int)(((int)n[8]) + (-2)); o[52]=null;
                // Direct fall-through to 1956
            }
            case 1956: {
                n[2]=(int)(n[52]); o[2]=null;
                n[39]=(int)(0L); o[39]=null;
                n[52]=(int)((Float.intBitsToFloat((int)n[4])>Float.intBitsToFloat((int)n[39])?1:(Float.intBitsToFloat((int)n[4])==Float.intBitsToFloat((int)n[39])?0:-1))); o[52]=null;
                if (((int)n[52] <= 0)) { pc2 = 2092; continue; }
            }
            case 1972: {
                if (((int)n[2] < 0)) { pc2 = 2092; continue; }
            }
            case 1976: {
                if (((int)n[2] >= (int)n[13])) { pc2 = 2092; continue; }
            }
            case 1980: {
                retN=((io.monazite.snakes.Game)o[10]).presentationBodyCell((int)n[2]);
                n[2]=(int)(retN); o[2]=null;
                if ((n[5]==0 && o[5]==null)) { pc2 = 1996; continue; }
            }
            case 1992: {
                n[3]=(int)(n[0]); o[3]=null;
                pc2=1998; continue;
            }
            case 1996: {
                n[3]=(int)(n[1]); o[3]=null;
                // Direct fall-through to 1998
            }
            case 1998: {
                if ((n[5]==0 && o[5]==null)) { pc2 = 2006; continue; }
            }
            case 2002: {
                n[5]=(int)(n[4]); o[5]=null;
                pc2=2008; continue;
            }
            case 2006: {
                n[5]=Float.floatToRawIntBits(-(Float.intBitsToFloat((int)n[4]))); o[5]=null;
                // Direct fall-through to 2008
            }
            case 2008: {
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[24])) - (Float.intBitsToFloat((int)n[4]))); o[4]=null;
                n[54]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[22])) * (Float.intBitsToFloat((int)n[4]))); o[54]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[10]).dx((int)n[3], (int)n[2]));
                n[55]=(int)(retN); o[55]=null;
                n[55]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[55])) * (Float.intBitsToFloat((int)n[5]))); o[55]=null;
                n[54]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[54])) + (Float.intBitsToFloat((int)n[55]))); o[54]=null;
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[4])) * (Float.intBitsToFloat((int)n[21]))); o[4]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[10]).dz((int)n[3], (int)n[2]));
                n[2]=(int)(retN); o[2]=null;
                n[5]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[5])) * (Float.intBitsToFloat((int)n[2]))); o[5]=null;
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[4])) + (Float.intBitsToFloat((int)n[5]))); o[4]=null;
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[54])) * (Float.intBitsToFloat((int)n[54]))); o[2]=null;
                n[3]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[4])) * (Float.intBitsToFloat((int)n[4]))); o[3]=null;
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) + (Float.intBitsToFloat((int)n[3]))); o[2]=null;
                n[2]=Double.doubleToRawLongBits((double)(Float.intBitsToFloat((int)n[2]))); o[2]=null;
                retN=Double.doubleToRawLongBits(java.lang.Math.sqrt(Double.longBitsToDouble(n[2])));
                n[2]=retN; o[2]=null;
                n[2]=Float.floatToRawIntBits((float)(Double.longBitsToDouble(n[2]))); o[2]=null;
                n[3]=(int)(1008981770L); o[3]=null;
                n[5]=(int)((Float.intBitsToFloat((int)n[2])>Float.intBitsToFloat((int)n[3])?1:(Float.intBitsToFloat((int)n[2])==Float.intBitsToFloat((int)n[3])?0:-1))); o[5]=null;
                pc2=((int)n[5] <= 0)?2092:2084; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexsnake_4(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 2048 && pc2 < 2560) {
            switch(pc2) {
            case 2084: {
                n[54]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[54])) / (Float.intBitsToFloat((int)n[2]))); o[54]=null;
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[4])) / (Float.intBitsToFloat((int)n[2]))); o[4]=null;
                pc2=2100; continue;
            }
            case 2092: {
                n[4]=(int)(n[21]); o[4]=null;
                n[54]=(int)(n[22]); o[54]=null;
                // Direct fall-through to 2100
            }
            case 2100: {
                n[2]=(int)((Float.intBitsToFloat((int)n[49])<Float.intBitsToFloat((int)n[31])?-1:(Float.intBitsToFloat((int)n[49])==Float.intBitsToFloat((int)n[31])?0:1))); o[2]=null;
                if (((int)n[2] > 0)) { pc2 = 2116; continue; }
            }
            case 2108: {
                n[21]=(int)(n[4]); o[21]=null;
                n[22]=(int)(n[54]); o[22]=null;
                // Direct fall-through to 2116
            }
            case 2116: {
                n[5]=(int)(n[45]); o[5]=null;
                n[45]=(int)(n[13]); o[45]=null;
                n[13]=(int)(n[21]); o[13]=null;
                n[21]=(int)(n[4]); o[21]=null;
                n[59]=(int)(n[54]); o[59]=null;
                n[54]=(int)(n[14]); o[54]=null;
                n[14]=(int)(n[22]); o[14]=null;
                n[22]=(int)(n[59]); o[22]=null;
                pc2=2322; continue;
            }
            case 2150: {
                n[2]=(int)((Float.intBitsToFloat((int)n[50])<Float.intBitsToFloat((int)n[32])?-1:(Float.intBitsToFloat((int)n[50])==Float.intBitsToFloat((int)n[32])?0:1))); o[2]=null;
                if (((int)n[2] >= 0)) { pc2 = 2302; continue; }
            }
            case 2158: {
                n[2]=(int)((Float.intBitsToFloat((int)n[49])>Float.intBitsToFloat((int)n[31])?1:(Float.intBitsToFloat((int)n[49])==Float.intBitsToFloat((int)n[31])?0:-1))); o[2]=null;
                if (((int)n[2] <= 0)) { pc2 = 2302; continue; }
            }
            case 2166: {
                n[2]=(int)(((int)n[8]) + (1)); o[2]=null;
                n[5]=(int)(n[45]); o[5]=null;
                if (((int)n[2] >= (int)n[5])) { pc2 = 2292; continue; }
            }
            case 2178: {
                if (((int)n[29] < 0)) { pc2 = 2192; continue; }
            }
            case 2182: {
                retN=((io.monazite.snakes.Game)o[10]).presentationBodyCell((int)n[2]);
                n[2]=(int)(retN); o[2]=null;
                pc2=2200; continue;
            }
            case 2192: {
                o[3]=((io.monazite.snakes.Game)o[10]).body; n[3]=0;
                n[2]=(int)((o[3] instanceof float[]?Float.floatToRawIntBits(((float[])o[3])[(int)n[2]]):((int[])o[3])[(int)n[2]])); o[2]=null;
                // Direct fall-through to 2200
            }
            case 2200: {
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[10]).dx((int)n[0], (int)n[2]));
                n[3]=(int)(retN); o[3]=null;
                n[3]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[22])) + (Float.intBitsToFloat((int)n[3]))); o[3]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[10]).dz((int)n[0], (int)n[2]));
                n[2]=(int)(retN); o[2]=null;
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[21])) + (Float.intBitsToFloat((int)n[2]))); o[2]=null;
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[3])) * (Float.intBitsToFloat((int)n[3]))); o[4]=null;
                n[45]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) * (Float.intBitsToFloat((int)n[2]))); o[45]=null;
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[4])) + (Float.intBitsToFloat((int)n[45]))); o[4]=null;
                n[45]=(int)(n[13]); o[45]=null;
                n[54]=(int)(n[14]); o[54]=null;
                n[13]=Double.doubleToRawLongBits((double)(Float.intBitsToFloat((int)n[4]))); o[13]=null;
                retN=Double.doubleToRawLongBits(java.lang.Math.sqrt(Double.longBitsToDouble(n[13])));
                n[13]=retN; o[13]=null;
                n[4]=Float.floatToRawIntBits((float)(Double.longBitsToDouble(n[13]))); o[4]=null;
                n[13]=(int)(1008981770L); o[13]=null;
                n[14]=(int)((Float.intBitsToFloat((int)n[4])>Float.intBitsToFloat((int)n[13])?1:(Float.intBitsToFloat((int)n[4])==Float.intBitsToFloat((int)n[13])?0:-1))); o[14]=null;
                if (((int)n[14] <= 0)) { pc2 = 2314; continue; }
            }
            case 2270: {
                n[3]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[3])) / (Float.intBitsToFloat((int)n[4]))); o[3]=null;
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) / (Float.intBitsToFloat((int)n[4]))); o[2]=null;
                n[13]=(int)(n[21]); o[13]=null;
                n[14]=(int)(n[22]); o[14]=null;
                n[21]=(int)(n[2]); o[21]=null;
                n[22]=(int)(n[3]); o[22]=null;
                pc2=2322; continue;
            }
            case 2292: {
                n[45]=(int)(n[13]); o[45]=null;
                n[54]=(int)(n[14]); o[54]=null;
                pc2=2314; continue;
            }
            case 2302: {
                n[54]=(int)(n[14]); o[54]=null;
                n[5]=(int)(n[45]); o[5]=null;
                n[45]=(int)(n[13]); o[45]=null;
                // Direct fall-through to 2314
            }
            case 2314: {
                n[13]=(int)(n[21]); o[13]=null;
                n[14]=(int)(n[22]); o[14]=null;
                // Direct fall-through to 2322
            }
            case 2322: {
                n[2]=(int)(0L); o[2]=null;
                n[3]=(int)((Float.intBitsToFloat((int)n[26])>Float.intBitsToFloat((int)n[2])?1:(Float.intBitsToFloat((int)n[26])==Float.intBitsToFloat((int)n[2])?0:-1))); o[3]=null;
                if (((int)n[3] <= 0)) { pc2 = 3164; continue; }
            }
            case 2334: {
                if ((n[44]==0 && o[44]==null)) { pc2 = 3164; continue; }
            }
            case 2338: {
                if ((n[36]==0 && o[36]==null)) { pc2 = 3164; continue; }
            }
            case 2342: {
                if (((int)n[29] < 0)) { pc2 = 2376; continue; }
            }
            case 2346: {
                n[2]=(int)((Float.intBitsToFloat((int)n[49])>Float.intBitsToFloat((int)n[31])?1:(Float.intBitsToFloat((int)n[49])==Float.intBitsToFloat((int)n[31])?0:-1))); o[2]=null;
                if (((int)n[2] <= 0)) { pc2 = 2356; continue; }
            }
            case 2354: {
                pc2=2384; continue;
            }
            case 2356: {
                n[56]=(int)(n[0]); o[56]=null;
                n[55]=(int)(n[1]); o[55]=null;
                n[58]=(int)(n[12]); o[58]=null;
                n[3]=(int)(0L); o[3]=null;
                n[12]=(int)(1L); o[12]=null;
                pc2=3180; continue;
            }
            case 2376: {
                n[2]=(int)((Float.intBitsToFloat((int)n[49])>Float.intBitsToFloat((int)n[24])?1:(Float.intBitsToFloat((int)n[49])==Float.intBitsToFloat((int)n[24])?0:-1))); o[2]=null;
                if (((int)n[2] < 0)) { pc2 = 3164; continue; }
            }
            case 2384: {
                n[2]=(int)((Float.intBitsToFloat((int)n[47])>Float.intBitsToFloat((int)n[19])?1:(Float.intBitsToFloat((int)n[47])==Float.intBitsToFloat((int)n[19])?0:-1))); o[2]=null;
                if ((!(n[2]==0 && o[2]==null))) { pc2 = 3164; continue; }
            }
            case 2392: {
                n[2]=(int)((Float.intBitsToFloat((int)n[48])>Float.intBitsToFloat((int)n[20])?1:(Float.intBitsToFloat((int)n[48])==Float.intBitsToFloat((int)n[20])?0:-1))); o[2]=null;
                if ((!(n[2]==0 && o[2]==null))) { pc2 = 3164; continue; }
            }
            case 2400: {
                n[2]=(int)((Float.intBitsToFloat((int)n[43])>Float.intBitsToFloat((int)n[26])?1:(Float.intBitsToFloat((int)n[43])==Float.intBitsToFloat((int)n[26])?0:-1))); o[2]=null;
                if (((int)n[2] < 0)) { pc2 = 3164; continue; }
            }
            case 2408: {
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[7])) - (Float.intBitsToFloat((int)n[6]))); o[2]=null;
                retN=Float.floatToRawIntBits(java.lang.Math.abs(Float.intBitsToFloat((int)n[2])));
                n[2]=(int)(retN); o[2]=null;
                n[2]=(int)((Float.intBitsToFloat((int)n[2])<Float.intBitsToFloat((int)n[32])?-1:(Float.intBitsToFloat((int)n[2])==Float.intBitsToFloat((int)n[32])?0:1))); o[2]=null;
                if (((int)n[2] >= 0)) { pc2 = 3146; continue; }
            }
            case 2428: {
                retN=(((io.monazite.snakes.Game)o[10]).onMap((int)n[1]))?1:0;
                n[2]=(int)(retN); o[2]=null;
                if ((n[2]==0 && o[2]==null)) { pc2 = 3128; continue; }
            }
            case 2440: {
                retN=(((io.monazite.snakes.Game)o[10]).onMap((int)n[0]))?1:0;
                n[2]=(int)(retN); o[2]=null;
                if ((n[2]==0 && o[2]==null)) { pc2 = 3128; continue; }
            }
            case 2452: {
                retN=((io.monazite.snakes.Game)o[10]).face((int)n[1]);
                n[2]=(int)(retN); o[2]=null;
                if ((!(n[2]==n[12] && o[2]==o[12]))) { pc2 = 3128; continue; }
            }
            case 2464: {
                retN=((io.monazite.snakes.Game)o[10]).face((int)n[0]);
                n[2]=(int)(retN); o[2]=null;
                if ((!(n[2]==n[12] && o[2]==o[12]))) { pc2 = 3110; continue; }
            }
            case 2476: {
                retN=(((io.monazite.snakes.Game)o[10]).gap((int)n[1]))?1:0;
                n[2]=(int)(retN); o[2]=null;
                if ((!(n[2]==0 && o[2]==null))) { pc2 = 3110; continue; }
            }
            case 2488: {
                retN=(((io.monazite.snakes.Game)o[10]).gap((int)n[0]))?1:0;
                n[2]=(int)(retN); o[2]=null;
                if ((!(n[2]==0 && o[2]==null))) { pc2 = 3110; continue; }
            }
            case 2500: {
                if ((n[23]==0 && o[23]==null)) { pc2 = 3050; continue; }
            }
            case 2504: {
                retN=((io.monazite.snakes.Game)o[10]).gridX((int)n[1]);
                n[2]=(int)(retN); o[2]=null;
                retN=((io.monazite.snakes.Game)o[10]).gridX((int)n[0]);
                n[3]=(int)(retN); o[3]=null;
                n[2]=(int)(((int)n[2]) - ((int)n[3])); o[2]=null;
                retN=java.lang.Math.abs((int)n[2]);
                n[2]=(int)(retN); o[2]=null;
                n[3]=(int)(1L); o[3]=null;
                if (((int)n[2] > (int)n[3])) { pc2 = 3032; continue; }
            }
            case 2536: {
                retN=((io.monazite.snakes.Game)o[10]).gridZ((int)n[1]);
                n[2]=(int)(retN); o[2]=null;
                retN=((io.monazite.snakes.Game)o[10]).gridZ((int)n[0]);
                n[4]=(int)(retN); o[4]=null;
                n[2]=(int)(((int)n[2]) - ((int)n[4])); o[2]=null;
                retN=java.lang.Math.abs((int)n[2]);
                n[2]=(int)(retN); o[2]=null;
                pc2=((int)n[2] > (int)n[3])?3032:2566; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexsnake_5(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 2560 && pc2 < 3072) {
            switch(pc2) {
            case 2566: {
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[10]).dx((int)n[1], (int)n[0]));
                n[2]=(int)(retN); o[2]=null;
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) * (Float.intBitsToFloat((int)n[26]))); o[2]=null;
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[46])) + (Float.intBitsToFloat((int)n[2]))); o[2]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[10]).dz((int)n[1], (int)n[0]));
                n[3]=(int)(retN); o[3]=null;
                n[3]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[3])) * (Float.intBitsToFloat((int)n[26]))); o[3]=null;
                n[3]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[41])) + (Float.intBitsToFloat((int)n[3]))); o[3]=null;
                n[4]=(int)((Float.intBitsToFloat((int)n[50])<Float.intBitsToFloat((int)n[32])?-1:(Float.intBitsToFloat((int)n[50])==Float.intBitsToFloat((int)n[32])?0:1))); o[4]=null;
                if (((int)n[4] >= 0)) { pc2 = 2610; continue; }
            }
            case 2606: {
                n[4]=(int)(1L); o[4]=null;
                pc2=2612; continue;
            }
            case 2610: {
                n[4]=(int)(0L); o[4]=null;
                // Direct fall-through to 2612
            }
            case 2612: {
                if ((n[4]==0 && o[4]==null)) { pc2 = 2622; continue; }
            }
            case 2616: {
                n[55]=(int)(n[26]); o[55]=null;
                pc2=2626; continue;
            }
            case 2622: {
                n[55]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[43])) - (Float.intBitsToFloat((int)n[26]))); o[55]=null;
                // Direct fall-through to 2626
            }
            case 2626: {
                n[56]=(int)(n[0]); o[56]=null;
                n[53]=(int)(1040187392L); o[53]=null;
                n[0]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[53])) - (Float.intBitsToFloat((int)n[55]))); o[0]=null;
                if ((n[4]==0 && o[4]==null)) { pc2 = 2648; continue; }
            }
            case 2642: {
                n[53]=(int)(((int)n[8]) + (1)); o[53]=null;
                pc2=2652; continue;
            }
            case 2648: {
                n[53]=(int)(((int)n[8]) + (-2)); o[53]=null;
                // Direct fall-through to 2652
            }
            case 2652: {
                n[55]=(int)(n[1]); o[55]=null;
                n[1]=(int)(n[53]); o[1]=null;
                if (((int)n[1] < 0)) { pc2 = 3010; continue; }
            }
            case 2664: {
                if (((int)n[1] >= (int)n[5])) { pc2 = 3010; continue; }
            }
            case 2668: {
                if ((!(n[4]==0 && o[4]==null))) { pc2 = 2706; continue; }
            }
            case 2672: {
                n[39]=(int)(0L); o[39]=null;
                n[53]=(int)((Float.intBitsToFloat((int)n[0])>Float.intBitsToFloat((int)n[39])?1:(Float.intBitsToFloat((int)n[0])==Float.intBitsToFloat((int)n[39])?0:-1))); o[53]=null;
                if (((int)n[53] <= 0)) { pc2 = 2686; continue; }
            }
            case 2684: {
                pc2=2706; continue;
            }
            case 2686: {
                n[53]=(int)(n[2]); o[53]=null;
                n[57]=(int)(n[3]); o[57]=null;
                n[58]=(int)(n[12]); o[58]=null;
                n[3]=(int)(0L); o[3]=null;
                n[12]=(int)(1L); o[12]=null;
                pc2=3026; continue;
            }
            case 2706: {
                if (((int)n[29] < 0)) { pc2 = 2724; continue; }
            }
            case 2710: {
                retN=((io.monazite.snakes.Game)o[10]).presentationBodyCell((int)n[1]);
                n[1]=(int)(retN); o[1]=null;
                n[53]=(int)(n[2]); o[53]=null;
                pc2=2736; continue;
            }
            case 2724: {
                n[53]=(int)(n[2]); o[53]=null;
                o[2]=((io.monazite.snakes.Game)o[10]).body; n[2]=0;
                n[1]=(int)((o[2] instanceof float[]?Float.floatToRawIntBits(((float[])o[2])[(int)n[1]]):((int[])o[2])[(int)n[1]])); o[1]=null;
                // Direct fall-through to 2736
            }
            case 2736: {
                if ((n[4]==0 && o[4]==null)) { pc2 = 2746; continue; }
            }
            case 2740: {
                n[2]=(int)(n[56]); o[2]=null;
                pc2=2750; continue;
            }
            case 2746: {
                n[2]=(int)(n[55]); o[2]=null;
                // Direct fall-through to 2750
            }
            case 2750: {
                retN=(((io.monazite.snakes.Game)o[10]).onMap((int)n[1]))?1:0;
                n[57]=(int)(retN); o[57]=null;
                if ((n[57]==0 && o[57]==null)) { pc2 = 2996; continue; }
            }
            case 2762: {
                retN=(((io.monazite.snakes.Game)o[10]).gap((int)n[1]))?1:0;
                n[57]=(int)(retN); o[57]=null;
                if ((!(n[57]==0 && o[57]==null))) { pc2 = 2996; continue; }
            }
            case 2774: {
                n[57]=(int)(n[3]); o[57]=null;
                retN=((io.monazite.snakes.Game)o[10]).face((int)n[1]);
                n[3]=(int)(retN); o[3]=null;
                if ((!(n[3]==n[12] && o[3]==o[12]))) { pc2 = 3000; continue; }
            }
            case 2790: {
                retN=((io.monazite.snakes.Game)o[10]).gridX((int)n[1]);
                n[3]=(int)(retN); o[3]=null;
                retN=((io.monazite.snakes.Game)o[10]).gridX((int)n[2]);
                n[58]=(int)(retN); o[58]=null;
                n[3]=(int)(((int)n[3]) - ((int)n[58])); o[3]=null;
                retN=java.lang.Math.abs((int)n[3]);
                n[3]=(int)(retN); o[3]=null;
                n[58]=(int)(n[12]); o[58]=null;
                n[12]=(int)(1L); o[12]=null;
                if (((int)n[3] > (int)n[12])) { pc2 = 2992; continue; }
            }
            case 2828: {
                retN=((io.monazite.snakes.Game)o[10]).gridZ((int)n[1]);
                n[3]=(int)(retN); o[3]=null;
                retN=((io.monazite.snakes.Game)o[10]).gridZ((int)n[2]);
                n[40]=(int)(retN); o[40]=null;
                n[3]=(int)(((int)n[3]) - ((int)n[40])); o[3]=null;
                retN=java.lang.Math.abs((int)n[3]);
                n[3]=(int)(retN); o[3]=null;
                if (((int)n[3] > (int)n[12])) { pc2 = 2992; continue; }
            }
            case 2860: {
                n[3]=(int)(0L); o[3]=null;
                retN=Float.floatToRawIntBits(java.lang.Math.max(Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[0])));
                n[0]=(int)(retN); o[0]=null;
                if ((n[4]==0 && o[4]==null)) { pc2 = 2878; continue; }
            }
            case 2874: {
                n[4]=(int)(n[12]); o[4]=null;
                pc2=2882; continue;
            }
            case 2878: {
                n[4]=(int)(n[28]); o[4]=null;
                // Direct fall-through to 2882
            }
            case 2882: {
                n[4]=Float.floatToRawIntBits((float)((int)n[4])); o[4]=null;
                n[0]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[0])) * (Float.intBitsToFloat((int)n[4]))); o[0]=null;
                retN=Float.floatToRawIntBits(java.lang.Math.abs(Float.intBitsToFloat((int)n[0])));
                n[4]=(int)(retN); o[4]=null;
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[24])) - (Float.intBitsToFloat((int)n[4]))); o[4]=null;
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[4])) * (Float.intBitsToFloat((int)n[14]))); o[4]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[10]).dx((int)n[2], (int)n[1]));
                n[39]=(int)(retN); o[39]=null;
                n[39]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[39])) * (Float.intBitsToFloat((int)n[0]))); o[39]=null;
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[4])) + (Float.intBitsToFloat((int)n[39]))); o[4]=null;
                retN=Float.floatToRawIntBits(java.lang.Math.abs(Float.intBitsToFloat((int)n[0])));
                n[39]=(int)(retN); o[39]=null;
                n[39]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[24])) - (Float.intBitsToFloat((int)n[39]))); o[39]=null;
                n[39]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[39])) * (Float.intBitsToFloat((int)n[13]))); o[39]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[10]).dz((int)n[2], (int)n[1]));
                n[1]=(int)(retN); o[1]=null;
                n[0]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[0])) * (Float.intBitsToFloat((int)n[1]))); o[0]=null;
                n[39]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[39])) + (Float.intBitsToFloat((int)n[0]))); o[39]=null;
                n[0]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[4])) * (Float.intBitsToFloat((int)n[4]))); o[0]=null;
                n[1]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[39])) * (Float.intBitsToFloat((int)n[39]))); o[1]=null;
                n[0]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[0])) + (Float.intBitsToFloat((int)n[1]))); o[0]=null;
                n[0]=Double.doubleToRawLongBits((double)(Float.intBitsToFloat((int)n[0]))); o[0]=null;
                retN=Double.doubleToRawLongBits(java.lang.Math.sqrt(Double.longBitsToDouble(n[0])));
                n[0]=retN; o[0]=null;
                n[0]=Float.floatToRawIntBits((float)(Double.longBitsToDouble(n[0]))); o[0]=null;
                n[1]=(int)(1008981770L); o[1]=null;
                n[1]=(int)((Float.intBitsToFloat((int)n[0])>Float.intBitsToFloat((int)n[1])?1:(Float.intBitsToFloat((int)n[0])==Float.intBitsToFloat((int)n[1])?0:-1))); o[1]=null;
                if (((int)n[1] <= 0)) { pc2 = 3026; continue; }
            }
            case 2982: {
                n[22]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[4])) / (Float.intBitsToFloat((int)n[0]))); o[22]=null;
                n[21]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[39])) / (Float.intBitsToFloat((int)n[0]))); o[21]=null;
                pc2=3026; continue;
            }
            case 2992: {
                n[3]=(int)(0L); o[3]=null;
                pc2=3026; continue;
            }
            case 2996: {
                n[57]=(int)(n[3]); o[57]=null;
                // Direct fall-through to 3000
            }
            case 3000: {
                n[58]=(int)(n[12]); o[58]=null;
                n[3]=(int)(0L); o[3]=null;
                n[12]=(int)(1L); o[12]=null;
                pc2=3026; continue;
            }
            case 3010: {
                n[53]=(int)(n[2]); o[53]=null;
                n[57]=(int)(n[3]); o[57]=null;
                n[58]=(int)(n[12]); o[58]=null;
                n[3]=(int)(0L); o[3]=null;
                n[12]=(int)(1L); o[12]=null;
                // Direct fall-through to 3026
            }
            case 3026: {
                n[4]=(int)(n[57]); o[4]=null;
                pc2=3188; continue;
            }
            case 3032: {
                n[56]=(int)(n[0]); o[56]=null;
                n[55]=(int)(n[1]); o[55]=null;
                n[58]=(int)(n[12]); o[58]=null;
                n[12]=(int)(n[3]); o[12]=null;
                n[3]=(int)(0L); o[3]=null;
                pc2=3066; continue;
            }
            case 3050: {
                n[56]=(int)(n[0]); o[56]=null;
                n[55]=(int)(n[1]); o[55]=null;
                n[58]=(int)(n[12]); o[58]=null;
                n[3]=(int)(0L); o[3]=null;
                n[12]=(int)(1L); o[12]=null;
                // Direct fall-through to 3066
            }
            case 3066: {
                if ((n[16]==0 && o[16]==null)) { pc2 = 3180; continue; }
            }
            case 3070: {
                n[0]=(int)((Float.intBitsToFloat((int)n[22])>Float.intBitsToFloat((int)n[14])?1:(Float.intBitsToFloat((int)n[22])==Float.intBitsToFloat((int)n[14])?0:-1))); o[0]=null;
                pc2=(!(n[0]==0 && o[0]==null))?3180:3078; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexsnake_6(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 3072 && pc2 < 3584) {
            switch(pc2) {
            case 3078: {
                n[0]=(int)((Float.intBitsToFloat((int)n[21])>Float.intBitsToFloat((int)n[13])?1:(Float.intBitsToFloat((int)n[21])==Float.intBitsToFloat((int)n[13])?0:-1))); o[0]=null;
                if ((!(n[0]==0 && o[0]==null))) { pc2 = 3180; continue; }
            }
            case 3086: {
                n[0]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[14])) * (Float.intBitsToFloat((int)n[26]))); o[0]=null;
                n[0]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[46])) + (Float.intBitsToFloat((int)n[0]))); o[0]=null;
                n[1]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[13])) * (Float.intBitsToFloat((int)n[26]))); o[1]=null;
                n[1]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[41])) + (Float.intBitsToFloat((int)n[1]))); o[1]=null;
                n[53]=(int)(n[0]); o[53]=null;
                n[4]=(int)(n[1]); o[4]=null;
                pc2=3188; continue;
            }
            case 3110: {
                n[56]=(int)(n[0]); o[56]=null;
                n[55]=(int)(n[1]); o[55]=null;
                n[58]=(int)(n[12]); o[58]=null;
                n[3]=(int)(0L); o[3]=null;
                n[12]=(int)(1L); o[12]=null;
                pc2=3180; continue;
            }
            case 3128: {
                n[56]=(int)(n[0]); o[56]=null;
                n[55]=(int)(n[1]); o[55]=null;
                n[58]=(int)(n[12]); o[58]=null;
                n[3]=(int)(0L); o[3]=null;
                n[12]=(int)(1L); o[12]=null;
                pc2=3180; continue;
            }
            case 3146: {
                n[56]=(int)(n[0]); o[56]=null;
                n[55]=(int)(n[1]); o[55]=null;
                n[58]=(int)(n[12]); o[58]=null;
                n[3]=(int)(0L); o[3]=null;
                n[12]=(int)(1L); o[12]=null;
                pc2=3180; continue;
            }
            case 3164: {
                n[56]=(int)(n[0]); o[56]=null;
                n[55]=(int)(n[1]); o[55]=null;
                n[58]=(int)(n[12]); o[58]=null;
                n[3]=(int)(0L); o[3]=null;
                n[12]=(int)(1L); o[12]=null;
                // Direct fall-through to 3180
            }
            case 3180: {
                n[4]=(int)(n[41]); o[4]=null;
                n[53]=(int)(n[46]); o[53]=null;
                // Direct fall-through to 3188
            }
            case 3188: {
                o[1]=io.monazite.snakes.SnakeMesh.RING; n[1]=0;
                n[2]=(int)(15L); o[2]=null;
                n[39]=(int)(n[56]); o[39]=null;
                o[0]=o[60]; n[0]=0;
                n[40]=(int)(n[55]); o[40]=null;
                n[52]=(int)(n[3]); o[52]=null;
                n[3]=(int)(n[53]); o[3]=null;
                n[53]=(int)(n[5]); o[53]=null;
                n[5]=(int)(n[22]); o[5]=null;
                n[55]=(int)(n[6]); o[55]=null;
                n[6]=(int)(n[21]); o[6]=null;
                n[56]=(int)(n[7]); o[56]=null;
                n[7]=(int)(n[47]); o[7]=null;
                n[57]=(int)(n[8]); o[57]=null;
                n[8]=(int)(n[48]); o[8]=null;
                ((io.monazite.snakes.Scene)o[0]).section(((int[])o[1]), (int)n[2], Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[4]), Float.intBitsToFloat((int)n[5]), Float.intBitsToFloat((int)n[6]), Float.intBitsToFloat((int)n[7]), Float.intBitsToFloat((int)n[8]));
                o[0]=io.monazite.snakes.SnakeMesh.BODY_F; n[0]=0;
                // SIS colors even retained stations below the last one. Do not key
                // the band ordinal to the subframe distance left on the current leg.
                int bandColor = (int)n[15];
                if (n[44] != 0 && state.bodyBandOrdinal < state.bodyBandCount) {
                    bandColor = OriginalOpeningMaterial.bodyBandColor(bandColor, state.bodyBandOrdinal++);
                }
                ((io.monazite.snakes.Scene)o[9]).faceSet(((int[])o[0]), bandColor);
                if ((!(n[44]==0 && o[44]==null))) { pc2 = 3276; continue; }
            }
            case 3268: {
                n[0]=(((io.monazite.snakes.Scene)o[9]).nativeFaceWorld)?1:0; o[0]=null;
                if ((!(n[0]==0 && o[0]==null))) { pc2 = 3342; continue; }
            }
            case 3276: {
                n[0]=(((io.monazite.snakes.Scene)o[9]).nativeFaceWorld)?1:0; o[0]=null;
                if ((n[0]==0 && o[0]==null)) { pc2 = 3332; continue; }
            }
            case 3284: {
                n[0]=(((io.monazite.snakes.Scene)o[9]).ribStencil)?1:0; o[0]=null;
                if ((n[0]==0 && o[0]==null)) { pc2 = 3332; continue; }
            }
            case 3292: {
                o[0]=io.monazite.snakes.OriginalSnakeRib.TRANSVERSE; n[0]=0;
                n[1]=(int)(java.lang.reflect.Array.getLength(o[0])); o[1]=null;
                n[2]=(int)(0L); o[2]=null;
                // Direct fall-through to 3300
            }
            case 3300: {
                if (((int)n[2] >= (int)n[1])) { pc2 = 3320; continue; }
            }
            case 3304: {
                n[3]=(int)((o[0] instanceof float[]?Float.floatToRawIntBits(((float[])o[0])[(int)n[2]]):((int[])o[0])[(int)n[2]])); o[3]=null;
                ((io.monazite.snakes.Scene)o[9]).snakeRibVertex((int)n[3], (int)n[11]);
                n[2]=(int)(((int)n[2]) + (1)); o[2]=null;
                pc2=3300; continue;
            }
            case 3320: {
                o[0]=io.monazite.snakes.OriginalSnakeRib.LONGITUDINAL; n[0]=0;
                ((io.monazite.snakes.Scene)o[9]).ridges(((int[])o[0]), (int)n[11]);
                pc2=3342; continue;
            }
            case 3332: {
                o[0]=io.monazite.snakes.SnakeMesh.RING_EDGE; n[0]=0;
                ((io.monazite.snakes.Scene)o[9]).ridges(((int[])o[0]), (int)n[11]);
                // Direct fall-through to 3342
            }
            case 3342: {
                o[0]=((io.monazite.snakes.Scene)o[9]).part; n[0]=0;
                o[1]=((io.monazite.snakes.Scene)o[9]).part; n[1]=0;
                n[2]=(int)(15L); o[2]=null;
                n[3]=(int)(0L); o[3]=null;
                java.lang.System.arraycopy(((java.lang.Object)o[0]), (int)n[2], ((java.lang.Object)o[1]), (int)n[3], (int)n[2]);
                n[0]=(((io.monazite.snakes.Scene)o[9]).rigidSnakeColumns)?1:0; o[0]=null;
                if ((n[0]==0 && o[0]==null)) { pc2 = 3402; continue; }
            }
            case 3370: {
                o[0]=((io.monazite.snakes.Scene)o[9]).snakePartWorld; n[0]=0;
                o[1]=((io.monazite.snakes.Scene)o[9]).snakePartWorld; n[1]=0;
                java.lang.System.arraycopy(((java.lang.Object)o[0]), (int)n[2], ((java.lang.Object)o[1]), (int)n[3], (int)n[2]);
                o[0]=((io.monazite.snakes.Scene)o[9]).snakePartBasis; n[0]=0;
                o[1]=((io.monazite.snakes.Scene)o[9]).snakePartBasis; n[1]=0;
                n[2]=(int)(20L); o[2]=null;
                java.lang.System.arraycopy(((java.lang.Object)o[0]), (int)n[2], ((java.lang.Object)o[1]), (int)n[3], (int)n[2]);
                // Direct fall-through to 3402
            }
            case 3402: {
                n[21]=(int)(n[13]); o[21]=null;
                n[22]=(int)(n[14]); o[22]=null;
                n[0]=(int)(n[39]); o[0]=null;
                n[1]=(int)(n[40]); o[1]=null;
                n[13]=(int)(n[45]); o[13]=null;
                n[3]=(int)(n[46]); o[3]=null;
                n[44]=(int)(n[47]); o[44]=null;
                n[46]=(int)(n[48]); o[46]=null;
                n[2]=(int)(n[49]); o[2]=null;
                n[4]=(int)(n[50]); o[4]=null;
                n[5]=(int)(n[51]); o[5]=null;
                n[45]=(int)(n[53]); o[45]=null;
                n[14]=(int)(n[54]); o[14]=null;
                n[6]=(int)(n[55]); o[6]=null;
                n[7]=(int)(n[56]); o[7]=null;
                n[8]=(int)(n[57]); o[8]=null;
                n[12]=(int)(n[58]); o[12]=null;
                pc2=1740; continue;
            }
            case 3474: {
                n[57]=(int)(n[8]); o[57]=null;
                n[58]=(int)(n[12]); o[58]=null;
                n[53]=(int)(n[45]); o[53]=null;
                n[12]=(int)(1L); o[12]=null;
                n[52]=(int)(0L); o[52]=null;
                n[45]=(int)(n[13]); o[45]=null;
                n[6]=(int)(n[2]); o[6]=null;
                n[4]=(int)(n[41]); o[4]=null;
                n[34]=(int)(n[44]); o[34]=null;
                n[35]=(int)(n[46]); o[35]=null;
                // Direct fall-through to 3510
            }
            case 3510: {
                n[2]=(int)(((int)n[57]) + (1)); o[2]=null;
                n[13]=(int)(n[12]); o[13]=null;
                n[8]=(int)(n[45]); o[8]=null;
                n[14]=(int)(n[52]); o[14]=null;
                n[7]=(int)(n[53]); o[7]=null;
                n[12]=(int)(n[58]); o[12]=null;
                pc2=846; continue;
            }
            case 3536: {
                n[41]=(int)(n[4]); o[41]=null;
                o[1]=io.monazite.snakes.SnakeMesh.TAIL; n[1]=0;
                n[2]=(int)(0L); o[2]=null;
                o[0]=o[60]; n[0]=0;
                n[5]=(int)(n[22]); o[5]=null;
                n[6]=(int)(n[21]); o[6]=null;
                n[7]=(int)(n[34]); o[7]=null;
                n[8]=(int)(n[35]); o[8]=null;
                ((io.monazite.snakes.Scene)o[0]).section(((int[])o[1]), (int)n[2], Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[4]), Float.intBitsToFloat((int)n[5]), Float.intBitsToFloat((int)n[6]), Float.intBitsToFloat((int)n[7]), Float.intBitsToFloat((int)n[8]));
                o[0]=io.monazite.snakes.SnakeMesh.TAIL_F; n[0]=0;
                ((io.monazite.snakes.Scene)o[9]).faceSet(((int[])o[0]), (int)n[15]);
                o[0]=io.monazite.snakes.Scene.TAIL_EDGE; n[0]=0;
                ((io.monazite.snakes.Scene)o[9]).ridges(((int[])o[0]), (int)n[11]);
                n[0]=(int)(0L); o[0]=null;
                ((io.monazite.snakes.Scene)o[9]).rigidSnakeColumns=n[0]!=0;
                return -1;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    void nativeGiantEnergy(float f, float f2, int i) {
        boolean zStaticEnergyPreview = staticEnergyPreview();
        int iEnergyPreviewPhase = energyPreviewPhase();
        int iDisplayAngle = OriginalEnergyPose.displayAngle(i, iEnergyPreviewPhase);
        float fTrig = OriginalIntro.trig(iDisplayAngle, true) / 4096.0f;
        boolean z = false;
        float fTrig2 = OriginalIntro.trig(iDisplayAngle, false) / 4096.0f;
        float fGiantBirth = PickupMesh.giantBirth(zStaticEnergyPreview ? 8 : i) * (this.original == null ? 0.5f : 1.0f);
        boolean z2 = this.nativeTerrainPass;
        if (this.original != null) {
            this.nativeTerrainPass = true;
            this.original.beginCell(f, f2);
        }
        project(f, OriginalEnergyPose.previewLift(iEnergyPreviewPhase) + 0.5f, f2);
        float f3 = this.projected[0];
        float f4 = this.projected[1];
        float f5 = this.projected[2];
        if (this.original != null) {
            this.original.endCell();
        }
        this.nativeTerrainPass = z2;
        float shade = terrainFadeRadius > 0f ? terrainShade(f, f2) : 1f;
        int[] iArr = PickupMesh.VERTICES;
        int[] iArr2 = PickupMesh.FACES;
        int length = iArr2.length;
        int i2 = 0;
        while (i2 < length) {
            int i3 = iArr2[i2];
            int i4 = i3 * 3;
            boolean z3 = z;
            OriginalEnergyPose.rotate(iArr[i4] / 4096.0f, iArr[i4 + 1] / 4096.0f, iArr[i4 + 2] / 4096.0f, fGiantBirth, fTrig, fTrig2, this.energyPoint);
            emitWorld(f3 + this.energyPoint[z3 ? 1 : 0], f4 + this.energyPoint[1], f5 + this.energyPoint[2], PickupMesh.giantVertexColor(i3), shade);
            i2++;
            length = length;
            iArr2 = iArr2;
            z = z3;
        }
    }

    static boolean pickupShadow(int i) {
        // A shield uses the normal floor, for both authored and dropped pickups.
        return i != 0 && i != 2 && i != 5 && !PickupMesh.isGiant(i);
    }

    void pickup(int i, float f, float f2, float f3, float f4, int i2) {
        int i4 = 3;
        if (i == 5) {
            mesh("sheild", f, f2 + 0.58f, f3, f4 * 2.0f, 0.86f, 3272191, 0.0f);
        } else if (i == 6) {
            mesh("tunnel", f, f2 + 0.57f, f3, f4 * 2.0f, 0.56f, 16758835, 0.0f);
        } else if (i == 7) {
            mesh("teleport", f, f2 + 0.62f, f3, f4 * 2.0f, 0.62f, 15958783, 0.0f);
        } else if (i == 0) {
            energyMesh("pickup", f, 0.5f, f3, i2, 65280);
        } else if (PickupMesh.isGiant(i)) {
            nativeGiantEnergy(f, f3, i2);
        } else {
            char c = 2;
            int i5 = i == 2 ? 16722449 : 3538699;
            if (this.original != null) {
                this.original.beginCell(f, f3);
            }
            float f5 = (i == 1 || i == 3) ? 0.42f : 0.32f;
            double d = 2.0f * f4;
            float fCos = (float) Math.cos(d);
            float fSin = (float) Math.sin(d);
            int[] iArr = PickupMesh.VERTICES;
            int[] iArr2 = PickupMesh.FACES;
            int i6 = 0;
            while (i6 < iArr2.length) {
                int i7 = 0;
                while (i7 < i4) {
                    int i8 = iArr2[i6 + i7] * 3;
                    float f6 = iArr[i8] / 4096.0f;
                    float f7 = iArr[i8 + 2] / 4096.0f;
                    int i9 = i7 * 3;
                    this.tri[i9] = f + (((f6 * fCos) - (f7 * fSin)) * f5);
                    this.tri[i9 + 1] = f2 + 0.5f + ((iArr[i8 + 1] / 4096.0f) * f5);
                    this.tri[i9 + 2] = f3 + (((f6 * fSin) + (f7 * fCos)) * f5);
                    i7++;
                    c = 2;
                    iArr = iArr;
                    i4 = 3;
                }
                litTriangle(this.tri, i5, 1.0f);
                i6 += 3;
                c = c;
                iArr = iArr;
                i4 = 3;
            }
            if (this.original != null) {
                this.original.endCell();
            }
        }
    }

    void includePreviewPoint(float f, float f2, float f3) {
        float f4 = (this.view[0] * f) + (this.view[4] * f2) + (this.view[8] * f3) + this.view[12];
        float f5 = (this.view[1] * f) + (this.view[5] * f2) + (this.view[9] * f3) + this.view[13];
        this.previewExtents[0] = Math.min(this.previewExtents[0], f4);
        this.previewExtents[1] = Math.max(this.previewExtents[1], f4);
        this.previewExtents[2] = Math.min(this.previewExtents[2], f5);
        this.previewExtents[3] = Math.max(this.previewExtents[3], f5);
    }

    void fitSelectionPreview(Game game, int i, float f) {
        Matrix.setLookAtM(this.view, 0, 0.0f, 194.0f, (float) Math.hypot(36.0d, 67.0d), 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f);
        Matrix.scaleM(this.view, 0, 1.0f, 1.0f, -1.0f);
        float[] fArr = this.previewExtents;
        int i2 = 2;
        this.previewExtents[2] = Float.POSITIVE_INFINITY;
        fArr[0] = Float.POSITIVE_INFINITY;
        float[] fArr2 = this.previewExtents;
        this.previewExtents[3] = Float.NEGATIVE_INFINITY;
        fArr2[1] = Float.NEGATIVE_INFINITY;
        for (int i3 = 0; i3 < this.count; i3 += 6) {
            includePreviewPoint(this.data[i3], this.data[i3 + 1], this.data[i3 + 2]);
        }
        float fX = game.x(i);
        float fZ = game.z(i);
        float f2 = 0.5f;
        float f3 = game.dirs == 6 ? 0.5772705f : 0.5f;
        int i4 = 0;
        while (i4 < game.n) {
            int i5 = 0;
            while (i5 < i2) {
                int i6 = i5 == 0 ? 0 : game.n - 1;
                int iIdx = game.idx(i4, i6, this.activeFace);
                float fX2 = game.x(iIdx) - fX;
                float fZ2 = game.z(iIdx) - fZ;
                this.original.beginCell(fX2, fZ2);
                int i7 = -1;
                while (i7 <= 1) {
                    project((i7 * f2) + fX2, 0.0f, (i6 == 0 ? -f3 : f3) + fZ2);
                    includePreviewPoint(this.projected[0], this.projected[1], this.projected[2]);
                    i7 += 2;
                    f2 = 0.5f;
                }
                this.original.endCell();
                i5++;
                i2 = 2;
                f2 = 0.5f;
            }
            i4++;
            i2 = 2;
            f2 = 0.5f;
        }
        float fMax = Math.max(1.0f, this.previewExtents[1] - this.previewExtents[0]);
        float fMax2 = Math.max(1.0f, this.previewExtents[3] - this.previewExtents[2]);
        float f4 = (this.previewExtents[0] + this.previewExtents[1]) * 0.5f;
        float f5 = (this.previewExtents[2] + this.previewExtents[3]) * 0.5f;
        float fMin = 1.0f / Math.min((1.82f * f) / fMax, 0.74f / fMax2);
        float f6 = f * fMin;
        Matrix.orthoM(this.proj, 0, f4 - f6, f4 + f6, f5 - fMin, f5 + fMin, 0.25f, 440.0f);
        float[] fArr3 = this.proj;
        fArr3[13] = fArr3[13] - 0.1f;
        Matrix.multiplyMM(this.vp, 0, this.proj, 0, this.view, 0);
    }

    private boolean deathTerrainBeforeWorld(Game game) {
        OriginalRespawnTimeline originalRespawnTimeline = game.respawn;
        boolean z = game.over && game.lives == 0;
        boolean z2 = game.runtimeCamera != null && game.runtimeCamera.opening();
        if (this.deathTerrainOwner != game || z2 || ((originalRespawnTimeline != null && originalRespawnTimeline != this.deathTerrainSequence) || (originalRespawnTimeline == null && !z))) {
            this.deathTerrainOwner = game;
            this.deathTerrainSequence = originalRespawnTimeline;
            this.deathTerrainWritten = false;
        }
        // A slow display may miss all of phase 1. Do not miss the material change.
        if (originalRespawnTimeline != null && (originalRespawnTimeline.state == 3 ||
                originalRespawnTimeline.state == 10 && (originalRespawnTimeline.phase > 1 ||
                originalRespawnTimeline.phase == 1 && originalRespawnTimeline.tickInPhase > 0)))
            this.deathTerrainWritten = true;
        return this.deathTerrainWritten;
    }

    private void deathTerrainAfterWorld(Game game) {
        OriginalRespawnTimeline originalRespawnTimeline = game.respawn;
        if (this.host.screen == 1 && this.host.running && originalRespawnTimeline != null && originalRespawnTimeline.state == 10 && originalRespawnTimeline.phase == 1) {
            this.deathTerrainWritten = true;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:179:0x0321  */
    /* JADX WARN: Removed duplicated region for block: B:180:0x0323  */
    /* JADX WARN: Removed duplicated region for block: B:183:0x0389  */
    /* JADX WARN: Removed duplicated region for block: B:184:0x038c  */
    /* JADX WARN: Removed duplicated region for block: B:187:0x03a6  */
    /* JADX WARN: Removed duplicated region for block: B:192:0x03d9  */
    /* JADX WARN: Removed duplicated region for block: B:202:0x0411  */
    /* JADX WARN: Removed duplicated region for block: B:205:0x0417  */
    /* JADX WARN: Removed duplicated region for block: B:207:0x0421  */
    /* JADX WARN: Removed duplicated region for block: B:226:0x045e  */
    /* JADX WARN: Removed duplicated region for block: B:228:0x0461  */
    /* JADX WARN: Removed duplicated region for block: B:229:0x0469  */
    /* JADX WARN: Removed duplicated region for block: B:231:0x0470  */
    /* JADX WARN: Removed duplicated region for block: B:232:0x0475  */
    /* JADX WARN: Removed duplicated region for block: B:235:0x0481  */
    /* JADX WARN: Removed duplicated region for block: B:237:0x0486  */
    /* JADX WARN: Removed duplicated region for block: B:270:0x050e  */
    /* JADX WARN: Removed duplicated region for block: B:275:0x051b  */
    /* JADX WARN: Removed duplicated region for block: B:278:0x0520  */
    /* JADX WARN: Removed duplicated region for block: B:279:0x0527  */
    /* JADX WARN: Removed duplicated region for block: B:300:0x055d  */
    /* JADX WARN: Removed duplicated region for block: B:308:0x056f  */
    /* JADX WARN: Removed duplicated region for block: B:310:0x0572  */
    /* JADX WARN: Removed duplicated region for block: B:358:0x0610  */
    /* JADX WARN: Removed duplicated region for block: B:434:0x07dc  */
    /* JADX WARN: Removed duplicated region for block: B:436:0x07f1  */
    /* JADX WARN: Removed duplicated region for block: B:442:0x0808  */
    /* JADX WARN: Removed duplicated region for block: B:486:0x0936  */
    /* JADX WARN: Removed duplicated region for block: B:632:0x0db3  */
    /* JADX WARN: Removed duplicated region for block: B:639:0x0df5  */
    /* JADX WARN: Removed duplicated region for block: B:642:0x0dfa  */
    /* JADX WARN: Removed duplicated region for block: B:644:0x0e01  */
    /* JADX WARN: Removed duplicated region for block: B:647:0x0e20  */
    /* JADX WARN: Removed duplicated region for block: B:663:0x0e8e  */
    /* JADX WARN: Removed duplicated region for block: B:664:0x0e91 A[Catch: all -> 0x0fec, TryCatch #0 {all -> 0x0fec, blocks: (B:661:0x0e78, B:670:0x0ea7, B:672:0x0edb, B:676:0x0f73, B:678:0x0f90, B:680:0x0f94, B:677:0x0f87, B:664:0x0e91, B:669:0x0e9d), top: B:691:0x0e78 }] */
    /* JADX WARN: Removed duplicated region for block: B:672:0x0edb A[Catch: all -> 0x0fec, TryCatch #0 {all -> 0x0fec, blocks: (B:661:0x0e78, B:670:0x0ea7, B:672:0x0edb, B:676:0x0f73, B:678:0x0f90, B:680:0x0f94, B:677:0x0f87, B:664:0x0e91, B:669:0x0e9d), top: B:691:0x0e78 }] */
    /* JADX WARN: Removed duplicated region for block: B:677:0x0f87 A[Catch: all -> 0x0fec, TryCatch #0 {all -> 0x0fec, blocks: (B:661:0x0e78, B:670:0x0ea7, B:672:0x0edb, B:676:0x0f73, B:678:0x0f90, B:680:0x0f94, B:677:0x0f87, B:664:0x0e91, B:669:0x0e9d), top: B:691:0x0e78 }] */
    /* JADX WARN: Removed duplicated region for block: B:680:0x0f94 A[Catch: all -> 0x0fec, TRY_LEAVE, TryCatch #0 {all -> 0x0fec, blocks: (B:661:0x0e78, B:670:0x0ea7, B:672:0x0edb, B:676:0x0f73, B:678:0x0f90, B:680:0x0f94, B:677:0x0f87, B:664:0x0e91, B:669:0x0e9d), top: B:691:0x0e78 }] */
    /* JADX WARN: Removed duplicated region for block: B:682:0x0fdc A[DONT_GENERATE] */
    /* JADX WARN: Removed duplicated region for block: B:685:0x0fe8  */
    /* JADX WARN: Removed duplicated region for block: B:701:0x0d9d A[EDGE_INSN: B:701:0x0d9d->B:630:0x0d9d BREAK  A[LOOP:3: B:302:0x0561->B:629:0x0d70], SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:711:0x0825 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:767:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    /* Accepted 13c DEX reference control flow, not performance qualified (render). */
    void render(Game g) {
        hasCellRims=false;
        this.auditedDisplay.owner=null;
        SceneDexRegs state=new SceneDexRegs(70);
        state.o[67]=this; state.o[68]=g;
        int pc2=0;
        while (pc2 >= 0) {
            switch (pc2 >>> 9) {
            case 0: pc2 = sceneDexrender_0(state,pc2); break;
            case 1: pc2 = sceneDexrender_1(state,pc2); break;
            case 2: pc2 = sceneDexrender_2(state,pc2); break;
            case 3: pc2 = sceneDexrender_3(state,pc2); break;
            case 4: pc2 = sceneDexrender_4(state,pc2); break;
            case 5: pc2 = sceneDexrender_5(state,pc2); break;
            case 6: pc2 = sceneDexrender_6(state,pc2); break;
            case 7: pc2 = sceneDexrender_7(state,pc2); break;
            case 8: pc2 = sceneDexrender_8(state,pc2); break;
            case 9: pc2 = sceneDexrender_9(state,pc2); break;
            case 10: pc2 = sceneDexrender_10(state,pc2); break;
            case 11: pc2 = sceneDexrender_11(state,pc2); break;
            case 12: pc2 = sceneDexrender_12(state,pc2); break;
            case 13: pc2 = sceneDexrender_13(state,pc2); break;
            case 14: pc2 = sceneDexrender_14(state,pc2); break;
            case 15: pc2 = sceneDexrender_15(state,pc2); break;
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
    }
    private int sceneDexrender_0(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 0 && pc2 < 512) {
            switch(pc2) {
            case 0: {
                o[13]=o[67]; n[13]=0;
                o[0]=o[68]; n[0]=0;
                o[1]=((io.monazite.snakes.Scene)o[13]).host; n[1]=0;
                n[1]=(int)(((io.monazite.snakes.Main)o[1]).sceneScreen()); o[1]=null;
                n[14]=(int)(3L); o[14]=null;
                n[15]=(int)(0L); o[15]=null;
                n[12]=(int)(1L); o[12]=null;
                if ((n[1]==n[12] && o[1]==o[12])) { pc2 = 44; continue; }
            }
            case 26: {
                o[1]=((io.monazite.snakes.Scene)o[13]).host; n[1]=0;
                n[1]=(int)(((io.monazite.snakes.Main)o[1]).sceneScreen()); o[1]=null;
                if ((!(n[1]==n[14] && o[1]==o[14]))) { pc2 = 40; continue; }
            }
            case 38: {
                pc2=44; continue;
            }
            case 40: {
                n[1]=(int)(n[15]); o[1]=null;
                pc2=46; continue;
            }
            case 44: {
                n[1]=(int)(n[12]); o[1]=null;
                // Direct fall-through to 46
            }
            case 46: {
                if ((n[1]==0 && o[1]==null)) { pc2 = 66; continue; }
            }
            case 50: {
                retN=(io.monazite.snakes.OriginalSegmentPresentation.curveEligible(((io.monazite.snakes.Game)o[68])))?1:0;
                n[1]=(int)(retN); o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 66; continue; }
            }
            case 62: {
                n[1]=(int)(n[12]); o[1]=null;
                pc2=68; continue;
            }
            case 66: {
                n[1]=(int)(n[15]); o[1]=null;
                // Direct fall-through to 68
            }
            case 68: {
                o[2]=((io.monazite.snakes.Scene)o[13]).host; n[2]=0;
                retN=((io.monazite.snakes.Main)o[2]).presentationElapsed(((io.monazite.snakes.Game)o[0]));
                this.worldPresentationNs=retN;
                this.legacyCurvePresentation=n[1]!=0;
                n[2]=retN; o[2]=null;
                OriginalLiveOpeningBody owned=((Game)o[0]).nativeOpeningBody();
                if(owned!=null)owned.sampleDisplay(this.auditedDisplay,retN);
                o[4]=((io.monazite.snakes.Scene)o[13]).segmentPresentation; n[4]=0;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.OriginalSegmentPresentation)o[4]).sample(((io.monazite.snakes.Game)o[0]), n[2]));
                n[4]=(int)(retN); o[4]=null;
                o[5]=((io.monazite.snakes.Scene)o[13]).curvedWallPresentation; n[5]=0;
                n[16]=(int)(0L); o[16]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 108; continue; }
            }
            case 104: {
                o[6]=o[0]; n[6]=0;
                pc2=112; continue;
            }
            case 108: {
                o[6]=o[16]; n[6]=0;
                // Direct fall-through to 112
            }
            case 112: {
                retN=Float.floatToRawIntBits(((io.monazite.snakes.OriginalSegmentPresentation)o[5]).sample(((io.monazite.snakes.Game)o[6]), n[2]));
                n[5]=(int)(retN); o[5]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 128; continue; }
            }
            case 124: {
                n[11]=(int)(n[5]); o[11]=null;
                pc2=130; continue;
            }
            case 128: {
                n[11]=(int)(n[4]); o[11]=null;
                // Direct fall-through to 130
            }
            case 130: {
                ((io.monazite.snakes.Scene)o[13]).ribCount=(int)n[15];
                ((io.monazite.snakes.Scene)o[13]).lineCount=(int)n[15];
                ((io.monazite.snakes.Scene)o[13]).count=(int)n[15];
                o[4]=((io.monazite.snakes.Scene)o[13]).submittedBursts; n[4]=0;
                ((java.util.ArrayList)o[4]).clear();
                ((io.monazite.snakes.Scene)o[13]).renderedGame=((io.monazite.snakes.Game)o[0]);
                o[4]=((io.monazite.snakes.Scene)o[13]).host; n[4]=0;
                n[4]=(int)(((io.monazite.snakes.Main)o[4]).sceneScreen()); o[4]=null;
                n[10]=(int)(4L); o[10]=null;
                if ((!(n[4]==n[10] && o[4]==o[10]))) { pc2 = 224; continue; }
            }
            case 220: {
                n[4]=(int)(n[12]); o[4]=null;
                pc2=226; continue;
            }
            case 224: {
                n[4]=(int)(n[15]); o[4]=null;
                // Direct fall-through to 226
            }
            case 226: {
                ((io.monazite.snakes.Scene)o[13]).selectionPreview=n[4]!=0;
                n[4]=(int)(((io.monazite.snakes.Game)o[0]).head); o[4]=null;
                retN=((io.monazite.snakes.Game)o[0]).face((int)n[4]);
                n[4]=(int)(retN); o[4]=null;
                n[5]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[5]=null;
                if ((n[5]==0 && o[5]==null)) { pc2 = 270; continue; }
            }
            case 250: {
                o[5]=((io.monazite.snakes.Scene)o[13]).selectionGame; n[5]=0;
                if ((n[5]==n[0] && o[5]==o[0])) { pc2 = 270; continue; }
            }
            case 258: {
                retN=io.monazite.snakes.SelectionMapFace.choose(((io.monazite.snakes.Game)o[0]), (int)n[4]);
                n[5]=(int)(retN); o[5]=null;
                ((io.monazite.snakes.Scene)o[13]).selectionFace=(int)n[5];
                // Direct fall-through to 270
            }
            case 270: {
                n[5]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[5]=null;
                if ((n[5]==0 && o[5]==null)) { pc2 = 282; continue; }
            }
            case 278: {
                n[4]=(int)(((io.monazite.snakes.Scene)o[13]).selectionFace); o[4]=null;
                // Direct fall-through to 282
            }
            case 282: {
                n[5]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[5]=null;
                n[9]=(int)(2L); o[9]=null;
                if ((n[5]==0 && o[5]==null)) { pc2 = 314; continue; }
            }
            case 292: {
                n[5]=(int)(((io.monazite.snakes.Game)o[0]).n); o[5]=null;
                n[5]=(int)(((int)n[5]) / ((int)n[9])); o[5]=null;
                n[6]=(int)(((io.monazite.snakes.Game)o[0]).n); o[6]=null;
                n[6]=(int)(((int)n[6]) / ((int)n[9])); o[6]=null;
                retN=((io.monazite.snakes.Game)o[0]).idx((int)n[5], (int)n[6], (int)n[4]);
                n[5]=(int)(retN); o[5]=null;
                pc2=318; continue;
            }
            case 314: {
                n[5]=(int)(((io.monazite.snakes.Game)o[0]).head); o[5]=null;
                // Direct fall-through to 318
            }
            case 318: {
                n[8]=(int)(n[5]); o[8]=null;
                o[5]=((io.monazite.snakes.Game)o[0]).runtimeCamera; n[5]=0;
                ((io.monazite.snakes.Scene)o[13]).original=((io.monazite.snakes.RuntimeCamera)o[5]);
                n[5]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[5]=null;
                if ((!(n[5]==0 && o[5]==null))) { pc2 = 348; continue; }
            }
            case 336: {
                o[5]=((io.monazite.snakes.Scene)o[13]).original; n[5]=0;
                if ((n[5]==0 && o[5]==null)) { pc2 = 348; continue; }
            }
            case 344: {
                n[5]=(int)(n[12]); o[5]=null;
                pc2=350; continue;
            }
            case 348: {
                n[5]=(int)(n[15]); o[5]=null;
                // Direct fall-through to 350
            }
            case 350: {
                ((io.monazite.snakes.Scene)o[13]).nativeFaceWorld=n[5]!=0;
                n[5]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[5]=null;
                if ((n[5]==0 && o[5]==null)) { pc2 = 428; continue; }
            }
            case 362: {
                o[1]=((io.monazite.snakes.Scene)o[13]).selectionGame; n[1]=0;
                if ((n[1]==n[0] && o[1]==o[0])) { pc2 = 392; continue; }
            }
            case 370: {
                ((io.monazite.snakes.Scene)o[13]).selectionGame=((io.monazite.snakes.Game)o[0]);
                o[1]=null; n[1]=0;
                n[2]=(int)(((io.monazite.snakes.Game)o[0]).levelCamera); o[2]=null;
                o[1]=new io.monazite.snakes.RuntimeCamera(((io.monazite.snakes.Game)o[0]), (int)n[2], (int)n[15], n[12]!=0); n[1]=0;
                ((io.monazite.snakes.Scene)o[13]).selectionGeometry=((io.monazite.snakes.RuntimeCamera)o[1]);
                // Direct fall-through to 392
            }
            case 392: {
                o[1]=((io.monazite.snakes.Scene)o[13]).selectionGeometry; n[1]=0;
                ((io.monazite.snakes.Scene)o[13]).original=((io.monazite.snakes.RuntimeCamera)o[1]);
                o[1]=((io.monazite.snakes.Scene)o[13]).original; n[1]=0;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[0]).x((int)n[8]));
                n[2]=(int)(retN); o[2]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[0]).z((int)n[8]));
                n[3]=(int)(retN); o[3]=null;
                ((io.monazite.snakes.RuntimeCamera)o[1]).beginGeometryAt(Float.intBitsToFloat((int)n[2]), Float.intBitsToFloat((int)n[3]));
                pc2=480; continue;
            }
            case 428: {
                o[5]=((io.monazite.snakes.Scene)o[13]).original; n[5]=0;
                if ((n[5]==0 && o[5]==null)) { pc2 = 480; continue; }
            }
            case 436: {
                if ((n[1]==0 && o[1]==null)) { pc2 = 452; continue; }
            }
            case 440: {
                o[1]=((io.monazite.snakes.Scene)o[13]).original; n[1]=0;
                ((io.monazite.snakes.RuntimeCamera)o[1]).beginCurvedWallGeometry(((io.monazite.snakes.Game)o[0]), Float.intBitsToFloat((int)n[11]));
                pc2=480; continue;
            }
            case 452: {
                o[1]=((io.monazite.snakes.Scene)o[13]).original; n[1]=0;
                n[5]=0L; o[5]=null;
                n[2]=(int)(Long.compare(n[2],n[5])); o[2]=null;
                if (((int)n[2] < 0)) { pc2 = 472; continue; }
            }
            case 468: {
                n[2]=(int)(n[12]); o[2]=null;
                pc2=474; continue;
            }
            case 472: {
                n[2]=(int)(n[15]); o[2]=null;
                // Direct fall-through to 474
            }
            case 474: {
                ((io.monazite.snakes.RuntimeCamera)o[1]).beginPlayGeometry(((io.monazite.snakes.Game)o[0]), Float.intBitsToFloat((int)n[11]), n[2]!=0);
                // Direct fall-through to 480
            }
            case 480: {
                retN=(((io.monazite.snakes.Scene)o[67]).deathTerrainBeforeWorld(((io.monazite.snakes.Game)o[68])))?1:0;
                n[1]=(int)(retN); o[1]=null;
                n[2]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[2]=null;
                if ((!(n[2]==0 && o[2]==null))) { pc2 = 536; continue; }
            }
            case 496: {
                o[2]=((io.monazite.snakes.Scene)o[13]).original; n[2]=0;
                if ((n[2]==0 && o[2]==null)) { pc2 = 536; continue; }
            }
            case 504: {
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 532; continue; }
            }
            case 508: {
                o[1]=((io.monazite.snakes.Scene)o[13]).original; n[1]=0;
                retN=(((io.monazite.snakes.RuntimeCamera)o[1]).introTerrainFlag())?1:0;
                n[1]=(int)(retN); o[1]=null;
                retN=(io.monazite.snakes.OriginalOpeningMaterial.terrainOutline(((io.monazite.snakes.Game)o[0]), n[1]!=0))?1:0;
                n[1]=(int)(retN); o[1]=null;
                pc2=(n[1]==0 && o[1]==null)?536:532; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexrender_1(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 512 && pc2 < 1024) {
            switch(pc2) {
            case 532: {
                n[7]=(int)(n[12]); o[7]=null;
                pc2=538; continue;
            }
            case 536: {
                n[7]=(int)(n[15]); o[7]=null;
                // Direct fall-through to 538
            }
            case 538: {
                o[1]=((io.monazite.snakes.Scene)o[13]).host; n[1]=0;
                n[1]=(int)(((io.monazite.snakes.Main)o[1]).sceneScreen()); o[1]=null;
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 554; continue; }
            }
            case 550: {
                n[1]=(int)(n[12]); o[1]=null;
                pc2=556; continue;
            }
            case 554: {
                n[1]=(int)(n[15]); o[1]=null;
                // Direct fall-through to 556
            }
            case 556: {
                o[2]=((io.monazite.snakes.Scene)o[13]).host; n[2]=0;
                n[2]=(int)(((io.monazite.snakes.Main)o[2]).sceneScreen()); o[2]=null;
                if ((n[2]==n[9] && o[2]==o[9])) { pc2 = 588; continue; }
            }
            case 568: {
                o[2]=((io.monazite.snakes.Scene)o[13]).host; n[2]=0;
                n[2]=(int)(((io.monazite.snakes.Main)o[2]).sceneScreen()); o[2]=null;
                if ((!(n[2]==n[10] && o[2]==o[10]))) { pc2 = 582; continue; }
            }
            case 580: {
                pc2=588; continue;
            }
            case 582: {
                n[17]=(int)(n[15]); o[17]=null;
                pc2=592; continue;
            }
            case 588: {
                n[17]=(int)(n[12]); o[17]=null;
                // Direct fall-through to 592
            }
            case 592: {
                o[2]=((io.monazite.snakes.Scene)o[13]).host; n[2]=0;
                n[2]=(int)(((io.monazite.snakes.Main)o[2]).camera); o[2]=null;
                n[6]=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[0]).visualClock); o[6]=null;
                n[3]=(int)(((io.monazite.snakes.Scene)o[13]).width); o[3]=null;
                n[3]=Float.floatToRawIntBits((float)((int)n[3])); o[3]=null;
                n[5]=(int)(((io.monazite.snakes.Scene)o[13]).height); o[5]=null;
                n[5]=Float.floatToRawIntBits((float)((int)n[5])); o[5]=null;
                n[5]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[3])) / (Float.intBitsToFloat((int)n[5]))); o[5]=null;
                ((io.monazite.snakes.Scene)o[13]).drawFace=(int)n[4];
                ((io.monazite.snakes.Scene)o[13]).activeFace=(int)n[4];
                o[3]=null; n[3]=0;
                n[10]=(int)(((io.monazite.snakes.Game)o[0]).rawMode); o[10]=null;
                n[14]=(int)(((io.monazite.snakes.Game)o[0]).n); o[14]=null;
                n[15]=(int)(1024L); o[15]=null;
                o[3]=new io.monazite.snakes.BoardGeometry.Curve((int)n[10], (int)n[14], (int)n[4], (int)n[15]); n[3]=0;
                ((io.monazite.snakes.Scene)o[13]).curve=((io.monazite.snakes.BoardGeometry.Curve)o[3]);
                n[3]=(int)(((io.monazite.snakes.Game)o[0]).dirs); o[3]=null;
                n[14]=(int)(6L); o[14]=null;
                if ((!(n[3]==n[14] && o[3]==o[14]))) { pc2 = 670; continue; }
            }
            case 666: {
                n[15]=(int)(n[12]); o[15]=null;
                pc2=672; continue;
            }
            case 670: {
                n[15]=(int)(0L); o[15]=null;
                // Direct fall-through to 672
            }
            case 672: {
                retN=io.monazite.snakes.RuntimeCamera.geometryPrevious(((io.monazite.snakes.Game)o[68]));
                n[3]=(int)(retN); o[3]=null;
                n[10]=(int)(((io.monazite.snakes.Game)o[0]).head); o[10]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[0]).dx((int)n[3], (int)n[10]));
                n[10]=(int)(retN); o[10]=null;
                n[14]=(int)(1065353216L); o[14]=null;
                n[18]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[14])) - (Float.intBitsToFloat((int)n[11]))); o[18]=null;
                n[10]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[10])) * (Float.intBitsToFloat((int)n[18]))); o[10]=null;
                n[14]=(int)(((io.monazite.snakes.Game)o[0]).head); o[14]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[0]).dz((int)n[3], (int)n[14]));
                n[14]=(int)(retN); o[14]=null;
                n[14]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[14])) * (Float.intBitsToFloat((int)n[18]))); o[14]=null;
                retN=(((io.monazite.snakes.Scene)o[67]).boundedBoard())?1:0;
                n[18]=(int)(retN); o[18]=null;
                n[26]=(int)(1073741824L); o[26]=null;
                n[19]=(int)(n[10]); o[19]=null;
                n[10]=(int)(0L); o[10]=null;
                if ((!(n[18]==0 && o[18]==null))) { pc2 = 758; continue; }
            }
            case 742: {
                o[9]=((io.monazite.snakes.Scene)o[13]).curve; n[9]=0;
                retN=(((io.monazite.snakes.BoardGeometry.Curve)o[9]).curved())?1:0;
                n[9]=(int)(retN); o[9]=null;
                if ((n[9]==0 && o[9]==null)) { pc2 = 810; continue; }
            }
            case 758: {
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[0]).x((int)n[3]));
                n[9]=(int)(retN); o[9]=null;
                n[12]=(int)(((io.monazite.snakes.Game)o[0]).head); o[12]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[0]).x((int)n[12]));
                n[12]=(int)(retN); o[12]=null;
                n[9]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[9])) - (Float.intBitsToFloat((int)n[12]))); o[9]=null;
                retN=Float.floatToRawIntBits(java.lang.Math.abs(Float.intBitsToFloat((int)n[9])));
                n[9]=(int)(retN); o[9]=null;
                n[12]=(int)(((io.monazite.snakes.Game)o[0]).n); o[12]=null;
                n[12]=Float.floatToRawIntBits((float)((int)n[12])); o[12]=null;
                n[12]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[12])) / (Float.intBitsToFloat((int)n[26]))); o[12]=null;
                n[9]=(int)((Float.intBitsToFloat((int)n[9])>Float.intBitsToFloat((int)n[12])?1:(Float.intBitsToFloat((int)n[9])==Float.intBitsToFloat((int)n[12])?0:-1))); o[9]=null;
                if (((int)n[9] <= 0)) { pc2 = 810; continue; }
            }
            case 806: {
                n[19]=(int)(n[10]); o[19]=null;
                // Direct fall-through to 810
            }
            case 810: {
                retN=(((io.monazite.snakes.Scene)o[67]).boundedBoard())?1:0;
                n[9]=(int)(retN); o[9]=null;
                n[29]=(int)(1053609165L); o[29]=null;
                if ((n[9]==0 && o[9]==null)) { pc2 = 878; continue; }
            }
            case 828: {
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[0]).z((int)n[3]));
                n[3]=(int)(retN); o[3]=null;
                n[9]=(int)(((io.monazite.snakes.Game)o[0]).head); o[9]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[0]).z((int)n[9]));
                n[9]=(int)(retN); o[9]=null;
                n[3]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[3])) - (Float.intBitsToFloat((int)n[9]))); o[3]=null;
                retN=Float.floatToRawIntBits(java.lang.Math.abs(Float.intBitsToFloat((int)n[3])));
                n[3]=(int)(retN); o[3]=null;
                n[9]=(int)(((io.monazite.snakes.Game)o[0]).n); o[9]=null;
                n[9]=Float.floatToRawIntBits((float)((int)n[9])); o[9]=null;
                n[9]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[9])) * (Float.intBitsToFloat((int)n[29]))); o[9]=null;
                n[3]=(int)((Float.intBitsToFloat((int)n[3])>Float.intBitsToFloat((int)n[9])?1:(Float.intBitsToFloat((int)n[3])==Float.intBitsToFloat((int)n[9])?0:-1))); o[3]=null;
                if (((int)n[3] <= 0)) { pc2 = 878; continue; }
            }
            case 876: {
                n[14]=(int)(n[10]); o[14]=null;
                // Direct fall-through to 878
            }
            case 878: {
                retO=((io.monazite.snakes.Game)o[68]).nativeOpeningBody();
                o[3]=retO; n[3]=0;
                n[9]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[9]=null;
                if ((!(n[9]==0 && o[9]==null))) { pc2 = 966; continue; }
            }
            case 894: {
                n[9]=(((io.monazite.snakes.Scene)o[13]).nativeFaceWorld)?1:0; o[9]=null;
                if ((n[9]==0 && o[9]==null)) { pc2 = 966; continue; }
            }
            case 902: {
                if ((n[3]==0 && o[3]==null)) { pc2 = 966; continue; }
            }
            case 906: {
                retO=((io.monazite.snakes.OriginalLiveOpeningBody)o[3]).pose();
                o[9]=retO; n[9]=0;
                n[9]=(int)(((io.monazite.snakes.OriginalLiveOpeningBody.Point)o[9]).x); o[9]=null;
                retN=io.monazite.snakes.Scene.cellXQ12(((io.monazite.snakes.Game)o[0]), (int)n[8]);
                n[12]=(int)(retN); o[12]=null;
                n[9]=(int)(((int)n[9]) - ((int)n[12])); o[9]=null;
                retN=Float.floatToRawIntBits(io.monazite.snakes.Scene.liveChartOffset(((io.monazite.snakes.Game)o[0]), (int)n[9]));
                n[19]=(int)(retN); o[19]=null;
                retO=((io.monazite.snakes.OriginalLiveOpeningBody)o[3]).pose();
                o[9]=retO; n[9]=0;
                n[9]=(int)(((io.monazite.snakes.OriginalLiveOpeningBody.Point)o[9]).z); o[9]=null;
                retN=io.monazite.snakes.Scene.cellZQ12(((io.monazite.snakes.Game)o[0]), (int)n[8]);
                n[12]=(int)(retN); o[12]=null;
                n[9]=(int)(((int)n[9]) - ((int)n[12])); o[9]=null;
                retN=Float.floatToRawIntBits(io.monazite.snakes.Scene.liveChartOffsetZ(((io.monazite.snakes.Game)o[0]), (int)n[9]));
                n[14]=(int)(retN); o[14]=null;
                // Direct fall-through to 966
            }
            case 966: {
                n[9]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[9]=null;
                if ((n[9]==0 && o[9]==null)) { pc2 = 980; continue; }
            }
            case 974: {
                n[12]=(int)(n[10]); o[12]=null;
                n[14]=(int)(n[12]); o[14]=null;
                pc2=984; continue;
            }
            case 980: {
                n[12]=(int)(n[19]); o[12]=null;
                // Direct fall-through to 984
            }
            case 984: {
                o[9]=((io.monazite.snakes.Scene)o[13]).cameraGame; n[9]=0;
                if ((!(n[9]==n[0] && o[9]==o[0]))) { pc2 = 1028; continue; }
            }
            case 992: {
                n[9]=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).lastClock); o[9]=null;
                n[9]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[6])) - (Float.intBitsToFloat((int)n[9]))); o[9]=null;
                n[30]=(int)(n[11]); o[30]=null;
                n[11]=(int)(1036831949L); o[11]=null;
                retN=Float.floatToRawIntBits(java.lang.Math.min(Float.intBitsToFloat((int)n[11]), Float.intBitsToFloat((int)n[9])));
                n[9]=(int)(retN); o[9]=null;
                retN=Float.floatToRawIntBits(java.lang.Math.max(Float.intBitsToFloat((int)n[10]), Float.intBitsToFloat((int)n[9])));
                n[9]=(int)(retN); o[9]=null;
                pc2=1034; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexrender_2(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 1024 && pc2 < 1536) {
            switch(pc2) {
            case 1028: {
                n[30]=(int)(n[11]); o[30]=null;
                n[9]=(int)(n[10]); o[9]=null;
                // Direct fall-through to 1034
            }
            case 1034: {
                o[11]=((io.monazite.snakes.Scene)o[13]).cameraGame; n[11]=0;
                n[10]=(int)(1096810496L); o[10]=null;
                if ((!(n[11]==n[0] && o[11]==o[0]))) { pc2 = 1068; continue; }
            }
            case 1046: {
                n[11]=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).cameraPeek); o[11]=null;
                n[32]=(int)(n[15]); o[32]=null;
                n[15]=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[0]).peek); o[15]=null;
                retN=Float.floatToRawIntBits(io.monazite.snakes.VisualMotion.approach(Float.intBitsToFloat((int)n[11]), Float.intBitsToFloat((int)n[15]), Float.intBitsToFloat((int)n[9]), Float.intBitsToFloat((int)n[10])));
                n[11]=(int)(retN); o[11]=null;
                pc2=1076; continue;
            }
            case 1068: {
                n[32]=(int)(n[15]); o[32]=null;
                n[11]=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[0]).peek); o[11]=null;
                // Direct fall-through to 1076
            }
            case 1076: {
                ((io.monazite.snakes.Scene)o[13]).cameraPeek=Float.intBitsToFloat((int)n[11]);
                if ((n[1]==0 && o[1]==null)) { pc2 = 1096; continue; }
            }
            case 1084: {
                n[11]=(int)(1041194025L); o[11]=null;
                n[11]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[11])) * (Float.intBitsToFloat((int)n[6]))); o[11]=null;
                // Direct fall-through to 1092
            }
            case 1092: {
                n[15]=(int)(n[11]); o[15]=null;
                pc2=1128; continue;
            }
            case 1096: {
                if ((n[17]==0 && o[17]==null)) { pc2 = 1116; continue; }
            }
            case 1100: {
                n[11]=(int)(1046562734L); o[11]=null;
                n[11]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[11])) * (Float.intBitsToFloat((int)n[6]))); o[11]=null;
                n[15]=(int)(1061997773L); o[15]=null;
                pc2=1124; continue;
            }
            case 1116: {
                n[11]=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[0]).angle); o[11]=null;
                n[15]=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).cameraPeek); o[15]=null;
                // Direct fall-through to 1124
            }
            case 1124: {
                n[11]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[11])) + (Float.intBitsToFloat((int)n[15]))); o[11]=null;
                pc2=1092; continue;
            }
            case 1128: {
                n[10]=Double.doubleToRawLongBits((double)(Float.intBitsToFloat((int)n[15]))); o[10]=null;
                n[33]=(int)(n[14]); o[33]=null;
                n[34]=(int)(n[15]); o[34]=null;
                retN=Double.doubleToRawLongBits(java.lang.Math.cos(Double.longBitsToDouble(n[10])));
                n[14]=retN; o[14]=null;
                n[14]=Float.floatToRawIntBits((float)(Double.longBitsToDouble(n[14]))); o[14]=null;
                retN=Double.doubleToRawLongBits(java.lang.Math.sin(Double.longBitsToDouble(n[10])));
                n[10]=retN; o[10]=null;
                n[10]=Float.floatToRawIntBits((float)(Double.longBitsToDouble(n[10]))); o[10]=null;
                if ((!(n[2]==0 && o[2]==null))) { pc2 = 1170; continue; }
            }
            case 1162: {
                n[15]=(int)(1087058739L); o[15]=null;
                pc2=1188; continue;
            }
            case 1170: {
                n[15]=(int)(1L); o[15]=null;
                if ((!(n[2]==n[15] && o[2]==o[15]))) { pc2 = 1184; continue; }
            }
            case 1176: {
                n[15]=(int)(1091462758L); o[15]=null;
                pc2=1188; continue;
            }
            case 1184: {
                n[15]=(int)(1094713344L); o[15]=null;
                // Direct fall-through to 1188
            }
            case 1188: {
                if ((!(n[2]==0 && o[2]==null))) { pc2 = 1204; continue; }
            }
            case 1192: {
                n[19]=(int)(1078145843L); o[19]=null;
                n[11]=(int)(n[19]); o[11]=null;
                pc2=1224; continue;
            }
            case 1204: {
                n[11]=(int)(1L); o[11]=null;
                if ((!(n[2]==n[11] && o[2]==o[11]))) { pc2 = 1218; continue; }
            }
            case 1210: {
                n[11]=(int)(1081291571L); o[11]=null;
                pc2=1224; continue;
            }
            case 1218: {
                n[11]=(int)(1025758986L); o[11]=null;
                // Direct fall-through to 1224
            }
            case 1224: {
                n[20]=(int)(n[11]); o[20]=null;
                n[11]=(int)(2L); o[11]=null;
                if ((!(n[2]==n[11] && o[2]==o[11]))) { pc2 = 1240; continue; }
            }
            case 1234: {
                n[11]=(int)(1065353216L); o[11]=null;
                pc2=1260; continue;
            }
            case 1240: {
                n[11]=(int)(1L); o[11]=null;
                if ((!(n[2]==n[11] && o[2]==o[11]))) { pc2 = 1254; continue; }
            }
            case 1246: {
                n[11]=(int)(1066192077L); o[11]=null;
                pc2=1260; continue;
            }
            case 1254: {
                n[11]=(int)(1072064102L); o[11]=null;
                // Direct fall-through to 1260
            }
            case 1260: {
                if ((n[1]==0 && o[1]==null)) { pc2 = 1280; continue; }
            }
            case 1264: {
                n[15]=(int)(1086324736L); o[15]=null;
                n[11]=(int)(n[15]); o[11]=null;
                n[20]=(int)(1065353216L); o[20]=null;
                pc2=1292; continue;
            }
            case 1280: {
                n[66]=(int)(n[20]); o[66]=null;
                n[20]=(int)(n[11]); o[20]=null;
                n[11]=(int)(n[66]); o[11]=null;
                // Direct fall-through to 1292
            }
            case 1292: {
                if ((n[17]==0 && o[17]==null)) { pc2 = 1348; continue; }
            }
            case 1296: {
                n[11]=(((io.monazite.snakes.Game)o[0]).training)?1:0; o[11]=null;
                if ((n[11]==0 && o[11]==null)) { pc2 = 1310; continue; }
            }
            case 1304: {
                n[18]=(int)(1096810496L); o[18]=null;
                pc2=1318; continue;
            }
            case 1310: {
                n[11]=(int)(1099956224L); o[11]=null;
                n[18]=(int)(n[11]); o[18]=null;
                // Direct fall-through to 1318
            }
            case 1318: {
                n[11]=(((io.monazite.snakes.Game)o[0]).training)?1:0; o[11]=null;
                if ((n[11]==0 && o[11]==null)) { pc2 = 1332; continue; }
            }
            case 1326: {
                n[11]=(int)(1092616192L); o[11]=null;
                pc2=1336; continue;
            }
            case 1332: {
                n[11]=(int)(1094713344L); o[11]=null;
                // Direct fall-through to 1336
            }
            case 1336: {
                n[35]=(int)(n[12]); o[35]=null;
                n[15]=(int)(n[18]); o[15]=null;
                n[12]=(int)(0L); o[12]=null;
                pc2=1356; continue;
            }
            case 1348: {
                n[35]=(int)(n[12]); o[35]=null;
                n[12]=(int)(n[20]); o[12]=null;
                // Direct fall-through to 1356
            }
            case 1356: {
                if ((!(n[4]==0 && o[4]==null))) { pc2 = 1362; continue; }
            }
            case 1360: {
                n[10]=Float.floatToRawIntBits(-(Float.intBitsToFloat((int)n[10]))); o[10]=null;
                // Direct fall-through to 1362
            }
            case 1362: {
                o[36]=o[3]; n[36]=0;
                n[3]=(int)(2L); o[3]=null;
                if ((!(n[2]==n[3] && o[2]==o[3]))) { pc2 = 1386; continue; }
            }
            case 1372: {
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 1386; continue; }
            }
            case 1376: {
                if ((!(n[17]==0 && o[17]==null))) { pc2 = 1386; continue; }
            }
            case 1380: {
                n[2]=(int)(1065353216L); o[2]=null;
                pc2=1388; continue;
            }
            case 1386: {
                n[2]=(int)(0L); o[2]=null;
                // Direct fall-through to 1388
            }
            case 1388: {
                o[3]=((io.monazite.snakes.Scene)o[13]).cameraGame; n[3]=0;
                if ((!(n[3]==n[0] && o[3]==o[0]))) { pc2 = 1498; continue; }
            }
            case 1398: {
                n[3]=(int)(((io.monazite.snakes.Scene)o[13]).previousScreen); o[3]=null;
                n[37]=(int)(n[7]); o[37]=null;
                o[7]=((io.monazite.snakes.Scene)o[13]).host; n[7]=0;
                n[7]=(int)(((io.monazite.snakes.Main)o[7]).sceneScreen()); o[7]=null;
                if ((n[3]==n[7] && o[3]==o[7])) { pc2 = 1428; continue; }
            }
            case 1418: {
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 1502; continue; }
            }
            case 1422: {
                if ((n[17]==0 && o[17]==null)) { pc2 = 1428; continue; }
            }
            case 1426: {
                pc2=1502; continue;
            }
            case 1428: {
                n[1]=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).cameraDistance); o[1]=null;
                n[3]=(int)(1094713344L); o[3]=null;
                retN=Float.floatToRawIntBits(io.monazite.snakes.VisualMotion.approach(Float.intBitsToFloat((int)n[1]), Float.intBitsToFloat((int)n[15]), Float.intBitsToFloat((int)n[9]), Float.intBitsToFloat((int)n[3])));
                n[1]=(int)(retN); o[1]=null;
                ((io.monazite.snakes.Scene)o[13]).cameraDistance=Float.intBitsToFloat((int)n[1]);
                n[1]=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).cameraBack); o[1]=null;
                retN=Float.floatToRawIntBits(io.monazite.snakes.VisualMotion.approach(Float.intBitsToFloat((int)n[1]), Float.intBitsToFloat((int)n[11]), Float.intBitsToFloat((int)n[9]), Float.intBitsToFloat((int)n[3])));
                n[1]=(int)(retN); o[1]=null;
                ((io.monazite.snakes.Scene)o[13]).cameraBack=Float.intBitsToFloat((int)n[1]);
                n[1]=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).cameraAhead); o[1]=null;
                retN=Float.floatToRawIntBits(io.monazite.snakes.VisualMotion.approach(Float.intBitsToFloat((int)n[1]), Float.intBitsToFloat((int)n[12]), Float.intBitsToFloat((int)n[9]), Float.intBitsToFloat((int)n[3])));
                n[1]=(int)(retN); o[1]=null;
                ((io.monazite.snakes.Scene)o[13]).cameraAhead=Float.intBitsToFloat((int)n[1]);
                n[1]=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).cameraOrtho); o[1]=null;
                retN=Float.floatToRawIntBits(io.monazite.snakes.VisualMotion.approach(Float.intBitsToFloat((int)n[1]), Float.intBitsToFloat((int)n[2]), Float.intBitsToFloat((int)n[9]), Float.intBitsToFloat((int)n[3])));
                n[1]=(int)(retN); o[1]=null;
                ((io.monazite.snakes.Scene)o[13]).cameraOrtho=Float.intBitsToFloat((int)n[1]);
                pc2=1518; continue;
            }
            case 1498: {
                n[37]=(int)(n[7]); o[37]=null;
                // Direct fall-through to 1502
            }
            case 1502: {
                ((io.monazite.snakes.Scene)o[13]).cameraDistance=Float.intBitsToFloat((int)n[15]);
                ((io.monazite.snakes.Scene)o[13]).cameraBack=Float.intBitsToFloat((int)n[11]);
                ((io.monazite.snakes.Scene)o[13]).cameraAhead=Float.intBitsToFloat((int)n[12]);
                ((io.monazite.snakes.Scene)o[13]).cameraOrtho=Float.intBitsToFloat((int)n[2]);
                // Direct fall-through to 1518
            }
            case 1518: {
                ((io.monazite.snakes.Scene)o[13]).cameraGame=((io.monazite.snakes.Game)o[0]);
                o[1]=((io.monazite.snakes.Scene)o[13]).host; n[1]=0;
                n[1]=(int)(((io.monazite.snakes.Main)o[1]).sceneScreen()); o[1]=null;
                ((io.monazite.snakes.Scene)o[13]).previousScreen=(int)n[1];
                ((io.monazite.snakes.Scene)o[13]).lastClock=Float.intBitsToFloat((int)n[6]);
                n[1]=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).cameraDistance); o[1]=null;
                n[2]=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).cameraBack); o[2]=null;
                n[3]=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).cameraAhead); o[3]=null;
                n[7]=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[0]).flip); o[7]=null;
                retN=Float.floatToRawIntBits(io.monazite.snakes.VisualMotion.flipAngle(Float.intBitsToFloat((int)n[7])));
                n[7]=(int)(retN); o[7]=null;
                n[11]=Double.doubleToRawLongBits((double)(Float.intBitsToFloat((int)n[7]))); o[11]=null;
                n[9]=(int)(n[6]); o[9]=null;
                retN=Double.doubleToRawLongBits(java.lang.Math.sin(Double.longBitsToDouble(n[11])));
                n[6]=retN; o[6]=null;
                n[6]=Float.floatToRawIntBits((float)(Double.longBitsToDouble(n[6]))); o[6]=null;
                retN=Double.doubleToRawLongBits(java.lang.Math.cos(Double.longBitsToDouble(n[11])));
                n[11]=retN; o[11]=null;
                n[7]=Float.floatToRawIntBits((float)(Double.longBitsToDouble(n[11]))); o[7]=null;
                n[11]=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).cameraOrtho); o[11]=null;
                n[15]=(int)(1056964608L); o[15]=null;
                n[11]=(int)((Float.intBitsToFloat((int)n[11])>Float.intBitsToFloat((int)n[15])?1:(Float.intBitsToFloat((int)n[11])==Float.intBitsToFloat((int)n[15])?0:-1))); o[11]=null;
                pc2=((int)n[11] <= 0)?1606:1602; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexrender_3(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 1536 && pc2 < 2048) {
            switch(pc2) {
            case 1602: {
                n[11]=(int)(1L); o[11]=null;
                pc2=1608; continue;
            }
            case 1606: {
                n[11]=(int)(0L); o[11]=null;
                // Direct fall-through to 1608
            }
            case 1608: {
                n[12]=(int)(1086849024L); o[12]=null;
                n[12]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[12])) / (Float.intBitsToFloat((int)n[5]))); o[12]=null;
                n[15]=(int)(1097859072L); o[15]=null;
                retN=Float.floatToRawIntBits(java.lang.Math.min(Float.intBitsToFloat((int)n[15]), Float.intBitsToFloat((int)n[12])));
                n[12]=(int)(retN); o[12]=null;
                n[15]=(int)(1049918177L); o[15]=null;
                n[15]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[15])) * (Float.intBitsToFloat((int)n[12]))); o[15]=null;
                n[47]=(int)(n[11]); o[47]=null;
                n[11]=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).cameraOrtho); o[11]=null;
                n[15]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[15])) * (Float.intBitsToFloat((int)n[11]))); o[15]=null;
                n[11]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) + (Float.intBitsToFloat((int)n[3]))); o[11]=null;
                n[48]=(int)(n[8]); o[48]=null;
                n[49]=(int)(n[9]); o[49]=null;
                n[8]=Double.doubleToRawLongBits((double)(Float.intBitsToFloat((int)n[1]))); o[8]=null;
                n[50]=(int)(n[4]); o[50]=null;
                n[51]=(int)(n[5]); o[51]=null;
                n[4]=Double.doubleToRawLongBits((double)(Float.intBitsToFloat((int)n[11]))); o[4]=null;
                retN=Double.doubleToRawLongBits(java.lang.Math.hypot(Double.longBitsToDouble(n[8]), Double.longBitsToDouble(n[4])));
                n[4]=retN; o[4]=null;
                n[4]=Float.floatToRawIntBits((float)(Double.longBitsToDouble(n[4]))); o[4]=null;
                n[11]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[11])) / (Float.intBitsToFloat((int)n[4]))); o[11]=null;
                n[5]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) / (Float.intBitsToFloat((int)n[4]))); o[5]=null;
                o[8]=((io.monazite.snakes.Scene)o[13]).view; n[8]=0;
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[15])) - (Float.intBitsToFloat((int)n[2]))); o[2]=null;
                n[9]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) * (Float.intBitsToFloat((int)n[14]))); o[9]=null;
                n[38]=(int)(1056964608L); o[38]=null;
                n[1]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) + (Float.intBitsToFloat((int)n[38]))); o[1]=null;
                n[18]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[10])) * (Float.intBitsToFloat((int)n[1]))); o[18]=null;
                n[18]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[18])) * (Float.intBitsToFloat((int)n[6]))); o[18]=null;
                n[54]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[9])) - (Float.intBitsToFloat((int)n[18]))); o[54]=null;
                n[9]=(int)(-1090519040L); o[9]=null;
                n[18]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) * (Float.intBitsToFloat((int)n[7]))); o[18]=null;
                n[55]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[18])) + (Float.intBitsToFloat((int)n[9]))); o[55]=null;
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) * (Float.intBitsToFloat((int)n[10]))); o[2]=null;
                n[1]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) * (Float.intBitsToFloat((int)n[14]))); o[1]=null;
                n[1]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) * (Float.intBitsToFloat((int)n[6]))); o[1]=null;
                n[56]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) + (Float.intBitsToFloat((int)n[1]))); o[56]=null;
                n[15]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[15])) + (Float.intBitsToFloat((int)n[3]))); o[15]=null;
                n[57]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[15])) * (Float.intBitsToFloat((int)n[14]))); o[57]=null;
                n[59]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[15])) * (Float.intBitsToFloat((int)n[10]))); o[59]=null;
                n[1]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[5])) * (Float.intBitsToFloat((int)n[14]))); o[1]=null;
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[11])) * (Float.intBitsToFloat((int)n[10]))); o[2]=null;
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) * (Float.intBitsToFloat((int)n[6]))); o[2]=null;
                n[60]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) - (Float.intBitsToFloat((int)n[2]))); o[60]=null;
                n[61]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[11])) * (Float.intBitsToFloat((int)n[7]))); o[61]=null;
                n[5]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[5])) * (Float.intBitsToFloat((int)n[10]))); o[5]=null;
                n[11]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[11])) * (Float.intBitsToFloat((int)n[14]))); o[11]=null;
                n[11]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[11])) * (Float.intBitsToFloat((int)n[6]))); o[11]=null;
                n[62]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[5])) + (Float.intBitsToFloat((int)n[11]))); o[62]=null;
                n[53]=(int)(0L); o[53]=null;
                n[58]=(int)(0L); o[58]=null;
                o[52]=o[8]; n[52]=0;
                android.opengl.Matrix.setLookAtM(((float[])o[52]), (int)n[53], Float.intBitsToFloat((int)n[54]), Float.intBitsToFloat((int)n[55]), Float.intBitsToFloat((int)n[56]), Float.intBitsToFloat((int)n[57]), Float.intBitsToFloat((int)n[58]), Float.intBitsToFloat((int)n[59]), Float.intBitsToFloat((int)n[60]), Float.intBitsToFloat((int)n[61]), Float.intBitsToFloat((int)n[62]));
                o[1]=((io.monazite.snakes.Scene)o[13]).proj; n[1]=0;
                n[2]=(int)(1065353216L); o[2]=null;
                n[3]=(int)((Float.intBitsToFloat((int)n[51])<Float.intBitsToFloat((int)n[2])?-1:(Float.intBitsToFloat((int)n[51])==Float.intBitsToFloat((int)n[2])?0:1))); o[3]=null;
                if (((int)n[3] >= 0)) { pc2 = 1816; continue; }
            }
            case 1810: {
                n[2]=(int)(1116078080L); o[2]=null;
                pc2=1820; continue;
            }
            case 1816: {
                n[2]=(int)(1112276992L); o[2]=null;
                // Direct fall-through to 1820
            }
            case 1820: {
                n[20]=(int)(n[2]); o[20]=null;
                n[22]=(int)(1048576000L); o[22]=null;
                n[23]=(int)(1117782016L); o[23]=null;
                n[19]=(int)(0L); o[19]=null;
                o[18]=o[1]; n[18]=0;
                n[21]=(int)(n[51]); o[21]=null;
                android.opengl.Matrix.perspectiveM(((float[])o[18]), (int)n[19], Float.intBitsToFloat((int)n[20]), Float.intBitsToFloat((int)n[21]), Float.intBitsToFloat((int)n[22]), Float.intBitsToFloat((int)n[23]));
                n[1]=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).cameraOrtho); o[1]=null;
                n[2]=(int)(953267991L); o[2]=null;
                n[1]=(int)((Float.intBitsToFloat((int)n[1])>Float.intBitsToFloat((int)n[2])?1:(Float.intBitsToFloat((int)n[1])==Float.intBitsToFloat((int)n[2])?0:-1))); o[1]=null;
                if (((int)n[1] <= 0)) { pc2 = 1966; continue; }
            }
            case 1868: {
                o[1]=((io.monazite.snakes.Scene)o[13]).orthoProj; n[1]=0;
                n[2]=Float.floatToRawIntBits(-(Float.intBitsToFloat((int)n[12]))); o[2]=null;
                n[41]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) * (Float.intBitsToFloat((int)n[51]))); o[41]=null;
                n[42]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[12])) * (Float.intBitsToFloat((int)n[51]))); o[42]=null;
                n[45]=(int)(1048576000L); o[45]=null;
                n[46]=(int)(1117782016L); o[46]=null;
                n[40]=(int)(0L); o[40]=null;
                o[39]=o[1]; n[39]=0;
                n[43]=(int)(n[2]); o[43]=null;
                n[44]=(int)(n[12]); o[44]=null;
                android.opengl.Matrix.orthoM(((float[])o[39]), (int)n[40], Float.intBitsToFloat((int)n[41]), Float.intBitsToFloat((int)n[42]), Float.intBitsToFloat((int)n[43]), Float.intBitsToFloat((int)n[44]), Float.intBitsToFloat((int)n[45]), Float.intBitsToFloat((int)n[46]));
                n[1]=(int)(0L); o[1]=null;
                // Direct fall-through to 1914
            }
            case 1914: {
                n[2]=(int)(16L); o[2]=null;
                if (((int)n[1] >= (int)n[2])) { pc2 = 1966; continue; }
            }
            case 1922: {
                o[2]=((io.monazite.snakes.Scene)o[13]).proj; n[2]=0;
                o[3]=((io.monazite.snakes.Scene)o[13]).proj; n[3]=0;
                n[3]=(int)((o[3] instanceof float[]?Float.floatToRawIntBits(((float[])o[3])[(int)n[1]]):((int[])o[3])[(int)n[1]])); o[3]=null;
                n[3]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[3])) / (Float.intBitsToFloat((int)n[4]))); o[3]=null;
                o[5]=((io.monazite.snakes.Scene)o[13]).orthoProj; n[5]=0;
                n[5]=(int)((o[5] instanceof float[]?Float.floatToRawIntBits(((float[])o[5])[(int)n[1]]):((int[])o[5])[(int)n[1]])); o[5]=null;
                n[6]=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).cameraOrtho); o[6]=null;
                retN=Float.floatToRawIntBits(io.monazite.snakes.VisualMotion.mix(Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[5]), Float.intBitsToFloat((int)n[6])));
                n[3]=(int)(retN); o[3]=null;
                if(o[2] instanceof float[])((float[])o[2])[(int)n[1]]=Float.intBitsToFloat((int)n[3]); else ((int[])o[2])[(int)n[1]]=(int)n[3];
                n[1]=(int)(((int)n[1]) + (1)); o[1]=null;
                pc2=1914; continue;
            }
            case 1966: {
                if ((!(n[50]==0 && o[50]==null))) { pc2 = 1990; continue; }
            }
            case 1970: {
                o[1]=((io.monazite.snakes.Scene)o[13]).view; n[1]=0;
                n[2]=(int)(-1082130432L); o[2]=null;
                n[3]=(int)(1065353216L); o[3]=null;
                n[4]=(int)(0L); o[4]=null;
                android.opengl.Matrix.scaleM(((float[])o[1]), (int)n[4], Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[2]));
                // Direct fall-through to 1990
            }
            case 1990: {
                o[5]=((io.monazite.snakes.Scene)o[13]).vp; n[5]=0;
                o[7]=((io.monazite.snakes.Scene)o[13]).proj; n[7]=0;
                o[9]=((io.monazite.snakes.Scene)o[13]).view; n[9]=0;
                n[10]=(int)(0L); o[10]=null;
                n[6]=(int)(0L); o[6]=null;
                n[8]=(int)(0L); o[8]=null;
                android.opengl.Matrix.multiplyMM(((float[])o[5]), (int)n[6], ((float[])o[7]), (int)n[8], ((float[])o[9]), (int)n[10]);
                n[1]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[1]=null;
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 2082; continue; }
            }
            case 2022: {
                o[1]=((io.monazite.snakes.Scene)o[13]).original; n[1]=0;
                if ((n[1]==0 && o[1]==null)) { pc2 = 2082; continue; }
            }
            case 2030: {
                o[1]=((io.monazite.snakes.Scene)o[13]).original; n[1]=0;
                o[2]=((io.monazite.snakes.Scene)o[13]).originalCanvas; n[2]=0;
                o[3]=((io.monazite.snakes.Scene)o[13]).vp; n[3]=0;
                o[4]=((io.monazite.snakes.Scene)o[13]).view; n[4]=0;
                ((RuntimeCamera)o[1]).presentCurvedFrame((Game)o[0],this.worldPresentationNs,
                        this.legacyCurvePresentation||this.auditedDisplay.owner!=null,
                        this.host.ordinaryGameplayPresentation());
                ((io.monazite.snakes.RuntimeCamera)o[1]).matrices(((io.monazite.snakes.RuntimeCamera.CanvasFit)o[2]), ((float[])o[3]), ((float[])o[4]),this.auditedDisplay);
                if(this.auditedDisplay.owner!=null)
                    ((RuntimeCamera)o[1]).alignDisplayBody(this.auditedDisplay,(float[])o[3],(float[])o[4]);
                settlementFrames.begin((Game)o[0],original,selectionPreview ? -1 : worldPresentationNs,vp,view);
                o[1]=((io.monazite.snakes.Scene)o[13]).original; n[1]=0;
                o[1]=((io.monazite.snakes.RuntimeCamera)o[1]).chain; n[1]=0;
                o[1]=((io.monazite.snakes.OriginalIntroCamera)o[1]).camera; n[1]=0;
                n[1]=(int)(((io.monazite.snakes.OriginalCamera.State)o[1]).mode); o[1]=null;
                pc2=(!(n[1]==0 && o[1]==null))?2076:2072; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexrender_4(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 2048 && pc2 < 2560) {
            switch(pc2) {
            case 2072: {
                n[1]=(int)(1L); o[1]=null;
                pc2=2078; continue;
            }
            case 2076: {
                n[1]=(int)(0L); o[1]=null;
                // Direct fall-through to 2078
            }
            case 2078: {
                n[11]=(int)(n[1]); o[11]=null;
                pc2=2086; continue;
            }
            case 2082: {
                n[11]=(int)(n[47]); o[11]=null;
                // Direct fall-through to 2086
            }
            case 2086: {
                n[14]=(int)(9L); o[14]=null;
                if ((n[17]==0 && o[17]==null)) { pc2 = 2114; continue; }
            }
            case 2094: {
                n[1]=(int)(((io.monazite.snakes.Game)o[0]).n); o[1]=null;
                n[2]=(int)(2L); o[2]=null;
                n[1]=(int)(((int)n[1]) / ((int)n[2])); o[1]=null;
                retN=java.lang.Math.min((int)n[14], (int)n[1]);
                n[1]=(int)(retN); o[1]=null;
                // Direct fall-through to 2110
            }
            case 2110: {
                n[15]=(int)(n[1]); o[15]=null;
                pc2=2130; continue;
            }
            case 2114: {
                if ((n[11]==0 && o[11]==null)) { pc2 = 2124; continue; }
            }
            case 2118: {
                n[1]=(int)(21L); o[1]=null;
                pc2=2110; continue;
            }
            case 2124: {
                n[1]=(int)(14L); o[1]=null;
                pc2=2110; continue;
            }
            case 2130: {
                n[8]=(int)(n[48]); o[8]=null;
                retN=((io.monazite.snakes.Game)o[0]).gridX((int)n[8]);
                n[12]=(int)(retN); o[12]=null;
                retN=((io.monazite.snakes.Game)o[0]).gridZ((int)n[8]);
                n[11]=(int)(retN); o[11]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[68]).gridRowSpacing());
                n[10]=(int)(retN); o[10]=null;
                o[1]=((io.monazite.snakes.Scene)o[13]).host; n[1]=0;
                n[1]=(int)(((io.monazite.snakes.Main)o[1]).sceneScreen()); o[1]=null;
                n[2]=(int)(1L); o[2]=null;
                if ((!(n[1]==n[2] && o[1]==o[2]))) { pc2 = 2236; continue; }
            }
            case 2172: {
                n[1]=(((io.monazite.snakes.Game)o[0]).training)?1:0; o[1]=null;
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 2236; continue; }
            }
            case 2180: {
                Game round=(Game)o[0];
                n[1]=round.done && !round.completionActive() ? 1 : 0; o[1]=null;
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 2236; continue; }
            }
            case 2188: {
                n[1]=(((io.monazite.snakes.Game)o[0]).over)?1:0; o[1]=null;
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 2236; continue; }
            }
            case 2196: {
                Game round=(Game)o[0];
                // SIS death draws through the same terrain/projection pass as play.
                // Do not let the state-10/3 palette change cut off the far fade.
                if (round.respawn!=null && !SisTransitionPalette.deathActive(round)) { pc2 = 2236; continue; }
            }
            case 2204: {
                o[1]=((io.monazite.snakes.Scene)o[13]).original; n[1]=0;
                if ((n[1]==0 && o[1]==null)) { pc2 = 2236; continue; }
            }
            case 2212: {
                // Keep the world edge fade through opening, then use the same
                // radius at the first live frame. This includes wire terrain.
                if (((Scene)o[13]).original.opening()) { pc2 = 2232; continue; }
            }
            case 2228: {
                Game round=(Game)o[0];
                if (n[37]!=0 && !round.completionActive() && !SisTransitionPalette.deathActive(round)) { pc2 = 2236; continue; }
            }
            case 2232: {
                n[1]=(int)(1L); o[1]=null;
                pc2=2238; continue;
            }
            case 2236: {
                n[1]=(int)(0L); o[1]=null;
                // Direct fall-through to 2238
            }
            case 2238: {
                if ((n[17]==0 && o[17]==null)) { pc2 = 2258; continue; }
            }
            case 2242: {
                o[2]=((io.monazite.snakes.Scene)o[13]).previewWhite; n[2]=0;
                n[3]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[3]=null;
                ((io.monazite.snakes.PreviewWhiteChannels)o[2]).sample(((io.monazite.snakes.Game)o[0]), n[3]!=0);
                pc2=2268; continue;
            }
            case 2258: {
                o[2]=((io.monazite.snakes.Scene)o[13]).previewWhite; n[2]=0;
                ((io.monazite.snakes.PreviewWhiteChannels)o[2]).clear();
                // Direct fall-through to 2268
            }
            case 2268: {
                if ((n[17]==0 && o[17]==null)) { pc2 = 2282; continue; }
            }
            case 2272: {
                o[2]=((io.monazite.snakes.Scene)o[13]).previewWhite; n[2]=0;
                o[2]=((io.monazite.snakes.PreviewWhiteChannels)o[2]).plates; n[2]=0;
                pc2=2290; continue;
            }
            case 2282: {
                retO=((io.monazite.snakes.Game)o[68]).whiteDrawSnapshot();
                o[2]=retO; n[2]=0;
                // Direct fall-through to 2290
            }
            case 2290: {
                o[9]=o[2]; n[9]=0;
                o[2]=((io.monazite.snakes.Scene)o[13]).host; n[2]=0;
                n[2]=(int)(((io.monazite.snakes.Main)o[2]).sceneScreen()); o[2]=null;
                n[3]=(int)(1L); o[3]=null;
                if ((!(n[2]==n[3] && o[2]==o[3]))) { pc2 = 2312; continue; }
            }
            case 2306: {
                io.monazite.snakes.SisEffects.mark(((io.monazite.snakes.Game)o[68]));
                // Direct fall-through to 2312
            }
            case 2312: {
                if ((!(n[9]==0 && o[9]==null))) { pc2 = 2552; continue; }
            }
            case 2316: {
                o[2]=((io.monazite.snakes.Scene)o[13]).previewPathColors; n[2]=0;
                n[2]=(int)(java.lang.reflect.Array.getLength(o[2])); o[2]=null;
                o[3]=((io.monazite.snakes.Game)o[0]).colors; n[3]=0;
                n[3]=(int)(java.lang.reflect.Array.getLength(o[3])); o[3]=null;
                if ((n[2]==n[3] && o[2]==o[3])) { pc2 = 2346; continue; }
            }
            case 2332: {
                o[2]=((io.monazite.snakes.Game)o[0]).colors; n[2]=0;
                n[2]=(int)(java.lang.reflect.Array.getLength(o[2])); o[2]=null;
                o[2]=new int[(int)n[2]]; n[2]=0;
                ((io.monazite.snakes.Scene)o[13]).previewPathColors=((int[])o[2]);
                // Direct fall-through to 2346
            }
            case 2346: {
                o[2]=((io.monazite.snakes.Scene)o[13]).previewPathColors; n[2]=0;
                n[3]=(int)(-1L); o[3]=null;
                java.util.Arrays.fill(((int[])o[2]), (int)n[3]);
                n[2]=(int)(1090519040L); o[2]=null;
                n[6]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[49])) * (Float.intBitsToFloat((int)n[2]))); o[6]=null;
                n[2]=(int)((int)(Float.intBitsToFloat((int)n[6]))); o[2]=null;
                o[3]=((io.monazite.snakes.Game)o[0]).rules; n[3]=0;
                retO=((java.util.ArrayList)o[3]).iterator();
                o[3]=retO; n[3]=0;
                // Direct fall-through to 2380
            }
            case 2380: {
                retN=(((java.util.Iterator)o[3]).hasNext())?1:0;
                n[4]=(int)(retN); o[4]=null;
                if ((n[4]==0 && o[4]==null)) { pc2 = 2552; continue; }
            }
            case 2392: {
                retO=((java.util.Iterator)o[3]).next();
                o[4]=retO; n[4]=0;
                o[4]=((io.monazite.snakes.Game.Rule)o[4]); n[4]=0;
                n[5]=(((io.monazite.snakes.Game.Rule)o[4]).on)?1:0; o[5]=null;
                if ((n[5]==0 && o[5]==null)) { pc2 = 2538; continue; }
            }
            case 2412: {
                n[5]=(int)(((io.monazite.snakes.Game.Rule)o[4]).point); o[5]=null;
                if (((int)n[5] < 0)) { pc2 = 2538; continue; }
            }
            case 2420: {
                o[5]=((io.monazite.snakes.Game)o[0]).routes; n[5]=0;
                n[6]=(int)(((io.monazite.snakes.Game.Rule)o[4]).point); o[6]=null;
                o[5]=((Object[])o[5])[(int)n[6]]; n[5]=0;
                n[6]=(int)(java.lang.reflect.Array.getLength(o[5])); o[6]=null;
                n[7]=(int)(((io.monazite.snakes.Game.Rule)o[4]).progress); o[7]=null;
                n[6]=(int)(((int)n[6]) - ((int)n[7])); o[6]=null;
                n[7]=(int)(java.lang.reflect.Array.getLength(o[5])); o[7]=null;
                n[14]=(int)(1L); o[14]=null;
                if (((int)n[7] <= (int)n[14])) { pc2 = 2532; continue; }
            }
            case 2448: {
                n[7]=(int)(((io.monazite.snakes.Game.Rule)o[4]).progress); o[7]=null;
                // Direct fall-through to 2452
            }
            case 2452: {
                n[14]=(int)(java.lang.reflect.Array.getLength(o[5])); o[14]=null;
                if (((int)n[7] >= (int)n[14])) { pc2 = 2532; continue; }
            }
            case 2458: {
                n[14]=(int)((o[5] instanceof float[]?Float.floatToRawIntBits(((float[])o[5])[(int)n[7]]):((int[])o[5])[(int)n[7]])); o[14]=null;
                if (((int)n[14] < 0)) { pc2 = 2510; continue; }
            }
            case 2466: {
                o[19]=o[3]; n[19]=0;
                o[3]=((io.monazite.snakes.Scene)o[13]).previewPathColors; n[3]=0;
                n[3]=(int)(java.lang.reflect.Array.getLength(o[3])); o[3]=null;
                if (((int)n[14] >= (int)n[3])) { pc2 = 2514; continue; }
            }
            case 2480: {
                o[3]=((io.monazite.snakes.Scene)o[13]).previewPathColors; n[3]=0;
                o[20]=o[5]; n[20]=0;
                n[5]=(int)(((io.monazite.snakes.Game.Rule)o[4]).progress); o[5]=null;
                n[5]=(int)(((int)n[7]) - ((int)n[5])); o[5]=null;
                retN=io.monazite.snakes.PathLight.color((int)n[6], (int)n[5], (int)n[2]);
                n[5]=(int)(retN); o[5]=null;
                if(o[3] instanceof float[])((float[])o[3])[(int)n[14]]=Float.intBitsToFloat((int)n[5]); else ((int[])o[3])[(int)n[14]]=(int)n[5];
                pc2=2518; continue;
            }
            case 2510: {
                o[19]=o[3]; n[19]=0;
                // Direct fall-through to 2514
            }
            case 2514: {
                o[20]=o[5]; n[20]=0;
                // Direct fall-through to 2518
            }
            case 2518: {
                n[7]=(int)(((int)n[7]) + (1)); o[7]=null;
                o[3]=o[19]; n[3]=0;
                o[5]=o[20]; n[5]=0;
                pc2=2452; continue;
            }
            case 2532: {
                o[19]=o[3]; n[19]=0;
                pc2=2542; continue;
            }
            case 2538: {
                o[19]=o[3]; n[19]=0;
                // Direct fall-through to 2542
            }
            case 2542: {
                o[3]=o[19]; n[3]=0;
                n[14]=(int)(9L); o[14]=null;
                pc2=2380; continue;
            }
            case 2552: {
                if ((n[36]==0 && o[36]==null)) { pc2 = 2588; continue; }
            }
            case 2556: {
                n[2]=(((io.monazite.snakes.Scene)o[13]).nativeFaceWorld)?1:0; o[2]=null;
                pc2=(n[2]==0 && o[2]==null)?2588:2564; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexrender_5(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 2560 && pc2 < 3072) {
            switch(pc2) {
            case 2564: {
                retO=((io.monazite.snakes.OriginalLiveOpeningBody)o[36]).pose();
                o[2]=retO; n[2]=0;
                n[2]=(int)(((io.monazite.snakes.OriginalLiveOpeningBody.Point)o[2]).y); o[2]=null;
                if (((int)n[2] >= 0)) { pc2 = 2584; continue; }
            }
            case 2580: {
                n[14]=(int)(0L); o[14]=null;
                pc2=2620; continue;
            }
            case 2584: {
                n[14]=(int)(1L); o[14]=null;
                pc2=2620; continue;
            }
            case 2588: {
                o[2]=((io.monazite.snakes.Scene)o[13]).original; n[2]=0;
                if ((n[2]==0 && o[2]==null)) { pc2 = 2614; continue; }
            }
            case 2596: {
                n[2]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[2]=null;
                if ((!(n[2]==0 && o[2]==null))) { pc2 = 2614; continue; }
            }
            case 2604: {
                retN=io.monazite.snakes.TerrainChart.visibleFace(((io.monazite.snakes.Game)o[68]));
                n[2]=(int)(retN); o[2]=null;
                pc2=2618; continue;
            }
            case 2614: {
                n[2]=(int)(((io.monazite.snakes.Scene)o[13]).activeFace); o[2]=null;
                // Direct fall-through to 2618
            }
            case 2618: {
                n[14]=(int)(n[2]); o[14]=null;
                // Direct fall-through to 2620
            }
            case 2620: {
                if ((n[1]==0 && o[1]==null)) { pc2 = 2638; continue; }
            }
            case 2624: {
                n[1]=(int)(((io.monazite.snakes.Game)o[0]).n); o[1]=null;
                retN=Float.floatToRawIntBits(io.monazite.snakes.SisPresentationMath.playFadeRadius((int)n[1], (int)n[15]));
                n[1]=(int)(retN); o[1]=null;
                pc2=2640; continue;
            }
            case 2638: {
                n[1]=(int)(0L); o[1]=null;
                // Direct fall-through to 2640
            }
            case 2640: {
                ((io.monazite.snakes.Scene)o[13]).terrainFadeRadius=Float.intBitsToFloat((int)n[1]);
                ((io.monazite.snakes.Scene)o[13]).terrainFadeRow=Float.intBitsToFloat((int)n[10]);
                prepareHorizon();
                nativeGroundRange= !selectionPreview && host.sceneScreen()==Main.PLAY && !((Game)o[0]).training &&
                        !((Game)o[0]).ending && sisRange.prepare(original,(Game)o[0],(int)n[12],(int)n[11],
                        Float.intBitsToFloat((int)n[35]),Float.intBitsToFloat((int)n[33]),vp);
                actorHorizon=useHorizon;
                if(nativeGroundRange)useHorizon=false;
                inGroundCell=false;
                sisRange.triN=0; sisRange.secondLine=false;
                o[1]=((io.monazite.snakes.Scene)o[13]).host; n[1]=0;
                n[1]=(int)(((io.monazite.snakes.Main)o[1]).sceneScreen()); o[1]=null;
                n[2]=(int)(1L); o[2]=null;
                if ((!(n[1]==n[2] && o[1]==o[2]))) { pc2 = 2746; continue; }
            }
            case 2662: {
                if ((!(n[37]==0 && o[37]==null))) { pc2 = 2746; continue; }
            }
            case 2666: {
                n[1]=(((io.monazite.snakes.Game)o[0]).done)?1:0; o[1]=null;
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 2746; continue; }
            }
            case 2674: {
                n[1]=(((io.monazite.snakes.Game)o[0]).over)?1:0; o[1]=null;
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 2746; continue; }
            }
            case 2682: {
                retN=(((io.monazite.snakes.Game)o[68]).dying())?1:0;
                n[1]=(int)(retN); o[1]=null;
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 2746; continue; }
            }
            case 2694: {
                n[1]=(((io.monazite.snakes.Game)o[0]).training)?1:0; o[1]=null;
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 2746; continue; }
            }
            case 2702: {
                n[1]=(((io.monazite.snakes.Game)o[0]).wait)?1:0; o[1]=null;
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 2746; continue; }
            }
            case 2710: {
                o[1]=((io.monazite.snakes.Game)o[0]).respawn; n[1]=0;
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 2746; continue; }
            }
            case 2718: {
                o[1]=((io.monazite.snakes.Scene)o[13]).original; n[1]=0;
                if ((n[1]==0 && o[1]==null)) { pc2 = 2746; continue; }
            }
            case 2726: {
                o[1]=((io.monazite.snakes.Scene)o[13]).original; n[1]=0;
                retN=(((io.monazite.snakes.RuntimeCamera)o[1]).opening())?1:0;
                n[1]=(int)(retN); o[1]=null;
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 2746; continue; }
            }
            case 2742: {
                n[1]=(int)(1L); o[1]=null;
                pc2=2748; continue;
            }
            case 2746: {
                n[1]=(int)(0L); o[1]=null;
                // Direct fall-through to 2748
            }
            case 2748: {
                ((io.monazite.snakes.Scene)o[13]).cacheOrdinaryFloor=n[1]!=0;
                n[7]=(int)(0L); o[7]=null;
                // Direct fall-through to 2754
            }
            case 2754: {
                n[1]=(((io.monazite.snakes.Game)o[0]).doubleSided)?1:0; o[1]=null;
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 2782; continue; }
            }
            case 2762: {
                n[1]=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[0]).flip); o[1]=null;
                n[2]=(int)(0L); o[2]=null;
                n[1]=(int)((Float.intBitsToFloat((int)n[1])>Float.intBitsToFloat((int)n[2])?1:(Float.intBitsToFloat((int)n[1])==Float.intBitsToFloat((int)n[2])?0:-1))); o[1]=null;
                if (((int)n[1] <= 0)) { pc2 = 2778; continue; }
            }
            case 2776: {
                pc2=2782; continue;
            }
            case 2778: {
                n[1]=(int)(1L); o[1]=null;
                pc2=2784; continue;
            }
            case 2782: {
                n[1]=(int)(2L); o[1]=null;
                // Direct fall-through to 2784
            }
            case 2784: {
                if (((int)n[7] >= (int)n[1])) { pc2 = 6970; continue; }
            }
            case 2788: {
                if ((!(n[7]==0 && o[7]==null))) { pc2 = 2796; continue; }
            }
            case 2792: {
                n[6]=(int)(n[14]); o[6]=null;
                pc2=2802; continue;
            }
            case 2796: {
                n[1]=(int)((1) - ((int)n[14])); o[1]=null;
                n[6]=(int)(n[1]); o[6]=null;
                // Direct fall-through to 2802
            }
            case 2802: {
                ((io.monazite.snakes.Scene)o[13]).drawFace=(int)n[6];
                n[5]=(int)(n[37]); o[5]=null;
                ((io.monazite.snakes.Scene)o[13]).terrainWire=n[5]!=0;
                o[1]=((io.monazite.snakes.Scene)o[13]).original; n[1]=0;
                if ((n[1]==0 && o[1]==null)) { pc2 = 2826; continue; }
            }
            case 2822: {
                n[1]=(int)(1L); o[1]=null;
                pc2=2828; continue;
            }
            case 2826: {
                n[1]=(int)(0L); o[1]=null;
                // Direct fall-through to 2828
            }
            case 2828: {
                retN=(io.monazite.snakes.TerrainChart.paintsTerrainLayer((int)n[7], n[1]!=0))?1:0;
                n[1]=(int)(retN); o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 4324; continue; }
            }
            case 2840: {
                o[1]=((io.monazite.snakes.Scene)o[13]).original; n[1]=0;
                if ((n[1]==0 && o[1]==null)) { pc2 = 2852; continue; }
            }
            case 2848: {
                n[1]=(int)(1L); o[1]=null;
                pc2=2854; continue;
            }
            case 2852: {
                n[1]=(int)(0L); o[1]=null;
                // Direct fall-through to 2854
            }
            case 2854: {
                ((io.monazite.snakes.Scene)o[13]).nativeTerrainPass=n[1]!=0;
                n[1]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 2870; continue; }
            }
            case 2866: {
                n[1]=(int)(-((int)n[11])); o[1]=null;
                pc2=2872; continue;
            }
            case 2870: {
                n[1]=(int)(nativeGroundRange ? sisRange.minZ : useHorizon ? -horizon.extent : -(int)n[15]); o[1]=null;
                // Direct fall-through to 2872
            }
            case 2872: {
                n[4]=(int)(n[1]); o[4]=null;
                // Direct fall-through to 2874
            }
            case 2874: {
                n[1]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 2894; continue; }
            }
            case 2882: {
                n[1]=(int)(((io.monazite.snakes.Game)o[0]).n); o[1]=null;
                n[2]=(int)(1L); o[2]=null;
                n[1]=(int)(((int)n[1]) - ((int)n[2])); o[1]=null;
                n[1]=(int)(((int)n[1]) - ((int)n[11])); o[1]=null;
                pc2=2896; continue;
            }
            case 2894: {
                n[1]=(int)(nativeGroundRange ? sisRange.maxZ : useHorizon ? horizon.extent : n[15]); o[1]=null;
                // Direct fall-through to 2896
            }
            case 2896: {
                if (((int)n[4] > (int)n[1])) { pc2 = 4278; continue; }
            }
            case 2900: {
                n[1]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 2912; continue; }
            }
            case 2908: {
                n[1]=(int)(-((int)n[12])); o[1]=null;
                pc2=2914; continue;
            }
            case 2912: {
                if (useHorizon) {
                    Game board=(Game)o[0];
                    int row=(int)n[11], dz=(int)n[4];
                    float shift=board.gridRowOffset(row+dz)-board.gridRowOffset(row)
                            -Float.intBitsToFloat((int)n[35]);
                    horizon.span(dz,shift,Float.intBitsToFloat((int)n[33]));
                }
                n[1]=(int)(nativeGroundRange ? sisRange.first((int)n[4]) : useHorizon ? horizon.first : -(int)n[15]); o[1]=null;
                // Direct fall-through to 2914
            }
            case 2914: {
                n[3]=(int)(n[1]); o[3]=null;
                // Direct fall-through to 2916
            }
            case 2916: {
                n[1]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 2936; continue; }
            }
            case 2924: {
                n[1]=(int)(((io.monazite.snakes.Game)o[0]).n); o[1]=null;
                n[2]=(int)(1L); o[2]=null;
                n[1]=(int)(((int)n[1]) - ((int)n[2])); o[1]=null;
                n[1]=(int)(((int)n[1]) - ((int)n[12])); o[1]=null;
                pc2=2938; continue;
            }
            case 2936: {
                n[1]=(int)(nativeGroundRange ? sisRange.last((int)n[4]) : useHorizon ? horizon.last : n[15]); o[1]=null;
                // Direct fall-through to 2938
            }
            case 2938: {
                if (((int)n[3] > (int)n[1])) { pc2 = 4220; continue; }
            }
            case 2942: {
                n[1]=(((io.monazite.snakes.Game)o[0]).training)?1:0; o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 3010; continue; }
            }
            case 2950: {
                n[1]=(int)(-((int)n[15])); o[1]=null;
                if ((n[3]==n[1] && o[3]==o[1])) { pc2 = 2960; continue; }
            }
            case 2956: {
                if ((!(n[4]==n[1] && o[4]==o[1]))) { pc2 = 3010; continue; }
            }
            case 2960: {
                n[21]=(int)(n[3]); o[21]=null;
                n[20]=(int)(n[4]); o[20]=null;
                n[19]=(int)(n[5]); o[19]=null;
                n[27]=(int)(n[7]); o[27]=null;
                n[22]=(int)(n[10]); o[22]=null;
                n[23]=(int)(n[11]); o[23]=null;
                n[36]=(int)(n[12]); o[36]=null;
                n[39]=(int)(n[14]); o[39]=null;
                n[12]=(int)(n[32]); o[12]=null;
                n[40]=(int)(n[49]); o[40]=null;
                n[63]=(int)(n[51]); o[63]=null;
                n[10]=(int)(n[6]); o[10]=null;
                pc2=4170; continue;
            }
            case 3010: {
                retN=(((io.monazite.snakes.Scene)o[67]).boundedBoard())?1:0;
                n[1]=(int)(retN); o[1]=null;
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 3038; continue; }
            }
            case 3022: {
                o[1]=((io.monazite.snakes.Scene)o[13]).curve; n[1]=0;
                retN=(((io.monazite.snakes.BoardGeometry.Curve)o[1]).curved())?1:0;
                n[1]=(int)(retN); o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 3104; continue; }
            }
            case 3038: {
                n[1]=(int)(((int)n[12]) + ((int)n[3])); o[1]=null;
                if (((int)n[1] < 0)) { pc2 = 4124; continue; }
            }
            case 3046: {
                n[2]=(int)(((io.monazite.snakes.Game)o[0]).n); o[2]=null;
                if (((int)n[1] < (int)n[2])) { pc2 = 3104; continue; }
            }
            case 3054: {
                n[21]=(int)(n[3]); o[21]=null;
                n[20]=(int)(n[4]); o[20]=null;
                n[19]=(int)(n[5]); o[19]=null;
                n[27]=(int)(n[7]); o[27]=null;
                n[22]=(int)(n[10]); o[22]=null;
                n[23]=(int)(n[11]); o[23]=null;
                n[36]=(int)(n[12]); o[36]=null;
                n[39]=(int)(n[14]); o[39]=null;
                n[12]=(int)(n[32]); o[12]=null;
                n[40]=(int)(n[49]); o[40]=null;
                n[63]=(int)(n[51]); o[63]=null;
                n[10]=(int)(n[6]); o[10]=null;
                pc2=4170; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexrender_6(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 3072 && pc2 < 3584) {
            switch(pc2) {
            case 3104: {
                retN=(((io.monazite.snakes.Scene)o[67]).boundedBoard())?1:0;
                n[1]=(int)(retN); o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 3182; continue; }
            }
            case 3116: {
                n[1]=(int)(((int)n[11]) + ((int)n[4])); o[1]=null;
                if (((int)n[1] < 0)) { pc2 = 3132; continue; }
            }
            case 3124: {
                n[2]=(int)(((io.monazite.snakes.Game)o[0]).n); o[2]=null;
                if (((int)n[1] < (int)n[2])) { pc2 = 3182; continue; }
            }
            case 3132: {
                n[21]=(int)(n[3]); o[21]=null;
                n[20]=(int)(n[4]); o[20]=null;
                n[19]=(int)(n[5]); o[19]=null;
                n[27]=(int)(n[7]); o[27]=null;
                n[22]=(int)(n[10]); o[22]=null;
                n[23]=(int)(n[11]); o[23]=null;
                n[36]=(int)(n[12]); o[36]=null;
                n[39]=(int)(n[14]); o[39]=null;
                n[12]=(int)(n[32]); o[12]=null;
                n[40]=(int)(n[49]); o[40]=null;
                n[63]=(int)(n[51]); o[63]=null;
                n[10]=(int)(n[6]); o[10]=null;
                pc2=4170; continue;
            }
            case 3182: {
                // Only the map lookup wraps. Keep the unwrapped tile position for
                // projection, including copies beyond half a board at the horizon.
                if (useHorizon) { pc2=3396; continue; }
                o[1]=((io.monazite.snakes.Scene)o[13]).original; n[1]=0;
                if ((n[1]==0 && o[1]==null)) { pc2 = 3314; continue; }
            }
            case 3190: {
                o[1]=((io.monazite.snakes.Scene)o[13]).original; n[1]=0;
                o[1]=((io.monazite.snakes.RuntimeCamera)o[1]).terrain; n[1]=0;
                n[1]=(int)(((io.monazite.snakes.OriginalCameraTarget.Terrain)o[1]).mode); o[1]=null;
                n[2]=(int)(2L); o[2]=null;
                if ((!(n[1]==n[2] && o[1]==o[2]))) { pc2 = 3314; continue; }
            }
            case 3208: {
                n[1]=(int)(((io.monazite.snakes.Game)o[0]).n); o[1]=null;
                n[1]=(int)(((int)n[1]) / ((int)n[2])); o[1]=null;
                n[1]=(int)(-((int)n[1])); o[1]=null;
                if (((int)n[3] < (int)n[1])) { pc2 = 3264; continue; }
            }
            case 3220: {
                n[1]=(int)(((io.monazite.snakes.Game)o[0]).n); o[1]=null;
                n[19]=(int)(1L); o[19]=null;
                n[1]=(int)(((int)n[1]) + (-1)); o[1]=null;
                n[1]=(int)(((int)n[1]) / ((int)n[2])); o[1]=null;
                if (((int)n[3] > (int)n[1])) { pc2 = 3264; continue; }
            }
            case 3238: {
                n[1]=(int)(((io.monazite.snakes.Game)o[0]).n); o[1]=null;
                n[1]=(int)(((int)n[1]) / ((int)n[2])); o[1]=null;
                n[1]=(int)(-((int)n[1])); o[1]=null;
                if (((int)n[4] < (int)n[1])) { pc2 = 3264; continue; }
            }
            case 3250: {
                n[1]=(int)(((io.monazite.snakes.Game)o[0]).n); o[1]=null;
                n[1]=(int)(((int)n[1]) + (-1)); o[1]=null;
                n[1]=(int)(((int)n[1]) / ((int)n[2])); o[1]=null;
                if (((int)n[4] <= (int)n[1])) { pc2 = 3314; continue; }
            }
            case 3264: {
                n[21]=(int)(n[3]); o[21]=null;
                n[20]=(int)(n[4]); o[20]=null;
                n[19]=(int)(n[5]); o[19]=null;
                n[27]=(int)(n[7]); o[27]=null;
                n[22]=(int)(n[10]); o[22]=null;
                n[23]=(int)(n[11]); o[23]=null;
                n[36]=(int)(n[12]); o[36]=null;
                n[39]=(int)(n[14]); o[39]=null;
                n[12]=(int)(n[32]); o[12]=null;
                n[40]=(int)(n[49]); o[40]=null;
                n[63]=(int)(n[51]); o[63]=null;
                n[10]=(int)(n[6]); o[10]=null;
                pc2=4170; continue;
            }
            case 3314: {
                retN=(((io.monazite.snakes.Game)o[68]).edgeMode())?1:0;
                n[1]=(int)(retN); o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 3396; continue; }
            }
            case 3326: {
                n[1]=(int)(((int)n[12]) + ((int)n[3])); o[1]=null;
                n[2]=(int)(((int)n[11]) + ((int)n[4])); o[2]=null;
                retN=(io.monazite.snakes.Scene.edgeMapCellExists(((io.monazite.snakes.Game)o[0]), (int)n[1], (int)n[2]))?1:0;
                n[1]=(int)(retN); o[1]=null;
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 3396; continue; }
            }
            case 3346: {
                n[21]=(int)(n[3]); o[21]=null;
                n[20]=(int)(n[4]); o[20]=null;
                n[19]=(int)(n[5]); o[19]=null;
                n[27]=(int)(n[7]); o[27]=null;
                n[22]=(int)(n[10]); o[22]=null;
                n[23]=(int)(n[11]); o[23]=null;
                n[36]=(int)(n[12]); o[36]=null;
                n[39]=(int)(n[14]); o[39]=null;
                n[12]=(int)(n[32]); o[12]=null;
                n[40]=(int)(n[49]); o[40]=null;
                n[63]=(int)(n[51]); o[63]=null;
                n[10]=(int)(n[6]); o[10]=null;
                pc2=4170; continue;
            }
            case 3396: {
                n[1]=(int)(((int)n[12]) + ((int)n[3])); o[1]=null;
                n[2]=(int)(((int)n[11]) + ((int)n[4])); o[2]=null;
                retN=((io.monazite.snakes.Game)o[0]).idx((int)n[1], (int)n[2], (int)n[6]);
                n[1]=(int)(retN); o[1]=null;
                n[19]=(int)(n[7]); o[19]=null;
                o[7]=((io.monazite.snakes.Scene)o[13]).original; n[7]=0;
                if (!useHorizon && (!(n[7]==0 && o[7]==null))) { pc2 = 3452; continue; }
            }
            case 3424: {
                n[7]=Float.floatToRawIntBits((float)((int)n[3])); o[7]=null;
                n[7]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[7])) - (Float.intBitsToFloat((int)n[35]))); o[7]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[0]).gridRowOffset((int)n[2]));
                n[2]=(int)(retN); o[2]=null;
                n[7]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[7])) + (Float.intBitsToFloat((int)n[2]))); o[7]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[0]).gridRowOffset((int)n[11]));
                n[2]=(int)(retN); o[2]=null;
                n[7]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[7])) - (Float.intBitsToFloat((int)n[2]))); o[7]=null;
                pc2=3466; continue;
            }
            case 3452: {
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).renderDx(((io.monazite.snakes.Game)o[0]), (int)n[1], (int)n[8]));
                n[2]=(int)(retN); o[2]=null;
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) - (Float.intBitsToFloat((int)n[35]))); o[2]=null;
                n[7]=(int)(n[2]); o[7]=null;
                // Direct fall-through to 3466
            }
            case 3466: {
                o[2]=((io.monazite.snakes.Scene)o[13]).original; n[2]=0;
                if (!useHorizon && (!(n[2]==0 && o[2]==null))) { pc2 = 3480; continue; }
            }
            case 3474: {
                n[2]=Float.floatToRawIntBits((float)((int)n[4])); o[2]=null;
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) * (Float.intBitsToFloat((int)n[10]))); o[2]=null;
                pc2=3488; continue;
            }
            case 3480: {
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).renderDz(((io.monazite.snakes.Game)o[0]), (int)n[1], (int)n[8]));
                n[2]=(int)(retN); o[2]=null;
                // Direct fall-through to 3488
            }
            case 3488: {
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) - (Float.intBitsToFloat((int)n[33]))); o[2]=null;
                n[20]=(int)(n[4]); o[20]=null;
                retN=((io.monazite.snakes.Game)o[0]).tile((int)n[1]);
                n[4]=(int)(retN); o[4]=null;
                if ((n[17]==0 && o[17]==null)) { pc2 = 3526; continue; }
            }
            case 3508: {
                n[21]=(int)(n[3]); o[21]=null;
                o[3]=((io.monazite.snakes.Scene)o[13]).previewWhite; n[3]=0;
                retN=((io.monazite.snakes.PreviewWhiteChannels)o[3]).floorColor((int)n[1]);
                n[3]=(int)(retN); o[3]=null;
                pc2=3552; continue;
            }
            case 3526: {
                n[21]=(int)(n[3]); o[21]=null;
                if ((!(n[9]==0 && o[9]==null))) { pc2 = 3544; continue; }
            }
            case 3534: {
                o[3]=((io.monazite.snakes.Scene)o[13]).previewPathColors; n[3]=0;
                n[3]=(int)((o[3] instanceof float[]?Float.floatToRawIntBits(((float[])o[3])[(int)n[1]]):((int[])o[3])[(int)n[1]])); o[3]=null;
                pc2=3552; continue;
            }
            case 3544: {
                retN=((io.monazite.snakes.Game)o[0]).nativeRouteFloorColor((int)n[1]);
                n[3]=(int)(retN); o[3]=null;
                // Direct fall-through to 3552
            }
            case 3552: {
                if (((int)n[3] >= 0)) { pc2 = 3570; continue; }
            }
            case 3556: {
                n[22]=(int)(n[10]); o[22]=null;
                o[10]=((io.monazite.snakes.Game)o[0]).colors; n[10]=0;
                n[10]=(int)((o[10] instanceof float[]?Float.floatToRawIntBits(((float[])o[10])[(int)n[1]]):((int[])o[10])[(int)n[1]])); o[10]=null;
                pc2=3576; continue;
            }
            case 3570: {
                n[22]=(int)(n[10]); o[22]=null;
                n[10]=(int)(n[3]); o[10]=null;
                // Direct fall-through to 3576
            }
            case 3576: {
                n[23]=(int)(n[11]); o[23]=null;
                o[11]=((io.monazite.snakes.Scene)o[13]).host; n[11]=0;
                n[11]=(int)(((io.monazite.snakes.Main)o[11]).sceneScreen()); o[11]=null;
                n[36]=(int)(n[12]); o[36]=null;
                n[12]=(int)(1L); o[12]=null;
                pc2=(!(n[11]==n[12] && o[11]==o[12]))?3610:3598; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexrender_7(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 3584 && pc2 < 4096) {
            switch(pc2) {
            case 3598: {
                if ((!(n[5]==0 && o[5]==null))) { pc2 = 3610; continue; }
            }
            case 3602: {
                if (!localTile((Game)o[0],(int)n[21],(int)n[20])) { pc2=3610; continue; }
                retN=io.monazite.snakes.SisEffects.tint(((io.monazite.snakes.Game)o[0]), (int)n[1], (int)n[10], (int)n[3]);
                n[10]=(int)(retN); o[10]=null;
                // Direct fall-through to 3610
            }
            case 3610: {
                retN=(io.monazite.snakes.OriginalFloorSurface.paintsTerrain(((io.monazite.snakes.Game)o[0]), (int)n[1]))?1:0;
                n[11]=(int)(retN); o[11]=null;
                if ((!(n[11]==0 && o[11]==null))) { pc2 = 3686; continue; }
            }
            case 3622: {
                pc2=3656; continue;
            }
            case 3656: {
                n[10]=(int)(n[6]); o[10]=null;
                n[39]=(int)(n[14]); o[39]=null;
                n[27]=(int)(n[19]); o[27]=null;
                n[12]=(int)(n[32]); o[12]=null;
                n[40]=(int)(n[49]); o[40]=null;
                n[63]=(int)(n[51]); o[63]=null;
                n[19]=(int)(n[5]); o[19]=null;
                pc2=4170; continue;
            }
            case 3686: {
                o[11]=((io.monazite.snakes.Scene)o[13]).original; n[11]=0;
                if ((n[11]==0 && o[11]==null)) { pc2 = 3704; continue; }
            }
            case 3694: {
                o[11]=((io.monazite.snakes.Scene)o[13]).original; n[11]=0;
                ((io.monazite.snakes.RuntimeCamera)o[11]).beginCell(Float.intBitsToFloat((int)n[7]), Float.intBitsToFloat((int)n[2]));
                // Direct fall-through to 3704
            }
            case 3704: {
                inGroundCell=nativeGroundRange; emissiveGround=false;
                if (!terrainWire && !selectionPreview && host.sceneScreen()==Main.PLAY
                        && localTile((Game)o[0],(int)n[21],(int)n[20]))
                    occupiedRim(Float.intBitsToFloat((int)n[7]), Float.intBitsToFloat((int)n[2]),
                            n[32]!=0, SisEffects.rim((Game)o[0], (int)n[1]));
                n[11]=(int)(2L); o[11]=null;
                if ((n[4]==n[11] && o[4]==o[11])) { pc2 = 3912; continue; }
            }
            case 3710: {
                n[12]=(int)(3L); o[12]=null;
                if ((!(n[4]==n[12] && o[4]==o[12]))) { pc2 = 3750; continue; }
            }
            case 3716: {
                n[11]=(int)(n[1]); o[11]=null;
                n[27]=(int)(n[5]); o[27]=null;
                n[10]=(int)(n[6]); o[10]=null;
                n[39]=(int)(n[14]); o[39]=null;
                n[12]=(int)(n[32]); o[12]=null;
                n[40]=(int)(n[49]); o[40]=null;
                n[63]=(int)(n[51]); o[63]=null;
                n[32]=(int)(n[2]); o[32]=null;
                n[14]=(int)(n[4]); o[14]=null;
                pc2=3942; continue;
            }
            case 3750: {
                retN=(io.monazite.snakes.OriginalFloorSurface.ordinaryTile((int)n[4]))?1:0;
                n[12]=(int)(retN); o[12]=null;
                if ((n[12]==0 && o[12]==null)) { pc2 = 3770; continue; }
            }
            case 3762: {
                if ((n[9]==0 && o[9]==null)) { pc2 = 3786; continue; }
            }
            case 3766: {
                if (((int)n[3] < 0)) { pc2 = 3786; continue; }
            }
            case 3770: {
                retN=(io.monazite.snakes.OriginalFloorSurface.authoredRouteTile((int)n[4]))?1:0;
                n[12]=(int)(retN); o[12]=null;
                if ((n[12]==0 && o[12]==null)) { pc2 = 3834; continue; }
            }
            case 3782: {
                if (((int)n[3] >= 0)) { pc2 = 3834; continue; }
            }
            case 3786: {
                n[12]=(int)(n[32]); o[12]=null;
                ((io.monazite.snakes.Scene)o[13]).ordinaryTerrainFloor(Float.intBitsToFloat((int)n[7]), Float.intBitsToFloat((int)n[2]), (int)n[10], n[12]!=0);
                n[11]=(int)(n[1]); o[11]=null;
                n[32]=(int)(n[2]); o[32]=null;
                n[10]=(int)(n[6]); o[10]=null;
                n[42]=(int)(n[7]); o[42]=null;
                n[39]=(int)(n[14]); o[39]=null;
                n[27]=(int)(n[19]); o[27]=null;
                n[40]=(int)(n[49]); o[40]=null;
                n[63]=(int)(n[51]); o[63]=null;
                n[14]=(int)(n[4]); o[14]=null;
                n[19]=(int)(n[5]); o[19]=null;
                pc2=4012; continue;
            }
            case 3834: {
                n[12]=(int)(n[32]); o[12]=null;
                n[27]=(int)(0L); o[27]=null;
                n[3]=(int)(n[1]); o[3]=null;
                o[1]=o[67]; n[1]=0;
                n[32]=(int)(n[2]); o[32]=null;
                n[2]=(int)(n[7]); o[2]=null;
                n[11]=(int)(n[3]); o[11]=null;
                n[3]=(int)(n[32]); o[3]=null;
                n[39]=(int)(n[14]); o[39]=null;
                n[14]=(int)(n[4]); o[14]=null;
                n[4]=(int)(n[27]); o[4]=null;
                n[27]=(int)(n[5]); o[27]=null;
                n[63]=(int)(n[51]); o[63]=null;
                n[5]=(int)(n[10]); o[5]=null;
                n[10]=(int)(n[6]); o[10]=null;
                n[40]=(int)(n[49]); o[40]=null;
                n[6]=(int)(n[12]); o[6]=null;
                // SIS 379d8..379f0 special floor batch disables RGB444 fog, not clipping.
                emissiveGround=true;
                ((io.monazite.snakes.Scene)o[1]).terrainRing(Float.intBitsToFloat((int)n[2]), Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[4]), (int)n[5], n[6]!=0);
                n[42]=(int)(n[7]); o[42]=null;
                n[66]=(int)(n[27]); o[66]=null;
                n[27]=(int)(n[19]); o[27]=null;
                n[19]=(int)(n[66]); o[19]=null;
                pc2=4012; continue;
            }
            case 3912: {
                n[11]=(int)(n[1]); o[11]=null;
                n[27]=(int)(n[5]); o[27]=null;
                n[10]=(int)(n[6]); o[10]=null;
                n[39]=(int)(n[14]); o[39]=null;
                n[12]=(int)(n[32]); o[12]=null;
                n[40]=(int)(n[49]); o[40]=null;
                n[63]=(int)(n[51]); o[63]=null;
                n[32]=(int)(n[2]); o[32]=null;
                n[14]=(int)(n[4]); o[14]=null;
                // Direct fall-through to 3942
            }
            case 3942: {
                n[1]=(int)(((io.monazite.snakes.Game)o[0]).ticks); o[1]=null;
                retN=io.monazite.snakes.OriginalSpeedTile.pulse((int)n[1]);
                n[1]=(int)(retN); o[1]=null;
                retN=io.monazite.snakes.OriginalSpeedTile.color((int)n[14], (int)n[1]);
                n[5]=(int)(retN); o[5]=null;
                retN=io.monazite.snakes.OriginalSpeedTile.scale((int)n[1]);
                n[41]=(int)(retN); o[41]=null;
                n[4]=(int)(0L); o[4]=null;
                o[1]=o[67]; n[1]=0;
                n[2]=(int)(n[7]); o[2]=null;
                n[3]=(int)(n[32]); o[3]=null;
                n[6]=(int)(n[12]); o[6]=null;
                n[42]=(int)(n[7]); o[42]=null;
                n[66]=(int)(n[27]); o[66]=null;
                n[27]=(int)(n[19]); o[27]=null;
                n[19]=(int)(n[66]); o[19]=null;
                n[7]=(int)(n[41]); o[7]=null;
                // SIS 379d8..379f0 special floor batch disables RGB444 fog, not clipping.
                emissiveGround=true;
                ((io.monazite.snakes.Scene)o[1]).terrainRing(Float.intBitsToFloat((int)n[2]), Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[4]), (int)n[5], n[6]!=0, (int)n[7]);
                // Direct fall-through to 4012
            }
            case 4012: {
                if ((n[14]==0 && o[14]==null)) { pc2 = 4022; continue; }
            }
            case 4016: {
                n[1]=(int)(1L); o[1]=null;
                if ((!(n[14]==n[1] && o[14]==o[1]))) { pc2 = 4104; continue; }
            }
            case 4022: {
                retN=(((io.monazite.snakes.Game)o[0]).solid((int)n[11]))?1:0;
                n[6]=(int)(retN); o[6]=null;
                n[4]=(int)(12189837L); o[4]=null;
                o[1]=o[67]; n[1]=0;
                n[2]=(int)(n[42]); o[2]=null;
                n[3]=(int)(n[32]); o[3]=null;
                n[5]=(int)(n[12]); o[5]=null;
                emissiveGround=false;
                ((io.monazite.snakes.Scene)o[1]).terrainWall(Float.intBitsToFloat((int)n[2]), Float.intBitsToFloat((int)n[3]), (int)n[4], n[5]!=0, n[6]!=0);
                pc2=4104; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexrender_8(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 4096 && pc2 < 4608) {
            switch(pc2) {
            case 4104: {
                o[1]=((io.monazite.snakes.Scene)o[13]).original; n[1]=0;
                if ((n[1]==0 && o[1]==null)) { pc2 = 4170; continue; }
            }
            case 4112: {
                o[1]=((io.monazite.snakes.Scene)o[13]).original; n[1]=0;
                ((io.monazite.snakes.RuntimeCamera)o[1]).endCell();
                inGroundCell=false; emissiveGround=false;
                pc2=4170; continue;
            }
            case 4124: {
                n[21]=(int)(n[3]); o[21]=null;
                n[20]=(int)(n[4]); o[20]=null;
                n[19]=(int)(n[5]); o[19]=null;
                n[27]=(int)(n[7]); o[27]=null;
                n[22]=(int)(n[10]); o[22]=null;
                n[23]=(int)(n[11]); o[23]=null;
                n[36]=(int)(n[12]); o[36]=null;
                n[39]=(int)(n[14]); o[39]=null;
                n[12]=(int)(n[32]); o[12]=null;
                n[40]=(int)(n[49]); o[40]=null;
                n[63]=(int)(n[51]); o[63]=null;
                n[10]=(int)(n[6]); o[10]=null;
                // Direct fall-through to 4170
            }
            case 4170: {
                n[3]=(int)(((int)n[21]) + (1)); o[3]=null;
                n[6]=(int)(n[10]); o[6]=null;
                n[32]=(int)(n[12]); o[32]=null;
                n[5]=(int)(n[19]); o[5]=null;
                n[4]=(int)(n[20]); o[4]=null;
                n[10]=(int)(n[22]); o[10]=null;
                n[11]=(int)(n[23]); o[11]=null;
                n[7]=(int)(n[27]); o[7]=null;
                n[12]=(int)(n[36]); o[12]=null;
                n[14]=(int)(n[39]); o[14]=null;
                n[49]=(int)(n[40]); o[49]=null;
                n[51]=(int)(n[63]); o[51]=null;
                pc2=2916; continue;
            }
            case 4220: {
                n[20]=(int)(n[4]); o[20]=null;
                n[19]=(int)(n[5]); o[19]=null;
                n[27]=(int)(n[7]); o[27]=null;
                n[22]=(int)(n[10]); o[22]=null;
                n[23]=(int)(n[11]); o[23]=null;
                n[36]=(int)(n[12]); o[36]=null;
                n[39]=(int)(n[14]); o[39]=null;
                n[12]=(int)(n[32]); o[12]=null;
                n[40]=(int)(n[49]); o[40]=null;
                n[63]=(int)(n[51]); o[63]=null;
                n[10]=(int)(n[6]); o[10]=null;
                n[4]=(int)(((int)n[20]) + (1)); o[4]=null;
                n[10]=(int)(n[22]); o[10]=null;
                n[12]=(int)(n[36]); o[12]=null;
                pc2=2874; continue;
            }
            case 4278: {
                if(nativeGroundRange)
                    continueWrappedFloor((Game)o[0],(int)n[12],(int)n[11],
                            Float.intBitsToFloat((int)n[35]),Float.intBitsToFloat((int)n[33]),(int)n[6]);
                n[19]=(int)(n[5]); o[19]=null;
                n[27]=(int)(n[7]); o[27]=null;
                n[22]=(int)(n[10]); o[22]=null;
                n[23]=(int)(n[11]); o[23]=null;
                n[36]=(int)(n[12]); o[36]=null;
                n[39]=(int)(n[14]); o[39]=null;
                n[12]=(int)(n[32]); o[12]=null;
                n[40]=(int)(n[49]); o[40]=null;
                n[63]=(int)(n[51]); o[63]=null;
                n[10]=(int)(n[6]); o[10]=null;
                n[1]=(int)(0L); o[1]=null;
                ((io.monazite.snakes.Scene)o[13]).nativeTerrainPass=n[1]!=0;
                if(nativeGroundRange)useHorizon=actorHorizon;
                pc2=4364; continue;
            }
            case 4324: {
                n[19]=(int)(n[5]); o[19]=null;
                n[27]=(int)(n[7]); o[27]=null;
                n[22]=(int)(n[10]); o[22]=null;
                n[23]=(int)(n[11]); o[23]=null;
                n[36]=(int)(n[12]); o[36]=null;
                n[39]=(int)(n[14]); o[39]=null;
                n[12]=(int)(n[32]); o[12]=null;
                n[40]=(int)(n[49]); o[40]=null;
                n[63]=(int)(n[51]); o[63]=null;
                n[1]=(int)(0L); o[1]=null;
                n[10]=(int)(n[6]); o[10]=null;
                // Direct fall-through to 4364
            }
            case 4364: {
                // Both terrain exits have saved the outer face loop registers.
                // Skip unrelated colored actors/debris in outline mode, not soft-wall bursts.
                if (terrainWire) {
                    terrainWire = false;
                    Game round = (Game)o[0];
                    if (round.completionActive() || OriginalOpeningMaterial.active(round)) {
                        // n[8] is the same anchor cell the terrain loop uses;
                        // n[39] preserves the active face, not a cell index.
                        outlineWallBursts(round, (int)n[8], Float.intBitsToFloat((int)n[35]),
                                Float.intBitsToFloat((int)n[33]));
                    }
                    n[14]=n[39]; o[14]=null;
                    n[25]=Float.floatToRawIntBits(1f); o[25]=null;
                    pc2=6880; continue;
                }
                ((io.monazite.snakes.Scene)o[13]).terrainWire=n[1]!=0;
                o[1]=((io.monazite.snakes.Game)o[0]).rules; n[1]=0;
                retO=((java.util.ArrayList)o[1]).iterator();
                o[11]=retO; n[11]=0;
                // Direct fall-through to 4380
            }
            case 4380: {
                retN=(((java.util.Iterator)o[11]).hasNext())?1:0;
                n[1]=(int)(retN); o[1]=null;
                n[14]=(int)(1034818683L); o[14]=null;
                n[20]=(int)(1082130432L); o[20]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 5554; continue; }
            }
            case 4402: {
                retO=((java.util.Iterator)o[11]).next();
                o[1]=retO; n[1]=0;
                o[7]=o[1]; n[7]=0;
                o[7]=((io.monazite.snakes.Game.Rule)o[7]); n[7]=0;
                n[1]=(((io.monazite.snakes.Game.Rule)o[7]).on)?1:0; o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 5518; continue; }
            }
            case 4424: {
                n[1]=(int)(((io.monazite.snakes.Game.Rule)o[7]).point); o[1]=null;
                if (((int)n[1] < 0)) { pc2 = 5518; continue; }
            }
            case 4432: {
                n[6]=(int)(((io.monazite.snakes.Game.Rule)o[7]).point); o[6]=null;
                o[1]=((io.monazite.snakes.Game)o[0]).routes; n[1]=0;
                o[5]=((Object[])o[1])[(int)n[6]]; n[5]=0;
                o[1]=((io.monazite.snakes.Scene)o[13]).original; n[1]=0;
                if ((n[1]==0 && o[1]==null)) { pc2 = 4466; continue; }
            }
            case 4452: {
                if ((n[27]==0 && o[27]==null)) { pc2 = 4466; continue; }
            }
            case 4456: {
                n[1]=(int)(java.lang.reflect.Array.getLength(o[5])); o[1]=null;
                n[2]=(int)(1L); o[2]=null;
                if (((int)n[1] <= (int)n[2])) { pc2 = 4466; continue; }
            }
            case 4464: {
                pc2=4380; continue;
            }
            case 4466: {
                n[1]=(int)(((io.monazite.snakes.Game.Rule)o[7]).progress); o[1]=null;
                n[4]=(int)(n[1]); o[4]=null;
                // Direct fall-through to 4472
            }
            case 4472: {
                n[1]=(int)(java.lang.reflect.Array.getLength(o[5])); o[1]=null;
                if (((int)n[4] >= (int)n[1])) { pc2 = 5498; continue; }
            }
            case 4478: {
                n[1]=(int)((o[5] instanceof float[]?Float.floatToRawIntBits(((float[])o[5])[(int)n[4]]):((int[])o[5])[(int)n[4]])); o[1]=null;
                if (((int)n[1] < 0)) { pc2 = 5428; continue; }
            }
            case 4486: {
                n[2]=(int)(((io.monazite.snakes.Game)o[0]).area); o[2]=null;
                n[2]=(int)(((int)n[1]) / ((int)n[2])); o[2]=null;
                if ((n[2]==n[10] && o[2]==o[10])) { pc2 = 4534; continue; }
            }
            case 4498: {
                n[46]=(int)(n[4]); o[46]=null;
                o[43]=o[5]; n[43]=0;
                n[47]=(int)(n[6]); o[47]=null;
                o[14]=o[7]; n[14]=0;
                n[64]=(int)(n[8]); o[64]=null;
                o[45]=o[11]; n[45]=0;
                n[37]=(int)(n[15]); o[37]=null;
                n[18]=(int)(9L); o[18]=null;
                o[11]=o[9]; n[11]=0;
                pc2=5460; continue;
            }
            case 4534: {
                retN=((io.monazite.snakes.Game)o[0]).tile((int)n[1]);
                n[3]=(int)(retN); o[3]=null;
                n[2]=(int)(8L); o[2]=null;
                if ((n[3]==n[2] && o[3]==o[2])) { pc2 = 5394; continue; }
            }
            case 4550: {
                n[2]=(int)(9L); o[2]=null;
                if ((n[3]==n[2] && o[3]==o[2])) { pc2 = 5362; continue; }
            }
            case 4558: {
                if ((!(n[17]==0 && o[17]==null))) { pc2 = 4614; continue; }
            }
            case 4562: {
                n[2]=(int)(((io.monazite.snakes.Game)o[0]).head); o[2]=null;
                if ((!(n[1]==n[2] && o[1]==o[2]))) { pc2 = 4614; continue; }
            }
            case 4570: {
                n[2]=(int)(15L); o[2]=null;
                if ((!(n[3]==n[2] && o[3]==o[2]))) { pc2 = 4614; continue; }
            }
            case 4578: {
                n[46]=(int)(n[4]); o[46]=null;
                o[43]=o[5]; n[43]=0;
                n[47]=(int)(n[6]); o[47]=null;
                o[14]=o[7]; n[14]=0;
                n[64]=(int)(n[8]); o[64]=null;
                o[45]=o[11]; n[45]=0;
                n[37]=(int)(n[15]); o[37]=null;
                n[18]=(int)(9L); o[18]=null;
                o[11]=o[9]; n[11]=0;
                pc2=5460; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexrender_9(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 4608 && pc2 < 5120) {
            switch(pc2) {
            case 4614: {
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).renderDx(((io.monazite.snakes.Game)o[0]), (int)n[1], (int)n[8]));
                n[2]=(int)(retN); o[2]=null;
                n[21]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) - (Float.intBitsToFloat((int)n[35]))); o[21]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).renderDz(((io.monazite.snakes.Game)o[0]), (int)n[1], (int)n[8]));
                n[1]=(int)(retN); o[1]=null;
                n[32]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) - (Float.intBitsToFloat((int)n[33]))); o[32]=null;
                n[1]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[1]=null;
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 4716; continue; }
            }
            case 4646: {
                if (useHorizon) {
                    pc2=placeHorizonItem(n,21,32,((Game)o[0]).n) ? 4716 : 4680;
                    continue;
                }
                retN=Float.floatToRawIntBits(java.lang.Math.abs(Float.intBitsToFloat((int)n[21])));
                n[1]=(int)(retN); o[1]=null;
                n[2]=Float.floatToRawIntBits((float)((int)n[15])); o[2]=null;
                n[1]=(int)((Float.intBitsToFloat((int)n[1])>Float.intBitsToFloat((int)n[2])?1:(Float.intBitsToFloat((int)n[1])==Float.intBitsToFloat((int)n[2])?0:-1))); o[1]=null;
                if (((int)n[1] > 0)) { pc2 = 4680; continue; }
            }
            case 4664: {
                retN=Float.floatToRawIntBits(java.lang.Math.abs(Float.intBitsToFloat((int)n[32])));
                n[1]=(int)(retN); o[1]=null;
                n[1]=(int)((Float.intBitsToFloat((int)n[1])>Float.intBitsToFloat((int)n[2])?1:(Float.intBitsToFloat((int)n[1])==Float.intBitsToFloat((int)n[2])?0:-1))); o[1]=null;
                if (((int)n[1] <= 0)) { pc2 = 4716; continue; }
            }
            case 4680: {
                n[46]=(int)(n[4]); o[46]=null;
                o[43]=o[5]; n[43]=0;
                n[47]=(int)(n[6]); o[47]=null;
                o[14]=o[7]; n[14]=0;
                n[64]=(int)(n[8]); o[64]=null;
                o[45]=o[11]; n[45]=0;
                n[37]=(int)(n[15]); o[37]=null;
                n[18]=(int)(9L); o[18]=null;
                o[11]=o[9]; n[11]=0;
                pc2=5460; continue;
            }
            case 4716: {
                n[1]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[40])) * (Float.intBitsToFloat((int)n[20]))); o[1]=null;
                n[2]=Float.floatToRawIntBits((float)((int)n[6])); o[2]=null;
                n[1]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) + (Float.intBitsToFloat((int)n[2]))); o[1]=null;
                n[1]=Double.doubleToRawLongBits((double)(Float.intBitsToFloat((int)n[1]))); o[1]=null;
                retN=Double.doubleToRawLongBits(java.lang.Math.sin(Double.longBitsToDouble(n[1])));
                n[1]=retN; o[1]=null;
                n[1]=Float.floatToRawIntBits((float)(Double.longBitsToDouble(n[1]))); o[1]=null;
                n[41]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) * (Float.intBitsToFloat((int)n[14]))); o[41]=null;
                n[1]=(int)(java.lang.reflect.Array.getLength(o[5])); o[1]=null;
                n[2]=(int)(1L); o[2]=null;
                if (((int)n[1] <= (int)n[2])) { pc2 = 4966; continue; }
            }
            case 4748: {
                pc2=4766; continue;
            }
            case 4766: {
                n[1]=(int)(((io.monazite.snakes.Game.Rule)o[7]).progress); o[1]=null;
                if ((n[4]==n[1] && o[4]==o[1])) { pc2 = 4830; continue; }
            }
            case 4774: {
                n[1]=(int)(((io.monazite.snakes.Game.Rule)o[7]).progress); o[1]=null;
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 4794; continue; }
            }
            case 4782: {
                n[1]=(int)(java.lang.reflect.Array.getLength(o[5])); o[1]=null;
                n[2]=(int)(1L); o[2]=null;
                n[1]=(int)(((int)n[1]) - ((int)n[2])); o[1]=null;
                if ((!(n[4]==n[1] && o[4]==o[1]))) { pc2 = 4794; continue; }
            }
            case 4792: {
                pc2=4830; continue;
            }
            case 4794: {
                n[46]=(int)(n[4]); o[46]=null;
                o[43]=o[5]; n[43]=0;
                n[47]=(int)(n[6]); o[47]=null;
                o[14]=o[7]; n[14]=0;
                n[64]=(int)(n[8]); o[64]=null;
                o[45]=o[11]; n[45]=0;
                n[37]=(int)(n[15]); o[37]=null;
                n[18]=(int)(9L); o[18]=null;
                o[11]=o[9]; n[11]=0;
                pc2=5460; continue;
            }
            case 4830: {
                if ((!(n[9]==0 && o[9]==null))) { pc2 = 4930; continue; }
            }
            case 4834: {
                n[41]=(int)(3276543L); o[41]=null;
                n[42]=(int)(0L); o[42]=null;
                o[2]="trigger_pickup"; n[2]=0;
                n[43]=(int)(1037503037L); o[43]=null;
                n[44]=(int)(0L); o[44]=null;
                n[45]=(int)(1065353216L); o[45]=null;
                o[1]=o[67]; n[1]=0;
                n[18]=(int)(9L); o[18]=null;
                n[3]=(int)(n[21]); o[3]=null;
                n[46]=(int)(n[4]); o[46]=null;
                n[4]=(int)(n[43]); o[4]=null;
                o[43]=o[5]; n[43]=0;
                n[5]=(int)(n[32]); o[5]=null;
                n[47]=(int)(n[6]); o[47]=null;
                n[6]=(int)(n[44]); o[6]=null;
                o[14]=o[7]; n[14]=0;
                n[7]=(int)(n[45]); o[7]=null;
                n[64]=(int)(n[8]); o[64]=null;
                n[8]=(int)(n[41]); o[8]=null;
                o[45]=o[11]; n[45]=0;
                o[11]=o[9]; n[11]=0;
                n[9]=(int)(n[42]); o[9]=null;
                ((io.monazite.snakes.Scene)o[1]).mesh(((java.lang.String)o[2]), Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[4]), Float.intBitsToFloat((int)n[5]), Float.intBitsToFloat((int)n[6]), Float.intBitsToFloat((int)n[7]), (int)n[8], Float.intBitsToFloat((int)n[9]));
                pc2=4958; continue;
            }
            case 4930: {
                n[46]=(int)(n[4]); o[46]=null;
                o[43]=o[5]; n[43]=0;
                n[47]=(int)(n[6]); o[47]=null;
                o[14]=o[7]; n[14]=0;
                n[64]=(int)(n[8]); o[64]=null;
                o[45]=o[11]; n[45]=0;
                n[18]=(int)(9L); o[18]=null;
                o[11]=o[9]; n[11]=0;
                // Direct fall-through to 4958
            }
            case 4958: {
                n[37]=(int)(n[15]); o[37]=null;
                pc2=5460; continue;
            }
            case 4966: {
                n[46]=(int)(n[4]); o[46]=null;
                o[43]=o[5]; n[43]=0;
                n[47]=(int)(n[6]); o[47]=null;
                o[14]=o[7]; n[14]=0;
                n[64]=(int)(n[8]); o[64]=null;
                o[45]=o[11]; n[45]=0;
                n[18]=(int)(9L); o[18]=null;
                o[11]=o[9]; n[11]=0;
                if ((n[11]==0 && o[11]==null)) { pc2 = 5040; continue; }
            }
            case 4998: {
                if ((n[17]==0 && o[17]==null)) { pc2 = 5020; continue; }
            }
            case 5002: {
                o[1]=((io.monazite.snakes.Scene)o[13]).previewWhite; n[1]=0;
                retN=(((io.monazite.snakes.PreviewWhiteChannels)o[1]).isSwitch(((io.monazite.snakes.Game.Rule)o[14])))?1:0;
                n[1]=(int)(retN); o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 5040; continue; }
            }
            case 5018: {
                pc2=5032; continue;
            }
            case 5020: {
                retN=(((io.monazite.snakes.Game)o[0]).nativeWhiteSwitch(((io.monazite.snakes.Game.Rule)o[14])))?1:0;
                n[1]=(int)(retN); o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 5040; continue; }
            }
            case 5032: {
                n[37]=(int)(n[15]); o[37]=null;
                pc2=5460; continue;
            }
            case 5040: {
                if (!this.selectionPreview && (((Game)o[0]).settlementPickupAge((Game.Rule)o[14])>=0
                        || ((Game)o[0]).settlementTimedPickupScaleQ12((Game.Rule)o[14])==0)) {
                    n[37]=(int)(n[15]); o[37]=null;
                    pc2=5460; continue;
                }
                o[1]=((io.monazite.snakes.Game)o[0]).style; n[1]=0;
                n[9]=(int)((o[1] instanceof float[]?Float.floatToRawIntBits(((float[])o[1])[(int)n[47]]):((int[])o[1])[(int)n[47]])); o[9]=null;
                retN=(io.monazite.snakes.Scene.pickupShadow((int)n[9]))?1:0;
                n[1]=(int)(retN); o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 5110; continue; }
            }
            case 5060: {
                n[6]=(int)(0L); o[6]=null;
                n[7]=(int)(1058642330L); o[7]=null;
                n[4]=(int)(1015222895L); o[4]=null;
                n[5]=(int)(1050924810L); o[5]=null;
                o[1]=o[67]; n[1]=0;
                n[2]=(int)(n[21]); o[2]=null;
                n[8]=(int)(n[3]); o[8]=null;
                n[3]=(int)(n[32]); o[3]=null;
                n[37]=(int)(n[15]); o[37]=null;
                n[15]=(int)(n[8]); o[15]=null;
                n[8]=(int)(n[12]); o[8]=null;
                ((io.monazite.snakes.Scene)o[1]).tile(Float.intBitsToFloat((int)n[2]), Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[4]), Float.intBitsToFloat((int)n[5]), (int)n[6], Float.intBitsToFloat((int)n[7]), n[8]!=0);
                pc2=5116; continue;
            }
            case 5110: {
                n[37]=(int)(n[15]); o[37]=null;
                n[15]=(int)(n[3]); o[15]=null;
                // Direct fall-through to 5116
            }
            case 5116: {
                n[1]=(int)(24L); o[1]=null;
                pc2=((int)n[15] < (int)n[1])?5264:5124; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexrender_10(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 5120 && pc2 < 5632) {
            switch(pc2) {
            case 5124: {
                n[1]=(int)(34L); o[1]=null;
                if (((int)n[15] > (int)n[1])) { pc2 = 5264; continue; }
            }
            case 5132: {
                o[1]=null; n[1]=0;
                o[1]=new java.lang.StringBuilder(); n[1]=0;
                o[2]="letter_"; n[2]=0;
                retO=((java.lang.StringBuilder)o[1]).append(((java.lang.String)o[2]));
                o[1]=retO; n[1]=0;
                n[3]=(int)(((int)n[15]) + (-24)); o[3]=null;
                o[2]="snakesnokia"; n[2]=0;
                retN=((java.lang.String)o[2]).charAt((int)n[3]);
                n[2]=(int)(retN); o[2]=null;
                retO=((java.lang.StringBuilder)o[1]).append((char)n[2]);
                o[1]=retO; n[1]=0;
                retO=((java.lang.StringBuilder)o[1]).toString();
                o[2]=retO; n[2]=0;
                n[1]=(int)(1059481190L); o[1]=null;
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[41])) + (Float.intBitsToFloat((int)n[1]))); o[4]=null;
                n[1]=(int)(1070134723L); o[1]=null;
                n[15]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[34])) - (Float.intBitsToFloat((int)n[1]))); o[15]=null;
                n[6]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[40])) * (Float.intBitsToFloat((int)n[26]))); o[6]=null;
                n[5]=Double.doubleToRawLongBits((double)(Float.intBitsToFloat((int)n[6]))); o[5]=null;
                retN=Double.doubleToRawLongBits(java.lang.Math.sin(Double.longBitsToDouble(n[5])));
                n[5]=retN; o[5]=null;
                n[1]=Float.floatToRawIntBits((float)(Double.longBitsToDouble(n[5]))); o[1]=null;
                n[1]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) * (Float.intBitsToFloat((int)n[29]))); o[1]=null;
                n[6]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[15])) + (Float.intBitsToFloat((int)n[1]))); o[6]=null;
                n[7]=(int)(1061158912L); o[7]=null;
                n[8]=(int)(16766002L); o[8]=null;
                n[9]=(int)(0L); o[9]=null;
                o[1]=o[67]; n[1]=0;
                n[3]=(int)(n[21]); o[3]=null;
                n[5]=(int)(n[32]); o[5]=null;
                ((io.monazite.snakes.Scene)o[1]).mesh(((java.lang.String)o[2]), Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[4]), Float.intBitsToFloat((int)n[5]), Float.intBitsToFloat((int)n[6]), Float.intBitsToFloat((int)n[7]), (int)n[8], Float.intBitsToFloat((int)n[9]));
                pc2=5460; continue;
            }
            case 5264: {
                n[1]=(int)(35L); o[1]=null;
                if ((!(n[15]==n[1] && o[15]==o[1]))) { pc2 = 5324; continue; }
            }
            case 5272: {
                n[1]=(int)(1059984507L); o[1]=null;
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[41])) + (Float.intBitsToFloat((int)n[1]))); o[4]=null;
                n[6]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[40])) * (Float.intBitsToFloat((int)n[26]))); o[6]=null;
                n[8]=(int)(16776994L); o[8]=null;
                n[9]=(int)(0L); o[9]=null;
                o[2]="1up"; n[2]=0;
                n[7]=(int)(1055286886L); o[7]=null;
                o[1]=o[67]; n[1]=0;
                n[3]=(int)(n[21]); o[3]=null;
                n[5]=(int)(n[32]); o[5]=null;
                ((io.monazite.snakes.Scene)o[1]).mesh(((java.lang.String)o[2]), Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[4]), Float.intBitsToFloat((int)n[5]), Float.intBitsToFloat((int)n[6]), Float.intBitsToFloat((int)n[7]), (int)n[8], Float.intBitsToFloat((int)n[9]));
                pc2=5460; continue;
            }
            case 5324: {
                if (!this.selectionPreview) {
                    Game itemGame=(Game)o[0];
                    Game.Rule itemRule=(Game.Rule)o[14];
                    int ttlScale=itemGame.settlementTimedPickupScaleQ12(itemRule);
                    if(ttlScale!=4096) {
                        this.energyMesh("pickup",Float.intBitsToFloat((int)n[21]),0.5f,
                                Float.intBitsToFloat((int)n[32]),itemGame.pickupVisualAge(itemRule),65280,ttlScale);
                        pc2=5460; continue;
                    }
                }
                retN=((io.monazite.snakes.Game)o[0]).pickupVisualAge(((io.monazite.snakes.Game.Rule)o[14]));
                n[7]=(int)(retN); o[7]=null;
                o[1]=o[67]; n[1]=0;
                n[2]=(int)(n[9]); o[2]=null;
                n[3]=(int)(n[21]); o[3]=null;
                n[4]=(int)(n[41]); o[4]=null;
                n[5]=(int)(n[32]); o[5]=null;
                n[6]=(int)(n[40]); o[6]=null;
                ((io.monazite.snakes.Scene)o[1]).pickup((int)n[2], Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[4]), Float.intBitsToFloat((int)n[5]), Float.intBitsToFloat((int)n[6]), (int)n[7]);
                pc2=5460; continue;
            }
            case 5362: {
                n[18]=(int)(n[2]); o[18]=null;
                n[46]=(int)(n[4]); o[46]=null;
                o[43]=o[5]; n[43]=0;
                n[47]=(int)(n[6]); o[47]=null;
                o[14]=o[7]; n[14]=0;
                n[64]=(int)(n[8]); o[64]=null;
                o[45]=o[11]; n[45]=0;
                n[37]=(int)(n[15]); o[37]=null;
                pc2=5424; continue;
            }
            case 5394: {
                n[46]=(int)(n[4]); o[46]=null;
                o[43]=o[5]; n[43]=0;
                n[47]=(int)(n[6]); o[47]=null;
                o[14]=o[7]; n[14]=0;
                n[64]=(int)(n[8]); o[64]=null;
                o[45]=o[11]; n[45]=0;
                n[37]=(int)(n[15]); o[37]=null;
                n[18]=(int)(9L); o[18]=null;
                // Direct fall-through to 5424
            }
            case 5424: {
                o[11]=o[9]; n[11]=0;
                pc2=5460; continue;
            }
            case 5428: {
                n[46]=(int)(n[4]); o[46]=null;
                o[43]=o[5]; n[43]=0;
                n[47]=(int)(n[6]); o[47]=null;
                o[14]=o[7]; n[14]=0;
                n[64]=(int)(n[8]); o[64]=null;
                o[45]=o[11]; n[45]=0;
                n[37]=(int)(n[15]); o[37]=null;
                n[18]=(int)(9L); o[18]=null;
                o[11]=o[9]; n[11]=0;
                // Direct fall-through to 5460
            }
            case 5460: {
                n[4]=(int)(((int)n[46]) + (1)); o[4]=null;
                o[9]=o[11]; n[9]=0;
                o[7]=o[14]; n[7]=0;
                n[15]=(int)(n[37]); o[15]=null;
                o[5]=o[43]; n[5]=0;
                o[11]=o[45]; n[11]=0;
                n[6]=(int)(n[47]); o[6]=null;
                n[8]=(int)(n[64]); o[8]=null;
                n[14]=(int)(1034818683L); o[14]=null;
                pc2=4472; continue;
            }
            case 5498: {
                n[64]=(int)(n[8]); o[64]=null;
                o[45]=o[11]; n[45]=0;
                n[37]=(int)(n[15]); o[37]=null;
                n[18]=(int)(9L); o[18]=null;
                o[11]=o[9]; n[11]=0;
                pc2=5536; continue;
            }
            case 5518: {
                n[64]=(int)(n[8]); o[64]=null;
                o[45]=o[11]; n[45]=0;
                n[37]=(int)(n[15]); o[37]=null;
                n[18]=(int)(9L); o[18]=null;
                o[11]=o[9]; n[11]=0;
                // Direct fall-through to 5536
            }
            case 5536: {
                o[9]=o[11]; n[9]=0;
                n[15]=(int)(n[37]); o[15]=null;
                o[11]=o[45]; n[11]=0;
                n[8]=(int)(n[64]); o[8]=null;
                pc2=4380; continue;
            }
            case 5554: {
                n[64]=(int)(n[8]); o[64]=null;
                o[11]=o[9]; n[11]=0;
                n[37]=(int)(n[15]); o[37]=null;
                n[18]=(int)(9L); o[18]=null;
                if ((n[11]==0 && o[11]==null)) { pc2 = 5732; continue; }
            }
            case 5572: {
                n[1]=(int)(java.lang.reflect.Array.getLength(o[11])); o[1]=null;
                n[2]=(int)(0L); o[2]=null;
                // Direct fall-through to 5576
            }
            case 5576: {
                if (((int)n[2] >= (int)n[1])) { pc2 = 5732; continue; }
            }
            case 5580: {
                o[3]=((Object[])o[11])[(int)n[2]]; n[3]=0;
                n[4]=(int)(((io.monazite.snakes.Game.WhiteDraw)o[3]).cell); o[4]=null;
                retN=(((io.monazite.snakes.Game)o[0]).onMap((int)n[4]))?1:0;
                n[5]=(int)(retN); o[5]=null;
                if ((n[5]==0 && o[5]==null)) { pc2 = 5710; continue; }
            }
            case 5600: {
                retN=((io.monazite.snakes.Game)o[0]).face((int)n[4]);
                n[5]=(int)(retN); o[5]=null;
                if ((n[5]==n[10] && o[5]==o[10])) { pc2 = 5622; continue; }
            }
            case 5612: {
                n[15]=(int)(n[37]); o[15]=null;
                n[14]=(int)(n[64]); o[14]=null;
                pc2=5718; continue;
            }
            case 5622: {
                n[14]=(int)(n[64]); o[14]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).renderDx(((io.monazite.snakes.Game)o[0]), (int)n[4], (int)n[14]));
                n[5]=(int)(retN); o[5]=null;
                n[5]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[5])) - (Float.intBitsToFloat((int)n[35]))); o[5]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).renderDz(((io.monazite.snakes.Game)o[0]), (int)n[4], (int)n[14]));
                n[4]=(int)(retN); o[4]=null;
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[4])) - (Float.intBitsToFloat((int)n[33]))); o[4]=null;
                n[6]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[6]=null;
                pc2=(!(n[6]==0 && o[6]==null))?5698:5658; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexrender_11(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 5632 && pc2 < 6144) {
            switch(pc2) {
            case 5658: {
                if (useHorizon) {
                    n[15]=n[37]; o[15]=null;
                    pc2=placeHorizonItem(n,5,4,((Game)o[0]).n) ? 5702 : 5696;
                    continue;
                }
                retN=Float.floatToRawIntBits(java.lang.Math.abs(Float.intBitsToFloat((int)n[5])));
                n[6]=(int)(retN); o[6]=null;
                n[15]=(int)(n[37]); o[15]=null;
                n[7]=Float.floatToRawIntBits((float)((int)n[15])); o[7]=null;
                n[6]=(int)((Float.intBitsToFloat((int)n[6])>Float.intBitsToFloat((int)n[7])?1:(Float.intBitsToFloat((int)n[6])==Float.intBitsToFloat((int)n[7])?0:-1))); o[6]=null;
                if (((int)n[6] > 0)) { pc2 = 5696; continue; }
            }
            case 5680: {
                retN=Float.floatToRawIntBits(java.lang.Math.abs(Float.intBitsToFloat((int)n[4])));
                n[6]=(int)(retN); o[6]=null;
                n[6]=(int)((Float.intBitsToFloat((int)n[6])>Float.intBitsToFloat((int)n[7])?1:(Float.intBitsToFloat((int)n[6])==Float.intBitsToFloat((int)n[7])?0:-1))); o[6]=null;
                if (((int)n[6] <= 0)) { pc2 = 5702; continue; }
            }
            case 5696: {
                pc2=5718; continue;
            }
            case 5698: {
                n[15]=(int)(n[37]); o[15]=null;
                // Direct fall-through to 5702
            }
            case 5702: {
                ((io.monazite.snakes.Scene)o[13]).nativeWhitePlate(((io.monazite.snakes.Game.WhiteDraw)o[3]), Float.intBitsToFloat((int)n[5]), Float.intBitsToFloat((int)n[4]), (int)n[10]);
                pc2=5718; continue;
            }
            case 5710: {
                n[15]=(int)(n[37]); o[15]=null;
                n[14]=(int)(n[64]); o[14]=null;
                // Direct fall-through to 5718
            }
            case 5718: {
                n[2]=(int)(((int)n[2]) + (1)); o[2]=null;
                n[64]=(int)(n[14]); o[64]=null;
                n[37]=(int)(n[15]); o[37]=null;
                pc2=5576; continue;
            }
            case 5732: {
                n[15]=(int)(n[37]); o[15]=null;
                n[14]=(int)(n[64]); o[14]=null;
                o[1]=((io.monazite.snakes.Game)o[0]).drops; n[1]=0;
                retO=((java.util.ArrayList)o[1]).iterator();
                o[9]=retO; n[9]=0;
                // Direct fall-through to 5752
            }
            case 5752: {
                retN=(((java.util.Iterator)o[9]).hasNext())?1:0;
                n[1]=(int)(retN); o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 6016; continue; }
            }
            case 5764: {
                retO=((java.util.Iterator)o[9]).next();
                o[1]=retO; n[1]=0;
                o[8]=o[1]; n[8]=0;
                o[8]=((io.monazite.snakes.Game.Drop)o[8]); n[8]=0;
                n[1]=(int)(((io.monazite.snakes.Game.Drop)o[8]).pos); o[1]=null;
                n[2]=(int)(((io.monazite.snakes.Game)o[0]).area); o[2]=null;
                n[1]=(int)(((int)n[1]) / ((int)n[2])); o[1]=null;
                if ((n[1]==n[10] && o[1]==o[10])) { pc2 = 5794; continue; }
            }
            case 5792: {
                pc2=5752; continue;
            }
            case 5794: {
                n[1]=(int)(((io.monazite.snakes.Game.Drop)o[8]).pos); o[1]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).renderDx(((io.monazite.snakes.Game)o[0]), (int)n[1], (int)n[14]));
                n[1]=(int)(retN); o[1]=null;
                n[21]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) - (Float.intBitsToFloat((int)n[35]))); o[21]=null;
                n[1]=(int)(((io.monazite.snakes.Game.Drop)o[8]).pos); o[1]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).renderDz(((io.monazite.snakes.Game)o[0]), (int)n[1], (int)n[14]));
                n[1]=(int)(retN); o[1]=null;
                n[32]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) - (Float.intBitsToFloat((int)n[33]))); o[32]=null;
                n[1]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[1]=null;
                if ((!(n[1]==0 && o[1]==null))) { pc2 = 5870; continue; }
            }
            case 5834: {
                if (useHorizon) {
                    pc2=placeHorizonItem(n,21,32,((Game)o[0]).n) ? 5870 : 5868;
                    continue;
                }
                retN=Float.floatToRawIntBits(java.lang.Math.abs(Float.intBitsToFloat((int)n[21])));
                n[1]=(int)(retN); o[1]=null;
                n[2]=Float.floatToRawIntBits((float)((int)n[15])); o[2]=null;
                n[1]=(int)((Float.intBitsToFloat((int)n[1])>Float.intBitsToFloat((int)n[2])?1:(Float.intBitsToFloat((int)n[1])==Float.intBitsToFloat((int)n[2])?0:-1))); o[1]=null;
                if (((int)n[1] > 0)) { pc2 = 5868; continue; }
            }
            case 5852: {
                retN=Float.floatToRawIntBits(java.lang.Math.abs(Float.intBitsToFloat((int)n[32])));
                n[1]=(int)(retN); o[1]=null;
                n[1]=(int)((Float.intBitsToFloat((int)n[1])>Float.intBitsToFloat((int)n[2])?1:(Float.intBitsToFloat((int)n[1])==Float.intBitsToFloat((int)n[2])?0:-1))); o[1]=null;
                if (((int)n[1] <= 0)) { pc2 = 5870; continue; }
            }
            case 5868: {
                pc2=5752; continue;
            }
            case 5870: {
                n[1]=(int)(((io.monazite.snakes.Game.Drop)o[8]).type); o[1]=null;
                retN=(io.monazite.snakes.Scene.pickupShadow((int)n[1]))?1:0;
                n[1]=(int)(retN); o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 5934; continue; }
            }
            case 5886: {
                n[6]=(int)(0L); o[6]=null;
                n[7]=(int)(1058642330L); o[7]=null;
                n[4]=(int)(1015222895L); o[4]=null;
                n[5]=(int)(1050924810L); o[5]=null;
                o[1]=o[67]; n[1]=0;
                n[2]=(int)(n[21]); o[2]=null;
                n[3]=(int)(n[32]); o[3]=null;
                o[37]=o[9]; n[37]=0;
                o[9]=o[8]; n[9]=0;
                n[8]=(int)(n[12]); o[8]=null;
                ((io.monazite.snakes.Scene)o[1]).tile(Float.intBitsToFloat((int)n[2]), Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[4]), Float.intBitsToFloat((int)n[5]), (int)n[6], Float.intBitsToFloat((int)n[7]), n[8]!=0);
                pc2=5940; continue;
            }
            case 5934: {
                o[37]=o[9]; n[37]=0;
                o[9]=o[8]; n[9]=0;
                // Direct fall-through to 5940
            }
            case 5940: {
                n[2]=(int)(((io.monazite.snakes.Game.Drop)o[9]).type); o[2]=null;
                n[6]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[40])) * (Float.intBitsToFloat((int)n[20]))); o[6]=null;
                n[1]=(int)(((io.monazite.snakes.Game.Drop)o[9]).pos); o[1]=null;
                n[1]=Float.floatToRawIntBits((float)((int)n[1])); o[1]=null;
                n[6]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[6])) + (Float.intBitsToFloat((int)n[1]))); o[6]=null;
                n[3]=Double.doubleToRawLongBits((double)(Float.intBitsToFloat((int)n[6]))); o[3]=null;
                retN=Double.doubleToRawLongBits(java.lang.Math.sin(Double.longBitsToDouble(n[3])));
                n[3]=retN; o[3]=null;
                n[1]=Float.floatToRawIntBits((float)(Double.longBitsToDouble(n[3]))); o[1]=null;
                n[8]=(int)(1034818683L); o[8]=null;
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) * (Float.intBitsToFloat((int)n[8]))); o[4]=null;
                retN=((io.monazite.snakes.Game)o[0]).pickupVisualAge(((io.monazite.snakes.Game.Drop)o[9]));
                n[7]=(int)(retN); o[7]=null;
                o[1]=o[67]; n[1]=0;
                n[3]=(int)(n[21]); o[3]=null;
                n[5]=(int)(n[32]); o[5]=null;
                n[6]=(int)(n[40]); o[6]=null;
                ((io.monazite.snakes.Scene)o[1]).pickup((int)n[2], Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[4]), Float.intBitsToFloat((int)n[5]), Float.intBitsToFloat((int)n[6]), (int)n[7]);
                o[9]=o[37]; n[9]=0;
                pc2=5752; continue;
            }
            case 6016: {
                n[9]=(int)(0L); o[9]=null;
                // Direct fall-through to 6018
            }
            case 6018: {
                o[1]=((io.monazite.snakes.Game)o[0]).foes; n[1]=0;
                retN=((java.util.ArrayList)o[1]).size();
                n[1]=(int)(retN); o[1]=null;
                if (((int)n[9] >= (int)n[1])) { pc2 = 6188; continue; }
            }
            case 6034: {
                o[1]=((io.monazite.snakes.Game)o[0]).foes; n[1]=0;
                retO=((java.util.ArrayList)o[1]).get((int)n[9]);
                o[1]=retO; n[1]=0;
                o[1]=((java.lang.Integer)o[1]); n[1]=0;
                retN=((java.lang.Integer)o[1]).intValue();
                n[1]=(int)(retN); o[1]=null;
                if (((int)n[1] < 0)) { pc2 = 6178; continue; }
            }
            case 6062: {
                n[2]=(int)(((io.monazite.snakes.Game)o[0]).area); o[2]=null;
                n[2]=(int)(((int)n[1]) / ((int)n[2])); o[2]=null;
                if ((n[2]==n[10] && o[2]==o[10])) { pc2 = 6080; continue; }
            }
            case 6074: {
                n[21]=(int)(n[9]); o[21]=null;
                pc2=6182; continue;
            }
            case 6080: {
                retN=(((io.monazite.snakes.Game)o[0]).isThief((int)n[9]))?1:0;
                n[2]=(int)(retN); o[2]=null;
                if ((n[2]==0 && o[2]==null)) { pc2 = 6100; continue; }
            }
            case 6094: {
                o[2]="seeker"; n[2]=0;
                pc2=6104; continue;
            }
            case 6100: {
                o[2]="snake_seeker"; n[2]=0;
                // Direct fall-through to 6104
            }
            case 6104: {
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).renderDx(((io.monazite.snakes.Game)o[0]), (int)n[1], (int)n[14]));
                n[3]=(int)(retN); o[3]=null;
                n[3]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[3])) - (Float.intBitsToFloat((int)n[35]))); o[3]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).renderDz(((io.monazite.snakes.Game)o[0]), (int)n[1], (int)n[14]));
                n[1]=(int)(retN); o[1]=null;
                n[5]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) - (Float.intBitsToFloat((int)n[33]))); o[5]=null;
                if (useHorizon && !placeHorizonItem(n,3,5,((Game)o[0]).n)) {
                    pc2=6074; continue;
                }
                n[1]=(int)(1069547520L); o[1]=null;
                n[20]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[40])) * (Float.intBitsToFloat((int)n[1]))); o[20]=null;
                n[4]=(int)(1041865114L); o[4]=null;
                n[7]=(int)(1058306785L); o[7]=null;
                n[8]=seekerColor((String)o[2]); o[8]=null;
                o[1]=o[67]; n[1]=0;
                n[6]=(int)(n[40]); o[6]=null;
                n[21]=(int)(n[9]); o[21]=null;
                n[9]=(int)(n[20]); o[9]=null;
                ((io.monazite.snakes.Scene)o[1]).mesh(((java.lang.String)o[2]), Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[4]), Float.intBitsToFloat((int)n[5]), Float.intBitsToFloat((int)n[6]), Float.intBitsToFloat((int)n[7]), (int)n[8], Float.intBitsToFloat((int)n[9]));
                pc2=6182; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexrender_12(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 6144 && pc2 < 6656) {
            switch(pc2) {
            case 6178: {
                n[21]=(int)(n[9]); o[21]=null;
                // Direct fall-through to 6182
            }
            case 6182: {
                n[9]=(int)(((int)n[21]) + (1)); o[9]=null;
                pc2=6018; continue;
            }
            case 6188: {
                if ((!(n[17]==0 && o[17]==null))) { pc2 = 6352; continue; }
            }
            case 6192: {
                o[1]=((io.monazite.snakes.Game)o[0]).pickupRetirements; n[1]=0;
                o[1]=((io.monazite.snakes.OriginalPickupRetirement)o[1]).active; n[1]=0;
                retO=((java.util.ArrayList)o[1]).iterator();
                o[1]=retO; n[1]=0;
                // Direct fall-through to 6208
            }
            case 6208: {
                retN=(((java.util.Iterator)o[1]).hasNext())?1:0;
                n[2]=(int)(retN); o[2]=null;
                if ((n[2]==0 && o[2]==null)) { pc2 = 6352; continue; }
            }
            case 6220: {
                retO=((java.util.Iterator)o[1]).next();
                o[2]=retO; n[2]=0;
                o[2]=((io.monazite.snakes.OriginalPickupRetirement.Burst)o[2]); n[2]=0;
                n[3]=(int)(((io.monazite.snakes.OriginalPickupRetirement.Burst)o[2]).cell); o[3]=null;
                retN=((io.monazite.snakes.Game)o[0]).face((int)n[3]);
                n[3]=(int)(retN); o[3]=null;
                if ((!(n[3]==n[10] && o[3]==o[10]))) { pc2 = 6348; continue; }
            }
            case 6248: {
                o[3]=((io.monazite.snakes.Game)o[0]).pickupRetirements; n[3]=0;
                o[4]=((io.monazite.snakes.Scene)o[13]).host; n[4]=0;
                n[4]=(int)(((io.monazite.snakes.Main)o[4]).sceneScreen()); o[4]=null;
                n[9]=(int)(1L); o[9]=null;
                if ((!(n[4]==n[9] && o[4]==o[9]))) { pc2 = 6282; continue; }
            }
            case 6266: {
                o[4]=((io.monazite.snakes.Scene)o[13]).host; n[4]=0;
                n[4]=(((io.monazite.snakes.Main)o[4]).running)?1:0; o[4]=null;
                if ((n[4]==0 && o[4]==null)) { pc2 = 6282; continue; }
            }
            case 6278: {
                n[4]=(int)(n[9]); o[4]=null;
                pc2=6284; continue;
            }
            case 6282: {
                n[4]=(int)(0L); o[4]=null;
                // Direct fall-through to 6284
            }
            case 6284: {
                retN=((io.monazite.snakes.OriginalPickupRetirement)o[3]).visibleFrame(((io.monazite.snakes.OriginalPickupRetirement.Burst)o[2]), n[4]!=0);
                n[3]=(int)(retN); o[3]=null;
                n[4]=(int)(((io.monazite.snakes.OriginalPickupRetirement.Burst)o[2]).cell); o[4]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).renderDx(((io.monazite.snakes.Game)o[0]), (int)n[4], (int)n[14]));
                n[4]=(int)(retN); o[4]=null;
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[4])) - (Float.intBitsToFloat((int)n[35]))); o[4]=null;
                n[5]=(int)(((io.monazite.snakes.OriginalPickupRetirement.Burst)o[2]).cell); o[5]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).renderDz(((io.monazite.snakes.Game)o[0]), (int)n[5], (int)n[14]));
                n[5]=(int)(retN); o[5]=null;
                n[5]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[5])) - (Float.intBitsToFloat((int)n[33]))); o[5]=null;
                retN=(((io.monazite.snakes.Scene)o[13]).nativeRetirement(((io.monazite.snakes.OriginalPickupRetirement.Burst)o[2]), (int)n[3], Float.intBitsToFloat((int)n[4]), Float.intBitsToFloat((int)n[5])))?1:0;
                n[3]=(int)(retN); o[3]=null;
                if ((n[3]==0 && o[3]==null)) { pc2 = 6350; continue; }
            }
            case 6336: {
                o[3]=((io.monazite.snakes.Scene)o[13]).submittedBursts; n[3]=0;
                retN=(((java.util.ArrayList)o[3]).add(((java.lang.Object)o[2])))?1:0;
                pc2=6350; continue;
            }
            case 6348: {
                n[9]=(int)(1L); o[9]=null;
                // Direct fall-through to 6350
            }
            case 6350: {
                pc2=6208; continue;
            }
            case 6352: {
                n[9]=(int)(1L); o[9]=null;
                n[8]=(int)(0L); o[8]=null;
                // Direct fall-through to 6356
            }
            case 6356: {
                o[1]=((io.monazite.snakes.Game)o[0]).fx; n[1]=0;
                n[1]=(int)(java.lang.reflect.Array.getLength(o[1])); o[1]=null;
                if (((int)n[8] >= (int)n[1])) { pc2 = 6880; continue; }
            }
            case 6366: {
                o[1]=((io.monazite.snakes.Game)o[0]).fxTime; n[1]=0;
                n[1]=(int)((o[1] instanceof float[]?Float.floatToRawIntBits(((float[])o[1])[(int)n[8]]):((int[])o[1])[(int)n[8]])); o[1]=null;
                n[20]=(int)(0L); o[20]=null;
                n[1]=(int)((Float.intBitsToFloat((int)n[1])>Float.intBitsToFloat((int)n[20])?1:(Float.intBitsToFloat((int)n[1])==Float.intBitsToFloat((int)n[20])?0:-1))); o[1]=null;
                if (((int)n[1] <= 0)) { pc2 = 6790; continue; }
            }
            case 6386: {
                o[1]=((io.monazite.snakes.Game)o[0]).fx; n[1]=0;
                n[1]=(int)((o[1] instanceof float[]?Float.floatToRawIntBits(((float[])o[1])[(int)n[8]]):((int[])o[1])[(int)n[8]])); o[1]=null;
                if (((int)n[1] < 0)) { pc2 = 6744; continue; }
            }
            case 6398: {
                retN=((io.monazite.snakes.Game)o[0]).face((int)n[1]);
                n[2]=(int)(retN); o[2]=null;
                if ((n[2]==n[10] && o[2]==o[10])) { pc2 = 6458; continue; }
            }
            case 6410: {
                n[24]=(int)(n[8]); o[24]=null;
                n[21]=(int)(n[10]); o[21]=null;
                n[28]=(int)(n[12]); o[28]=null;
                n[37]=(int)(n[15]); o[37]=null;
                n[20]=(int)(n[22]); o[20]=null;
                n[22]=(int)(n[23]); o[22]=null;
                n[65]=(int)(n[30]); o[65]=null;
                n[15]=(int)(n[35]); o[15]=null;
                n[30]=(int)(n[36]); o[30]=null;
                n[25]=(int)(1065353216L); o[25]=null;
                o[23]=o[11]; n[23]=0;
                pc2=6834; continue;
            }
            case 6458: {
                o[2]=((io.monazite.snakes.Game)o[0]).fxTime; n[2]=0;
                n[2]=(int)((o[2] instanceof float[]?Float.floatToRawIntBits(((float[])o[2])[(int)n[8]]):((int[])o[2])[(int)n[8]])); o[2]=null;
                o[3]=((io.monazite.snakes.Game)o[0]).fxDuration; n[3]=0;
                n[3]=(int)((o[3] instanceof float[]?Float.floatToRawIntBits(((float[])o[3])[(int)n[8]]):((int[])o[3])[(int)n[8]])); o[3]=null;
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[2])) / (Float.intBitsToFloat((int)n[3]))); o[2]=null;
                n[3]=(int)(1065353216L); o[3]=null;
                n[2]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[3])) - (Float.intBitsToFloat((int)n[2]))); o[2]=null;
                retN=Float.floatToRawIntBits(io.monazite.snakes.VisualMotion.clamp(Float.intBitsToFloat((int)n[2])));
                n[21]=(int)(retN); o[21]=null;
                o[2]=((io.monazite.snakes.Game)o[0]).fxType; n[2]=0;
                n[2]=(int)((o[2] instanceof float[]?Float.floatToRawIntBits(((float[])o[2])[(int)n[8]]):((int[])o[2])[(int)n[8]])); o[2]=null;
                o[3]=io.monazite.snakes.Scene.FX_NAMES; n[3]=0;
                n[4]=(int)(1062333317L); o[4]=null;
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[21])) - (Float.intBitsToFloat((int)n[4]))); o[4]=null;
                n[5]=(int)(1043878380L); o[5]=null;
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[4])) / (Float.intBitsToFloat((int)n[5]))); o[4]=null;
                retN=Float.floatToRawIntBits(io.monazite.snakes.VisualMotion.ease(Float.intBitsToFloat((int)n[4])));
                n[4]=(int)(retN); o[4]=null;
                n[25]=(int)(1065353216L); o[25]=null;
                n[28]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[25])) - (Float.intBitsToFloat((int)n[4]))); o[28]=null;
                o[3]=((Object[])o[3])[(int)n[2]]; n[3]=0;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).renderDx(((io.monazite.snakes.Game)o[0]), (int)n[1], (int)n[14]));
                n[4]=(int)(retN); o[4]=null;
                n[4]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[4])) - (Float.intBitsToFloat((int)n[35]))); o[4]=null;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).renderDz(((io.monazite.snakes.Game)o[0]), (int)n[1], (int)n[14]));
                n[1]=(int)(retN); o[1]=null;
                n[5]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) - (Float.intBitsToFloat((int)n[33]))); o[5]=null;
                n[7]=(int)(4L); o[7]=null;
                if (((int)n[2] < (int)n[7])) { pc2 = 6578; continue; }
            }
            case 6572: {
                n[24]=(int)(n[38]); o[24]=null;
                pc2=6582; continue;
            }
            case 6578: {
                n[24]=(int)(n[25]); o[24]=null;
                // Direct fall-through to 6582
            }
            case 6582: {
                o[1]=((io.monazite.snakes.Game)o[0]).fxColor; n[1]=0;
                n[1]=(int)((o[1] instanceof float[]?Float.floatToRawIntBits(((float[])o[1])[(int)n[8]]):((int[])o[1])[(int)n[8]])); o[1]=null;
                if (((int)n[1] >= 0)) { pc2 = 6604; continue; }
            }
            case 6594: {
                o[1]=io.monazite.snakes.Scene.FX_COLORS; n[1]=0;
                n[1]=(int)((o[1] instanceof float[]?Float.floatToRawIntBits(((float[])o[1])[(int)n[2]]):((int[])o[1])[(int)n[2]])); o[1]=null;
                pc2=6612; continue;
            }
            case 6604: {
                o[1]=((io.monazite.snakes.Game)o[0]).fxColor; n[1]=0;
                n[1]=(int)((o[1] instanceof float[]?Float.floatToRawIntBits(((float[])o[1])[(int)n[8]]):((int[])o[1])[(int)n[8]])); o[1]=null;
                // Direct fall-through to 6612
            }
            case 6612: {
                n[31]=(int)(n[1]); o[31]=null;
                o[1]=((io.monazite.snakes.Game)o[0]).fxColor; n[1]=0;
                n[1]=(int)((o[1] instanceof float[]?Float.floatToRawIntBits(((float[])o[1])[(int)n[8]]):((int[])o[1])[(int)n[8]])); o[1]=null;
                if (((int)n[1] < 0)) { pc2 = 6634; continue; }
            }
            case 6628: {
                n[32]=(int)(n[9]); o[32]=null;
                pc2=6638; continue;
            }
            case 6634: {
                n[32]=(int)(0L); o[32]=null;
                // Direct fall-through to 6638
            }
            case 6638: {
                n[6]=(int)(1056964608L); o[6]=null;
                n[37]=(int)(0L); o[37]=null;
                n[41]=(int)(0L); o[41]=null;
                o[1]=o[67]; n[1]=0;
                o[2]=o[3]; n[2]=0;
                n[3]=(int)(n[4]); o[3]=null;
                n[4]=(int)(n[6]); o[4]=null;
                n[6]=(int)(n[37]); o[6]=null;
                n[37]=(int)(n[7]); o[37]=null;
                n[7]=(int)(n[24]); o[7]=null;
                n[24]=(int)(n[8]); o[24]=null;
                n[8]=(int)(n[31]); o[8]=null;
                n[31]=(int)(n[9]); o[31]=null;
                n[9]=(int)(n[21]); o[9]=null;
                n[21]=(int)(n[10]); o[21]=null;
                n[20]=(int)(n[22]); o[20]=null;
                n[10]=(int)(n[41]); o[10]=null;
                n[22]=(int)(n[23]); o[22]=null;
                n[65]=(int)(n[30]); o[65]=null;
                o[23]=o[11]; n[23]=0;
                n[11]=(int)(n[28]); o[11]=null;
                n[28]=(int)(n[12]); o[28]=null;
                n[37]=(int)(n[15]); o[37]=null;
                n[15]=(int)(n[35]); o[15]=null;
                n[30]=(int)(n[36]); o[30]=null;
                n[12]=(int)(n[32]); o[12]=null;
                ((io.monazite.snakes.Scene)o[1]).mesh(((java.lang.String)o[2]), Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[4]), Float.intBitsToFloat((int)n[5]), Float.intBitsToFloat((int)n[6]), Float.intBitsToFloat((int)n[7]), (int)n[8], Float.intBitsToFloat((int)n[9]), n[10]!=0, Float.intBitsToFloat((int)n[11]), n[12]!=0);
                pc2=6834; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexrender_13(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 6656 && pc2 < 7168) {
            switch(pc2) {
            case 6744: {
                n[24]=(int)(n[8]); o[24]=null;
                n[21]=(int)(n[10]); o[21]=null;
                n[28]=(int)(n[12]); o[28]=null;
                n[37]=(int)(n[15]); o[37]=null;
                n[20]=(int)(n[22]); o[20]=null;
                n[22]=(int)(n[23]); o[22]=null;
                n[65]=(int)(n[30]); o[65]=null;
                n[15]=(int)(n[35]); o[15]=null;
                n[30]=(int)(n[36]); o[30]=null;
                n[25]=(int)(1065353216L); o[25]=null;
                o[23]=o[11]; n[23]=0;
                pc2=6834; continue;
            }
            case 6790: {
                n[24]=(int)(n[8]); o[24]=null;
                n[21]=(int)(n[10]); o[21]=null;
                n[28]=(int)(n[12]); o[28]=null;
                n[37]=(int)(n[15]); o[37]=null;
                n[20]=(int)(n[22]); o[20]=null;
                n[22]=(int)(n[23]); o[22]=null;
                n[65]=(int)(n[30]); o[65]=null;
                n[15]=(int)(n[35]); o[15]=null;
                n[30]=(int)(n[36]); o[30]=null;
                n[25]=(int)(1065353216L); o[25]=null;
                o[23]=o[11]; n[23]=0;
                // Direct fall-through to 6834
            }
            case 6834: {
                n[8]=(int)(((int)n[24]) + (1)); o[8]=null;
                n[35]=(int)(n[15]); o[35]=null;
                n[10]=(int)(n[21]); o[10]=null;
                o[11]=o[23]; n[11]=0;
                n[12]=(int)(n[28]); o[12]=null;
                n[36]=(int)(n[30]); o[36]=null;
                n[15]=(int)(n[37]); o[15]=null;
                n[30]=(int)(n[65]); o[30]=null;
                n[9]=(int)(1L); o[9]=null;
                n[23]=(int)(n[22]); o[23]=null;
                n[22]=(int)(n[20]); o[22]=null;
                pc2=6356; continue;
            }
            case 6880: {
                n[28]=(int)(n[12]); o[28]=null;
                n[37]=(int)(n[15]); o[37]=null;
                n[20]=(int)(n[22]); o[20]=null;
                n[22]=(int)(n[23]); o[22]=null;
                n[65]=(int)(n[30]); o[65]=null;
                n[15]=(int)(n[35]); o[15]=null;
                n[30]=(int)(n[36]); o[30]=null;
                n[25]=(int)(1065353216L); o[25]=null;
                o[23]=o[11]; n[23]=0;
                n[7]=(int)(((int)n[27]) + (1)); o[7]=null;
                n[8]=(int)(n[14]); o[8]=null;
                n[10]=(int)(n[20]); o[10]=null;
                n[11]=(int)(n[22]); o[11]=null;
                o[9]=o[23]; n[9]=0;
                n[32]=(int)(n[28]); o[32]=null;
                n[12]=(int)(n[30]); o[12]=null;
                n[15]=(int)(n[37]); o[15]=null;
                n[14]=(int)(n[39]); o[14]=null;
                n[49]=(int)(n[40]); o[49]=null;
                n[51]=(int)(n[63]); o[51]=null;
                n[30]=(int)(n[65]); o[30]=null;
                n[37]=(int)(n[19]); o[37]=null;
                pc2=2754; continue;
            }
            case 6970: {
                n[14]=(int)(n[8]); o[14]=null;
                n[65]=(int)(n[30]); o[65]=null;
                n[15]=(int)(n[35]); o[15]=null;
                n[63]=(int)(n[51]); o[63]=null;
                n[1]=(int)(((io.monazite.snakes.Scene)o[13]).activeFace); o[1]=null;
                ((io.monazite.snakes.Scene)o[13]).drawFace=(int)n[1];
                n[1]=(int)(0L); o[1]=null;
                ((io.monazite.snakes.Scene)o[13]).terrainFadeRadius=Float.intBitsToFloat((int)n[1]);
                n[2]=(int)(((io.monazite.snakes.Scene)o[13]).count); o[2]=null;
                n[3]=(int)(6L); o[3]=null;
                n[2]=(int)(((int)n[2]) / ((int)n[3])); o[2]=null;
                ((io.monazite.snakes.Scene)o[13]).worldBeforeSnake=(int)n[2];
                if ((!(n[17]==0 && o[17]==null))) { pc2 = 7146; continue; }
            }
            case 7014: {
                retN=(((io.monazite.snakes.Game)o[68]).respawnHidesSnake())?1:0;
                n[2]=(int)(retN); o[2]=null;
                if ((!(n[2]==0 && o[2]==null))) { pc2 = 7044; continue; }
            }
            case 7026: {
                n[10]=(int)(n[33]); o[10]=null;
                n[4]=(int)(n[65]); o[4]=null;
                Scene scene=(Scene)o[13];
                int solid=scene.count, edges=scene.lineCount, ribs=scene.ribCount;
                scene.snake((Game)o[0],Float.intBitsToFloat((int)n[15]),Float.intBitsToFloat((int)n[10]),Float.intBitsToFloat((int)n[4]));
                if (scene.original!=null) {
                    scene.original.translateCurvedBody(scene.data,solid,scene.count);
                    scene.original.translateCurvedBody(scene.lines,edges,scene.lineCount);
                    scene.original.translateCurvedBody(scene.ribData,ribs,scene.ribCount);
                    scene.settlementFrames.actor(scene,solid,edges,ribs);
                }
                // Frozen world geometry must not take the live actor's curved
                // presentation offset.
                Game actor=(Game)o[0];
                if(actor.detachedSnakeTail()!=null){
                    float fraction=Float.intBitsToFloat((int)n[4]);
                    scene.detachedTail(actor,RuntimeCamera.headX(actor,fraction),RuntimeCamera.headZ(actor,fraction));
                }
                n[12]=(int)(2L); o[12]=null;
                pc2=7148; continue;
            }
            case 7044: {
                o[2]=((io.monazite.snakes.Game)o[0]).death; n[2]=0;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.OriginalDeathFlow)o[2]).flashStrength());
                n[2]=(int)(retN); o[2]=null;
                n[1]=(int)((Float.intBitsToFloat((int)n[2])>Float.intBitsToFloat((int)n[1])?1:(Float.intBitsToFloat((int)n[2])==Float.intBitsToFloat((int)n[1])?0:-1))); o[1]=null;
                if (((int)n[1] <= 0)) { pc2 = 7142; continue; }
            }
            case 7064: {
                n[1]=Float.floatToRawIntBits(((io.monazite.snakes.Game)o[0]).angle); o[1]=null;
                n[2]=(int)(1070141403L); o[2]=null;
                n[6]=Float.floatToRawIntBits((Float.intBitsToFloat((int)n[1])) - (Float.intBitsToFloat((int)n[2]))); o[6]=null;
                o[1]=io.monazite.snakes.Scene.FX_COLORS; n[1]=0;
                n[12]=(int)(2L); o[12]=null;
                n[8]=(int)((o[1] instanceof float[]?Float.floatToRawIntBits(((float[])o[1])[(int)n[12]]):((int[])o[1])[(int)n[12]])); o[8]=null;
                o[1]=((io.monazite.snakes.Game)o[0]).death; n[1]=0;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.OriginalDeathFlow)o[1]).meshPhase());
                n[9]=(int)(retN); o[9]=null;
                o[1]=((io.monazite.snakes.Game)o[0]).death; n[1]=0;
                retN=Float.floatToRawIntBits(((io.monazite.snakes.OriginalDeathFlow)o[1]).flashStrength());
                n[11]=(int)(retN); o[11]=null;
                o[2]="snake_explosion"; n[2]=0;
                n[3]=(int)(0L); o[3]=null;
                n[4]=(int)(1056964608L); o[4]=null;
                n[5]=(int)(0L); o[5]=null;
                n[7]=(int)(1065353216L); o[7]=null;
                n[10]=(int)(0L); o[10]=null;
                o[1]=o[67]; n[1]=0;
                ((io.monazite.snakes.Scene)o[1]).mesh(((java.lang.String)o[2]), Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[4]), Float.intBitsToFloat((int)n[5]), Float.intBitsToFloat((int)n[6]), Float.intBitsToFloat((int)n[7]), (int)n[8], Float.intBitsToFloat((int)n[9]), n[10]!=0, Float.intBitsToFloat((int)n[11]));
                pc2=7148; continue;
            }
            case 7142: {
                n[12]=(int)(2L); o[12]=null;
                pc2=7148; continue;
            }
            case 7146: {
                n[12]=(int)(2L); o[12]=null;
                // Direct fall-through to 7148
            }
            case 7148: {
                n[1]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[1]=null;
                if ((n[1]==0 && o[1]==null)) { pc2 = 7166; continue; }
            }
            case 7156: {
                n[3]=(int)(n[63]); o[3]=null;
                ((io.monazite.snakes.Scene)o[13]).fitSelectionPreview(((io.monazite.snakes.Game)o[0]), (int)n[14], Float.intBitsToFloat((int)n[3]));
                // Direct fall-through to 7166
            }
            case 7166: {
                pc2=7176; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexrender_14(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 7168 && pc2 < 7680) {
            try {
            switch(pc2) {
            case 7176: {
                o[1]=((io.monazite.snakes.Scene)o[13]).buf; n[1]=0;
                retO=((java.nio.FloatBuffer)o[1]).clear();
                o[1]=retO; n[1]=0;
                o[1]=((java.nio.FloatBuffer)o[1]); n[1]=0;
                o[1]=((io.monazite.snakes.Scene)o[13]).buf; n[1]=0;
                o[2]=((io.monazite.snakes.Scene)o[13]).data; n[2]=0;
                n[3]=(int)(((io.monazite.snakes.Scene)o[13]).count); o[3]=null;
                n[4]=(int)(0L); o[4]=null;
                retO=((java.nio.FloatBuffer)o[1]).put(((float[])o[2]), (int)n[4], (int)n[3]);
                o[1]=((io.monazite.snakes.Scene)o[13]).buf; n[1]=0;
                retO=((java.nio.FloatBuffer)o[1]).position((int)n[4]);
                o[1]=retO; n[1]=0;
                o[1]=((java.nio.FloatBuffer)o[1]); n[1]=0;
                pc2=7238; continue;
            }
            case 7238: {
                o[1]=((io.monazite.snakes.Scene)o[13]).host; n[1]=0;
                n[1]=(int)(((io.monazite.snakes.Main)o[1]).sceneScreen()); o[1]=null;
                pc2=(!(n[1]==n[12] && o[1]==o[12]))?7408:7252; continue;
            }
            case 7252: {
                o[1]=((io.monazite.snakes.Scene)o[13]).host; n[1]=0;
                o[1]=((io.monazite.snakes.Main)o[1]).hud; n[1]=0;
                pc2=(n[1]==0 && o[1]==null)?7408:7264; continue;
            }
            case 7264: {
                o[1]=((io.monazite.snakes.Scene)o[13]).host; n[1]=0;
                o[1]=((io.monazite.snakes.Main)o[1]).hud; n[1]=0;
                o[1]=((io.monazite.snakes.Main.Hud)o[1]).viewport; n[1]=0;
                pc2=(n[1]==0 && o[1]==null)?7408:7280; continue;
            }
            case 7280: {
                n[2]=(int)(((io.monazite.snakes.GameViewport)o[1]).pixelWidth); o[2]=null;
                n[3]=(int)(((io.monazite.snakes.Scene)o[13]).width); o[3]=null;
                pc2=(!(n[2]==n[3] && o[2]==o[3]))?7408:7292; continue;
            }
            case 7292: {
                n[2]=(int)(((io.monazite.snakes.GameViewport)o[1]).pixelHeight); o[2]=null;
                n[3]=(int)(((io.monazite.snakes.Scene)o[13]).height); o[3]=null;
                pc2=(!(n[2]==n[3] && o[2]==o[3]))?7408:7304; continue;
            }
            case 7304: {
                n[4]=(int)(((io.monazite.snakes.Scene)o[13]).width); o[4]=null;
                n[5]=(int)(((io.monazite.snakes.Scene)o[13]).height); o[5]=null;
                n[6]=(int)(((io.monazite.snakes.GameViewport)o[1]).left); o[6]=null;
                n[7]=(int)(((io.monazite.snakes.GameViewport)o[1]).top); o[7]=null;
                n[8]=Float.floatToRawIntBits(((io.monazite.snakes.GameViewport)o[1]).width); o[8]=null;
                n[9]=Float.floatToRawIntBits(((io.monazite.snakes.GameViewport)o[1]).height); o[9]=null;
                n[10]=Float.floatToRawIntBits(((io.monazite.snakes.GameViewport)o[1]).unit); o[10]=null;
                retO=io.monazite.snakes.SisPresentationMath.tutorialBounds((int)n[4], (int)n[5], (int)n[6], (int)n[7], Float.intBitsToFloat((int)n[8]), Float.intBitsToFloat((int)n[9]), Float.intBitsToFloat((int)n[10]));
                o[16]=retO; n[16]=0;
                pc2=(n[16]==0 && o[16]==null)?7408:7344; continue;
            }
            case 7344: {
                n[1]=(int)((o[16] instanceof float[]?Float.floatToRawIntBits(((float[])o[16])[(int)n[12]]):((int[])o[16])[(int)n[12]])); o[1]=null;
                n[2]=(int)(0L); o[2]=null;
                n[3]=(int)((o[16] instanceof float[]?Float.floatToRawIntBits(((float[])o[16])[(int)n[2]]):((int[])o[16])[(int)n[2]])); o[3]=null;
                n[1]=(int)(((int)n[1]) - ((int)n[3])); o[1]=null;
                n[3]=(int)(3L); o[3]=null;
                n[4]=(int)((o[16] instanceof float[]?Float.floatToRawIntBits(((float[])o[16])[(int)n[3]]):((int[])o[16])[(int)n[3]])); o[4]=null;
                n[5]=(int)(1L); o[5]=null;
                n[6]=(int)((o[16] instanceof float[]?Float.floatToRawIntBits(((float[])o[16])[(int)n[5]]):((int[])o[16])[(int)n[5]])); o[6]=null;
                n[4]=(int)(((int)n[4]) - ((int)n[6])); o[4]=null;
                o[5]=((io.monazite.snakes.Scene)o[13]).vp; n[5]=0;
                n[6]=(int)(((io.monazite.snakes.Scene)o[13]).width); o[6]=null;
                n[7]=(int)(((io.monazite.snakes.Scene)o[13]).height); o[7]=null;
                briefingCamera.apply((Game)o[68],(int)n[1],(int)n[4],vp,view);
                n[5]=(int)((o[16] instanceof float[]?Float.floatToRawIntBits(((float[])o[16])[(int)n[2]]):((int[])o[16])[(int)n[2]])); o[5]=null;
                n[2]=(int)(((io.monazite.snakes.Scene)o[13]).height); o[2]=null;
                n[6]=(int)((o[16] instanceof float[]?Float.floatToRawIntBits(((float[])o[16])[(int)n[3]]):((int[])o[16])[(int)n[3]])); o[6]=null;
                n[2]=(int)(((int)n[2]) - ((int)n[6])); o[2]=null;
                android.opengl.GLES20.glViewport((int)n[5], (int)n[2], (int)n[1], (int)n[4]);
                pc2=7408; continue;
            }
            case 7408: {
                n[1]=(int)(((io.monazite.snakes.Scene)o[13]).mat); o[1]=null;
                o[2]=((io.monazite.snakes.Scene)o[13]).vp; n[2]=0;
                n[3]=(int)(0L); o[3]=null;
                n[4]=(int)(1L); o[4]=null;
                android.opengl.GLES20.glUniformMatrix4fv((int)n[1], (int)n[4], n[3]!=0, ((float[])o[2]), (int)n[3]);
                n[1]=(int)(((io.monazite.snakes.Scene)o[13]).modelView); o[1]=null;
                o[2]=((io.monazite.snakes.Scene)o[13]).view; n[2]=0;
                android.opengl.GLES20.glUniformMatrix4fv((int)n[1], (int)n[4], n[3]!=0, ((float[])o[2]), (int)n[3]);
                n[1]=(int)(((io.monazite.snakes.Scene)o[13]).fog); o[1]=null;
                n[2]=(((io.monazite.snakes.Scene)o[13]).selectionPreview)?1:0; o[2]=null;
                pc2=(n[2]==0 && o[2]==null)?7458:7452; continue;
            }
            case 7452: {
                n[2]=(int)(1143275520L); o[2]=null;
                pc2=7502; continue;
            }
            case 7458: {
                o[2]=((io.monazite.snakes.Scene)o[13]).original; n[2]=0;
                pc2=(n[2]==0 && o[2]==null)?7472:7466; continue;
            }
            case 7466: {
                n[2]=(int)(1115684864L); o[2]=null;
                pc2=7502; continue;
            }
            case 7472: {
                pc2=(n[17]==0 && o[17]==null)?7482:7476; continue;
            }
            case 7476: {
                n[2]=(int)(1109917696L); o[2]=null;
                pc2=7502; continue;
            }
            case 7482: {
                n[2]=Float.floatToRawIntBits(((io.monazite.snakes.Scene)o[13]).cameraOrtho); o[2]=null;
                n[3]=(int)(1099431936L); o[3]=null;
                n[4]=(int)(1103626240L); o[4]=null;
                retN=Float.floatToRawIntBits(io.monazite.snakes.VisualMotion.mix(Float.intBitsToFloat((int)n[3]), Float.intBitsToFloat((int)n[4]), Float.intBitsToFloat((int)n[2])));
                n[2]=(int)(retN); o[2]=null;
                pc2=7502; continue;
            }
            case 7502: {
                android.opengl.GLES20.glUniform1f((int)n[1], Float.intBitsToFloat((int)n[2]));
                n[1]=(int)(((io.monazite.snakes.Scene)o[13]).vertex); o[1]=null;
                android.opengl.GLES20.glEnableVertexAttribArray((int)n[1]);
                n[1]=(int)(((io.monazite.snakes.Scene)o[13]).rgb); o[1]=null;
                android.opengl.GLES20.glEnableVertexAttribArray((int)n[1]);
                n[2]=(int)(((io.monazite.snakes.Scene)o[13]).vertex); o[2]=null;
                o[7]=((io.monazite.snakes.Scene)o[13]).buf; n[7]=0;
                n[3]=(int)(3L); o[3]=null;
                n[4]=(int)(5126L); o[4]=null;
                n[5]=(int)(0L); o[5]=null;
                n[6]=(int)(24L); o[6]=null;
                android.opengl.GLES20.glVertexAttribPointer((int)n[2], (int)n[3], (int)n[4], n[5]!=0, (int)n[6], ((java.nio.Buffer)o[7]));
                o[1]=((io.monazite.snakes.Scene)o[13]).buf; n[1]=0;
                n[2]=(int)(3L); o[2]=null;
                retO=((java.nio.FloatBuffer)o[1]).position((int)n[2]);
                o[1]=retO; n[1]=0;
                o[1]=((java.nio.FloatBuffer)o[1]); n[1]=0;
                n[2]=(int)(((io.monazite.snakes.Scene)o[13]).rgb); o[2]=null;
                o[7]=((io.monazite.snakes.Scene)o[13]).buf; n[7]=0;
                n[3]=(int)(3L); o[3]=null;
                n[4]=(int)(5126L); o[4]=null;
                n[5]=(int)(0L); o[5]=null;
                n[6]=(int)(24L); o[6]=null;
                android.opengl.GLES20.glVertexAttribPointer((int)n[2], (int)n[3], (int)n[4], n[5]!=0, (int)n[6], ((java.nio.Buffer)o[7]));
                n[1]=(int)(((io.monazite.snakes.Scene)o[13]).ribCount); o[1]=null;
                pc2=((int)n[1] <= 0)?7950:7606; continue;
            }
            case 7606: {
                n[1]=(int)(((io.monazite.snakes.Scene)o[13]).worldBeforeSnake); o[1]=null;
                n[2]=(int)(4L); o[2]=null;
                n[3]=(int)(0L); o[3]=null;
                android.opengl.GLES20.glDrawArrays((int)n[2], (int)n[3], (int)n[1]);
                o[1]=((io.monazite.snakes.Scene)o[13]).ribBuf; n[1]=0;
                retO=((java.nio.FloatBuffer)o[1]).clear();
                o[1]=retO; n[1]=0;
                o[1]=((java.nio.FloatBuffer)o[1]); n[1]=0;
                o[1]=((io.monazite.snakes.Scene)o[13]).ribBuf; n[1]=0;
                o[3]=((io.monazite.snakes.Scene)o[13]).ribData; n[3]=0;
                n[4]=(int)(((io.monazite.snakes.Scene)o[13]).ribCount); o[4]=null;
                n[5]=(int)(0L); o[5]=null;
                retO=((java.nio.FloatBuffer)o[1]).put(((float[])o[3]), (int)n[5], (int)n[4]);
                n[1]=(int)(2960L); o[1]=null;
                android.opengl.GLES20.glEnable((int)n[1]);
                n[3]=(int)(1L); o[3]=null;
                android.opengl.GLES20.glStencilMask((int)n[3]);
                n[4]=(int)(519L); o[4]=null;
                android.opengl.GLES20.glStencilFunc((int)n[4], (int)n[3], (int)n[3]);
                n[3]=(int)(7681L); o[3]=null;
                n[4]=(int)(7680L); o[4]=null;
                android.opengl.GLES20.glStencilOp((int)n[4], (int)n[4], (int)n[3]);
                n[3]=(int)(0L); o[3]=null;
                android.opengl.GLES20.glColorMask(n[3]!=0, n[3]!=0, n[3]!=0, n[3]!=0);
                android.opengl.GLES20.glDepthMask(n[3]!=0);
                ((io.monazite.snakes.Scene)o[67]).drawRibs();
                n[3]=(int)(1L); o[3]=null;
                android.opengl.GLES20.glColorMask(n[3]!=0, n[3]!=0, n[3]!=0, n[3]!=0);
                android.opengl.GLES20.glDepthMask(n[3]!=0);
                android.opengl.GLES20.glDisable((int)n[1]);
                o[3]=((io.monazite.snakes.Scene)o[13]).buf; n[3]=0;
                n[5]=(int)(0L); o[5]=null;
                retO=((java.nio.FloatBuffer)o[3]).position((int)n[5]);
                o[3]=retO; n[3]=0;
                o[3]=((java.nio.FloatBuffer)o[3]); n[3]=0;
                n[5]=(int)(((io.monazite.snakes.Scene)o[13]).vertex); o[5]=null;
                o[10]=((io.monazite.snakes.Scene)o[13]).buf; n[10]=0;
                n[6]=(int)(3L); o[6]=null;
                n[7]=(int)(5126L); o[7]=null;
                n[8]=(int)(0L); o[8]=null;
                n[9]=(int)(24L); o[9]=null;
                android.opengl.GLES20.glVertexAttribPointer((int)n[5], (int)n[6], (int)n[7], n[8]!=0, (int)n[9], ((java.nio.Buffer)o[10]));
                o[3]=((io.monazite.snakes.Scene)o[13]).buf; n[3]=0;
                n[5]=(int)(3L); o[5]=null;
                retO=((java.nio.FloatBuffer)o[3]).position((int)n[5]);
                o[3]=retO; n[3]=0;
                o[3]=((java.nio.FloatBuffer)o[3]); n[3]=0;
                n[5]=(int)(((io.monazite.snakes.Scene)o[13]).rgb); o[5]=null;
                o[10]=((io.monazite.snakes.Scene)o[13]).buf; n[10]=0;
                n[6]=(int)(3L); o[6]=null;
                n[7]=(int)(5126L); o[7]=null;
                n[8]=(int)(0L); o[8]=null;
                n[9]=(int)(24L); o[9]=null;
                android.opengl.GLES20.glVertexAttribPointer((int)n[5], (int)n[6], (int)n[7], n[8]!=0, (int)n[9], ((java.nio.Buffer)o[10]));
                n[3]=(int)(((io.monazite.snakes.Scene)o[13]).worldBeforeSnake); o[3]=null;
                n[5]=(int)(((io.monazite.snakes.Scene)o[13]).count); o[5]=null;
                n[6]=(int)(6L); o[6]=null;
                n[5]=(int)(((int)n[5]) / ((int)n[6])); o[5]=null;
                n[6]=(int)(((io.monazite.snakes.Scene)o[13]).worldBeforeSnake); o[6]=null;
                n[5]=(int)(((int)n[5]) - ((int)n[6])); o[5]=null;
                android.opengl.GLES20.glDrawArrays((int)n[2], (int)n[3], (int)n[5]);
                android.opengl.GLES20.glEnable((int)n[1]);
                n[2]=(int)(514L); o[2]=null;
                n[3]=(int)(1L); o[3]=null;
                android.opengl.GLES20.glStencilFunc((int)n[2], (int)n[3], (int)n[3]);
                android.opengl.GLES20.glStencilOp((int)n[4], (int)n[4], (int)n[4]);
                n[2]=(int)(0L); o[2]=null;
                android.opengl.GLES20.glDepthMask(n[2]!=0);
                n[2]=(int)(((io.monazite.snakes.Scene)o[13]).ribBias); o[2]=null;
                o[3]=((io.monazite.snakes.Scene)o[13]).original; n[3]=0;
                o[3]=((io.monazite.snakes.RuntimeCamera)o[3]).chain; n[3]=0;
                o[3]=((io.monazite.snakes.OriginalIntroCamera)o[3]).camera; n[3]=0;
                n[3]=(int)(((io.monazite.snakes.OriginalCamera.State)o[3]).mode); o[3]=null;
                pc2=(!(n[3]==0 && o[3]==null))?7908:7906; continue;
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
            } catch (Throwable caught) {
                if(pc2>=7408 && pc2<8116) {pending=caught;pc2=8152;continue;}
                throw sceneRethrow(caught);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    private int sceneDexrender_15(SceneDexRegs state,int pc2) {
        long[] n=state.n; Object[] o=state.o; long retN=state.retN; Object retO=state.retO; Throwable pending=state.pending;
        try {
        while (pc2 >= 7680 && pc2 < 8192) {
            try {
            switch(pc2) {
            case 7906: {
                pc2=7910; continue;
            }
            case 7908: {
                n[12]=(int)(1L); o[12]=null;
                pc2=7910; continue;
            }
            case 7910: {
                android.opengl.GLES20.glUniform1i((int)n[2], (int)n[12]);
                ((io.monazite.snakes.Scene)o[67]).drawRibs();
                n[2]=(int)(((io.monazite.snakes.Scene)o[13]).ribBias); o[2]=null;
                n[3]=(int)(0L); o[3]=null;
                android.opengl.GLES20.glUniform1i((int)n[2], (int)n[3]);
                n[2]=(int)(1L); o[2]=null;
                android.opengl.GLES20.glDepthMask(n[2]!=0);
                android.opengl.GLES20.glDisable((int)n[1]);
                pc2=7968; continue;
            }
            case 7950: {
                n[2]=(int)(4L); o[2]=null;
                n[1]=(int)(((io.monazite.snakes.Scene)o[13]).count); o[1]=null;
                n[3]=(int)(6L); o[3]=null;
                n[1]=(int)(((int)n[1]) / ((int)n[3])); o[1]=null;
                n[3]=(int)(0L); o[3]=null;
                android.opengl.GLES20.glDrawArrays((int)n[2], (int)n[3], (int)n[1]);
                pc2=7968; continue;
            }
            case 7968: {
                n[1]=(int)(((io.monazite.snakes.Scene)o[13]).lineCount); o[1]=null;
                pc2=((int)n[1] <= 0)?8116:7976; continue;
            }
            case 7976: {
                o[1]=((io.monazite.snakes.Scene)o[13]).lineBuf; n[1]=0;
                retO=((java.nio.FloatBuffer)o[1]).clear();
                o[1]=retO; n[1]=0;
                o[1]=((java.nio.FloatBuffer)o[1]); n[1]=0;
                o[1]=((io.monazite.snakes.Scene)o[13]).lineBuf; n[1]=0;
                o[2]=((io.monazite.snakes.Scene)o[13]).lines; n[2]=0;
                n[3]=(int)(((io.monazite.snakes.Scene)o[13]).lineCount); o[3]=null;
                n[4]=(int)(0L); o[4]=null;
                retO=((java.nio.FloatBuffer)o[1]).put(((float[])o[2]), (int)n[4], (int)n[3]);
                o[1]=((io.monazite.snakes.Scene)o[13]).lineBuf; n[1]=0;
                retO=((java.nio.FloatBuffer)o[1]).position((int)n[4]);
                o[1]=retO; n[1]=0;
                o[1]=((java.nio.FloatBuffer)o[1]); n[1]=0;
                n[2]=(int)(((io.monazite.snakes.Scene)o[13]).vertex); o[2]=null;
                o[7]=((io.monazite.snakes.Scene)o[13]).lineBuf; n[7]=0;
                n[3]=(int)(3L); o[3]=null;
                n[4]=(int)(5126L); o[4]=null;
                n[5]=(int)(0L); o[5]=null;
                n[6]=(int)(24L); o[6]=null;
                android.opengl.GLES20.glVertexAttribPointer((int)n[2], (int)n[3], (int)n[4], n[5]!=0, (int)n[6], ((java.nio.Buffer)o[7]));
                o[1]=((io.monazite.snakes.Scene)o[13]).lineBuf; n[1]=0;
                n[2]=(int)(3L); o[2]=null;
                retO=((java.nio.FloatBuffer)o[1]).position((int)n[2]);
                o[1]=retO; n[1]=0;
                o[1]=((java.nio.FloatBuffer)o[1]); n[1]=0;
                n[2]=(int)(((io.monazite.snakes.Scene)o[13]).rgb); o[2]=null;
                o[7]=((io.monazite.snakes.Scene)o[13]).lineBuf; n[7]=0;
                n[3]=(int)(3L); o[3]=null;
                n[4]=(int)(5126L); o[4]=null;
                n[5]=(int)(0L); o[5]=null;
                n[6]=(int)(24L); o[6]=null;
                android.opengl.GLES20.glVertexAttribPointer((int)n[2], (int)n[3], (int)n[4], n[5]!=0, (int)n[6], ((java.nio.Buffer)o[7]));
                n[1]=(int)(((io.monazite.snakes.Scene)o[13]).lineCount); o[1]=null;
                n[2]=(int)(6L); o[2]=null;
                n[1]=(int)(((int)n[1]) / ((int)n[2])); o[1]=null;
                n[2]=(int)(0L); o[2]=null;
                n[3]=(int)(1L); o[3]=null;
                if (hasCellRims) GLES20.glLineWidth(Math.max(1f,Math.min(3f,width/400f)));
                android.opengl.GLES20.glDrawArrays((int)n[3], (int)n[2], (int)n[1]);
                if (hasCellRims) GLES20.glLineWidth(1f);
                pc2=8116; continue;
            }
            case 8116: {
                pc2=(n[16]==0 && o[16]==null)?8136:8120; continue;
            }
            case 8120: {
                n[1]=(int)(((io.monazite.snakes.Scene)o[13]).width); o[1]=null;
                n[2]=(int)(((io.monazite.snakes.Scene)o[13]).height); o[2]=null;
                n[3]=(int)(0L); o[3]=null;
                android.opengl.GLES20.glViewport((int)n[3], (int)n[3], (int)n[1], (int)n[2]);
                pc2=8136; continue;
            }
            case 8136: {
                n[1]=(((io.monazite.snakes.Scene)o[13]).nativeFaceWorld)?1:0; o[1]=null;
                pc2=(n[1]==0 && o[1]==null)?8150:8144; continue;
            }
            case 8144: {
                ((io.monazite.snakes.Scene)o[67]).deathTerrainAfterWorld(((io.monazite.snakes.Game)o[68]));
                pc2=8150; continue;
            }
            case 8150: {
                return -1;
            }
            case 8152: {
                o[0]=pending; n[0]=0;
                pc2=(n[16]==0 && o[16]==null)?8174:8158; continue;
            }
            case 8158: {
                n[1]=(int)(((io.monazite.snakes.Scene)o[13]).width); o[1]=null;
                n[2]=(int)(((io.monazite.snakes.Scene)o[13]).height); o[2]=null;
                n[3]=(int)(0L); o[3]=null;
                android.opengl.GLES20.glViewport((int)n[3], (int)n[3], (int)n[1], (int)n[2]);
                pc2=8174; continue;
            }
            case 8174: {
                throw sceneRethrow((Throwable)o[0]);
            }
            default: throw new AssertionError("bad accepted Scene PC "+pc2);
            }
            } catch (Throwable caught) {
                if(pc2>=7408 && pc2<8116) {pending=caught;pc2=8152;continue;}
                throw sceneRethrow(caught);
            }
        }
        return pc2;
        } finally {state.retN=retN; state.retO=retO; state.pending=pending;}
    }
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r4v0 */
    /* JADX WARN: Type inference failed for: r4v1, types: [io.monazite.snakes.OrdinaryCompletionSequence] */
    /* JADX WARN: Type inference failed for: r4v8 */
    /* JADX WARN: Type inference failed for: r7v29 */
    /* JADX WARN: Type inference failed for: r7v7 */
    /* JADX WARN: Type inference failed for: r7v8 */
    @Override
    public void onDrawFrame(GL10 ignored) {
        synchronized (host) {
            Game g = host.game;
            RuntimeCamera camera = g == null ? null : g.runtimeCamera;
            int introTick = camera == null ? -1 : camera.introTick();
            OrdinaryCompletionSequence completion = g == null || !g.completionActive() ? null : g.completionScene;
            OriginalRespawnTimeline death = SisTransitionPalette.deathActive(g) ? g.respawn : null;
            Object inkOwner = completion != null ? completion : death != null ? death : camera;
            int inkTick = completion != null ? completion.updates : death == null ? introTick
                    : SisTransitionPalette.deathInkFrame(g, death);
            // During the orbit and palette flash only the pause icon remains
            // once the multiplier has faded. Reuse its full-screen texture.
            if(completion!=null && SisEffects.multiplierFrame(g)<0) {
                if(completion.phase<3) inkTick=-2;
                else if(completion.phase==5 && completion.transferQ()>=48) inkTick=-3;
            }
            boolean composite = nativeTransition(g) && prepareTransitionInk(g, inkOwner, inkTick);
            if (composite) {
                transitionPalette.sample(completion, death, introTick);
            } else if (host.screen != 3) {
                transitionPalette.reset();
                if (transitionHud != null) {
                    transitionHud.recycle();
                    transitionHud = null;
                    transitionCanvas = null;
                }
                if (transitionHudTex != 0) {
                    historyName[0] = transitionHudTex;
                    GLES20.glDeleteTextures(1, historyName, 0);
                    transitionHudTex = 0;
                }
                transitionInkOwner = null;
            }
            float light = composite || host.screen != 1 ? 0f : SisEffects.light(g) / 15f;
            GLES20.glUseProgram(program);
            GLES20.glClearColor(light, light, light, 1f);
            GLES20.glUniform1f(completionLightUniform, light);
            GLES20.glClear((ribStencil ? 1024 : 0) | 16640);
            boolean pausedHistory = host.screen == 3 && historyCamera == camera && historyNative;
            if (!pausedHistory && (historyCamera != camera || historyNative != composite)) {
                historyCamera = camera;
                historyNative = composite;
                historyTick = -1;
            }
            if (g == null || width <= 0 || height <= 0) {
                historyTick = -1;
                return;
            }
            if(host.screen==Main.INTRO && host.hud!=null && host.hud.sisMenu!=null && transitionProgram!=0) {
                host.hud.sisMenu.briefingBackground(this);
                GLES20.glViewport(0,0,width,height);
            } else releaseBriefingTile();
            boolean introHistory = !pausedHistory && camera != null && camera.opening() && historyW > 0 && historyH > 0;
            if (!pausedHistory && (!introHistory || introTick < historyTick)) historyTick = -1;
            boolean decay = introHistory && camera.introFramebufferMode() == 2 && historyTick >= 0;
            if (decay) drawHistory(composite || introTick != historyTick);
            if (host.screen!=Main.SELECT || host.selectionPreviewUnlocked()) render(g);
            if (host.screen == 1 && host.running) {
                for (OriginalPickupRetirement.Burst b : submittedBursts) g.pickupRetirements.submitted(b);
            }
            int mode = composite ? transitionPalette.mode() : 0;
            int step = composite ? transitionPalette.step() : 0;
            if (composite) {
                drawTransitionTexture(transitionHudTex, 9, 0);
                if (mode != 0) {
                    captureHistory(introTick);
                    drawTransitionTexture(historyTex, mode, step);
                }
            }
            if (introHistory) captureHistory(introTick);
        }
    }
    private static final class SceneDexRegs {
        int bodyBandCount, bodyBandOrdinal; // Fresh state for each reconstructed legacy snake draw.
        final long[] n;
        final Object[] o;
        long retN;
        Object retO;
        Throwable pending;
        SceneDexRegs(int count){n=new long[count];o=new Object[count];}
    }
    @SuppressWarnings("unchecked")
    private static <E extends Throwable> RuntimeException sceneRethrow(Throwable value) throws E {
        throw (E)value;
    }
}
