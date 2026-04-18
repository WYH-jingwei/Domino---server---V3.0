package com.domino.service;

import com.domino.entity.PhoneticCache;
import com.domino.entity.PhoneticResult;
import com.domino.entity.QueryHistory;
import com.domino.mapper.PhoneticCacheMapper;
import com.domino.mapper.PhoneticMapper;
import com.domino.mapper.QueryHistoryMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 音标查询服务类
 * 处理音标查询相关的业务逻辑
 */
@Service
public class PhoneticQueryService {

    /** 手册 Must-1：批量提交上限 */
    public static final int MAX_BATCH_ENTRIES = 200;

    private static final Logger logger = LoggerFactory.getLogger(PhoneticQueryService.class);
    
    @Autowired
    private WebClient webClient;
    
    @Value("${business.phonetic.api-timeout:5000}")
    private int apiTimeout;
    
    @Value("${business.phonetic.parallel-count:5}")
    private int parallelCount;
    
    @Value("${business.phonetic.cache-expire:3600}")
    private int cacheExpire;
    
    @Autowired
    private QueryHistoryMapper queryHistoryMapper;
    
    @Autowired
    private PhoneticMapper phoneticMapper;

    @Autowired
    private PhoneticCacheMapper phoneticCacheMapper;

    private final ExecutorService phoneticQueryExecutor;

    // Snowflake ID Generator
    private final com.domino.util.SnowflakeIdWorker idWorker = new com.domino.util.SnowflakeIdWorker(1, 1);
    
    private Map<String, String> localDictionary = new ConcurrentHashMap<>();
    private Map<String, Map<String, String>> commonPhonetics = new ConcurrentHashMap<>();

    public PhoneticQueryService() {
        int corePoolSize = Runtime.getRuntime().availableProcessors() * 2;
        int maxPoolSize = corePoolSize * 2;
        this.phoneticQueryExecutor = new ThreadPoolExecutor(
            corePoolSize,
            maxPoolSize,
            60L,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(1000),
            new ThreadPoolExecutor.CallerRunsPolicy()
        );
        logger.info("音标查询线程池初始化完成 - 核心线程数: {}, 最大线程数: {}", corePoolSize, maxPoolSize);
    }
    
    @PostConstruct
    public void init() {
        loadLocalDictionary();
    }
    
    private void loadLocalDictionary() {
        try {
            ClassPathResource resource = new ClassPathResource("data/dictionary_zh.json");
            if (resource.exists()) {
                try (InputStream inputStream = resource.getInputStream()) {
                    ObjectMapper mapper = new ObjectMapper();
                    Map<String, String> dict = mapper.readValue(inputStream, new TypeReference<Map<String, String>>() {});
                    // 转换为小写key，方便查询
                    dict.forEach((k, v) -> localDictionary.put(k.toLowerCase(), v));
                    logger.info("本地中文词典加载完成，共 {} 个词条", localDictionary.size());
                }
            } else {
                logger.warn("本地中文词典文件不存在: data/dictionary_zh.json");
            }
        } catch (Exception e) {
            logger.error("加载本地中文词典失败", e);
        }
    }
    
    /**
     * 解析批量输入：多行时每行可含多个词；单行按空白分词。去空、校验条数上限。
     */
    public List<String> parseBatchEntries(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("查询文本不能为空");
        }
        List<String> entries = new ArrayList<>();
        String t = raw.strip();
        if (t.contains("\n") || t.contains("\r")) {
            for (String line : t.split("\\R")) {
                addWordsFromCleanedSegment(line, entries);
            }
        } else {
            addWordsFromCleanedSegment(t, entries);
        }
        if (entries.isEmpty()) {
            throw new IllegalArgumentException("未解析到有效词条");
        }
        if (entries.size() > MAX_BATCH_ENTRIES) {
            throw new IllegalArgumentException(
                    "批量查询最多 " + MAX_BATCH_ENTRIES + " 条，当前 " + entries.size() + " 条");
        }
        return entries;
    }

    private void addWordsFromCleanedSegment(String segment, List<String> out) {
        String c = cleanText(segment);
        if (c == null || c.isBlank()) {
            return;
        }
        for (String w : c.split("\\s+")) {
            if (w != null && !w.isBlank()) {
                out.add(w);
            }
        }
    }

    /**
     * 批量查询音标
     * @param userId 用户ID（可选）
     * @param text 待查询的文本
     * @return 查询历史记录ID（如果没有用户ID则返回null）
     */
    @Transactional
    public Long batchQuery(Long userId, String text) {
        return batchQueryWithEntries(userId, text, parseBatchEntries(text));
    }

    /**
     * 使用已解析的词条列表执行批量查询（避免重复解析）。
     */
    @Transactional
    public Long batchQueryWithEntries(Long userId, String originalText, List<String> entries) {
        // 记录开始时间
        long startTime = System.currentTimeMillis();

        String cleanedText = String.join(" ", entries);

        logger.info("开始批量查询 - 用户ID: {}, 词条数量: {}", userId, entries.size());
        
        QueryHistory history = null;
        Long queryId = null;
        
        try {
            // 只有当userId不为null时才创建查询历史记录
            if (userId != null) {
                // 创建查询历史记录
                history = new QueryHistory();
                history.setUserId(userId);
                history.setOriginalText(originalText);
                history.setCleanedText(cleanedText);
                history.setQueryCount(entries.size());
                history.setQueryTime(new Date());
                history.setStatus("PROCESSING");
                history.setProcessingTime(0L); // 设置初始值为0，避免null插入失败
                
                // 插入历史记录
                queryHistoryMapper.insert(history);
                queryId = history.getId();
                
                logger.info("创建查询历史记录 - 查询ID: {}, 用户ID: {}", queryId, userId);
            } else {
                // 如果没有用户ID，使用Snowflake ID作为临时查询ID（确保全局唯一且有序）
                queryId = idWorker.nextId();
                logger.info("使用Snowflake生成的临时查询ID: {}", queryId);
            }
            
            // 并行查询：去重拉取，再按提交顺序展开
            List<PhoneticResult> results = parallelQueryPhonetics(queryId, entries);
            
            logger.info("并行查询完成 - 结果数量: {}", results.size());
            
            // 批量插入查询结果（只有当有有效的查询ID时才保存到数据库）
            if (!results.isEmpty() && queryId != null && queryId > 0) {
                phoneticMapper.batchInsert(results);
                logger.info("批量插入查询结果 - 插入数量: {}", results.size());
            }
            
            // 更新历史记录状态（只有当有历史记录时）
            if (history != null) {
                history.setStatus("SUCCESS");
                logger.info("更新查询历史状态为成功 - 查询ID: {}", queryId);
            }
        } catch (Exception e) {
            // 更新历史记录为失败状态（只有当有历史记录时）
            if (history != null) {
                history.setStatus("FAILURE");
                logger.error("更新查询历史状态为失败 - 查询ID: {}, 错误: {}", queryId, e.getMessage());
            }
            logger.error("批量查询失败: {}", e.getMessage(), e);
            throw e;
        } finally {
            // 计算处理时间
            long processingTime = System.currentTimeMillis() - startTime;
            
            // 更新处理时间和状态（只有当有历史记录时）
            if (history != null && queryId != null) {
                history.setProcessingTime(processingTime);
                queryHistoryMapper.updateProcessingTime(queryId, processingTime);
                queryHistoryMapper.updateStatus(queryId, history.getStatus());
                logger.info("更新查询历史处理时间: {}ms - 查询ID: {}", processingTime, queryId);
            }
        }
        
        // 如果没有用户ID，返回null作为查询ID
        return (userId != null) ? queryId : null;
    }
    
    /**
     * 仅执行并行音标查询（不落库），用于未登录用户的即时结果。
     */
    public List<PhoneticResult> queryEntryList(Long queryId, List<String> entries) {
        return parallelQueryPhonetics(queryId, entries);
    }

    private static PhoneticResult copyPhoneticForDisplay(PhoneticResult src, String displayWord) {
        PhoneticResult r = new PhoneticResult();
        r.setQueryId(src.getQueryId());
        r.setWord(displayWord);
        r.setUkPhonetic(src.getUkPhonetic());
        r.setUsPhonetic(src.getUsPhonetic());
        r.setAudioUrl(src.getAudioUrl());
        r.setUkAudio(src.getUkAudio());
        r.setUsAudio(src.getUsAudio());
        r.setEnDefinition(src.getEnDefinition());
        r.setZhDefinition(src.getZhDefinition());
        r.setConfidenceScore(src.getConfidenceScore());
        r.setSource(src.getSource());
        r.setHasError(src.getHasError());
        r.setErrorMessage(src.getErrorMessage());
        return r;
    }

    /**
     * 并行查询多个单词：唯一词只查一次，再按原始提交顺序展开（重复词复用结果）。
     */
    private List<PhoneticResult> parallelQueryPhonetics(Long queryId, List<String> entries) {
        List<String> uniqueOrder = new ArrayList<>();
        Set<String> seenLower = new HashSet<>();
        for (String e : entries) {
            String key = e.toLowerCase(Locale.ROOT);
            if (seenLower.add(key)) {
                uniqueOrder.add(e);
            }
        }

        List<CompletableFuture<PhoneticResult>> futures = uniqueOrder.stream()
                .map(word -> CompletableFuture.supplyAsync(
                        () -> querySinglePhonetic(queryId, word),
                        phoneticQueryExecutor
                ))
                .collect(Collectors.toList());

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        Map<String, PhoneticResult> byLower = new LinkedHashMap<>();
        for (int i = 0; i < uniqueOrder.size(); i++) {
            PhoneticResult res = futures.get(i).join();
            byLower.put(uniqueOrder.get(i).toLowerCase(Locale.ROOT), res);
        }

        List<PhoneticResult> expanded = new ArrayList<>();
        for (String e : entries) {
            PhoneticResult src = byLower.get(e.toLowerCase(Locale.ROOT));
            if (src != null) {
                expanded.add(copyPhoneticForDisplay(src, e));
            }
        }
        return expanded;
    }
    
    /**
     * 查询单个单词的音标
     * @param queryId 查询ID
     * @param word 单词
     * @return 音标结果
     */
    @Cacheable(value = "phoneticCache", key = "#word", unless = "#result.hasError")
    public PhoneticResult querySinglePhonetic(Long queryId, String word) {
        PhoneticResult result = new PhoneticResult();
        result.setQueryId(queryId);
        result.setWord(word);
        
        try {
            logger.info("正在查询单词: {}", word);
            
            // 先从本地缓存数据库查询
            PhoneticCache cached = phoneticCacheMapper.findByWord(word);
            if (cached != null) {
                // 更新访问次数
                phoneticCacheMapper.incrementAccessCount(word, LocalDateTime.now());

                // 使用缓存数据
                result.setUkPhonetic(cached.getUkPhonetic());
                result.setUsPhonetic(cached.getUsPhonetic());
                result.setAudioUrl(cached.getAudioUrl());
                result.setUkAudio(cached.getUkAudio());
                result.setUsAudio(cached.getUsAudio());
                result.setEnDefinition(cached.getEnDefinition());
                
                // 优先使用缓存的中文释义，但如果为空或为默认值，则从本地字典重新生成
                String cachedZhDef = cached.getZhDefinition();
                if (cachedZhDef == null || cachedZhDef.isEmpty() || "暂无中文释义".equals(cachedZhDef)) {
                    String newZhDef = generateZhDefinition(word, cached.getEnDefinition());
                    result.setZhDefinition(newZhDef);
                    
                    // 如果生成了新的中文释义，更新到缓存数据库
                    if (!"暂无中文释义".equals(newZhDef) && (cachedZhDef == null || "暂无中文释义".equals(cachedZhDef))) {
                        try {
                            phoneticCacheMapper.updateZhDefinition(word, newZhDef, LocalDateTime.now());
                            logger.info("已更新单词的中文释义到缓存: {} -> {}", word, newZhDef);
                        } catch (Exception e) {
                            logger.warn("更新缓存中文释义失败: {}", word, e);
                        }
                    }
                } else {
                    result.setZhDefinition(cachedZhDef);
                }
                
                result.setConfidenceScore(cached.getConfidenceScore());
                result.setSource(cached.getSource());
                result.setHasError(false);

                logger.info("单词从缓存查询成功: {} - 英式音标: {}, 美式音标: {}, 中文释义: {}", 
                    word, result.getUkPhonetic(), result.getUsPhonetic(), result.getZhDefinition());
                return result;
            }
            
            // 调用DictionaryAPI.dev获取音标数据
            PhoneticApiResponse apiResponse = getPhoneticDataFromApi(word);
            
            // 填充结果
            if (apiResponse != null) {
                result.setUkPhonetic(apiResponse.getUkPhonetic());
                result.setUsPhonetic(apiResponse.getUsPhonetic());
                result.setAudioUrl(apiResponse.getAudioUrl());
                result.setUkAudio(apiResponse.getUkAudio());
                result.setUsAudio(apiResponse.getUsAudio());
                result.setEnDefinition(apiResponse.getEnDefinition());
                result.setZhDefinition(apiResponse.getZhDefinition());
                result.setConfidenceScore(apiResponse.getConfidenceScore());
                result.setSource(apiResponse.getSource());
                
                // 校验双音标双发音
                validateAudio(word, result);
                
                // 保存到缓存数据库
                PhoneticCache cache = new PhoneticCache();
                cache.setWord(word);
                cache.setUkPhonetic(apiResponse.getUkPhonetic());
                cache.setUsPhonetic(apiResponse.getUsPhonetic());
                cache.setAudioUrl(apiResponse.getAudioUrl());
                cache.setUkAudio(apiResponse.getUkAudio());
                cache.setUsAudio(apiResponse.getUsAudio());
                cache.setEnDefinition(apiResponse.getEnDefinition());
                cache.setZhDefinition(apiResponse.getZhDefinition());
                cache.setConfidenceScore(apiResponse.getConfidenceScore());
                cache.setSource(apiResponse.getSource());
                cache.setCreatedAt(LocalDateTime.now());
                cache.setUpdatedAt(LocalDateTime.now());
                cache.setAccessCount(1);
                
                try {
                    phoneticCacheMapper.insert(cache);
                    logger.info("单词音标已保存到缓存: {}", word);
                } catch (Exception e) {
                    logger.warn("保存缓存失败: {}", word, e);
                }
            } else {
                // 如果API调用失败，使用备用策略
                result.setUkPhonetic(getFallbackUkPhonetic(word));
                result.setUsPhonetic(getFallbackUsPhonetic(word));
                result.setEnDefinition("Definition not available");
                result.setZhDefinition("暂无中文释义");
                result.setConfidenceScore(0.75);
                result.setSource("Internal Dictionary");
            }
            
            result.setHasError(false);
            logger.info("单词查询成功: {} - 英式音标: {}, 美式音标: {}", 
                word, result.getUkPhonetic(), result.getUsPhonetic());
        } catch (Exception e) {
            result.setHasError(true);
            result.setErrorMessage("Query failed: " + e.getMessage());
            logger.error("单词查询失败: {}", word, e);
        }
        
        return result;
    }
    
    private void validateAudio(String word, PhoneticResult result) {
        boolean hasUkPhonetic = result.getUkPhonetic() != null && !result.getUkPhonetic().isEmpty();
        boolean hasUsPhonetic = result.getUsPhonetic() != null && !result.getUsPhonetic().isEmpty();
        boolean hasUkAudio = result.getUkAudio() != null && !result.getUkAudio().isEmpty();
        boolean hasUsAudio = result.getUsAudio() != null && !result.getUsAudio().isEmpty();
        
        if ((hasUkPhonetic && !hasUkAudio) || (hasUsPhonetic && !hasUsAudio)) {
            logger.warn("音标/发音不匹配警告: 单词 '{}' 存在缺失发音的情况. UK(P:{}, A:{}), US(P:{}, A:{})", 
                word, hasUkPhonetic, hasUkAudio, hasUsPhonetic, hasUsAudio);
        }
    }

    /**
     * API 失败时获取备用英式音标：先查缓存，无则返回占位符
     */
    private String getFallbackUkPhonetic(String word) {
        PhoneticCache cache = phoneticCacheMapper.findByWord(word);
        if (cache != null && cache.getUkPhonetic() != null && !cache.getUkPhonetic().isEmpty()) {
            return cache.getUkPhonetic();
        }
        return "";
    }

    /**
     * API 失败时获取备用美式音标：先查缓存，无则返回占位符
     */
    private String getFallbackUsPhonetic(String word) {
        PhoneticCache cache = phoneticCacheMapper.findByWord(word);
        if (cache != null && cache.getUsPhonetic() != null && !cache.getUsPhonetic().isEmpty()) {
            return cache.getUsPhonetic();
        }
        return "";
    }
    
    /**
     * 从API获取音标数据
     * @param word 单词
     * @return API响应数据
     */
    private PhoneticApiResponse getPhoneticDataFromApi(String word) {
        try {
            // 使用DictionaryAPI.dev进行真实API调用
            String apiUrl = "https://api.dictionaryapi.dev/api/v2/entries/en/" + word;
            
            logger.info("调用DictionaryAPI.dev: {}", apiUrl);
            
            // 发起API调用
            List<DictionaryApiResponse> responses = webClient.get()
                    .uri(apiUrl)
                    .retrieve()
                    .bodyToFlux(DictionaryApiResponse.class)
                    .collectList()
                    .block();
            
            // 处理响应
            if (responses != null && !responses.isEmpty()) {
                DictionaryApiResponse response = responses.get(0);
                return parseDictionaryApiResponse(response, word);
            }
            
            logger.warn("DictionaryAPI.dev返回空响应: {}", word);
            return null;
        } catch (org.springframework.web.reactive.function.client.WebClientResponseException e) {
            // 处理 404 Not Found 错误（单词不存在）
            if (e.getStatusCode() == org.springframework.http.HttpStatus.NOT_FOUND) {
                logger.warn("DictionaryAPI.dev中未找到单词: {}", word);
                return null;
            }
            // 其他错误继续抛出
            logger.error("调用DictionaryAPI.dev失败: {}", word, e);
            return null;
        } catch (Exception e) {
            logger.error("调用DictionaryAPI.dev失败: {}", word, e);
            return null;
        }
    }
    
    /**
     * 解析DictionaryAPI.dev响应
     * @param response API响应
     * @param word 单词
     * @return 转换后的PhoneticApiResponse
     */
    private PhoneticApiResponse parseDictionaryApiResponse(DictionaryApiResponse response, String word) {
        PhoneticApiResponse phoneticResponse = new PhoneticApiResponse();
        
        // 提取音标信息
        String ukPhonetic = null;
        String usPhonetic = null;
        String ukAudio = null;
        String usAudio = null;
        String fallbackAudio = null;
        
        if (response.getPhonetics() != null && !response.getPhonetics().isEmpty()) {
            for (Phonetic phonetic : response.getPhonetics()) {
                String text = phonetic.getText();
                String audio = phonetic.getAudio();
                
                // 尝试提取音标文本
                if (text != null && !text.isEmpty()) {
                    if (ukPhonetic == null) ukPhonetic = text;
                    else if (usPhonetic == null) usPhonetic = text;
                }
                
                // 尝试提取并分类音频
                if (audio != null && !audio.isEmpty()) {
                    if (fallbackAudio == null) fallbackAudio = audio;
                    
                    if (audio.contains("-uk") || audio.contains("-gb")) {
                        ukAudio = audio;
                    } else if (audio.contains("-us")) {
                        usAudio = audio;
                    }
                }
            }
        }
        
        // 如果只找到一个音标，同时用于英式和美式
        if (ukPhonetic != null && usPhonetic == null) {
            usPhonetic = ukPhonetic;
        }
        
        // 如果没有区分出UK/US音频，尝试使用fallback
        if (ukAudio == null && fallbackAudio != null) ukAudio = fallbackAudio;
        if (usAudio == null && fallbackAudio != null) usAudio = fallbackAudio;
        
        // 提取英文释义
        String enDefinition = null;
        if (response.getMeanings() != null && !response.getMeanings().isEmpty()) {
            Meaning firstMeaning = response.getMeanings().get(0);
            if (firstMeaning.getDefinitions() != null && !firstMeaning.getDefinitions().isEmpty()) {
                Definition def = firstMeaning.getDefinitions().get(0);
                enDefinition = firstMeaning.getPartOfSpeech() + ". " + def.getDefinition();
            }
        }
        
        // 生成中文释义
        String zhDefinition = generateZhDefinition(word, enDefinition);
        
        phoneticResponse.setUkPhonetic(ukPhonetic);
        phoneticResponse.setUsPhonetic(usPhonetic);
        phoneticResponse.setUkAudio(ukAudio);
        phoneticResponse.setUsAudio(usAudio);
        phoneticResponse.setAudioUrl(fallbackAudio); // 兼容旧字段
        phoneticResponse.setEnDefinition(enDefinition);
        phoneticResponse.setZhDefinition(zhDefinition);
        phoneticResponse.setConfidenceScore(0.95);
        phoneticResponse.setSource("DictionaryAPI.dev");
        
        return phoneticResponse;
    }
    
    /**
     * 生成中文释义
     */
    private String generateZhDefinition(String word, String enDefinition) {
        String lowerWord = word.toLowerCase();
        if (localDictionary.containsKey(lowerWord)) {
            return localDictionary.get(lowerWord);
        }
        return "暂无中文释义";
    }
    
    /**
     * DictionaryAPI.dev响应数据模型
     */
    private static class DictionaryApiResponse {
        private List<Phonetic> phonetics;
        private List<Meaning> meanings;
        
        public List<Phonetic> getPhonetics() { return phonetics; }
        public void setPhonetics(List<Phonetic> phonetics) { this.phonetics = phonetics; }
        public List<Meaning> getMeanings() { return meanings; }
        public void setMeanings(List<Meaning> meanings) { this.meanings = meanings; }
    }
    
    /**
     * 音标数据模型
     */
    private static class Phonetic {
        private String text;
        private String audio;
        
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
        public String getAudio() { return audio; }
        public void setAudio(String audio) { this.audio = audio; }
    }
    
    /**
     * 词义数据模型
     */
    private static class Meaning {
        private String partOfSpeech;
        private List<Definition> definitions;
        
        public String getPartOfSpeech() { return partOfSpeech; }
        public void setPartOfSpeech(String partOfSpeech) { this.partOfSpeech = partOfSpeech; }
        public List<Definition> getDefinitions() { return definitions; }
        public void setDefinitions(List<Definition> definitions) { this.definitions = definitions; }
    }
    
    /**
     * 定义数据模型
     */
    private static class Definition {
        private String definition;
        private String example;
        
        public String getDefinition() { return definition; }
        public void setDefinition(String definition) { this.definition = definition; }
        public String getExample() { return example; }
        public void setExample(String example) { this.example = example; }
    }
    
    /**
     * API响应数据模型
     */
    private static class PhoneticApiResponse {
        private String ukPhonetic;
        private String usPhonetic;
        private String audioUrl;
        private String ukAudio;
        private String usAudio;
        private String enDefinition;
        private String zhDefinition;
        private Double confidenceScore;
        private String source;
        
        // Getters and Setters
        public String getUkPhonetic() { return ukPhonetic; }
        public void setUkPhonetic(String ukPhonetic) { this.ukPhonetic = ukPhonetic; }
        public String getUsPhonetic() { return usPhonetic; }
        public void setUsPhonetic(String usPhonetic) { this.usPhonetic = usPhonetic; }
        public String getAudioUrl() { return audioUrl; }
        public void setAudioUrl(String audioUrl) { this.audioUrl = audioUrl; }
        public String getUkAudio() { return ukAudio; }
        public void setUkAudio(String ukAudio) { this.ukAudio = ukAudio; }
        public String getUsAudio() { return usAudio; }
        public void setUsAudio(String usAudio) { this.usAudio = usAudio; }
        public String getEnDefinition() { return enDefinition; }
        public void setEnDefinition(String enDefinition) { this.enDefinition = enDefinition; }
        public String getZhDefinition() { return zhDefinition; }
        public void setZhDefinition(String zhDefinition) { this.zhDefinition = zhDefinition; }
        public Double getConfidenceScore() { return confidenceScore; }
        public void setConfidenceScore(Double confidenceScore) { this.confidenceScore = confidenceScore; }
        public String getSource() { return source; }
        public void setSource(String source) { this.source = source; }
    }
    
    /**
     * 清洗文本
     * @param text 原始文本
     * @return 清洗后的文本
     */
    public String cleanText(String text) {
        // 去除多余空格，替换特殊字符
        return text.replaceAll("\\s+", " ")
                .replaceAll("[^a-zA-Z\\s]", "")
                .trim();
    }
    
    /**
     * 提取单词列表
     * @param text 清洗后的文本
     * @return 单词列表（去重）
     */
    public List<String> extractWords(String text) {
        // 分割文本并去重
        return Pattern.compile("\\s+")
                .splitAsStream(text)
                .filter(word -> word.length() > 0)
                .distinct()
                .collect(Collectors.toList());
    }
    
    /**
     * 获取查询结果
     * @param queryId 查询ID（如果为null或负数，返回空列表）
     * @return 音标结果列表
     */
    public List<PhoneticResult> getQueryResults(Long queryId) {
        if (queryId == null || queryId <= 0) {
            return new ArrayList<>();
        }
        return phoneticMapper.selectByQueryId(queryId);
    }
    
    /**
     * 搜索音标结果
     * @param userId 用户ID
     * @param keyword 搜索关键词
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 搜索结果
     */
    public List<PhoneticResult> searchPhoneticResults(Long userId, String keyword, int pageNum, int pageSize) {
        // 使用PageHelper进行分页
        com.github.pagehelper.PageHelper.startPage(pageNum, pageSize);
        return phoneticMapper.searchByKeyword(userId, keyword);
    }

    /**
     * 为文本生成音标标注
     * @param text 文本内容
     * @return 音标标注内容
     */
    public String getPhoneticForText(String text) {
        try {
            if (text == null || text.trim().isEmpty()) {
                return "";
            }

            // 1. 按空白字符分割原始文本，保留原始顺序和数量
            String[] originalTokens = text.split("\\s+");
            
            // 2. 提取需要查询的唯一单词（去重、清洗）
            List<String> uniqueWordsToQuery = new ArrayList<>();
            for (String token : originalTokens) {
                String clean = cleanText(token); // 复用 cleanText 进行单个单词清洗
                if (!clean.isEmpty()) {
                    uniqueWordsToQuery.add(clean);
                }
            }
            // 去重
            uniqueWordsToQuery = uniqueWordsToQuery.stream().distinct().collect(Collectors.toList());

            // 3. 批量查询（只查询去重后的单词）
            List<PhoneticResult> results = parallelQueryPhonetics(null, uniqueWordsToQuery);
            Map<String, String> phoneticMap = results.stream()
                .collect(Collectors.toMap(
                    r -> r.getWord().toLowerCase(),
                    r -> (r.getUsPhonetic() != null ? r.getUsPhonetic() : ""),
                    (v1, v2) -> v1 // 解决键冲突，保留第一个
                ));

            // 4. 按原始顺序重组音标字符串
            StringBuilder phoneticBuilder = new StringBuilder();
            for (String token : originalTokens) {
                String clean = cleanText(token);
                String phonetic = "";
                
                if (!clean.isEmpty()) {
                    phonetic = phoneticMap.getOrDefault(clean.toLowerCase(), "");
                }
                
                // 如果没有音标，使用占位符 "-"，确保与原始文本 token 一一对应
                // 这样 split("\\s+") 后长度才能保持一致
                if (phonetic.isEmpty()) {
                    phonetic = "-";
                }
                
                phoneticBuilder.append(phonetic).append(" ");
            }

            return phoneticBuilder.toString().trim();
        } catch (Exception e) {
            logger.error("生成音标标注失败: {}", e.getMessage(), e);
            return "";
        }
    }
}
