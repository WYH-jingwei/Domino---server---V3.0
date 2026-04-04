package com.domino.video.job;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class VideoJobCleanupScheduler {
    private final VideoJobStore store;

    public VideoJobCleanupScheduler(VideoJobStore store) {
        this.store = store;
    }

    @Scheduled(fixedDelay = 300000)
    public void cleanup() {
        store.cleanupExpired();
    }
}

