package com.domino.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BatchQueryValidationTest {

    @Autowired
    private PhoneticQueryService phoneticQueryService;

    @Test
    void parseBatchEntries_rejectsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> phoneticQueryService.parseBatchEntries("   "));
    }

    @Test
    void parseBatchEntries_rejectsOver200() {
        assertThrows(IllegalArgumentException.class,
                () -> phoneticQueryService.parseBatchEntries("a\n".repeat(201)));
    }

    @Test
    void parseBatchEntries_accepts200() {
        List<String> entries = phoneticQueryService.parseBatchEntries("a\n".repeat(200));
        assertEquals(200, entries.size());
    }
}
