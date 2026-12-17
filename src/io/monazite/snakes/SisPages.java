package io.monazite.snakes;

import android.content.SharedPreferences;
import android.graphics.*;
import java.util.ArrayList;
import static io.monazite.snakes.Main.*;

/** Pages reached through the SIS 1000 menu. All geometry is in the HUD safe rectangle. */
final class SisPages {
    private static final int NORMAL=0,CONTROL=1,SOUND=2,DATA=3,RESET=4,ERASE=5,TOUCH=6,KEYBOARD=7;
    private static final int PREV=-1,NEXT=-2,LANGUAGE=1000,SKIP_LOGO=901,CHANGE_VIEW=900,GO_BACK=202;
    private static final int TOUCH_PICKER=902, SET_SWIPE=903, SET_TAP=904, SET_BUTTONS=905;
    private static final int TOUCH_VIBRATION=906, KEYBOARD_HELP=907;
    private static final int INK=SisMenu.INK, DIM=SisMenu.DIM, BLUE=0xff110066;
    final Main m;
    final Main.Hud h;
    final SisMenu parent;
    final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
    final ArrayList<Label> labels=new ArrayList<>();
    final ArrayList<Key> keys=new ArrayList<>();
    final Path ornaments=new Path();
    final Path frame=new Path();
    final RectF panel=new RectF();
    private final RectF titleBounds=new RectF();
    int screen=-1,page=-1,sub,preferred=-1,previous=-1,total,gen,level=-1;
    float w,H,x,u,top,btm,headingY;
    private float labelScale;
    String lang;
    boolean dirty=true,hasPanel,hasHeading;
    double since;
    private final RootMenuInk pageInk=new RootMenuInk(8);
    private int inkSub=-1,pendingSelectArrow;
    SisPages(Main main,SisMenu menu){m=main;h=m.hud;parent=menu;}
    static final class Label {
        String value; float x,y,size;int color; boolean strong;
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
            float left=arrow==0?0:L-neck,right=arrow==0?w:R+neck;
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
            if(parent!=null && parent.outgoingSubmenu())return;
            if(pageChangingCommand(command) && parent!=null && parent.deferPageChange(this::run))return;
            h.menuTouches.clear();h.layoutScreen=-1;h.focus=id;h.focusScreen=screen;
            act(command);dirty=true;h.invalidate();
        }
    }
    void leave(){if(screen!=-1){screen=-1;sub=NORMAL;dirty=true;preferred=-1;pageInk.reset();pendingSelectArrow=0;}}
    void show(int state,int child,int index){
        m.screen=state;sub=child;preferred=index;dirty=true;
        h.layoutScreen=-1;h.menuTouches.clear();h.invalidate();
    }
    void options(int idx){show(OPTIONS,NORMAL,idx);}
    int optionsMotionPage(){
        switch(sub){
        case CONTROL:return SisMenu.CONTROL_PAGE;
        case SOUND:return SisMenu.SOUND_PAGE;
        case DATA:return SisMenu.DATA_PAGE;
        case RESET:return SisMenu.RESET_PAGE;
        case ERASE:return SisMenu.ERASE_PAGE;
        case TOUCH:return SisMenu.TOUCH_MODE_PAGE;
        case KEYBOARD:return 1101;
        default:return SisMenu.OPTIONS_PAGE;
        }
    }
    private boolean pageChangingCommand(int command){
        if(screen==LANG)return command>=LANGUAGE;
        if(screen==PAUSE)return command==113 || command==119;
        if(screen!=OPTIONS)return false;
        switch(command){
        case 72:case 73:case 74:case 106:case 100:case 104:
        case KEYBOARD_HELP:case TOUCH_PICKER:case SET_SWIPE:case SET_TAP:case SET_BUTTONS:return true;
        default:return false;
        }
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
        if(m.screen==OPTIONS && sub!=NORMAL){
            if(sub==RESET||sub==ERASE)show(OPTIONS,DATA,sub==RESET?0:1);
            else if(sub==TOUCH || sub==KEYBOARD)show(OPTIONS,CONTROL,sub==TOUCH?0:m.externalKeyboardAvailable()?3:2);
            else options(sub==CONTROL?0:sub==SOUND?1:3);
            return true;
        }
        return false;
    }
    void act(int cmd){
        if(cmd==GO_BACK){m.onBackPressed();return;}
        if(cmd==PREV||cmd==NEXT){
            int d=cmd==PREV?-1:1;
            if(screen==SELECT){m.choose(m.selection+d);preferred=1;pendingSelectArrow=d;}
            else {m.page=(m.page+d+total)%total; preferred=-1;}
            return;
        }
        if(cmd>=LANGUAGE){
            String key=m.languages[cmd-LANGUAGE];
            m.strings=m.read("lang/"+key);m.language=key;
            m.prefs.edit().putString("language",key).apply();options(2);return;
        }
        switch(cmd){
        case 72:show(OPTIONS,CONTROL,0);break;
        case 73:show(OPTIONS,SOUND,0);break;
        case 74:
            m.page=0;
            for(int i=0;i<m.languages.length;i++)if(m.language.equals(m.languages[i]))m.page=i/6;
            show(LANG,NORMAL,-1);break;
        case 106:show(OPTIONS,DATA,0);break;
        case 92:m.sfx=!m.sfx;m.prefs.edit().putBoolean("fx",m.sfx).apply();break;
        case 93:m.music=!m.music;m.prefs.edit().putBoolean("music",m.music).apply();m.tune(m.track);break;
        case 94:m.volume=(m.volume+1)%11;m.prefs.edit().putInt("vol",m.volume).apply();m.tune(m.track);break;
        case SKIP_LOGO:m.prefs.edit().putBoolean("skipLogo",!m.prefs.getBoolean("skipLogo",false)).apply();break;
        case CHANGE_VIEW:m.camera();break;
        case TOUCH_VIBRATION:m.cycleTouchVibration();break;
        case KEYBOARD_HELP:show(OPTIONS,KEYBOARD,0);break;
        case TOUCH_PICKER:
            show(OPTIONS,TOUCH,m.touchMode()==TouchMode.SWIPE?0:m.touchMode()==TouchMode.TAP?1:2);
            break;
        case SET_SWIPE:case SET_TAP:case SET_BUTTONS:
            m.setTouchMode(cmd==SET_SWIPE?TouchMode.SWIPE:cmd==SET_TAP?TouchMode.TAP:TouchMode.BUTTONS);
            show(OPTIONS,CONTROL,0);
            break;
        case 100:case 104:show(OPTIONS,cmd==100?RESET:ERASE,0);break;
        case 203:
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
        case 114:leave();m.menu();break;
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
        SisMenu.letters(p,strong);
        p.setTextSize(sz*labelScale);
        a.size=sz*Math.min(1f,max*labelScale/Math.max(1,p.measureText(s)));
        p.setTextSize(a.size*labelScale);
        a.y=cy-(p.ascent()+p.descent())/(2f*labelScale);return a;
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
        float half=p.measureText(s)*.5f/labelScale;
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
        SisMenu.letters(p,false);p.setTextSize(font*u*labelScale);
        float max=143*u, maxPx=max*labelScale;
        for(String s:words){
            s=s.trim();
            if(s.isEmpty()){
                if(!lines.isEmpty()&&!lines.get(lines.size()-1).isEmpty())lines.add("");
                continue;
            }
            while(p.measureText(s)>maxPx){
                int n=p.breakText(s,true,maxPx,null);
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
            p.setTextSize(sz*u*labelScale);SisMenu.letters(p,false);
            float cx=centered?x:x-max*.5f+p.measureText(s)*.5f/labelScale;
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
    void keyboardDevicesChanged(){
        if (m.screen==OPTIONS && (sub==KEYBOARD || sub==CONTROL)) dirty=true;
    }

    String touchVibrationName(){
        switch(m.touchVibration){
            case OFF:return tr("关闭","Off");
            case LIGHT:return tr("轻","Light");
            case STRONG:return tr("强","Strong");
            default:return tr("标准","Normal");
        }
    }
    void options(){
        float gap=24*u;
        if(sub==NORMAL){
            boolean paused=m.returnTo==PAUSE;
            float start=H*.5f-(paused?1.5f:2.5f)*gap;
            title(t(71),start-34*u);
            row(72,start);row(73,start+gap);
            if(!paused){row(74,start+2*gap);row(106,start+3*gap);}
            row(SKIP_LOGO,tr("跳过启动标志","Skip intro")+"    "+
                (m.prefs.getBoolean("skipLogo",false)?tr("开","ON"):tr("关","OFF")),start+(paused?2:4)*gap);
            row(202,start+(paused?3:5)*gap);
        }else if(sub==CONTROL){
            boolean keyboard=m.externalKeyboardAvailable();
            float keyboardsRow=keyboard?24*u:0;
            title(t(72),top);prose(instructions(),top+18*u,btm-92*u-keyboardsRow,8.2f,false);
            row(TOUCH_PICKER,tr("操控方式","Control mode")+"    "+touchModeName(m.touchMode()),btm-72*u-keyboardsRow);
            row(TOUCH_VIBRATION,tr("震动强度","Vibration strength")+"    "+touchVibrationName(),btm-48*u-keyboardsRow);
            row(CHANGE_VIEW,tr("视角","Camera")+"    "+(m.camera==0?tr("自动","Auto"):m.camera),btm-24*u-keyboardsRow);
            if(keyboard) row(KEYBOARD_HELP,tr("外接键盘","External keyboard"),btm-24*u);
            row(202,btm);
        }else if(sub==KEYBOARD){
            title(tr("外接键盘","External keyboard"),top);
            String[] lines = m.externalKeyboardAvailable() ? new String[]{tr("已连接","Connected"),
                    tr("A / D 或 ← / →  左右转向","A / D or ← / →  Turn"),
                    tr("按住 W / S 或 ↑ / ↓  加速 / 减速","Hold W / S or ↑ / ↓  Speed up / brake"),
                    tr("Shift + 转向  急转","Shift + turn  Sharp turn"),
                    tr("空格  道具     C  切换视角","Space  Item     C  Switch camera"),
                    tr("按住 Q / E  左右观察","Hold Q / E  Look left / right"),
                    tr("P 或 Esc  暂停 / 恢复","P or Esc  Pause / resume"),
                    tr("回车  开始 / 确认；过场按回车推进","Enter  Start / confirm / advance cutscene"),
                    tr("在菜单中，方向键或 WASD 移动，Esc 返回","Menus: arrows or WASD to move, Esc to go back")}
                    : new String[]{tr("外接键盘已断开","External keyboard disconnected")};
            prose(lines,top+18*u,btm-18*u,8.2f,false);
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
            float cy=H*.5f-30*u;
            title(t(90),cy-36*u);
            String yes=tr("开","ON"),no=tr("关","OFF");
            row(92,t(92)+"    "+(m.sfx?yes:no),cy);
            row(93,t(93)+"    "+(m.music?yes:no),cy+gap);
            row(94,t(94)+"    "+m.volume+" / 10",cy+gap*2);
            row(GO_BACK,t(95),cy+gap*3);
        }else if(sub==DATA){
            title(t(103),H*.5f-51*u);row(100,H*.5f-16*u);
            row(104,tr("清除进度和最高分","Clear progress and scores"),H*.5f+8*u);
            row(202,H*.5f+32*u);
        }else{
            title(t(103),H*.5f-54*u);
            label(sub==RESET?t(101):tr("清除存档、通关记录和最高分？","Clear progress, mastery and scores?"),x,H*.5f-20*u,9,149*u,INK,true);
            row(GO_BACK,t(204),H*.5f+11*u);row(203,H*.5f+35*u);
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

    void build(){
        int old=screen,oldPage=page;
        screen=m.screen;page=m.page;lang=m.language;level=m.selection;
        if(screen!=old || sub!=inkSub){
            pageInk.reset();pendingSelectArrow=0;inkSub=sub;
        }
        dirty=false; gen++;hasPanel=false;hasHeading=false;previous=-1;
        w=h.W;H=h.H;x=w*.5f;u=h.viewport.menuScale(Math.min(w/176f,H/268f));
        top=Math.max(25*u,H*.145f);btm=H-Math.max(21*u,H*.106f);
        ornaments.rewind();frame.rewind();labels.clear();keys.clear();
        int initial=0;
        switch(screen){
        case OPTIONS: options();break;
        case HIGH:
            title(t(197),top);
            float cy=H*.49f;
            box(cy-67*u,cy+67*u);
            label(tr("排名","Rank"),x-56*u,cy-51*u,8,35*u,DIM,true);
            label(t(216),x-6*u,cy-51*u,8,54*u,DIM,true);
            label(t(214),x+49*u,cy-51*u,8,46*u,DIM,true);
            for(int i=0;i<CampaignLeaderboard.VISIBLE_ROWS;i++){
                int rank=page*CampaignLeaderboard.VISIBLE_ROWS+i;
                float y=cy+(i*21-29)*u;
                int points=m.prefs.getInt("top"+rank,0);
                int color=rank==0?0xffffffff:DIM;
                label(m.pad(rank+1),x-56*u,y,10,34*u,color,true);
                label(points==0?"—":m.pad(m.prefs.getInt("lv"+rank,0)),x-6*u,y,10,45*u,color,true);
                label(points==0?"0":Integer.toString(points),x+49*u,y,10,49*u,color,true);
            }
            pager((CampaignLeaderboard.CAPACITY+CampaignLeaderboard.VISIBLE_ROWS-1)
                    /CampaignLeaderboard.VISIBLE_ROWS);break;
        case LANG:
            title(t(88),top);
            for(int i=0;i<6 && page*6+i<m.languages.length;i++){
                int at=page*6+i;String key=m.languages[at];
                boolean current=key.equals(m.language);
                if(current)initial=i;
                String name=t(410+Integer.parseInt(key));
                add(LANGUAGE+at,(current?"✓  ":"")+(name.isEmpty()?h.langName(key):name), (top+btm)*.5f+(i*24-70)*u,60,current);
            }
            pager((m.languages.length+5)/6);break;
        case HELP:
            title(t(119),top);
            String[] content=page<5?span(121+page*10,129+page*10):span(242+(page-5)*7,248+(page-5)*7);
            prose(content,top+19*u,btm-44*u,9.1f,false);
            pager(20);initial=1;break;
        case CREDITS:
            title(t(page==0?396:219),top);
            if(page==0){
                String[] info=span(397,409);info[6]="";
                prose(info,top+19*u,btm-44*u,8.3f,true);
            }else prose(span(12+(page-1)*10,21+(page-1)*10),top+19*u,btm-44*u,9,true);
            pager(5);initial=1;break;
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
            title(t(111),H*.5f-69*u);row(112,H*.5f-32*u);
            row(119,H*.5f-8*u);row(113,H*.5f+16*u);row(114,H*.5f+40*u);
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
        p.setColor(color);p.setTextSize(a.size*labelScale);SisMenu.letters(p,a.strong);
        PixelText.draw(c,p,a.value,a.x,a.y*labelScale,labelScale,h.viewport.top);
    }
    private float viewportDensity;
    void render(Canvas c,double elapsed){
        if(dirty||screen!=m.screen||page!=m.page||!m.language.equals(lang)||w!=h.W||H!=h.H||level!=m.selection||labelScale!=h.unit||viewportDensity!=h.viewport.density) {
            labelScale=h.unit;
            viewportDensity=h.viewport.density;
            build();
        }
        if(m.running && !SisMenu.world(m))h.postInvalidateOnAnimation();
        p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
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
            if(moving){
                c.save();
                parent.moveSubmenuInk(c,panel.centerY(),panel.height()*.5f);
            }
            p.setColor(0xe50b0736);c.drawPath(frame,p);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.7f*u);p.setColor(0xff544ca1);
            c.drawPath(frame,p);p.setStyle(Paint.Style.FILL);
            if(moving)c.restore();
        }
        if(!moving)for(int j=0;j<labels.size();j++){Label a=labels.get(j);write(c,a,a.color);}
        boolean down=!h.menuTouches.isEmpty();
        if(down)for(Main.Hud.MenuTouch touch:h.menuTouches.values())
            for(int j=0;j<keys.size();j++)if(touch.action==keys.get(j))h.focus=j;
        if(previous!=h.focus){previous=h.focus;since=elapsed;}
        double pulse=.5+.5*Math.cos((elapsed-since)*Math.PI*2/1.35);
        int mark=down?142:78+(int)(pulse*27),light=170+(int)(pulse*42);
        boolean nativeColors=screen==OPTIONS||screen==SELECT;
        if(nativeColors){
            pageInk.advance(screen==SELECT&&h.focus<3?1:h.focus,elapsed);
            if(pendingSelectArrow!=0){pageInk.flashArrow(pendingSelectArrow);pendingSelectArrow=0;}
        }
        for(int j=0;j<keys.size();j++){
            Key key=keys.get(j);
            if(!outgoing){h.bounds.add(key.hit);h.actions.add(key);}
            if(screen==SELECT && (j==0||j==2))continue;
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
