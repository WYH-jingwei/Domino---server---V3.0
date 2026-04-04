package com.domino.dto;

import lombok.Data;

import java.util.Date;

@Data
public class RewardLedgerRow {
    private String idempotencyKey;
    private String eventType;
    private Integer points;
    private Date createdAt;
}
