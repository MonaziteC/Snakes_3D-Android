package io.monazite.snakes;

import java.util.Arrays;

/** Stock S60v3 record table, with no dependency on Android preferences or UI. */
final class CampaignLeaderboard {
    static final int CAPACITY = 10;
    static final int VISIBLE_ROWS = 5;
    static final Entry EMPTY = new Entry(0, 0, 0);

    static final class Entry {
        final int score;
        final int level;
        final int elapsedSeconds;

        Entry(int score, int level, int elapsedSeconds) {
            this.score = score;
            this.level = level;
            this.elapsedSeconds = elapsedSeconds;
        }
    }

    private CampaignLeaderboard() {}

    static Entry[] emptyBoard() {
        Entry[] board = new Entry[CAPACITY];
        Arrays.fill(board, EMPTY);
        return board;
    }

    static int insertionSlot(Entry[] board, Entry candidate) {
        if (board.length != CAPACITY) throw new IllegalArgumentException("board capacity");
        // SIS 0x27140 and 0x2a710. After tie entry, each deeper loop
        // searches the remaining suffix, not just equal-key records.
        // A later elapsed match may replace a slot selected by the level scan.
        for (int i = 0; i < CAPACITY; i++) {
            int score = Integer.compareUnsigned(board[i].score, candidate.score);
            if (score < 0) return i;
            if (score != 0) continue;
            int slot = -1;
            for (int j = i; j < CAPACITY; j++) {
                int elapsed = Integer.compareUnsigned(board[j].elapsedSeconds, candidate.elapsedSeconds);
                if (elapsed < 0) return j;
                if (elapsed != 0) continue;
                for (int k = j; k < CAPACITY; k++) {
                    if (Integer.compareUnsigned(board[k].level, candidate.level) < 0) {
                        slot = k;
                        break;
                    }
                }
            }
            if (slot >= 0) return slot;
        }
        return -1;
    }

    static int insert(Entry[] board, Entry candidate) {
        int slot = insertionSlot(board, candidate);
        if (slot >= 0) {
            System.arraycopy(board, slot, board, slot + 1, CAPACITY - 1 - slot);
            board[slot] = candidate;
        }
        return slot;
    }

    static String scoreText(int score) {
        // SIS 0x52ad8 keeps exactly seven characters with leading zeros.
        String value = "0000000" + Integer.toUnsignedString(score);
        return value.substring(value.length() - 7);
    }
}
