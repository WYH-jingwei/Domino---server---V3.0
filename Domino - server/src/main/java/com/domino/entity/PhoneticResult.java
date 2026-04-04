package com.domino.entity;

import lombok.Data;

/**
 * 音标结果实体类
 * 对应数据库phonetic_results表
 */
@Data
public class PhoneticResult {
    /**
     * 结果ID（主键）
     */
    private Long id;
    
    /**
     * 查询记录ID
     */
    private Long queryId;
    
    /**
     * 单词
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
     * 是否有错误
     */
    private Boolean hasError;
    
    /**
     * 错误信息
     */
    private String errorMessage;
}
