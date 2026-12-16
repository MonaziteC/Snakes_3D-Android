package io.monazite.snakes;

import java.nio.file.Files;
import java.nio.file.Paths;

final class CampaignLeaderboardTest {
    static CampaignLeaderboard.Entry entry(String text) {
        String[] fields = text.split(",");
        return new CampaignLeaderboard.Entry(Integer.parseUnsignedInt(fields[0]),
                Integer.parseUnsignedInt(fields[1]), Integer.parseUnsignedInt(fields[2]));
    }

    static CampaignLeaderboard.Entry[] board(String text) {
        String[] rows = text.split("\\|");
        CampaignLeaderboard.Entry[] board = new CampaignLeaderboard.Entry[rows.length];
        for (int i = 0; i < rows.length; i++) board[i] = entry(rows[i]);
        return board;
    }

    static boolean equal(CampaignLeaderboard.Entry a, CampaignLeaderboard.Entry b) {
        return a.score == b.score && a.level == b.level && a.elapsedSeconds == b.elapsedSeconds;
    }

    static void require(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }

    public static void main(String[] args) throws Exception {
        int exercised = 0;
        for (String line : Files.readAllLines(Paths.get(args[0]))) {
            String[] fields = line.split(" ");
            CampaignLeaderboard.Entry[] table = board(fields[1]);
            CampaignLeaderboard.Entry[] expected = board(fields[3]);
            int slot = CampaignLeaderboard.insert(table, entry(fields[0]));
            require((slot >= 0) == fields[2].equals("1"), "qualified " + exercised);
            for (int i = 0; i < table.length; i++)
                require(equal(table[i], expected[i]), "case " + exercised + " slot " + i);
            exercised++;
        }
        require(CampaignLeaderboard.scoreText(0).equals("0000000"), "empty display");
        require(CampaignLeaderboard.scoreText(53).equals("0000053"), "padded display");
        require(CampaignLeaderboard.scoreText(123456789).equals("3456789"), "seven visible digits");
        require(CampaignLeaderboard.scoreText(-1).equals("4967295"), "uint32 negative int display");
        require(CampaignLeaderboard.VISIBLE_ROWS == 5 && CampaignLeaderboard.emptyBoard().length == 10,
                "visible vs stored row count");
        System.out.println("SIS_LEADERBOARD_PASS " + exercised + " native cases + display boundary tests");
    }
}
