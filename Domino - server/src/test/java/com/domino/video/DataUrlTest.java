package com.domino.video;

import com.domino.video.job.DataUrl;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

public class DataUrlTest {
    @Test
    void shouldDecodeDataUrl() {
        byte[] bytes = DataUrl.decodeToBytes("data:image/png;base64,AAEC");
        assertArrayEquals(new byte[]{0, 1, 2}, bytes);
    }
}

