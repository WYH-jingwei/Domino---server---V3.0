package com.domino.modules.quiz;

import com.domino.mapper.QuizMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class QuizService {

    private static final Logger logger = LoggerFactory.getLogger(QuizService.class);
    
    private final QuizMapper quizMapper;
    private final Random random = new Random();

    public QuizService(QuizMapper quizMapper) {
        this.quizMapper = quizMapper;
    }

    public List<Map<String, Object>> getQuizQuestions(int count, int difficulty) {
        ensureQuestionsExist();
        
        int safeCount = Math.max(1, Math.min(count, 20));
        int safeDifficulty = Math.max(1, Math.min(difficulty, 3));
        
        if (difficulty > 0) {
            return quizMapper.findByDifficulty(safeDifficulty, safeCount);
        }
        return quizMapper.findRandom(safeCount);
    }

    @Transactional
    public Map<String, Object> submitAnswer(Long userId, Long questionId, String userAnswer) {
        logger.info("提交答案: userId={}, questionId={}, userAnswer={}", userId, questionId, userAnswer);
        
        Map<String, Object> question = findQuestionById(questionId);
        if (question == null) {
            logger.warn("题目不存在: questionId={}", questionId);
            return createResult(false, 0, "题目不存在");
        }

        String correctAnswer = (String) question.get("correctAnswer");
        logger.info("正确答案: correctAnswer={}", correctAnswer);
        
        if (correctAnswer == null || correctAnswer.isEmpty()) {
            logger.error("题目的正确答案为空: questionId={}", questionId);
            return createResult(false, 0, "题目数据错误：正确答案为空");
        }
        
        // 安全比较答案
        boolean isCorrect = false;
        try {
            isCorrect = userAnswer != null && 
                       !userAnswer.trim().isEmpty() &&
                       userAnswer.trim().equalsIgnoreCase(correctAnswer.trim());
        } catch (Exception e) {
            logger.warn("比较答案时出错: {}", e.getMessage());
        }
        
        int pointsReward = 10; // 默认积分
        try {
            Number pointsNum = (Number) question.get("pointsReward");
            if (pointsNum != null) {
                pointsReward = pointsNum.intValue();
            }
        } catch (Exception e) {
            logger.warn("获取积分奖励时出错: {}", e.getMessage());
        }
        
        int pointsEarned = isCorrect ? pointsReward : 0;

        try {
            quizMapper.insertAttempt(userId, questionId, userAnswer, isCorrect, pointsEarned);
        } catch (Exception e) {
            logger.error("插入答题记录失败", e);
        }

        String message = isCorrect ? "回答正确！🎉" : "回答错误，正确答案是：" + correctAnswer;
        logger.info("答题结果: isCorrect={}, pointsEarned={}", isCorrect, pointsEarned);
        
        return createResult(isCorrect, pointsEarned, message);
    }

    public Map<String, Object> getUserStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalAttempts", quizMapper.countTotalAttempts(userId));
        stats.put("correctAnswers", quizMapper.countCorrectAnswers(userId));
        stats.put("totalPoints", quizMapper.getTotalQuizPoints(userId));
        stats.put("recentAttempts", quizMapper.getRecentAttempts(userId, 10));

        Integer total = stats.get("totalAttempts") != null ? (Integer) stats.get("totalAttempts") : 0;
        Integer correct = stats.get("correctAnswers") != null ? (Integer) stats.get("correctAnswers") : 0;
        double accuracy = total > 0 ? (double) correct / total * 100 : 0;
        stats.put("accuracy", Math.round(accuracy * 100.0) / 100.0);

        return stats;
    }

    @Transactional
    public void ensureQuestionsExist() {
        try {
            int currentCount = quizMapper.countQuestions();
            logger.info("当前闯关题目数量: {}", currentCount);
            
            if (currentCount < 30) {
                logger.info("闯关题目不足，开始从音标缓存生成题目...");
                generateQuestionsFromCache();
                int newCount = quizMapper.countQuestions();
                logger.info("题目生成完成，当前题目数量: {}", newCount);
            }
        } catch (Exception e) {
            logger.error("检查/生成闯关题目失败", e);
        }
    }

    @Transactional
    public void generateQuestionsFromCache() {
        List<Map<String, Object>> words = quizMapper.getRandomWordsForQuiz(100);
        logger.info("从音标缓存获取到 {} 个单词用于生成题目", words.size());
        
        List<String> questionTypes = Arrays.asList("phonetic_select", "word_select", "pronunciation_match");
        Set<Integer> usedWordIndices = new HashSet<>();
        int generated = 0;
        
        for (Map<String, Object> wordData : words) {
            if (generated >= 50) break; // 最多生成50道题
            
            String word = (String) wordData.get("word");
            String ukPhonetic = (String) wordData.get("ukPhonetic");
            String usPhonetic = (String) wordData.get("usPhonetic");
            
            if (word == null || ukPhonetic == null || usPhonetic == null) continue;
            if (word.length() > 20) continue; // 单词太长不适合做题目
            
            // 验证音标是否标准（必须以 / 开头且包含字母）
            if (!isValidPhonetic(ukPhonetic) || !isValidPhonetic(usPhonetic)) {
                logger.debug("跳过异常音标: {} - UK: {}, US: {}", word, ukPhonetic, usPhonetic);
                continue;
            }
            
            // 随机选择题目类型和难度
            String questionType = questionTypes.get(random.nextInt(questionTypes.size()));
            int difficulty = random.nextInt(3) + 1; // 1-3
            
            // 生成选项
            String[] options = generateOptions(word, ukPhonetic, usPhonetic, questionType, words);
            
            QuizQuestion question = new QuizQuestion();
            question.setQuestionType(questionType);
            question.setWord(word);
            question.setUkPhonetic(ukPhonetic);
            question.setUsPhonetic(usPhonetic);
            
            switch (questionType) {
                case "phonetic_select":
                    // 显示单词，选择正确的音标
                    question.setCorrectAnswer(ukPhonetic);
                    break;
                case "word_select":
                    // 显示音标，选择正确的单词
                    question.setCorrectAnswer(word);
                    break;
                case "pronunciation_match":
                    // 只显示音标，听音选词（正确答案是单词）
                    question.setCorrectAnswer(word);
                    break;
                default:
                    question.setCorrectAnswer(word);
            }
            
            question.setOptionA(options[0]);
            question.setOptionB(options[1]);
            question.setOptionC(options.length > 2 ? options[2] : null);
            question.setOptionD(options.length > 3 ? options[3] : null);
            question.setDifficulty(difficulty);
            question.setPointsReward(difficulty * 10); // 难度越高积分越多
            
            try {
                quizMapper.insertQuestion(question);
                generated++;
            } catch (Exception e) {
                logger.warn("插入题目失败: {} - {}", word, e.getMessage());
            }
        }
        
        logger.info("成功生成 {} 道闯关题目", generated);
    }
    
    private String[] generateOptions(String word, String ukPhonetic, String usPhonetic, 
                                     String questionType, List<Map<String, Object>> allWords) {
        List<String> options = new ArrayList<>();
        String correctAnswer;
        
        switch (questionType) {
            case "phonetic_select":
                correctAnswer = ukPhonetic;
                options.add(correctAnswer);
                // 添加其他音标作为干扰项
                for (Map<String, Object> w : allWords) {
                    if (options.size() >= 4) break;
                    String otherPhonetic = (String) w.get("ukPhonetic");
                    if (otherPhonetic != null && !otherPhonetic.equals(correctAnswer)) {
                        options.add(otherPhonetic);
                    }
                }
                break;
                
            case "word_select":
            case "pronunciation_match":
                correctAnswer = word;
                options.add(correctAnswer);
                // 添加其他单词作为干扰项
                for (Map<String, Object> w : allWords) {
                    if (options.size() >= 4) break;
                    String otherWord = (String) w.get("word");
                    if (otherWord != null && !otherWord.equals(word) && otherWord.length() <= 15) {
                        options.add(otherWord);
                    }
                }
                break;
                
            default:
                options.add(word);
        }
        
        // 如果选项不够，补充一些固定选项
        while (options.size() < 4) {
            String fallback = getRandomFallback(optionType);
            if (!options.contains(fallback)) {
                options.add(fallback);
            }
        }
        
        // 打乱选项顺序
        Collections.shuffle(options);
        return options.toArray(new String[0]);
    }
    
    private String optionType = "";
    
    private String getRandomFallback(String type) {
        String[][] fallbacks = {
            {"/həˈləʊ/", "/ˈwɜːld/", "/ˈbʌtər/", "/ˈæpl/", "/ˈbænənə/"},
            {"hello", "world", "apple", "banana", "computer"},
            {"cat", "dog", "bird", "fish", "tree"}
        };
        int idx = random.nextInt(fallbacks.length);
        return fallbacks[idx][random.nextInt(fallbacks[idx].length)];
    }
    
    /**
     * 验证音标是否标准
     * 标准音标应该：以 / 开头，包含字母或音标符号，长度在 3-50 之间
     */
    private boolean isValidPhonetic(String phonetic) {
        if (phonetic == null || phonetic.isEmpty()) return false;
        if (phonetic.length() < 3 || phonetic.length() > 50) return false;
        
        // 必须以 / 开头（支持 IPA 音标格式）
        if (!phonetic.startsWith("/") && !phonetic.startsWith("[")) {
            return false;
        }
        
        // 必须包含至少一个字母或标准音标符号
        String validChars = "a-zA-Zəɛɪʊʌɒɔæɜɪŋθðʃʒːˈˌ-·. ";
        if (!phonetic.matches(".*[" + validChars + "].*")) {
            return false;
        }
        
        // 排除明显异常的音标（如纯数字、特殊字符等）
        if (phonetic.matches(".*[0-9]{3,}.*")) {
            return false;
        }
        
        return true;
    }

    private Map<String, Object> findQuestionById(Long id) {
        // 优先使用精确查询
        try {
            Map<String, Object> question = quizMapper.findQuestionById(id);
            if (question != null && !question.isEmpty()) {
                return question;
            }
        } catch (Exception e) {
            logger.warn("精确查找题目失败: {}，尝试随机查找", e.getMessage());
        }
        
        // 降级：使用随机查询（兼容性）
        logger.warn("题目ID: {} 未找到，使用随机查找", id);
        List<Map<String, Object>> questions = quizMapper.findRandom(50);
        for (Map<String, Object> q : questions) {
            if (((Number) q.get("id")).longValue() == id.longValue()) return q;
        }
        
        return null;
    }

    private Map<String, Object> createResult(boolean correct, int points, String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("correct", correct);
        result.put("pointsEarned", points);
        result.put("message", message);
        return result;
    }
}
