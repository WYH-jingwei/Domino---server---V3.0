package com.domino.service;

import com.domino.config.RabbitMQConfig;
import com.domino.entity.PhoneticCache;
import com.domino.entity.PhoneticResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class EnhancedPhoneticQueryService {

    @Autowired
    private PhoneticQueryService phoneticQueryService;

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired(required = false)
    private RabbitTemplate rabbitTemplate;

    @Value("${business.phonetic.cache-expire:86400}")
    private int cacheExpireSeconds;

    private final ExecutorService optimizedExecutor;
    private final ConcurrentHashMap<String, CompletableFuture<PhoneticResult>> pendingQueries = new ConcurrentHashMap<>();

    public EnhancedPhoneticQueryService() {
        int corePoolSize = Runtime.getRuntime().availableProcessors() * 4;
        int maxPoolSize = corePoolSize * 2;
        this.optimizedExecutor = new ThreadPoolExecutor(
                corePoolSize,
                maxPoolSize,
                60L, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(2000),
                new ThreadPoolExecutor.CallerRunsPolicy()
        );
        log.info("增强版音标查询线程池初始化 - 核心线程数: {}, 最大线程数: {}", corePoolSize, maxPoolSize);
    }

    @PostConstruct
    public void init() {
        log.info("增强版音标查询服务初始化完成");
    }

    /**
     * 优化的批量查询 - 使用请求合并和去重
     */
    public Long optimizedBatchQuery(Long userId, String text) {
        long startTime = System.currentTimeMillis();
        
        List<String> entries = phoneticQueryService.parseBatchEntries(text);
        
        log.info("开始优化的批量查询 - 用户ID: {}, 词条数量: {}", userId, entries.size());
        
        // 使用优化的并行查询
        List<PhoneticResult> results = parallelQueryWithDeduplication(entries);
        
        long duration = System.currentTimeMillis() - startTime;
        log.info("优化的批量查询完成 - 耗时: {}ms, 结果数量: {}", duration, results.size());
        
        return phoneticQueryService.batchQueryWithEntries(userId, text, entries);
    }

    /**
     * 带去重和缓存的并行查询
     */
    public List<PhoneticResult> parallelQueryWithDeduplication(List<String> words) {
        if (words == null || words.isEmpty()) {
            return Collections.emptyList();
        }

        // 第一步：从Redis缓存批量获取（如果可用）
        Map<String, PhoneticResult> cachedResults = batchGetFromRedisCache(words);
        
        // 第二步：找出未命中的单词
        List<String> missedWords = words.stream()
                .filter(w -> !cachedResults.containsKey(w.toLowerCase()))
                .distinct()
                .collect(Collectors.toList());

        // 第三步：并行查询未命中的单词
        List<PhoneticResult> queriedResults = new ArrayList<>();
        if (!missedWords.isEmpty()) {
            queriedResults = queryMissedWordsInParallel(missedWords);
            
            // 异步写入Redis缓存
            asyncCacheToRedis(queriedResults);
        }

        // 第四步：合并结果（保持原始顺序）
        Map<String, PhoneticResult> allResults = new LinkedHashMap<>();
        cachedResults.forEach(allResults::put);
        queriedResults.forEach(r -> allResults.put(r.getWord().toLowerCase(), r));

        // 按原始顺序返回
        return words.stream()
                .map(w -> allResults.get(w.toLowerCase()))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 从Redis批量获取缓存
     */
    private Map<String, PhoneticResult> batchGetFromRedisCache(List<String> words) {
        Map<String, PhoneticResult> results = new HashMap<>();
        
        if (redisTemplate == null) {
            return results;
        }

        try {
            List<String> keys = words.stream()
                    .map(w -> "phonetic:" + w.toLowerCase())
                    .collect(Collectors.toList());

            List<Object> cachedObjects = redisTemplate.opsForValue().multiGet(keys);
            
            if (cachedObjects != null) {
                for (int i = 0; i < keys.size(); i++) {
                    Object obj = cachedObjects.get(i);
                    if (obj instanceof PhoneticResult) {
                        String word = words.get(i).toLowerCase();
                        results.put(word, (PhoneticResult) obj);
                    }
                }
            }
            
            log.debug("Redis缓存命中: {}/{}", results.size(), words.size());
        } catch (Exception e) {
            log.warn("Redis批量获取失败，降级到数据库缓存", e);
        }
        
        return results;
    }

    /**
     * 并行查询未命中的单词
     */
    private List<PhoneticResult> queryMissedWordsInParallel(List<String> words) {
        // 使用请求合并：检查是否有相同单词正在查询中
        List<CompletableFuture<PhoneticResult>> futures = words.stream()
                .map(word -> {
                    String key = word.toLowerCase();
                    
                    // 如果已有正在进行的查询，复用该Future
                    CompletableFuture<PhoneticResult> existing = pendingQueries.get(key);
                    if (existing != null) {
                        return existing;
                    }
                    
                    // 创建新的查询任务
                    CompletableFuture<PhoneticResult> future = CompletableFuture.supplyAsync(
                            () -> {
                                try {
                                    return phoneticQueryService.querySinglePhonetic(null, word);
                                } finally {
                                    pendingQueries.remove(key);
                                }
                            },
                            optimizedExecutor
                    );
                    
                    pendingQueries.put(key, future);
                    return future;
                })
                .collect(Collectors.toList());

        // 等待所有查询完成
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        return futures.stream()
                .map(CompletableFuture::join)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 异步写入Redis缓存
     */
    @Async("phoneticQueryExecutor")
    public void asyncCacheToRedis(List<PhoneticResult> results) {
        if (redisTemplate == null || results == null || results.isEmpty()) {
            return;
        }

        try {
            Map<String, PhoneticResult> cacheMap = results.stream()
                    .filter(r -> !r.getHasError())
                    .collect(Collectors.toMap(
                            r -> "phonetic:" + r.getWord().toLowerCase(),
                            r -> r,
                            (v1, v2) -> v1
                    ));

            if (!cacheMap.isEmpty()) {
                redisTemplate.opsForValue().multiSet(cacheMap);
                
                // 设置过期时间
                cacheMap.keySet().forEach(key -> 
                        redisTemplate.expire(key, Duration.ofSeconds(cacheExpireSeconds))
                );
                
                log.debug("异步写入Redis缓存完成，数量: {}", cacheMap.size());
            }
        } catch (Exception e) {
            log.warn("异步写入Redis缓存失败", e);
        }
    }

    /**
     * 智能缓存预热 - 预加载高频词汇
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void smartCachePreload() {
        log.info("开始智能缓存预热...");
        
        try {
            // 预加载常用词汇列表
            List<String> commonWords = Arrays.asList(
                    "hello", "world", "apple", "banana", "computer",
                    "language", "learning", "english", "chinese", "student"
            );

            List<PhoneticResult> preloadedResults = commonWords.stream()
                    .parallel()
                    .map(word -> {
                        try {
                            return phoneticQueryService.querySinglePhonetic(null, word);
                        } catch (Exception e) {
                            log.warn("预加载单词失败: {}", word, e);
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            // 写入缓存
            asyncCacheToRedis(preloadedResults);

            log.info("智能缓存预热完成，预加载词汇数量: {}", preloadedResults.size());
        } catch (Exception e) {
            log.error("智能缓存预热失败", e);
        }
    }

    /**
     * 清理过期缓存
     */
    @Scheduled(cron = "0 0 3 * * ?")
    @CacheEvict(value = {"phoneticCache", "user", "query"}, allEntries = true)
    public void cleanupExpiredCache() {
        log.info("执行缓存清理任务");
    }

    /**
     * 获取缓存命中率统计
     */
    public Map<String, Object> getCacheStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("pendingQueries", pendingQueries.size());
        stats.put("activeThreads", ((ThreadPoolExecutor) optimizedExecutor).getActiveCount());
        stats.put("queueSize", ((ThreadPoolExecutor) optimizedExecutor).getQueue().size());
        
        return stats;
    }

    /**
     * 发送异步查询消息到RabbitMQ
     */
    public void sendAsyncQueryMessage(Long userId, String text) {
        if (rabbitTemplate == null) {
            log.warn("RabbitTemplate未配置，无法发送异步消息");
            return;
        }

        try {
            Map<String, Object> message = new HashMap<>();
            message.put("userId", userId);
            message.put("text", text);
            message.put("timestamp", System.currentTimeMillis());

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.PHONETIC_QUERY_EXCHANGE,
                    RabbitMQConfig.PHONETIC_QUERY_ROUTING_KEY,
                    message
            );

            log.info("发送异步查询消息到RabbitMQ - 用户ID: {}", userId);
        } catch (Exception e) {
            log.error("发送异步查询消息失败", e);
        }
    }
}