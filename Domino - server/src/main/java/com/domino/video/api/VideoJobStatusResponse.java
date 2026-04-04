package com.domino.video.api;

import com.domino.video.job.VideoJobStatus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class VideoJobStatusResponse {
    private String jobId;
    private VideoJobStatus status;
    private int progress;
    private String errorMessage;
    private Instant createdAt;
    private Instant updatedAt;
    private List<VideoJobResultItem> results = new ArrayList<>();

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public VideoJobStatus getStatus() {
        return status;
    }

    public void setStatus(VideoJobStatus status) {
        this.status = status;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<VideoJobResultItem> getResults() {
        return results;
    }

    public void setResults(List<VideoJobResultItem> results) {
        this.results = results == null ? new ArrayList<>() : results;
    }
}

