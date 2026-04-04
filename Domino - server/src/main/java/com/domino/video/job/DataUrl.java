package com.domino.video.job;

import java.util.Base64;

public class DataUrl {
    public static byte[] decodeToBytes(String dataUrl) {
        if (dataUrl == null) throw new IllegalArgumentException("dataUrl is null");
        int comma = dataUrl.indexOf(',');
        if (comma < 0) {
            return Base64.getDecoder().decode(dataUrl);
        }
        String base64 = dataUrl.substring(comma + 1);
        return Base64.getDecoder().decode(base64);
    }
}

