package com.domino.video.comfyui;

import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class ComfyUiWorkflowTemplateLoader {
    private final ResourceLoader resourceLoader;

    public ComfyUiWorkflowTemplateLoader(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    public String loadTemplate(String location) throws IOException {
        if (location == null || location.isBlank()) {
            throw new IOException("workflowTemplateLocation is blank");
        }
        Resource resource = resourceLoader.getResource(location);
        if (!resource.exists()) {
            throw new IOException("workflow template not found: " + location);
        }
        byte[] bytes = resource.getInputStream().readAllBytes();
        return new String(bytes, StandardCharsets.UTF_8);
    }
}

