package io.monazite.snakes;

/* loaded from: classes.dex */
final class OriginalMultiplierBurst {
    static final int FRAMES = 16;

    private OriginalMultiplierBurst() {
    }

    static int scaleQ12(int i) {
        if (i < 0 || i >= FRAMES) {
            throw new IllegalArgumentException("frame");
        }
        return (i * 1024 * (i - 1)) + 4096;
    }

    static int shade444(int i) {
        return Math.min(15, ((scaleQ12(i) + 4095) >> 12) + 7);
    }

    static String contours(char c) {
        switch (c) {
            case '0':
                return "CAGAICIGGICIAGACCA/CCGCGGCGCC";
            case '1':
                return "CAEAGCGIEIECCCCA";
            case '2':
                return "AAGAICIDGFCFCGIGIIAIAFCDGDGCACAA";
            case '3':
                return "CAGAICIDHEIFIGGICIAGGGGFCFCDGDGCACCA";
            case '4':
                return "AACACEGEGAIAIIGIGGCGAEAA";
            case '5':
                return "AAIAICCCCDGDIFIGGIAIAGGGGFCFADAA";
            case '6':
                return "CAFAHCCCCDGDIFIGGICIAGACCA/CFGFGGCGCF";
            case '7':
                return "BAHAIBIIGIGCCCCDADABBA";
            case '8':
                return "BAHAIBIDHEIFIHHIBIAHAFBEADABBA/CCGCGDCDCC/CFGFGGCGCF";
            case '9':
                return "CAGAICIGGICIBGGGGFCFADACCA/CCGCGDCDCC";
            case 'x':
                return "@BB@ECH@JBGEJHHJEGBJ@HCE@B";
            default:
                throw new IllegalArgumentException(Character.toString(c));
        }
    }
}
