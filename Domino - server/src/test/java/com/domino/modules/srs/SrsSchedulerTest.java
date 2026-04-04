package com.domino.modules.srs;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SrsSchedulerTest {

    @ParameterizedTest
    @CsvSource({
            "0, 1",
            "1, 2",
            "2, 4",
            "3, 7",
            "4, 15",
            "5, 30",
            "6, 60",
            "7, 120",
            "8, 120"
    })
    void intervalDaysForIndex(int index, int expectedDays) {
        assertEquals(expectedDays, SrsScheduler.intervalDaysForIndex(index));
    }

    @ParameterizedTest
    @CsvSource({
            "true, 0, 1",
            "true, 1, 2",
            "false, 3, 0"
    })
    void nextIntervalIndexAfterReview(boolean correct, int current, int expected) {
        assertEquals(expected, SrsScheduler.nextIntervalIndexAfterReview(correct, current));
    }
}
