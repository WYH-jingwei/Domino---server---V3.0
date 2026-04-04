package com.domino.video.api;

public class CreateVideoJobResponse {
    private String jobId;

    public CreateVideoJobResponse() {
    }

    public CreateVideoJobResponse(String jobId) {
        this.jobId = jobId;
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }
}

