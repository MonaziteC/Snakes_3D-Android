package io.monazite.snakes;

import static java.lang.Math.*;

import java.io.*;
import java.util.*;

/** Pure Java simulation. Locations are packed as (side * size + row) * size + column. */
final class Game {
  interface Audio {
    void play(String id);
  }

  static final class Rule {
    int id, point, initial, amount, hits, progress, pickupBorn;
    char mode;
    String to;
    boolean on;
    float deadline;
  }

  final ArrayList<Rule> rules = new ArrayList<>();
  final ArrayList<Integer> foes = new ArrayList<>();
  final Random rng;
  final Audio sound;
  final int n, area, dirs, limit, target, base, spawn;
  final int[] tier = new int[4], pools = new int[32];
  final int startDir, pathAward, neutral, rawMode;
  final boolean doubleSided;
  int levelCamera=7;
  RuntimeCamera runtimeCamera;
  boolean ordinaryCompletionEnabled;
  OrdinaryCompletionSequence completionScene;
  boolean completionActive(){return completionScene!=null&&completionScene.active();}
  int[] override;
  int[][] routes;
  int units, grow, currentQ, targetQ, ticks;
  int curvedWallFrom=-1,curvedWallTo=-1;
  int presentationHardWallTick = -100; // read only by Android display
  // Native state 5 advances CLevel pickups even while the stage HUD/controls
  // are held. It is a fixed callback clock, not a render or per-snake clock.
  private int pickupWorldUpdates;
  final OriginalPickupRetirement pickupRetirements=new OriginalPickupRetirement();
  int pickupVisualAge(Rule r) {return pickupWorldUpdates-r.pickupBorn+1;}
  int pickupVisualAge(Drop d) {return pickupWorldUpdates-d.pickupBorn+1;}
  boolean fill, timedOut;
  static final float HZ = 1000000f / 46874f;
  static final int[] VALUE = {5, 200, 5, 200, 5, 100, 100, 100, 0, 5, 0, 0, 5};
  final ArrayList<Drop> drops = new ArrayList<>();

  static class Drop {
    int pos, type, ttl, pickupBorn;
  }

  int[] style, body = new int[256], colors, fx = new int[32], fxType = new int[32];
  float[] fxTime = new float[32], fxDuration = new float[32];
  byte[] map;
  int head,
      length,
      goal = 4,
      heading,
      score,
      lives = 3,
      multi = 1,
      progress,
      nameId = 353,
      hint,
      letters,
      nokia,
      power;
  int queue, second, flash, notice, fxIdx;
  int turnEvents, forcedTurnEvents, lastRelativeTurn, lastTurnHeading;
  static final int TURN_NONE=0, TURN_HOLE=1, TURN_OUTSIDE=2;
  int lastTurnSuppression;
  int queueOwner=-1, secondOwner=-1;
  private boolean queueTouchFinished,secondTouchFinished;
  // Only homogeneous touch bursts extend the established two-slot policy.
  // Direction is implicit in the tail; preserve each OS owner's release state.
  private final int[] repeatOwner=new int[2];
  private final boolean[] repeatFinished=new boolean[repeatOwner.length];
  private int repeats;
  final OriginalDeathFlow death=new OriginalDeathFlow();
  OriginalRespawnTimeline respawn;
  boolean respawnHidesSnake(){return death.bareExplosion() && (respawn==null||respawn.state!=5||respawn.phase==0);}
  boolean dying(){return death.active();}
  boolean launching, bonus, training, done, over, boost, brake, wait, ending, gotNokia;
  private boolean automaticStartPending;
  float energy = 100,
      fuel = 100,
      shield,
      time,
      clock, visualClock,
      angle,
      frac,
      speed,
      enemyClock,
      invulnerable,
      toast,
      flip,
      peek, hitTint;

  Game(InputStream board, InputStream script, String name, Audio audio) throws IOException {
    this(board, script, name, audio, new Random());
  }

  Game(InputStream board, InputStream script, String name, Audio audio, Random random)
      throws IOException {
    rng = random;
    sound = audio;
    bonus = name.startsWith("bonus");
    training = name.startsWith("intro");
    ending = name.equals("level-37");
    try (DataInputStream in = new DataInputStream(new BufferedInputStream(board))) {
      n = in.readUnsignedShort();
      area = n * n;
      spawn = in.readUnsignedShort();
      dirs = in.readUnsignedShort() * 2;
      limit = in.readUnsignedShort();
      target = max(1, in.readUnsignedShort());
      base = in.readUnsignedShort();
      int code = in.readUnsignedShort();
      // CSnakeBody::reset and CLevel::direction use different enums for the two grids.
      int dir =
          dirs == 4
              ? (code == 1 ? 1 : code == 2 ? 3 : code == 8 ? 0 : 2)
              : (code == 130
                  ? 0
                  : code == 132 ? 1 : code == 131 ? 2 : code == 133 ? 4 : code == 134 ? 5 : 3);
      startDir = (dir + (spawn / area == 0 ? dirs / 2 : 0)) % dirs;
      for (int i = 0; i < 4; i++) tier[i] = in.readUnsignedShort();
      pathAward = in.readUnsignedShort();
      for (int i = 0; i < 32; i++) pools[i] = in.readUnsignedByte();
      neutral = (int) ((((long) base * 4096 * 0x6666) >> 18) * 0xcccc >> 18);
      map = new byte[area * 2];
      in.readFully(map);
      int count = in.readUnsignedShort();
      routes = new int[count][];
      style = new int[count];
      override = new int[count];
      Arrays.fill(override, -1);

      for (int i = 0; i < count; i++) {
        int[] line = routes[i] = new int[in.readUnsignedShort()];
        for (int j = 0; j < line.length; j++) line[j] = in.readUnsignedShort();

        int type = tile(line[0]);
        if (type == 8 || type == 9) foes.add(line[0]);
      }
      colors = new int[area * 2];
      for (int i = 0; i < colors.length; i++)
        colors[i] =
            (in.readUnsignedByte() << 16) | (in.readUnsignedByte() << 8) | in.readUnsignedByte();
      rawMode = in.readUnsignedByte();
      doubleSided = in.readUnsignedByte() != 0;
    }
    try (BufferedReader reader = new BufferedReader(new InputStreamReader(script, "UTF-8"))) {
      for (String l; (l = reader.readLine()) != null; ) {
        l = l.replaceAll("\\s+", "").replaceAll(";.*", "");
        if (l.startsWith("n:0x")) nameId = Integer.decode(l.substring(2)) & 4095;
        if (l.startsWith("T1:0x")) hint = Integer.decode(l.substring(3)) & 4095;
        if (l.startsWith("p:") || l.startsWith("s:")) {
          String[] s = l.substring(2).split(",");
          (l.charAt(0) == 'p' ? style : override)[Integer.parseInt(s[0])] = Integer.parseInt(s[1]);
        }
        if (l.isEmpty() || !Character.isDigit(l.charAt(0))) continue;
        String[] a = l.replace(",s0", ",s,0").split(",");
        if (a.length < 6) continue;
        Rule r = new Rule();
        r.id = Integer.parseInt(a[0]);
        r.point = a[1].equals("x") ? -1 : Integer.parseInt(a[1]);
        r.initial = Integer.parseInt(a[2]);
        r.to = a[3];
        r.mode = a[4].charAt(0);
        r.amount = Integer.parseInt(a[5]);
        if (r.point >= routes.length) r.point = -1;
        rules.add(r);
      }
    }
    for (Rule r : rules) if (r.initial == 1) activate(r, 0);
    if (rules.isEmpty())
      for (int j = 0; j < routes.length; j++) {
        Rule r = new Rule();
        r.point = j;
        r.to = "x";
        r.on = true;
        rules.add(r);
      }
    time = limit;
    reset();
    refreshDrops(true);
  }

  int idx(int x, int z, int side) {
    return side * area + ((z % n + n) % n) * n + (x % n + n) % n;
  }

  boolean edgeMode() { return doubleSided && !training && (rawMode == 3 || rawMode == 7); }
  boolean onMap(int p) { return p >= 0 && p < 2 * area; }
  private int edgeSpan() { return n + 2; }
  private int edgeArea() { return edgeSpan() * edgeSpan(); }

  int coordinate(int x, int z, int side) {
    if (x >= 0 && z >= 0 && x < n && z < n) return side*area+z*n+x;
    if (!edgeMode() || x < -1 || z < -1 || x > n || z > n || side < 0 || side > 1)
      throw new IllegalArgumentException("coordinate outside the native edge apron");
    return 2*area+side*edgeArea()+(z+1)*edgeSpan()+x+1;
  }

  int face(int p) { return onMap(p) ? p / area : (p-2*area)/edgeArea(); }
  int gridX(int p) { return onMap(p) ? p % n : ((p-2*area)%edgeArea())%edgeSpan()-1; }
  int gridZ(int p) { return onMap(p) ? (p % area) / n : ((p-2*area)%edgeArea())/edgeSpan()-1; }
  int tile(int p) { return onMap(p) ? map[p]-1 : -1; } // native 37f1c returns no flags outside.
  int edgeProjectedNext(int p,int selected,int committed) {
    // The Android chart staggers odd rows to the right on BOTH faces.
    // On the curved underside, negating a raw hex step after the odd-row
    // offset has been applied alternates +0.5 and -1.5 columns on a diagonal.
    // Step in world headings on the shared chart, then map the face back.
    boolean undersideHex=rawMode==7&&dirs==6&&face(p)==0;
    int side=undersideHex?1:face(p);
    int[] raw=dirs==4 ? OriginalSignedEdgeStep.S_CANON : OriginalSignedEdgeStep.H_CANON;
    int si=Math.floorMod(selected+(side==0?dirs/2:0),dirs);
    int ci=Math.floorMod(committed+(side==0?dirs/2:0),dirs);
    OriginalSignedEdgeStep.Step step=OriginalSignedEdgeStep.step(rawMode,dirs==6,n,n,
        new OriginalSignedEdgeStep.Pos(gridX(p),gridZ(p),side),
        -1,raw[ci],raw[si],false);
    int destFace=step.target().face();
    return coordinate(step.target().x(),step.target().z(),undersideHex?1-destFace:destFace);
  }

  // CLevel placement 0x35bc0..0x35c1c: x+=2048 on odd rows,
  // and raw grid Q12 z is multiplied by 3547 then shifted right 12.
  float gridRowSpacing() { return dirs == 6 ? 3547 / 4096f : 1f; }

  float gridRowOffset(int row) { return dirs == 6 ? (row & 1) * .5f : 0f; }

  float x(int p) {
    return gridX(p) + gridRowOffset(gridZ(p));
  }

  float z(int p) {
    return gridZ(p) * gridRowSpacing();
  }

  float delta(float v, float span) {
    return v - round(v / span) * span;
  }

  float dx(int p, int q) {
    return edgeMode() ? x(p)-x(q) : delta(x(p) - x(q), n);
  }

  float dz(int p, int q) {
    return edgeMode() ? z(p)-z(q) : delta(z(p) - z(q), n * gridRowSpacing());
  }

  int next(int p, int d) {
    int x = gridX(p), z = gridZ(p);
    d = (d + dirs) % dirs;
    if (d == 0) x++;
    else if (d == dirs / 2) x--;
    else {
      if (dirs == 6) x += (z & 1) - (d == 2 || d == 4 ? 1 : 0);
      z += d < dirs / 2 ? 1 : -1;
    }
    return idx(x, z, face(p));
  }

  static final class WhiteDraw {
    final int cell,type,scaleQ12,rgb444,angleQ12;
    final long generation;
    WhiteDraw(int cell,int type,int scaleQ12,int rgb444,long generation,int angleQ12){
      this.cell=cell;this.type=type;this.scaleQ12=scaleQ12;this.rgb444=rgb444;
      this.generation=generation;this.angleQ12=angleQ12;
    }
  }
  private OriginalWhiteOccupancy white;
  void enableOriginalWhitePreview(String level) {
    if(white==null){white=new OriginalWhiteOccupancy(this,level);white.reset();}
  }
  WhiteDraw[] whiteDrawSnapshot(){return white==null?null:white.drawSnapshot();}
  int nativeRouteFloorColor(int cell){return white==null?-1:white.floorColor(cell);}
  boolean nativeWhiteSwitch(Rule r){return white!=null&&white.isSwitch(r);}

  private int previousCommittedHead = -1;
  // Visual-only committed endpoint; a failed move or reset cannot reuse an older leg.
  int presentationLegFrom = -1;
  // Visual-only retained cell positions. Collisions, turn queues, score and
  // quarter-step growth still use body/units, never this history.
  private final int[] presentationBody=new int[18];
  private int presentationBodyHead,presentationBodySize;
  private void resetPresentationBody(int cell) {
    presentationBodyHead=0;presentationBodySize=1;presentationBody[0]=cell;
  }
  int presentationBodyCell(int offset) {
    if(offset<0||offset>=presentationBodySize)return -1;
    return presentationBody[(presentationBodyHead+presentationBody.length-offset)%presentationBody.length];
  }
  private boolean adjacentPresentationCells(int from,int to) {
    if(!onMap(from)||!onMap(to)||face(from)!=face(to)||gap(from)||gap(to))return false;
    int x=abs(gridX(from)-gridX(to)),z=abs(gridZ(from)-gridZ(to));
    if(dirs==4)return (rawMode==2||rawMode==7)&&x+z==1;
    // On the staggered hex grid a diagonal neighbour is half a column away.
    return rawMode==7&&dirs==6&&(z==0?x==1:z==1&&abs(dx(from,to))==.5f);
  }
  private void recordPresentationBody(int from,int to) {
    if(presentationBodyCell(0)!=from||!adjacentPresentationCells(from,to)) {
      resetPresentationBody(to);
      return;
    }
    presentationBodyHead=(presentationBodyHead+1)%presentationBody.length;
    presentationBody[presentationBodyHead]=to;
    presentationBodySize=min(presentationBodySize+1,presentationBody.length);
  }


  // Include the older end of the last leg and its neighbour for the tail
  // tangent. Never join the trail across a reset, gap, flip or failed move.
  int curvedPresentationLength() {
    if(rawMode!=7||length<2||presentationBodySize<length||presentationLegFrom!=body[1]
        ||head!=presentationBodyCell(0))return 0;
    for(int i=0;i<length;i++)if(body[i]!=presentationBodyCell(i))return 0;
    return presentationBodySize;
  }

  final OriginalWordHud wordHud=new OriginalWordHud();

  SisEffects sisFX;

  void reset() {
    SisEffects.reset(this);
    wordHud.clearAnimation();
    pickupRetirements.reset();
    previousCommittedHead = -1;
    presentationLegFrom = -1;
    head = spawn;
    resetPresentationBody(head);
    length = 1;
    units = 5;
    launchingGrowth = true;
    grow = 0;
    fill = false;
    goal = 4;
    currentQ = 4096;
    targetQ = neutral;
    ticks = 0;
    presentationHardWallTick = -100;
    curvedWallFrom=curvedWallTo=-1;
    body[0] = head;
    energy = units;
    fuel = 100;
    clearTurns();
    turnEvents=forcedTurnEvents=lastRelativeTurn=lastTurnHeading=0;
    lastTurnSuppression=TURN_NONE;
    shield = 0;
    invulnerable = .3f;
    heading = startDir;
    int tail = head;
    for (int i = 1; i < 2; i++) {
      tail = next(tail, heading + dirs / 2);
      if (wall(tail) || gap(tail)) break;
      body[length++] = tail;
    }

    angle = heading * stepAngle();
    frac = 1;
    flip = peek = 0;
    launching = true;
    wait = true;
    automaticStartPending=true;
    boost = brake = false;
    if(white!=null)white.reset();
  }

  float stepAngle() {
    return (float) (2 * PI / dirs);
  }

  boolean wall(int p) {
    return tile(p) == 0 || tile(p) == 1;
  }

  boolean solid(int p) {
    return tile(p) == 1;
  }

  // Some maps store a single mask for a hole through the whole board.
  boolean gap(int p) {
    return onMap(p) && (tile(p) == 7 || tile((p + area) % (2 * area)) == 7);
  }

  int landing(int from, int to) {
    if (!training && !gap(from) && gap(to)) return (to + area) % (2 * area);
    return to;
  }

  void activate(Rule r, int depth) {
    if (depth > 30) return;
    if (r.initial == 2) return;
    if (r.mode == 'a' && ++r.hits < r.amount) return;
    r.hits = 0;
    r.progress = 0;
    r.on = true;
    r.deadline = clock + r.amount;
    r.pickupBorn = pickupWorldUpdates;
    if(white!=null)white.rule(r,true);
    if (r.point < 0 && r.mode != 't') fire(r, depth + 1);
  }

  void fire(Rule r, int depth) {
    r.on = false;
    r.progress = 0;
    if(white!=null)white.rule(r,false);
    if (depth > 30 || r.to.equals("x") || r.to.isEmpty()) return;
    String[] refs = r.to.replaceAll("[^0-9:]", "").split(":");
    if (refs.length == 0) return;
    int choose = r.to.startsWith("|") ? rng.nextInt(refs.length) : -1;
    for (int i = 0; i < refs.length; i++)
      if ((choose < 0 || choose == i) && refs[i].length() > 0) {
        int id = Integer.parseInt(refs[i]);
        for (Rule q : rules) if (q.id == id) activate(q, depth + 1);
      }
  }

  Rule active(int loc) {
    for (Rule r : rules) if (r.on && r.point >= 0 && routes[r.point][r.progress] == loc) return r;
    return null;
  }

  // Both ends carry the same 0x100000 flag. Entry via a middle tile cannot complete the path.
  Rule pathAt(int loc) {
    Rule r = active(loc);
    if (r != null) return r;
    for (Rule q : rules)
      if (q.on && q.point >= 0 && q.progress == 0) {
        int[] a = routes[q.point];
        if (a.length > 1 && a[a.length - 1] == loc) {
          for (int i = 0; i < a.length / 2; i++) {
            int v = a[i];
            a[i] = a[a.length - 1 - i];
            a[a.length - 1 - i] = v;
          }
          return q;
        }
      }
    return null;
  }

  // SIS 4397c–439cc arms a partial traversal on a middle tile, and
  // 43758–437a8 ends it at an endpoint without arming a fresh run.
  // Only apply to one unambiguous, active route on one face. Shared paths
  // need native trigger/occupancy ownership and are left unchanged.
  private Rule partialEndpoint(int from,int to) {
    if (!onMap(from) || !onMap(to) || face(from)!=face(to) || tile(from)!=4) return null;
    int type=tile(to);
    if(type!=5 && type!=6)return null;
    Rule result=null;
    int routesTouching=0;
    for(Rule q:rules)if(q.on && q.point>=0) {
      int[] path=routes[q.point];
      if(path.length==0)continue;
      boolean fromIn=false,toIn=false,fromMiddle=false;
      for(int i=0;i<path.length;i++) {
        if(path[i]==from){fromIn=true; if(i>0&&i<path.length-1)fromMiddle=true;}
        if(path[i]==to)toIn=true;
      }
      if(fromIn||toIn)routesTouching++;
      if(q.progress==0 && fromMiddle && (to==path[0]||to==path[path.length-1]))result=q;
    }
    return routesTouching==1?result:null;
  }

  void turn(int d){turn(d,-1);}

  boolean turn(int d,int owner) {
    if(dying())return false;
    if(queue==0){queue=d;queueOwner=owner;queueTouchFinished=false;}
    else if(owner>=0&&queueOwner>=0&&secondOwner>=0&&queue==d&&second==d){
      if(repeats==repeatOwner.length)return false;
      repeatOwner[repeats]=owner;repeatFinished[repeats++]=false;
    }else{
      // Preserve latest-tail correction for a direction change or physical
      // key. A new steering intent can displace the remaining touch burst.
      second=d;secondOwner=owner;secondTouchFinished=false;repeats=0;
    }
    wait=false;
    return true;
  }

  void clearTurns(){
    queue=second=0;queueOwner=secondOwner=-1;
    queueTouchFinished=secondTouchFinished=false;
    repeats=0;
  }

  /** A non-final pointer can complete before another finger's stream is canceled. */
  void finishTouchPointer(int owner){
    if(owner<0)return;
    if(queueOwner==owner)queueTouchFinished=true;
    if(secondOwner==owner)secondTouchFinished=true;
    for(int i=0;i<repeats;i++)if(repeatOwner[i]==owner)repeatFinished[i]=true;
  }

  /** Final successful ACTION_UP commits pending pulses from this touch stream.
   * The OS may reuse exactly the same pointer IDs for the next stream. */
  void finishTouchTurns(){
    if(queueOwner>=0)queueTouchFinished=true;
    if(secondOwner>=0)secondTouchFinished=true;
    for(int i=0;i<repeats;i++)repeatFinished[i]=true;
  }

  void cancelTouchTurns(){
    int kept=0;
    for(int i=0;i<repeats;i++)if(repeatFinished[i]){
      repeatOwner[kept]=repeatOwner[i];repeatFinished[kept++]=true;
    }
    repeats=kept;
    if(secondOwner>=0&&!secondTouchFinished)takeRepeatOrClearSecond();
    if(queueOwner>=0&&!queueTouchFinished)shiftTurns();
  }

  private void takeRepeatOrClearSecond(){
    if(repeats==0){second=0;secondOwner=-1;secondTouchFinished=false;return;}
    secondOwner=repeatOwner[0];secondTouchFinished=repeatFinished[0];
    if(--repeats!=0){repeatOwner[0]=repeatOwner[1];repeatFinished[0]=repeatFinished[1];}
  }

  private void shiftTurns(){
    queue=second;queueOwner=secondOwner;queueTouchFinished=secondTouchFinished;
    takeRepeatOrClearSecond();
  }

  void say(int id) {
    notice = id;
    toast = 1.25f;
  }

  void effect(int p, int type) {
    int j = fxIdx++ % fx.length;
    fx[j] = p;
    fxType[j] = type;
    fxTime[j] = fxDuration[j] = .55f;
  }

  // Original body stores samples at quarter-cell intervals in a 64-entry ring.
  void segment() {
    if (fill || grow > 0) {
      units = min(63, units + 1);
      if (units == 63) fill = false;
      if (grow > 0) grow--;
    } else if (units < 15 && launchingGrowth) units++;
    if (units >= 15) launchingGrowth = false;
    energy = units;
    goal = max(1, (units + 3) / 4);
  }

  boolean launchingGrowth;

  void hit(int amt) {
    if (dying() || shield > 0 || invulnerable > 0) return;
    flash = 8;
    hitTint=8f/60;
    invulnerable = .22f;
    if (fill) {
      fill = false;
      return;
    }
    if (units > 4) amt = min(amt, units - 4);
    units -= amt;
    energy = units;
    currentQ = 2048;
    goal = max(1, (units + 3) / 4);
    length = min(length, goal);
    if (units < 4) {
      say(393);
      die();
    }
  }

  void die() {
    if(done||over||!death.begin())return;
    clearTurns();
    boost=brake=false;
    peek=0;
  }

  private void advanceDeath() {
      if(death.state==OriginalDeathFlow.SHRINK){
        units=OriginalDeathFlow.shrinkLength(units);
        energy=units;
        goal=max(1,(units+3)/4);
        length=min(length,goal);
        if(units>1)return;
        death.startExplosion();
        sound.play("die2_1");
      }
      if(death.advanceExplosion()) {
        multi=1;
        power=0;
        --lives;
        int currentOffset=runtimeCamera==null?0:runtimeCamera.chain.camera.view.f1b4;
        respawn=new OriginalRespawnTimeline(lives,currentOffset);
      }
  }

  void continueRespawnAfterLevelLoad(Game previous) {
    OriginalRespawnTimeline handoff=previous.respawn;
    if(handoff==null||handoff.state!=5||handoff.phase!=0||previous.lives<=0||rng!=previous.rng)
      throw new IllegalStateException("not the native same-level reload boundary");
    score=previous.score;
    lives=previous.lives;
    letters=previous.letters;
    nokia=previous.nokia;
    gotNokia=previous.gotNokia;
    wordHud.nokia.collected=previous.wordHud.nokia.collected;
    ordinaryCompletionEnabled=previous.ordinaryCompletionEnabled;
    respawn=handoff;
    death.state=OriginalDeathFlow.ENGINE_DEATH;
    death.fade=previous.death.fade;
  }

  private void advanceRespawn() {
    respawn.dispatch();
    if(respawn.state==7){
      over=true;
      respawn=null;death.reset();
    }else if(respawn.resetSnake){
      reset();time=limit;timedOut=false;
    }else if(respawn.startLevelClock){
      time=limit;
      respawn=null;death.reset();
    }
  }

  void use() {
    if(dying())return;
    if (power == 0) return;
    if (power == 1) {
      effect(head,4);
      shield = 160f / HZ;
      say(385);
      sound.play("invincible1_2");
    } else {
      if (power == 2) {
        effect(head,5);
        previousCommittedHead = -1;
        presentationLegFrom = -1;
        head = coordinate(gridX(head),gridZ(head),1-face(head));
        effect(head,5);
        flip = .45f;
        say(387);
        sound.play("tunnel2_2");
      } else {
        effect(head,6);
        for (int i = 0; i < area; i++) {
          int p = rng.nextInt(area) + face(head) * area;
          if (!wall(p) && !gap(p)) {
            head = p;
            break;
          }
        }
        effect(head,6);
        say(388);
        sound.play("hyperspace2_2");
      }
      length = 1;
      body[0] = head;
      resetPresentationBody(head);
      invulnerable = 1;
    }
    power = 0;
  }

  void reward(int points) {
    int v = points * multi;
    score += v;
    progress += points;
  }

  // Block 3d350 loads the initial count. At 38de8 the refill probability is inclusive.
  void refreshDrops(boolean initial) {
    if (training || ending) return;
    for (int type = 0; type < 8; type++) {
      int i = type * 4;
      if (pools[i + 1] == 0) continue;
      int count = 0;
      for (Drop d : drops) if (d.type == type) count++;
      int want = pools[i];
      if (!initial && count >= want && count < pools[i + 1] && rng.nextInt(100) <= pools[i + 2])
        want = count + 1;
      while (count++ < min(want, pools[i + 1])) {
        int selected = -1, hits = 0;
        boolean predefined = false;
        for (int p = 0; p < map.length; p++)
          if (tile(p) == 16 + type) {
            predefined = true;
            break;
          }
        for (int p = 0; p < map.length; p++) {
          if ((predefined ? tile(p) != 16 + type : tile(p) != -1 || p / area != face(head))
              || gap(p)
              || p == head) continue;
          boolean busy = false;
          for (Drop d : drops) if (d.pos == p) busy = true;
          for (int k = 1; k < length; k++) if (body[k] == p) busy = true;
          if (!busy && rng.nextInt(++hits) == 0) selected = p;
        }
        if (selected < 0) break;
        Drop d = new Drop();
        d.type = type;
        d.pos = selected;
        d.ttl = pools[i + 3] * 20;
        d.pickupBorn = pickupWorldUpdates;
        drops.add(d);
        if(white!=null)white.added(d);
      }
    }
  }

  void pickup(int s, int value) {
    SisEffects.award(this,value);
    reward(value);
    sound.play("pickup1_2");
    switch (s) {
      case 1:
        fill = true;
        say(390);
        break;
      case 2:
        fuel = min(100, fuel + 10);
        say(391);
        break;
      case 3:
        fuel = 100;
        say(392);
        break;
      case 4:
        say(386);
        break;
      case 5:
        power = 1;
        say(385);
        break;
      case 6:
        power = 2;
        say(387);
        break;
      case 7:
        power = 3;
        say(388);
        break;
      default:
        grow = 1;
        say(389);
    }
  }

  void collect(Rule r) {
    int[] line = routes[r.point];
    int loc = line[r.progress], t = tile(loc);
    OriginalWhiteOccupancy.Item item=white==null?null:white.slots.get(loc);
    if(white!=null&&!white.permitPickup(r,loc))return;
    if(item!=null&&item.type==OriginalWhiteOccupancy.SWITCH&&item.owner==r){
      pickupRetirements.addPlate(item,face(loc));
    }else if(!training&&runtimeCamera!=null&&line.length==1&&t>=24&&t<=34){
      pickupRetirements.addLetter(loc,t,OriginalEnergyPose.angle(pickupVisualAge(r)),face(loc));
    }else if(line.length==1||white==null){
      effect(loc,0);
    }
    // Multi-cell score is a ground event. A real white CPickup burst has
    // already been enqueued by position commit, never by route bookkeeping.
    if (line.length > 1) {
      int stageValue=tier[min(3, units >> 4)];
      SisEffects.award(this,stageValue);
      reward(stageValue);
      sound.play("ppath_collect3_1");
      if (++r.progress < line.length) return;
      SisEffects.award(this,pathAward);
      reward(pathAward);
      multi++;
      SisEffects.finishPath(this);
      sound.play("ppath_comp1_3");
    } else if (t >= 24 && t <= 29) {
      letters |= 1 << (t - 24);
      wordHud.hit(t,letters);
      if (override[r.point] >= 0) reward(override[r.point]);
      sound.play(letters == 63 ? "word_complete1_1" : "take_lead1_1");
    } else if (t >= 30 && t <= 34) {
      wordHud.hit(t,letters);
      nokia = t - 30 == nokia ? nokia + 1 : (t == 30 ? 1 : 0);
      gotNokia = true;
      if (override[r.point] >= 0) reward(override[r.point]);
      if (nokia == 5) {
        score += 5000;
        nokia = 0;
        sound.play("word_complete1_1");
      } else sound.play("take_lead1_1");
    } else if (t == 35) {
      lives++;
      if (override[r.point] >= 0) reward(override[r.point]);
      sound.play("extra_life1_1");
    } else {
      int s = style[r.point];
      pickup(s, override[r.point] >= 0 ? override[r.point] : VALUE[s]);
    }
    fire(r, 0);
    for (Rule cancel : rules)
      if (cancel.initial == 2 && cancel.point == r.point && cancel.to.startsWith("~"))
        for (String id : cancel.to.substring(1).split(":"))
          if (!id.isEmpty()) for (Rule q : rules) if (q.id == Integer.parseInt(id)) {
            q.on = false;
            if(white!=null)white.rule(q,false);
          }
  }

  void checkCompletion() {
    if (done || over || dying() || training || ending) return;
    if (bonus ? time <= 0 : progress >= target) {
      done = true;
      score += (int) ceil(time) * 10;
      sound.play("level_complete2_1");
      if(ordinaryCompletionEnabled&&!bonus&&runtimeCamera!=null)
        completionScene=new OrdinaryCompletionSequence(time,score,runtimeCamera.chain.camera.view.f1b4,limit);
    }
  }

  void encounter(int i) {
    if (invulnerable > 0) return;
    if (shield > 0) {
      effect(foes.get(i), 3);
      foes.set(i, -1);
      reward(200);
      sound.play("break_wall3_2");
    } else {
      hit(1);
      if (!wait && !over && units <= 4) die();
    }
  }

  // SIS 42c58..42cc0 overwrites pending heading on the forced vertical step.
  int forcedTurnReason(){
    if(!training&&doubleSided&&gap(head))return TURN_HOLE;
    return edgeMode()&&!onMap(head)?TURN_OUTSIDE:TURN_NONE;
  }

  void move() { move(true); }

  private void move(boolean consumeTurn) {
    presentationLegFrom = -1;
    if(dying())return;
    int sourceHeading = heading;
    int forcedTurn=forcedTurnReason();
    if (consumeTurn && queue != 0) {
      lastTurnSuppression=forcedTurn;
      if(forcedTurn==TURN_NONE){
        heading = TouchControls.worldHeading(heading, queue, face(head), dirs);
        turnEvents++;lastRelativeTurn=queue;lastTurnHeading=heading;
      }else forcedTurnEvents++;
      shiftTurns();
    }
    // SIS 42c58–42ca8: evaluate the current aperture, not the candidate.
    boolean useOriginalAperture = !training && doubleSided;
    boolean currentAperture = forcedTurn==TURN_HOLE;
    // The forced-step heading was kept at sourceHeading above (body +16 = committed +8).
    int p = edgeMode() ? edgeProjectedNext(head, heading, sourceHeading) : next(head,heading);
    // Aperture intent has priority over geometric boundary intent, like opcode 8192 at 42d20.
    if (currentAperture && previousCommittedHead >= 0 && face(previousCommittedHead)==face(head))
      p = coordinate(gridX(head),gridZ(head),1-face(head));
    boolean naturalVertical = face(p) != face(head);
    boolean curvedSolidContact=false;
    if (wall(p)) {
      boolean solid = solid(p);
      sound.play(solid ? "solid_wall4_2" : "break_wall3_2");
      if(solid){
        presentationHardWallTick=ticks;
        if(rawMode==7){curvedWallFrom=curvedWallTo=-1;curvedSolidContact=true;}
      }
      hit(solid ? 16 : 2);
      if (wait || over || dying()) return;
      if (!solid) {
        effect(p, 1);
        map[p] = 0;
      } else {
        if (naturalVertical) return; // no in-plane substitute for this vertical attempt
        for (int k = 1; k <= dirs / 2; k++) {
          int d = heading + k;
          if (wall(edgeMode()?edgeProjectedNext(head,d,sourceHeading):next(head,d))) d = heading - k;
          int candidate=edgeMode()?edgeProjectedNext(head,d,sourceHeading):next(head,d);
          if (!wall(candidate)) {
            heading = (d + dirs) % dirs;
            p = candidate;
            naturalVertical = face(p) != face(head);
            break;
          }
        }
        if (wall(p)) return;
      }
    }
    if (!useOriginalAperture && landing(head, p) != p) {
      effect(p,5);
      p = landing(head, p);
      effect(p,5);
      flip = .45f;
      sound.play("tunnel2_2");
      say(387);
    }
    for (int i = 0; i < length - (length >= goal ? 1 : 0); i++)
      if (body[i] == p) {
        die();
        return;
      }
    if (length < goal) length++;
    System.arraycopy(body, 0, body, 1, length - 1);
    previousCommittedHead = head;
    if(!naturalVertical)presentationLegFrom=head;
    if (naturalVertical) {
      heading = OriginalHoleStep.onDestinationFace(heading, face(head), face(p), dirs);
      flip = .45f; // existing visual transition; not an activated Tunnel item
    }
    body[0] = head = p;
    recordPresentationBody(previousCommittedHead,head);
    if(curvedSolidContact&&!naturalVertical){curvedWallFrom=previousCommittedHead;curvedWallTo=head;}
    else if(rawMode==7){curvedWallFrom=curvedWallTo=-1;}
    if(white!=null){
      OriginalWhiteOccupancy.Item released=white.touch(previousCommittedHead,head);
      if(released!=null)pickupRetirements.addPlate(released,face(head));
    }
    if (tile(head) == 2) targetQ = min(24576, targetQ + 2048);
    else if (tile(head) == 3) targetQ = 2048;
    else if (targetQ < neutral) targetQ = min(neutral, targetQ + 512);
    else if (targetQ > neutral) {
      targetQ -= 512;
      if (targetQ < 4096) targetQ = neutral;
    }
    Rule partial=partialEndpoint(previousCommittedHead,head);
    Rule r = partial==null?pathAt(head):null;
    for (Rule q : rules)
      if (q.on && q.progress > 0 && q != r) {
        q.progress = 0;
        multi = 1;
      }
    if (r != null) collect(r);
    else if (partial!=null) {
      reward(tier[min(3, units >> 4)]);
      sound.play("ppath_collect3_1");
    }
    else if (tile(head) == 4) {
      for (Rule q : rules)
        if (q.on && q.point >= 0 && routes[q.point].length > 1) {
          boolean found = false;
          for (int p0 : routes[q.point])
            if (p0 == head) {
              found = true;
              break;
            }
          if (found) {
            reward(tier[min(3, units >> 4)]);
            sound.play("ppath_collect3_1");
            break;
          }
        }
    }
    for (int i = drops.size() - 1; i >= 0; i--) {
      Drop d = drops.get(i);
      if (d.pos == head) {
        drops.remove(i);
        if(white!=null)white.removed(d);
        effect(head, 0);
        pickup(d.type, VALUE[d.type]);
        refreshDrops(false);
        break;
      }
    }

    for (int i = 0; i < foes.size(); i++)
      if (foes.get(i) == head) {
        encounter(i);
        break;
      }
    if (!done && !training && !bonus && !ending) {
      boolean left = false;
      for (Rule q : rules)
        if (q.on && (q.point < 0 || tile(routes[q.point][0]) != 8 && tile(routes[q.point][0]) != 9))
          left = true;
      if (!left && progress < target) {
        for (Rule q : rules)
          if (q.initial == 1 && q.point >= 0 && tile(routes[q.point][0]) < 24) activate(q, 0);
      }
    }
    checkCompletion();
  }

  void seekers() {
    for (int i = 0; i < foes.size(); i++) {
      int f = foes.get(i), destination = head;
      if (f < 0) continue;
      boolean thief = isThief(i);
      if (f / area != face(head) && !thief) continue;
      if (thief) {
        float best = Float.MAX_VALUE;
        for (Rule r : rules)
          if (r.on && r.point >= 0 && tile(routes[r.point][0]) == 15) {
            int p = routes[r.point][0];
            float d = abs(dx(f, p)) + abs(dz(f, p));
            if (d < best) {
              best = d;
              destination = p;
            }
          }
      }
      float cost = Float.MAX_VALUE;
      int move = f;
      for (int d = 0; d < dirs; d++) {
        int p = next(f, d);
        if (wall(p) || gap(p) || foes.contains(p)) continue;
        // Original snake seekers cannot advance onto a pickup or active path.
        if (!thief && (active(p) != null || tile(p) == 2 || tile(p) == 3)) continue;
        float c = abs(dx(p, destination)) + abs(dz(p, destination)) + rng.nextFloat() * .6f;
        if (c < cost) {
          cost = c;
          move = p;
        }
      }
      foes.set(i, move);
      if (move == head) encounter(i);
      Rule r = active(move);
      if (thief && r != null && tile(move) == 15) fire(r, 0);
    }
  }

  boolean isThief(int index) {
    for (int[] line : routes)
      if ((tile(line[0]) == 8 || tile(line[0]) == 9) && index-- == 0) return tile(line[0]) == 8;
    return false;
  }

  void tick() {
    boolean expired = false;
    for (int i = drops.size() - 1; i >= 0; i--) {
      Drop d = drops.get(i);
      if (d.ttl > 0 && --d.ttl == 0) {
        drops.remove(i);
        if(white!=null)white.removed(d);
        expired = true;
      }
    }
    if (expired) refreshDrops(false);
    if (boost && (bonus || fuel > 0)) {
      currentQ = min(12288, currentQ + 512);
      if (!bonus) fuel--;
    } else {
      if (brake && (bonus || fuel > 0)) {
        targetQ = 2048;
        if (!bonus) fuel = max(0, fuel - 2);
      }
      currentQ += currentQ >= targetQ ? -max(250, (currentQ - 4096) >> 4) : 512;
    }
    if (fuel == 0 && (boost || brake)) {
      sound.play("boost_expired2_2");
      boost = brake = false;
    }
    if ((++ticks & 7) == 0) fuel = min(100, fuel + 1);
  }

  // Android opt-in: consume one fresh spawn only after its opening has finished.
  // A paused or background Activity must not call this gate.
  boolean startAfterOpening(boolean openingFinished) {
    if(!automaticStartPending||!openingFinished||done||over)return false;
    automaticStartPending=false;
    if(!wait)return false;
    wait=false;
    return true;
  }

  void advanceVisual(float dt) {
    visualClock += dt;
    toast -= dt;
    flip = max(0, flip-dt);
    for (int i = 0; i < fx.length; i++) fxTime[i] -= dt;
    hitTint=max(0,hitTint-dt);
    flash=(int)ceil(hitTint*60);
    angle = VisualMotion.angle(angle,stepAngle()*heading,dt,15);
  }

  /** One scheduled outer round including opening, death, and active body work. */
  void stepRound(float dt,int selected,boolean allowStart) {
    RuntimeCamera c=runtimeCamera;
    if(completionActive()){
      pickupRetirements.worldUpdate();
      completionScene.advance();
      if(c!=null)c.advanceWorldCamera(this,selected);
      return;
    }
    boolean opening=c!=null&&c.opening();
    if(respawn!=null) {
      OriginalRespawnTimeline round=respawn;
      boolean deathCamera=round.state==10;
      worldTick(dt);
      // SIS 2a2b0..2a2dc: dispatch +17 yaw, update world, then camera.
      // Keep the dispatched round on the stack: the final-life callback clears
      // respawn before its last camera matrix is rendered.
      if(deathCamera&&c!=null)c.advanceDeathCamera(this,selected,round.yawOffset);
      if(respawn!=null&&respawn.resetSnake) {
        // State 5 initialization precedes its 100 and 33 callbacks.
        openingPickupTick(); // original state-5 phase-0 CLevel update at 29448.
        runtimeCamera=new RuntimeCamera(this,levelCamera,selected);
      }else if(opening) {
        openingPickupTick();
        c.advanceWorldCamera(this,selected);
      }
      if(respawn==null&&!over&&c!=null&&!c.opening()&&allowStart)
        startAfterOpening(true);
    }else if(opening) {
      openingPickupTick();
      c.advanceWorldCamera(this,selected);
      if(!c.opening()&&allowStart)startAfterOpening(true);
    }else worldTick(dt);
  }

  private void openingPickupTick() {
    pickupWorldUpdates++;
    if(white!=null){white.beginWorld();white.endWorld();}
  }

  void worldTick(float dt) {
    if(respawn!=null){pickupRetirements.worldUpdate();advanceRespawn();return;}
    if(dying()){pickupRetirements.worldUpdate();advanceDeath();return;}
    if (done || over || wait) return;
    pickupRetirements.worldUpdate();
    pickupWorldUpdates++;
    if(white!=null)white.beginWorld();
    activeWorldTick(dt);
    wordHud.advance(); // SIS 28be0..28bfc, after the active-world dispatch.
    if(white!=null)white.endWorld();
  }

  private void activeWorldTick(float dt) {
    clock += dt;
    if (launching) {
      launching = false;
      Rule first = active(head);
      if (first != null && tile(head) == 15) collect(first);
    }
    for (Rule r : rules) if (r.on && r.mode == 't' && clock >= r.deadline) fire(r, 0);
    float oldTime = time;
    time = max(0, time - dt);
    if (oldTime >= 5 && time < 5) sound.play("time_low1_2");
    if (oldTime > 0 && time <= 0 && !bonus) {
      timedOut = true;
      say(394);
      die();
      return;
    }
    shield -= dt;
    invulnerable -= dt;
    enemyClock += dt;
    if (enemyClock > 20f / HZ) {
      enemyClock = 0;
      seekers();
    }
    if (wait || over || dying()) return;
    tick();
    // SIS +284 accumulates Q/4 per microstep; 43a20 crosses a segment at
    // 4096 and 42b94 subtracts 16384 per cell, not 65536.
    speed = (4 * (currentQ >> 2)) * HZ / 16384f;
    // SIS 267fc..26814 handles player input once; later cell commits in
    // the same outer round preserve the heading selected by the prior cell.
    boolean consumeTurn = true;
    // Keep the port's launch/pose convention separate from input accounting.
    if (frac >= 1) {
      frac -= 1;
      move(consumeTurn);
      consumeTurn = false;
    }
    for (int i = 0; i < 4 && !wait && !over && !done && !dying(); ++i) {
      int oldSegment = (int)(frac * 4);
      // Original 426f8 rereads currentQ on each invocation; a hit can slow
      // the next invocation in this same outer round.
      frac += (currentQ >> 2) / 16384f;
      int lastSegment = (int)(frac * 4);
      for(int j=oldSegment; j<lastSegment && !wait && !over && !done && !dying(); ++j) {
        segment(); // 43a48 returns to 427cc for each threshold crossed.
        if (j==3) {
          frac -= 1;
          move(consumeTurn);
          consumeTurn = false;
        }
      }
    }
    checkCompletion();
  }
}
