package io.monazite.snakes;

final class PlayScorePlacement {
    final float digitsX, digitWidth, multiX, multiTop, multiScale, top;
    final int count;

    // 0x2b8a8..0x2b940. The multiplier has an independent anchor at 144+32.
    static int multiplier(int value) {
        return Math.max(1, value);
    }

    PlayScorePlacement(OpeningHudPlacement hud,int score) {
        int digits=6;
        for(int extra=score/1000000;extra>0;extra/=10) digits++;
        count=digits;
        digitsX=hud.barX;
        digitWidth=hud.barWidth()/digits;
        top=hud.playScoreTop;
        multiX=hud.originalLeft+176f*hud.scale;
        multiScale=.75f*hud.scale;
        multiTop=top+(digitWidth*.94f-14f*multiScale)*.5f;
    }
}
