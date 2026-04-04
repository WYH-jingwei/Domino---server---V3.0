package com.domino.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "falai")
public class FalAiProperties {
    private String apiKey;
    private String baseUrl = "https://fal.run";
    private String svdEndpoint = "/fal-ai/fast-svd";
    private int timeoutMs = 120000; // Default 2 minutes

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getSvdEndpoint() {
        return svdEndpoint;
    }

    public void setSvdEndpoint(String svdEndpoint) {
        this.svdEndpoint = svdEndpoint;
    }

    public int getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(int timeoutMs) {
        this.timeoutMs = timeoutMs;
    }
}
