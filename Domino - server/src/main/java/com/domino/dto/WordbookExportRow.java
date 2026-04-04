package com.domino.dto;

import lombok.Data;

import java.util.Date;

@Data
public class WordbookExportRow {
    private String word;
    private String ukPhonetic;
    private String usPhonetic;
    private String definition;
    private String source;
    private Date occurredAt;
}
