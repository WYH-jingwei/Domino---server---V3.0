package com.domino.video.prompt;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

@Component
public class StoryAnimationClient {
    private final StoryAnimationProperties properties;
    private final WebClient webClient;

    public StoryAnimationClient(StoryAnimationProperties properties) {
        this.properties = properties;
        HttpClient httpClient = HttpClient.create().responseTimeout(Duration.ofMillis(properties.getTimeoutMs()));
        this.webClient = WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    public Set<String> analyzeKeywordsAndEntities(String text) {
        if (!properties.isEnabled()) return Set.of();
        if (text == null || text.isBlank()) return Set.of();

        JsonNode resp = webClient.post()
                .uri("/api/v1/animation/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("text", text))
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block(Duration.ofMillis(properties.getTimeoutMs()));

        if (resp == null || !resp.has("success") || !resp.get("success").asBoolean(false)) return Set.of();

        Set<String> tokens = new LinkedHashSet<>();
        JsonNode sentences = resp.get("sentences");
        if (sentences != null && sentences.isArray()) {
            for (JsonNode s : sentences) {
                JsonNode keywords = s.get("keywords");
                if (keywords != null && keywords.isArray()) {
                    for (JsonNode k : keywords) {
                        if (k.isTextual()) tokens.add(k.asText());
                        if (tokens.size() >= 12) return tokens;
                    }
                }
                JsonNode entities = s.get("entities");
                if (entities != null && entities.isArray()) {
                    for (JsonNode k : entities) {
                        if (k.isTextual()) tokens.add(k.asText());
                        if (tokens.size() >= 12) return tokens;
                    }
                }
            }
        }
        return tokens;
    }
}

