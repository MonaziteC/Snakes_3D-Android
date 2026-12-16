package io.monazite.snakes;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

public final class CampaignScoreTest {
    static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
    static void until(Main m,BooleanSupplier state,String why){
        for(int i=0;i<420&&!state.getAsBoolean();i++)m.tick();
        check(state.getAsBoolean(),why);
    }
    static int index(Main m,String name){return Arrays.asList(m.order).indexOf(name);}
    static Main continued(String level)throws Exception{
        SharedPreferences p=new SharedPreferences();
        Main m=new Main(p);
        int i=index(m,level);
        p.edit().putInt("at",i).putInt("score",8000).putInt("lives",3).putInt("letters",7)
                .putInt(Main.CAMPAIGN_ELAPSED_KEY,60).putInt("top0",9000).putInt("lv0",31)
                .putInt("touchVibration",1).apply();
        m.begin(i,true,false);
        check(m.game.score==8000&&m.game.lives==3&&m.game.campaignScoring,"load ordinary campaign checkpoint");
        return m;
    }
    static void ready(Main m){
        until(m,()->!m.game.wait&&!m.game.dying()&&m.game.respawn==null,"playable");
    }
    static void runDeath(Main m,int earned,int expectedLives,boolean finalLife)throws Exception{
        ready(m);
        Game g=m.game;
        g.units=4;
        g.score+=earned;
        g.time=37f;
        g.die();
        until(m,()->g.respawn!=null,"life debit");
        check(g.lives==expectedLives,"life debit count");
        check(g.score==8000+earned,"animation holds current attempt's score");
        if(finalLife){
            int writes=m.prefs.writes;
            until(m,()->m.screen==Main.HIGH,"qualifying Game Over opens High Scores without HUD");
            check(g.over&&g.score==8900,"terminal total without time bonus");
            check(m.prefs.writes==writes+1,"record and checkpoint retired in one edit");
            check(m.prefs.getInt("top0",0)==9000&&m.prefs.getInt("lv0",0)==31
                    &&m.prefs.getInt("top1",0)==8900,"new score, prior leaderboard untouched");
            check(m.prefs.getInt("touchVibration",0)==1,"settings untouched");
            for(String key:new String[]{"at","chapter","score","lives","letters","nokia","nokiaVisualMask",Main.CAMPAIGN_ELAPSED_KEY})
                check(!m.prefs.contains(key),"continue payload removed: "+key);
            check(m.prefs.getInt("rankTime1",-1)==60,"elapsed is prior cleared time plus final attempt");
            m.retryAfterGameOver();
            check(m.prefs.writes==writes+1&&!m.prefs.contains("top2"),"no duplicate rank write");
        }else{
            check(m.prefs.getInt("score",-1)==8000&&m.prefs.getInt("lives",-1)==expectedLives
                    &&m.prefs.getInt(Main.CAMPAIGN_ELAPSED_KEY,-1)==60,"atomic retry checkpoint at debit");
            Main restarted=new Main(m.prefs);
            restarted.begin(m.prefs.getInt("at",-1),true,false);
            check(restarted.game.score==8000&&restarted.game.lives==expectedLives,
                    "process restart does not resurrect points/life");
            until(m,()->m.game!=g,"same-stage reload");
            check(m.game.score==8000&&m.game.lives==expectedLives&&m.game.letters==0,
                    "only completed-stage total survives retry");
        }
    }
    static void ordinary(String level)throws Exception{
        Main m=continued(level);
        int started=m.index;
        runDeath(m,500,2,false);
        runDeath(m,250,1,false);
        runDeath(m,900,0,true);
        Main restarted=new Main(m.prefs);
        restarted.enterSelect();
        check(restarted.screen==Main.SELECT&&restarted.levels.contains(started),"previously reached retained");
        check(restarted.levels.stream().allMatch(i->i<=started),"no next-stage unlock");
        restarted.choose(restarted.levels.indexOf(started));
        restarted.startSelectedStage();
        if(restarted.screen==Main.INTRO)restarted.open(started); // confirm the authored briefing
        check(restarted.game.score==0&&restarted.game.lives==3,"re-enter reached chapter as a new game");

    }
    static void rankedBelowVisibleAndUnranked()throws Exception {
        for(boolean qualifies:new boolean[]{true,false}){
            Main m=continued("level-20");
            SharedPreferences.Editor setup=m.prefs.edit().putInt("lives",1);
            for(int i=0;i<(qualifies?5:10);i++)setup.putInt("top"+i,10000-i).putInt("lv"+i,19);
            setup.apply();
            m.begin(index(m,"level-20"),true,false);
            ready(m);
            m.game.units=4;
            m.game.score+=900;
            m.game.die();
            until(m,()->m.screen==(qualifies?Main.HIGH:Main.MENU),"rank admission uses all ten slots");
            check(!m.prefs.contains("at")&&m.prefs.getInt("top4",0)==9996,"old visible rankings retained");
            check(qualifies?m.prefs.getInt("top5",0)==8900:m.prefs.getInt("top9",0)==9991,
                    "sixth place opens the five-row screen; unranked run goes to root");
        }
    }
    static void practice()throws Exception{
        Main m=continued("level-20");
        Map<String,Object> before=new HashMap<>(m.prefs.data);
        m.begin(index(m,"level-20"),false,true);
        ready(m);
        m.game.lives=1;m.game.units=4;m.game.score=777;
        m.game.die();
        until(m,()->m.screen==Main.OVER,"practice last life");
        check(m.game.score==777&&m.prefs.data.equals(before),"practice cannot retire campaign or write leaderboard");
    }
    static void bonus()throws Exception{
        Main m=continued("bonus_01");
        ready(m);
        m.game.score+=900;
        check(m.game.nativeBonusSettlementEnabled(),"authored bonus actor");
        m.game.units=4;
        m.game.invulnerable=0;
        m.game.nativeOpeningTrialWall(m.game.head,true);
        until(m,()->m.game.completionScene!=null&&m.game.completionScene.bonusSettlement(),"bonus death is settlement");
        check(m.screen==Main.PLAY&&m.prefs.contains("at")&&!m.prefs.contains("top1"),"bonus never finalizes ordinary game over");
    }
    public static void main(String[] args)throws Exception{
        for(String level:new String[]{"level-01","level-07","level-20","level-26"})ordinary(level);
        practice();
        bonus();
        rankedBelowVisibleAndUnranked();
        System.out.println("CAMPAIGN_MAIN_SCORE_PASS ordinary L01/L07/L20/L26; cold Continue, no-HUD Game Over, unlock and restart; practice/bonus excluded");
    }
}
