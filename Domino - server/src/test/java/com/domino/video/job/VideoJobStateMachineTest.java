package com.domino.video.job;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class VideoJobStateMachineTest {

    @Test
    void statusEnum_coversManualStates() {
        for (VideoJobStatus s : VideoJobStatus.values()) {
            assertTrue(s.name().equals("PENDING")
                    || s.name().equals("RUNNING")
                    || s.name().equals("SUCCEEDED")
                    || s.name().equals("FAILED")
                    || s.name().equals("CANCELLED"));
        }
    }
}
