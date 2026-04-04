package com.domino.video.comfyui;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.http.client.MultipartBodyBuilder;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@Component
public class ComfyUiClient {
    private final ObjectMapper objectMapper;
    private final ComfyUiProperties properties;
    private final WebClient webClient;

    public ComfyUiClient(ObjectMapper objectMapper, ComfyUiProperties properties) {
        this.objectMapper = objectMapper;
        this.properties = properties;

        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofMillis(properties.getRequestTimeoutMs()));

        this.webClient = WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    public ComfyUiUploadResponse uploadImage(byte[] bytes, String fileName) {
        MultipartBodyBuilder bodyBuilder = new MultipartBodyBuilder();
        bodyBuilder.part("image", bytes)
                .filename(fileName == null || fileName.isBlank() ? "input.png" : fileName)
                .contentType(MediaType.APPLICATION_OCTET_STREAM);

        MultiValueMap<String, org.springframework.http.HttpEntity<?>> multipartBody = bodyBuilder.build();
        return webClient.post()
                .uri("/upload/image")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(multipartBody))
                .retrieve()
                .bodyToMono(ComfyUiUploadResponse.class)
                .block(Duration.ofMillis(properties.getRequestTimeoutMs()));
    }

    public ComfyUiPromptResponse enqueuePrompt(ObjectNode promptGraph, String clientId) {
        ObjectNode payload = objectMapper.createObjectNode();
        payload.set("prompt", promptGraph);
        if (clientId != null && !clientId.isBlank()) {
            payload.put("client_id", clientId);
        }

        return webClient.post()
                .uri("/prompt")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(ComfyUiPromptResponse.class)
                .block(Duration.ofMillis(properties.getRequestTimeoutMs()));
    }

    public JsonNode getHistory(String promptId) {
        return webClient.get()
                .uri("/history/{promptId}", promptId)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block(Duration.ofMillis(properties.getRequestTimeoutMs()));
    }

    public byte[] downloadFile(ComfyUiFileRef fileRef) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/view")
                        .queryParam("filename", fileRef.getFilename())
                        .queryParam("subfolder", fileRef.getSubfolder() == null ? "" : fileRef.getSubfolder())
                        .queryParam("type", fileRef.getType() == null ? "output" : fileRef.getType())
                        .build())
                .retrieve()
                .bodyToMono(byte[].class)
                .block(Duration.ofMillis(properties.getRequestTimeoutMs()));
    }

    public void interrupt() {
        try {
            webClient.post().uri("/interrupt").retrieve().bodyToMono(Void.class).block(Duration.ofSeconds(5));
        } catch (WebClientResponseException ignored) {
        }
    }

    public List<ComfyUiFileRef> findOutputFiles(JsonNode historyRoot) {
        List<ComfyUiFileRef> results = new ArrayList<>();
        if (historyRoot == null || historyRoot.isNull()) return results;

        if (historyRoot.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = historyRoot.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> e = fields.next();
                scanForFileRefs(e.getValue(), results);
            }
        } else {
            scanForFileRefs(historyRoot, results);
        }
        return results;
    }

    private void scanForFileRefs(JsonNode node, List<ComfyUiFileRef> out) {
        if (node == null || node.isNull()) return;

        if (node.isObject()) {
            JsonNode filename = node.get("filename");
            JsonNode type = node.get("type");
            if (filename != null && filename.isTextual() && type != null && type.isTextual()) {
                String subfolder = node.hasNonNull("subfolder") && node.get("subfolder").isTextual() ? node.get("subfolder").asText() : "";
                out.add(new ComfyUiFileRef(filename.asText(), subfolder, type.asText()));
            }
            node.fields().forEachRemaining(e -> scanForFileRefs(e.getValue(), out));
        } else if (node.isArray()) {
            for (JsonNode child : node) scanForFileRefs(child, out);
        }
    }
}

