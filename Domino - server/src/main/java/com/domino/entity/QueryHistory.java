package com.domino.entity;

import lombok.Data;
import java.util.Date;

/**
 * 查询历史实体类
 * 对应数据库query_history表
 */
@Data
public class QueryHistory {
    /**
     * 历史记录ID（主键）
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 原始查询文本
     */
    private String originalText;
    
    /**
     * 清洗后的文本
     */
    private String cleanedText;
    
    /**
     * 查询单词数量
     */
    private Integer queryCount;
    
    /**
     * 查询时间
     */
    private Date queryTime;
    
    /**
     * 处理状态（SUCCESS/FAILURE）
     */
    private String status;
    
    /**
     * 耗时（毫秒）
     */
    private Long processingTime;
}