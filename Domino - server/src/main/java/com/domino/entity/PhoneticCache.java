package com.domino.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 音标缓存实体类
 * 用于缓存常用单词的音标信息，避免频繁调用外部API
 */
@Data
public class PhoneticCache {
    /**
     * 缓存ID（主键）
     */
    private Long id;

    /**
     * 单词（唯一索引）
     */
    private String word;

    /**
     * 英式音标
     */
    private String ukPhonetic;

    /**
     * 美式音标
     */
    private String usPhonetic;

    /**
     * 音频URL（兼容旧字段）
     */
    private String audioUrl;
    
    /**
     * 英式音频URL
     */
    private String ukAudio;
    
    /**
     * 美式音频URL
     */
    private String usAudio;
    
    /**
     * 英文释义
     */
    private String enDefinition;
    
    /**
     * 中文释义
     */
    private String zhDefinition;

    /**
     * 置信度分数
     */
    private Double confidenceScore;

    /**
     * 音标来源
     */
    private String source;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 访问次数
     */
    private Integer accessCount;
}
