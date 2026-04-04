package com.domino.video.job;

import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class VideoJobStore {
    private final VideoGenerationProperties properties;
    private final Map<String, VideoJob> jobs = new ConcurrentHashMap<>();

    public VideoJobStore(VideoGenerationProperties properties) {
        this.properties = properties;
    }

    public VideoJob createJob(String jobId) {
        VideoJob job = new VideoJob(jobId);
        jobs.put(jobId, job);
        return job;
    }

    public Optional<VideoJob> getJob(String jobId) {
        return Optional.ofNullable(jobs.get(jobId));
    }

    public Path getJobDir(String jobId) {
        Path root = Paths.get(properties.getStorageDir());
        Path dir = root.resolve(jobId);
        try {
            Files.createDirectories(dir);
        } catch (Exception e) {
            throw new RuntimeException("failed to create job dir: " + dir, e);
        }
        return dir;
    }

    public void removeJob(String jobId) {
        jobs.remove(jobId);
    }

    public List<VideoJob> listJobs() {
        return new ArrayList<>(jobs.values());
    }

    public void cleanupExpired() {
        Instant cutoff = Instant.now().minusSeconds(properties.getJobTtlHours() * 3600L);
        for (VideoJob job : listJobs()) {
            if (job.getUpdatedAt().isBefore(cutoff)) {
                try {
                    Path dir = Paths.get(properties.getStorageDir()).resolve(job.getJobId());
                    if (Files.exists(dir)) {
                        Files.walk(dir)
                                .sorted(Comparator.reverseOrder())
                                .forEach(p -> {
                                    try {
                                        Files.deleteIfExists(p);
                                    } catch (Exception ignored) {
                                    }
                                });
                    }
                } catch (Exception ignored) {
                } finally {
                    removeJob(job.getJobId());
                }
            }
        }
    }
}

