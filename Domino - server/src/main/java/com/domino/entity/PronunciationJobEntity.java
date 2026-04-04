package com.domino.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class PronunciationJobEntity {
    private String id;
    private Long userId;
    private String referenceText;
    private String status;
    private BigDecimal accuracy;
    private BigDecimal fluency;
    private BigDecimal completeness;
    private String errorMessage;
    private Date createdAt;
    private Date updatedAt;
}
