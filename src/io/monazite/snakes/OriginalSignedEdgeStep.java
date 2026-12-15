package io.monazite.snakes;

/* loaded from: classes.dex */
final class OriginalSignedEdgeStep {
    static final int[] S_CANON = {8, 1, 4, 2};
    static final int[] H_CANON = {130, 132, 131, 129, 133, 134};

    enum Kind {
        HORIZONTAL,
        PERIODIC,
        APERTURE,
        OUTER
    }

    OriginalSignedEdgeStep() {
    }

    static final class Pos {
        final int face;
        final int x;
        final int z;

        Pos(int i, int i2, int i3) {
            this.x = i;
            this.z = i2;
            this.face = i3;
        }

        int face() {
            return this.face;
        }

        int x() {
            return this.x;
        }

        int z() {
            return this.z;
        }

        public boolean equals(Object obj) {
            if (!(obj instanceof Pos)) {
                return false;
            }
            Pos pos = (Pos) obj;
            return this.x == pos.x && this.z == pos.z && this.face == pos.face;
        }

        public int hashCode() {
            return (((this.x * 31) + this.z) * 31) + this.face;
        }

        public String toString() {
            return this.x + "," + this.z + "@" + this.face;
        }
    }

    static final class Step {
        final Kind kind;
        final int rawHeading;
        final Pos target;

        Step(Pos pos, int i, Kind kind) {
            this.target = pos;
            this.rawHeading = i;
            this.kind = kind;
        }

        Kind kind() {
            return this.kind;
        }

        int rawHeading() {
            return this.rawHeading;
        }

        Pos target() {
            return this.target;
        }

        public boolean equals(Object obj) {
            if (!(obj instanceof Step)) {
                return false;
            }
            Step step = (Step) obj;
            return this.target.equals(step.target) && this.rawHeading == step.rawHeading && this.kind == step.kind;
        }

        public int hashCode() {
            return (((this.target.hashCode() * 31) + this.rawHeading) * 31) + this.kind.hashCode();
        }

        public String toString() {
            return this.target + ":" + this.rawHeading + ":" + this.kind;
        }
    }

    private static boolean bounded(int i) {
        return i == 3 || i == 7;
    }

    private static boolean periodic(int i) {
        return i == 1 || i == 2 || i == 8;
    }

    static boolean inBoard(Pos pos, int i, int i2) {
        return pos.x >= 0 && pos.z >= 0 && pos.x < i && pos.z < i2;
    }

    static Step step(int i, boolean z, int i2, int i3, Pos pos, int i4, int i5, int i6, boolean z2) {
        int i7;
        if (!bounded(i) && !periodic(i)) {
            throw new IllegalArgumentException("mode not admitted");
        }
        if (i2 < 1 || i3 < 1 || pos.face < 0 || pos.face > 1) {
            throw new IllegalArgumentException();
        }
        if (periodic(i) && !inBoard(pos, i2, i3)) {
            throw new IllegalArgumentException();
        }
        if (bounded(i) && (pos.x < -1 || pos.x > i2 || pos.z < -1 || pos.z > i3)) {
            throw new IllegalArgumentException();
        }
        if (!z2 && (!bounded(i) || inBoard(pos, i2, i3))) {
            i5 = i6;
        }
        if (!z2 || i4 != pos.face) {
            int i8 = 0;
            int i9 = (pos.z & 1) != 0 ? 1 : 0;
            if (!z) {
                switch (i5) {
                    case 1:
                        i7 = 1;
                        break;
                    case 2:
                        i7 = -1;
                        break;
                    case 4:
                        i7 = 0;
                        i8 = -1;
                        break;
                    case 8:
                        i7 = 0;
                        i8 = 1;
                        break;
                    default:
                        throw new IllegalArgumentException("square raw heading");
                }
            } else {
                switch (i5) {
                    case 129:
                        i7 = 0;
                        i8 = -1;
                        break;
                    case 130:
                        i7 = 0;
                        i8 = 1;
                        break;
                    case 131:
                        if (i9 == 0) {
                            i8 = -1;
                        }
                        i7 = 1;
                        break;
                    case 132:
                        i8 = i9;
                        i7 = 1;
                        break;
                    case 133:
                        if (i9 == 0) {
                            i8 = -1;
                        }
                        i7 = -1;
                        break;
                    case 134:
                        i8 = i9;
                        i7 = -1;
                        break;
                    default:
                        throw new IllegalArgumentException("hex raw heading");
                }
            }
            if (pos.face == 0) {
                i8 = -i8;
                i7 = -i7;
            }
            int i10 = pos.x + i8;
            int i11 = pos.z + i7;
            if (bounded(i) && (i10 < -1 || i10 > i2 || i11 < -1 || i11 > i3)) {
                return new Step(new Pos(pos.x, pos.z, 1 - pos.face), i5, Kind.OUTER);
            }
            if (periodic(i) && !inBoard(new Pos(i10, i11, pos.face), i2, i3)) {
                return new Step(new Pos(Math.floorMod(i10, i2), Math.floorMod(i11, i3), pos.face), i5, Kind.PERIODIC);
            }
            return new Step(new Pos(i10, i11, pos.face), i5, Kind.HORIZONTAL);
        }
        return new Step(new Pos(pos.x, pos.z, 1 - pos.face), i5, Kind.APERTURE);
    }
}
