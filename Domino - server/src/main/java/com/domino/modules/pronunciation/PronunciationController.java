package com.domino.modules.pronunciation;

import com.domino.entity.PronunciationJobEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/pronunciation")
public class PronunciationController {

    private final PronunciationService pronunciationService;

    public PronunciationController(PronunciationService pronunciationService) {
        this.pronunciationService = pronunciationService;
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("ok");
    }

    @PostMapping("/jobs")
    public ResponseEntity<Map<String, Object>> submit(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String referenceText,
            @RequestPart(value = "audio", required = false) MultipartFile audio) {
        String ref = referenceText != null ? referenceText : "";
        if (ref.isBlank() && audio != null && !audio.isEmpty()) {
            ref = "audio:" + audio.getOriginalFilename();
        }
        if (ref.isBlank()) {
            ref = "practice";
        }
        String jobId = pronunciationService.submitJob(userId, ref);
        Map<String, Object> body = new HashMap<>();
        body.put("jobId", jobId);
        body.put("status", "PENDING");
        return ResponseEntity.accepted().body(body);
    }

    @GetMapping("/jobs/{jobId}")
    public ResponseEntity<PronunciationJobEntity> status(@PathVariable String jobId) {
        PronunciationJobEntity job = pronunciationService.getJob(jobId);
        if (job == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(job);
    }
}
