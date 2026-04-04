package com.domino.modules.srs;

/**
 * 艾宾浩斯间隔（天）：答对推进一档，答错回到起点。
 */
public final class SrsScheduler {

    private static final int[] INTERVAL_DAYS = {1, 2, 4, 7, 15, 30, 60, 120};

    private SrsScheduler() {
    }

    public static int intervalDaysForIndex(int intervalIndex) {
        if (intervalIndex < 0) {
            intervalIndex = 0;
        }
        if (intervalIndex >= INTERVAL_DAYS.length) {
            return INTERVAL_DAYS[INTERVAL_DAYS.length - 1];
        }
        return INTERVAL_DAYS[intervalIndex];
    }

    public static int nextIntervalIndexAfterReview(boolean correct, int currentIndex) {
        if (!correct) {
            return 0;
        }
        return Math.min(currentIndex + 1, INTERVAL_DAYS.length - 1);
    }

    public static int maxIntervalIndex() {
        return INTERVAL_DAYS.length - 1;
    }
}
