package cn.edu.zut.storyanimation.service;

import cn.edu.zut.storyanimation.model.SentenceAnalysis;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class TextAnalysisService {

    private static final Logger logger = LoggerFactory.getLogger(TextAnalysisService.class);

    private static final Set<String> STOP_WORDS = Set.of(
        "a", "an", "the", "and", "or", "but", "in", "on", "at", "to", "for",
        "of", "with", "by", "from", "up", "down", "is", "are", "was", "were",
        "be", "been", "being", "have", "has", "had", "do", "does", "did",
        "will", "would", "could", "should", "may", "might", "must", "shall",
        "can", "need", "dare", "ought", "used", "it", "its", "this", "that",
        "these", "those", "i", "you", "he", "she", "we", "they", "what",
        "which", "who", "whom", "when", "where", "why", "how"
    );

    private static final Set<String> POSITIVE_WORDS = Set.of(
        "happy", "good", "great", "wonderful", "amazing", "excellent", "beautiful",
        "love", "like", "enjoy", "fun", "exciting", "joy", "pleased", "delighted",
        "brilliant", "fantastic", "awesome", "perfect", "best", "nice", "sweet"
    );

    private static final Set<String> NEGATIVE_WORDS = Set.of(
        "sad", "bad", "terrible", "awful", "horrible", "hate", "dislike", "angry",
        "upset", "worried", "afraid", "scared", "fear", "pain", "hurt", "worst",
        "ugly", "boring", "dull", "stupid", "foolish", "wrong", "fail", "failure"
    );

    private static final Pattern SENTENCE_PATTERN = Pattern.compile(
        "[.!?]+\\s*|[\\n\\r]+"
    );

    private static final Pattern WORD_PATTERN = Pattern.compile(
        "[a-zA-Z]+(?:'[a-zA-Z]+)?"
    );

    @Value("${animation.text-analysis.max-sentences:100}")
    private int maxSentences;

    @Value("${animation.text-analysis.max-words-per-sentence:50}")
    private int maxWordsPerSentence;

    @Cacheable(value = "textAnalysis", key = "#text.hashCode()")
    public List<SentenceAnalysis> analyzeText(String text) {
        logger.info("开始分析文本，文本长度: {}", text.length());

        List<String> sentences = splitIntoSentences(text);

        if (sentences.size() > maxSentences) {
            logger.warn("句子数量超过限制: {} > {}, 将截断", sentences.size(), maxSentences);
            sentences = sentences.subList(0, maxSentences);
        }

        List<SentenceAnalysis> analyses = new ArrayList<>();
        for (int i = 0; i < sentences.size(); i++) {
            SentenceAnalysis analysis = analyzeSentence(sentences.get(i), i);
            analyses.add(analysis);
        }

        logger.info("文本分析完成，共分析 {} 个句子", analyses.size());
        return analyses;
    }

    public List<String> splitIntoSentences(String text) {
        List<String> sentences = new ArrayList<>();

        String[] parts = SENTENCE_PATTERN.split(text);
        Matcher matcher = SENTENCE_PATTERN.matcher(text);

        int endIndex = 0;
        for (String sentence : parts) {
            sentence = sentence.trim();
            if (!sentence.isEmpty()) {
                sentences.add(sentence);
            }
            if (matcher.find()) {
                endIndex = matcher.end();
            }
        }

        return sentences;
    }

    public SentenceAnalysis analyzeSentence(String sentence, int index) {
        logger.debug("分析句子 [{}]: {}", index, sentence);

        String normalized = normalizeSentence(sentence);
        List<SentenceAnalysis.WordToken> words = tokenizeWords(normalized);

        SentenceAnalysis.SentenceType type = detectSentenceType(sentence);
        SentenceAnalysis.Sentiment sentiment = detectSentiment(words);
        List<String> keywords = extractKeywords(words);
        List<String> entities = extractEntities(words);
        double complexity = calculateComplexity(words);

        return SentenceAnalysis.builder()
                .originalSentence(sentence)
                .normalizedSentence(normalized)
                .sentenceIndex(index)
                .words(words)
                .type(type)
                .sentiment(sentiment)
                .keywords(keywords)
                .entities(entities)
                .complexity(complexity)
                .build();
    }

    private String normalizeSentence(String sentence) {
        return sentence.trim()
                .replaceAll("\\s+", " ")
                .replaceAll("[^a-zA-Z0-9.,!?;:'\"\\-\\s]", "");
    }

    private List<SentenceAnalysis.WordToken> tokenizeWords(String sentence) {
        List<SentenceAnalysis.WordToken> tokens = new ArrayList<>();
        Matcher matcher = WORD_PATTERN.matcher(sentence);

        int wordIndex = 0;
        while (matcher.find() && wordIndex < maxWordsPerSentence) {
            String word = matcher.group();
            String lowerWord = word.toLowerCase();

            tokens.add(SentenceAnalysis.WordToken.builder()
                    .word(word)
                    .lemma(lowerWord)
                    .posTag(detectPosTag(lowerWord))
                    .index(wordIndex)
                    .isStopWord(STOP_WORDS.contains(lowerWord))
                    .nerTag(detectNerTag(lowerWord))
                    .importance(calculateWordImportance(lowerWord))
                    .build());

            wordIndex++;
        }

        return tokens;
    }

    private String detectPosTag(String word) {
        if (STOP_WORDS.contains(word)) {
            return "IN";
        }

        if (word.endsWith("ing")) {
            return "VBG";
        }

        if (word.endsWith("ed")) {
            return "VBD";
        }

        if (word.endsWith("ly")) {
            return "RB";
        }

        if (word.endsWith("ment") || word.endsWith("tion") || word.endsWith("sion")) {
            return "NN";
        }

        if (word.endsWith("ful") || word.endsWith("ous") || word.endsWith("ive")) {
            return "JJ";
        }

        return "NN";
    }

    private String detectNerTag(String word) {
        if (word.matches("^[A-Z][a-z]+$")) {
            return "PERSON";
        }

        if (word.matches("^[A-Z]{2,}$")) {
            return "ORG";
        }

        return "O";
    }

    private double calculateWordImportance(String word) {
        double importance = 1.0;

        if (POSITIVE_WORDS.contains(word) || NEGATIVE_WORDS.contains(word)) {
            importance += 0.5;
        }

        if (word.length() > 6) {
            importance += 0.3;
        }

        if (STOP_WORDS.contains(word)) {
            importance *= 0.2;
        }

        return Math.min(importance, 2.0);
    }

    private SentenceAnalysis.SentenceType detectSentenceType(String sentence) {
        String trimmed = sentence.trim();

        if (trimmed.endsWith("?")) {
            return SentenceAnalysis.SentenceType.INTERROGATIVE;
        }

        if (trimmed.endsWith("!")) {
            return SentenceAnalysis.SentenceType.EXCLAMATORY;
        }

        if (trimmed.toLowerCase().startsWith("please") ||
            trimmed.toLowerCase().startsWith("let") ||
            trimmed.toLowerCase().startsWith("don't") ||
            trimmed.toLowerCase().startsWith("do not")) {
            return SentenceAnalysis.SentenceType.IMPERATIVE;
        }

        return SentenceAnalysis.SentenceType.DECLARATIVE;
    }

    private SentenceAnalysis.Sentiment detectSentiment(List<SentenceAnalysis.WordToken> words) {
        int positiveScore = 0;
        int negativeScore = 0;
        int neutralScore = 0;

        for (SentenceAnalysis.WordToken token : words) {
            String lemma = token.getLemma();
            if (POSITIVE_WORDS.contains(lemma)) {
                positiveScore += calculateSentimentIntensity(lemma, true);
            } else if (NEGATIVE_WORDS.contains(lemma)) {
                negativeScore += calculateSentimentIntensity(lemma, false);
            } else {
                neutralScore++;
            }
        }

        // 考虑情感强度和上下文
        double totalScore = positiveScore - negativeScore;
        double sentimentRatio = totalScore / (words.size() * 2.0);

        if (Math.abs(sentimentRatio) < 0.1) {
            return SentenceAnalysis.Sentiment.NEUTRAL;
        } else if (sentimentRatio > 0) {
            return SentenceAnalysis.Sentiment.POSITIVE;
        } else {
            return SentenceAnalysis.Sentiment.NEGATIVE;
        }
    }

    private int calculateSentimentIntensity(String word, boolean isPositive) {
        // 情感强度计算，基于词的情感色彩强烈程度
        Map<String, Integer> intensityMap = new HashMap<>();
        intensityMap.put("happy", 3);
        intensityMap.put("good", 2);
        intensityMap.put("great", 3);
        intensityMap.put("wonderful", 4);
        intensityMap.put("amazing", 4);
        intensityMap.put("excellent", 4);
        intensityMap.put("beautiful", 3);
        intensityMap.put("love", 4);
        intensityMap.put("like", 2);
        intensityMap.put("enjoy", 3);
        intensityMap.put("fun", 3);
        intensityMap.put("exciting", 3);
        intensityMap.put("joy", 4);
        intensityMap.put("pleased", 3);
        intensityMap.put("delighted", 4);
        intensityMap.put("brilliant", 4);
        intensityMap.put("fantastic", 4);
        intensityMap.put("awesome", 4);
        intensityMap.put("perfect", 4);
        intensityMap.put("best", 4);
        intensityMap.put("nice", 2);
        intensityMap.put("sweet", 2);
        
        intensityMap.put("sad", 3);
        intensityMap.put("bad", 2);
        intensityMap.put("terrible", 4);
        intensityMap.put("awful", 4);
        intensityMap.put("horrible", 4);
        intensityMap.put("hate", 4);
        intensityMap.put("dislike", 2);
        intensityMap.put("angry", 3);
        intensityMap.put("upset", 3);
        intensityMap.put("worried", 3);
        intensityMap.put("afraid", 3);
        intensityMap.put("scared", 3);
        intensityMap.put("fear", 4);
        intensityMap.put("pain", 4);
        intensityMap.put("hurt", 3);
        intensityMap.put("worst", 4);
        intensityMap.put("ugly", 3);
        intensityMap.put("boring", 3);
        intensityMap.put("dull", 2);
        intensityMap.put("stupid", 3);
        intensityMap.put("foolish", 3);
        intensityMap.put("wrong", 2);
        intensityMap.put("fail", 3);
        intensityMap.put("failure", 4);

        return intensityMap.getOrDefault(word, 1);
    }

    private List<String> extractKeywords(List<SentenceAnalysis.WordToken> words) {
        List<String> keywords = new ArrayList<>();
        Map<String, Double> wordScores = new HashMap<>();

        for (SentenceAnalysis.WordToken token : words) {
            if (!token.isStopWord()) {
                double score = token.getImportance();
                // 考虑词在句子中的位置（句首和句尾的词更重要）
                int position = token.getIndex();
                int totalWords = words.size();
                if (position == 0 || position == totalWords - 1) {
                    score *= 1.2;
                }
                // 考虑词的长度（适度长度的词更可能是关键词）
                if (token.getWord().length() >= 3 && token.getWord().length() <= 10) {
                    score *= 1.1;
                }
                wordScores.put(token.getWord(), score);
            }
        }

        // 按得分排序并选择前5个
        return wordScores.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .toList();
    }

    private List<String> extractEntities(List<SentenceAnalysis.WordToken> words) {
        List<String> entities = new ArrayList<>();
        
        // 改进的命名实体识别，支持多词实体
        List<String> currentEntity = new ArrayList<>();
        String currentNerTag = "O";
        
        for (SentenceAnalysis.WordToken token : words) {
            String nerTag = token.getNerTag();
            
            if (!"O".equals(nerTag)) {
                if (!nerTag.equals(currentNerTag) && !currentEntity.isEmpty()) {
                    // 实体边界检测
                    entities.add(String.join(" ", currentEntity));
                    currentEntity.clear();
                }
                currentEntity.add(token.getWord());
                currentNerTag = nerTag;
            } else if (!currentEntity.isEmpty()) {
                // 实体结束
                entities.add(String.join(" ", currentEntity));
                currentEntity.clear();
                currentNerTag = "O";
            }
        }
        
        // 处理最后一个实体
        if (!currentEntity.isEmpty()) {
            entities.add(String.join(" ", currentEntity));
        }
        
        return entities.stream().distinct().toList();
    }

    private double calculateComplexity(List<SentenceAnalysis.WordToken> words) {
        if (words.isEmpty()) {
            return 0.0;
        }

        double avgWordLength = words.stream()
                .mapToInt(w -> w.getWord().length())
                .average()
                .orElse(0.0);

        double uniqueWordRatio = (double) words.stream()
                .map(SentenceAnalysis.WordToken::getLemma)
                .distinct()
                .count() / words.size();

        // 添加语法复杂度指标
        double posDiversity = calculatePosDiversity(words);
        double longWordRatio = calculateLongWordRatio(words);

        return (avgWordLength * 0.2 + uniqueWordRatio * 0.3 + posDiversity * 0.3 + longWordRatio * 0.2) * 10;
    }

    private double calculatePosDiversity(List<SentenceAnalysis.WordToken> words) {
        Set<String> posTags = words.stream()
                .map(SentenceAnalysis.WordToken::getPosTag)
                .collect(Collectors.toSet());
        return (double) posTags.size() / words.size();
    }

    private double calculateLongWordRatio(List<SentenceAnalysis.WordToken> words) {
        long longWordCount = words.stream()
                .filter(w -> w.getWord().length() > 6)
                .count();
        return (double) longWordCount / words.size();
    }
}
