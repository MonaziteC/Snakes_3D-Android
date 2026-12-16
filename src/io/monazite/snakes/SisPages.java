package io.monazite.snakes;

import android.content.SharedPreferences;
import android.graphics.*;
import java.util.ArrayList;
import static io.monazite.snakes.Main.*;

/** Pages reached through the SIS 1000 menu. All geometry is in the HUD safe rectangle. */
final class SisPages {
    private static final int NORMAL=0,CONTROL=1,SOUND=2,DATA=3,RESET=4,ERASE=5,TOUCH=6,END_CONFIRM=7;
    private static final int PREV=-1,NEXT=-2,LANGUAGE=1000,SKIP_LOGO=901,CHANGE_VIEW=900,GO_BACK=202;
    private static final int TOUCH_PICKER=902, SET_SWIPE=903, SET_TAP=904, SET_BUTTONS=905;
    private static final int TOUCH_VIBRATION=906;
    private static final int HELP_NEXT=907,HELP_PREV=908;
    private static final int INK=SisMenu.INK, DIM=SisMenu.DIM, BLUE=0xff110066;
    final Main m;
    final Main.Hud h;
    final SisMenu parent;
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
    final Typeface heading=SisMenu.BUTTON;
    final Typeface normal=Typeface.create("sans-serif",Typeface.NORMAL);
    final ArrayList<Label> labels=new ArrayList<>();
    final ArrayList<Key> keys=new ArrayList<>();
    final Path ornaments=new Path();
    final Path frame=new Path();
    final RectF panel=new RectF();
    private final RectF titleBounds=new RectF();
    int screen=-1,page=-1,sub,preferred=-1,previous=-1,total,gen,level=-1;
    float w,H,x,u,top,btm,headingY;
    String lang;
    boolean dirty=true,hasPanel,staffFromOptions,hasHeading;
    double since;
    private final RootMenuInk pageInk=new RootMenuInk(8);
    private int inkSub=-1,pendingSelectArrow;
    private double staffStart=-1;
    private final RectF staffTouch=new RectF();
    private final RectF languageList=new RectF();
    private final Runnable closeStaff=()->back();
    SisPages(Main main,SisMenu menu){m=main;h=m.hud;parent=menu;}
    static final class Label {
        String value; float x,y,size;int color; boolean strong;
        Paint.Align align=Paint.Align.CENTER;
    }
    final class Key implements Runnable{
        final int command,id,stamp;
        final RectF hit=new RectF();
        final Path body=new Path(),border=new Path(),tri=new Path();
        final Label caption;
        final boolean checked;
        Key(int cmd,float cx,float y,float half,float radius,float hitHalf,String s,boolean selected,int arrow){
            id=keys.size(); stamp=gen;command=cmd;checked=selected;
            hit.set(cx-hitHalf,y-11.8f*u,cx+hitHalf,y+11.8f*u);
            float neck=5.8f*u,line=1.85f*u,L=cx-half,R=cx+half;
            boolean compact=cmd==HELP_NEXT || cmd==HELP_PREV;
            float left=arrow==0&&!compact?0:Math.max(0,L-neck);
            float right=arrow==0&&!compact?w:Math.min(w,R+neck);
            for(int i=-1;i<=1;i+=2){
                float a=y+line*i,b=y+radius*i;
                border.moveTo(left,a);border.lineTo(L-neck,a);border.lineTo(L,b);
                border.lineTo(R,b);border.lineTo(R+neck,a);border.lineTo(right,a);
            }
            body.moveTo(left,y-line);body.lineTo(L-neck,y-line);body.lineTo(L,y-radius);
            body.lineTo(R,y-radius);body.lineTo(R+neck,y-line);body.lineTo(right,y-line);
            body.lineTo(right,y+line);body.lineTo(R+neck,y+line);body.lineTo(R,y+radius);
            body.lineTo(L,y+radius);body.lineTo(L-neck,y+line);body.lineTo(left,y+line);body.close();
            if(arrow!=0){
                tri.moveTo(cx+arrow*3.7f*u,y);tri.lineTo(cx-arrow*2.8f*u,y-4.5f*u);
                tri.lineTo(cx-arrow*2.8f*u,y+4.5f*u);tri.close();
            }
            caption=make(s,cx,y,SisMenu.EM*u,cmd==196?64*u:2*half-8*u,INK,true);
        }
        public void run(){
            if(gen!=stamp || m.screen!=screen || dirty)return;
            if(command==73 && parent!=null && parent.deferSound(()->act(73)))return;
            h.menuTouches.clear();h.layoutScreen=-1;h.focus=id;h.focusScreen=screen;
            act(command);dirty=true;h.invalidate();
        }
    }
    void leave(){if(screen!=-1){screen=-1;sub=NORMAL;staffFromOptions=false;dirty=true;preferred=-1;pageInk.reset();pendingSelectArrow=0;}}
    void show(int state,int child,int index){
        m.screen=state;sub=child;preferred=index;dirty=true;
        h.layoutScreen=-1;h.menuTouches.clear();h.invalidate();
    }
    void options(int idx){show(OPTIONS,NORMAL,idx);}
    boolean staffRollActive(){return m.screen==CREDITS && staffFromOptions;}
    int optionsMotionPage(){
        return sub==NORMAL?SisMenu.OPTIONS_PAGE:sub==SOUND?SisMenu.SOUND_PAGE:0;
    }
    private int keyIndex(int command){
        for(int i=0;i<keys.size();i++)if(keys.get(i).command==command)return i;
        return -1;
    }
    boolean moveSelectFocus(int dx,int dy){
        if(m.screen!=SELECT||screen!=SELECT||dirty)return false;
        // SIS menu 1018 has two focusable items, even though the touch
        // adaptation splits the start row into three separate hit boxes.
        int start=keyIndex(196),back=keyIndex(GO_BACK);
        if(start<0||back<0)return false;
        int current=h.focusScreen==SELECT&&h.focus==back?back:start;
        h.focus=dy<0?start:dy>0?back:current;
        h.focusScreen=SELECT;
        h.keyFocus=true;
        if(dx!=0 && dy==0 && current==start){
            act(dx<0?PREV:NEXT);
            dirty=true;
            h.layoutScreen=-1;
        }
        h.invalidate();
        return true;
    }
    boolean back(){
        if(m.screen==SELECT){leave();parent.selectBack();return true;}
        if(m.screen==LANG){options(2);return true;}
        if(m.screen==PAUSE && sub==END_CONFIRM){show(PAUSE,NORMAL,2);return true;}
        if(m.screen==HELP && m.page>0){m.page--;show(HELP,NORMAL,0);return true;}
        if(staffRollActive()){staffFromOptions=false;staffStart=-1;options(4);return true;}
        if(m.screen==OPTIONS && sub!=NORMAL){
            if(sub==RESET||sub==ERASE)show(OPTIONS,DATA,sub==RESET?0:1);
            else if(sub==TOUCH)show(OPTIONS,CONTROL,0);
            else options(sub==CONTROL?0:sub==SOUND?1:3);
            return true;
        }
        return false;
    }
    void act(int cmd){
        if(cmd==GO_BACK||cmd==HELP_PREV){m.onBackPressed();return;}
        if(cmd==HELP_NEXT){
            Runnable next=()->{m.page=(m.page+1)%5;show(HELP,NORMAL,0);};
            if(!parent.deferHelp(next))next.run();
            return;
        }
        if(cmd==PREV||cmd==NEXT){
            int d=cmd==PREV?-1:1;
            if(screen==SELECT){m.choose(m.selection+d);preferred=1;pendingSelectArrow=d;}
            else {m.page=(m.page+d+total)%total; preferred=-1;}
            return;
        }
        if(cmd>=LANGUAGE){
            String key=m.languages[cmd-LANGUAGE];
            if(m.language.equals(key))return;
            m.strings=m.read("lang/"+key);m.language=key;
            m.prefs.edit().putString("language",key).apply();options(2);return;
        }
        switch(cmd){
        case 72:show(OPTIONS,CONTROL,0);break;
        case 73:show(OPTIONS,SOUND,0);break;
        case 74:
            m.page=0;
            int selectedLanguage=0;
            for(int i=0;i<m.languages.length;i++)if(m.language.equals(m.languages[i]))selectedLanguage=i;
            m.page=Math.min(selectedLanguage,Math.max(0,m.languages.length-5));
            show(LANG,NORMAL,selectedLanguage-m.page);break;
        case 106:show(OPTIONS,DATA,0);break;
        case 219:staffFromOptions=true;staffStart=-1;m.page=1;show(CREDITS,NORMAL,-1);break;
        case 92:case 93:case 94:setSound(cmd,soundValue(cmd)==1f?0f:1f);break;
        case SKIP_LOGO:m.prefs.edit().putBoolean("skipLogo",!m.prefs.getBoolean("skipLogo",false)).apply();break;
        case CHANGE_VIEW:m.camera();break;
        case TOUCH_VIBRATION:m.cycleTouchVibration();break;
        case TOUCH_PICKER:
            show(OPTIONS,TOUCH,m.touchMode()==TouchMode.SWIPE?0:m.touchMode()==TouchMode.TAP?1:2);
            break;
        case SET_SWIPE:case SET_TAP:case SET_BUTTONS:
            m.setTouchMode(cmd==SET_SWIPE?TouchMode.SWIPE:cmd==SET_TAP?TouchMode.TAP:TouchMode.BUTTONS);
            show(OPTIONS,CONTROL,0);
            break;
        case 100:case 104:show(OPTIONS,cmd==100?RESET:ERASE,1);break;
        case 203:
            if(screen==PAUSE && sub==END_CONFIRM){leave();m.menu();return;}
            if(screen!=OPTIONS || (sub!=RESET&&sub!=ERASE))break;
            SharedPreferences.Editor edit=m.prefs.edit();
            for(int i=0;i<CampaignLeaderboard.CAPACITY;i++)
                edit.remove("top"+i).remove("lv"+i).remove("rankTime"+i);
            if(sub==ERASE){
                for(String k:new String[]{"at","chapter","score","lives","letters","nokia","nokiaVisualMask",CAMPAIGN_ELAPSED_KEY,"master",Main.SELECTION_REACHED_KEY})edit.remove(k);
                m.selection=0;
            }
            edit.apply();back();break;
        case 112: m.onBackPressed();break;
        case 113: m.returnTo=PAUSE;options(0);break;
        case 119: m.returnTo=PAUSE;m.page=0;show(HELP,NORMAL,-1);break;
        case 114:show(PAUSE,END_CONFIRM,1);break;
        case 118:leave();if(!m.leaveEpiloguePreview())m.menu();break;
        case 196:leave();m.startSelectedStage();break;

        case 211:leave();m.next();break;
        case 115:leave();m.retryAfterGameOver();break;
        default:throw new IllegalArgumentException("unknown menu action "+cmd);
        }
    }
    String t(int n){
        if(n<0||n>=m.english.length)return "";
        String v=m.t(n);
        if(v.startsWith("qtn_") || v.trim().isEmpty())return m.english[n].startsWith("qtn_")?"":m.english[n];
        return v;
    }
    String tr(String cn,String en){return m.tr(cn,en);}
    Label make(String s,float cx,float cy,float sz,float max,int color,boolean strong){
        Label a=new Label();a.value=s;a.x=cx;a.color=color;a.strong=strong;
        p.setTypeface(strong?heading:normal);p.setTextSize(sz);
        a.size=sz*Math.min(1f,max/Math.max(1,p.measureText(s)));
        p.setTextSize(a.size);a.y=cy-(p.ascent()+p.descent())*.5f;return a;
    }
    void label(String s,float cx,float y,float sz,float max,int color,boolean strong){
        labels.add(make(s,cx,y,sz*u,max,color,strong));
    }
    boolean selectTitleHit(float x,float y) {
        return screen==SELECT && m.screen==SELECT && !dirty && hasHeading
                && !parent.movingSubmenu() && titleBounds.contains(x,y);
    }
    void title(String s,float y){
        hasHeading=true;headingY=y;
        Label a=make(s,x,y,12*u,Math.min(w*.73f,132*u),INK,true);labels.add(a);
        float half=p.measureText(s)*.5f;
        titleBounds.set(x-half-3*u,y-10*u,x+half+3*u,y+10*u);
        float gap=half+8*u;
        for(int sign=-1;sign<=1;sign+=2){
            float inside=x+sign*gap,outer=sign<0?0:w;
            ornaments.moveTo(outer,y-1.45f*u);ornaments.lineTo(inside+sign*4*u,y-1.45f*u);
            ornaments.lineTo(inside,y);ornaments.lineTo(inside+sign*4*u,y+1.45f*u);
            ornaments.lineTo(outer,y+1.45f*u);ornaments.close();
        }
    }
    void add(int cmd,String s,float cy,float half,boolean checked){
        keys.add(new Key(cmd,x,cy,half*u,10*u,Math.min(x, (half+6)*u),s,checked,0));
    }
    void row(int cmd,String s,float cy){add(cmd,s,cy,60,false);}
    void row(int id,float cy){row(id,t(id),cy);}
    void arrows(float cy,boolean select){
        float side=select?42.5f:46;
        for(int d=-1;d<=1;d+=2){
            keys.add(new Key(d<0?PREV:NEXT,x+d*side*u,cy,8*u,9*u,(select?12f:11.6f)*u,"",false,d));
            if(d<0&&select)keys.add(new Key(196,x,cy,50*u,10*u,30.5f*u,t(196),false,0));
        }
        // Compute the shared edges once. RectF excludes the trailing edge.
        if(select){
            keys.get(0).hit.right=keys.get(1).hit.left;
            keys.get(2).hit.left=keys.get(1).hit.right;
        }
        if(!select)label((page+1)+" / "+total,x,cy,9,60*u,INK,true);
    }
    void pager(int count){
        total=count;
        arrows(btm-26*u,false);
        add(GO_BACK,t(202),btm,50,false);
    }
    void box(float y1,float y2){
        hasPanel=true;float a=x-79*u,b=x+79*u,k=6*u;
        panel.set(a,y1,b,y2);
        frame.moveTo(a+k,y1);frame.lineTo(b-k,y1);frame.lineTo(b,y1+k);frame.lineTo(b,y2-k);
        frame.lineTo(b-k,y2);frame.lineTo(a+k,y2);frame.lineTo(a,y2-k);frame.lineTo(a,y1+k);frame.close();
    }
    void prose(String[] words,float from,float to,float font,boolean centered){
        ArrayList<String> lines=new ArrayList<>();
        p.setTypeface(normal);p.setTextSize(font*u);
        float max=143*u;
        for(String s:words){
            s=s.trim();
            if(s.isEmpty()){
                if(!lines.isEmpty()&&!lines.get(lines.size()-1).isEmpty())lines.add("");
                continue;
            }
            while(p.measureText(s)>max){
                int n=p.breakText(s,true,max,null);
                if(n<1||n>=s.length())break;
                int split=s.lastIndexOf(' ',n);
                if(split>n/2)n=split;
                lines.add(s.substring(0,n));s=s.substring(n).trim();
            }
            if(!s.isEmpty())lines.add(s);
        }
        if(!lines.isEmpty()&&lines.get(lines.size()-1).isEmpty())lines.remove(lines.size()-1);
        float cnt=0;
        for(String s:lines)cnt+=s.isEmpty()?.48f:1;
        float dy=Math.min(font*1.58f*u,(to-from-14*u)/Math.max(1,cnt));
        float mid=(from+to)*.5f,span=Math.max(43*u,(cnt*dy+17*u)*.5f);
        span=Math.min(span,(to-from)*.5f);
        box(mid-span,mid+span);
        float cy=mid-(cnt-1)*dy*.5f;
        float sz=Math.min(font,dy/u/1.29f);
        for(String s:lines){
            if(s.isEmpty()){cy+=dy*.48f;continue;}
            p.setTextSize(sz*u);p.setTypeface(normal);
            float cx=centered?x:x-max*.5f+p.measureText(s)*.5f;
            label(s,cx,cy,sz,max,INK,false);cy+=dy;
        }
    }
    String[] span(int first,int last){
        String[] values=new String[last-first+1];
        for(int i=0;i<values.length;i++){
            String s=m.t(first+i);values[i]=s.startsWith("qtn_")?"":s;
        }
        return values;
    }
    private String touchModeName(TouchMode mode){
        switch(mode){
        case SWIPE:return tr("滑动","Swipe");
        case BUTTONS:return tr("虚拟按键","Virtual buttons");
        default:return tr("点按","Tap");
        }
    }
    String[] instructions(){
        switch(m.touchMode()){
        case SWIPE:return new String[]{
            tr("左右短划转向；屏幕左右侧双击急转","Swipe left or right to steer. Double-tap a side for a sharp turn."),
            tr("向上长划加速，向下长划减速","Long swipe up to accelerate or down to brake."),
            tr("中间双击使用道具","Double-tap the center to use an item.")};
        case BUTTONS:return new String[]{
            tr("使用屏幕下方的半透明按键","Use the translucent controls at the bottom."),
            tr("点按转向；按住加减速或观察，松手恢复","Tap to turn. Hold speed or look controls and release to stop."),
            tr("下方也有道具、视角和暂停按键","Item, camera and pause are also on the pad.")};
        default:return new String[]{
            tr("左右侧按下转向；同侧连点两次连续转向","Press a side to turn immediately. Tap twice to turn twice."),
            tr("从中间向上长划加速、向下长划减速","Long swipe up or down from the center to change speed."),
            tr("中间双击使用道具","Double-tap the center to use an item.")};
        }
    }
    String touchVibrationName(){
        switch(m.touchVibration){
            case OFF:return tr("关闭","Off");
            case LIGHT:return tr("轻","Light");
            case STRONG:return tr("强","Strong");
            default:return tr("标准","Normal");
        }
    }
    // Layout mode 2, SIS 0x54e10: a title is one authored 24px slot.
    private float stacked(int count,int slot) {
        return H*.5f+(12-12*count+24*slot)*u;
    }

    private void nativeTextTitle(String value,float cy) {
        label(value,x,cy,12,150,Color.WHITE,false);
    }

    private boolean soundSelector(Key key) {
        return screen==OPTIONS && sub==SOUND && key.command>=92 && key.command<=94;
    }

    private float soundValue(int cmd) {
        return cmd==92?(m.sfx?1f:0f):cmd==93?(m.music?1f:0f):m.volume/10f;
    }

    private void setSound(int cmd,float v) {
        v=Math.max(0f,Math.min(1f,v));
        if(cmd==92){m.sfx=v>=.5f;m.prefs.edit().putBoolean("fx",m.sfx).apply();}
        else if(cmd==93){
            m.music=v>=.5f;m.prefs.edit().putBoolean("music",m.music).apply();m.tune(m.track);
        } else {
            m.volume=Math.round(v*10);m.prefs.edit().putInt("vol",m.volume).apply();m.tune(m.track);
        }
        h.invalidate();
    }

    boolean adjustSoundFocus(int dx,int dy) {
        if(dx==0||dy!=0||dirty||screen!=m.screen||h.focus<0||h.focus>=keys.size())return false;
        Key key=keys.get(h.focus);
        if(!soundSelector(key))return false;
        setSound(key.command,soundValue(key.command)+Math.signum(dx)*(key.command==94?.1f:1f));
        return true;
    }

    boolean adjustSoundTouch(Runnable action,float px) {
        if(!(action instanceof Key)||dirty||screen!=m.screen)return false;
        Key key=(Key)action;
        if(key.stamp!=gen||!soundSelector(key))return false;
        h.focus=key.id;h.focusScreen=screen;
        if(px<x)setSound(key.command,soundValue(key.command)==1f?0f:1f);
        else setSound(key.command,(px-x)/(60*u));
        return true;
    }

    private void drawSoundSelector(Canvas c,Key key,boolean active,double elapsed) {
        float cy=key.hit.centerY();
        int ink=active?Color.WHITE:SisLeaderboardLayout.rgb(0x669);
        write(c,make(t(key.command),x-32*u,cy,12*u,57*u,ink,false),ink);
        float right=x+60*u, top=cy-8*u,bottom=cy+8*u;
        float t=active?Math.max(0f,Math.min(1f,(float)((elapsed-since)/.187496))):0f;
        int track=android.graphics.Color.rgb((int)(136*t),(int)(136*t),170+(int)(85*t));
        float filled=x+(right-x)*soundValue(key.command);
        if(filled>x){
            int start=Color.rgb((int)(136*t),(int)(136*t),136+(int)(119*t));
            int end=Color.rgb((int)(136*t),(int)(136*t),255);
            p.setShader(new LinearGradient(x,top,filled,top,start,end,Shader.TileMode.CLAMP));
            c.drawRect(x,top,filled,bottom,p);
            p.setShader(null);
        }
        p.setColor(track);p.setStrokeWidth(u);p.setStyle(Paint.Style.STROKE);
        c.drawRect(x,top,right,bottom,p);p.setStyle(Paint.Style.FILL);
    }

    void options(){
        u=Math.min(w/176f,H/268f);
        float gap=24*u;
        if(sub==NORMAL){
            boolean paused=m.returnTo==PAUSE;
            int count=paused?4:8; // native title+rows, plus Android-only Skip intro.
            int i=0;
            nativeTextTitle(t(71),stacked(count,i++));
            add(72,t(72),stacked(count,i++),paused?50:60,false);
            add(73,t(73),stacked(count,i++),paused?50:60,false);
            if(!paused){
                row(74,stacked(count,i++));row(106,stacked(count,i++));row(219,stacked(count,i++));
                row(SKIP_LOGO,tr("跳过启动标志","Skip intro")+"    "+
                    (m.prefs.getBoolean("skipLogo",false)?tr("开","ON"):tr("关","OFF")),stacked(count,i++));
            }
            add(202,t(202),stacked(count,i),paused?50:60,false);
        }else if(sub==CONTROL){
            title(t(72),top);prose(instructions(),top+18*u,btm-92*u,8.2f,false);
            row(TOUCH_PICKER,tr("操控方式","Control mode")+"    "+touchModeName(m.touchMode()),btm-72*u);
            row(TOUCH_VIBRATION,tr("震动强度","Vibration strength")+"    "+touchVibrationName(),btm-48*u);
            row(CHANGE_VIEW,tr("视角","Camera")+"    "+(m.camera==0?tr("自动","Auto"):m.camera),btm-24*u);
            row(202,btm);
        }else if(sub==TOUCH){
            float cy=H*.5f-36*u;
            title(tr("操控方式","Control mode"),cy-34*u);
            TouchMode mode=m.touchMode();
            add(SET_SWIPE,(mode==TouchMode.SWIPE?"✓  ":"")+touchModeName(TouchMode.SWIPE),cy,60,mode==TouchMode.SWIPE);
            add(SET_TAP,(mode==TouchMode.TAP?"✓  ":"")+touchModeName(TouchMode.TAP),cy+gap,60,mode==TouchMode.TAP);
            add(SET_BUTTONS,(mode==TouchMode.BUTTONS?"✓  ":"")+touchModeName(TouchMode.BUTTONS),cy+gap*2,60,mode==TouchMode.BUTTONS);
            row(GO_BACK,t(GO_BACK),cy+gap*3);
        }else if(sub==SOUND){
            nativeTextTitle(t(90),stacked(5,0));
            add(92,t(92),stacked(5,1),64,false);
            add(93,t(93),stacked(5,2),64,false);
            add(94,t(94),stacked(5,3),64,false);
            add(GO_BACK,t(95),stacked(5,4),64,false);
        }else if(sub==DATA){
            nativeTextTitle(t(103),stacked(4,0));
            row(100,stacked(4,1));
            row(104,stacked(4,2));
            row(202,stacked(4,3));
        }else{
            nativeTextTitle(t(sub==RESET?101:105),stacked(3,0));
            add(203,t(203),stacked(3,1),50,false);
            add(GO_BACK,t(204),stacked(3,2),50,false);
        }
    }
    private final RectF briefingHit=new RectF();
    private final Runnable advanceBriefing=new Runnable(){
        @Override public void run(){
            if(m.screen!=INTRO || screen!=INTRO || !m.game.training) return;
            h.menuTouches.clear();
            h.layoutScreen=-1;
            leave();
            m.open(m.index+1);
            h.invalidate();
        }
    };

    private void briefing(){
        // 0x2cbc0..0x2cc28 skips empty slots, but a literal space is a spacer.
        float unit=BriefingLayout.scale(w,H);
        float y=BriefingLayout.textTop(w,H)+BriefingLayout.PITCH*.5f*unit;
        for(int id:m.game.hintIds){
            if(id==0) continue;
            String line=id<m.strings.length ? m.strings[id] : m.t(id);
            if(line.isEmpty() || line.startsWith("qtn_")) continue;
            if(!line.trim().isEmpty())
                labels.add(make(line.trim(),x,y,BriefingLayout.FONT*unit,w*.94f,Color.WHITE,false));
            y+=BriefingLayout.PITCH*unit;
        }
        // Hit-test in safe coordinates, including both system inset margins.
        GameViewport v=h.viewport;
        briefingHit.set(v.x(0),v.y(0),v.x(v.pixelWidth),v.y(v.pixelHeight));
    }

    private void buildLanguage() {
        // Native 1004 is one continuous 140x100 list, five 20px rows.
        u=Math.min(w/176f,H/208f);
        nativeTextTitle(t(88),H*.5f-69*u);
        languageList.set(x-71*u,H*.5f-51*u,x+69*u,H*.5f+49*u);
        for(int i=0;i<5 && page+i<m.languages.length;i++){
            int at=page+i;
            String key=m.languages[at];
            String name=t(410+Integer.parseInt(key));
            keys.add(new Key(LANGUAGE+at,x-u,languageList.top+(10+20*i)*u,70*u,10*u,70*u,
                    name.isEmpty()?h.langName(key):name,key.equals(m.language),0));
        }
        add(GO_BACK,t(202),H*.5f+71*u,50,false);
    }

    boolean languageListContains(float px,float py) {
        return m.screen==LANG && screen==LANG && !dirty && languageList.contains(px,py);
    }

    float languageRowHeight() {return 20*u;}

    boolean shiftLanguage(int by) {
        if(m.screen!=LANG||by==0)return false;
        int next=Math.max(0,Math.min(Math.max(0,m.languages.length-5),m.page+by));
        if(next==m.page)return false;
        m.page=next;dirty=true;h.invalidate();
        return true;
    }

    boolean moveLanguageFocus(int dy){
        if(m.screen!=LANG||screen!=LANG||dirty||dy==0)return false;
        int focus=h.focus;
        if(focus==0 && dy<0 && shiftLanguage(-1))return true;
        if(focus==4 && dy>0 && shiftLanguage(1))return true;
        return false;
    }

    private void instructionsPage() {
        // SIS pages 1009–1013. Text is already split into authored rows,
        // so blank locale rows still occupy their original positions.
        u=Math.min(w/176f,H/208f);
        int first=120+Math.floorMod(page,5)*10;
        label(t(first),x,H*.5f-89*u,12,170,Color.WHITE,false);
        for(int i=0;i<9;i++)
            label(t(first+1+i),x,H*.5f+(-59+i*15)*u,10,170,Color.WHITE,false);
        float cy=H*.5f+86*u;
        keys.add(new Key(HELP_NEXT,x-44*u,cy,30*u,10*u,34*u,t(200),false,0));
        keys.add(new Key(HELP_PREV,x+44*u,cy,30*u,10*u,34*u,t(201),false,0));
    }

    private void copyrightPage() {
        // SIS 1025: copyright notices are their own screen, not a staff page.
        u=Math.min(w/176f,H/208f);
        label(t(396),x,H*.5f-89*u,12,170,Color.WHITE,false);
        int[] ids={397,398,399,400,401,402,407,408,409};
        for(int i=0;i<ids.length;i++)
            label(t(ids[i]),x,H*.5f+(-59+i*15)*u,10,170,Color.WHITE,false);
        add(GO_BACK,t(202),H*.5f+86*u,50,false);
    }

    private void leaderboardLabel(String text,float x,float y,float size,float width,int color,
                                  Paint.Align alignment) {
        Label a=make(text,x,y,size,width,color,false);
        a.align=alignment;
        labels.add(a);
    }

    private void leaderboard() {
        SisLeaderboardLayout layout=new SisLeaderboardLayout(w,H,Math.round(w*h.viewport.unit));
        CampaignLeaderboard.Entry[] board=m.leaderboard();
        u=layout.scale;
        leaderboardLabel(t(197),w*.5f,layout.titleY()+10*u,12*u,w-12*u,
                Color.WHITE,Paint.Align.CENTER);
        for(int i=0;i<CampaignLeaderboard.VISIBLE_ROWS;i++){
            CampaignLeaderboard.Entry r=board[i];
            float cy=layout.rowY(i)+10*u;
            leaderboardLabel(t(52+i),layout.x(10),cy,10*u,10*u,
                    SisLeaderboardLayout.rankColor(i),Paint.Align.LEFT);
            leaderboardLabel(CampaignLeaderboard.scoreText(r.score),layout.x(106),cy,13*u,80*u,
                    SisLeaderboardLayout.scoreColor(i),Paint.Align.RIGHT);
            leaderboardLabel(t(205).replace("%U",Integer.toUnsignedString(r.level)),
                    layout.x(104),cy-6*u,8*u,70*u,SisLeaderboardLayout.levelColor(i),Paint.Align.LEFT);
            leaderboardLabel(t(58).replace("%U",Integer.toUnsignedString(r.elapsedSeconds)),
                    layout.x(104),cy+6*u,8*u,70*u,SisLeaderboardLayout.timeColor(i),Paint.Align.LEFT);
        }
        add(GO_BACK,t(202),layout.backY()+.5f*layout.backHeight(),50,false);
    }

    void build(){
        int old=screen,oldPage=page;
        screen=m.screen;page=m.page;lang=m.language;level=m.selection;
        if(screen!=old || sub!=inkSub){
            pageInk.reset();pendingSelectArrow=0;inkSub=sub;
        }
        dirty=false; gen++;hasPanel=false;hasHeading=false;previous=-1;
        w=h.W;H=h.H;x=w*.5f;u=Math.min(w/176f,H/268f);
        top=Math.max(25*u,H*.145f);btm=H-Math.max(21*u,H*.106f);
        ornaments.rewind();frame.rewind();labels.clear();keys.clear();
        int initial=0;
        switch(screen){
        case OPTIONS: options();if(sub==RESET||sub==ERASE)initial=1;break;
        case HIGH:
            leaderboard();
            break;
        case LANG:
            buildLanguage();
            break;
        case HELP:
            instructionsPage();
            break;
        case CREDITS:
            if(!staffFromOptions)copyrightPage();
            break;
        case SELECT:
            // Menu 1018: title, two text entries, spacers, CLeftRightButton (76), back (5).
            boolean preview=m.selectionPreviewUnlocked();
            title(t(195),H*(preview?.11f:.275f));
            String num=t(205).replace("%U",Integer.toString(m.chapter));
            label(m.game.bonus?t(206):num,x,H*(preview?.195f:.425f),9,151*u,DIM,false);
            label(t(m.game.nameId),x,preview?H*.195f+15*u:H*.5f,11,151*u,INK,true);
            float selectRow=H*(preview?.807f:.65f);
            arrows(selectRow,true);add(202,t(202),preview?selectRow+24*u:H*.725f,50,false);initial=1;break;
        case PAUSE:
            if(sub==END_CONFIRM){
                nativeTextTitle(t(69),stacked(3,0));
                add(203,t(203),stacked(3,1),50,false);
                add(GO_BACK,t(204),stacked(3,2),50,false);
                initial=1;
            }else{
                nativeTextTitle(t(111),stacked(5,0));row(112,stacked(5,1));
                row(119,stacked(5,2));row(113,stacked(5,3));row(114,stacked(5,4));
            }
            break;
        case INTRO:
            briefing();break;
        case COMPLETE:case OVER:
            boolean win=screen==COMPLETE;
            title(t(win?(m.game.bonus?212:211):115),top);
            label(t(m.game.nameId),x,H*.33f,11,150*u,INK,true);
            if(win){
                OrdinaryCompletionSequence result=m.game.completionScene;
                int award=result!=null&&!result.active()
                        ? result.timeBonus : (int)Math.ceil(m.game.time)*10;
                label(t(213)+"    +"+award,x,H*.43f,9,150*u,DIM,false);
            }
            label(t(214)+"    "+m.game.score,x,H*.525f,12,150*u,INK,true);
            row(win?211:115,win?t(m.practice?195:68):tr("重试","Retry"),btm-24*u);row(118,btm);break;
        case END:
            if (!m.showingSisEpilogue()) prose(span(231,238),H*.37f,btm-22*u,9,true);
            row(118,m.practice && m.showingSisEpilogue() ? tr("返回选关","Back to level select") : t(118),btm);break;
        default:throw new IllegalStateException("Unexpected panel "+screen);
        }
        if(preferred>=0)initial=preferred;
        else if(old==screen && h.focusScreen==screen && (screen!=LANG||page==oldPage) && screen!=SELECT)initial=h.focus;
        if(initial<0||initial>=keys.size())initial=0;
        h.focusScreen=screen;h.focus=initial;preferred=-1;
    }
    void write(Canvas c,Label a,int color){
        p.setColor(color);p.setTextSize(a.size);SisMenu.letters(p,a.strong);
        p.setTextAlign(a.align);c.drawText(a.value,a.x,a.y,p);p.setStyle(Paint.Style.FILL);
        p.setTextAlign(Paint.Align.CENTER);
    }
    private void drawStaffRoll(Canvas c,double elapsed) {
        if(staffStart<0)staffStart=elapsed;
        int tick=(int)((elapsed-staffStart)*1e9/OriginalWorldClock.PERIOD_NS);
        float scale=Math.min(w/240f,H/320f);
        float y=320f-2f*tick;
        int saved=c.save();
        c.translate((w-240f*scale)*.5f,(H-320f*scale)*.5f);
        c.scale(scale,scale);
        c.clipRect(0f,0f,240f,320f);
        p.setTextAlign(Paint.Align.CENTER);
        for(int i=0;i<EpiloguePostlude.CREDITS_IDS.length;i++) {
            int id=EpiloguePostlude.CREDITS_IDS[i];
            String text=t(id);
            if(!EpiloguePostlude.hasCreditRow(i,text))continue;
            int row=EpiloguePostlude.rowHeight(i);
            if(id!=10 && y>=-30f && y<320f)
                write(c,make(text,120,y,row==20?12:17,232,Color.WHITE,false),Color.WHITE);
            y+=row;
        }
        c.restoreToCount(saved);
        if(y+30f<0f){
            staffFromOptions=false;staffStart=-1;
            m.menu();parent.home(0);
            return;
        }
        // Original Select/Back key dismissal, mapped to a tap when no keys exist.
        staffTouch.set(0,0,w,H);
        h.bounds.add(staffTouch);h.actions.add(closeStaff);
    }

    void render(Canvas c,double elapsed){
        if(dirty||screen!=m.screen||page!=m.page||!m.language.equals(lang)||w!=h.W||H!=h.H||level!=m.selection) build();
        if(m.running && !SisMenu.world(m))h.postInvalidateOnAnimation();
        p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
        if(staffRollActive()){drawStaffRoll(c,elapsed);return;}
        if(screen==INTRO){
            h.bounds.add(briefingHit);
            h.actions.add(advanceBriefing);
            for(Label a:labels)write(c,a,a.color);
            return;
        }
        if(screen==SELECT && m.selectionPreviewUnlocked()){
            p.setColor(0xcc00000a);c.drawRect(0,0,w,H*.195f+25*u,p);
            c.drawRect(0,H*.807f-15*u,w,H,p);
        }
        if(screen==END)parent.victory(c,H*.205f,130*u);
        boolean moving=parent!=null&&parent.movingSubmenu(),outgoing=parent!=null&&parent.outgoingSubmenu();
        if(moving&&hasHeading){
            int save=c.save();parent.moveSubmenuInk(c,headingY,10*u);
            p.setColor(0xff6358ae);c.drawPath(ornaments,p);c.restoreToCount(save);
        } else {
            p.setColor(0xff6358ae);c.drawPath(ornaments,p);
        }
        if(hasPanel){
            p.setColor(0xe50b0736);c.drawPath(frame,p);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.7f*u);p.setColor(0xff544ca1);
            c.drawPath(frame,p);p.setStyle(Paint.Style.FILL);
        }
        if(!moving)for(int j=0;j<labels.size();j++){Label a=labels.get(j);write(c,a,a.color);}
        boolean down=!h.menuTouches.isEmpty();
        if(down)for(Main.Hud.MenuTouch touch:h.menuTouches.values())
            for(int j=0;j<keys.size();j++)if(touch.action==keys.get(j))h.focus=j;
        if(previous!=h.focus){previous=h.focus;since=elapsed;}
        double pulse=.5+.5*Math.cos((elapsed-since)*Math.PI*2/1.35);
        int mark=down?142:78+(int)(pulse*27),light=170+(int)(pulse*42);
        boolean nativeColors=screen==OPTIONS||screen==SELECT||screen==HIGH||screen==HELP||screen==CREDITS||screen==PAUSE||screen==LANG;
        if(nativeColors){
            pageInk.advance(screen==SELECT&&h.focus<3?1:h.focus,elapsed);
            if(pendingSelectArrow!=0){pageInk.flashArrow(pendingSelectArrow);pendingSelectArrow=0;}
        }
        if(screen==LANG && !moving){
            p.setColor(SisLeaderboardLayout.rgb(0x106));c.drawRect(languageList,p);
            p.setColor(SisLeaderboardLayout.rgb(0x888));p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(u);c.drawRect(languageList,p);p.setStyle(Paint.Style.FILL);
        }
        for(int j=0;j<keys.size();j++){
            Key key=keys.get(j);
            if(!outgoing){h.bounds.add(key.hit);h.actions.add(key);}
            if(screen==LANG && key.command>=LANGUAGE){
                if(!moving){
                    int ink=SisLeaderboardLayout.rgb(h.focus==j?0xaaa:0x888);
                    Label a=make(key.caption.value,languageList.left+6*u,key.hit.centerY(),12*u,128*u,ink,false);
                    a.align=Paint.Align.LEFT;write(c,a,ink);
                }
                continue;
            }
            if(screen==SELECT && (j==0||j==2))continue;
            if(soundSelector(key) && !moving){drawSoundSelector(c,key,h.focus==j,elapsed);continue;}
            if(moving){c.save();parent.moveSubmenuInk(c,key.hit.centerY(),10*u);}
            boolean active=h.focus==j||(screen==SELECT&&j==1&&h.focus<3);
            p.setColor(nativeColors?pageInk.body(j):active?Color.rgb(mark+17,mark,mark+90):key.checked?0xff342782:BLUE);
            c.drawPath(key.body,p);
            if(active){
                p.setColor(nativeColors?pageInk.rail(j):Color.rgb(light,light,255));p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(u*.88f);c.drawPath(key.border,p);p.setStyle(Paint.Style.FILL);
            }
            if(!moving){
                p.setColor(active?Color.WHITE:DIM);c.drawPath(key.tri,p);
                write(c,key.caption,nativeColors?pageInk.label(j):active||key.checked?INK:DIM);
            }
            if(!moving&&screen==SELECT&&j==1){
                for(int k=0;k<=2;k+=2){
                    p.setColor(pageInk.arrow(k==0?-1:1));
                    c.drawPath(keys.get(k).tri,p);
                }
            }
            if(moving)c.restore();
        }
    }
}
