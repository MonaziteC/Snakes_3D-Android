package io.monazite.snakes;

public final class LeaderboardLayoutTest {
    static void eq(float actual,float expected) {
        if(Math.abs(actual-expected)>.0001f) throw new AssertionError(actual+" != "+expected);
    }
    static void test(int w,int h,int[] rows,int title,int back,int backHeight) {
        SisLeaderboardLayout l=new SisLeaderboardLayout(w,h,w);
        eq(l.scale,1);
        eq(l.titleY(),title);
        for(int i=0;i<rows.length;i++)eq(l.rowY(i),rows[i]);
        eq(l.x(10),w/2f-78);
        eq(l.x(26),w/2f-62);
        eq(l.x(104),w/2f+16);
        eq(l.backY(),back);
        eq(l.backHeight(),backHeight);
    }
    public static void main(String[] a){
        test(240,320,new int[]{85,116,147,178,209},56,242,20);
        test(176,208,new int[]{31,60,89,118,147},14,174,16);
        if(SisLeaderboardLayout.rankColor(4)!=0xffcc5555)throw new AssertionError("rank palette");
        if(SisLeaderboardLayout.scoreColor(0)!=0xffcc0000
                || SisLeaderboardLayout.levelColor(0)!=0xff448844
                || SisLeaderboardLayout.timeColor(4)!=0xff8888ee)
            throw new AssertionError("RGB444 palette");
        System.out.println("SIS_1019_LAYOUT_PASS classic and compact");
    }
}
