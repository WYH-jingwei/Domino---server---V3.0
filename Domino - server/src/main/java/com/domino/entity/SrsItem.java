package com.domino.entity;

import lombok.Data;

import java.time.LocalDate;
import java.util.Date;

@Data
public class SrsItem {
    private Long id;
    private Long userId;
    private String word;
    private Integer intervalIndex;
    private LocalDate nextReviewDate;
    private Date updatedAt;
}
