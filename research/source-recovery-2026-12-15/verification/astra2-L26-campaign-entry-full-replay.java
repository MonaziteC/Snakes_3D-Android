
package io.monazite.snakes;
import java.nio.file.*;
import java.io.*;
import java.util.*;
final class L26TapeReplay {
 static final String NAME="level-26";
 static final int[][] ROWS=decode();
 static final String[] END_ROWS={__END_ROWS__};
 static int[][] decode(){
  String encoded=String.join("",new String[]{__BASE64__});
  byte[] packed=Base64.getDecoder().decode(encoded);
  int[][] out=new int[__COUNT__][21];
  int p=0;int[] prior=new int[21];
  for(int[] row:out)for(int j=0;j<21;j++){
   int v=0,k=0,b;do{b=packed[p++]&255;v|=(b&127)<<k;k+=7;}while(b>=128);
   prior[j]+=(v>>>1)^-(v&1);row[j]=prior[j];
  }
  check(p==packed.length,"trailing tape");return out;
 }
 static void check(boolean a,String s){if(!a)throw new AssertionError(s);}
 static void compare(int t,int[] got,int[] want) {
  check(got.length==want.length,"bad fixture");
  for(int j=0;j<got.length;j++)if(got[j]!=want[j])
    throw new AssertionError("row="+t+" field="+j+" got="+Arrays.toString(got)+" want="+Arrays.toString(want));
 }
 static int[] index(Game g,int c){return new int[]{g.gridX(c),g.face(c),g.gridZ(c)};}
 public static void main(String[] ignored)throws Exception {
  L26DefaultMainHost defaultHost=new L26DefaultMainHost();
  int stage=Arrays.asList(defaultHost.order).indexOf(NAME);
  defaultHost.open(stage);
  check(!defaultHost.game.nativeL26PreviewEnabled()&&defaultHost.game.nativeOpeningBody()==null,"L26 default changed");
  L26MainHost nonDebug=new L26MainHost();nonDebug.info.flags=0;nonDebug.open(stage);
  check(!nonDebug.game.nativeL26PreviewEnabled(),"non-debug activation");
  L26MainHost practice=new L26MainHost();practice.practice=true;practice.open(stage);
  check(!practice.game.nativeL26PreviewEnabled(),"practice activation");
  L26MainHost main=new L26MainHost();
  String pkg=L26CampaignPreview.PACKAGE,action=L26CampaignPreview.ACTION;
  check(!main.requestedEntry("io.monazite.snakes",true,action),"ordinary package admitted");
  check(!main.requestedEntry(pkg,false,action),"non-debug admitted");
  check(!main.requestedEntry(pkg,true,"android.intent.action.MAIN"),"normal launch admitted");
  check(main.requestedEntry(pkg,true,action),"preview action was not admitted");
  Game g=main.game;
  check(main.index==stage&&!main.practice&&main.stageScore==0&&g.score==0&&g.lives==3,
        "did not begin clean standard play");
  check(!"snakes".equals(main.saveNamespace)&&!main.savedAt.containsKey("snakes"),
        "ordinary saves polluted on creation");
  check(g.nativeL26PreviewEnabled()&&g.ordinaryCompletionEnabled,"normal Main did not admit L26 trial");
  java.lang.reflect.Field field=Game.class.getDeclaredField("l26HeldTrial");
  field.setAccessible(true);
  L26HeldTrial actor=(L26HeldTrial)field.get(g); // Observe only; all recording is the production path.
  final int[] owner={TouchControls.keyOwner(1),TouchControls.keyOwner(2),TouchControls.keyOwner(3),0,0,TouchControls.keyOwner(4)};
  OriginalLiveOpeningBody o=g.nativeOpeningBody();
  int held=0,lastSide=g.face(o.reservedCell()),cross=0;
  for(int[] r:ROWS) {
   int t=r[0],keys=r[20];
   if(t>0) {
    int changed=held^keys;
    for(int j:new int[]{0,1,2,5})if(((changed&held)>>j&1)!=0)main.release(owner[j]);
    for(int j:new int[]{0,1,2,5})if(((changed&keys)>>j&1)!=0){
     TouchControls.Action action;
     if(j==0||j==1) {
      int d=j==0?1:-1;
      if(g.face(o.committedCell())==0)d=-d;
      action=d>0?TouchControls.Action.LEFT:TouchControls.Action.RIGHT;
     }else action=j==2?TouchControls.Action.BOOST:TouchControls.Action.SLOW;
     main.press(owner[j],action);
    }
    held=keys;
    main.tick(1f/Game.HZ);
    if(t>=134)g.runtimeCamera.update(g,1f/Game.HZ,0);
   }
   int[] c=index(g,o.committedCell()),n=index(g,o.reservedCell()),p=o.poseQ12();
   compare(t,new int[]{c[0],c[1],c[2],n[0],n[1],n[2],p[0],p[1],p[2],
       o.headingRaw(),o.pendingRaw(),g.currentQ,g.targetQ,o.progressQ14(),o.ringCursor(),
       (int)g.fuel,g.progress,g.score},Arrays.copyOfRange(r,2,20));
   if(t>=134)check(Arrays.equals(g.runtimeCamera.body.position,p),"camera split from owner at "+t);
   if(n[1]!=lastSide){cross++;lastSide=n[1];System.out.println("L26_ANDROID_CROSS "+t+" "+Arrays.toString(p));}
  }
  check(g.done&&g.completionActive()&&g.progress==g.target&&g.score==156265,"win timing or duplicate initial reward");
  System.out.printf("L26_ANDROID_TAPE_REPLAY_PASS rows=%d crosses=%d%n",ROWS.length,cross);
  check(main.loads==1&&main.controls.speed()==null&&!g.boost&&!g.brake
      &&actor.held==4&&actor.writer==404,"Main victory clear touched actor holds or did not clear UI");
  main.release(owner[2]); // A real release after the victory edge.
  main.press(owner[5],TouchControls.Action.SLOW); // Rejected by real state6 UI input gate.
  main.press(owner[1],TouchControls.Action.RIGHT);
  check(actor.held==4&&main.controls.speed()==null&&g.queue==0,"post-win UI event touched actor");
  for(String expected:END_ROWS){
   check(!main.tryNext()&&main.game==g&&main.loads==1,"early authored map load");
   int[] r=Arrays.stream(expected.split(" ")).mapToInt(Integer::parseInt).toArray();
   check(g.completionActive()&&g.completionScene.phase==r[1],"wrong Android phase "+r[0]);
   main.tick(1f/Game.HZ);
   int[] c=index(g,o.committedCell()),n=index(g,o.reservedCell()),p=o.poseQ12(),tape={actor.held,actor.writer,actor.reader};
   check(g.nativeOpeningBody()==o,"swapped mover while settling");
   check(!g.boost&&!g.brake&&main.controls.speed()==null,"settlement rearmed Activity input");
   if(r[0]==63)check(actor.held==4&&actor.reader==0&&actor.writer==468,"last P1 did not retain held boost");
   if(r[0]==64)check(actor.held==0&&actor.reader==1&&actor.writer==468,"first P2 did not read slot zero");
   compare(1562+r[0],new int[]{c[0],c[1],c[2],n[0],n[1],n[2],p[0],p[1],p[2],
      o.headingRaw(),o.pendingRaw(),o.ringCursor(),g.currentQ,g.targetQ,o.progressQ14(),
      (int)g.fuel,g.progress,g.score-(r[0]==248?g.completionScene.timeBonus:0),
      tape[0],tape[1],tape[2]},
     new int[]{r[4]>>12,r[5]>0?1:0,r[6]>>12,r[7]>>12,r[8]>0?1:0,r[9]>>12,r[10],r[11],r[12],
      r[13],r[14],r[15],r[16],r[17],r[18],r[19],r[21],r[22],r[29],r[30],r[31]});
   check(Arrays.equals(g.runtimeCamera.body.position,p),"settlement camera split at "+r[0]);
   if(r[0]==64)check(g.completionScene.scoreBeforeTimeBonus==r[24],"P2 refresh absent");
  }
  check(!g.completionActive()&&g.score==164305&&g.completionScene.totalScore==164305,
     "campaign score not credited once");
  main.tick(1f/Game.HZ);
  check(g.score==164305,"duplicate credit");
  check(main.tryNext(),"actual advanceOrdinaryCampaign did not admit terminal frame");
  check(main.loads==2&&main.game!=g&&main.order[main.index].equals("level-27")
      &&main.game.score==164305&&main.game.completionCampaignEntryScore==164305&&main.game.wait,
    "wrong authored next map or campaign score");
  check(!main.tryNext()&&main.loads==2,"second next map load");
  check(main.savedAt.get(main.saveNamespace)==stage+1&&main.savedScore.get(main.saveNamespace)==164305
       &&!main.savedAt.containsKey("snakes")&&!main.savedScore.containsKey("snakes"),
       "L27 progression was not kept solely in the isolated save namespace");
  System.out.println("L26_ANDROID_SETTLEMENT PASS rows=249 actor=163665 final=164305 level-27_once Main_clear_retains_actor P2_reads_slot0");
 }
}
