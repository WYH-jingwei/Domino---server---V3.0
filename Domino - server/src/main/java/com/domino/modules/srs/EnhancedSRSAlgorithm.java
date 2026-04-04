package com.domino.modules.srs;

import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 增强版SRS（间隔重复系统）算法实现
 * 基于SM-2算法优化，支持个性化学习路径
 */
@Component
public class EnhancedSRSAlgorithm {

    private static final Logger log = LoggerFactory.getLogger(EnhancedSRSAlgorithm.class);

    private static final double MIN_EASINESS_FACTOR = 1.3;
    private static final double MAX_EASINESS_FACTOR = 2.5;
    private static final double DEFAULT_EASINESS_FACTOR = 2.5;

    // 用户学习数据缓存
    private final Map<Long, UserLearningProfile> userProfiles = new ConcurrentHashMap<>();

    /**
     * SRS复习项数据
     */
    @Data
    public static class SRSCard {
        private Long id;
        private Long userId;
        private String word;
        private int intervalIndex;
        private LocalDate nextReviewDate;
        private double easinessFactor = DEFAULT_EASINESS_FACTOR;
        private int repetitionCount = 0;
        private LocalDate lastReviewDate;
        private int consecutiveCorrectCount = 0;
        private double difficultyRating = 0.0;
        private long totalReviewTimeMs = 0;
        private Map<String, Object> metadata = new HashMap<>();

        public void updateAfterReview(int quality, long reviewTimeMs) {
            this.lastReviewDate = LocalDate.now();
            this.totalReviewTimeMs += reviewTimeMs;
            this.repetitionCount++;

            if (quality >= 3) {
                this.consecutiveCorrectCount++;
                if (this.repetitionCount == 1) {
                    this.intervalIndex = 1;
                } else if (this.repetitionCount == 2) {
                    this.intervalIndex = 6;
                } else {
                    this.intervalIndex = (int) Math.round(this.intervalIndex * this.easinessFactor);
                }
            } else {
                this.consecutiveCorrectCount = 0;
                this.repetitionCount = 0;
                this.intervalIndex = 1;
            }

            // 更新难度因子
            this.easinessFactor = new EnhancedSRSAlgorithm().calculateNewEasinessFactor(this.easinessFactor, quality);
            
            // 记录难度评分
            this.difficultyRating = (this.difficultyRating * (this.repetitionCount - 1) + (5 - quality)) / this.repetitionCount;

            // 计算下次复习日期
            this.nextReviewDate = LocalDate.now().plusDays(this.intervalIndex);
        }
    }

    /**
     * 用户学习画像
     */
    @Data
    public static class UserLearningProfile {
        private Long userId;
        private double globalEasinessFactor = DEFAULT_EASINESS_FACTOR;
        private int totalCardsLearned = 0;
        private int averageRetentionRate = 80;
        private Map<String, Double> weakCategories = new HashMap<>();
        private Set<String> strongAreas = new HashSet<>();
        private int dailyTargetReviews = 20;
        private long totalStudyMinutes = 0;
        private LocalDate lastStudyDate;
        private int streakDays = 0;
        
        public void updateStreak() {
            LocalDate today = LocalDate.now();
            if (lastStudyDate != null && lastStudyDate.equals(today.minusDays(1))) {
                streakDays++;
            } else if (!today.equals(lastStudyDate)) {
                streakDays = 1;
            }
            lastStudyDate = today;
        }
    }

    /**
     * 计算新的难度因子（SM-2核心公式）
     */
    public double calculateNewEasinessFactor(double oldEF, int quality) {
        double newEF = oldEF + (0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02));
        
        // 限制在合理范围内
        if (newEF < MIN_EASINESS_FACTOR) {
            newEF = MIN_EASINESS_FACTOR;
        } else if (newEF > MAX_EASINESS_FACTOR) {
            newEF = MAX_EASINESS_FACTOR;
        }
        
        return newEF;
    }

    /**
     * 计算最优复习间隔
     */
    public int calculateOptimalInterval(SRSCard card) {
        if (card.getRepetitionCount() == 0) {
            return 0; // 今天复习
        } else if (card.getRepetitionCount() == 1) {
            return 1; // 明天复习
        } else if (card.getRepetitionCount() == 2) {
            return 6; // 6天后复习
        } else {
            // 使用SM-2公式计算间隔
            return (int) Math.round(card.getIntervalIndex() * card.getEasinessFactor());
        }
    }

    /**
     * 获取今日待复习卡片列表
     */
    public List<SRSCard> getDueCards(List<SRSCard> allCards, LocalDate date) {
        return allCards.stream()
                .filter(card -> !card.getNextReviewDate().isAfter(date))
                .sorted(Comparator.comparing(SRSCard::getNextReviewDate))
                .collect(Collectors.toList());
    }

    /**
     * 智能调度：根据用户状态和学习目标优化复习顺序
     */
    public List<SRSCard> smartSchedule(List<SRSCard> dueCards, UserLearningProfile profile) {
        if (dueCards.isEmpty()) {
            return Collections.emptyList();
        }

        // 计算每张卡片的优先级分数
        List<ScoredCard> scoredCards = dueCards.stream()
                .map(card -> new ScoredCard(card, calculatePriorityScore(card, profile)))
                .sorted(Comparator.comparingDouble(ScoredCard::getScore).reversed())
                .limit(profile.getDailyTargetReviews())
                .collect(Collectors.toList());

        return scoredCards.stream()
                .map(ScoredCard::getCard)
                .collect(Collectors.toList());
    }

    /**
     * 计算卡片优先级分数
     */
    private double calculatePriorityScore(SRSCard card, UserLearningProfile profile) {
        double score = 100.0;

        // 因子1：逾期天数（逾期越久优先级越高）
        int overdueDays = LocalDate.now().until(card.getNextReviewDate()).getDays();
        score += Math.abs(overdueDays) * 10;

        // 因子2：难度因子（较难的卡片优先）
        score += (MAX_EASINESS_FACTOR - card.getEasinessFactor()) * 20;

        // 因子3：连续错误次数（容易出错的优先）
        score += (5 - card.getConsecutiveCorrectCount()) * 15;

        // 因子4：用户薄弱领域加权
        String category = (String) card.getMetadata().getOrDefault("category", "general");
        if (profile.getWeakCategories().containsKey(category)) {
            score += profile.getWeakCategories().get(category) * 25;
        }

        // 因子5：遗忘曲线紧急度
        if (card.getLastReviewDate() != null) {
            long daysSinceLastReview = card.getLastReviewDate().until(LocalDate.now()).getDays();
            double forgettingCurveUrgency = calculateForgettingProbability(daysSinceLastReview, card);
            score += forgettingCurveUrgency * 30;
        }

        return score;
    }

    /**
     * 计算遗忘概率（基于艾宾浩斯遗忘曲线）
     */
    public double calculateForgettingProbability(double daysSinceLastReview, SRSCard card) {
        // R = e^(-t/S)，其中S是记忆强度
        double memoryStrength = card.getEasinessFactor() * card.getConsecutiveCorrectCount() * 10;
        if (memoryStrength <= 0) memoryStrength = 1;
        
        double retentionRate = Math.exp(-daysSinceLastReview / memoryStrength);
        return 1.0 - retentionRate;
    }

    /**
     * 生成个性化学习路径推荐
     */
    public LearningPathRecommendation generateLearningPath(UserLearningProfile profile, List<SRSCard> allCards) {
        LearningPathRecommendation recommendation = new LearningPathRecommendation();
        
        // 分析学习数据
        Map<String, Integer> categoryStats = new HashMap<>();
        int totalReviews = 0;
        int correctReviews = 0;
        
        for (SRSCard card : allCards) {
            String category = (String) card.getMetadata().getOrDefault("category", "general");
            categoryStats.merge(category, 1, Integer::sum);
            totalReviews += card.getRepetitionCount();
            correctReviews += card.getConsecutiveCorrectCount();
        }

        // 计算整体保持率
        double overallRetention = totalReviews > 0 ? (double) correctReviews / totalReviews * 100 : 0;
        recommendation.setOverallRetentionRate(overallRetention);

        // 识别薄弱领域
        Map<String, Double> weakAreas = new HashMap<>();
        categoryStats.forEach((category, count) -> {
            double avgDifficulty = allCards.stream()
                    .filter(c -> category.equals(c.getMetadata().getOrDefault("category", "general")))
                    .mapToDouble(c -> c.getDifficultyRating())
                    .average()
                    .orElse(0);
            
            if (avgDifficulty > 3.0) {
                weakAreas.put(category, avgDifficulty);
            }
        });
        recommendation.setRecommendedFocusAreas(weakAreas);

        // 推荐每日学习量
        int dueToday = (int) allCards.stream()
                .filter(card -> !card.getNextReviewDate().isAfter(LocalDate.now()))
                .count();
        
        recommendation.setRecommendedDailyReviews(Math.min(dueToday, profile.getDailyTargetReviews()));
        recommendation.setEstimatedStudyTimeMinutes(dueToday * 2); // 假设每张卡2分钟

        return recommendation;
    }

    @Data
    public static class ScoredCard {
        private final SRSCard card;
        private final double score;
    }

    @Data
    public static class LearningPathRecommendation {
        private double overallRetentionRate;
        private Map<String, Double> recommendedFocusAreas;
        private int recommendedDailyReviews;
        private int estimatedStudyTimeMinutes;
        private List<String> tips = new ArrayList<>();

        public void addTip(String tip) {
            this.tips.add(tip);
        }
    }

    /**
     * 获取或创建用户学习画像
     */
    public UserLearningProfile getOrCreateProfile(Long userId) {
        return userProfiles.computeIfAbsent(userId, k -> {
            UserLearningProfile profile = new UserLearningProfile();
            profile.setUserId(k);
            return profile;
        });
    }

    /**
     * 更新用户学习画像
     */
    public void updateUserProfile(Long userId, SRSCard reviewedCard) {
        UserLearningProfile profile = getOrCreateProfile(userId);
        profile.updateStreak();
        profile.setTotalCardsLearned(profile.getTotalCardsLearned() + 1);
        
        // 更新薄弱领域统计
        String category = (String) reviewedCard.getMetadata().getOrDefault("category", "general");
        double currentDifficulty = profile.getWeakCategories().getOrDefault(category, 0.0);
        double newDifficulty = (currentDifficulty * (profile.getTotalCardsLearned() - 1) + reviewedCard.getDifficultyRating()) 
                              / profile.getTotalCardsLearned();
        profile.getWeakCategories().put(category, newDifficulty);
    }

    /**
     * 获取学习统计数据
     */
    public Map<String, Object> getLearningStatistics(Long userId) {
        UserLearningProfile profile = userProfiles.get(userId);
        Map<String, Object> stats = new HashMap<>();
        
        if (profile != null) {
            stats.put("totalCardsLearned", profile.getTotalCardsLearned());
            stats.put("averageRetentionRate", profile.getAverageRetentionRate());
            stats.put("streakDays", profile.getStreakDays());
            stats.put("totalStudyMinutes", profile.getTotalStudyMinutes());
            stats.put("dailyTargetReviews", profile.getDailyTargetReviews());
            stats.put("weakCategories", profile.getWeakCategories());
            stats.put("strongAreas", profile.getStrongAreas());
        }
        
        return stats;
    }
}