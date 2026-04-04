package com.domino.entity;

import lombok.Data;
import java.util.Date;

/**
 * 用户实体类
 * 对应数据库users表
 */
@Data
public class User {
    /**
     * 用户ID（主键）
     */
    private Long id;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 密码（加密存储）
     */
    private String password;
    
    /**
     * 订阅类型（FREE/PREMIUM）
     */
    private String subscriptionType;
    
    /**
     * 创建时间
     */
    private Date createdTime;
    
    /**
     * 最后登录时间
     */
    private Date lastLoginTime;
    
    /**
     * 状态（ACTIVE/INACTIVE）
     */
    private String status;

    private String role;
}