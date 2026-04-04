package cn.edu.zut.storyanimation.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SentenceAnalysis {

    private String originalSentence;

    private String normalizedSentence;

    private int sentenceIndex;

    private List<WordToken> words;

    private SentenceType type;

    private Sentiment sentiment;

    private List<String> keywords;

    private List<String> entities;

    private double complexity;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WordToken {
        private String word;

        private String lemma;

        private String posTag;

        private int index;

        private boolean isStopWord;

        private String nerTag;

        private double importance;
    }

    public enum SentenceType {
        DECLARATIVE,
        INTERROGATIVE,
        IMPERATIVE,
        EXCLAMATORY
    }

    public enum Sentiment {
        POSITIVE,
        NEGATIVE,
        NEUTRAL
    }
}
