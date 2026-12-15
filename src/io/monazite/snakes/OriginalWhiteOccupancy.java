package io.monazite.snakes;

import io.monazite.snakes.Game;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;

/* loaded from: classes.dex */
final class OriginalWhiteOccupancy {
    static final int DROP = -1;
    static final int PATH = 102400;
    static final int RULE = -2;
    static final int SWITCH = 106496;
    final int[] floor444;
    final Game game;
    long generation;
    private final String level;
    final Map<Integer, Item> slots = new HashMap();
    final IdentityHashMap<Game.Rule, Route> paths = new IdentityHashMap<>();

    static final class Item {
        int angleQ12;
        final int cell;
        final long generation;
        final Object owner;
        int q12;
        int rgb444;
        int timer = OriginalWhiteOccupancy.DROP;
        final int type;

        Item(Object obj, int i, int i2, int i3, long j) {
            this.owner = obj;
            this.type = i;
            this.cell = i2;
            this.q12 = i3;
            this.generation = j;
            this.rgb444 = i == OriginalWhiteOccupancy.SWITCH ? 240 : 15;
            this.angleQ12 = plate() ? 128 : 0;
        }

        boolean plate() {
            return this.type == OriginalWhiteOccupancy.PATH || this.type == OriginalWhiteOccupancy.SWITCH;
        }
    }

    static final class Route {
        boolean active;
        final int[] authored;
        boolean clearGroundOnInactiveTick;
        int next;
        int dir = 1;
        int historyAt = OriginalWhiteOccupancy.DROP;
        final int[] history = new int[8];

        Route(int[] iArr) {
            this.authored = (int[]) iArr.clone();
            clearHistory();
        }

        void clearHistory() {
            Arrays.fill(this.history, OriginalWhiteOccupancy.DROP);
            this.historyAt = OriginalWhiteOccupancy.DROP;
        }
    }

    OriginalWhiteOccupancy(Game game, String str) {
        this.game = game;
        this.level = str;
        this.floor444 = new int[game.colors.length];
        Arrays.fill(this.floor444, DROP);
        Iterator<Game.Rule> it = game.rules.iterator();
        while (it.hasNext()) {
            Game.Rule next = it.next();
            if (next.point >= 0 && game.routes[next.point].length > 1) {
                this.paths.put(next, new Route(game.routes[next.point]));
            }
        }
    }

    Item claim(int i, Object obj, int i2, int i3) {
        if (!this.game.onMap(i) || this.slots.containsKey(Integer.valueOf(i))) {
            return null;
        }
        long j = this.generation + 1;
        this.generation = j;
        Item item = new Item(obj, i2, i, i3, j);
        this.slots.put(Integer.valueOf(i), item);
        return item;
    }

    boolean release(Item item) {
        if (item == null || this.slots.get(Integer.valueOf(item.cell)) != item || this.slots.get(Integer.valueOf(item.cell)).generation != item.generation) {
            return false;
        }
        this.slots.remove(Integer.valueOf(item.cell));
        return true;
    }

    void ageExisting() {
        Iterator it = new ArrayList(this.slots.values()).iterator();
        while (it.hasNext()) {
            Item item = (Item) it.next();
            if (item.timer == 0) {
                release(item);
            } else {
                if (item.plate()) {
                    item.angleQ12 = (item.angleQ12 + 128) & 4095;
                }
                if (item.timer > 0) {
                    int i = item.timer + DROP;
                    item.timer = i;
                    item.q12 = i * 512;
                } else if (item.plate()) {
                    item.q12 = Math.min(4096, item.q12 + 512);
                }
            }
        }
    }

    private void retirePlateAt(int i) {
        Item item = this.slots.get(Integer.valueOf(i));
        if (item != null) {
            if (item.type == PATH || item.type == SWITCH) {
                release(item);
            }
        }
    }

    void activateSweep(Game.Rule rule) {
        Route route = this.paths.get(rule);
        if (route != null) {
            route.active = true;
            route.clearGroundOnInactiveTick = true;
            route.next = 0;
            route.dir = 1;
        }
    }

    void runSweep(Game.Rule rule) {
        Item item;
        Route route = this.paths.get(rule);
        if (route == null) {
            return;
        }
        if (!rule.on || !route.active) {
            if (route.clearGroundOnInactiveTick) {
                for (int i : route.authored) {
                    this.floor444[i] = DROP;
                }
                route.clearGroundOnInactiveTick = false;
                return;
            }
            return;
        }
        int i2 = route.authored[route.next];
        this.floor444[i2] = 8;
        claim(i2, rule, PATH, 512);
        if (route.historyAt < 0) {
            route.historyAt = 0;
            route.history[0] = i2;
        }
        route.historyAt = (route.historyAt + 1) & 7;
        route.history[route.historyAt] = i2;
        for (int i3 = 7; i3 >= 0; i3 += DROP) {
            int i4 = route.history[(route.historyAt - i3) & 7];
            if (i4 >= 0 && this.floor444[i4] >= 0) {
                this.floor444[i4] = OriginalWhitePlatePose.pathTint(i3);
            }
        }
        for (int i5 = 7; i5 >= 0; i5 += DROP) {
            int i6 = route.history[(route.historyAt - i5) & 7];
            if (i6 >= 0 && (item = this.slots.get(Integer.valueOf(i6))) != null && item.type == PATH && item.owner == rule) {
                item.rgb444 = SisEffects.plate(i5);
            }
        }
        route.next += route.dir;
        if (route.next != route.authored.length) {
            if (route.next < 0) {
                route.next = 1;
                route.dir = 1;
                return;
            }
            return;
        }
        route.next = route.authored.length + RULE;
        route.dir = DROP;
    }

    void deactivateSweep(Game.Rule rule) {
        Route route = this.paths.get(rule);
        if (route == null || !route.active) {
            return;
        }
        route.active = false;
        for (int i : route.authored) {
            Item item = this.slots.get(Integer.valueOf(i));
            if (item != null && item.owner == rule && item.type == PATH) {
                item.timer = 8;
            }
        }
    }

    void reset() {
        this.slots.clear();
        Arrays.fill(this.floor444, DROP);
        for (Route route : this.paths.values()) {
            route.active = false;
            route.clearGroundOnInactiveTick = false;
            route.clearHistory();
        }
        Iterator<Game.Drop> it = this.game.drops.iterator();
        while (it.hasNext()) {
            added(it.next());
        }
        Iterator<Game.Rule> it2 = this.game.rules.iterator();
        while (it2.hasNext()) {
            Game.Rule next = it2.next();
            if (next.on) {
                rule(next, true);
            }
        }
    }

    void rule(Game.Rule rule, boolean z) {
        if (z) {
            if (!this.paths.containsKey(rule)) {
                observeRule(rule, isSwitch(rule));
                return;
            } else {
                activateSweep(rule);
                return;
            }
        }
        if (!this.paths.containsKey(rule)) {
            Iterator it = new ArrayList(this.slots.values()).iterator();
            while (it.hasNext()) {
                Item item = (Item) it.next();
                if (item.owner == rule) {
                    release(item);
                }
            }
            return;
        }
        deactivateSweep(rule);
    }

    void added(Game.Drop drop) {
        observeDrop(drop);
    }

    void removed(Game.Drop drop) {
        Item item = this.slots.get(Integer.valueOf(drop.pos));
        if (item == null || item.owner != drop) {
            return;
        }
        release(item);
    }

    Item touch(int i, int i2) {
        Item item = this.slots.get(Integer.valueOf(i2));
        if (i == i2 || item == null || item.type != PATH || !release(item)) {
            return null;
        }
        return item;
    }

    boolean permitPickup(Game.Rule rule, int i) {
        if (!isSwitch(rule)) {
            return true;
        }
        Item item = this.slots.get(Integer.valueOf(i));
        if (item == null || item.owner != rule || item.type != SWITCH) {
            return false;
        }
        return release(item);
    }

    int floorColor(int i) {
        return this.floor444[i] < 0 ? DROP : PathLight.rgb444(this.floor444[i]);
    }

    boolean isSwitch(Game.Rule rule) {
        return this.level.equals("level-25") && rule.id == 304 && rule.point == 22 && this.game.routes[22].length == 1 && this.game.routes[22][0] == this.game.idx(31, 23, 0);
    }

    Game.WhiteDraw[] drawSnapshot() {
        ArrayList arrayList = new ArrayList();
        for (Item item : this.slots.values()) {
            if (item.type == PATH || item.type == SWITCH) {
                if (item.q12 > 0) {
                    arrayList.add(new Game.WhiteDraw(item.cell, item.type, item.q12, item.rgb444, item.generation, item.angleQ12));
                }
            }
        }
        return (Game.WhiteDraw[]) arrayList.toArray(new Game.WhiteDraw[0]);
    }

    void beginWorld() {
        ageExisting();
    }

    void endWorld() {
        Iterator<Game.Rule> it = this.game.rules.iterator();
        while (it.hasNext()) {
            runSweep(it.next());
        }
    }

    Item observeDrop(Game.Drop drop) {
        retirePlateAt(drop.pos);
        return claim(drop.pos, drop, DROP, 4096);
    }

    Item observeRule(Game.Rule rule, boolean z) {
        if (!rule.on || rule.point < 0 || this.game.routes[rule.point].length != 1) {
            return null;
        }
        int i = this.game.routes[rule.point][0];
        if (!z) {
            retirePlateAt(i);
        }
        return claim(i, rule, z ? SWITCH : RULE, z ? 512 : 4096);
    }
}
