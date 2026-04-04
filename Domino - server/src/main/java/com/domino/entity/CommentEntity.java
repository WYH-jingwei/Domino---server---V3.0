package com.domino.entity;

import lombok.Data;

import java.util.Date;

@Data
public class CommentEntity {
    private Long id;
    private Long userId;
    private String targetType;
    private String targetId;
    private String body;
    private Date createdAt;
}
