package cn.edu.zut.storyanimation.service;

import cn.edu.zut.storyanimation.dto.TextAnimationRequest;
import cn.edu.zut.storyanimation.model.LottieAnimation;
import cn.edu.zut.storyanimation.model.SentenceAnalysis;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AnimationGenerationService {

    private static final Logger logger = LoggerFactory.getLogger(AnimationGenerationService.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${animation.animation-generation.default-fps:30}")
    private int defaultFps;

    @Value("${animation.animation-generation.default-duration:10}")
    private int defaultDuration;

    @Value("${animation.animation-generation.max-duration:60}")
    private int maxDuration;

    @Cacheable(value = "animation", key = "#text.hashCode() + '_' + #style.name()")
    public String generateAnimation(String text, TextAnimationRequest.AnimationStyle style) {
        logger.info("开始生成动画，文本长度: {}, 风格: {}", text.length(), style);

        try {
            LottieAnimation animation = createBaseAnimation(style);

            String animationJson = objectMapper.writeValueAsString(animation);
            logger.info("动画生成成功，JSON长度: {}", animationJson.length());

            return animationJson;
        } catch (Exception e) {
            logger.error("动画生成失败", e);
            throw new RuntimeException("动画生成失败: " + e.getMessage(), e);
        }
    }

    public String generateAnimationFromAnalysis(List<SentenceAnalysis> analyses, TextAnimationRequest request) {
        logger.info("基于文本分析生成动画，句子数量: {}", analyses.size());

        try {
            LottieAnimation animation = createAnimationFromSentences(analyses, request);

            String animationJson = objectMapper.writeValueAsString(animation);
            logger.info("动画生成成功，JSON长度: {}", animationJson.length());

            return animationJson;
        } catch (Exception e) {
            logger.error("动画生成失败", e);
            throw new RuntimeException("动画生成失败: " + e.getMessage(), e);
        }
    }

    private LottieAnimation createBaseAnimation(TextAnimationRequest.AnimationStyle style) {
        int duration = Math.min(defaultDuration, maxDuration);
        int totalFrames = duration * defaultFps;

        return LottieAnimation.builder()
                .v("5.7.0")
                .fr(defaultFps)
                .ip(0)
                .op(totalFrames)
                .w(512)
                .h(512)
                .nm("Story Animation")
                .ddd(0)
                .assets(new ArrayList<>())
                .layers(createBaseLayers(style))
                .markers(new ArrayList<>())
                .build();
    }

    private LottieAnimation createAnimationFromSentences(List<SentenceAnalysis> analyses, TextAnimationRequest request) {
        int duration = calculateDuration(analyses, request);
        int totalFrames = duration * request.getFps();

        List<LottieAnimation.Layer> layers = new ArrayList<>();

        layers.add(createBackgroundLayer(request));

        for (int i = 0; i < analyses.size(); i++) {
            SentenceAnalysis analysis = analyses.get(i);
            int startFrame = (int) (i * (totalFrames * 1.0 / analyses.size()));
            int endFrame = (int) ((i + 1) * (totalFrames * 1.0 / analyses.size()));

            layers.addAll(createSentenceLayers(analysis, i, startFrame, endFrame, request));
        }

        return LottieAnimation.builder()
                .v("5.7.0")
                .fr(request.getFps())
                .ip(0)
                .op(totalFrames)
                .w(512)
                .h(512)
                .nm("Story Animation")
                .ddd(0)
                .assets(new ArrayList<>())
                .layers(layers)
                .markers(createMarkers(analyses, duration))
                .build();
    }

    private int calculateDuration(List<SentenceAnalysis> analyses, TextAnimationRequest request) {
        if (request.getDuration() != null) {
            return Math.min(request.getDuration(), maxDuration);
        }

        int baseDuration = analyses.size() * 3;
        return Math.min(baseDuration, maxDuration);
    }

    private List<LottieAnimation.Layer> createBaseLayers(TextAnimationRequest.AnimationStyle style) {
        List<LottieAnimation.Layer> layers = new ArrayList<>();

        Map<String, Object> position = Map.of(
            "a", 0,
            "k", Arrays.asList(256.0, 256.0, 0.0)
        );

        Map<String, Object> scale = Map.of(
            "a", 0,
            "k", Arrays.asList(100.0, 100.0, 100.0)
        );

        Map<String, Object> rotation = Map.of(
            "a", 0,
            "k", 0
        );

        Map<String, Object> opacity = Map.of(
            "a", 0,
            "k", 100
        );

        Map<String, Object> anchorPoint = Map.of(
            "a", 0,
            "k", Arrays.asList(0.0, 0.0, 0.0)
        );

        Map<String, Object> transform = new HashMap<>();
        transform.put("o", opacity);
        transform.put("r", rotation);
        transform.put("p", position);
        transform.put("a", anchorPoint);
        transform.put("s", scale);

        List<LottieAnimation.Layer.Shape> shapes = createCharacterShapes(style);

        LottieAnimation.Layer layer = LottieAnimation.Layer.builder()
                .ddd(0)
                .ind(1)
                .ty(4)
                .nm("Character")
                .sr(1)
                .ks(transform)
                .ao(0)
                .shapes(shapes)
                .ip(0)
                .op(300)
                .st(0)
                .bm(0)
                .build();

        layers.add(layer);

        return layers;
    }

    private List<LottieAnimation.Layer.Shape> createCharacterShapes(TextAnimationRequest.AnimationStyle style) {
        List<LottieAnimation.Layer.Shape> shapes = new ArrayList<>();

        Map<String, Object> size = Map.of(
            "a", 0,
            "k", Arrays.asList(100.0, 100.0)
        );

        Map<String, Object> position = Map.of(
            "a", 0,
            "k", Arrays.asList(0.0, 0.0)
        );

        LottieAnimation.Layer.Shape ellipse = LottieAnimation.Layer.Shape.builder()
                .ty(5)
                .d(1)
                .nm("Body")
                .cix(2)
                .bm(0)
                .ix(1)
                .mn("ADBE Vector Shape - Ellipse")
                .hd(0)
                .s(size)
                .p(position)
                .build();

        shapes.add(ellipse);

        Map<String, Object> color = Map.of(
            "a", 0,
            "k", getStyleColor(style)
        );

        Map<String, Object> fillOpacity = Map.of(
            "a", 0,
            "k", 100
        );

        LottieAnimation.Layer.Shape fill = LottieAnimation.Layer.Shape.builder()
                .ty(4)
                .nm("Fill")
                .c(color)
                .o(fillOpacity)
                .r(Map.of("a", 0, "k", 0))
                .bm(0)
                .ix(5)
                .mn("ADBE Vector Graphic - Fill")
                .hd(0)
                .build();

        shapes.add(fill);

        return shapes;
    }

    private List<Double> getStyleColor(TextAnimationRequest.AnimationStyle style) {
        return switch (style) {
            case CARTOON -> Arrays.asList(0.4, 0.49, 0.92, 1.0);
            case REALISTIC -> Arrays.asList(0.3, 0.4, 0.6, 1.0);
            case MINIMALIST -> Arrays.asList(0.2, 0.2, 0.2, 1.0);
            case EDUCATIONAL -> Arrays.asList(0.5, 0.7, 0.3, 1.0);
        };
    }

    private LottieAnimation.Layer createBackgroundLayer(TextAnimationRequest request) {
        Map<String, Object> position = Map.of(
            "a", 0,
            "k", Arrays.asList(256.0, 256.0, 0.0)
        );

        Map<String, Object> scale = Map.of(
            "a", 0,
            "k", Arrays.asList(100.0, 100.0, 100.0)
        );

        Map<String, Object> rotation = Map.of(
            "a", 0,
            "k", 0
        );

        Map<String, Object> opacity = Map.of(
            "a", 0,
            "k", 100
        );

        Map<String, Object> anchorPoint = Map.of(
            "a", 0,
            "k", Arrays.asList(0.0, 0.0, 0.0)
        );

        Map<String, Object> transform = new HashMap<>();
        transform.put("o", opacity);
        transform.put("r", rotation);
        transform.put("p", position);
        transform.put("a", anchorPoint);
        transform.put("s", scale);

        List<LottieAnimation.Layer.Shape> shapes = new ArrayList<>();

        Map<String, Object> size = Map.of(
            "a", 0,
            "k", Arrays.asList(512.0, 512.0)
        );

        Map<String, Object> shapePosition = Map.of(
            "a", 0,
            "k", Arrays.asList(0.0, 0.0)
        );

        LottieAnimation.Layer.Shape rect = LottieAnimation.Layer.Shape.builder()
                .ty(6)
                .d(1)
                .nm("Background")
                .cix(2)
                .bm(0)
                .ix(1)
                .mn("ADBE Vector Shape - Rect")
                .hd(0)
                .s(size)
                .p(shapePosition)
                .r(Map.of("a", 0, "k", 0))
                .build();

        shapes.add(rect);

        Map<String, Object> color = Map.of(
            "a", 0,
            "k", parseColor(request.getBackgroundColor())
        );

        LottieAnimation.Layer.Shape fill = LottieAnimation.Layer.Shape.builder()
                .ty(4)
                .nm("Fill")
                .c(color)
                .o(Map.of("a", 0, "k", 100))
                .r(Map.of("a", 0, "k", 0))
                .bm(0)
                .ix(5)
                .mn("ADBE Vector Graphic - Fill")
                .hd(0)
                .build();

        shapes.add(fill);

        return LottieAnimation.Layer.builder()
                .ddd(0)
                .ind(1)
                .ty(4)
                .nm("Background")
                .sr(1)
                .ks(transform)
                .ao(0)
                .shapes(shapes)
                .ip(0)
                .op(300)
                .st(0)
                .bm(0)
                .build();
    }

    private List<LottieAnimation.Layer> createSentenceLayers(
            SentenceAnalysis analysis,
            int index,
            int startFrame,
            int endFrame,
            TextAnimationRequest request) {

        List<LottieAnimation.Layer> layers = new ArrayList<>();

        if (request.isIncludeSubtitles()) {
            layers.add(createSubtitleLayer(analysis, index, startFrame, endFrame, request));
        }

        layers.add(createActionLayer(analysis, index, startFrame, endFrame, request));

        return layers;
    }

    private LottieAnimation.Layer createSubtitleLayer(
            SentenceAnalysis analysis,
            int index,
            int startFrame,
            int endFrame,
            TextAnimationRequest request) {

        Map<String, Object> position = Map.of(
            "a", 0,
            "k", Arrays.asList(256.0, 450.0, 0.0)
        );

        Map<String, Object> scale = Map.of(
            "a", 0,
            "k", Arrays.asList(100.0, 100.0, 100.0)
        );

        Map<String, Object> rotation = Map.of(
            "a", 0,
            "k", 0
        );

        Map<String, Object> opacity = Map.of(
            "a", 0,
            "k", 100
        );

        Map<String, Object> anchorPoint = Map.of(
            "a", 0,
            "k", Arrays.asList(0.0, 0.0, 0.0)
        );

        Map<String, Object> transform = new HashMap<>();
        transform.put("o", opacity);
        transform.put("r", rotation);
        transform.put("p", position);
        transform.put("a", anchorPoint);
        transform.put("s", scale);

        return LottieAnimation.Layer.builder()
                .ddd(0)
                .ind(index + 10)
                .ty(5)
                .nm("Subtitle " + index)
                .sr(1)
                .ks(transform)
                .ao(0)
                .t(new ArrayList<>())
                .ip(startFrame)
                .op(endFrame)
                .st(startFrame)
                .bm(0)
                .build();
    }

    private LottieAnimation.Layer createActionLayer(
            SentenceAnalysis analysis,
            int index,
            int startFrame,
            int endFrame,
            TextAnimationRequest request) {

        Map<String, Object> position = Map.of(
            "a", 0,
            "k", Arrays.asList(256.0, 256.0, 0.0)
        );

        Map<String, Object> scale = Map.of(
            "a", 0,
            "k", Arrays.asList(100.0, 100.0, 100.0)
        );

        Map<String, Object> rotation = Map.of(
            "a", 0,
            "k", 0
        );

        Map<String, Object> opacity = Map.of(
            "a", 0,
            "k", 100
        );

        Map<String, Object> anchorPoint = Map.of(
            "a", 0,
            "k", Arrays.asList(0.0, 0.0, 0.0)
        );

        Map<String, Object> transform = new HashMap<>();
        transform.put("o", opacity);
        transform.put("r", rotation);
        transform.put("p", position);
        transform.put("a", anchorPoint);
        transform.put("s", scale);

        List<LottieAnimation.Layer.Shape> shapes = createActionShapes(analysis, request.getStyle());

        return LottieAnimation.Layer.builder()
                .ddd(0)
                .ind(index + 20)
                .ty(4)
                .nm("Action " + index)
                .sr(1)
                .ks(transform)
                .ao(0)
                .shapes(shapes)
                .ip(startFrame)
                .op(endFrame)
                .st(startFrame)
                .bm(0)
                .build();
    }

    private List<LottieAnimation.Layer.Shape> createActionShapes(
            SentenceAnalysis analysis,
            TextAnimationRequest.AnimationStyle style) {

        List<LottieAnimation.Layer.Shape> shapes = new ArrayList<>();

        Map<String, Object> size = Map.of(
            "a", 0,
            "k", Arrays.asList(80.0, 80.0)
        );

        Map<String, Object> position = Map.of(
            "a", 0,
            "k", Arrays.asList(0.0, 0.0)
        );

        LottieAnimation.Layer.Shape ellipse = LottieAnimation.Layer.Shape.builder()
                .ty(5)
                .d(1)
                .nm("Action")
                .cix(2)
                .bm(0)
                .ix(1)
                .mn("ADBE Vector Shape - Ellipse")
                .hd(0)
                .s(size)
                .p(position)
                .build();

        shapes.add(ellipse);

        Map<String, Object> color = Map.of(
            "a", 0,
            "k", getActionColor(analysis.getSentiment())
        );

        LottieAnimation.Layer.Shape fill = LottieAnimation.Layer.Shape.builder()
                .ty(4)
                .nm("Fill")
                .c(color)
                .o(Map.of("a", 0, "k", 100))
                .r(Map.of("a", 0, "k", 0))
                .bm(0)
                .ix(5)
                .mn("ADBE Vector Graphic - Fill")
                .hd(0)
                .build();

        shapes.add(fill);

        return shapes;
    }

    private List<Double> getActionColor(SentenceAnalysis.Sentiment sentiment) {
        return switch (sentiment) {
            case POSITIVE -> Arrays.asList(0.5, 0.8, 0.3, 1.0);
            case NEGATIVE -> Arrays.asList(0.8, 0.3, 0.3, 1.0);
            case NEUTRAL -> Arrays.asList(0.4, 0.5, 0.7, 1.0);
        };
    }

    private List<LottieAnimation.Marker> createMarkers(List<SentenceAnalysis> analyses, int duration) {
        List<LottieAnimation.Marker> markers = new ArrayList<>();

        for (int i = 0; i < analyses.size(); i++) {
            SentenceAnalysis analysis = analyses.get(i);
            int time = (int) (i * (duration * 1000.0 / analyses.size()));

            LottieAnimation.Marker marker = LottieAnimation.Marker.builder()
                    .cm(analysis.getOriginalSentence())
                    .tm(time)
                    .dr(0)
                    .id(i)
                    .build();

            markers.add(marker);
        }

        return markers;
    }

    private List<Double> parseColor(String hexColor) {
        try {
            String color = hexColor.replace("#", "");

            if (color.length() == 6) {
                int r = Integer.parseInt(color.substring(0, 2), 16);
                int g = Integer.parseInt(color.substring(2, 4), 16);
                int b = Integer.parseInt(color.substring(4, 6), 16);

                return Arrays.asList(
                    r / 255.0,
                    g / 255.0,
                    b / 255.0,
                    1.0
                );
            }
        } catch (Exception e) {
            logger.warn("颜色解析失败: {}", hexColor);
        }

        return Arrays.asList(1.0, 1.0, 1.0, 1.0);
    }
}
