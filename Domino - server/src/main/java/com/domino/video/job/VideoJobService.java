package com.domino.video.job;

import com.domino.video.api.CreateVideoJobRequest;
import com.domino.video.api.VideoJobResultItem;
import com.domino.video.api.VideoJobStatusResponse;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class VideoJobService {
    private final VideoJobStore store;
    private final VideoJobRunner runner;

    public VideoJobService(VideoJobStore store, VideoJobRunner runner) {
        this.store = store;
        this.runner = runner;
    }

    public String createJob(CreateVideoJobRequest request) {
        String jobId = UUID.randomUUID().toString();
        store.createJob(jobId);
        runner.runAsync(jobId, request);
        return jobId;
    }

    public VideoJobStatusResponse getStatus(String jobId) {
        VideoJob job = store.getJob(jobId).orElseThrow(() -> new IllegalArgumentException("job not found"));
        VideoJobStatusResponse resp = new VideoJobStatusResponse();
        resp.setJobId(job.getJobId());
        resp.setStatus(job.getStatus());
        resp.setCreatedAt(job.getCreatedAt());
        resp.setUpdatedAt(job.getUpdatedAt());
        resp.setErrorMessage(job.getErrorMessage());

        int progress = switch (job.getStatus()) {
            case PENDING -> 0;
            case RUNNING -> 30;
            case SUCCEEDED -> 100;
            case FAILED -> 100;
            case CANCELLED -> 100;
        };
        resp.setProgress(progress);

        for (VideoJobOutput output : job.getOutputs()) {
            resp.getResults().add(new VideoJobResultItem(output.getFileName(), "/api/video/jobs/" + jobId + "/result?file=" + output.getFileName()));
        }
        return resp;
    }

    public VideoJob getJob(String jobId) {
        return store.getJob(jobId).orElseThrow(() -> new IllegalArgumentException("job not found"));
    }
}

