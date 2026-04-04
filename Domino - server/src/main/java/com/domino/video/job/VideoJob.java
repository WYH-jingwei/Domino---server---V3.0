package com.domino.video.job;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class VideoJob {
    private final String jobId;
    private volatile VideoJobStatus status;
    private final Instant createdAt;
    private volatile Instant updatedAt;
    private volatile String errorMessage;
    private final List<VideoJobOutput> outputs = new ArrayList<>();
    private volatile String comfyPromptId;

    public VideoJob(String jobId) {
        this.jobId = jobId;
        this.status = VideoJobStatus.PENDING;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public String getJobId() {
        return jobId;
    }

    public VideoJobStatus getStatus() {
        return status;
    }

    public void setStatus(VideoJobStatus status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
        this.updatedAt = Instant.now();
    }

    public List<VideoJobOutput> getOutputs() {
        return outputs;
    }

    public String getComfyPromptId() {
        return comfyPromptId;
    }

    public void setComfyPromptId(String comfyPromptId) {
        this.comfyPromptId = comfyPromptId;
        this.updatedAt = Instant.now();
    }
}

