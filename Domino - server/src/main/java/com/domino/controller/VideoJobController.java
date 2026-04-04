package com.domino.controller;

import com.domino.video.api.CreateVideoJobRequest;
import com.domino.video.api.CreateVideoJobResponse;
import com.domino.video.api.VideoJobStatusResponse;
import com.domino.video.job.VideoJob;
import com.domino.video.job.VideoJobOutput;
import com.domino.video.job.VideoJobRunner;
import com.domino.video.job.VideoJobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Tag(name = "视频生成")
@RestController
@RequestMapping("/api/video")
public class VideoJobController {
    private final VideoJobService jobService;
    private final VideoJobRunner runner;

    public VideoJobController(VideoJobService jobService, VideoJobRunner runner) {
        this.jobService = jobService;
        this.runner = runner;
    }

    @Operation(summary = "创建视频生成任务（异步）")
    @PostMapping("/jobs")
    public CreateVideoJobResponse createJob(@RequestBody CreateVideoJobRequest request) {
        String jobId = jobService.createJob(request);
        return new CreateVideoJobResponse(jobId);
    }

    @Operation(summary = "查询任务状态")
    @GetMapping("/jobs/{jobId}")
    public VideoJobStatusResponse getJob(@PathVariable String jobId) {
        return jobService.getStatus(jobId);
    }

    @Operation(summary = "取消任务（尽力而为）")
    @PostMapping("/jobs/{jobId}/cancel")
    public void cancel(@PathVariable String jobId) {
        runner.cancel(jobId);
    }

    @Operation(summary = "下载任务结果文件")
    @GetMapping("/jobs/{jobId}/result")
    public void download(
            @PathVariable String jobId,
            @RequestParam(name = "file", required = false) String fileName,
            HttpServletResponse response
    ) throws Exception {
        VideoJob job = jobService.getJob(jobId);
        if (job.getOutputs().isEmpty()) {
            response.setStatus(404);
            return;
        }

        VideoJobOutput output = null;
        if (StringUtils.hasText(fileName)) {
            for (VideoJobOutput o : job.getOutputs()) {
                if (fileName.equals(o.getFileName())) {
                    output = o;
                    break;
                }
            }
        }
        if (output == null) {
            output = job.getOutputs().getFirst();
        }

        Path path = Path.of(output.getLocalPath());
        if (!Files.exists(path) || Files.isDirectory(path)) {
            response.setStatus(404);
            return;
        }

        String contentType = output.getContentType() == null ? MediaType.APPLICATION_OCTET_STREAM_VALUE : output.getContentType();
        response.setContentType(contentType);
        response.setHeader("Content-Disposition", "attachment; filename=\"" + output.getFileName() + "\"");

        try (OutputStream os = response.getOutputStream()) {
            Files.copy(path, os);
            os.flush();
        }
    }

    @Operation(summary = "视频生成服务健康检查")
    @GetMapping("/health")
    public String health() {
        return "ok";
    }
}

