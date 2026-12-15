package io.monazite.snakes;

/* loaded from: classes.dex */
final class OriginalWordHud {
    static final String NOKIA = "nokia";
    static final String SNAKES = "snakes";
    final Row snakes = new Row(false);
    final Row nokia = new Row(true);

    OriginalWordHud() {
    }

    static String contours(char c) {
        switch (c) {
            case 'a':
                return "CAGAICIIGIGGCGCIAIACCA/CCGCGECECC";
            case 'e':
                return "CAGAICCCCDGDGDGFCFCGIGHICIAGACCA";
            case 'i':
                return "FADADIFIFA";
            case 'k':
                return "AACACEEEEAGAGEIGIIGIGGCGCIAIAA";
            case 'n':
                return "CADAFCFGGGGGGAIAIGGIFIDGDGDCCCCIAIACCA";
            case 'o':
                return "CAGAICIGGICIAGACCA/CCGCGGCGCC";
            case 's':
                return "CAIAICCCCDGDIFIGGIAIAGGGGFCFADACCA";
            default:
                throw new IllegalArgumentException(Character.toString(c));
        }
    }

    static final class Row {
        int age = -1;
        int angle;
        int collected;
        int highlight;
        final boolean nokia;
        int zoom;

        Row(boolean z) {
            this.nokia = z;
        }

        void hit(int i) {
            this.collected |= i;
            this.highlight = i | this.highlight;
            this.age = 0;
            this.angle = 0;
            this.zoom = 0;
        }

        void clearAnimation() {
            this.highlight = 0;
            this.age = -1;
            this.angle = 0;
            this.zoom = 0;
        }

        boolean active() {
            return this.age >= 0;
        }

        void advance() {
            if (this.age < 0) {
                return;
            }
            int i = this.age + 1;
            this.age = i;
            if (i == 49) {
                clearAnimation();
                return;
            }
            if (this.age <= 8) {
                this.zoom += this.nokia ? 512 : 1536;
            }
            if (this.age >= 33) {
                this.angle += 256;
            }
            if (this.nokia || this.age < 41) {
                return;
            }
            this.zoom += 1024;
            this.zoom += this.zoom >> 1;
        }

        int tint(int i) {
            return ((1 << i) & this.collected) != 0 ? -1 : -7829368;
        }

        boolean pulse(int i) {
            return (((1 << i) & this.highlight) == 0 || (phaseCounter() & 2) == 0) ? false : true;
        }

        private int phaseCounter() {
            int i;
            if (this.age <= 8) {
                i = this.age;
            } else {
                if (this.age <= 32) {
                    return (this.age - 8) % 24;
                }
                i = this.age - 32;
            }
            return i % 8;
        }

        int scale(int i) {
            boolean z = (this.highlight & (1 << i)) != 0;
            int i2 = 4096;
            int i3 = this.nokia ? 12288 : 4096;
            if (z) {
                if (!pulse(i)) {
                    i2 = this.nokia ? 3072 : 1024;
                } else if (!this.nokia) {
                    i2 = 2048;
                }
                i3 += i2;
            }
            return this.nokia ? i3 : (int) ((this.zoom * i3) >> 12);
        }

        double angleRadians() {
            return (this.angle * 3.141592653589793d) / 2048.0d;
        }

        double widthFactor() {
            if (this.nokia) {
                return Math.cos((((4096 - this.zoom) >> 2) * 3.141592653589793d) / 2048.0d);
            }
            return 1.0d;
        }

        int shift() {
            if (this.nokia) {
                return (this.angle * 150) / 4096;
            }
            return 0;
        }
    }

    void hit(int i, int i2) {
        if (i >= 24 && i <= 29) {
            Row row = this.snakes;
            row.collected = i2 | row.collected;
            this.snakes.hit(1 << (i - 24));
        } else if (i >= 30 && i <= 34) {
            this.nokia.hit(1 << (i - 30));
        }
    }

    void advance() {
        this.snakes.advance();
        this.nokia.advance();
    }

    void clearAnimation() {
        this.snakes.clearAnimation();
        this.nokia.clearAnimation();
    }
}
