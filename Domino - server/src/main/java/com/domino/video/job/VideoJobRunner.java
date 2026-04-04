package com.domino.video.job;

import com.domino.video.api.CreateVideoJobRequest;
import com.domino.video.api.VideoShotRequest;
import com.domino.video.comfyui.ComfyUiClient;
import com.domino.video.comfyui.ComfyUiFileRef;
import com.domino.video.comfyui.ComfyUiPromptResponse;
import com.domino.video.comfyui.ComfyUiProperties;
import com.domino.video.comfyui.ComfyUiShotSpec;
import com.domino.video.comfyui.ComfyUiUploadResponse;
import com.domino.video.comfyui.ComfyUiWorkflowBuilder;
import com.domino.video.comfyui.ComfyUiWorkflowTemplateLoader;
import com.domino.video.falai.FalAiClient;
import com.domino.video.falai.FalAiSvdResponse;
import com.domino.video.prompt.PromptBuilder;
import com.domino.video.prompt.StoryAnimationClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.Semaphore;

@Component
public class VideoJobRunner {
    private final VideoJobStore store;
    private final VideoGenerationProperties generationProperties;
    private final ComfyUiProperties comfyUiProperties;
    private final ComfyUiClient comfyUiClient;
    private final ComfyUiWorkflowTemplateLoader templateLoader;
    private final ComfyUiWorkflowBuilder workflowBuilder;
    private final PromptBuilder promptBuilder;
    private final StoryAnimationClient storyAnimationClient;
    private final ResourceLoader resourceLoader;
    private final FalAiClient falAiClient;
    private final com.domino.service.NotificationService notificationService;
    private final Semaphore concurrency;

    public VideoJobRunner(
            VideoJobStore store,
            VideoGenerationProperties generationProperties,
            ComfyUiProperties comfyUiProperties,
            ComfyUiClient comfyUiClient,
            ComfyUiWorkflowTemplateLoader templateLoader,
            ComfyUiWorkflowBuilder workflowBuilder,
            PromptBuilder promptBuilder,
            StoryAnimationClient storyAnimationClient,
            ResourceLoader resourceLoader,
            FalAiClient falAiClient,
            com.domino.service.NotificationService notificationService
    ) {
        this.store = store;
        this.generationProperties = generationProperties;
        this.comfyUiProperties = comfyUiProperties;
        this.comfyUiClient = comfyUiClient;
        this.templateLoader = templateLoader;
        this.workflowBuilder = workflowBuilder;
        this.promptBuilder = promptBuilder;
        this.storyAnimationClient = storyAnimationClient;
        this.resourceLoader = resourceLoader;
        this.falAiClient = falAiClient;
        this.notificationService = notificationService;
        this.concurrency = new Semaphore(Math.max(1, generationProperties.getMaxConcurrentJobs()));
    }

    @Async
    public void runAsync(String jobId, CreateVideoJobRequest request) {
        Objects.requireNonNull(jobId, "jobId");
        Objects.requireNonNull(request, "request");

        VideoJob job = store.getJob(jobId).orElseThrow();
        try {
            notificationService.sendJobProgress(jobId, "PENDING", 0, "Waiting for slot...");
            concurrency.acquire();
            job.setStatus(VideoJobStatus.RUNNING);
            notificationService.sendJobProgress(jobId, "RUNNING", 10, "Job started");

            if (request.getShots() == null || request.getShots().isEmpty()) {
                runMockJob(job, request);
                job.setStatus(VideoJobStatus.SUCCEEDED);
                notificationService.sendJobProgress(jobId, "SUCCEEDED", 100, "Job completed successfully");
                return;
            }

            if ("MOCK".equalsIgnoreCase(request.getProvider())) {
                runMockJob(job, request);
            } else if ("FAL_AI".equalsIgnoreCase(request.getProvider())) {
                runFalAiJob(job, request);
            } else {
                runComfyJob(job, request);
            }

            job.setStatus(VideoJobStatus.SUCCEEDED);
            notificationService.sendJobProgress(jobId, "SUCCEEDED", 100, "Job completed successfully");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            job.setErrorMessage("interrupted");
            job.setStatus(VideoJobStatus.CANCELLED);
            notificationService.sendJobProgress(jobId, "CANCELLED", 100, "Job canceled");
        } catch (Exception e) {
            job.setErrorMessage(e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
            job.setStatus(VideoJobStatus.FAILED);
            notificationService.sendJobProgress(jobId, "FAILED", 100, "Job failed: " + job.getErrorMessage());
        } finally {
            concurrency.release();
        }
    }

    private void runMockJob(VideoJob job, CreateVideoJobRequest request) throws Exception {
        Path jobDir = store.getJobDir(job.getJobId());
        Resource mockResource = resourceLoader.getResource("classpath:mock/mock_video.mp4");
        byte[] mockBytes;
        try (InputStream is = mockResource.getInputStream()) {
            mockBytes = is.readAllBytes();
        }

        // Mock mode: ignore shots loop to speed up and avoid image processing issues if data is huge/invalid
        // Just generate one output video as a demo
        int idx = 1;
        Thread.sleep(1500); // Simulate delay
        String fileName = "shot-" + idx + ".mp4";
        Path outPath = jobDir.resolve(fileName);
        Files.write(outPath, mockBytes);
        job.getOutputs().add(new VideoJobOutput(fileName, "video/mp4", outPath.toString()));

        // Create zip if needed (for single file it's optional but consistent)
        if (job.getOutputs().size() > 1) {
            Path zipPath = jobDir.resolve("result.zip");
            ZipUtil.zipFiles(zipPath, job.getOutputs().stream().map(o -> Path.of(o.getLocalPath())).toList());
            job.getOutputs().add(new VideoJobOutput("result.zip", "application/zip", zipPath.toString()));
        }
    }

    private void runFalAiJob(VideoJob job, CreateVideoJobRequest request) throws Exception {
        Path jobDir = store.getJobDir(job.getJobId());
        int idx = 0;

        for (VideoShotRequest shot : request.getShots()) {
            idx++;
            // Fal.ai directly accepts Data URL (base64)
            FalAiSvdResponse response = falAiClient.generateVideo(shot.getImageDataUrl());

            if (response != null && response.getVideo() != null) {
                byte[] videoBytes = falAiClient.downloadVideo(response.getVideo().getUrl());

                String fileName = "shot-" + idx + ".mp4";
                Path outPath = jobDir.resolve(fileName);
                Files.write(outPath, videoBytes);

                job.getOutputs().add(new VideoJobOutput(fileName, "video/mp4", outPath.toString()));
            }
        }

        if (job.getOutputs().size() > 1) {
            Path zipPath = jobDir.resolve("result.zip");
            ZipUtil.zipFiles(zipPath, job.getOutputs().stream().map(o -> Path.of(o.getLocalPath())).toList());
            job.getOutputs().add(new VideoJobOutput("result.zip", "application/zip", zipPath.toString()));
        }
    }

    private void runComfyJob(VideoJob job, CreateVideoJobRequest request) throws Exception {
        String templateJson = templateLoader.loadTemplate(comfyUiProperties.getWorkflowTemplateLocation());
        if (request.getShots() == null || request.getShots().isEmpty()) {
            throw new IllegalArgumentException("shots is empty");
        }

        String globalConsistencyHint = buildGlobalConsistencyHint(request);
        Path jobDir = store.getJobDir(job.getJobId());

        int idx = 0;
        int totalShots = request.getShots().size();
        for (VideoShotRequest shot : request.getShots()) {
            idx++;
            notificationService.sendJobProgress(job.getJobId(), "RUNNING", 10 + (int)((double)idx/totalShots * 80), "Processing shot " + idx + "/" + totalShots);
            
            String imageDataUrl = shot.getImageDataUrl();
            if (imageDataUrl == null || imageDataUrl.isBlank()) {
                throw new IllegalArgumentException("shot.imageDataUrl is blank");
            }

            byte[] imageBytes = DataUrl.decodeToBytes(imageDataUrl);
            String uploadName = "job_" + job.getJobId() + "_shot_" + idx + ".png";
            ComfyUiUploadResponse upload = comfyUiClient.uploadImage(imageBytes, uploadName);

            int fps = firstNonNull(shot.getSeconds(), request.getSeconds(), 4) <= 0 ? 4 : firstNonNull(request.getFps(), 12);
            int seconds = Math.max(1, firstNonNull(shot.getSeconds(), request.getSeconds(), 4));
            int frames = seconds * fps;

            ComfyUiShotSpec spec = new ComfyUiShotSpec();
            spec.setImageName(upload.getName());
            spec.setWidth(firstNonNull(request.getWidth(), 832));
            spec.setHeight(firstNonNull(request.getHeight(), 480));
            spec.setFps(fps);
            spec.setFrames(frames);
            spec.setSeed(request.getSeed());
            spec.setSteps(request.getSteps());
            spec.setCfg(request.getCfg());
            String positive = promptBuilder.buildPositivePrompt(shot.getPageText(), request.getStyle(), globalConsistencyHint);
            spec.setPositivePrompt(positive);
            spec.setNegativePrompt(promptBuilder.defaultNegativePrompt(shot.getNegativePrompt()));

            ObjectNode promptGraph = workflowBuilder.buildPromptFromTemplate(templateJson, comfyUiProperties.getPointerMapping(), spec);
            ComfyUiPromptResponse promptResponse = comfyUiClient.enqueuePrompt(promptGraph, job.getJobId());
            job.setComfyPromptId(promptResponse.getPromptId());

            ComfyUiFileRef mp4Ref = waitForMp4(promptResponse.getPromptId());
            byte[] mp4Bytes = comfyUiClient.downloadFile(mp4Ref);

            String fileName = "shot-" + idx + ".mp4";
            Path outPath = jobDir.resolve(fileName);
            Files.write(outPath, mp4Bytes);
            job.getOutputs().add(new VideoJobOutput(fileName, "video/mp4", outPath.toString()));
        }

        if (job.getOutputs().size() > 1) {
            Path zipPath = jobDir.resolve("result.zip");
            ZipUtil.zipFiles(zipPath, job.getOutputs().stream().map(o -> Path.of(o.getLocalPath())).toList());
            job.getOutputs().add(new VideoJobOutput("result.zip", "application/zip", zipPath.toString()));
        }
    }

    public void cancel(String jobId) {
        VideoJob job = store.getJob(jobId).orElseThrow();
        if (job.getStatus() == VideoJobStatus.SUCCEEDED || job.getStatus() == VideoJobStatus.FAILED) return;
        comfyUiClient.interrupt();
        job.setStatus(VideoJobStatus.CANCELLED);
    }

    private ComfyUiFileRef waitForMp4(String promptId) {
        long deadline = System.currentTimeMillis() + Duration.ofMillis(comfyUiProperties.getRequestTimeoutMs()).toMillis();
        while (System.currentTimeMillis() < deadline) {
            JsonNode history = comfyUiClient.getHistory(promptId);
            List<ComfyUiFileRef> files = comfyUiClient.findOutputFiles(history);
            ComfyUiFileRef best = files.stream()
                    .filter(f -> f.getFilename() != null)
                    .sorted(Comparator.comparingInt(f -> scoreFileName(f.getFilename())))
                    .findFirst()
                    .orElse(null);
            if (best != null) return best;
            try {
                Thread.sleep(generationProperties.getPollIntervalMs());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("interrupted");
            }
        }
        throw new RuntimeException("timeout waiting for output");
    }

    private int scoreFileName(String filename) {
        String f = filename.toLowerCase(Locale.ROOT);
        if (f.endsWith(".mp4")) return 0;
        if (f.endsWith(".webm")) return 1;
        if (f.endsWith(".gif")) return 2;
        return 9;
    }

    private String buildGlobalConsistencyHint(CreateVideoJobRequest request) {
        if (request.getShots() == null || request.getShots().isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        VideoShotRequest first = request.getShots().getFirst();
        if (first.getPageText() != null && !first.getPageText().isBlank()) {
            sb.append(first.getPageText().trim());
        }
        if (request.getStyle() != null && !request.getStyle().isBlank()) {
            if (!sb.isEmpty()) sb.append(" / ");
            sb.append(request.getStyle().trim());
        }
        String analyzeSource = first.getPageText();
        var extra = storyAnimationClient.analyzeKeywordsAndEntities(analyzeSource);
        if (!extra.isEmpty()) {
            if (!sb.isEmpty()) sb.append(" / ");
            sb.append(String.join(" ", extra));
        }
        return sb.toString();
    }

    private int firstNonNull(Integer value, int fallback) {
        return value == null ? fallback : value;
    }

    private int firstNonNull(Integer a, Integer b, int fallback) {
        if (a != null) return a;
        if (b != null) return b;
        return fallback;
    }
}
