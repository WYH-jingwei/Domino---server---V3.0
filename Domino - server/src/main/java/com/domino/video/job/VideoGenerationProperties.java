package com.domino.video.job;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "video.generation")
public class VideoGenerationProperties {
    private String storageDir = "./data/video-generation";
    private int pollIntervalMs = 2000;
    private int maxConcurrentJobs = 1;
    private int jobTtlHours = 24;

    public String getStorageDir() {
        return storageDir;
    }

    public void setStorageDir(String storageDir) {
        this.storageDir = storageDir;
    }

    public int getPollIntervalMs() {
        return pollIntervalMs;
    }

    public void setPollIntervalMs(int pollIntervalMs) {
        this.pollIntervalMs = pollIntervalMs;
    }

    public int getMaxConcurrentJobs() {
        return maxConcurrentJobs;
    }

    public void setMaxConcurrentJobs(int maxConcurrentJobs) {
        this.maxConcurrentJobs = maxConcurrentJobs;
    }

    public int getJobTtlHours() {
        return jobTtlHours;
    }

    public void setJobTtlHours(int jobTtlHours) {
        this.jobTtlHours = jobTtlHours;
    }
}

