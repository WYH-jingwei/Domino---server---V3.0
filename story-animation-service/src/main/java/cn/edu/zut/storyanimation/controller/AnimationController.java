package cn.edu.zut.storyanimation.controller;

import cn.edu.zut.storyanimation.dto.TextAnimationRequest;
import cn.edu.zut.storyanimation.dto.TextAnimationResponse;
import cn.edu.zut.storyanimation.model.SentenceAnalysis;
import cn.edu.zut.storyanimation.service.AlignmentService;
import cn.edu.zut.storyanimation.service.AnimationGenerationService;
import cn.edu.zut.storyanimation.service.TextAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/animation")
@Tag(name = "绘本动画生成API", description = "将文本转换为动画的RESTful API")
public class AnimationController {

    private static final Logger logger = LoggerFactory.getLogger(AnimationController.class);

    @Autowired
    private TextAnalysisService textAnalysisService;

    @Autowired
    private AnimationGenerationService animationGenerationService;

    @Autowired
    private AlignmentService alignmentService;

    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查服务是否正常运行")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "healthy");
        response.put("service", "story-animation-service");
        response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/generate")
    @Operation(summary = "生成文本动画", description = "将输入的文本转换为Lottie动画")
    public ResponseEntity<TextAnimationResponse> generateAnimation(
            @Valid @RequestBody TextAnimationRequest request) {

        logger.info("收到动画生成请求，文本长度: {}, 风格: {}",
                request.getText().length(), request.getStyle());

        try {
            List<SentenceAnalysis> analyses = textAnalysisService.analyzeText(request.getText());

            String animationJson = animationGenerationService.generateAnimationFromAnalysis(
                    analyses, request);

            int duration = calculateDuration(analyses, request);
            List<TextAnimationResponse.SentenceAlignment> alignments =
                    alignmentService.alignTextToAnimation(analyses, duration, request.getFps());

            String animationId = UUID.randomUUID().toString();

            TextAnimationResponse.AnimationData animationData =
                    TextAnimationResponse.AnimationData.builder()
                            .lottieJson(animationJson)
                            .format("lottie")
                            .duration(duration)
                            .fps(request.getFps())
                            .frameCount(duration * request.getFps())
                            .width(512)
                            .height(512)
                            .build();

            TextAnimationResponse.AnimationMetadata metadata =
                    TextAnimationResponse.AnimationMetadata.builder()
                            .animationId(animationId)
                            .style(request.getStyle().name())
                            .quality(request.getQuality().name())
                            .totalSentences(analyses.size())
                            .totalWords(analyses.stream().mapToInt(a -> a.getWords().size()).sum())
                            .totalDuration((double) duration)
                            .createdAt(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                            .build();

            TextAnimationResponse response = TextAnimationResponse.builder()
                    .success(true)
                    .message("动画生成成功")
                    .animationId(animationId)
                    .animation(animationData)
                    .alignments(alignments)
                    .metadata(metadata)
                    .build();

            logger.info("动画生成成功，动画ID: {}", animationId);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("动画生成失败", e);
            TextAnimationResponse response = TextAnimationResponse.builder()
                    .success(false)
                    .message("动画生成失败: " + e.getMessage())
                    .build();
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/analyze")
    @Operation(summary = "分析文本", description = "对输入的文本进行句子分析和语义理解")
    public ResponseEntity<Map<String, Object>> analyzeText(
            @Parameter(description = "要分析的文本", required = true)
            @RequestBody Map<String, String> request) {

        String text = request.get("text");
        if (text == null || text.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "文本不能为空"
            ));
        }

        logger.info("收到文本分析请求，文本长度: {}", text.length());

        try {
            List<SentenceAnalysis> analyses = textAnalysisService.analyzeText(text);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "文本分析成功");
            response.put("sentences", analyses);
            response.put("totalSentences", analyses.size());
            response.put("totalWords", analyses.stream().mapToInt(a -> a.getWords().size()).sum());

            logger.info("文本分析完成，共分析 {} 个句子", analyses.size());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("文本分析失败", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "文本分析失败: " + e.getMessage()
            ));
        }
    }

    @PostMapping("/align")
    @Operation(summary = "文本-动画对齐", description = "将文本分析与动画时间轴进行对齐")
    public ResponseEntity<Map<String, Object>> alignTextToAnimation(
            @RequestBody Map<String, Object> request) {

        String text = (String) request.get("text");
        Integer duration = (Integer) request.getOrDefault("duration", 10);
        Integer fps = (Integer) request.getOrDefault("fps", 30);

        if (text == null || text.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "文本不能为空"
            ));
        }

        logger.info("收到对齐请求，文本长度: {}, 时长: {}秒, FPS: {}",
                text.length(), duration, fps);

        try {
            List<SentenceAnalysis> analyses = textAnalysisService.analyzeText(text);

            List<TextAnimationResponse.SentenceAlignment> alignments =
                    alignmentService.alignTextToAnimation(analyses, duration, fps);

            List<Map<String, Object>> optimizations =
                    alignmentService.optimizeAlignment(alignments);

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "对齐成功");
            response.put("alignments", alignments);
            response.put("optimizations", optimizations);

            logger.info("对齐完成，共对齐 {} 个句子", alignments.size());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("对齐失败", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "对齐失败: " + e.getMessage()
            ));
        }
    }

    @GetMapping("/styles")
    @Operation(summary = "获取支持的动画风格", description = "返回所有支持的动画风格列表")
    public ResponseEntity<Map<String, Object>> getSupportedStyles() {
        Map<String, Object> styles = new HashMap<>();
        styles.put("CARTOON", "卡通风格");
        styles.put("REALISTIC", "写实风格");
        styles.put("MINIMALIST", "极简风格");
        styles.put("EDUCATIONAL", "教育风格");

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("styles", styles);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/qualities")
    @Operation(summary = "获取支持的动画质量", description = "返回所有支持的动画质量级别")
    public ResponseEntity<Map<String, Object>> getSupportedQualities() {
        Map<String, Object> qualities = new HashMap<>();
        qualities.put("HIGH", "高质量");
        qualities.put("MEDIUM", "中等质量");
        qualities.put("LOW", "低质量");

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("qualities", qualities);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/similarity")
    @Operation(summary = "计算句子相似度", description = "计算两个句子之间的语义相似度")
    public ResponseEntity<Map<String, Object>> calculateSimilarity(
            @RequestBody Map<String, String> request) {

        String sentence1 = request.get("sentence1");
        String sentence2 = request.get("sentence2");

        if (sentence1 == null || sentence1.trim().isEmpty() ||
            sentence2 == null || sentence2.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "两个句子都不能为空"
            ));
        }

        logger.info("收到相似度计算请求");

        try {
            List<SentenceAnalysis> analyses1 = textAnalysisService.analyzeText(sentence1);
            List<SentenceAnalysis> analyses2 = textAnalysisService.analyzeText(sentence2);

            if (analyses1.isEmpty() || analyses2.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "句子分析失败"
                ));
            }

            Map<String, Object> similarity = alignmentService.calculateSemanticSimilarity(
                    analyses1.get(0), analyses2.get(0));

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("similarity", similarity);

            logger.info("相似度计算完成，相似度: {}", similarity.get("similarity"));
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("相似度计算失败", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "相似度计算失败: " + e.getMessage()
            ));
        }
    }

    private int calculateDuration(List<SentenceAnalysis> analyses, TextAnimationRequest request) {
        if (request.getDuration() != null) {
            return request.getDuration();
        }

        int baseDuration = analyses.size() * 3;
        return Math.min(baseDuration, 60);
    }
}
