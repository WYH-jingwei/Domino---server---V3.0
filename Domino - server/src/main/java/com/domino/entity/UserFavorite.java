package com.domino.entity;

import lombok.Data;
import java.util.Date;

/**
 * 用户收藏实体类
 * 对应数据库user_favorites表
 */
@Data
public class UserFavorite {
    /**
     * 收藏ID（主键）
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 单词
     */
    private String word;
    
    /**
     * 音标数据（JSON格式存储详细信息）
     */
    private String phoneticData;
    
    /**
     * 创建时间
     */
    private Date createdTime;
    
    /**
     * 备注
     */
    private String remark;
    
    /**
     * 收藏夹分组
     */
    private String category;

// 其他字段的setter同理

}