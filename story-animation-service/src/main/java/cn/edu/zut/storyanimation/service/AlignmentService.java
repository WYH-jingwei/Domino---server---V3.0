package cn.edu.zut.storyanimation.service;

import cn.edu.zut.storyanimation.dto.TextAnimationResponse;
import cn.edu.zut.storyanimation.model.SentenceAnalysis;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AlignmentService {

    private static final Logger logger = LoggerFactory.getLogger(AlignmentService.class);

    @Value("${animation.alignment.confidence-threshold:0.7}")
    private double confidenceThreshold;

    @Value("${animation.alignment.algorithm:semantic}")
    private String alignmentAlgorithm;

    @Cacheable(value = "alignment", key = "#analyses.hashCode()")
    public List<TextAnimationResponse.SentenceAlignment> alignTextToAnimation(
            List<SentenceAnalysis> analyses,
            int totalDuration,
            int fps) {

        logger.info("开始文本-动画对齐，句子数量: {}, 总时长: {}秒, FPS: {}",
                analyses.size(), totalDuration, fps);

        List<TextAnimationResponse.SentenceAlignment> alignments = new ArrayList<>();

        double totalFrames = totalDuration * fps;
        double framesPerSentence = totalFrames / analyses.size();

        for (int i = 0; i < analyses.size(); i++) {
            SentenceAnalysis analysis = analyses.get(i);

            double startFrame = i * framesPerSentence;
            double endFrame = (i + 1) * framesPerSentence;

            double startTime = startFrame / fps;
            double endTime = endFrame / fps;

            List<TextAnimationResponse.WordAlignment> wordAlignments =
                    alignWordsToAnimation(analysis, startTime, endTime, fps);

            double confidence = calculateAlignmentConfidence(analysis, wordAlignments);

            TextAnimationResponse.SentenceAlignment alignment =
                    TextAnimationResponse.SentenceAlignment.builder()
                            .sentenceIndex(i)
                            .sentence(analysis.getOriginalSentence())
                            .startTime(startTime)
                            .endTime(endTime)
                            .words(wordAlignments)
                            .confidence(confidence)
                            .build();

            alignments.add(alignment);

            logger.debug("句子 [{}] 对齐完成: {} - {}, 置信度: {}",
                    i, startTime, endTime, confidence);
        }

        logger.info("文本-动画对齐完成，共对齐 {} 个句子", alignments.size());
        return alignments;
    }

    private List<TextAnimationResponse.WordAlignment> alignWordsToAnimation(
            SentenceAnalysis analysis,
            double sentenceStartTime,
            double sentenceEndTime,
            int fps) {

        List<TextAnimationResponse.WordAlignment> alignments = new ArrayList<>();

        List<SentenceAnalysis.WordToken> words = analysis.getWords();
        if (words.isEmpty()) {
            return alignments;
        }

        double sentenceDuration = sentenceEndTime - sentenceStartTime;
        double totalImportance = words.stream()
                .mapToDouble(SentenceAnalysis.WordToken::getImportance)
                .sum();

        double currentTime = sentenceStartTime;

        for (SentenceAnalysis.WordToken word : words) {
            double wordDuration = calculateWordDuration(
                    word, totalImportance, sentenceDuration);

            double wordEndTime = currentTime + wordDuration;

            TextAnimationResponse.AnimationAction action =
                    determineWordAction(word, analysis);

            TextAnimationResponse.WordAlignment alignment =
                    TextAnimationResponse.WordAlignment.builder()
                            .word(word.getWord())
                            .wordIndex(word.getIndex())
                            .startTime(currentTime)
                            .endTime(wordEndTime)
                            .action(action)
                            .build();

            alignments.add(alignment);
            currentTime = wordEndTime;
        }

        return alignments;
    }

    private double calculateWordDuration(
            SentenceAnalysis.WordToken word,
            double totalImportance,
            double sentenceDuration) {

        double importanceRatio = word.getImportance() / totalImportance;
        double baseDuration = sentenceDuration * importanceRatio;

        // 考虑多种因素对时间分配的影响
        // 1. 停用词缩短时间
        if (word.isStopWord()) {
            baseDuration *= 0.5;
        }
        
        // 2. 高重要性词延长时间
        if (word.getImportance() > 1.5) {
            baseDuration *= 1.3;
        }
        
        // 3. 情感词根据情感强度调整时间
        if (POSITIVE_WORDS.contains(word.getLemma()) || NEGATIVE_WORDS.contains(word.getLemma())) {
            baseDuration *= 1.2;
        }
        
        // 4. 实体词延长时间
        if (!"O".equals(word.getNerTag())) {
            baseDuration *= 1.1;
        }
        
        // 5. 确保最短时间（避免单词显示时间过短）
        double minDuration = 0.2; // 最短0.2秒
        double maxDuration = sentenceDuration * 0.3; // 最长不超过句子时长的30%
        
        return Math.max(minDuration, Math.min(baseDuration, maxDuration));
    }

    private TextAnimationResponse.AnimationAction determineWordAction(
            SentenceAnalysis.WordToken word,
            SentenceAnalysis analysis) {

        Map<String, Object> parameters = new HashMap<>();
        String actionType = "display";
        String description = "Display word";
        
        // 多层级动作映射，考虑多种因素
        List<ActionCandidate> candidates = new ArrayList<>();
        
        // 1. 重要性动作
        if (word.getImportance() > 1.3) {
            candidates.add(new ActionCandidate("highlight", "Highlight important word", 0.8));
            parameters.put("intensity", word.getImportance());
        }
        
        // 2. 关键词动作
        if (analysis.getKeywords().contains(word.getWord())) {
            candidates.add(new ActionCandidate("keyword", "Emphasize keyword", 0.9));
            parameters.put("keyword", true);
            parameters.put("keywordScore", word.getImportance());
        }
        
        // 3. 实体动作
        if (!"O".equals(word.getNerTag())) {
            candidates.add(new ActionCandidate("entity", "Highlight named entity", 0.85));
            parameters.put("entityType", word.getNerTag());
            parameters.put("entityImportance", word.getImportance());
        }
        
        // 4. 情感动作
        if (analysis.getSentiment() == SentenceAnalysis.Sentiment.POSITIVE &&
                POSITIVE_ACTIONS.contains(word.getLemma())) {
            candidates.add(new ActionCandidate("positive", "Positive action", 0.75));
            parameters.put("emotion", "happy");
            parameters.put("emotionIntensity", calculateEmotionIntensity(word.getLemma(), true));
        }
        
        if (analysis.getSentiment() == SentenceAnalysis.Sentiment.NEGATIVE &&
                NEGATIVE_ACTIONS.contains(word.getLemma())) {
            candidates.add(new ActionCandidate("negative", "Negative action", 0.75));
            parameters.put("emotion", "sad");
            parameters.put("emotionIntensity", calculateEmotionIntensity(word.getLemma(), false));
        }
        
        // 5. 位置动作（句首和句尾的词）
        int position = word.getIndex();
        int totalWords = analysis.getWords().size();
        if (position == 0) {
            candidates.add(new ActionCandidate("start", "Sentence start", 0.6));
            parameters.put("position", "start");
        } else if (position == totalWords - 1) {
            candidates.add(new ActionCandidate("end", "Sentence end", 0.6));
            parameters.put("position", "end");
        }
        
        // 选择得分最高的动作
        if (!candidates.isEmpty()) {
            ActionCandidate bestAction = candidates.stream()
                    .max(Comparator.comparingDouble(ActionCandidate::getScore))
                    .orElse(null);
            if (bestAction != null) {
                actionType = bestAction.getType();
                description = bestAction.getDescription();
            }
        }
        
        // 添加通用参数
        parameters.put("wordLength", word.getWord().length());
        parameters.put("positionInSentence", position);
        parameters.put("totalWordsInSentence", totalWords);
        
        // 确保parameters不为空
        if (parameters.isEmpty()) {
            parameters.put("default", true);
        }
        
        return TextAnimationResponse.AnimationAction.builder()
                .type(actionType)
                .description(description)
                .parameters(parameters)
                .build();
    }

    private double calculateEmotionIntensity(String word, boolean isPositive) {
        // 情感强度计算
        Map<String, Double> intensityMap = new HashMap<>();
        intensityMap.put("happy", 0.8);
        intensityMap.put("good", 0.6);
        intensityMap.put("great", 0.8);
        intensityMap.put("wonderful", 0.9);
        intensityMap.put("amazing", 0.9);
        intensityMap.put("excellent", 0.9);
        intensityMap.put("beautiful", 0.7);
        intensityMap.put("love", 1.0);
        intensityMap.put("like", 0.6);
        intensityMap.put("enjoy", 0.7);
        intensityMap.put("fun", 0.7);
        intensityMap.put("exciting", 0.8);
        intensityMap.put("joy", 0.9);
        intensityMap.put("pleased", 0.7);
        intensityMap.put("delighted", 0.8);
        intensityMap.put("brilliant", 0.9);
        intensityMap.put("fantastic", 0.9);
        intensityMap.put("awesome", 0.9);
        intensityMap.put("perfect", 1.0);
        intensityMap.put("best", 0.9);
        intensityMap.put("nice", 0.6);
        intensityMap.put("sweet", 0.6);
        
        intensityMap.put("sad", 0.8);
        intensityMap.put("bad", 0.6);
        intensityMap.put("terrible", 0.9);
        intensityMap.put("awful", 0.9);
        intensityMap.put("horrible", 0.9);
        intensityMap.put("hate", 1.0);
        intensityMap.put("dislike", 0.6);
        intensityMap.put("angry", 0.8);
        intensityMap.put("upset", 0.7);
        intensityMap.put("worried", 0.7);
        intensityMap.put("afraid", 0.8);
        intensityMap.put("scared", 0.8);
        intensityMap.put("fear", 0.9);
        intensityMap.put("pain", 0.9);
        intensityMap.put("hurt", 0.8);
        intensityMap.put("worst", 0.9);
        intensityMap.put("ugly", 0.7);
        intensityMap.put("boring", 0.6);
        intensityMap.put("dull", 0.6);
        intensityMap.put("stupid", 0.8);
        intensityMap.put("foolish", 0.7);
        intensityMap.put("wrong", 0.6);
        intensityMap.put("fail", 0.7);
        intensityMap.put("failure", 0.8);
        
        return intensityMap.getOrDefault(word, 0.5);
    }

    // 动作候选类
    private static class ActionCandidate {
        private final String type;
        private final String description;
        private final double score;
        
        public ActionCandidate(String type, String description, double score) {
            this.type = type;
            this.description = description;
            this.score = score;
        }
        
        public String getType() {
            return type;
        }
        
        public String getDescription() {
            return description;
        }
        
        public double getScore() {
            return score;
        }
    }

    private static final Set<String> POSITIVE_ACTIONS = Set.of(
            "smile", "laugh", "happy", "joy", "celebrate", "love", "like",
            "enjoy", "excited", "wonderful", "great", "amazing", "excellent"
    );

    private static final Set<String> NEGATIVE_ACTIONS = Set.of(
            "cry", "sad", "angry", "upset", "worry", "fear", "afraid",
            "scared", "terrible", "awful", "horrible", "bad", "hate"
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

    private double calculateAlignmentConfidence(
            SentenceAnalysis analysis,
            List<TextAnimationResponse.WordAlignment> wordAlignments) {

        double baseConfidence = 0.8;

        // 多维度置信度计算
        double keywordCoverage = calculateKeywordCoverage(analysis, wordAlignments);
        double entityCoverage = calculateEntityCoverage(analysis, wordAlignments);
        double sentimentConsistency = calculateSentimentConsistency(analysis, wordAlignments);
        double timeDistribution = calculateTimeDistributionQuality(wordAlignments);
        double actionDiversity = calculateActionDiversity(wordAlignments);

        // 加权计算总置信度
        double confidence = baseConfidence * 0.3 +
                keywordCoverage * 0.25 +
                entityCoverage * 0.15 +
                sentimentConsistency * 0.1 +
                timeDistribution * 0.1 +
                actionDiversity * 0.1;

        return Math.min(confidence, 1.0);
    }

    private double calculateTimeDistributionQuality(List<TextAnimationResponse.WordAlignment> wordAlignments) {
        if (wordAlignments.isEmpty()) {
            return 1.0;
        }
        
        // 计算时间分配的合理性
        List<Double> durations = wordAlignments.stream()
                .map(wa -> wa.getEndTime() - wa.getStartTime())
                .collect(Collectors.toList());
        
        double mean = durations.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        double variance = durations.stream()
                .mapToDouble(d -> Math.pow(d - mean, 2))
                .average()
                .orElse(0.0);
        
        double stdDev = Math.sqrt(variance);
        double coefficientOfVariation = mean > 0 ? stdDev / mean : 0;
        
        // 变异系数越小，时间分配越均匀，质量越高
        return Math.max(0.5, 1.0 - coefficientOfVariation);
    }

    private double calculateActionDiversity(List<TextAnimationResponse.WordAlignment> wordAlignments) {
        if (wordAlignments.isEmpty()) {
            return 1.0;
        }
        
        // 计算动作类型的多样性
        Set<String> actionTypes = wordAlignments.stream()
                .map(wa -> wa.getAction().getType())
                .collect(Collectors.toSet());
        
        int totalActions = wordAlignments.size();
        int uniqueActions = actionTypes.size();
        
        // 动作多样性得分
        return (double) uniqueActions / Math.min(totalActions, 5); // 最多考虑5种动作类型
    }

    private double calculateKeywordCoverage(
            SentenceAnalysis analysis,
            List<TextAnimationResponse.WordAlignment> wordAlignments) {

        if (analysis.getKeywords().isEmpty()) {
            return 1.0;
        }

        long keywordActions = wordAlignments.stream()
                .filter(wa -> "keyword".equals(wa.getAction().getType()) ||
                        "entity".equals(wa.getAction().getType()))
                .count();

        return (double) keywordActions / analysis.getKeywords().size();
    }

    private double calculateEntityCoverage(
            SentenceAnalysis analysis,
            List<TextAnimationResponse.WordAlignment> wordAlignments) {

        if (analysis.getEntities().isEmpty()) {
            return 1.0;
        }

        long entityActions = wordAlignments.stream()
                .filter(wa -> "entity".equals(wa.getAction().getType()))
                .count();

        return (double) entityActions / analysis.getEntities().size();
    }

    private double calculateSentimentConsistency(
            SentenceAnalysis analysis,
            List<TextAnimationResponse.WordAlignment> wordAlignments) {

        long matchingActions = wordAlignments.stream()
                .filter(wa -> {
                    String actionType = wa.getAction().getType();
                    return switch (analysis.getSentiment()) {
                        case POSITIVE -> "positive".equals(actionType);
                        case NEGATIVE -> "negative".equals(actionType);
                        case NEUTRAL -> !"positive".equals(actionType) && !"negative".equals(actionType);
                    };
                })
                .count();

        return wordAlignments.isEmpty() ? 1.0 :
                (double) matchingActions / wordAlignments.size();
    }

    public Map<String, Object> calculateSemanticSimilarity(
            SentenceAnalysis sentence1,
            SentenceAnalysis sentence2) {

        double keywordOverlap = calculateKeywordOverlap(sentence1, sentence2);
        double entityOverlap = calculateEntityOverlap(sentence1, sentence2);
        double sentimentMatch = calculateSentimentMatch(sentence1, sentence2);
        double typeMatch = sentence1.getType() == sentence2.getType() ? 1.0 : 0.0;
        double lengthSimilarity = calculateLengthSimilarity(sentence1, sentence2);
        double complexitySimilarity = calculateComplexitySimilarity(sentence1, sentence2);

        // 加权计算相似度
        double similarity = keywordOverlap * 0.3 +
                entityOverlap * 0.25 +
                sentimentMatch * 0.15 +
                typeMatch * 0.1 +
                lengthSimilarity * 0.1 +
                complexitySimilarity * 0.1;

        Map<String, Object> result = new HashMap<>();
        result.put("similarity", similarity);
        result.put("keywordOverlap", keywordOverlap);
        result.put("entityOverlap", entityOverlap);
        result.put("sentimentMatch", sentimentMatch);
        result.put("typeMatch", typeMatch);
        result.put("lengthSimilarity", lengthSimilarity);
        result.put("complexitySimilarity", complexitySimilarity);

        return result;
    }

    private double calculateLengthSimilarity(SentenceAnalysis sentence1, SentenceAnalysis sentence2) {
        int length1 = sentence1.getWords().size();
        int length2 = sentence2.getWords().size();
        int minLength = Math.min(length1, length2);
        int maxLength = Math.max(length1, length2);
        return maxLength > 0 ? (double) minLength / maxLength : 1.0;
    }

    private double calculateComplexitySimilarity(SentenceAnalysis sentence1, SentenceAnalysis sentence2) {
        double complexity1 = sentence1.getComplexity();
        double complexity2 = sentence2.getComplexity();
        double minComplexity = Math.min(complexity1, complexity2);
        double maxComplexity = Math.max(complexity1, complexity2);
        return maxComplexity > 0 ? minComplexity / maxComplexity : 1.0;
    }

    private double calculateKeywordOverlap(
            SentenceAnalysis sentence1,
            SentenceAnalysis sentence2) {

        if (sentence1.getKeywords().isEmpty() || sentence2.getKeywords().isEmpty()) {
            return 0.0;
        }

        Set<String> set1 = new HashSet<>(sentence1.getKeywords());
        Set<String> set2 = new HashSet<>(sentence2.getKeywords());

        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);

        return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
    }

    private double calculateEntityOverlap(
            SentenceAnalysis sentence1,
            SentenceAnalysis sentence2) {

        if (sentence1.getEntities().isEmpty() || sentence2.getEntities().isEmpty()) {
            return 0.0;
        }

        Set<String> set1 = new HashSet<>(sentence1.getEntities());
        Set<String> set2 = new HashSet<>(sentence2.getEntities());

        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);

        return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
    }

    private double calculateSentimentMatch(
            SentenceAnalysis sentence1,
            SentenceAnalysis sentence2) {

        return sentence1.getSentiment() == sentence2.getSentiment() ? 1.0 : 0.0;
    }

    public List<Map<String, Object>> optimizeAlignment(
            List<TextAnimationResponse.SentenceAlignment> alignments) {

        logger.info("开始优化对齐结果，句子数量: {}", alignments.size());

        List<Map<String, Object>> optimizations = new ArrayList<>();

        for (int i = 0; i < alignments.size(); i++) {
            TextAnimationResponse.SentenceAlignment alignment = alignments.get(i);
            Map<String, Object> optimization = new HashMap<>();

            double wordCount = alignment.getWords().size();
            double duration = alignment.getEndTime() - alignment.getStartTime();
            double wordsPerSecond = wordCount / duration;
            
            // 详细的优化分析
            optimization.put("sentenceIndex", i);
            optimization.put("wordsPerSecond", wordsPerSecond);
            optimization.put("wordCount", wordCount);
            optimization.put("duration", duration);
            optimization.put("confidence", alignment.getConfidence());
            
            // 语速分析
            if (wordsPerSecond > 5.0) {
                optimization.put("recommendation", "slow_down");
                optimization.put("reason", "Words per second too high");
                optimization.put("suggestedDuration", duration * 1.2);
            } else if (wordsPerSecond < 1.0) {
                optimization.put("recommendation", "speed_up");
                optimization.put("reason", "Words per second too low");
                optimization.put("suggestedDuration", duration * 0.8);
            } else {
                optimization.put("recommendation", "optimal");
                optimization.put("reason", "Optimal pacing");
                optimization.put("suggestedDuration", duration);
            }
            
            // 动作多样性分析
            double actionDiversity = calculateActionDiversity(alignment.getWords());
            optimization.put("actionDiversity", actionDiversity);
            if (actionDiversity < 0.3) {
                optimization.put("actionRecommendation", "increase_action_diversity");
            } else {
                optimization.put("actionRecommendation", "optimal");
            }
            
            // 时间分配分析
            double timeDistribution = calculateTimeDistributionQuality(alignment.getWords());
            optimization.put("timeDistributionQuality", timeDistribution);
            if (timeDistribution < 0.7) {
                optimization.put("timeRecommendation", "balance_time_distribution");
            } else {
                optimization.put("timeRecommendation", "optimal");
            }
            
            optimizations.add(optimization);
        }

        logger.info("对齐优化完成");
        return optimizations;
    }
}
