package cn.edu.zut.storyanimation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TextAnimationResponse {

    private boolean success;

    private String message;

    private String animationId;

    private AnimationData animation;

    private List<SentenceAlignment> alignments;

    private AnimationMetadata metadata;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnimationData {
        private String lottieJson;
        private String format;
        private int duration;
        private int fps;
        private int frameCount;
        private int width;
        private int height;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SentenceAlignment {
        private int sentenceIndex;
        private String sentence;
        private double startTime;
        private double endTime;
        private List<WordAlignment> words;
        private double confidence;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WordAlignment {
        private String word;
        private int wordIndex;
        private double startTime;
        private double endTime;
        private AnimationAction action;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnimationAction {
        private String type;
        private String description;
        private Object parameters;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AnimationMetadata {
        private String animationId;
        private String style;
        private String quality;
        private int totalSentences;
        private int totalWords;
        private double totalDuration;
        private String createdAt;
    }
}
