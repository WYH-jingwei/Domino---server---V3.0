package com.domino.video.comfyui;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class ComfyUiWorkflowBuilder {
    private final ObjectMapper objectMapper;

    public ComfyUiWorkflowBuilder(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ObjectNode buildPromptFromTemplate(String templateJson, WorkflowPointerMapping mapping, ComfyUiShotSpec shotSpec) {
        Objects.requireNonNull(templateJson, "templateJson");
        Objects.requireNonNull(mapping, "mapping");
        Objects.requireNonNull(shotSpec, "shotSpec");

        ObjectNode promptRoot = parseAsObject(templateJson);
        setIfPresent(promptRoot, mapping.getPositivePromptPointer(), shotSpec.getPositivePrompt());
        setIfPresent(promptRoot, mapping.getNegativePromptPointer(), shotSpec.getNegativePrompt());
        setIfPresent(promptRoot, mapping.getSeedPointer(), shotSpec.getSeed());
        setIfPresent(promptRoot, mapping.getStepsPointer(), shotSpec.getSteps());
        setIfPresent(promptRoot, mapping.getCfgPointer(), shotSpec.getCfg());
        setIfPresent(promptRoot, mapping.getWidthPointer(), shotSpec.getWidth());
        setIfPresent(promptRoot, mapping.getHeightPointer(), shotSpec.getHeight());
        setIfPresent(promptRoot, mapping.getFramesPointer(), shotSpec.getFrames());
        setIfPresent(promptRoot, mapping.getFpsPointer(), shotSpec.getFps());
        setIfPresent(promptRoot, mapping.getImageNamePointer(), shotSpec.getImageName());
        return promptRoot;
    }

    private ObjectNode parseAsObject(String json) {
        try {
            JsonNode node = objectMapper.readTree(json);
            if (!(node instanceof ObjectNode objectNode)) {
                throw new IllegalArgumentException("workflow template must be a JSON object");
            }
            return objectNode;
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("invalid workflow template JSON", e);
        }
    }

    private void setIfPresent(ObjectNode root, String jsonPointer, Object value) {
        if (jsonPointer == null || jsonPointer.isBlank() || value == null) return;
        setByPointer(root, jsonPointer, value);
    }

    private void setByPointer(ObjectNode root, String pointer, Object value) {
        if (!pointer.startsWith("/")) {
            throw new IllegalArgumentException("json pointer must start with '/': " + pointer);
        }

        String[] parts = pointer.substring(1).split("/");
        JsonNode current = root;
        for (int i = 0; i < parts.length - 1; i++) {
            String p = unescape(parts[i]);
            if (current instanceof ObjectNode o) {
                current = o.get(p);
            } else if (current instanceof ArrayNode a) {
                current = a.get(Integer.parseInt(p));
            } else {
                throw new IllegalArgumentException("invalid json pointer (intermediate not container): " + pointer);
            }
            if (current == null) {
                throw new IllegalArgumentException("invalid json pointer (missing path): " + pointer);
            }
        }

        String last = unescape(parts[parts.length - 1]);
        if (current instanceof ObjectNode o) {
            o.set(last, objectMapper.valueToTree(value));
        } else if (current instanceof ArrayNode a) {
            a.set(Integer.parseInt(last), objectMapper.valueToTree(value));
        } else {
            throw new IllegalArgumentException("invalid json pointer (target parent not container): " + pointer);
        }
    }

    private String unescape(String segment) {
        return segment.replace("~1", "/").replace("~0", "~");
    }
}

