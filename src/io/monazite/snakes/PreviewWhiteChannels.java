package io.monazite.snakes;

import io.monazite.snakes.Game;
import java.util.IdentityHashMap;
import java.util.Iterator;

/* loaded from: classes.dex */
final class PreviewWhiteChannels {
    private final IdentityHashMap<Game.Rule, Integer> active = new IdentityHashMap<>();
    private Game owner;
    Game.WhiteDraw[] plates;
    private boolean selection;
    private int tick;
    private OriginalWhiteOccupancy visible;

    PreviewWhiteChannels() {
    }

    void clear() {
        this.owner = null;
        this.visible = null;
        this.plates = null;
        this.active.clear();
    }

    void sample(Game game, boolean z) {
        int length;
        int i = (int) (game.visualClock * 21.333788f);
        int i2 = 0;
        if (game != this.owner || z != this.selection || i < this.tick) {
            clear();
            this.owner = game;
            this.selection = z;
            this.tick = i;
            this.visible = new OriginalWhiteOccupancy(game, game.levelName);
            this.visible.reset();
            rememberActive();
            int i3 = 1;
            if (z) {
                Iterator<Game.Rule> it = game.rules.iterator();
                int iMax = 1;
                while (it.hasNext()) {
                    Game.Rule next = it.next();
                    if (next.on && next.point >= 0 && (length = game.routes[next.point].length) > 1) {
                        iMax = Math.max(iMax, length + 7);
                    }
                }
                i3 = iMax;
            }
            while (i2 < i3) {
                step();
                i2++;
            }
            this.plates = this.visible.drawSnapshot();
            return;
        }
        boolean zSynchronizeRules = synchronizeRules();
        int iMin = Math.min(8, i - this.tick);
        while (i2 < iMin) {
            step();
            i2++;
        }
        this.tick = i;
        if (zSynchronizeRules || iMin > 0) {
            this.plates = this.visible.drawSnapshot();
        }
    }

    private void step() {
        this.visible.beginWorld();
        this.visible.endWorld();
    }

    private static int key(Game.Rule rule) {
        return Float.floatToIntBits(rule.deadline);
    }

    private void rememberActive() {
        Iterator<Game.Rule> it = this.owner.rules.iterator();
        while (it.hasNext()) {
            Game.Rule next = it.next();
            if (next.on) {
                this.active.put(next, Integer.valueOf(key(next)));
            }
        }
    }

    private boolean synchronizeRules() {
        Iterator<Game.Rule> it = this.owner.rules.iterator();
        boolean z = false;
        while (it.hasNext()) {
            Game.Rule next = it.next();
            Integer num = this.active.get(next);
            if (next.on) {
                int iKey = key(next);
                if (num == null || num.intValue() != iKey) {
                    this.visible.rule(next, true);
                    this.active.put(next, Integer.valueOf(iKey));
                    z = true;
                }
            } else if (num != null) {
                this.visible.rule(next, false);
                this.active.remove(next);
                z = true;
            }
        }
        return z;
    }

    int floorColor(int i) {
        return this.visible.floorColor(i);
    }

    boolean isSwitch(Game.Rule rule) {
        return this.visible.isSwitch(rule);
    }
}
