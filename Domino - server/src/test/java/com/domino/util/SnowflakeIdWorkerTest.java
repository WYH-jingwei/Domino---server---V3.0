package com.domino.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Set;

public class SnowflakeIdWorkerTest {

    @Test
    public void testNextId_ShouldGenerateUniqueIds() {
        SnowflakeIdWorker idWorker = new SnowflakeIdWorker(1, 1);
        Set<Long> ids = new HashSet<>();
        int count = 1000;

        for (int i = 0; i < count; i++) {
            long id = idWorker.nextId();
            ids.add(id);
        }

        assertEquals(count, ids.size(), "IDs should be unique");
    }

    @Test
    public void testNextId_ShouldBeTrendIncreasing() {
        SnowflakeIdWorker idWorker = new SnowflakeIdWorker(1, 1);
        long id1 = idWorker.nextId();
        long id2 = idWorker.nextId();

        assertTrue(id2 > id1, "IDs should be increasing");
    }
}
