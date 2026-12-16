package io.monazite.snakes;

import android.graphics.*;
import android.os.SystemClock;

/** S60 menu 1000. The background uses device pixels, the rows use safe HUD coordinates. */
final class SisMenu {
    // Ask the system for the native medium face. Never simulate weight with strokes.
    static final Typeface BUTTON=android.os.Build.VERSION.SDK_INT>=28
        ? Typeface.create(Typeface.SANS_SERIF,500,false)
        : Typeface.create("sans-serif-medium",Typeface.NORMAL);
    static final float EM=12f;
    static final int DIM=0xff9692d0,INK=0xffefeeff;
    static void letters(Paint p,boolean prominent){
        p.setTypeface(prominent?BUTTON:Typeface.DEFAULT);
        p.setStyle(Paint.Style.FILL);
        p.setFakeBoldText(false);
    }
    private static final int[] ROOT={59,63,62,119,403,64};
    private static final int[] START={60,195,202};
    private static final int[] RESUME={68,60,195,202};
    private static final int[] RESTART={204,203}, QUIT={204,203};
    private final SisPages pages;
    private final Main m;
    private final Main.Hud h;
    private int logoAlpha=66;
    private final Paint face=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edge=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
    private final Paint.FontMetrics fm=new Paint.FontMetrics();
    private final RectF dest=new RectF(),skipArea=new RectF();
    private final Path body=new Path(),rails=new Path();
    private final RectF[] hits=new RectF[6];
    private final String[] names=new String[6];
    private final float[] sizes=new float[6];
    private final Runnable[] commands=new Runnable[6];
    private int[] list=ROOT;
    private boolean master;
    private Picture logo,nokia;
    private boolean splash;
    private long launched;
    private final Runnable skip=new Runnable(){ public void run(){dismiss();} };
    private void dismiss(){
        splash=false;nokia=null;
        h.menuTouches.clear();h.layoutScreen=-1;h.invalidate();
    }
    private Picture readLogo(String file){return SisVectorLogo.read(file);}
    private void drawLogo(Canvas c,Picture p){
        if(p==null)return;
        if(logoAlpha==255){c.drawPicture(p,dest);return;}
        int save=c.saveLayerAlpha(dest,logoAlpha);
        try{c.drawPicture(p,dest);}finally{c.restoreToCount(save);}
    }
    private float w, height, pitch, centerY, half, size;
    private long last;
    private double elapsed;
    private String locale;
    private int rootFocus, previous=-1;
    private final RootMenuInk rootInk=new RootMenuInk();
    private double rootEntered=-1, rootExitAt, rootMotionClock;
    private long rootMotionFrame;
    private Runnable rootNext;
    private boolean rootToSubmenu, applyingSubmenu;
    private int lastSubmenuPage;
    private final SubmenuMotion submenu=new SubmenuMotion();
    static final int PLAY_LIST=1007, OPTIONS_PAGE=1002, SOUND_PAGE=1005, SELECT_PAGE=1018, HIGH_PAGE=1019;
    private int submenuPage(){
        if(m.screen==Main.MENU) return list==START||list==RESUME?PLAY_LIST:0;
        if(m.screen==Main.SELECT) return SELECT_PAGE;
        if(m.screen==Main.HIGH) return HIGH_PAGE;
        if(m.screen==Main.HELP) return 1009+Math.floorMod(m.page,5);
        if(m.screen==Main.CREDITS && m.page==0) return 1025;
        if(m.screen==Main.OPTIONS && m.returnTo==Main.MENU) return pages.optionsMotionPage();
        return 0;
    }
    private boolean submenuBack(){
        int page=submenuPage();
        if(page==0 || applyingSubmenu)return false;
        leaveSubmenu(page,m::onBackPressed);
        return true;
    }
    private void leaveSubmenu(int page,Runnable action){
        submenu.leave(page,action);
        h.menuTouches.clear();
        h.invalidate();
    }
    boolean deferHelp(Runnable action){
        int page=submenuPage();
        if(page<1009||page>1013||applyingSubmenu)return false;
        leaveSubmenu(page,action);
        return true;
    }
    boolean deferSound(Runnable action){
        if(submenuPage()!=OPTIONS_PAGE || applyingSubmenu)return false;
        leaveSubmenu(OPTIONS_PAGE,action);
        return true;
    }
    boolean movingSubmenu(){return submenu.moving(submenuPage());}
    boolean outgoingSubmenu(){return submenu.outgoing(submenuPage());}
    void moveSubmenuInk(Canvas c,float center,float radius){
        c.translate(0,submenu.center(center,radius,h.H));
        c.scale(1,submenu.stretch());
        c.translate(0,-center);
    }
    static boolean blocksMenuInput(Main m){
        return m.hud!=null && m.hud.sisMenu!=null && m.hud.sisMenu.outgoingSubmenu();
    }
    private void advanceSubmenu(long now){
        int page=submenuPage();
        if(page==HIGH_PAGE && lastSubmenuPage!=page && !submenu.moving(page)) submenu.enter(page,now);
        lastSubmenuPage=page;
        submenu.tick(m.running,now,page);
        Runnable route=submenu.ready(page,m.running);
        if(route==null)return;
        h.menuTouches.clear();
        h.layoutScreen=-1;
        applyingSubmenu=true;
        try{route.run();}finally{applyingSubmenu=false;}
        submenu.enter(submenuPage(),now);
        if(m.screen==Main.MENU && list==ROOT){
            // Returning to the root reuses its existing entry, not two entries.
            rootEntered=rootMotionClock-RootMenuMotion.TICK;
            rootMotionFrame=now;
        }
    }
    private void resetRootMotion(){rootEntered=-1;rootMotionFrame=0L;rootNext=null;rootToSubmenu=false;}
    private void tickRootMotion(long now) {
        if(!m.running || m.screen!=Main.MENU || list!=ROOT || splash) {
            rootMotionFrame=0L;
            return;
        }
        if(rootMotionFrame!=0L)
            rootMotionClock+=Math.min(.1,Math.max(0L,now-rootMotionFrame)*1e-9);
        rootMotionFrame=now;
    }
    private void leaveRoot(Runnable action){
        if(rootNext!=null)return;
        if(rootEntered<0)rootEntered=rootMotionClock-RootMenuMotion.DURATION;
        rootExitAt=Math.max(rootMotionClock,rootEntered+RootMenuMotion.DURATION);
        rootNext=action;
        h.invalidate();
    }
    static void pauseRootMotion(Main m) {
        if(m.hud==null || m.hud.sisMenu==null)return;
        SisMenu s=m.hud.sisMenu;
        s.submenu.pause();
        if(s.submenuPage()!=0)s.h.menuTouches.clear();
        if(m.screen!=Main.MENU || s.list!=ROOT)return;
        // Cancel a half-press, but do not drop an already released/queued tap.
        s.rootMotionFrame=0L;
        m.hud.menuTouches.clear();
    }
    private double selectedAt;

    private SisMenu(Main host){
        m=host; h=m.hud; pages=new SisPages(host,this);
        for(int i=0;i<hits.length;i++) hits[i]=new RectF();
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeJoin(Paint.Join.ROUND);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTypeface(BUTTON);
        splash=m.screen==Main.MENU&&!m.prefs.getBoolean("skipLogo",false);
        logoAlpha=66;
    }
    private static SisMenu get(Main host){
        if(host.hud.sisMenu==null) host.hud.sisMenu=new SisMenu(host);
        return host.hud.sisMenu;
    }
    static void background(Main m,Canvas c){ get(m).tiles(c); }
    static void draw(Main m,Canvas c){
        SisMenu s=get(m);
        if(m.screen==Main.MENU) {s.pages.leave();s.rows(c);}
        else {s.resetRootMotion();s.pages.render(c,s.elapsed);}
    }
    static boolean world(Main m){
        return m.screen==Main.PLAY || m.selectionPreviewUnlocked() || m.screen==Main.INTRO || m.epilogueMapActive();
    }
    boolean moveSelectFocus(int dx, int dy){return pages.moveSelectFocus(dx,dy);}
    boolean adjustSoundFocus(int dx,int dy){return pages.adjustSoundFocus(dx,dy);}
    boolean adjustSoundTouch(Runnable action,float x){return pages.adjustSoundTouch(action,x);}
    boolean languageListContains(float x,float y){return pages.languageListContains(x,y);}
    float languageRowHeight(){return pages.languageRowHeight();}
    boolean shiftLanguage(int by){return pages.shiftLanguage(by);}
    boolean moveLanguageFocus(int dy){return pages.moveLanguageFocus(dy);}


    boolean selectTitleHit(float x,float y){return pages.selectTitleHit(x,y);}
    void selectionChanged(){pages.dirty=true;}
    void selectBack(){
        boolean progress=m.prefs.contains("at");
        int focus=(progress?1:0)+(m.selectFromPracticeMenu()?1:0);
        list=ROOT; m.menu();show(progress?RESUME:START,focus);
    }
    void exitConfirm(){show(QUIT,0);}
    void home(int i){rootFocus=i;m.screen=Main.MENU;show(ROOT,i);}

    static boolean back(Main m){
        if(m.hud==null) return false;
        if(m.hud.sisMenu!=null && m.hud.sisMenu.submenuBack())return true;
        if(m.screen!=Main.MENU) return m.hud.sisMenu!=null && m.hud.sisMenu.pages.back();
        SisMenu s=m.hud.sisMenu;
        if(s==null) return false;
        if(s.splash){s.dismiss();return true;}
        if(s.list==ROOT){s.leaveRoot(s::exitConfirm);return true;}
        if(s.list==RESTART) s.show(RESUME,1); else s.show(ROOT,s.list==QUIT?5:0);
        return true;
    }


    private void tiles(Canvas c){
        long now=SystemClock.elapsedRealtimeNanos();
        if(last!=0) elapsed+=Math.min(0.1,(now-last)*1e-9);
        last=now;
        if(m.screen!=Main.MENU)splash=false;
        tickRootMotion(now);
        if(m.screen==Main.MENU && list==ROOT && rootToSubmenu && m.running && rootNext!=null && rootMotionClock-rootExitAt+1e-10>=RootMenuMotion.DURATION){
            Runnable action=rootNext;
            resetRootMotion();
            action.run();
            submenu.enter(submenuPage(),now);
        }
        advanceSubmenu(now);
        if(!world(m)) c.drawColor(Color.BLACK);
        if(pages.staffRollActive())return;
        if(world(m) && m.screen!=Main.INTRO) {c.drawColor(0x26000008);return;}
        final float width=h.getWidth(), tall=h.getHeight();
        boolean next=m.screen==Main.END || m.prefs.getBoolean("master",false);
        if(logo==null || next!=master){
            master=next;
            logo=readLogo(master?"mastlogo":"mainlogo");
        }
        // The training map is opaque GL geometry. Its tiles must be
        // submitted behind it, leaving only the instructions on this Canvas.
        if(m.screen==Main.INTRO)return;
        if(splash){
            if(launched==0)launched=now;
            long age=(now-launched)/1000000L;
            if(age<2450){
                boolean first=age<950;
                if(first&&nokia==null)nokia=readLogo("splashn");
                Picture b=first?nokia:logo;
                float dx=Math.min(width,tall)*(first?105f:167f)/352f,dy=dx*b.getHeight()/b.getWidth();
                float y=tall*(first?.5f:.375f);
                dest.set(width*.5f-dx,y-dy,width*.5f+dx,y+dy);
                logoAlpha=255;drawLogo(c,b);
                if(!first){
                    text.setColor(DIM);letters(text,false);
                    for(int i=404;i<=406;i++){
                        String v=m.t(i);
                        text.setTextSize(Math.min(width/22,tall/31));
                        text.setTextSize(text.getTextSize()*Math.min(1,width*.93f/Math.max(1,text.measureText(v))));
                        c.drawText(v,width*.5f,tall*(.72f+.047f*(i-404)),text);
                    }
                }
                return;
            }
            dismiss();
        }
        logoAlpha=m.screen==Main.MENU?66:40;
        if(m.screen==Main.MENU && list==ROOT) repeatRoot(c,width,tall);
        else repeat(c,null,width,tall);
    }

    private void repeatRoot(Canvas c,float width,float tall){
        if(width<=0||tall<=0)return;
        // Retain the existing HD tile size, density, and alpha. Only the
        // root-page placement is adapted from the native A/B screen scroll.
        float lw=Math.min(width*.94f,tall*.50f),lh=lw*65f/167f;
        double travel=RootMenuScroll.travel(elapsed,width,tall);
        float originX=RootMenuScroll.offset(travel,width);
        float originY=RootMenuScroll.offset(travel,tall);
        for(int panel=0;panel<2;panel++){
            int phase=RootMenuScroll.staggered(travel,tall,panel)?1:0;
            for(int j=0;j<4;j++){
                float top=originY+(panel+j*.25f)*tall;
                if(top>=tall||top+lh<=0)continue;
                float left=originX+(((j^phase)&1)==0?.5f:0f)*width-lw*.5f;
                if(left>0)left-=width;
                for(;left<width;left+=width){
                    if(left+lw<=0)continue;
                    dest.set(left,top,left+lw,top+lh);
                    drawLogo(c,logo);
                }
            }
        }
    }

    void briefingBackground(Scene scene){
        if(logo==null)return;
        logoAlpha=66;
        repeat(null,scene,scene.width,scene.height);
    }

    void paintTile(Canvas c,int width,int height){
        dest.set(0,0,width,height);
        drawLogo(c,logo);
    }

    private void repeat(Canvas c,Scene scene,float width,float tall){
        // Two staggered rows per repeat. No per-frame scaling allocation or tiled bitmap.
        float lw=Math.min(width*.94f,tall*.50f);
        float lh=lw*65f/167f;
        float gap=Math.max(lh*1.12f,tall*.25f);
        if(scene!=null)scene.prepareBriefingTile(this,master,Math.round(lw),Math.round(lh));
        double travel=elapsed*Math.min(width,tall)*.18;
        float x=(float)(travel%width),y=(float)(travel%(2*gap));
        for(int j=0;j*gap-y<tall;j++){
            float top=j*gap-y;
            if(top+lh<0) continue;
            float first=width*((j&1)==0?.5f:0f)-x-lw*.5f;
            for(float left=first;left<width;left+=width){
                if(left+lw<=0)continue;
                if(scene==null) {
                    dest.set(left,top,left+lw,top+lh);
                    drawLogo(c,logo);
                } else scene.drawBriefingTile(Math.round(left),Math.round(top));
            }
        }
    }

    void victory(Canvas c,float y,float width){
        float x=h.W*.5f,dy=width*32.5f/167f;
        dest.set(x-width*.5f,y-dy,x+width*.5f,y+dy);
        logoAlpha=255; drawLogo(c,logo);
    }
    private void show(int[] next,int focus){
        list=next; locale=null; previous=-1;
        resetRootMotion();
        if(next==ROOT)rootInk.reset();
        h.menuTouches.clear();
        h.layoutScreen=-1;
        h.focusScreen=Main.MENU; h.focus=focus;
        h.invalidate();
    }
    private void activate(int[] owner,int i){
        if(m.screen!=Main.MENU || owner!=list)return;
        if(list==ROOT){
            if(rootNext==null)rootToSubmenu=list[i]==59||list[i]==62||list[i]==63||list[i]==119||list[i]==403;
            leaveRoot(()->activateNow(owner,i));
            return;
        }
        if((list==START && list[i]==60) || ((list==START||list==RESUME) && list[i]==195)){
            if(!applyingSubmenu){leaveSubmenu(PLAY_LIST,()->activateNow(owner,i));return;}
        }
        activateNow(owner,i);
    }

    private void activateNow(int[] owner,int i){
        if(m.screen!=Main.MENU || owner!=list) return;
        if(list==ROOT){ rootFocus=i; rootInk.reset(); }
        h.focus=i;
        h.focusScreen=Main.MENU;
        switch(list[i]){
        case 59: show(m.prefs.contains("at")?RESUME:START,0); return;
        case 63: m.screen=Main.HIGH; break;
        case 62: m.returnTo=Main.MENU; m.screen=Main.OPTIONS; break;
        case 119: m.page=0; m.returnTo=Main.MENU; m.screen=Main.HELP; break;
        case 403: m.page=0; m.returnTo=Main.MENU; m.screen=Main.CREDITS; break;
        case 64: exitConfirm(); return;
        case 68: show(ROOT,0); m.begin(m.prefs.getInt("at",0),true,false); break;
        case 60:
            if(m.prefs.contains("at")){show(RESTART,0);return;}
            show(ROOT,0); m.enterSelect(); break;
        case 203: if(list==QUIT){m.finish();return;} show(ROOT,0); m.enterSelect(); break;
        case 204: back(m); return;
        case 195: show(ROOT,0); m.enterPracticeSelect(); break;
        case 202: back(m); return;
        default: throw new AssertionError();
        }
        h.menuTouches.clear();
        h.layoutScreen=-1;
        h.invalidate();
    }

    private void layout(){
        w=h.W; height=h.H; locale=m.language;
        // Original geometry has 120 x 20 bodies, centres 24 units apart and 4-high rails.
        float u=Math.min(w/176f,height/264f);
        pitch=u*24; half=60*u; size=10*u;
        centerY=(height-(list.length-1)*pitch)*.5f;
        float end=w*.5f+1f, neck=half+6*u, thin=2*u;
        body.rewind(); rails.rewind();
        body.moveTo(-end,-thin); body.lineTo(-neck,-thin);
        body.lineTo(-half,-size); body.lineTo(half,-size);
        body.lineTo(neck,-thin); body.lineTo(end,-thin);
        body.lineTo(end,thin); body.lineTo(neck,thin);
        body.lineTo(half,size); body.lineTo(-half,size);
        body.lineTo(-neck,thin); body.lineTo(-end,thin); body.close();
        for(int sign=-1;sign<=1;sign+=2){
            rails.moveTo(-end,sign*thin); rails.lineTo(-neck,sign*thin);
            rails.lineTo(-half,sign*size); rails.lineTo(half,sign*size);
            rails.lineTo(neck,sign*thin); rails.lineTo(end,sign*thin);
        }
        edge.setStrokeWidth(u*.88f);
        final int[] owner=list;
        for(int i=0;i<list.length;i++){
            final int idx=i;
            commands[i]=new Runnable(){ public void run(){ activate(owner,idx); } };
            String name=m.t(list[i]);
            if(name==null || name.isEmpty() || name.startsWith("qtn_")) name=m.english[list[i]];
            if(list[i]==68) name+="  ·  "+m.t(216)+" "+m.prefs.getInt("chapter",1);
            names[i]=name;
            float font=u*EM;
            text.setTextSize(font);
            sizes[i]=font*Math.min(1f,(2*half-12*u)/Math.max(1f,text.measureText(name)));
            float mid=centerY+i*pitch;
            hits[i].set(w*.5f-neck,centerY+(i-.5f)*pitch,w*.5f+neck,centerY+(i+.5f)*pitch);
        }
    }

    private void rows(Canvas c){
        if(splash){
            skipArea.set(0,0,h.W,h.H);h.bounds.add(skipArea);h.actions.add(skip);
            h.focusScreen=Main.MENU;h.focus=0;return;
        }
        letters(text,true);
        if(locale==null || !locale.equals(m.language) || h.W!=w || h.H!=height) layout();
        if(h.focusScreen!=Main.MENU || h.focus<0 || h.focus>=list.length){
            h.focus=list==ROOT?rootFocus:0; h.focusScreen=Main.MENU;
        }
        boolean down=!h.menuTouches.isEmpty();
        if(down){
            for(Main.Hud.MenuTouch t:h.menuTouches.values())
                for(int i=0;i<list.length;i++) if(t.action==commands[i]) h.focus=i;
        }
        boolean authoredRoot=list==ROOT;
        if(authoredRoot && rootEntered<0)rootEntered=rootMotionClock;
        if(authoredRoot && m.running && rootNext!=null && rootMotionClock-rootExitAt+1e-10>=RootMenuMotion.DURATION){
            Runnable action=rootNext;
            resetRootMotion();
            action.run();
            return;
        }
        boolean exit=authoredRoot && rootNext!=null && rootMotionClock>=rootExitAt;
        double rootAge=authoredRoot?rootMotionClock-(exit?rootExitAt:rootEntered):0;
        boolean movingRoot=authoredRoot && (exit||rootAge+1e-10<RootMenuMotion.DURATION);
        if(authoredRoot)rootInk.advance(h.focus,elapsed);
        if(previous!=h.focus){previous=h.focus;selectedAt=elapsed;}
        double pulse=.5+.5*Math.cos((elapsed-selectedAt)*Math.PI*2/1.35);
        boolean movingChild=movingSubmenu(),outgoingChild=outgoingSubmenu();
        if(list!=ROOT && !movingChild){
            String title=list==QUIT?m.t(98):list==RESTART?m.tr("要重新开始并覆盖进度吗？","Replace saved progress?"):m.t(61);
            text.setTextSize(half*.20f);
            text.setTextSize(text.getTextSize()*Math.min(1,w*.91f/Math.max(1,text.measureText(title))));
            letters(text,true);
            text.setColor(0xffddddff);
            c.drawText(title,w*.5f,centerY-pitch,text);
        }
        if(list!=ROOT && movingChild){
            int save=c.save();
            moveSubmenuInk(c,centerY-pitch,size);
            face.setColor(0xff6358ae);
            c.drawRect(0,centerY-pitch-2,w,centerY-pitch+2,face);
            c.restoreToCount(save);
        }
        for(int i=0;i<list.length;i++){
            if(rootNext==null && !outgoingChild){h.bounds.add(hits[i]); h.actions.add(commands[i]);}
            boolean active=i==h.focus;
            int mark=down?142:78+(int)(pulse*27);
            face.setColor(authoredRoot?rootInk.body(i):active?Color.rgb(mark+17,mark,mark+90):0xff110066);
            text.setColor(authoredRoot?rootInk.label(i):active?INK:DIM);
            text.setTextSize(sizes[i]); letters(text,true);text.getFontMetrics(fm);
            c.save();
            float rest=centerY+pitch*i;
            float scale=movingRoot?RootMenuMotion.stretch(exit,rootAge):1f;
            float y=movingRoot?RootMenuMotion.top(rest-size,height,exit,rootAge)+scale*size:rest;
            if(movingChild)moveSubmenuInk(c,rest,size);
            c.translate(w*.5f,y);
            if(movingRoot)c.scale(1f,scale);
            c.drawPath(body,face);
            if(active){
                int light=170+(int)(pulse*42);
                edge.setColor(authoredRoot?rootInk.rail(i):Color.rgb(light,light,255)); c.drawPath(rails,edge);
            }
            if(!movingRoot && !movingChild)c.drawText(names[i],0,-(fm.ascent+fm.descent)*.5f,text);
            c.restore();
        }
    }
}
