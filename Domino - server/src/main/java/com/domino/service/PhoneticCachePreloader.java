package com.domino.service;

import com.domino.entity.PhoneticCache;
import com.domino.mapper.PhoneticCacheMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 音标缓存预加载服务
 * 系统启动时预加载常用单词的音标到缓存数据库
 */
@Component
public class PhoneticCachePreloader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(PhoneticCachePreloader.class);

    @Autowired
    private PhoneticCacheMapper phoneticCacheMapper;

    @Autowired
    private PhoneticQueryService phoneticQueryService;

    private static final List<String> COMMON_WORDS = Arrays.asList(
            "the", "be", "to", "of", "and", "a", "in", "that", "have", "I",
            "it", "for", "not", "on", "with", "he", "as", "you", "do", "at",
            "this", "but", "his", "by", "from", "they", "we", "say", "her", "she",
            "or", "an", "will", "my", "one", "all", "would", "there", "their", "what",
            "so", "up", "out", "if", "about", "who", "get", "which", "go", "me",
            "when", "make", "can", "like", "time", "no", "just", "him", "know", "take",
            "people", "into", "year", "your", "good", "some", "could", "them", "see", "other",
            "than", "then", "now", "look", "only", "come", "its", "over", "think", "also",
            "back", "after", "use", "two", "how", "our", "work", "first", "well", "way",
            "even", "new", "want", "because", "any", "these", "give", "day", "most", "us",
            "is", "was", "are", "been", "has", "had", "were", "said", "did", "made",
            "hello", "goodbye", "please", "thank", "yes", "no", "maybe", "sorry", "excuse", "welcome",
            "morning", "afternoon", "evening", "night", "today", "tomorrow", "yesterday", "week", "month", "year",
            "school", "book", "read", "write", "learn", "study", "teacher", "student", "class", "lesson",
            "family", "mother", "father", "sister", "brother", "friend", "love", "happy", "sad", "angry",
            "house", "home", "room", "kitchen", "bedroom", "bathroom", "garden", "door", "window", "floor",
            "food", "eat", "drink", "water", "milk", "bread", "fruit", "vegetable", "meat", "fish",
            "animal", "dog", "cat", "bird", "horse", "cow", "pig", "sheep", "chicken", "duck",
            "color", "red", "blue", "green", "yellow", "orange", "purple", "pink", "black", "white",
            "number", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten",
            "weather", "sun", "rain", "snow", "wind", "cloud", "hot", "cold", "warm", "cool",
            "body", "head", "hand", "foot", "eye", "ear", "nose", "mouth", "arm", "leg",
            "clothes", "shirt", "pants", "dress", "shoe", "hat", "coat", "sock", "glove", "scarf",
            "transport", "car", "bus", "train", "plane", "bike", "boat", "ship", "truck", "taxi",
            "nature", "tree", "flower", "grass", "mountain", "river", "sea", "ocean", "beach", "forest",
            "sport", "football", "basketball", "tennis", "swim", "run", "jump", "walk", "dance", "sing",
            "music", "song", "play", "game", "toy", "ball", "doll", "puzzle", "card", "board",
            "computer", "phone", "television", "radio", "camera", "watch", "clock", "lamp", "table", "chair"
    );

    @Override
    public void run(String... args) throws Exception {
        logger.info("开始预加载常用单词音标到缓存...");

        int cachedCount = 0;
        int skippedCount = 0;
        int failedCount = 0;

        for (String word : COMMON_WORDS) {
            try {
                // 检查是否已缓存
                PhoneticCache existing = phoneticCacheMapper.findByWord(word);
                if (existing != null) {
                    skippedCount++;
                    continue;
                }

                // 查询音标（会自动保存到缓存）
                phoneticQueryService.querySinglePhonetic(null, word);
                cachedCount++;

                // 每处理10个单词输出一次进度
                if (cachedCount % 10 == 0) {
                    logger.info("已预加载 {} 个常用单词...", cachedCount);
                }

                // 避免API限流，添加短暂延迟
                Thread.sleep(50);

            } catch (Exception e) {
                failedCount++;
                logger.warn("预加载单词失败: {}", word, e);
            }
        }

        logger.info("常用单词音标预加载完成 - 成功: {}, 跳过: {}, 失败: {}", 
            cachedCount, skippedCount, failedCount);
    }
}
